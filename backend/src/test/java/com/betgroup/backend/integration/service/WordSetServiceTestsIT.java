package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest.WordItemRequest;
import com.betgroup.backend.dtos.wordset.CatalogWordSetResponse;
import com.betgroup.backend.dtos.wordset.WordSetAddResponse;
import com.betgroup.backend.dtos.wordset.WordSetListResponse;
import com.betgroup.backend.dtos.wordset.WordSetRemoveResponse;
import com.betgroup.backend.entities.Category;
import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.WordSetAlreadyAddedException;
import com.betgroup.backend.exception_handling.WordSetNotAddedException;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.UserWordSetRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import com.betgroup.backend.repository.WordSetRepository;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.CatalogWordSetService;
import com.betgroup.backend.service.StudySessionService;
import com.betgroup.backend.service.UserService;
import com.betgroup.backend.service.WordSetService;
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
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Интеграционные тесты для {@link WordSetService} с реальной БД (Testcontainers).
 * YandexApiService мокируется, т.к. это внешний API.
 */
@DisplayName("WordSetService: интеграционные тесты")
class WordSetServiceTestsIT extends BaseIntegrationTest {

    @Autowired
    private WordSetService wordSetService;

    @Autowired
    private CatalogWordSetService catalogWordSetService;

    @Autowired
    private WordSetRepository wordSetRepository;

    @Autowired
    private WordSetItemRepository wordSetItemRepository;

    @Autowired
    private UserWordSetRepository userWordSetRepository;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private AudioRepository audioRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private StudySessionService studySessionService;

    @MockitoBean
    private YandexApiService yandexApiService;

    @PersistenceContext
    private EntityManager entityManager;

    private User user;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        userWordSetRepository.deleteAll();
        wordRepository.deleteAll();
        wordSetItemRepository.deleteAll();
        wordSetRepository.deleteAll();
        audioRepository.deleteAll();

        when(yandexApiService.synthesizeWord(anyString(), anyString()))
                .thenReturn(buildFakeMp3());

