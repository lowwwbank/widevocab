package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest.WordItemRequest;
import com.betgroup.backend.dtos.wordset.CatalogUpdateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDeleteResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetListResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetResponse;
import com.betgroup.backend.entities.Category;
import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.UserWordSet;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.WordSetNotFoundException;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.UserWordSetRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import com.betgroup.backend.repository.WordSetRepository;
import com.betgroup.backend.service.CatalogWordSetService;
import com.betgroup.backend.service.UserService;
import com.betgroup.backend.service.YandexApiService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Интеграционные тесты для {@link CatalogWordSetService}.
 * Проверяют сквозные сценарии создания, обновления и удаления наборов с реальной БД.
 * YandexApiService мокируется, т.к. это внешний API.
 */
@DisplayName("CatalogWordSetService: интеграционные тесты")
class CatalogWordSetServiceTestsIT extends BaseIntegrationTest {

    @Autowired
    private CatalogWordSetService catalogWordSetService;

    @Autowired
    private WordSetRepository wordSetRepository;

    @Autowired
    private WordSetItemRepository wordSetItemRepository;

    @Autowired
    private UserWordSetRepository userWordSetRepository;

    @Autowired
    private AudioRepository audioRepository;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private UserService userService;

    @MockitoBean
    private YandexApiService yandexApiService;

    @PersistenceContext
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        userWordSetRepository.deleteAll();
        wordRepository.deleteAll();
        wordSetItemRepository.deleteAll();
        wordSetRepository.deleteAll();
        audioRepository.deleteAll();

