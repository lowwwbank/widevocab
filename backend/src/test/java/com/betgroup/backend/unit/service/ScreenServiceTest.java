package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.study.MakePairsResponse;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.service.AudioService;
import com.betgroup.backend.service.ScreenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link ScreenService}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ScreenService: юнит-тесты")
class ScreenServiceTest {

    @Mock
    private AudioService audioService;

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
            ScreenService screenService = new ScreenService(audioService, null);

            StudySession session = new StudySession();
            session.setUserId(1L);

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

            ScreenService screenService = new ScreenService(audioService, null);

            StudySession session = new StudySession();
            session.setUserId(1L);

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
}
