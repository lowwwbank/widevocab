package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest.WordItemRequest;
import com.betgroup.backend.dtos.wordset.CatalogUpdateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDeleteResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetListResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetResponse;
import com.betgroup.backend.entities.Category;
import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.WordSetNotFoundException;
import com.betgroup.backend.mapper.CatalogWordSetMapper;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.UserWordSetRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import com.betgroup.backend.repository.WordSetRepository;
import com.betgroup.backend.service.AudioCleanupService;
import com.betgroup.backend.service.CatalogWordSetService;
import com.betgroup.backend.service.LocaleService;
import com.betgroup.backend.service.WordAudioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link CatalogWordSetService}.
 * Проверяют админские операции: создание, обновление, удаление наборов слов.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CatalogWordSetService: юнит-тесты")
class CatalogWordSetServiceTest {

    @Mock
    private WordSetRepository wordSetRepository;

    @Mock
    private WordSetItemRepository wordSetItemRepository;

    @Mock
    private UserWordSetRepository userWordSetRepository;

    @Mock
    private AudioRepository audioRepository;

    @Mock
    private WordAudioService wordAudioService;

    @Mock
    private LocaleService localeService;

    @Mock
    private AudioCleanupService audioCleanupService;

    private CatalogWordSetService catalogWordSetService;

    @BeforeEach
    void setUp() {
        CatalogWordSetMapper mapper = Mappers.getMapper(CatalogWordSetMapper.class);
        catalogWordSetService = new CatalogWordSetService(
                wordSetRepository,
                wordSetItemRepository,
                userWordSetRepository,
                audioRepository,
                wordAudioService,
                localeService,
                audioCleanupService,
                mapper
        );
    }

    @Nested
    @DisplayName("createSet")
    class CreateSet {

        /**
         * Проверяет создание набора на TTS-языке: синтез аудио для каждого слова.
         */
        @Test
        @DisplayName("TTS-язык (en→ru) — синтезирует аудио для каждого слова")
        void createSetTtsLanguageSynthesizesAudio() {
            when(localeService.isStudyLanguageSupported("en")).thenReturn(true);
            when(localeService.isNativeLanguageSupported("ru")).thenReturn(true);
            when(localeService.hasBackendTts("en")).thenReturn(true);

            WordAudio catAudio = new WordAudio();
            catAudio.setId(1L);
            WordAudio dogAudio = new WordAudio();
            dogAudio.setId(2L);
            when(wordAudioService.getAudio("cat", "en")).thenReturn(catAudio);
            when(wordAudioService.getAudio("dog", "en")).thenReturn(dogAudio);
            when(audioRepository.save(catAudio)).thenReturn(catAudio);
            when(audioRepository.save(dogAudio)).thenReturn(dogAudio);

            when(wordSetRepository.save(any(WordSet.class))).thenAnswer(inv -> {
                WordSet ws = inv.getArgument(0);
                ws.setId(100L);
                return ws;
            });

            CatalogCreateWordSetRequest request = buildCreateRequest("en", "ru",
                    List.of(wordItem("cat", "кот"), wordItem("dog", "пёс")));

            CatalogWordSetResponse response = catalogWordSetService.createSet(request);

            assertThat(response.getId()).isEqualTo(100L);
            assertThat(response.getWordCount()).isEqualTo(2);
            verify(wordAudioService).getAudio("cat", "en");
            verify(wordAudioService).getAudio("dog", "en");
            verify(audioRepository, times(2)).save(any(WordAudio.class));
        }

        /**
         * Проверяет создание набора на non-TTS языке: аудио не синтезируется.
         */
        @Test
        @DisplayName("non-TTS язык (es→ru) — аудио не синтезируется")
        void createSetNonTtsLanguageSkipsAudio() {
            when(localeService.isStudyLanguageSupported("es")).thenReturn(true);
            when(localeService.isNativeLanguageSupported("ru")).thenReturn(true);
            when(localeService.hasBackendTts("es")).thenReturn(false);

            when(wordSetRepository.save(any(WordSet.class))).thenAnswer(inv -> {
                WordSet ws = inv.getArgument(0);
                ws.setId(101L);
                return ws;
            });

            CatalogCreateWordSetRequest request = buildCreateRequest("es", "ru",
                    List.of(wordItem("gato", "кот")));

            catalogWordSetService.createSet(request);

            verify(wordAudioService, never()).getAudio(any(), any());
            verify(audioRepository, never()).save(any(WordAudio.class));
        }

        /**
         * Проверяет: native == study — UnsupportedLanguageException.
         */
        @Test
        @DisplayName("native == study — UnsupportedLanguageException")
        void createSetSameLanguagesThrows() {
            when(localeService.isStudyLanguageSupported("en")).thenReturn(true);
            when(localeService.isNativeLanguageSupported("en")).thenReturn(true);

            CatalogCreateWordSetRequest request = buildCreateRequest("en", "en",
                    List.of(wordItem("cat", "cat")));

            assertThatThrownBy(() -> catalogWordSetService.createSet(request))
                    .isInstanceOf(UnsupportedLanguageException.class);
        }

