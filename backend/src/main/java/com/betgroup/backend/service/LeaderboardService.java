package com.betgroup.backend.service;

import com.betgroup.backend.cofig.LeaderboardXpProperties;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.leaderboard.LeaderboardResponse;
import com.betgroup.backend.dtos.leaderboard.LeaguesResponse;
import com.betgroup.backend.dtos.leaderboard.MyLeaderboardCardResponse;
import com.betgroup.backend.entities.League;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.exception_handling.LeagueNotFoundException;
import com.betgroup.backend.mapper.LeaderboardMapper;
import com.betgroup.backend.repository.LeagueRepository;
import com.betgroup.backend.repository.UserRepository;
import com.betgroup.backend.repository.UserWeeklyXpRepository;
import com.betgroup.backend.security.CustomUserDetails;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Сервис лидерборда и XP-начислений.
 * Ответственности:
 *   - чтение: getLeaderboard, getMyMiniCard, getLeagues;
 *   - запись: recordXp (UPSERT недельного XP + обновление total_xp) и recheckLeague;
 *   - session XP: awardSessionXp — вызывается из StudyService на экране RESULT;
 *   - markNotificationSeen — сброс pending-уведомления о переходе в новую лигу.
 * Справочник лиг загружается один раз в @PostConstruct.
 */
@Service
@Slf4j
public class LeaderboardService {

    private final UserRepository userRepository;
    private final LeagueRepository leagueRepository;
    private final UserWeeklyXpRepository userWeeklyXpRepository;
    private final LeaderboardMapper leaderboardMapper;
    private final LeaderboardXpProperties xpProperties;
    private final Clock clock;

    /** Кеш справочника лиг, отсортированный по sortOrder ASC. Заполняется в @PostConstruct. */
    private List<League> leagueCache = Collections.emptyList();

    public LeaderboardService(UserRepository userRepository,
                              LeagueRepository leagueRepository,
                              UserWeeklyXpRepository userWeeklyXpRepository,
                              LeaderboardMapper leaderboardMapper,
                              LeaderboardXpProperties xpProperties,
                              Clock clock) {
        this.userRepository = userRepository;
        this.leagueRepository = leagueRepository;
        this.userWeeklyXpRepository = userWeeklyXpRepository;
        this.leaderboardMapper = leaderboardMapper;
        this.xpProperties = xpProperties;
        this.clock = clock;
    }

    /**
     * Загружает справочник лиг из БД в память. Справочник неизменен в runtime,
     * любые правки требуют новой миграции и рестарта приложения.
     */
    @PostConstruct
    public void loadLeagueCache() {
        leagueCache = List.copyOf(leagueRepository.findAllByOrderBySortOrderAsc());
        log.info("Кеш лиг загружен, {} записей", leagueCache.size());
    }

    /**
     * Начисляет XP пользователю: UPSERT в user_weekly_xp за текущую неделю,
     * инкремент users.total_xp, синхронный recheckLeague. Если points ≤ 0 — no-op.
     * Возвращает фактически начисленное количество XP (0 при no-op или если пользователь
     * не найден). Используется вызывающими сторонами для агрегации delta сессии в earnedXp.
     *
     * @param userId идентификатор пользователя
     * @param points прибавка XP (положительное число)
     * @return фактически начисленный XP (может быть 0 при пропуске / ошибке)
     */
    @Transactional
    public int recordXp(Long userId, int points) {
        if (points <= 0) {
            return 0;
        }
        LocalDate weekStart = currentWeekStart();
        userWeeklyXpRepository.upsertXp(userId, weekStart, points);

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            log.warn("recordXp: пользователь id={} не найден", userId);
            return 0;
        }
        user.setTotalXp(user.getTotalXp() + points);
        recheckLeague(user);
        userRepository.save(user);

