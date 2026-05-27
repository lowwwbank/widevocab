package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.wordset.WordSetAddResponse;
import com.betgroup.backend.dtos.wordset.WordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.WordSetListResponse;
import com.betgroup.backend.dtos.wordset.WordSetRemoveResponse;
import com.betgroup.backend.entities.Category;
import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.UserWordSet;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.WordSetAlreadyAddedException;
import com.betgroup.backend.exception_handling.WordSetNotAddedException;
import com.betgroup.backend.exception_handling.WordSetNotFoundException;
import com.betgroup.backend.mapper.WordSetMapper;
import com.betgroup.backend.repository.UserWordSetRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import com.betgroup.backend.repository.WordSetRepository;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.AudioCleanupService;
import com.betgroup.backend.service.StudySessionService;
import com.betgroup.backend.service.UserDictionaryStatsService;
import com.betgroup.backend.service.WordSetService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link WordSetService}.
 * Проверяют каталог, детали, добавление и удаление наборов из словаря пользователя.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WordSetService: юнит-тесты")
class WordSetServiceTest {

    @Mock
    private WordSetRepository wordSetRepository;

    @Mock
    private WordSetItemRepository wordSetItemRepository;

    @Mock
    private UserWordSetRepository userWordSetRepository;

    @Mock
    private WordRepository wordRepository;

    @Mock
    private StudySessionService studySessionService;

    @Mock
    private UserDictionaryStatsService userDictionaryStatsService;

    @Mock
    private AudioCleanupService audioCleanupService;

    private WordSetService wordSetService;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        WordSetMapper mapper = Mappers.getMapper(WordSetMapper.class);
        wordSetService = new WordSetService(
                wordSetRepository,
                wordSetItemRepository,
                userWordSetRepository,
                wordRepository,
                studySessionService,
                userDictionaryStatsService,
                audioCleanupService,
                mapper,
                new SimpleMeterRegistry()
        );
        userDetails = new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("getWordSets")
    class GetWordSets {

        /**
         * Проверяет: один валидный difficulty парсится в список из одного enum,
         * в репозиторий уходит {@code List.of(BEGINNER)}, isAdded считается по addedIds.
         */
        @Test
        @DisplayName("один difficulty + addedIds — парсится как List.of(BEGINNER), isAdded выставляется")
        void getWordSetsWithDifficultyAndAddedFlag() {
            WordSet added = buildWordSet(1L);
            WordSet notAdded = buildWordSet(2L);
            Page<WordSet> page = new PageImpl<>(List.of(added, notAdded), PageRequest.of(0, 20), 2);

            when(wordSetRepository.findGlobalSets(
                    eq("en"), eq("ru"), eq(List.of(Difficulty.BEGINNER)), eq(null), any()))
                    .thenReturn(page);

            UserWordSet link = new UserWordSet();
            link.setWordSetId(1L);
            when(userWordSetRepository.findByUserId(1L)).thenReturn(List.of(link));

            WordSetListResponse response = wordSetService.getWordSets(
                    userDetails, List.of("BEGINNER"), null, 0, 20);

            assertThat(response.getSets()).hasSize(2);
            assertThat(response.getSets())
                    .filteredOn(s -> s.getId().equals(1L))
                    .singleElement()
                    .satisfies(s -> assertThat(s.isAdded()).isTrue());
            assertThat(response.getSets())
                    .filteredOn(s -> s.getId().equals(2L))
                    .singleElement()
                    .satisfies(s -> assertThat(s.isAdded()).isFalse());
            assertThat(response.getPagination().getTotalElements()).isEqualTo(2);
        }

        /**
         * Проверяет: все невалидные коды в списке — в репозиторий уходит null (фильтр снят).
         */
        @Test
        @DisplayName("все difficulty невалидны — в репозиторий передаётся null")
        void getWordSetsInvalidDifficultyBecomesNull() {
            Page<WordSet> page = new PageImpl<>(List.of(), PageRequest.of(0, 20), 0);
            when(wordSetRepository.findGlobalSets(
                    anyString(), anyString(), eq(null), eq(null), any()))
                    .thenReturn(page);
            when(userWordSetRepository.findByUserId(1L)).thenReturn(List.of());

            WordSetListResponse response = wordSetService.getWordSets(
                    userDetails, List.of("BANANA"), null, 0, 20);

            assertThat(response.getSets()).isEmpty();
        }
    }

    @Nested
    @DisplayName("getWordSetDetails")
    class GetWordSetDetails {

