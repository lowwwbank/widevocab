package com.betgroup.backend.unit.service;

import com.betgroup.backend.cofig.LeaderboardXpProperties;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.leaderboard.LeaderboardResponse;
import com.betgroup.backend.dtos.leaderboard.LeaguesResponse;
import com.betgroup.backend.dtos.leaderboard.MyLeaderboardCardResponse;
import com.betgroup.backend.entities.League;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.LeagueNotFoundException;
import com.betgroup.backend.mapper.LeaderboardMapper;
import com.betgroup.backend.repository.LeagueRepository;
import com.betgroup.backend.repository.UserRepository;
import com.betgroup.backend.repository.UserWeeklyXpRepository;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.LeaderboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты {@link LeaderboardService}.
 * Покрывают начисление XP (recordXp/awardSessionXp), пересчёт лиги по totalXp,
 * формирование лидерборда (топ-10 + окно), мини-карточку с pending-уведомлением,
 * расчёт XP до следующей лиги и фиксацию last_seen_league_id.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LeaderboardService: юнит-тесты")
class LeaderboardServiceTest {

    private static final Long USER_ID = 7L;
    /** Понедельник 2026-04-20, чтобы тесты были детерминированы относительно weekStart. */
    private static final LocalDate MONDAY = LocalDate.of(2026, 4, 20);

    @Mock
    private UserRepository userRepository;

    @Mock
    private LeagueRepository leagueRepository;

    @Mock
    private UserWeeklyXpRepository userWeeklyXpRepository;

    private LeaderboardService leaderboardService;

    private LeaderboardMapper leaderboardMapper;
    private LeaderboardXpProperties xpProperties;

    private League bronze;
    private League silver;
    private League gold;
    private League legend;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(
                LocalDateTime.of(MONDAY, java.time.LocalTime.of(12, 0)).toInstant(ZoneOffset.UTC),
                ZoneId.of("UTC"));

        bronze = league(1L, "league.bronze", 0, "#CD7F32", "🥉", 1);
        silver = league(2L, "league.silver", 500, "#C0C0C0", "🥈", 2);
        gold = league(3L, "league.gold", 2000, "#FFD700", "🥇", 3);
        legend = league(6L, "league.legend", 50000, "#F96443", "👑", 6);

        when(leagueRepository.findAllByOrderBySortOrderAsc())
                .thenReturn(List.of(bronze, silver, gold, legend));

        org.springframework.context.support.StaticMessageSource messageSource =
                new org.springframework.context.support.StaticMessageSource();
        messageSource.setUseCodeAsDefaultMessage(true);
        leaderboardMapper = new LeaderboardMapper(messageSource);
        xpProperties = new LeaderboardXpProperties();

