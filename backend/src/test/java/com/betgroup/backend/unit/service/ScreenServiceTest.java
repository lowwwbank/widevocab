package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.study.MakePairsResponse;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.service.ScreenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Юнит-тесты для {@link ScreenService}.
 */
@DisplayName("ScreenService: юнит-тесты")
class ScreenServiceTest {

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
            ScreenService screenService = new ScreenService(null, null);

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
    }
}
