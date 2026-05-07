package com.betgroup.backend.unit.controller;

import com.betgroup.backend.controllers.ProfileController;
import com.betgroup.backend.dtos.NativeLanguageRequest;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.exception_handling.GlobalExceptionHandler;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.security.CustomUserDetailsService;
import com.betgroup.backend.service.ProfileService;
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

import java.security.Principal;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-slice тесты для {@link ProfileController}.
 * Проверяют корректность маршрутизации эндпоинта смены нативного языка
 * и проброс исключений из сервисного слоя в {@link GlobalExceptionHandler}.
 */
@WebMvcTest(ProfileController.class)
@DisplayName("ProfileController: web-slice тесты")
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProfileService profileService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private MessageSource messageSource;

    private static CustomUserDetails testUser() {
        return new CustomUserDetails(1L, "test@mail.com", "pass", "ru", "en", Role.USER);
    }

    @Nested
    @DisplayName("PUT /api/profile/native-language")
    class ChangeNativeLanguage {

        /**
         * Проверяет, что при валидном теле сервис вызывается и возвращается 200 OK.
         */
        @Test
        @DisplayName("валидное тело — 200 OK")
        void changeNativeLanguageReturnsOk() throws Exception {
            when(profileService.changeNativeLanguage(eq("en"), any(Principal.class)))
                    .thenReturn(ResponseEntity.ok(new OkApiResponse()));

            NativeLanguageRequest body = new NativeLanguageRequest();
            body.setNativeLanguage("en");

            mockMvc.perform(put("/api/profile/native-language")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(body))
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isOk());
        }

        /**
         * Проверяет, что пустое тело (nativeLanguage отсутствует) пробрасывается в сервис как null,
         * сервис кидает {@link UnsupportedLanguageException}, GlobalExceptionHandler возвращает 400.
         */
        @Test
        @DisplayName("пустое тело — 400 Bad Request через UnsupportedLanguageException")
        void changeNativeLanguageBlankBodyReturns400() throws Exception {
            when(profileService.changeNativeLanguage(isNull(), any(Principal.class)))
                    .thenThrow(new UnsupportedLanguageException());
            when(messageSource.getMessage(eq("error.language.unsupported"), isNull(), any(Locale.class)))
                    .thenReturn("Unsupported language");

            mockMvc.perform(put("/api/profile/native-language")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}")
                            .with(SecurityMockMvcRequestPostProcessors.user(testUser()))
                            .with(csrf()))
                    .andExpect(status().isBadRequest());
        }
    }
}