        when(yandexApiService.synthesizeWord(anyString(), anyString()))
                .thenReturn(buildFakeMp3());
    }

    @Nested
    @DisplayName("createSet")
    class CreateSet {

        /**
         * Проверяет успешное создание набора для TTS-языка: синтез и сохранение аудио для каждого слова.
         */
        @Test
        @DisplayName("TTS язык — создаёт набор и аудио для каждого слова в БД")
        @Transactional
        void createSetTtsLanguagePersistsItemsAndAudio() {
            CatalogCreateWordSetRequest request = buildRequest("en", "ru",
                    List.of(item("cat", "кот"), item("dog", "пёс")));

            CatalogWordSetResponse response = catalogWordSetService.createSet(request);

            assertThat(response.getWordCount()).isEqualTo(2);
            WordSet persisted = wordSetRepository.findById(response.getId()).orElseThrow();
            assertThat(persisted.getOwnerId()).isNull();
            assertThat(persisted.getItems()).hasSize(2);
            assertThat(persisted.getItems())
                    .allMatch(item -> item.getAudio() != null && item.getAudio().getId() != null);
            assertThat(audioRepository.count()).isEqualTo(2);
        }

        /**
         * Проверяет создание набора для non-TTS языка: items сохранены, аудио не создано.
         */
        @Test
        @DisplayName("non-TTS язык — items без аудио, записей в word_audio нет")
        @Transactional
        void createSetNonTtsLanguagePersistsItemsWithoutAudio() {
            CatalogCreateWordSetRequest request = buildRequest("es", "ru",
                    List.of(item("gato", "кот")));

            CatalogWordSetResponse response = catalogWordSetService.createSet(request);

            WordSet persisted = wordSetRepository.findById(response.getId()).orElseThrow();
            assertThat(persisted.getItems()).hasSize(1);
            assertThat(persisted.getItems().getFirst().getAudio()).isNull();
            assertThat(audioRepository.count()).isZero();
        }

        /**
         * Проверяет: native == study — UnsupportedLanguageException, в БД ничего не сохраняется.
         */
        @Test
        @DisplayName("native == study — исключение, БД пуста")
        void createSetSameLanguagesThrowsAndRollbacks() {
            CatalogCreateWordSetRequest request = buildRequest("en", "en",
                    List.of(item("cat", "cat")));

            assertThatThrownBy(() -> catalogWordSetService.createSet(request))
                    .isInstanceOf(UnsupportedLanguageException.class);

            assertThat(wordSetRepository.count()).isZero();
        }
    }

    @Nested
    @DisplayName("updateSet")
    class UpdateSet {

        /**
         * Проверяет full replace: старые items удалены из БД, новые сохранены,
         * осиротевшее аудио удалено.
         */
        @Test
        @DisplayName("words != null — старые items удалены, старое аудио очищено")
        @Transactional
        void updateSetWithWordsReplacesAndCleansOrphanAudio() {
            CatalogCreateWordSetRequest createReq = buildRequest("en", "ru",
                    List.of(item("old", "старый")));
            CatalogWordSetResponse created = catalogWordSetService.createSet(createReq);
            long oldAudioCount = audioRepository.count();
            assertThat(oldAudioCount).isEqualTo(1);

            CatalogUpdateWordSetRequest updateReq = new CatalogUpdateWordSetRequest();
            updateReq.setWords(List.of(item("new1", "новый1"), item("new2", "новый2")));

            CatalogWordSetResponse updated = catalogWordSetService.updateSet(created.getId(), updateReq);

            assertThat(updated.getWordCount()).isEqualTo(2);

            List<WordSetItem> items = wordSetItemRepository.findByWordSetId(created.getId());
            assertThat(items).hasSize(2);
            assertThat(items).extracting(WordSetItem::getStudyLangWord)
                    .containsExactlyInAnyOrder("new1", "new2");

            assertThat(audioRepository.count()).isEqualTo(2);
        }

        /**
         * Проверяет partial update: метаданные изменились, items нетронуты.
         */
        @Test
        @DisplayName("words = null — только метаданные, items не меняются")
        @Transactional
        void updateSetMetadataOnlyKeepsItems() {
            CatalogCreateWordSetRequest createReq = buildRequest("en", "ru",
                    List.of(item("cat", "кот")));
            CatalogWordSetResponse created = catalogWordSetService.createSet(createReq);

            CatalogUpdateWordSetRequest updateReq = new CatalogUpdateWordSetRequest();
            updateReq.setName("Renamed");
            updateReq.setCategory(Category.TRAVEL);

            catalogWordSetService.updateSet(created.getId(), updateReq);

            WordSet persisted = wordSetRepository.findById(created.getId()).orElseThrow();
            assertThat(persisted.getName()).isEqualTo("Renamed");
            assertThat(persisted.getCategory()).isEqualTo(Category.TRAVEL);
            assertThat(persisted.getItems()).hasSize(1);
        }

        /**
         * Проверяет: id не существует — WordSetNotFoundException.
         */
        @Test
        @DisplayName("id не найден — WordSetNotFoundException")
        void updateSetNotFoundThrows() {
            CatalogUpdateWordSetRequest updateReq = new CatalogUpdateWordSetRequest();
            updateReq.setName("whatever");

            assertThatThrownBy(() -> catalogWordSetService.updateSet(9999L, updateReq))
                    .isInstanceOf(WordSetNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getWordSetDetails")
    class GetWordSetDetails {

        /**
         * Проверяет: 404 при несуществующем id.
         */
        @Test
        @DisplayName("id не найден — WordSetNotFoundException")
        void getDetailsNotFoundThrows() {
            assertThatThrownBy(() -> catalogWordSetService.getWordSetDetails(9999L))
                    .isInstanceOf(WordSetNotFoundException.class);
        }

        /**
         * Проверяет: детали возвращают fullDescription, слова в порядке создания с position,
         * usersCount корректный по записям user_word_set.
         */
        @Test
        @DisplayName("полные данные: fullDescription, позиции слов, usersCount")
        @Transactional
        void getDetailsReturnsFullData() {
            CatalogCreateWordSetRequest createRequest = buildRequest("en", "ru",
                    List.of(item("apple", "яблоко"),
                            item("banana", "банан"),
                            item("cherry", "вишня")));
            createRequest.setFullDescription("full desc");
            CatalogWordSetResponse created = catalogWordSetService.createSet(createRequest);

            User addedUser = createAndSaveUser();
            UserWordSet userLink = new UserWordSet();
            userLink.setUserId(addedUser.getId());
            userLink.setWordSetId(created.getId());
            userLink.setAddedAt(Instant.now());
            userWordSetRepository.save(userLink);

            CatalogWordSetDetailsResponse response = catalogWordSetService.getWordSetDetails(created.getId());

            assertThat(response.getId()).isEqualTo(created.getId());
            assertThat(response.getFullDescription()).isEqualTo("full desc");
            assertThat(response.getUsersCount()).isEqualTo(1L);
            assertThat(response.getWords()).hasSize(3);
            assertThat(response.getWords().get(0).getStudyLangWord()).isEqualTo("apple");
            assertThat(response.getWords().get(0).getPosition()).isZero();
            assertThat(response.getWords().get(1).getStudyLangWord()).isEqualTo("banana");
            assertThat(response.getWords().get(1).getPosition()).isEqualTo(1);
            assertThat(response.getWords().get(2).getStudyLangWord()).isEqualTo("cherry");
            assertThat(response.getWords().get(2).getPosition()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("deleteSet")
    class DeleteSet {

        /**
         * Проверяет каскадное удаление: items и user_word_set удалены,
         * word_set_id в dictionary_words обнулён, аудио очищено.
         */
        @Test
        @DisplayName("каскад: items, user_word_set удаляются, word_set_id обнуляется, аудио чистится")
        @Transactional
        void deleteSetCascadeCleanupEverything() {
            CatalogCreateWordSetRequest createReq = buildRequest("en", "ru",
                    List.of(item("cat", "кот"), item("dog", "пёс")));
            CatalogWordSetResponse created = catalogWordSetService.createSet(createReq);

            User user = createAndSaveUser();
            UserWordSet userWordSet = new UserWordSet();
            userWordSet.setUserId(user.getId());
            userWordSet.setWordSetId(created.getId());
            userWordSet.setAddedAt(Instant.now());
            userWordSetRepository.save(userWordSet);

            WordSetItem item = wordSetItemRepository.findByWordSetId(created.getId()).getFirst();
            Word userWord = new Word();
            userWord.setUserId(user.getId());
            userWord.setStudyLangWord(item.getStudyLangWord());
            userWord.setUserLangWord(item.getUserLangWord());
            userWord.setStudyLanguage("en");
            userWord.setNativeLanguage("ru");
            userWord.setStatus(WordStatus.NEW);
            userWord.setRepeatCount(0);
            userWord.setCreatedAt(Instant.now());
            userWord.setWordAudio(item.getAudio());
            userWord.setWordSetId(created.getId());
            Word savedUserWord = wordRepository.save(userWord);

            long audioBefore = audioRepository.count();

            CatalogWordSetDeleteResponse response = catalogWordSetService.deleteSet(created.getId());

            // Сбрасываем persistence context, чтобы увидеть применённые БД-триггеры (FK ON DELETE SET NULL).
            entityManager.flush();
            entityManager.clear();

            assertThat(response.isOk()).isTrue();
            assertThat(response.getAffectedUsers()).isEqualTo(1);

            assertThat(wordSetRepository.findById(created.getId())).isEmpty();
            assertThat(wordSetItemRepository.findByWordSetId(created.getId())).isEmpty();
            assertThat(userWordSetRepository.countByWordSetId(created.getId())).isZero();

            Optional<Word> remainingUserWord = wordRepository.findById(savedUserWord.getId());
            assertThat(remainingUserWord).isPresent();
            assertThat(remainingUserWord.get().getWordSetId()).isNull();

            // Аудио, на которое ссылается слово пользователя, не удаляется.
            // Аудио второго слова (dog), у которого не было ссылки из dictionary_words — удалено.
            assertThat(audioRepository.count()).isEqualTo(audioBefore - 1);
        }

        /**
         * Проверяет: id не существует — WordSetNotFoundException.
         */
        @Test
        @DisplayName("id не найден — WordSetNotFoundException")
        void deleteSetNotFoundThrows() {
            assertThatThrownBy(() -> catalogWordSetService.deleteSet(9999L))
                    .isInstanceOf(WordSetNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getAllSets")
    class GetAllSets {

        /**
         * Проверяет постраничную выборку: пагинация и usersCount считаются корректно.
         */
        @Test
        @DisplayName("возвращает постраничный список с usersCount")
        void getAllSetsReturnsPaginatedListWithUsersCount() {
            catalogWordSetService.createSet(
                    buildRequest("en", "ru", List.of(item("a", "а"))));
            catalogWordSetService.createSet(
                    buildRequest("en", "ru", List.of(item("b", "б"))));
            CatalogWordSetResponse sLast = catalogWordSetService.createSet(
                    buildRequest("en", "ru", List.of(item("c", "ц"))));

            // Сортировка в findAllGlobal — created_at DESC, поэтому sLast на первой странице.
            User user = createAndSaveUser();
            UserWordSet uws = new UserWordSet();
            uws.setUserId(user.getId());
            uws.setWordSetId(sLast.getId());
            uws.setAddedAt(Instant.now());
            userWordSetRepository.save(uws);

            CatalogWordSetListResponse response = catalogWordSetService.getAllSets(0, 2);

            assertThat(response.getSets()).hasSize(2);
            assertThat(response.getPagination().getTotalElements()).isEqualTo(3);
            assertThat(response.getPagination().getTotalPages()).isEqualTo(2);
            assertThat(response.getPagination().isLast()).isFalse();

            assertThat(response.getSets())
                    .filteredOn(s -> s.getId().equals(sLast.getId()))
                    .singleElement()
                    .satisfies(s -> {
                        assertThat(s.getUsersCount()).isEqualTo(1);
                        assertThat(s.getShortDescription()).isEqualTo("short");
                    });

            assertThat(response.getSets())
                    .allSatisfy(s -> assertThat(s.getShortDescription()).isEqualTo("short"));
        }
    }

    private CatalogCreateWordSetRequest buildRequest(String studyLang, String nativeLang, List<WordItemRequest> words) {
        CatalogCreateWordSetRequest request = new CatalogCreateWordSetRequest();
        request.setName("Basic " + System.nanoTime());
        request.setShortDescription("short");
        request.setFullDescription("full");
        request.setStudyLanguage(studyLang);
        request.setNativeLanguage(nativeLang);
        request.setDifficulty(Difficulty.BEGINNER);
        request.setCategory(Category.GENERAL);
        request.setImageUrl(null);
        request.setWords(words);
        return request;
    }

    private WordItemRequest item(String studyLangWord, String userLangWord) {
        WordItemRequest item = new WordItemRequest();
        item.setStudyLangWord(studyLangWord);
        item.setUserLangWord(userLangWord);
        return item;
    }

    private User createAndSaveUser() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setLogin("catalog_user_" + System.nanoTime());
        authRequest.setEmail("catalog_" + System.nanoTime() + "@test.com");
        authRequest.setPassword("TestPass1!");
        authRequest.setLanguage("ru");
        return userService.createNewUser(authRequest);
    }

    /**
     * Возвращает минимальный валидный MP3-байтовый поток, достаточный для парсера JLayer
     * (используется в {@code WordAudioService.calculateMp3DurationInSeconds}).
     * Содержит один пустой MPEG 1.0 Layer III фрейм.
     */
    private byte[] buildFakeMp3() {
        // Минимальный MPEG 1.0 Layer III frame header: FF FB 90 00 + тело.
        // Размер фрейма = 144 * bitrate / sample_rate = ок. 104 байт при 128 kbps / 44100 Hz.
        byte[] frame = new byte[417];
        frame[0] = (byte) 0xFF;
        frame[1] = (byte) 0xFB;
        frame[2] = (byte) 0x90;
        frame[3] = (byte) 0x00;
        return frame;
    }
}