        leaderboardService = new LeaderboardService(
                userRepository, leagueRepository, userWeeklyXpRepository,
                leaderboardMapper, xpProperties, fixedClock);
        leaderboardService.loadLeagueCache();
    }

    @Nested
    @DisplayName("recordXp")
    class RecordXp {

        @Test
        @DisplayName("UPSERT недельного XP, инкремент total_xp, без повышения лиги")
        void recordXpInsertsAndUpdatesTotal() {
            User user = user(100, bronze);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            leaderboardService.recordXp(USER_ID, 50);

            verify(userWeeklyXpRepository).upsertXp(USER_ID, MONDAY, 50);
            ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(savedUser.capture());
            assertThat(savedUser.getValue().getTotalXp()).isEqualTo(150);
            assertThat(savedUser.getValue().getCurrentLeague().getId()).isEqualTo(bronze.getId());
        }

        @Test
        @DisplayName("повышение лиги при пересечении порога")
        void recordXpPromotesToNextLeague() {
            User user = user(490, bronze);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            leaderboardService.recordXp(USER_ID, 20);

            ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(savedUser.capture());
            assertThat(savedUser.getValue().getCurrentLeague().getId()).isEqualTo(silver.getId());
        }

        @Test
        @DisplayName("points <= 0 — no-op, нет вызовов БД")
        void recordXpZeroOrNegativeIsNoop() {
            leaderboardService.recordXp(USER_ID, 0);
            leaderboardService.recordXp(USER_ID, -5);

            verify(userWeeklyXpRepository, never()).upsertXp(anyLong(), any(), anyInt());
            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("awardSessionXp")
    class AwardSessionXp {

        @Test
        @DisplayName("perfect: ни одного промаха → perfectSession(50), goodBonus=0")
        void awardSessionXpPerfectWhenNoMistakes() {
            StudySession session = sessionWith(0, 0, 0);
            User user = user(0, bronze);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            LeaderboardService.SessionXpBreakdown earned = leaderboardService.awardSessionXp(USER_ID, session);

            assertThat(earned.perfectBonus()).isEqualTo(xpProperties.getPerfectSession());
            assertThat(earned.goodBonus()).isZero();
            assertThat(earned.total()).isEqualTo(xpProperties.getPerfectSession());
            verify(userWeeklyXpRepository).upsertXp(USER_ID, MONDAY, earned.total());
        }

        @Test
        @DisplayName("good: есть промахи, но у всех слов ≤ 1 промах-стадия → goodSession(25), perfectBonus=0")
        void awardSessionXpGoodWhenMaxOneMistake() {
            StudySession session = sessionWith(1, 0, 1);
            User user = user(0, bronze);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            LeaderboardService.SessionXpBreakdown earned = leaderboardService.awardSessionXp(USER_ID, session);

            assertThat(earned.perfectBonus()).isZero();
            assertThat(earned.goodBonus()).isEqualTo(xpProperties.getGoodSession());
            assertThat(earned.total()).isEqualTo(xpProperties.getGoodSession());
            verify(userWeeklyXpRepository).upsertXp(USER_ID, MONDAY, xpProperties.getGoodSession());
        }

        @Test
        @DisplayName("есть слово с 2 промах-стадиями → ни perfect, ни good, no-op")
        void awardSessionXpZeroWhenWordHasTwoMistakes() {
            StudySession session = sessionWith(2, 0);

            LeaderboardService.SessionXpBreakdown earned = leaderboardService.awardSessionXp(USER_ID, session);

            assertThat(earned.perfectBonus()).isZero();
            assertThat(earned.goodBonus()).isZero();
            assertThat(earned.total()).isZero();
            verify(userWeeklyXpRepository, never()).upsertXp(anyLong(), any(), anyInt());
        }

        @Test
        @DisplayName("падение recordXp проглатывается → empty()")
        void awardSessionXpSwallowsRecordFailure() {
            StudySession session = sessionWith(0, 0);
            org.mockito.Mockito.doThrow(new RuntimeException("db down"))
                    .when(userWeeklyXpRepository).upsertXp(anyLong(), any(), anyInt());

            LeaderboardService.SessionXpBreakdown earned = leaderboardService.awardSessionXp(USER_ID, session);

            assertThat(earned.perfectBonus()).isZero();
            assertThat(earned.goodBonus()).isZero();
            assertThat(earned.total()).isZero();
        }
    }

    @Nested
    @DisplayName("getLeaderboard — без leagueId (моя лига)")
    class GetMyLeaderboard {

        @Test
        @DisplayName("я в топ-10: windowEntries пуст, inTop=true")
        void leaderboardWhenInTop() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(120));
            when(userWeeklyXpRepository.countAhead(silver.getId(), MONDAY, 120, USER_ID)).thenReturn(2L);
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY))
                    .thenReturn(List.of(
                            row(42L, "Alex", null, 200),
                            row(11L, "Bob", null, 180),
                            row(USER_ID, "Me", null, 120)));

            LeaderboardResponse response = leaderboardService.getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            assertThat(response.getMyRanking().getRank()).isEqualTo(3);
            assertThat(response.getMyRanking().isInTop()).isTrue();
            assertThat(response.getWindowEntries()).isEmpty();
            assertThat(response.getTopEntries()).hasSize(3);
            assertThat(response.getTopEntries().get(0).getRank()).isEqualTo(1);
            assertThat(response.getLeague().getName()).isEqualTo("league.silver");
        }

        @Test
        @DisplayName("я не в топ-10: окно из 4 строк вокруг моей позиции")
        void leaderboardWhenOutsideTop() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(50));
            when(userWeeklyXpRepository.countAhead(silver.getId(), MONDAY, 50, USER_ID)).thenReturn(22L);
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY)).thenReturn(List.of());
            when(userWeeklyXpRepository.findWindow(silver.getId(), MONDAY, 20))
                    .thenReturn(List.of(
                            row(101L, "A", null, 80),
                            row(102L, "B", null, 70),
                            row(USER_ID, "Me", null, 50),
                            row(103L, "C", null, 40)));

            LeaderboardResponse response = leaderboardService.getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            assertThat(response.getMyRanking().getRank()).isEqualTo(23);
            assertThat(response.getMyRanking().isInTop()).isFalse();
            assertThat(response.getWindowEntries()).hasSize(4);
            assertThat(response.getWindowEntries().get(0).getRank()).isEqualTo(21);
            assertThat(response.getWindowEntries().get(2).getUserId()).isEqualTo(USER_ID);
        }

        @Test
        @DisplayName("name пустое → fallback \"User #<id>\"")
        void leaderboardEmptyNameFallback() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(0));
            when(userWeeklyXpRepository.countAhead(silver.getId(), MONDAY, 0, USER_ID)).thenReturn(0L);
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY))
                    .thenReturn(List.of(
                            row(50L, null, null, 100),
                            row(51L, "  ", null, 90)));

            LeaderboardResponse response = leaderboardService.getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            assertThat(response.getTopEntries().get(0).getName()).isEqualTo("User #50");
            assertThat(response.getTopEntries().get(1).getName()).isEqualTo("User #51");
        }

        @Test
        @DisplayName("currentLeague=null → lazy assign Bronze")
        void leaderboardLazyAssignsBronze() {
            User user = user(0, null);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());
            when(userWeeklyXpRepository.findTop10InLeague(bronze.getId(), MONDAY)).thenReturn(List.of());

            LeaderboardResponse response = leaderboardService.getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            assertThat(response.getLeague().getId()).isEqualTo(bronze.getId());
            verify(userRepository).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("getLeaderboard — участие в недельном рейтинге")
    class WeeklyParticipation {

        @Test
        @DisplayName("Нет строки в user_weekly_xp → inWeeklyRanking=false, rank=null, xp=0, inTop=false")
        void noWeeklyRowReturnsNotInRanking() {
            User user = user(500, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY)).thenReturn(List.of());

            LeaderboardResponse response = leaderboardService.getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            LeaderboardResponse.MyRanking myRanking = response.getMyRanking();
            assertThat(myRanking.isInWeeklyRanking()).isFalse();
            assertThat(myRanking.getRank()).isNull();
            assertThat(myRanking.getXp()).isZero();
            assertThat(myRanking.isInTop()).isFalse();
            assertThat(response.getWindowEntries()).isEmpty();
        }

        @Test
        @DisplayName("Нет строки → countAhead и findWindow не вызываются")
        void noWeeklyRowDoesNotQueryRank() {
            User user = user(500, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY)).thenReturn(List.of());

            leaderboardService.getLeaderboard(userDetails(), null);

            verify(userWeeklyXpRepository, never()).countAhead(anyLong(), any(), anyInt(), anyLong());
            verify(userWeeklyXpRepository, never()).findWindow(anyLong(), any(), anyInt());
        }

        @Test
        @DisplayName("Есть строка с XP, в топ-10 → inWeeklyRanking=true, rank≤10, inTop=true")
        void weeklyRowInTopReturnsExistingFlow() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(120));
            when(userWeeklyXpRepository.countAhead(silver.getId(), MONDAY, 120, USER_ID)).thenReturn(2L);
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY))
                    .thenReturn(List.<Object[]>of(row(USER_ID, "Me", null, 120)));

            LeaderboardResponse response = leaderboardService.getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            LeaderboardResponse.MyRanking myRanking = response.getMyRanking();
            assertThat(myRanking.isInWeeklyRanking()).isTrue();
            assertThat(myRanking.getRank()).isEqualTo(3);
            assertThat(myRanking.getXp()).isEqualTo(120);
            assertThat(myRanking.isInTop()).isTrue();
            assertThat(response.getWindowEntries()).isEmpty();
        }

        @Test
        @DisplayName("Есть строка с XP, рейтинг > 10 → windowEntries наполняется")
        void weeklyRowOutsideTopBuildsWindow() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(50));
            when(userWeeklyXpRepository.countAhead(silver.getId(), MONDAY, 50, USER_ID)).thenReturn(22L);
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY)).thenReturn(List.of());
            when(userWeeklyXpRepository.findWindow(silver.getId(), MONDAY, 20))
                    .thenReturn(List.of(
                            row(101L, "A", null, 80),
                            row(USER_ID, "Me", null, 50)));

            LeaderboardResponse response = leaderboardService.getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            LeaderboardResponse.MyRanking myRanking = response.getMyRanking();
            assertThat(myRanking.isInWeeklyRanking()).isTrue();
            assertThat(myRanking.getRank()).isEqualTo(23);
            assertThat(myRanking.isInTop()).isFalse();
            assertThat(response.getWindowEntries()).hasSize(2);
        }
    }

    @Nested
    @DisplayName("getLeaderboard — выбор просматриваемой лиги через leagueId")
    class GetLeaderboardViewedLeague {

        @Test
        @DisplayName("leagueId совпадает с currentLeague → viewingCurrentLeague=true, поведение как без параметра")
        void requestedLeagueIdEqualsCurrentBehavesAsDefault() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(120));
            when(userWeeklyXpRepository.countAhead(silver.getId(), MONDAY, 120, USER_ID)).thenReturn(2L);
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY))
                    .thenReturn(List.<Object[]>of(row(USER_ID, "Me", null, 120)));
            when(userWeeklyXpRepository.countParticipantsInLeague(silver.getId(), MONDAY)).thenReturn(42L);

            LeaderboardResponse response = leaderboardService
                    .getLeaderboard(userDetails(), silver.getId()).getBody();

            assertThat(response).isNotNull();
            assertThat(response.isViewingCurrentLeague()).isTrue();
            assertThat(response.getLeague().getId()).isEqualTo(silver.getId());
            assertThat(response.getMyRanking().isInWeeklyRanking()).isTrue();
            assertThat(response.getMyRanking().getRank()).isEqualTo(3);
            assertThat(response.getParticipantsCount()).isEqualTo(42);
        }

        @Test
        @DisplayName("leagueId чужой лиги → viewingCurrentLeague=false, windowEntries=[], myRanking neutral")
        void requestedOtherLeagueReturnsNeutralMyRanking() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findTop10InLeague(gold.getId(), MONDAY))
                    .thenReturn(List.of(
                            row(99L, "Top1", null, 800),
                            row(98L, "Top2", null, 700)));
            when(userWeeklyXpRepository.countParticipantsInLeague(gold.getId(), MONDAY)).thenReturn(15L);

            LeaderboardResponse response = leaderboardService
                    .getLeaderboard(userDetails(), gold.getId()).getBody();

            assertThat(response).isNotNull();
            assertThat(response.isViewingCurrentLeague()).isFalse();
            assertThat(response.getLeague().getId()).isEqualTo(gold.getId());
            assertThat(response.getTopEntries()).hasSize(2);
            assertThat(response.getWindowEntries()).isEmpty();
            assertThat(response.getParticipantsCount()).isEqualTo(15);

            LeaderboardResponse.MyRanking myRanking = response.getMyRanking();
            assertThat(myRanking.isInWeeklyRanking()).isFalse();
            assertThat(myRanking.getRank()).isNull();
            assertThat(myRanking.getXp()).isZero();
            assertThat(myRanking.isInTop()).isFalse();
        }

        @Test
        @DisplayName("чужая лига → countAhead, findWindow и findXp пользователя не вызываются")
        void requestedOtherLeagueDoesNotQueryMyPosition() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findTop10InLeague(gold.getId(), MONDAY)).thenReturn(List.of());
            when(userWeeklyXpRepository.countParticipantsInLeague(gold.getId(), MONDAY)).thenReturn(0L);

            leaderboardService.getLeaderboard(userDetails(), gold.getId());

            verify(userWeeklyXpRepository, never()).findXp(anyLong(), any());
            verify(userWeeklyXpRepository, never()).countAhead(anyLong(), any(), anyInt(), anyLong());
            verify(userWeeklyXpRepository, never()).findWindow(anyLong(), any(), anyInt());
        }

        @Test
        @DisplayName("чужая пустая лига → topEntries=[], participantsCount=0, viewingCurrentLeague=false")
        void requestedEmptyOtherLeagueReturnsEmptyResponse() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findTop10InLeague(gold.getId(), MONDAY)).thenReturn(List.of());
            when(userWeeklyXpRepository.countParticipantsInLeague(gold.getId(), MONDAY)).thenReturn(0L);

            LeaderboardResponse response = leaderboardService
                    .getLeaderboard(userDetails(), gold.getId()).getBody();

            assertThat(response).isNotNull();
            assertThat(response.isViewingCurrentLeague()).isFalse();
            assertThat(response.getTopEntries()).isEmpty();
            assertThat(response.getWindowEntries()).isEmpty();
            assertThat(response.getParticipantsCount()).isZero();
        }

        @Test
        @DisplayName("без leagueId → viewingCurrentLeague=true, participantsCount берётся из репо")
        void defaultRequestExposesParticipantsCount() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());
            when(userWeeklyXpRepository.findTop10InLeague(silver.getId(), MONDAY)).thenReturn(List.of());
            when(userWeeklyXpRepository.countParticipantsInLeague(silver.getId(), MONDAY)).thenReturn(7L);

            LeaderboardResponse response = leaderboardService
                    .getLeaderboard(userDetails(), null).getBody();

            assertThat(response).isNotNull();
            assertThat(response.isViewingCurrentLeague()).isTrue();
            assertThat(response.getParticipantsCount()).isEqualTo(7);
        }

        @Test
        @DisplayName("несуществующий leagueId → LeagueNotFoundException")
        void nonExistentLeagueIdThrows() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            assertThatThrownBy(() -> leaderboardService.getLeaderboard(userDetails(), 999L))
                    .isInstanceOf(LeagueNotFoundException.class);
        }

        @Test
        @DisplayName("leagueId <= 0 → LeagueNotFoundException")
        void nonPositiveLeagueIdThrows() {
            User user = user(700, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            assertThatThrownBy(() -> leaderboardService.getLeaderboard(userDetails(), 0L))
                    .isInstanceOf(LeagueNotFoundException.class);

            assertThatThrownBy(() -> leaderboardService.getLeaderboard(userDetails(), -3L))
                    .isInstanceOf(LeagueNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getMyMiniCard")
    class GetMyMiniCard {

        @Test
        @DisplayName("pending-уведомление есть, когда current_league > last_seen_league")
        void pendingNotificationPresent() {
            User user = user(2200, gold);
            user.setLastSeenLeague(silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(100));
            when(userWeeklyXpRepository.countAhead(gold.getId(), MONDAY, 100, USER_ID)).thenReturn(5L);

            MyLeaderboardCardResponse card = leaderboardService.getMyMiniCard(userDetails()).getBody();

            assertThat(card).isNotNull();
            assertThat(card.getRank()).isEqualTo(6);
            assertThat(card.getPendingLeagueNotification()).isNotNull();
            assertThat(card.getPendingLeagueNotification().getId()).isEqualTo(gold.getId());
        }

        @Test
        @DisplayName("нет pending-уведомления, когда last_seen_league = current_league")
        void pendingNotificationAbsent() {
            User user = user(2200, gold);
            user.setLastSeenLeague(gold);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(100));
            when(userWeeklyXpRepository.countAhead(gold.getId(), MONDAY, 100, USER_ID)).thenReturn(0L);

            MyLeaderboardCardResponse card = leaderboardService.getMyMiniCard(userDetails()).getBody();

            assertThat(card).isNotNull();
            assertThat(card.getPendingLeagueNotification()).isNull();
        }

        @Test
        @DisplayName("totalXp=0 (до первой тренировки) → pendingLeagueNotification=null")
        void pendingNotificationSuppressedWhenZeroXp() {
            User user = user(0, bronze);
            user.setLastSeenLeague(null);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());

            MyLeaderboardCardResponse card = leaderboardService.getMyMiniCard(userDetails()).getBody();

            assertThat(card).isNotNull();
            assertThat(card.getPendingLeagueNotification()).isNull();
        }

        @Test
        @DisplayName("после первой тренировки в Bronze (totalXp > 0, lastSeen=null) → pending=Bronze")
        void pendingNotificationShownAfterFirstTraining() {
            User user = user(105, bronze);
            user.setLastSeenLeague(null);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(105));
            when(userWeeklyXpRepository.countAhead(bronze.getId(), MONDAY, 105, USER_ID)).thenReturn(0L);

            MyLeaderboardCardResponse card = leaderboardService.getMyMiniCard(userDetails()).getBody();

            assertThat(card).isNotNull();
            assertThat(card.getPendingLeagueNotification()).isNotNull();
            assertThat(card.getPendingLeagueNotification().getId()).isEqualTo(bronze.getId());
        }
    }

    @Nested
    @DisplayName("getMyMiniCard — участие в недельном рейтинге")
    class MiniCardParticipation {

        @Test
        @DisplayName("Нет строки → inWeeklyRanking=false, rank=null, weeklyXp=0, totalXp сохраняется")
        void noWeeklyRowKeepsTotalXp() {
            User user = user(870, silver);
            user.setLastSeenLeague(silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());

            MyLeaderboardCardResponse card = leaderboardService.getMyMiniCard(userDetails()).getBody();

            assertThat(card).isNotNull();
            assertThat(card.isInWeeklyRanking()).isFalse();
            assertThat(card.getRank()).isNull();
            assertThat(card.getWeeklyXp()).isZero();
            assertThat(card.getTotalXp()).isEqualTo(870L);
            assertThat(card.getLeague().getId()).isEqualTo(silver.getId());
        }

        @Test
        @DisplayName("Нет строки → countAhead не вызывается")
        void noWeeklyRowDoesNotComputeRank() {
            User user = user(870, silver);
            user.setLastSeenLeague(silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());

            leaderboardService.getMyMiniCard(userDetails());

            verify(userWeeklyXpRepository, never()).countAhead(anyLong(), any(), anyInt(), anyLong());
        }

        @Test
        @DisplayName("Есть строка → текущий флоу: inWeeklyRanking=true, rank посчитан")
        void weeklyRowReturnsExistingFlow() {
            User user = user(870, silver);
            user.setLastSeenLeague(silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.of(200));
            when(userWeeklyXpRepository.countAhead(silver.getId(), MONDAY, 200, USER_ID)).thenReturn(4L);

            MyLeaderboardCardResponse card = leaderboardService.getMyMiniCard(userDetails()).getBody();

            assertThat(card).isNotNull();
            assertThat(card.isInWeeklyRanking()).isTrue();
            assertThat(card.getRank()).isEqualTo(5);
            assertThat(card.getWeeklyXp()).isEqualTo(200);
            assertThat(card.getTotalXp()).isEqualTo(870L);
        }

        @Test
        @DisplayName("Новый юзер (totalXp=0, нет строки) → inWeeklyRanking=false, pendingLeagueNotification=null")
        void brandNewUserReturnsCleanState() {
            User user = user(0, bronze);
            user.setLastSeenLeague(null);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
            when(userWeeklyXpRepository.findXp(USER_ID, MONDAY)).thenReturn(Optional.empty());

            MyLeaderboardCardResponse card = leaderboardService.getMyMiniCard(userDetails()).getBody();

            assertThat(card).isNotNull();
            assertThat(card.isInWeeklyRanking()).isFalse();
            assertThat(card.getRank()).isNull();
            assertThat(card.getWeeklyXp()).isZero();
            assertThat(card.getTotalXp()).isZero();
            assertThat(card.getPendingLeagueNotification()).isNull();
        }
    }

    @Nested
    @DisplayName("getLeagues")
    class GetLeagues {

        @Test
        @DisplayName("xpToNextLeague рассчитывается до следующей лиги по minTotalXp")
        void leaguesNextLeagueDistance() {
            User user = user(870, silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            LeaguesResponse response = leaderboardService.getLeagues(userDetails()).getBody();

            assertThat(response).isNotNull();
            assertThat(response.getCurrentLeagueId()).isEqualTo(silver.getId());
            assertThat(response.getXpToNextLeague()).isEqualTo(2000 - 870);
            assertThat(response.getNextLeagueId()).isEqualTo(gold.getId());
        }

        @Test
        @DisplayName("пользователь в наивысшей лиге → xpToNextLeague=null, nextLeagueId=null")
        void leaguesAtTop() {
            User user = user(60000, legend);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            LeaguesResponse response = leaderboardService.getLeagues(userDetails()).getBody();

            assertThat(response).isNotNull();
            assertThat(response.getXpToNextLeague()).isNull();
            assertThat(response.getNextLeagueId()).isNull();
        }
    }

    @Nested
    @DisplayName("markNotificationSeen")
    class MarkNotificationSeen {

        @Test
        @DisplayName("проставляет last_seen_league = current_league")
        void marksNotificationSeen() {
            User user = user(2200, gold);
            user.setLastSeenLeague(silver);
            when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

            OkApiResponse body = leaderboardService.markNotificationSeen(userDetails()).getBody();

            assertThat(body).isNotNull();
            assertThat(body.isOk()).isTrue();
            ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(savedUser.capture());
            assertThat(savedUser.getValue().getLastSeenLeague().getId()).isEqualTo(gold.getId());
        }
    }

    private CustomUserDetails userDetails() {
        return new CustomUserDetails(USER_ID, "test@mail.com", "pass", "ru", "en", Role.USER);
    }

    private User user(long totalXp, League currentLeague) {
        User user = new User();
        user.setId(USER_ID);
        user.setTotalXp(totalXp);
        user.setCurrentLeague(currentLeague);
        return user;
    }

    private League league(Long id, String key, long minXp, String color, String icon, int sortOrder) {
        League league = new League();
        league.setId(id);
        league.setNameKey(key);
        league.setMinTotalXp(minXp);
        league.setColor(color);
        league.setIcon(icon);
        league.setSortOrder(sortOrder);
        return league;
    }

    /**
     * Собирает сессию из слов с заданным числом промах-стадий на каждое.
     * Для слова с N промах-стадиями добавляются N маркеров на разных проверочных
     * стадиях (дедуп по (wordId, stage) гарантирует ровно N).
     *
     * @param mistakeStagesPerWord число промах-стадий для каждого слова (длина = число слов)
     */
    private StudySession sessionWith(int... mistakeStagesPerWord) {
        ExerciseStage[] checkingStages = {
                ExerciseStage.CHOOSE_ANSWER, ExerciseStage.SPELLING_INPUT,
                ExerciseStage.LISTEN_WORD, ExerciseStage.MAKE_PAIRS
        };
        StudySession session = new StudySession();
        session.setUserId(USER_ID);
        long wordId = 1;
        for (int stagesCount : mistakeStagesPerWord) {
            StudyWord sw = new StudyWord();
            sw.setWordId(wordId);
            session.getStudyWords().add(sw);
            for (int s = 0; s < stagesCount; s++) {
                session.getMistakeMarkers().add(new StudySession.MistakeMarker(wordId, checkingStages[s]));
            }
            wordId++;
        }
        return session;
    }

    private Object[] row(Long userId, String name, String avatarUrl, int xp) {
        return new Object[]{userId, name, avatarUrl, xp};
    }
}
