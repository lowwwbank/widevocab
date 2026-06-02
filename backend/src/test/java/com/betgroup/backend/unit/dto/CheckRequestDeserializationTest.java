package com.betgroup.backend.unit.dto;

import com.betgroup.backend.dtos.study.check_request.ChooseAnswerCheckRequest;
import com.betgroup.backend.dtos.study.check_request.ListenWordCheckRequest;
import com.betgroup.backend.dtos.study.check_request.MakePairsCheckRequest;
import com.betgroup.backend.dtos.study.check_request.SpellingInputCheckRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Контракт десериализации check-запросов: плоское поле {@code mistakeCount}
 * читается, если передано, и дефолтится в 0, если отсутствует (backward-compat —
 * виджеты кроме SpellingInput его не шлют).
 */
@DisplayName("Check-DTO: десериализация mistakeCount")
class CheckRequestDeserializationTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    @DisplayName("ChooseAnswer: mistakeCount читается, если передан")
    void chooseAnswerReadsMistakeCount() throws Exception {
        ChooseAnswerCheckRequest req = mapper.readValue(
                "{\"wordId\":10,\"selectedOptions\":\"кот\",\"mistakeCount\":3}",
                ChooseAnswerCheckRequest.class);

        assertThat(req.getWordId()).isEqualTo(10L);
        assertThat(req.getMistakeCount()).isEqualTo(3);
    }

    @Test
    @DisplayName("ChooseAnswer: без поля mistakeCount → дефолт 0")
    void chooseAnswerDefaultsMistakeCountToZero() throws Exception {
        ChooseAnswerCheckRequest req = mapper.readValue(
                "{\"wordId\":10,\"selectedOptions\":\"кот\"}",
                ChooseAnswerCheckRequest.class);

        assertThat(req.getMistakeCount()).isZero();
    }

    @Test
    @DisplayName("SpellingInput: mistakeCount читается (единственная клиентская точка)")
    void spellingInputReadsMistakeCount() throws Exception {
        SpellingInputCheckRequest req = mapper.readValue(
                "{\"wordId\":10,\"text\":\"book\",\"mistakeCount\":2}",
                SpellingInputCheckRequest.class);

        assertThat(req.getText()).isEqualTo("book");
        assertThat(req.getMistakeCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("ListenWord / MakePairs: без поля → дефолт 0")
    void otherRequestsDefaultMistakeCountToZero() throws Exception {
        ListenWordCheckRequest listen = mapper.readValue(
                "{\"wordId\":10,\"text\":\"book\"}", ListenWordCheckRequest.class);
        MakePairsCheckRequest pairs = mapper.readValue(
                "{\"wordId\":10,\"translation\":\"кот\"}", MakePairsCheckRequest.class);

        assertThat(listen.getMistakeCount()).isZero();
        assertThat(pairs.getMistakeCount()).isZero();
    }
}