        /**
         * Проверяет: неподдерживаемый изучаемый язык — UnsupportedLanguageException.
         */
        @Test
        @DisplayName("неподдерживаемый studyLanguage — UnsupportedLanguageException")
        void createSetUnsupportedStudyLanguage() {
            when(localeService.isStudyLanguageSupported("zz")).thenReturn(false);

            CatalogCreateWordSetRequest request = buildCreateRequest("zz", "ru",
                    List.of(wordItem("abc", "def")));

            assertThatThrownBy(() -> catalogWordSetService.createSet(request))
                    .isInstanceOf(UnsupportedLanguageException.class);
        }
    }

    @Nested
    @DisplayName("updateSet")
    class UpdateSet {

        /**
         * Проверяет: id не найден — WordSetNotFoundException.
         */
        @Test
        @DisplayName("набор не найден — WordSetNotFoundException")
        void updateSetNotFoundThrows() {
            when(wordSetRepository.findById(99L)).thenReturn(Optional.empty());

            CatalogUpdateWordSetRequest request = new CatalogUpdateWordSetRequest();
            request.setName("new name");

            assertThatThrownBy(() -> catalogWordSetService.updateSet(99L, request))
                    .isInstanceOf(WordSetNotFoundException.class);
        }

        /**
         * Проверяет: частичное обновление только метаданных — слова не трогаются.
         */
        @Test
        @DisplayName("обновление метаданных без words — items не меняются")
        void updateSetMetadataOnlyDoesNotTouchItems() {
            WordSet existing = buildExistingWordSet(5L);
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(existing));
            when(wordSetRepository.save(any(WordSet.class))).thenAnswer(inv -> inv.getArgument(0));

            CatalogUpdateWordSetRequest request = new CatalogUpdateWordSetRequest();
            request.setName("Updated Name");

            CatalogWordSetResponse response = catalogWordSetService.updateSet(5L, request);

            assertThat(existing.getName()).isEqualTo("Updated Name");
            verify(audioCleanupService, never()).deleteIfOrphaned(any());
            assertThat(response.getWordCount()).isEqualTo(existing.getWordCount());
        }

        /**
         * Проверяет: full replace — старые audio чистятся, новые синтезируются.
         */
        @Test
        @DisplayName("обновление с words — старые аудио чистятся, новые синтезируются")
        void updateSetWithWordsReplacesItemsAndCleansOldAudio() {
            WordSet existing = buildExistingWordSet(5L);
            existing.setStudyLanguage("en");
            WordAudio oldAudio = new WordAudio();
            oldAudio.setId(77L);
            WordSetItem oldItem = new WordSetItem();
            oldItem.setStudyLangWord("old");
            oldItem.setUserLangWord("old");
            oldItem.setAudio(oldAudio);
            oldItem.setWordSet(existing);
            existing.getItems().add(oldItem);

            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(existing));
            when(wordSetRepository.save(any(WordSet.class))).thenAnswer(inv -> inv.getArgument(0));
            when(localeService.hasBackendTts("en")).thenReturn(true);

            WordAudio newAudio = new WordAudio();
            newAudio.setId(88L);
            when(wordAudioService.getAudio("new", "en")).thenReturn(newAudio);
            when(audioRepository.save(newAudio)).thenReturn(newAudio);

            CatalogUpdateWordSetRequest request = new CatalogUpdateWordSetRequest();
            request.setWords(List.of(wordItem("new", "новый")));

            catalogWordSetService.updateSet(5L, request);

