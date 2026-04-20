package com.betgroup.backend.unit.service;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.service.LocaleService;
import com.betgroup.backend.service.WordAudioService;
import com.betgroup.backend.service.YandexApiService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link WordAudioService}.
 * Проверяют логику ленивой подгрузки аудио через {@code ensureAudio}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WordAudioService: юнит-тесты")
class WordAudioServiceTest {

    @Mock
    private YandexApiService yandexApiService;

    @Mock
    private WordRepository wordRepository;

    @Mock
    private AudioRepository audioRepository;

    @Mock
    private LocaleService localeService;

    private WordAudioService wordAudioService;

    @BeforeEach
    void setUp() {
        wordAudioService = spy(new WordAudioService(yandexApiService, wordRepository, audioRepository, localeService, new SimpleMeterRegistry()));
    }

    @Nested
    @DisplayName("ensureAudio")
    class EnsureAudio {

        /**
         * Проверяет ранний возврат: у слова уже есть аудио, Yandex и БД не затрагиваются.
         */
        @Test
        @DisplayName("у слова есть аудио — возвращает существующее без обращений к Yandex и БД")
        void ensureAudioReturnsExistingWhenPresent() {
            WordAudio existingAudio = new WordAudio();
            existingAudio.setId(42L);
            Word word = createWord("cat");
            word.setWordAudio(existingAudio);

            WordAudio result = wordAudioService.ensureAudio(word);

            assertThat(result).isSameAs(existingAudio);
            verifyNoInteractions(yandexApiService);
            verify(wordRepository, never()).save(any());
        }

        /**
         * Проверяет, что при отсутствии аудио метод синтезирует через Yandex,
         * прикрепляет к слову и сохраняет слово в репозитории.
         */
        @Test
        @DisplayName("у слова нет аудио — синтезирует через Yandex и сохраняет слово")
        void ensureAudioGeneratesAndSavesWhenNull() {
            Word word = createWord("cat");
            word.setWordAudio(null);
            word.setStudyLanguage("en");
            when(localeService.hasBackendTts("en")).thenReturn(true);

            WordAudio generated = new WordAudio();
            generated.setId(99L);
            generated.setFormat("mp3");
            doReturn(generated).when(wordAudioService).getAudio("cat", "en");
            when(audioRepository.save(generated)).thenReturn(generated);

            WordAudio result = wordAudioService.ensureAudio(word);

            assertThat(result).isSameAs(generated);
            assertThat(word.getWordAudio()).isSameAs(generated);
            verify(audioRepository).save(generated);
            verify(wordRepository).save(word);
        }
    }

    private Word createWord(String studyLangWord) {
        Word word = new Word();
        word.setId(1L);
        word.setUserId(1L);
        word.setStudyLangWord(studyLangWord);
        word.setUserLangWord("перевод");
        word.setStudyLanguage("en");
        word.setNativeLanguage("ru");
        word.setStatus(WordStatus.NEW);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());
        return word;
    }
}