        user = createAndSaveUser();
        userDetails = new CustomUserDetails(
                user.getId(), user.getEmail(), user.getPassword(),
                user.getNativeLanguage(), user.getStudyLanguage(), Role.USER);
    }

    @Nested
    @DisplayName("addSetToDictionary")
    class AddSet {

        /**
         * Проверяет: слова набора скопированы в dictionary_words с wordSetId,
         * user_word_set запись создана, аудио переиспользовано (не продублировано).
         */
        @Test
        @DisplayName("слова попадают в словарь с wordSetId, аудио переиспользовано")
        @Transactional
        void addSetCopiesWordsWithWordSetIdAndReusesAudio() {
            CatalogWordSetResponse set = createGlobalSet(List.of(
                    item("cat", "кот"),
                    item("dog", "пёс")));
            long audioAfterCreate = audioRepository.count();

            WordSetAddResponse response = wordSetService.addSetToDictionary(userDetails, set.getId());

            assertThat(response.isOk()).isTrue();
            assertThat(response.getAddedCount()).isEqualTo(2);
            assertThat(response.getSkippedDuplicates()).isZero();

            List<Word> userWords = wordRepository.findByUserIdAndWordSetId(user.getId(), set.getId());
            assertThat(userWords).hasSize(2);
            assertThat(userWords).allMatch(w -> w.getWordSetId().equals(set.getId()));
            assertThat(userWords).allMatch(w -> w.getStatus() == WordStatus.NEW);
            assertThat(userWords).allMatch(w -> w.getWordAudio() != null);

            // Аудио не дублировалось — те же записи, что созданы при создании набора.
            assertThat(audioRepository.count()).isEqualTo(audioAfterCreate);

            assertThat(userWordSetRepository.existsByUserIdAndWordSetId(user.getId(), set.getId())).isTrue();
        }

        /**
         * Проверяет: повторное добавление — 409.
         */
        @Test
        @DisplayName("повторное добавление — WordSetAlreadyAddedException")
        @Transactional
        void addSetTwiceThrows() {
            CatalogWordSetResponse set = createGlobalSet(List.of(item("cat", "кот")));
            wordSetService.addSetToDictionary(userDetails, set.getId());

            assertThatThrownBy(() -> wordSetService.addSetToDictionary(userDetails, set.getId()))
                    .isInstanceOf(WordSetAlreadyAddedException.class);
        }

        /**
         * Проверяет: вручную добавленное слово пропускается как дубль, перевод не перезаписывается.
         */
        @Test
        @DisplayName("существующее ручное слово — skippedDuplicates, перевод сохранён")
        @Transactional
        void addSetPreservesExistingTranslation() {
            Word manualCat = new Word();
            manualCat.setUserId(user.getId());
            manualCat.setStudyLangWord("cat");
            manualCat.setUserLangWord("кошка");  // свой перевод
            manualCat.setStudyLanguage("en");
            manualCat.setNativeLanguage("ru");
            manualCat.setStatus(WordStatus.LEARNING);
            manualCat.setRepeatCount(3);
            manualCat.setCreatedAt(Instant.now());
            wordRepository.save(manualCat);

            CatalogWordSetResponse set = createGlobalSet(List.of(
                    item("cat", "кот"),  // перевод из набора — другой
                    item("dog", "пёс")));

            WordSetAddResponse response = wordSetService.addSetToDictionary(userDetails, set.getId());

            assertThat(response.getAddedCount()).isEqualTo(1);
            assertThat(response.getSkippedDuplicates()).isEqualTo(1);

            Word preservedCat = wordRepository.findById(manualCat.getId()).orElseThrow();
            assertThat(preservedCat.getUserLangWord()).isEqualTo("кошка");
            assertThat(preservedCat.getStatus()).isEqualTo(WordStatus.LEARNING);
            assertThat(preservedCat.getWordSetId()).isNull();
        }
    }

    @Nested
    @DisplayName("removeSetFromDictionary")
    class RemoveSet {

        /**
         * Проверяет: удаляются только слова с wordSetId, вручную добавленные не затрагиваются,
         * связь user_word_set удаляется.
         */
        @Test
        @DisplayName("удаляются только слова набора, вручную добавленные сохраняются")
        @Transactional
        void removeSetDeletesOnlySetWords() {
            // вручную добавлено слово hello (не из набора)
            Word manualHello = new Word();
            manualHello.setUserId(user.getId());
            manualHello.setStudyLangWord("hello");
            manualHello.setUserLangWord("привет");
            manualHello.setStudyLanguage("en");
            manualHello.setNativeLanguage("ru");
            manualHello.setStatus(WordStatus.NEW);
            manualHello.setRepeatCount(0);
            manualHello.setCreatedAt(Instant.now());
            wordRepository.save(manualHello);

            CatalogWordSetResponse set = createGlobalSet(List.of(item("cat", "кот"), item("dog", "пёс")));
            wordSetService.addSetToDictionary(userDetails, set.getId());

            entityManager.flush();
            entityManager.clear();

            WordSetRemoveResponse response = wordSetService.removeSetFromDictionary(userDetails, set.getId());

            assertThat(response.isOk()).isTrue();
            assertThat(response.getRemovedCount()).isEqualTo(2);

            // вручную добавленное слово осталось
            assertThat(wordRepository.findById(manualHello.getId())).isPresent();
            // слов из набора больше нет
            assertThat(wordRepository.findByUserIdAndWordSetId(user.getId(), set.getId())).isEmpty();
            // связи нет
            assertThat(userWordSetRepository.existsByUserIdAndWordSetId(user.getId(), set.getId())).isFalse();
        }

        /**
         * Проверяет: 409 при попытке удалить не добавленный набор.
         */
        @Test
        @DisplayName("набор не добавлен — WordSetNotAddedException")
        @Transactional
        void removeSetNotAddedThrows() {
            CatalogWordSetResponse set = createGlobalSet(List.of(item("cat", "кот")));

            assertThatThrownBy(() -> wordSetService.removeSetFromDictionary(userDetails, set.getId()))
                    .isInstanceOf(WordSetNotAddedException.class);
        }

        /**
         * Проверяет: слова набора в активной сессии — сессия сбрасывается.
         */
        @Test
        @DisplayName("слова в активной сессии — сессия удаляется")
        @Transactional
        void removeSetResetsActiveSession() {
            CatalogWordSetResponse set = createGlobalSet(List.of(item("cat", "кот")));
            wordSetService.addSetToDictionary(userDetails, set.getId());

            Word added = wordRepository.findByUserIdAndWordSetId(user.getId(), set.getId()).getFirst();

            StudySession session = new StudySession();
            session.setUserId(user.getId());
            session.setStudyLanguage("en");
            session.setNativeLanguage("ru");
            StudyWord sw = new StudyWord();
            sw.setWordId(added.getId());
            sw.setWord(added.getStudyLangWord());
            session.setStudyWords(new ArrayList<>(List.of(sw)));
            studySessionService.save(session);

            wordSetService.removeSetFromDictionary(userDetails, set.getId());

            assertThat(studySessionService.getStudySessionByUserId(user.getId())).isEmpty();
        }
    }

    @Nested
    @DisplayName("getWordSets — фильтрация")
    class GetWordSetsFiltering {

        /**
         * Проверяет: без фильтров возвращаются все глобальные наборы для языковой пары пользователя.
         */
        @Test
        @DisplayName("без фильтров — возвращает все глобальные наборы языковой пары")
        void returnsAllWhenNoFilters() {
            createSetWithMeta(Difficulty.BEGINNER, Category.GENERAL);
            createSetWithMeta(Difficulty.INTERMEDIATE, Category.TRAVEL);
            createSetWithMeta(Difficulty.ADVANCED, Category.BUSINESS);

            var response = wordSetService.getWordSets(userDetails, null, null, 0, 20);

            assertThat(response.getSets()).hasSize(3);
        }

        /**
         * Проверяет: фильтр по одному уровню сложности возвращает только наборы этого уровня.
         */
        @Test
        @DisplayName("один уровень difficulty — только этот уровень")
        void filtersByOneDifficulty() {
            createSetWithMeta(Difficulty.BEGINNER, Category.GENERAL);
            createSetWithMeta(Difficulty.INTERMEDIATE, Category.TRAVEL);
            createSetWithMeta(Difficulty.ADVANCED, Category.BUSINESS);

            var response = wordSetService.getWordSets(userDetails, List.of("BEGINNER"), null, 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getDifficulty)
                    .containsExactly("BEGINNER");
        }

        /**
         * Проверяет: фильтр по нескольким уровням difficulty возвращает объединение (OR).
         */
        @Test
        @DisplayName("несколько уровней difficulty — объединение (OR)")
        void filtersByMultipleDifficulties() {
            createSetWithMeta(Difficulty.BEGINNER, Category.GENERAL);
            createSetWithMeta(Difficulty.INTERMEDIATE, Category.TRAVEL);
            createSetWithMeta(Difficulty.ADVANCED, Category.BUSINESS);

            var response = wordSetService.getWordSets(
                    userDetails, List.of("BEGINNER", "ADVANCED"), null, 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getDifficulty)
                    .containsExactlyInAnyOrder("BEGINNER", "ADVANCED");
        }

        /**
         * Проверяет: фильтр по одной категории возвращает только наборы этой категории.
         */
        @Test
        @DisplayName("одна category — только эта категория")
        void filtersByOneCategory() {
            createSetWithMeta(Difficulty.BEGINNER, Category.FOOD);
            createSetWithMeta(Difficulty.BEGINNER, Category.TRAVEL);
            createSetWithMeta(Difficulty.BEGINNER, Category.BUSINESS);

            var response = wordSetService.getWordSets(userDetails, null, List.of("food"), 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getCategory)
                    .containsExactly(Category.FOOD);
        }

        /**
         * Проверяет: фильтр по нескольким категориям возвращает объединение (OR).
         */
        @Test
        @DisplayName("несколько category — объединение (OR)")
        void filtersByMultipleCategories() {
            createSetWithMeta(Difficulty.BEGINNER, Category.FOOD);
            createSetWithMeta(Difficulty.BEGINNER, Category.TRAVEL);
            createSetWithMeta(Difficulty.BEGINNER, Category.BUSINESS);

            var response = wordSetService.getWordSets(
                    userDetails, null, List.of("food", "travel"), 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getCategory)
                    .containsExactlyInAnyOrder(Category.FOOD, Category.TRAVEL);
        }

        /**
         * Проверяет: difficulty и category комбинируются через AND (пересечение).
         */
        @Test
        @DisplayName("difficulty и category — пересечение (AND)")
        void combinesDifficultyAndCategory() {
            createSetWithMeta(Difficulty.BEGINNER, Category.FOOD);       // match
            createSetWithMeta(Difficulty.BEGINNER, Category.TRAVEL);     // match
            createSetWithMeta(Difficulty.ADVANCED, Category.FOOD);       // out (wrong difficulty)
            createSetWithMeta(Difficulty.BEGINNER, Category.BUSINESS);   // out (wrong category)

            var response = wordSetService.getWordSets(
                    userDetails, List.of("BEGINNER"), List.of("food", "travel"), 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getCategory)
                    .containsExactlyInAnyOrder(Category.FOOD, Category.TRAVEL);
        }

        /**
         * Проверяет: невалидные коды difficulty молча отбрасываются, остаются валидные.
         */
        @Test
        @DisplayName("невалидные коды difficulty — дропаются, валидные применяются")
        void ignoresInvalidDifficultyValues() {
            createSetWithMeta(Difficulty.BEGINNER, Category.GENERAL);
            createSetWithMeta(Difficulty.INTERMEDIATE, Category.GENERAL);

            var response = wordSetService.getWordSets(
                    userDetails, List.of("BEGINNER", "FOO", "BAR"), null, 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getDifficulty)
                    .containsExactly("BEGINNER");
        }

        /**
         * Проверяет: все коды difficulty невалидны → фильтр не применяется, возвращаются все.
         */
        @Test
        @DisplayName("все difficulty невалидны — фильтр снимается")
        void returnsAllWhenAllDifficultiesInvalid() {
            createSetWithMeta(Difficulty.BEGINNER, Category.GENERAL);
            createSetWithMeta(Difficulty.INTERMEDIATE, Category.GENERAL);

            var response = wordSetService.getWordSets(
                    userDetails, List.of("FOO", "BAR"), null, 0, 20);

            assertThat(response.getSets()).hasSize(2);
        }

        /**
         * Проверяет: повторяющиеся значения в списке дедуплицируются и не ломают IN-клаузу.
         */
        @Test
        @DisplayName("дубли в difficulty — дедуплицируются")
        void deduplicatesRepeatedValues() {
            createSetWithMeta(Difficulty.BEGINNER, Category.GENERAL);
            createSetWithMeta(Difficulty.ADVANCED, Category.GENERAL);

            var response = wordSetService.getWordSets(
                    userDetails, List.of("BEGINNER", "BEGINNER"), null, 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getDifficulty)
                    .containsExactly("BEGINNER");
        }

        /**
         * Проверяет: пустая строка в category отбрасывается, валидные значения работают.
         */
        @Test
        @DisplayName("пустая строка в category — отбрасывается")
        void ignoresEmptyStringInCategory() {
            createSetWithMeta(Difficulty.BEGINNER, Category.FOOD);
            createSetWithMeta(Difficulty.BEGINNER, Category.TRAVEL);

            var response = wordSetService.getWordSets(
                    userDetails, null, List.of("food", ""), 0, 20);

            assertThat(response.getSets())
                    .extracting(WordSetListResponse.WordSetSummary::getCategory)
                    .containsExactly(Category.FOOD);
        }
    }

    private CatalogWordSetResponse createGlobalSet(List<WordItemRequest> words) {
        CatalogCreateWordSetRequest req = new CatalogCreateWordSetRequest();
        req.setName("Set " + System.nanoTime());
        req.setShortDescription("short");
        req.setStudyLanguage("en");
        req.setNativeLanguage("ru");
        req.setDifficulty(Difficulty.BEGINNER);
        req.setCategory(Category.GENERAL);
        req.setWords(words);
        return catalogWordSetService.createSet(req);
    }

    private CatalogWordSetResponse createSetWithMeta(Difficulty difficulty, Category category) {
        CatalogCreateWordSetRequest req = new CatalogCreateWordSetRequest();
        req.setName("Set " + System.nanoTime());
        req.setShortDescription("short");
        req.setStudyLanguage("en");
        req.setNativeLanguage("ru");
        req.setDifficulty(difficulty);
        req.setCategory(category);
        req.setWords(List.of(item("cat_" + System.nanoTime(), "кот")));
        return catalogWordSetService.createSet(req);
    }

    private WordItemRequest item(String studyLangWord, String userLangWord) {
        WordItemRequest item = new WordItemRequest();
        item.setStudyLangWord(studyLangWord);
        item.setUserLangWord(userLangWord);
        return item;
    }

    private User createAndSaveUser() {
        AuthRequest req = new AuthRequest();
        req.setLogin("wordset_user_" + System.nanoTime());
        req.setEmail("wordset_" + System.nanoTime() + "@test.com");
        req.setPassword("TestPass1!");
        req.setLanguage("ru");
        return userService.createNewUser(req);
    }

    /**
     * Возвращает минимальный MPEG 1.0 Layer III фрейм, достаточный для парсера JLayer.
     */
    private byte[] buildFakeMp3() {
        byte[] frame = new byte[417];
        frame[0] = (byte) 0xFF;
        frame[1] = (byte) 0xFB;
        frame[2] = (byte) 0x90;
        frame[3] = (byte) 0x00;
        return frame;
    }
}