            verify(audioCleanupService).deleteIfOrphaned(77L);
            verify(audioRepository).save(newAudio);
            assertThat(existing.getWordCount()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("getWordSetDetails")
    class GetWordSetDetails {

        /**
         * Проверяет: id не найден — WordSetNotFoundException.
         */
        @Test
        @DisplayName("набор не найден — WordSetNotFoundException")
        void getDetailsNotFoundThrows() {
            when(wordSetRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> catalogWordSetService.getWordSetDetails(99L))
                    .isInstanceOf(WordSetNotFoundException.class);
        }

        /**
         * Проверяет: слова возвращаются в порядке repository (id ASC = порядок вставки),
         * position совпадает с индексом, usersCount корректный.
         */
        @Test
        @DisplayName("детали: слова в порядке вставки, position = index, usersCount корректный")
        void getDetailsReturnsWordsInOrderAndUsersCount() {
            WordSet existing = buildExistingWordSet(12L);
            existing.setFullDescription("full description");

            WordSetItem firstItem = buildWordSetItem("apple", "яблоко");
            firstItem.setId(1L);
            WordSetItem secondItem = buildWordSetItem("banana", "банан");
            secondItem.setId(2L);
            WordSetItem thirdItem = buildWordSetItem("cherry", "вишня");
            thirdItem.setId(3L);

            when(wordSetRepository.findById(12L)).thenReturn(Optional.of(existing));
            when(wordSetItemRepository.findByWordSetId(12L))
                    .thenReturn(List.of(firstItem, secondItem, thirdItem));
            when(userWordSetRepository.countByWordSetId(12L)).thenReturn(7L);

            CatalogWordSetDetailsResponse response = catalogWordSetService.getWordSetDetails(12L);

            assertThat(response.getId()).isEqualTo(12L);
            assertThat(response.getFullDescription()).isEqualTo("full description");
            assertThat(response.getUsersCount()).isEqualTo(7L);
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
    @DisplayName("getAllSets")
    class GetAllSets {

        /**
         * Проверяет, что shortDescription с непустым значением корректно прокидывается в Summary.
         */
        @Test
        @DisplayName("shortDescription со значением попадает в Summary")
        void getAllSetsMapsShortDescription() {
            WordSet wordSet = buildExistingWordSet(15L);
            wordSet.setShortDescription("Краткое описание для карточки");

            Pageable pageable = PageRequest.of(0, 10);
            when(wordSetRepository.findAllGlobal(pageable))
                    .thenReturn(new PageImpl<>(List.of(wordSet), pageable, 1));
            when(userWordSetRepository.countByWordSetId(15L)).thenReturn(0L);

            CatalogWordSetListResponse response = catalogWordSetService.getAllSets(0, 10);

            assertThat(response.getSets()).singleElement()
                    .satisfies(summary -> {
                        assertThat(summary.getId()).isEqualTo(15L);
                        assertThat(summary.getShortDescription()).isEqualTo("Краткое описание для карточки");
                    });
        }

        /**
         * Проверяет, что null shortDescription пробрасывается без ошибок и без подмены значения.
         */
        @Test
        @DisplayName("shortDescription = null пробрасывается как null")
        void getAllSetsMapsNullShortDescription() {
            WordSet wordSet = buildExistingWordSet(16L);
            wordSet.setShortDescription(null);

            Pageable pageable = PageRequest.of(0, 10);
            when(wordSetRepository.findAllGlobal(pageable))
                    .thenReturn(new PageImpl<>(List.of(wordSet), pageable, 1));
            when(userWordSetRepository.countByWordSetId(16L)).thenReturn(0L);

            CatalogWordSetListResponse response = catalogWordSetService.getAllSets(0, 10);

            assertThat(response.getSets()).singleElement()
                    .satisfies(summary -> assertThat(summary.getShortDescription()).isNull());
        }
    }

    @Nested
    @DisplayName("deleteSet")
    class DeleteSet {

        /**
         * Проверяет: id не найден — WordSetNotFoundException.
         */
        @Test
        @DisplayName("набор не найден — WordSetNotFoundException")
        void deleteSetNotFoundThrows() {
            when(wordSetRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> catalogWordSetService.deleteSet(99L))
                    .isInstanceOf(WordSetNotFoundException.class);
        }

        /**
         * Проверяет: удаление с очисткой аудио и подсчётом затронутых пользователей.
         */
        @Test
        @DisplayName("удаление: возвращает affectedUsers и чистит аудио")
        void deleteSetReturnsAffectedUsersAndCleansAudio() {
            WordSet existing = buildExistingWordSet(7L);
            WordAudio a1 = new WordAudio();
            a1.setId(11L);
            WordSetItem item = new WordSetItem();
            item.setAudio(a1);
            existing.getItems().add(item);

            when(wordSetRepository.findById(7L)).thenReturn(Optional.of(existing));
            when(userWordSetRepository.countByWordSetId(7L)).thenReturn(3L);

            CatalogWordSetDeleteResponse response = catalogWordSetService.deleteSet(7L);

            assertThat(response.isOk()).isTrue();
            assertThat(response.getAffectedUsers()).isEqualTo(3);
            verify(wordSetRepository).delete(existing);
            verify(audioCleanupService).deleteIfOrphaned(11L);
        }
    }

    private CatalogCreateWordSetRequest buildCreateRequest(String studyLang, String nativeLang, List<WordItemRequest> words) {
        CatalogCreateWordSetRequest request = new CatalogCreateWordSetRequest();
        request.setName("Test");
        request.setShortDescription("desc");
        request.setStudyLanguage(studyLang);
        request.setNativeLanguage(nativeLang);
        request.setDifficulty(Difficulty.BEGINNER);
        request.setCategory(Category.GENERAL);
        request.setWords(words);
        return request;
    }

    private WordItemRequest wordItem(String studyLangWord, String userLangWord) {
        WordItemRequest request = new WordItemRequest();
        request.setStudyLangWord(studyLangWord);
        request.setUserLangWord(userLangWord);
        return request;
    }

    private WordSetItem buildWordSetItem(String studyLangWord, String userLangWord) {
        WordSetItem item = new WordSetItem();
        item.setStudyLangWord(studyLangWord);
        item.setUserLangWord(userLangWord);
        return item;
    }

    private WordSet buildExistingWordSet(Long id) {
        WordSet ws = new WordSet();
        ws.setId(id);
        ws.setName("Old");
        ws.setShortDescription("old desc");
        ws.setStudyLanguage("en");
        ws.setNativeLanguage("ru");
        ws.setDifficulty(Difficulty.BEGINNER);
        ws.setCategory(Category.GENERAL);
        ws.setWordCount(0);
        ws.setCreatedAt(Instant.now());
        ws.setItems(new ArrayList<>());
        return ws;
    }
}
