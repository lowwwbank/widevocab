package com.betgroup.backend.unit.controller;

import com.betgroup.backend.controllers.WordSetController;
import com.betgroup.backend.dtos.wordset.PaginationInfo;
import com.betgroup.backend.dtos.wordset.WordSetAddResponse;
import com.betgroup.backend.dtos.wordset.WordSetListResponse;
import com.betgroup.backend.dtos.wordset.WordSetRemoveResponse;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.security.CustomUserDetailsService;
import com.betgroup.backend.service.WordSetService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-slice тесты для {@link WordSetController}.
 * Проверяют маршрутизацию и передачу аргументов в сервис.
 */
@WebMvcTest(WordSetController.class)
@DisplayName("WordSetController: web-slice тесты")
class WordSetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WordSetService wordSetService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private static CustomUserDetails user() {
        return new CustomUserDetails(1L, "user@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("GET /api/word-sets")
    class GetList {

        /**
         * Проверяет: 200 и корректная делегация параметров в сервис.
         */
        @Test
        @DisplayName("параметры difficulty/page/size — 200 OK")
        void getListReturns200() throws Exception {
            WordSetListResponse resp = new WordSetListResponse(
                    List.of(), new PaginationInfo(0, 20, 0, 0, true));
            when(wordSetService.getWordSets(any(), any(), any(), anyInt(), anyInt())).thenReturn(resp);

            mockMvc.perform(get("/api/word-sets")
                            .param("difficulty", "BEGINNER")
                            .param("page", "0")
                            .param("size", "20")
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sets").isArray())
                    .andExpect(jsonPath("$.pagination.totalElements").value(0));
        }

        /**
         * Проверяет: повторяющиеся ключи difficulty биндятся в список из нескольких значений.
         */
        @Test
        @DisplayName("repeated difficulty — список значений пробрасывается в сервис")
        @SuppressWarnings("unchecked")
        void repeatedDifficultyParamsArePassedAsList() throws Exception {
            WordSetListResponse resp = new WordSetListResponse(
                    List.of(), new PaginationInfo(0, 20, 0, 0, true));
            when(wordSetService.getWordSets(any(), any(), any(), anyInt(), anyInt())).thenReturn(resp);

            mockMvc.perform(get("/api/word-sets")
                            .param("difficulty", "BEGINNER")
                            .param("difficulty", "ADVANCED")
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isOk());

            ArgumentCaptor<List<String>> difficultyCaptor = ArgumentCaptor.forClass(List.class);
            verify(wordSetService).getWordSets(any(), difficultyCaptor.capture(), any(), anyInt(), anyInt());
            assertThat(difficultyCaptor.getValue()).containsExactly("BEGINNER", "ADVANCED");
        }

        /**
         * Проверяет: повторяющиеся ключи category биндятся в список.
         */
        @Test
        @DisplayName("repeated category — список значений пробрасывается в сервис")
        @SuppressWarnings("unchecked")
        void repeatedCategoryParamsArePassedAsList() throws Exception {
            WordSetListResponse resp = new WordSetListResponse(
                    List.of(), new PaginationInfo(0, 20, 0, 0, true));
            when(wordSetService.getWordSets(any(), any(), any(), anyInt(), anyInt())).thenReturn(resp);

            mockMvc.perform(get("/api/word-sets")
                            .param("category", "food")
                            .param("category", "travel")
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isOk());

            ArgumentCaptor<List<String>> categoryCaptor = ArgumentCaptor.forClass(List.class);
            verify(wordSetService).getWordSets(any(), any(), categoryCaptor.capture(), anyInt(), anyInt());
            assertThat(categoryCaptor.getValue()).containsExactly("food", "travel");
        }
    }

    @Nested
    @DisplayName("POST /api/word-sets/{id}/add")
    class AddSet {

        /**
         * Проверяет: путь /{id}/add, CSRF и успешный ответ.
         */
        @Test
        @DisplayName("успешное добавление — 200 с addedCount/skippedDuplicates")
        void addSetReturnsCounts() throws Exception {
            when(wordSetService.addSetToDictionary(any(), eq(42L)))
                    .thenReturn(new WordSetAddResponse(true, 95, 5));

            mockMvc.perform(post("/api/word-sets/{id}/add", 42L)
                            .with(SecurityMockMvcRequestPostProcessors.user(user()))
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.ok").value(true))
                    .andExpect(jsonPath("$.addedCount").value(95))
                    .andExpect(jsonPath("$.skippedDuplicates").value(5));
        }
    }

    @Nested
    @DisplayName("DELETE /api/word-sets/{id}/remove")
    class RemoveSet {

        /**
         * Проверяет: путь /{id}/remove и корректный ответ.
         */
        @Test
        @DisplayName("успешное удаление — 200 с removedCount")
        void removeSetReturnsCount() throws Exception {
            when(wordSetService.removeSetFromDictionary(any(), eq(42L)))
                    .thenReturn(new WordSetRemoveResponse(true, 95));

            mockMvc.perform(delete("/api/word-sets/{id}/remove", 42L)
                            .with(SecurityMockMvcRequestPostProcessors.user(user()))
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.ok").value(true))
                    .andExpect(jsonPath("$.removedCount").value(95));
        }
    }
}