        log.debug("XP начислен: userId={}, points={}, totalXp={}", userId, points, user.getTotalXp());
        return points;
    }

    /**
     * Начисляет session-бонус за качество завершённой сессии (взаимоисключающе, максимум один):
     *   perfect = perfectSession, если ни одного промаха (totalMistakeStageEvents == 0);
     *   good    = goodSession, если промахи есть, но у каждого слова не более одной промах-стадии.
     * Вызывается из StudyService на RESULT до удаления сессии из Redis. Падение recordXp
     * логируется WARN — флоу не прерывается, возвращается пустой breakdown.
     *
     * @param userId  идентификатор пользователя
     * @param session завершённая учебная сессия
     * @return компоненты session-бонуса (perfectBonus, goodBonus); пустой breakdown при ошибке
     */
    @Transactional
    public SessionXpBreakdown awardSessionXp(Long userId, StudySession session) {
        int totalMistakes = session.totalMistakeStageEvents();
        int maxPerWord = session.getStudyWords().stream()
                .mapToInt(word -> session.mistakeStagesFor(word.getWordId()))
                .max()
                .orElse(0);

        int perfectBonus = totalMistakes == 0 ? xpProperties.getPerfectSession() : 0;
        int goodBonus = (totalMistakes > 0 && maxPerWord <= 1) ? xpProperties.getGoodSession() : 0;
        int total = perfectBonus + goodBonus;

        if (total <= 0) {
            return SessionXpBreakdown.empty();
        }
        try {
            recordXp(userId, total);
            return new SessionXpBreakdown(perfectBonus, goodBonus);
        } catch (Exception e) {
            log.warn("awardSessionXp: XP не начислен userId={}, сумма={}", userId, total, e);
            return SessionXpBreakdown.empty();
        }
    }

    /**
     * Компоненты session-бонуса, начисленного за сессию. Не более одного из них > 0.
     *
     * @param perfectBonus XP-бонус за сессию без единого промаха (иначе 0)
     * @param goodBonus    XP-бонус за сессию, где у всех слов ≤ 1 промах-стадии (иначе 0)
     */
    public record SessionXpBreakdown(int perfectBonus, int goodBonus) {

        public static SessionXpBreakdown empty() {
            return new SessionXpBreakdown(0, 0);
        }

        public int total() {
            return perfectBonus + goodBonus;
        }
    }

    /**
     * Пересчитывает текущую лигу пользователя по его totalXp. При повышении —
     * обновляет currentLeague. Метод мутирует переданный User, сохранение
     * делегируется вызывающей стороне (recordXp).
     *
     * @param user пользователь
     */
    void recheckLeague(User user) {
        League derivedLeague = resolveLeagueByXp(user.getTotalXp());
        League current = user.getCurrentLeague();
        if (current == null || !Objects.equals(current.getId(), derivedLeague.getId())) {
            user.setCurrentLeague(derivedLeague);
            log.info("Лига пользователя id={} обновлена: {}", user.getId(), derivedLeague.getNameKey());
        }
    }

    /**
     * Возвращает лидерборд выбранной лиги за текущую неделю. Без {@code requestedLeagueId} —
     * лидерборд текущей лиги пользователя. С параметром — указанной лиги, включая недостижимые
     * по прогрессу (просмотр любой лиги разрешён). При просмотре своей лиги — топ-10,
     * окно вокруг меня (если я не в топе) и моя позиция; при просмотре чужой лиги —
     * только топ-10, {@code windowEntries=[]} и нейтральный {@code myRanking}. Если у
     * пользователя нет {@code current_league_id} — присваивается Bronze через lazy
     * recheckLeague по totalXp. Несуществующий или {@code <= 0} {@code requestedLeagueId} —
     * {@link LeagueNotFoundException} (400 в handler).
     *
     * @param userDetails       данные аутентифицированного пользователя
     * @param requestedLeagueId идентификатор просматриваемой лиги (null = текущая лига пользователя)
     * @return ответ с лидербордом выбранной лиги
     */
    @Transactional
    public ResponseEntity<LeaderboardResponse> getLeaderboard(CustomUserDetails userDetails,
                                                              Long requestedLeagueId) {
        Long userId = userDetails.getUserId();
        User user = loadUserWithLeague(userId);
        League currentLeague = user.getCurrentLeague();
        League viewedLeague = resolveViewedLeague(requestedLeagueId, currentLeague);
        boolean viewingCurrentLeague = viewedLeague.getId().equals(currentLeague.getId());

        LocalDate weekStart = currentWeekStart();
        LocalDate weekEnd = weekStart.plusDays(6);
        long secondsUntilReset = secondsUntilNextReset(weekStart);

        List<LeaderboardResponse.LeaderboardEntry> topEntries =
                mapEntries(userWeeklyXpRepository.findTop10InLeague(viewedLeague.getId(), weekStart), 1);
        int participantsCount = (int) userWeeklyXpRepository
                .countParticipantsInLeague(viewedLeague.getId(), weekStart);

        LeaderboardResponse.MyRanking myRanking;
        List<LeaderboardResponse.LeaderboardEntry> windowEntries;

        if (!viewingCurrentLeague) {
            myRanking = new LeaderboardResponse.MyRanking(false, null, 0, false);
            windowEntries = List.of();
        } else {
            Optional<Integer> myXpOpt = userWeeklyXpRepository.findXp(userId, weekStart);
            boolean inWeeklyRanking = myXpOpt.isPresent();
            int myXp = myXpOpt.orElse(0);

            if (!inWeeklyRanking) {
                myRanking = new LeaderboardResponse.MyRanking(false, null, 0, false);
                windowEntries = List.of();
            } else {
                int myRank = (int) userWeeklyXpRepository.countAhead(currentLeague.getId(), weekStart, myXp, userId) + 1;
                boolean inTop = myRank <= 10;
                if (inTop) {
                    windowEntries = List.of();
                } else {
                    int offset = Math.max(0, myRank - 3);
                    int startRank = offset + 1;
                    windowEntries = mapEntries(
                            userWeeklyXpRepository.findWindow(currentLeague.getId(), weekStart, offset),
                            startRank);
                }
                myRanking = new LeaderboardResponse.MyRanking(true, myRank, myXp, inTop);
            }
        }

        LeaderboardResponse response = new LeaderboardResponse(
                leaderboardMapper.toLeagueSummary(viewedLeague),
                viewingCurrentLeague,
                participantsCount,
                weekStart,
                weekEnd,
                secondsUntilReset,
                topEntries,
                windowEntries,
                myRanking
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Резолвит просматриваемую лигу: при null — возвращает текущую лигу пользователя;
     * при некорректном (<= 0) или несуществующем id — кидает {@link LeagueNotFoundException}.
     *
     * @param requestedLeagueId идентификатор лиги из запроса (nullable)
     * @param currentLeague     текущая лига пользователя (fallback при null)
     * @return лига, чей лидерборд нужно показать
     */
    private League resolveViewedLeague(Long requestedLeagueId, League currentLeague) {
        if (requestedLeagueId == null) {
            return currentLeague;
        }
        if (requestedLeagueId <= 0) {
            throw new LeagueNotFoundException();
        }
        return findLeagueById(requestedLeagueId).orElseThrow(LeagueNotFoundException::new);
    }

    /**
     * Возвращает мини-карточку для дашборда: лига, ранг, недельный XP, all-time XP
     * и pending-уведомление о новой лиге.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return ответ с мини-карточкой
     */
    @Transactional
    public ResponseEntity<MyLeaderboardCardResponse> getMyMiniCard(CustomUserDetails userDetails) {
        Long userId = userDetails.getUserId();
        User user = loadUserWithLeague(userId);
        League currentLeague = user.getCurrentLeague();

        LocalDate weekStart = currentWeekStart();
        Optional<Integer> weeklyXpOpt = userWeeklyXpRepository.findXp(userId, weekStart);
        boolean inWeeklyRanking = weeklyXpOpt.isPresent();
        int weeklyXp = weeklyXpOpt.orElse(0);

        Integer rank = inWeeklyRanking
                ? (int) userWeeklyXpRepository.countAhead(currentLeague.getId(), weekStart, weeklyXp, userId) + 1
                : null;

        LeaderboardResponse.LeagueSummary pending = resolvePending(user);

        MyLeaderboardCardResponse response = new MyLeaderboardCardResponse(
                leaderboardMapper.toLeagueSummary(currentLeague),
                inWeeklyRanking,
                rank,
                weeklyXp,
                user.getTotalXp(),
                pending
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Возвращает справочник всех лиг и прогресс текущего пользователя до следующей лиги.
     * Для наивысшей лиги xpToNextLeague и nextLeagueId равны null.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return ответ со списком лиг
     */
    @Transactional
    public ResponseEntity<LeaguesResponse> getLeagues(CustomUserDetails userDetails) {
        User user = loadUserWithLeague(userDetails.getUserId());

        List<LeaguesResponse.LeagueInfo> leagueInfos = new ArrayList<>(leagueCache.size());
        for (League league : leagueCache) {
            leagueInfos.add(leaderboardMapper.toLeagueInfo(league));
        }

        League next = findNextLeague(user.getTotalXp());
        Long xpToNext = next == null ? null : next.getMinTotalXp() - user.getTotalXp();
        Long nextLeagueId = next == null ? null : next.getId();

        LeaguesResponse response = new LeaguesResponse(
                user.getCurrentLeague().getId(),
                user.getTotalXp(),
                leagueInfos,
                xpToNext,
                nextLeagueId
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Помечает pending-уведомление о новой лиге показанным: проставляет
     * users.last_seen_league_id = current_league_id. Идемпотентно.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return OkApiResponse с ok=true
     */
    @Transactional
    public ResponseEntity<OkApiResponse> markNotificationSeen(CustomUserDetails userDetails) {
        User user = loadUserWithLeague(userDetails.getUserId());
        user.setLastSeenLeague(user.getCurrentLeague());
        userRepository.save(user);
        log.info("Pending-уведомление помечено показанным: userId={}", user.getId());
        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Загружает пользователя и lazy-ассоциирует лигу по totalXp, если current_league_id null.
     * Используется как единая точка входа во все GET-методы.
     */
    private User loadUserWithLeague(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        if (user.getCurrentLeague() == null) {
            recheckLeague(user);
            userRepository.save(user);
        }
        return user;
    }

    /**
     * Определяет лигу по all-time XP: наибольшая лига с minTotalXp ≤ totalXp.
     * Поскольку Bronze имеет minTotalXp = 0, метод всегда возвращает non-null.
     */
    private League resolveLeagueByXp(long totalXp) {
        League result = leagueCache.get(0);
        for (League league : leagueCache) {
            if (league.getMinTotalXp() <= totalXp) {
                result = league;
            } else {
                break;
            }
        }
        return result;
    }

    /**
     * Возвращает следующую лигу после текущей по totalXp или null, если пользователь
     * в наивысшей лиге.
     */
    private League findNextLeague(long totalXp) {
        for (League league : leagueCache) {
            if (league.getMinTotalXp() > totalXp) {
                return league;
            }
        }
        return null;
    }

    /**
     * Собирает pending-уведомление: current_league выше last_seen_league → показываем модалку.
     * При totalXp == 0 (пользователь ещё не тренировался) модалку не показываем, чтобы
     * не уведомлять о стартовой лиге до первой активности. Модалка покажется после
     * первой тренировки — totalXp станет > 0, lastSeen останется null и current > lastSeen.
     */
    private LeaderboardResponse.LeagueSummary resolvePending(User user) {
        if (user.getTotalXp() == 0) {
            return null;
        }
        League current = user.getCurrentLeague();
        League lastSeen = user.getLastSeenLeague();
        if (lastSeen == null || current.getSortOrder() > lastSeen.getSortOrder()) {
            return leaderboardMapper.toLeagueSummary(current);
        }
        return null;
    }

    /**
     * Мапит результат native-запроса в список LeaderboardEntry, проставляя последовательные ранги.
     * Каждая строка — [userId BIGINT, name TEXT, avatarUrl TEXT, xp INTEGER].
     */
    private List<LeaderboardResponse.LeaderboardEntry> mapEntries(List<Object[]> rows, int startRank) {
        List<LeaderboardResponse.LeaderboardEntry> entries = new ArrayList<>(rows.size());
        int rank = startRank;
        for (Object[] row : rows) {
            Long userId = ((Number) row[0]).longValue();
            String name = (String) row[1];
            String avatarUrl = (String) row[2];
            int xp = ((Number) row[3]).intValue();
            entries.add(leaderboardMapper.buildEntry(rank++, userId, name, avatarUrl, xp));
        }
        return entries;
    }

    /**
     * Начало текущей недели — понедельник UTC.
     */
    private LocalDate currentWeekStart() {
        LocalDate today = LocalDate.now(clock.withZone(ZoneOffset.UTC));
        int diff = today.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        return today.minusDays(diff);
    }

    /**
     * Количество секунд до следующего понедельника 00:00 UTC.
     */
    private long secondsUntilNextReset(LocalDate weekStart) {
        LocalDateTime nextReset = weekStart.plusDays(7).atStartOfDay();
        LocalDateTime now = LocalDateTime.now(clock.withZone(ZoneOffset.UTC));
        long seconds = Duration.between(now, nextReset).getSeconds();
        return Math.max(0, seconds);
    }

    /**
     * Возвращает актуальный кеш лиг (для тестов и LeaderboardScheduler).
     */
    Optional<League> findLeagueById(Long id) {
        return leagueCache.stream().filter(l -> l.getId().equals(id)).findFirst();
    }
}
