package com.betgroup.backend.unit.controller;

import com.betgroup.backend.controllers.CatalogWordSetController;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest.WordItemRequest;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDeleteResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetListResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetResponse;
import com.betgroup.backend.dtos.wordset.PaginationInfo;
import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.Category;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.security.CustomUserDetailsService;
import com.betgroup.backend.service.CatalogWordSetService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-slice тесты для {@link CatalogWordSetController}.
 * Проверяют доступ: USER — 403, ADMIN — 2xx.
 */
@WebMvcTest(CatalogWordSetController.class)
@Import(CatalogWordSetControllerTest.MethodSecurityConfig.class)
@DisplayName("CatalogWordSetController: web-slice тесты")
class CatalogWordSetControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CatalogWordSetService catalogWordSetService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private static CustomUserDetails admin() {
        return new CustomUserDetails(1L, "admin@mail.com", "pass", "ru", "en", Role.ADMIN);
    }

    private static CustomUserDetails user() {
        return new CustomUserDetails(2L, "user@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("Доступ по ролям")
    class AccessControl {

        /**
         * Проверяет: роль USER не имеет доступа к GET /api/catalog/word-sets — 403.
         */
        @Test
        @DisplayName("USER получает 403 на GET")
        void userForbiddenOnGet() throws Exception {
            mockMvc.perform(get("/api/catalog/word-sets")
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isForbidden());
        }

        /**
         * Проверяет: роль USER не имеет доступа к POST /api/catalog/word-sets — 403.
         */
        @Test
        @DisplayName("USER получает 403 на POST")
        void userForbiddenOnPost() throws Exception {
            mockMvc.perform(post("/api/catalog/word-sets")
                            .with(SecurityMockMvcRequestPostProcessors.user(user()))
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(buildValidRequest())))
                    .andExpect(status().isForbidden());
        }

        /**
         * Проверяет: роль USER не имеет доступа к DELETE — 403.
         */
        @Test
        @DisplayName("USER получает 403 на DELETE")
        void userForbiddenOnDelete() throws Exception {
            mockMvc.perform(delete("/api/catalog/word-sets/{id}", 1L)
                            .with(SecurityMockMvcRequestPostProcessors.user(user()))
                            .with(csrf()))
                    .andExpect(status().isForbidden());
        }

        /**
         * Проверяет: роль USER не имеет доступа к GET /{id} — 403.
         */
        @Test
        @DisplayName("USER получает 403 на GET /{id}")
        void userForbiddenOnGetById() throws Exception {
            mockMvc.perform(get("/api/catalog/word-sets/{id}", 1L)
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("ADMIN operations")
    class AdminOperations {

        /**
         * Проверяет: роль ADMIN получает 200 и делегируется в сервис.
         */
        @Test
        @DisplayName("ADMIN GET /api/catalog/word-sets — 200")
        void adminGetAllSets() throws Exception {
            CatalogWordSetListResponse response = new CatalogWordSetListResponse(
                    List.of(), new PaginationInfo(0, 20, 0, 0, true));
            when(catalogWordSetService.getAllSets(anyInt(), anyInt())).thenReturn(response);

            mockMvc.perform(get("/api/catalog/word-sets")
                            .with(SecurityMockMvcRequestPostProcessors.user(admin())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sets").isArray())
                    .andExpect(jsonPath("$.pagination.totalElements").value(0));
        }

        /**
         * Проверяет: ADMIN может создать набор — 201 Created.
         */
        @Test
        @DisplayName("ADMIN POST — 201 Created")
        void adminCreateSet() throws Exception {
            CatalogWordSetResponse response = new CatalogWordSetResponse(
                    42L, "Basic 100", "en", "ru", 2, Instant.now());
            when(catalogWordSetService.createSet(any())).thenReturn(response);

            mockMvc.perform(post("/api/catalog/word-sets")
                            .with(SecurityMockMvcRequestPostProcessors.user(admin()))
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(buildValidRequest())))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(42))
                    .andExpect(jsonPath("$.wordCount").value(2));
        }

        /**
         * Проверяет: ADMIN получает 200 на GET /{id} с полным DTO.
         */
        @Test
        @DisplayName("ADMIN GET /{id} — 200, возвращает детальный ответ")
        void adminGetWordSetById() throws Exception {
            CatalogWordSetDetailsResponse response = new CatalogWordSetDetailsResponse(
                    42L, "Basic 100", "short", "full",
                    "en", "ru", "BEGINNER", Category.GENERAL, null,
                    2, 7L, null, Instant.now(), List.of());
            when(catalogWordSetService.getWordSetDetails(eq(42L))).thenReturn(response);

            mockMvc.perform(get("/api/catalog/word-sets/{id}", 42L)
                            .with(SecurityMockMvcRequestPostProcessors.user(admin())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(42))
                    .andExpect(jsonPath("$.fullDescription").value("full"))
                    .andExpect(jsonPath("$.usersCount").value(7));
        }

        /**
         * Проверяет: ADMIN на несуществующий id получает 404 через WordSetNotFoundException.
         */
        @Test
        @DisplayName("ADMIN GET /{id} при несуществующем id — 404")
        void adminGetWordSetByIdNotFound() throws Exception {
            when(catalogWordSetService.getWordSetDetails(eq(999L)))
                    .thenThrow(new com.betgroup.backend.exception_handling.WordSetNotFoundException("id=999"));

            mockMvc.perform(get("/api/catalog/word-sets/{id}", 999L)
                            .with(SecurityMockMvcRequestPostProcessors.user(admin())))
                    .andExpect(status().isNotFound());
        }

        /**
         * Проверяет: невалидный category в POST body → 400 через HttpMessageNotReadableException.
         */
        @Test
        @DisplayName("ADMIN POST с невалидной category — 400")
        void adminPostWithInvalidCategoryReturns400() throws Exception {
            String payload = "{"
                    + "\"name\":\"Test\","
                    + "\"shortDescription\":\"d\","
                    + "\"studyLanguage\":\"en\","
                    + "\"nativeLanguage\":\"ru\","
                    + "\"difficulty\":\"BEGINNER\","
                    + "\"category\":\"NotACategory\","
                    + "\"words\":[{\"studyLangWord\":\"cat\",\"userLangWord\":\"кот\"}]"
                    + "}";

            mockMvc.perform(post("/api/catalog/word-sets")
                            .with(SecurityMockMvcRequestPostProcessors.user(admin()))
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isBadRequest());
        }

        /**
         * Проверяет: ADMIN может удалить набор — 200 с affectedUsers.
         */
        @Test
        @DisplayName("ADMIN DELETE — 200, возвращает affectedUsers")
        void adminDeleteSet() throws Exception {
            when(catalogWordSetService.deleteSet(eq(5L)))
                    .thenReturn(new CatalogWordSetDeleteResponse(true, 7));

            mockMvc.perform(delete("/api/catalog/word-sets/{id}", 5L)
                            .with(SecurityMockMvcRequestPostProcessors.user(admin()))
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.ok").value(true))
                    .andExpect(jsonPath("$.affectedUsers").value(7));
        }
    }

    private CatalogCreateWordSetRequest buildValidRequest() {
        CatalogCreateWordSetRequest req = new CatalogCreateWordSetRequest();
        req.setName("Basic 100");
        req.setShortDescription("desc");
        req.setStudyLanguage("en");
        req.setNativeLanguage("ru");
        req.setDifficulty(Difficulty.BEGINNER);
        req.setCategory(Category.GENERAL);

        WordItemRequest w1 = new WordItemRequest();
        w1.setStudyLangWord("cat");
        w1.setUserLangWord("кот");
        WordItemRequest w2 = new WordItemRequest();
        w2.setStudyLangWord("dog");
        w2.setUserLangWord("пёс");
        req.setWords(List.of(w1, w2));
        return req;
    }
}
