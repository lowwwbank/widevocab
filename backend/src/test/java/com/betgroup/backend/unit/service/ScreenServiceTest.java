package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.dtos.study.AddWordListResponse;
import com.betgroup.backend.dtos.study.ListenWordResponse;
import com.betgroup.backend.dtos.study.MakePairsResponse;
import com.betgroup.backend.dtos.study.SpellingInputResponse;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.AudioService;
import com.betgroup.backend.service.DictionaryService;
import com.betgroup.backend.service.ScreenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link ScreenService}.
 * Покрывают формирование батча для экрана добавления слов (флаг hasMoreWords
 * на разных границах: первый/последний/пустой батч), сборку экрана «Составить пары»
 * (структура words/translation, проброс inline-аудио) и формирование экрана
 * «Прослушать слово» (карта букв letters заполняется только при study=ru).
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ScreenService: юнит-тесты")
class ScreenServiceTest {
    private static final int CHOOSE_ANSWER_OPTIONS = 5;
    private static final Long USER_ID = 1L;
    private static final String STUDY_LANG = "en";
    private static final String NATIVE_LANG = "ru";

    @Mock
    private AudioService audioService;

    @Mock
    private DictionaryService dictionaryService;

    private ScreenService screenService;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        screenService = new ScreenService(audioService, dictionaryService, CHOOSE_ANSWER_OPTIONS);
        userDetails = new CustomUserDetails(USER_ID, "test@mail.com", "pass", NATIVE_LANG, STUDY_LANG, Role.USER);
    }

    @Nested
    @DisplayName("getAddWordList")
    class GetAddWordList {

        /**
         * Проверяет, что при наличии слов после текущей страницы ответ содержит hasMoreWords=true.
         */
        @Test
        @DisplayName("возвращает hasMoreWords=true, когда после текущего батча есть слова")
        void returnsHasMoreWordsWhenDictionaryHasNextBatch() {
            List<DictionaryListResponse.DictionaryEntry> entries = List.of(
                    createDictionaryEntry(10L, "cat", "кот"),
                    createDictionaryEntry(20L, "dog", "собака"),
                    createDictionaryEntry(30L, "bird", "птица"),
                    createDictionaryEntry(40L, "fish", "рыба"),
                    createDictionaryEntry(50L, "tree", "дерево")
            );
            when(dictionaryService.getDictionary(0, CHOOSE_ANSWER_OPTIONS, "new", userDetails))
                    .thenReturn(new DictionaryListResponse(6, entries));

            AddWordListResponse response = screenService.getAddWordList(userDetails, "new", 0);

            assertThat(response.isHasMoreWords()).isTrue();
            assertThat(response.getWords())
                    .extracting("wordId", "word", "translation")
                    .containsExactly(
                            tuple(10L, "cat", "кот"),
                            tuple(20L, "dog", "собака"),
                            tuple(30L, "bird", "птица"),
                            tuple(40L, "fish", "рыба"),
                            tuple(50L, "tree", "дерево")
                    );
        }

        /**
         * Проверяет, что на последней странице списка слов ответ содержит hasMoreWords=false.
         */
        @Test
        @DisplayName("возвращает hasMoreWords=false на последнем батче")
        void returnsNoMoreWordsOnLastBatch() {
            List<DictionaryListResponse.DictionaryEntry> entries = List.of(
                    createDictionaryEntry(30L, "bird", "птица"),
                    createDictionaryEntry(40L, "fish", "рыба")
            );
            when(dictionaryService.getDictionary(CHOOSE_ANSWER_OPTIONS, CHOOSE_ANSWER_OPTIONS, "new", userDetails))
                    .thenReturn(new DictionaryListResponse(7, entries));

            AddWordListResponse response = screenService.getAddWordList(userDetails, "new", 1);

            assertThat(response.isHasMoreWords()).isFalse();
            assertThat(response.getWords()).hasSize(2);
        }

        /**
         * Проверяет, что при пустом батче за пределами total ответ содержит hasMoreWords=false:
         * страховка от регрессии, если short-circuit `!entries.isEmpty()` будет вычищен как «избыточный».
         */
        @Test
        @DisplayName("возвращает hasMoreWords=false при пустом батче за пределами total")
        void returnsNoMoreWordsWhenBatchEmpty() {
            when(dictionaryService.getDictionary(CHOOSE_ANSWER_OPTIONS, CHOOSE_ANSWER_OPTIONS, "new", userDetails))
                    .thenReturn(new DictionaryListResponse(3, List.of()));

            AddWordListResponse response = screenService.getAddWordList(userDetails, "new", 1);

            assertThat(response.isHasMoreWords()).isFalse();
            assertThat(response.getWords()).isEmpty();
        }

        /**
         * Проверяет, что при пустом словаре пользователя ответ содержит hasMoreWords=false.
         */
        @Test
        @DisplayName("возвращает hasMoreWords=false при полностью пустом словаре")
        void returnsNoMoreWordsWhenDictionaryEmpty() {
            when(dictionaryService.getDictionary(0, CHOOSE_ANSWER_OPTIONS, "new", userDetails))
                    .thenReturn(new DictionaryListResponse(0, List.of()));

            AddWordListResponse response = screenService.getAddWordList(userDetails, "new", 0);

            assertThat(response.isHasMoreWords()).isFalse();
            assertThat(response.getWords()).isEmpty();
        }
    }

    @Nested
    @DisplayName("getMakePairs")
    class GetMakePairs {

        /**
         * Проверяет, что экран составления пар формирует слова в виде связки {wordId, text},
         * а переводы — отдельным списком той же длины (порядок переводов может быть перемешан).
         */
        @Test
        @DisplayName("возвращает words как список {wordId, text} и отдельный список translation")
        void returnsWordsAsStructuredListAndSeparateTranslations() {
            StudySession session = new StudySession();
            session.setUserId(USER_ID);

            StudyWord first = new StudyWord();
            first.setWordId(100L);
            first.setWord("cell");
            first.setTranslation("клетка");

            StudyWord second = new StudyWord();
            second.setWordId(200L);
            second.setWord("cage");
            second.setTranslation("камера");

            session.getStudyWords().add(first);
            session.getStudyWords().add(second);

            MakePairsResponse response = screenService.getMakePairs(session);
            MakePairsResponse.Pairs pairs = response.getPairs();

            assertThat(pairs.getWords())
                    .extracting(MakePairsResponse.WordItem::getWordId, MakePairsResponse.WordItem::getText)
                    .containsExactly(tuple(100L, "cell"), tuple(200L, "cage"));

            assertThat(pairs.getTranslation())
                    .hasSize(2)
                    .containsExactlyInAnyOrder("клетка", "камера");
        }

        /**
         * Проверяет проброс аудио: для слов с audioId в WordItem кладётся WordAudioDto,
         * для слов без audioId (non-TTS языки) — null.
         */
        @Test
        @DisplayName("прокидывает WordAudioDto для слов с audioId и null для слов без")
        void attachesInlineAudioWhenAudioIdPresent() {
            WordAudio audio = new WordAudio();
            audio.setId(55L);
            audio.setAudioData(new byte[]{1, 2, 3});
            audio.setFormat("mp3");
            audio.setDuration(1.23);
            when(audioService.findById(55L)).thenReturn(audio);

            StudySession session = new StudySession();
            session.setUserId(USER_ID);

            StudyWord withAudio = new StudyWord();
            withAudio.setWordId(100L);
            withAudio.setWord("cell");
            withAudio.setTranslation("клетка");
            withAudio.setAudioId(55L);

            StudyWord withoutAudio = new StudyWord();
            withoutAudio.setWordId(200L);
            withoutAudio.setWord("playa");
            withoutAudio.setTranslation("пляж");

            session.getStudyWords().add(withAudio);
            session.getStudyWords().add(withoutAudio);

            MakePairsResponse response = screenService.getMakePairs(session);

            assertThat(response.getPairs().getWords())
                    .satisfiesExactly(
                            item -> {
                                assertThat(item.getWordId()).isEqualTo(100L);
                                assertThat(item.getAudio()).isNotNull();
                                assertThat(item.getAudio().getId()).isEqualTo(55L);
                                assertThat(item.getAudio().getFormat()).isEqualTo("mp3");
                                assertThat(item.getAudio().getDuration()).isEqualTo(1.23);
                                assertThat(item.getAudio().getAudioData()).containsExactly(1, 2, 3);
                            },
                            item -> {
                                assertThat(item.getWordId()).isEqualTo(200L);
                                assertThat(item.getAudio()).isNull();
                            }
                    );
        }
    }

    @Nested
    @DisplayName("getListenWord")
    class GetListenWord {

        /**
         * Проверяет, что счётчики в карте — multiset вхождений каждой буквы:
         * для «молоко» о=3, остальные по 1.
         */
        @Test
        @DisplayName("при studyLanguage=ru возвращает карту букв для каждого слова")
        void buildsLettersForRussianStudyLanguage() {
            StudySession session = new StudySession();
            session.setUserId(USER_ID);
            session.setStudyLanguage("ru");

            StudyWord word = new StudyWord();
            word.setWordId(100L);
            word.setWord("молоко");
            word.setTranslation("milk");
            session.getStudyWords().add(word);

            ListenWordResponse response = screenService.getListenWord(session);

            assertThat(response.getExercises()).hasSize(1);
            assertThat(response.getExercises().get(0).getLetters())
                    .containsOnly(
                            entry("м", 1),
                            entry("о", 3),
                            entry("л", 1),
                            entry("к", 1)
                    );
        }

        /**
         * Контрактный негатив: letters заполняется только для русской пары.
         */
        @Test
        @DisplayName("при studyLanguage=en поле letters остаётся null")
        void omitsLettersForEnglishStudyLanguage() {
            StudySession session = new StudySession();
            session.setUserId(USER_ID);
            session.setStudyLanguage("en");

            StudyWord cat = new StudyWord();
            cat.setWordId(10L);
            cat.setWord("cat");
            cat.setTranslation("кот");

            StudyWord dog = new StudyWord();
            dog.setWordId(20L);
            dog.setWord("dog");
            dog.setTranslation("собака");

            session.getStudyWords().add(cat);
            session.getStudyWords().add(dog);

            ListenWordResponse response = screenService.getListenWord(session);

            assertThat(response.getExercises())
                    .extracting(ListenWordResponse.Exercise::getLetters)
                    .containsOnlyNulls();
        }

        /**
         * Контрактный негатив на диакритическом языке: study-языки с диакритикой идут
         * той же веткой, что и латинский без диакритики — letters не строится.
         */
        @Test
        @DisplayName("при studyLanguage=de поле letters остаётся null")
        void omitsLettersForGermanStudyLanguage() {
            StudySession session = new StudySession();
            session.setUserId(USER_ID);
            session.setStudyLanguage("de");

            StudyWord uber = new StudyWord();
            uber.setWordId(30L);
            uber.setWord("über");
            uber.setTranslation("over");

            session.getStudyWords().add(uber);

            ListenWordResponse response = screenService.getListenWord(session);

            assertThat(response.getExercises())
                    .extracting(ListenWordResponse.Exercise::getLetters)
                    .containsOnlyNulls();
        }
    }

    @Nested
    @DisplayName("getSpellingInput")
    class GetSpellingInput {

        /**
         * Контракт: для каждого слова в сессии WordLetters.studyLangWord равен
         * StudyWord.word — нужен фронту для локальной позиционной валидации
         * без обращения к бэку до финального submit'а.
         */
        @Test
        @DisplayName("для каждого слова отдаёт studyLangWord равным StudyWord.word")
        void spellingInputReturnsStudyLangWordForEachWord() {
            StudySession session = new StudySession();
            session.setUserId(USER_ID);
            session.setStudyLanguage("en");

            StudyWord book = new StudyWord();
            book.setWordId(10L);
            book.setWord("book");
            book.setTranslation("книга");

            StudyWord apple = new StudyWord();
            apple.setWordId(20L);
            apple.setWord("apple");
            apple.setTranslation("яблоко");

            session.getStudyWords().add(book);
            session.getStudyWords().add(apple);

            SpellingInputResponse response = screenService.getSpellingInput(session);

            assertThat(response.getWords())
                    .extracting(SpellingInputResponse.WordLetters::getWordId,
                            SpellingInputResponse.WordLetters::getStudyLangWord,
                            SpellingInputResponse.WordLetters::getUserLangWord)
                    .containsExactly(
                            tuple(10L, "book", "книга"),
                            tuple(20L, "apple", "яблоко")
                    );
        }
    }

    private DictionaryListResponse.DictionaryEntry createDictionaryEntry(Long wordId, String studyWord, String translation) {
        DictionaryListResponse.DictionaryEntry entry = new DictionaryListResponse.DictionaryEntry();
        entry.setWordId(wordId);
        entry.setLangTo(studyWord);
        entry.setLangFrom(translation);
        return entry;
    }
}
