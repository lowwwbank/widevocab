package com.betgroup.backend.unit.controller;

import com.betgroup.backend.controllers.DictionaryController;
import com.betgroup.backend.dtos.*;
import com.betgroup.backend.exception_handling.GlobalExceptionHandler;
import com.betgroup.backend.exception_handling.WordExampleNotFoundException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.security.CustomUserDetailsService;
import com.betgroup.backend.service.DictionaryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web-slice тесты для {@link DictionaryController}.
 * Проверяют корректность маршрутизации, парсинг path variable wordId
 * и обработку ошибок через {@link GlobalExceptionHandler}.
 */
@WebMvcTest(DictionaryController.class)
@DisplayName("DictionaryController: web-slice тесты")
class DictionaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DictionaryService dictionaryService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private MessageSource messageSource;

    private static final Long WORD_ID = 42L;

    private static CustomUserDetails testUser() {
        return new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("GET /api/dictionary/list")
    class GetDictionaryList {

        /**
         * Проверяет, что эндпоинт корректно парсит параметры пагинации и возвращает 200.
         */
        @Test
        @DisplayName("валидные параметры — 200 OK")
        void getDictionaryListReturns200() throws Exception {
            DictionaryListResponse response = new DictionaryListResponse();
            response.setDictionary(List.of());
            response.setTotal(0);

            when(dictionaryService.getDictionary(eq(0), eq(10), eq("status"), any(CustomUserDetails.class)))
                    .thenReturn(response);

            mockMvc.perform(get("/api/dictionary/list")
                            .param("offset", "0")
                            .param("limit", "10")
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.total").value(0))
                    .andExpect(jsonPath("$.dictionary").isArray());
        }
    }

    @Nested
    @DisplayName("DELETE /api/dictionary/word/{wordId}")
    class DeleteWord {

        /**
         * Проверяет, что wordId корректно парсится из path variable.
         */
        @Test
        @DisplayName("wordId в path — 200 OK при успешном удалении")
        void deleteWordByPathVariable() throws Exception {
            when(dictionaryService.deleteWord(any(CustomUserDetails.class), eq(WORD_ID), any(Locale.class)))
                    .thenReturn(ResponseEntity.ok(new SuccessApiResponse(true, "Удалено")));

            mockMvc.perform(delete("/api/dictionary/word/{wordId}", WORD_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        /**
         * Проверяет, что при несуществующем wordId сервис возвращает bad request.
         */
        @Test
        @DisplayName("несуществующий wordId — 400 Bad Request")
        void deleteWordNotFound() throws Exception {
            when(dictionaryService.deleteWord(any(CustomUserDetails.class), eq(999L), any(Locale.class)))
                    .thenReturn(ResponseEntity.badRequest().body(new SuccessApiResponse(false, "Не найдено")));

            mockMvc.perform(delete("/api/dictionary/word/{wordId}", 999L)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false));
        }
    }

    @Nested
    @DisplayName("GET /api/dictionary/word/{wordId}/examples")
    class GetWordExamples {

        /**
         * Проверяет, что wordId из path передаётся в сервис и возвращаются примеры.
         */
        @Test
        @DisplayName("wordId в path — 200 OK с примерами")
        void getWordExamplesByPathVariable() throws Exception {
            WordExamplesDto dto = new WordExamplesDto();
            WordExamplesDto.Example example = new WordExamplesDto.Example();
            example.setId("1");
            example.setText("The cat is here.");
            example.setTranslation("Кот тут.");
            dto.setExamples(List.of(example));

            when(dictionaryService.getWordExamples(any(CustomUserDetails.class), eq(WORD_ID)))
                    .thenReturn(ResponseEntity.ok(dto));

            mockMvc.perform(get("/api/dictionary/word/{wordId}/examples", WORD_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.examples").isArray())
                    .andExpect(jsonPath("$.examples[0].text").value("The cat is here."));
        }

        /**
         * Проверяет, что при доступе к чужому wordId возвращается 404.
         */
        @Test
        @DisplayName("чужой wordId — 404 через WordNotFoundException")
        void getWordExamplesForeignWordReturns404() throws Exception {
            when(dictionaryService.getWordExamples(any(CustomUserDetails.class), eq(WORD_ID)))
                    .thenThrow(new WordNotFoundException());
            when(messageSource.getMessage(eq("error.word.not.found"), isNull(), any(Locale.class)))
                    .thenReturn("Слово не найдено");

            mockMvc.perform(get("/api/dictionary/word/{wordId}/examples", WORD_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser())))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST /api/dictionary/word/{wordId}/examples")
    class AddWordExample {

        /**
         * Проверяет, что wordId из path передаётся в сервис и пример добавляется.
         */
        @Test
        @DisplayName("wordId в path + body — 200 OK с добавленным примером")
        void addWordExampleByPathVariable() throws Exception {
            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setId("5");
            exampleDto.setText("The cat sleeps.");

            when(dictionaryService.addWordExample(any(CustomUserDetails.class), eq(WORD_ID), any(WordExamplesDto.Example.class)))
                    .thenReturn(ResponseEntity.ok(exampleDto));

            WordExamplesDto.Example requestBody = new WordExamplesDto.Example();
            requestBody.setText("The cat sleeps.");

            mockMvc.perform(post("/api/dictionary/word/{wordId}/examples", WORD_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody))
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("5"))
                    .andExpect(jsonPath("$.text").value("The cat sleeps."));
        }

        /**
         * Проверяет, что при доступе к чужому wordId возвращается 404.
         */
        @Test
        @DisplayName("чужой wordId — 404 через WordNotFoundException")
        void addWordExampleForeignWordReturns404() throws Exception {
            when(dictionaryService.addWordExample(any(CustomUserDetails.class), eq(WORD_ID), any(WordExamplesDto.Example.class)))
                    .thenThrow(new WordNotFoundException());
            when(messageSource.getMessage(eq("error.word.not.found"), isNull(), any(Locale.class)))
                    .thenReturn("Слово не найдено");

            WordExamplesDto.Example requestBody = new WordExamplesDto.Example();
            requestBody.setText("Example");

            mockMvc.perform(post("/api/dictionary/word/{wordId}/examples", WORD_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody))
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /api/dictionary/word/{wordId}/examples/{exampleId}")
    class DeleteWordExample {

        private static final Long EXAMPLE_ID = 5L;

        /**
         * Единственный DELETE-эндпоинт в файле с двумя path-аргументами — фиксируем,
         * что Spring биндит wordId и exampleId в правильном порядке (не путает позиции).
         */
        @Test
        @DisplayName("wordId + exampleId в path — 200 OK при успешном удалении")
        void deleteExampleReturns200OnSuccess() throws Exception {
            when(dictionaryService.deleteWordExample(
                    any(CustomUserDetails.class), eq(WORD_ID), eq(EXAMPLE_ID), any(Locale.class)))
                    .thenReturn(ResponseEntity.ok(new SuccessApiResponse(true, "Пример удален")));

            mockMvc.perform(delete("/api/dictionary/word/{wordId}/examples/{exampleId}", WORD_ID, EXAMPLE_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }

        /**
         * WordExampleNotFoundException из сервиса маппится в 404 через GlobalExceptionHandler —
         * проверяем оба кейса (не найден / cross-word) одним и тем же путём, бэк не различает.
         */
        @Test
        @DisplayName("несуществующий exampleId — 404 через WordExampleNotFoundException")
        void deleteExampleReturns404WhenExampleMissing() throws Exception {
            when(dictionaryService.deleteWordExample(
                    any(CustomUserDetails.class), eq(WORD_ID), eq(EXAMPLE_ID), any(Locale.class)))
                    .thenThrow(new WordExampleNotFoundException());
            when(messageSource.getMessage(eq("error.word.example.not.found"), isNull(), any(Locale.class)))
                    .thenReturn("Пример не найден");

            mockMvc.perform(delete("/api/dictionary/word/{wordId}/examples/{exampleId}", WORD_ID, EXAMPLE_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/dictionary/word/{wordId}/translation")
    class ChangeTranslation {

        /**
         * Проверяет, что wordId из path передаётся в сервис и перевод обновляется.
         */
        @Test
        @DisplayName("wordId в path + body — 200 OK с обновлённым переводом")
        void changeTranslationByPathVariable() throws Exception {
            ChangeTranslationResponse response = new ChangeTranslationResponse();
            response.setSuccess(true);
            response.setWord(new ChangeTranslationResponse.Word("cat", "котик"));

            when(dictionaryService.changeTranslation(any(CustomUserDetails.class), eq(WORD_ID), any(AddTranslationRequest.class)))
                    .thenReturn(ResponseEntity.ok(response));

            AddTranslationRequest requestBody = new AddTranslationRequest();
            requestBody.setTranslation("котик");

            mockMvc.perform(put("/api/dictionary/word/{wordId}/translation", WORD_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody))
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.word.translation").value("котик"));
        }

        /**
         * Проверяет, что при доступе к чужому wordId возвращается 404.
         */
        @Test
        @DisplayName("чужой wordId — 404 через WordNotFoundException")
        void changeTranslationForeignWordReturns404() throws Exception {
            when(dictionaryService.changeTranslation(any(CustomUserDetails.class), eq(WORD_ID), any(AddTranslationRequest.class)))
                    .thenThrow(new WordNotFoundException());
            when(messageSource.getMessage(eq("error.word.not.found"), isNull(), any(Locale.class)))
                    .thenReturn("Слово не найдено");

            AddTranslationRequest requestBody = new AddTranslationRequest();
            requestBody.setTranslation("захват");

            mockMvc.perform(put("/api/dictionary/word/{wordId}/translation", WORD_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestBody))
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/dictionary/word/{wordId}/audio")
    class GetAudio {

        /**
         * Проверяет, что wordId из path передаётся в сервис и аудио возвращается.
         */
        @Test
        @DisplayName("wordId в path — 200 OK с WordAudioDto")
        void getAudioByPathVariable() throws Exception {
            WordAudioDto audioDto = new WordAudioDto(10L, new byte[]{1, 2, 3}, "mp3", 1.5);

            when(dictionaryService.getAudio(any(CustomUserDetails.class), eq(WORD_ID)))
                    .thenReturn(ResponseEntity.ok(audioDto));

            mockMvc.perform(get("/api/dictionary/word/{wordId}/audio", WORD_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.format").value("mp3"));
        }

        /**
         * Проверяет, что для не-TTS языка возвращается 204 No Content.
         */
        @Test
        @DisplayName("не-TTS язык — 204 No Content")
        void getAudioNonTtsReturns204() throws Exception {
            when(dictionaryService.getAudio(any(CustomUserDetails.class), eq(WORD_ID)))
                    .thenReturn(ResponseEntity.noContent().build());

            mockMvc.perform(get("/api/dictionary/word/{wordId}/audio", WORD_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser())))
                    .andExpect(status().isNoContent());
        }

        /**
         * Проверяет, что при доступе к чужому wordId возвращается 404.
         */
        @Test
        @DisplayName("чужой wordId — 404 через WordNotFoundException")
        void getAudioForeignWordReturns404() throws Exception {
            when(dictionaryService.getAudio(any(CustomUserDetails.class), eq(WORD_ID)))
                    .thenThrow(new WordNotFoundException());
            when(messageSource.getMessage(eq("error.word.not.found"), isNull(), any(Locale.class)))
                    .thenReturn("Слово не найдено");

            mockMvc.perform(get("/api/dictionary/word/{wordId}/audio", WORD_ID)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser())))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("GET /api/dictionary/word/audio/{audioId}")
    class GetAudioFileById {

        /**
         * Проверяет, что эндпоинт по audioId остался без изменений.
         */
        @Test
        @DisplayName("audioId в path — 200 OK с бинарными данными")
        void getAudioFileByIdReturns200() throws Exception {
            byte[] audioBytes = new byte[]{1, 2, 3};
            when(dictionaryService.getAudioFileById(eq(10L)))
                    .thenReturn(ResponseEntity.ok()
                            .contentType(org.springframework.http.MediaType.parseMediaType("audio/mpeg"))
                            .body(audioBytes));

            mockMvc.perform(get("/api/dictionary/word/audio/{audioId}", 10L)
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser())))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Неаутентифицированные запросы")
    class Unauthenticated {

        /**
         * Проверяет, что без аутентификации эндпоинты возвращают 401.
         */
        @Test
        @DisplayName("без аутентификации — 401 Unauthorized")
        void unauthenticatedReturns401() throws Exception {
            mockMvc.perform(get("/api/dictionary/list")
                            .param("offset", "0")
                            .param("limit", "10"))
                    .andExpect(status().isUnauthorized());
        }
    }
}
