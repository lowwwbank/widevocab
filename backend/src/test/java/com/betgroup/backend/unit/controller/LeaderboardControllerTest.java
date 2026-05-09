package com.betgroup.backend.unit.controller;

import com.betgroup.backend.controllers.LeaderboardController;
import com.betgroup.backend.dtos.leaderboard.LeaderboardResponse;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.exception_handling.GlobalExceptionHandler;
import com.betgroup.backend.exception_handling.LeagueNotFoundException;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.security.CustomUserDetailsService;
import com.betgroup.backend.service.LeaderboardService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-slice тесты для {@link LeaderboardController}.
 * Проверяют маршрутизацию, биндинг параметра {@code leagueId}, делегацию в сервис
 * и обработку ошибок через {@link GlobalExceptionHandler}.
 */
@WebMvcTest(LeaderboardController.class)
@DisplayName("LeaderboardController: web-slice тесты")
class LeaderboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LeaderboardService leaderboardService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private MessageSource messageSource;

    private static CustomUserDetails user() {
        return new CustomUserDetails(1L, "user@mail.com", "pass", "ru", "en", Role.USER);
    }

    private static LeaderboardResponse stubResponse(boolean viewingCurrent, Long leagueId) {
        return new LeaderboardResponse(
                new LeaderboardResponse.LeagueSummary(leagueId, "Silver", "#C0C0C0", "🥈"),
                viewingCurrent,
                0,
                LocalDate.of(2026, 4, 20),
                LocalDate.of(2026, 4, 26),
                123L,
                List.of(),
                List.of(),
                new LeaderboardResponse.MyRanking(false, null, 0, false)
        );
    }

    @Nested
    @DisplayName("GET /api/leaderboard")
    class GetLeaderboard {

        /**
         * Проверяет: без параметра leagueId сервис вызывается с null, ответ 200.
         */
        @Test
        @DisplayName("без leagueId — сервис вызывается с null, viewingCurrentLeague=true в ответе")
        void getLeaderboardWithoutLeagueIdPassesNull() throws Exception {
            when(leaderboardService.getLeaderboard(any(), isNull()))
                    .thenReturn(ResponseEntity.ok(stubResponse(true, 2L)));

            mockMvc.perform(get("/api/leaderboard")
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.viewingCurrentLeague").value(true))
                    .andExpect(jsonPath("$.league.id").value(2));

            verify(leaderboardService).getLeaderboard(any(), isNull());
        }

        /**
         * Проверяет: leagueId биндится в Long и пробрасывается в сервис.
         */
        @Test
        @DisplayName("с leagueId — параметр передаётся в сервис, viewingCurrentLeague=false в ответе")
        void getLeaderboardWithLeagueIdPassesValue() throws Exception {
            when(leaderboardService.getLeaderboard(any(), eq(3L)))
                    .thenReturn(ResponseEntity.ok(stubResponse(false, 3L)));

            mockMvc.perform(get("/api/leaderboard")
                            .param("leagueId", "3")
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.viewingCurrentLeague").value(false))
                    .andExpect(jsonPath("$.league.id").value(3));

            verify(leaderboardService).getLeaderboard(any(), eq(3L));
        }

        /**
         * Проверяет: при LeagueNotFoundException из сервиса — 400 от GlobalExceptionHandler.
         */
        @Test
        @DisplayName("несуществующий leagueId — 400 через GlobalExceptionHandler")
        void getLeaderboardUnknownLeagueIdReturns400() throws Exception {
            when(leaderboardService.getLeaderboard(any(), eq(999L)))
                    .thenThrow(new LeagueNotFoundException());
            when(messageSource.getMessage(eq("error.league.not.found"), isNull(), any(Locale.class)))
                    .thenReturn("Лига не найдена");

            mockMvc.perform(get("/api/leaderboard")
                            .param("leagueId", "999")
                            .with(SecurityMockMvcRequestPostProcessors.user(user())))
                    .andExpect(status().isBadRequest());
        }
    }
}