        /**
         * Проверяет: 404 при несуществующем наборе.
         */
        @Test
        @DisplayName("набор не найден — WordSetNotFoundException")
        void getWordSetDetailsNotFound() {
            when(wordSetRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> wordSetService.getWordSetDetails(userDetails, 99L))
                    .isInstanceOf(WordSetNotFoundException.class);
        }

        /**
         * Проверяет: isInDictionary=true для слов, пересекающихся со словарём.
         */
        @Test
        @DisplayName("isInDictionary верен по одному запросу пересечения")
        void getWordSetDetailsSetsIsInDictionary() {
            WordSet ws = buildWordSet(5L);
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(ws));
            when(userWordSetRepository.existsByUserIdAndWordSetId(1L, 5L)).thenReturn(false);

            WordSetItem cat = buildItem("Cat", "кот");
            WordSetItem dog = buildItem("Dog", "пёс");
            when(wordSetItemRepository.findByWordSetId(5L)).thenReturn(List.of(cat, dog));

            when(wordRepository.findStudyLangWordsIntersecting(
                    eq(1L), eq("en"), eq("ru"), any()))
                    .thenReturn(List.of("cat"));

            WordSetDetailsResponse response = wordSetService.getWordSetDetails(userDetails, 5L);

            assertThat(response.getWords()).hasSize(2);
            assertThat(response.getWords())
                    .filteredOn(w -> "Cat".equals(w.getStudyLangWord()))
                    .singleElement()
                    .satisfies(w -> assertThat(w.isInDictionary()).isTrue());
            assertThat(response.getWords())
                    .filteredOn(w -> "Dog".equals(w.getStudyLangWord()))
                    .singleElement()
                    .satisfies(w -> assertThat(w.isInDictionary()).isFalse());
            assertThat(response.isAdded()).isFalse();
        }
    }

    @Nested
    @DisplayName("addSetToDictionary")
    class AddSetToDictionary {

        /**
         * Проверяет: 404 при несуществующем наборе.
         */
        @Test
        @DisplayName("набор не найден — WordSetNotFoundException")
        void addSetNotFound() {
            when(wordSetRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> wordSetService.addSetToDictionary(userDetails, 99L))
                    .isInstanceOf(WordSetNotFoundException.class);
        }

        /**
         * Проверяет: 409 при уже добавленном наборе.
         */
        @Test
        @DisplayName("набор уже добавлен — WordSetAlreadyAddedException")
        void addSetAlreadyAdded() {
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(buildWordSet(5L)));
            when(userWordSetRepository.existsByUserIdAndWordSetId(1L, 5L)).thenReturn(true);

            assertThatThrownBy(() -> wordSetService.addSetToDictionary(userDetails, 5L))
                    .isInstanceOf(WordSetAlreadyAddedException.class);
        }

        /**
         * Проверяет: новое слово сохраняется с wordSetId, дубликат пропускается.
         */
        @Test
        @DisplayName("дубликат пропускается, новое слово сохраняется с wordSetId и shared audio")
        void addSetSkipsDuplicatesAndSavesNew() {
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(buildWordSet(5L)));
            when(userWordSetRepository.existsByUserIdAndWordSetId(1L, 5L)).thenReturn(false);

            WordAudio sharedAudio = new WordAudio();
            sharedAudio.setId(100L);
            WordSetItem cat = buildItem("cat", "кот");
            cat.setAudio(sharedAudio);
            WordSetItem dog = buildItem("dog", "пёс");
            when(wordSetItemRepository.findByWordSetId(5L)).thenReturn(List.of(cat, dog));

            // cat уже в словаре (дубликат), dog отсутствует
            when(wordRepository.findStudyWord(1L, "cat", "en", "ru"))
                    .thenReturn(Optional.of(new Word()));
            when(wordRepository.findStudyWord(1L, "dog", "en", "ru"))
                    .thenReturn(Optional.empty());

            WordSetAddResponse response = wordSetService.addSetToDictionary(userDetails, 5L);

            assertThat(response.isOk()).isTrue();
            assertThat(response.getAddedCount()).isEqualTo(1);
            assertThat(response.getSkippedDuplicates()).isEqualTo(1);

            verify(wordRepository, times(1)).save(any(Word.class));
            verify(userWordSetRepository, times(1)).save(any(UserWordSet.class));
        }
    }

    @Nested
    @DisplayName("removeSetFromDictionary")
    class RemoveSetFromDictionary {

        /**
         * Проверяет: 404 при несуществующем наборе.
         */
        @Test
        @DisplayName("набор не найден — WordSetNotFoundException")
        void removeSetNotFound() {
            when(wordSetRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> wordSetService.removeSetFromDictionary(userDetails, 99L))
                    .isInstanceOf(WordSetNotFoundException.class);
        }

        /**
         * Проверяет: 409 если набор не был добавлен пользователем.
         */
        @Test
        @DisplayName("набор не был добавлен — WordSetNotAddedException")
        void removeSetNotAdded() {
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(buildWordSet(5L)));
            when(userWordSetRepository.findByUserIdAndWordSetId(1L, 5L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> wordSetService.removeSetFromDictionary(userDetails, 5L))
                    .isInstanceOf(WordSetNotAddedException.class);
        }

        /**
         * Проверяет: happy path — слова удаляются, audio чистится, user_word_set удаляется.
         */
        @Test
        @DisplayName("удаление слов, очистка audio, удаление связи — без сессии")
        void removeSetDeletesWordsAndCleansAudio() {
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(buildWordSet(5L)));
            UserWordSet link = new UserWordSet();
            when(userWordSetRepository.findByUserIdAndWordSetId(1L, 5L)).thenReturn(Optional.of(link));

            Word w1 = buildUserWord(11L, 100L);
            Word w2 = buildUserWord(12L, 101L);
            when(wordRepository.findByUserIdAndWordSetId(1L, 5L)).thenReturn(List.of(w1, w2));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.empty());

            WordSetRemoveResponse response = wordSetService.removeSetFromDictionary(userDetails, 5L);

            assertThat(response.isOk()).isTrue();
            assertThat(response.getRemovedCount()).isEqualTo(2);
            verify(wordRepository).delete(w1);
            verify(wordRepository).delete(w2);
            verify(audioCleanupService).deleteIfOrphaned(100L);
            verify(audioCleanupService).deleteIfOrphaned(101L);
            verify(userWordSetRepository).delete(link);
            verify(studySessionService, never()).remove(any());
        }

        /**
         * Проверяет: если слова из набора в активной сессии — сессия сбрасывается.
         */
        @Test
        @DisplayName("слова в активной сессии — сессия сбрасывается")
        void removeSetResetsSessionOnOverlap() {
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(buildWordSet(5L)));
            UserWordSet link = new UserWordSet();
            when(userWordSetRepository.findByUserIdAndWordSetId(1L, 5L)).thenReturn(Optional.of(link));

            Word w1 = buildUserWord(11L, null);
            when(wordRepository.findByUserIdAndWordSetId(1L, 5L)).thenReturn(List.of(w1));

            StudySession session = new StudySession();
            StudyWord sw = new StudyWord();
            sw.setWordId(11L);
            session.setStudyWords(List.of(sw));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));

            wordSetService.removeSetFromDictionary(userDetails, 5L);

            verify(studySessionService).remove(1L);
        }

        /**
         * Проверяет: сессия существует, но слов из набора в ней нет — не сбрасывается.
         */
        @Test
        @DisplayName("сессия без слов набора — не сбрасывается")
        void removeSetKeepsSessionWithoutOverlap() {
            when(wordSetRepository.findById(5L)).thenReturn(Optional.of(buildWordSet(5L)));
            UserWordSet link = new UserWordSet();
            when(userWordSetRepository.findByUserIdAndWordSetId(1L, 5L)).thenReturn(Optional.of(link));

            Word w1 = buildUserWord(11L, null);
            when(wordRepository.findByUserIdAndWordSetId(1L, 5L)).thenReturn(List.of(w1));

            StudySession session = new StudySession();
            StudyWord sw = new StudyWord();
            sw.setWordId(77L);
            session.setStudyWords(List.of(sw));
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));

            wordSetService.removeSetFromDictionary(userDetails, 5L);

            verify(studySessionService, never()).remove(any());
        }
    }

    private WordSet buildWordSet(Long id) {
        WordSet ws = new WordSet();
        ws.setId(id);
        ws.setName("Set " + id);
        ws.setShortDescription("short");
        ws.setStudyLanguage("en");
        ws.setNativeLanguage("ru");
        ws.setDifficulty(Difficulty.BEGINNER);
        ws.setCategory(Category.GENERAL);
        ws.setWordCount(0);
        ws.setCreatedAt(Instant.now());
        ws.setItems(new ArrayList<>());
        return ws;
    }

    private WordSetItem buildItem(String studyLangWord, String userLangWord) {
        WordSetItem item = new WordSetItem();
        item.setStudyLangWord(studyLangWord);
        item.setUserLangWord(userLangWord);
        return item;
    }

    private Word buildUserWord(Long id, Long audioId) {
        Word w = new Word();
        w.setId(id);
        w.setUserId(1L);
        w.setStatus(WordStatus.NEW);
        if (audioId != null) {
            WordAudio audio = new WordAudio();
            audio.setId(audioId);
            w.setWordAudio(audio);
        }
        return w;
    }
}
