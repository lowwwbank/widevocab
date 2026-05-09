package com.betgroup.backend.repository;

import com.betgroup.backend.entities.UserWeeklyXp;
import com.betgroup.backend.entities.UserWeeklyXpId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий недельного XP. Чтение топа и окна — native SQL с ROW_NUMBER(),
 * запись — UPSERT через ON CONFLICT. Индекс (week_start, xp DESC, user_id) обеспечивает чтение топ-10 и ранга за O(log n).
 */
@Repository
public interface UserWeeklyXpRepository extends JpaRepository<UserWeeklyXp, UserWeeklyXpId> {

    /**
     * Атомарный UPSERT недельного XP: при наличии записи — прибавляет points к xp,
     * иначе создаёт запись с xp = points. league_id/final_rank не трогает — они заполняются
     * только при rollover через weeklyRollover().
     *
     * @param userId    идентификатор пользователя
     * @param weekStart начало недели (понедельник UTC)
     * @param points    прибавка XP (может быть отрицательной при корректировке)
     */
    @Modifying
    @Query(value = """
            INSERT INTO user_weekly_xp (user_id, week_start, xp, league_id, final_rank)
            VALUES (:userId, :weekStart, :points, NULL, NULL)
            ON CONFLICT (user_id, week_start)
            DO UPDATE SET xp = user_weekly_xp.xp + EXCLUDED.xp
            """, nativeQuery = true)
    void upsertXp(@Param("userId") Long userId,
                  @Param("weekStart") LocalDate weekStart,
                  @Param("points") int points);

    /**
     * Возвращает недельный XP пользователя за указанную неделю.
     *
     * @param userId    идентификатор пользователя
     * @param weekStart начало недели
     * @return XP за неделю или 0, если записи нет
     */
    @Query(value = """
            SELECT COALESCE(xp, 0) FROM user_weekly_xp
            WHERE user_id = :userId AND week_start = :weekStart
            """, nativeQuery = true)
    Optional<Integer> findXp(@Param("userId") Long userId,
                             @Param("weekStart") LocalDate weekStart);

    /**
     * Возвращает топ-10 участников лиги за неделю. Сортировка xp DESC, user_id ASC —
     * детерминированная при равенстве XP.
     *
     * @param leagueId  идентификатор лиги
     * @param weekStart начало недели
     * @return список строк топа: [userId BIGINT, name TEXT, avatarUrl TEXT, xp INTEGER]
     */
    @Query(value = """
            SELECT u.id        AS user_id,
                   u.login     AS name,
                   u.avatar_url AS avatar_url,
                   uwx.xp      AS xp
            FROM user_weekly_xp uwx
            JOIN users u ON u.id = uwx.user_id
            WHERE u.current_league_id = :leagueId AND uwx.week_start = :weekStart
            ORDER BY uwx.xp DESC, uwx.user_id ASC
            LIMIT 10
            """, nativeQuery = true)
    List<Object[]> findTop10InLeague(@Param("leagueId") Long leagueId,
                                     @Param("weekStart") LocalDate weekStart);

    /**
     * Возвращает окно вокруг указанной позиции пользователя: 2 строки сверху, он сам, 1 снизу.
     * Использует OFFSET (myRank - 3), LIMIT 4 — за счёт детерминированной сортировки по user_id ASC
     * результат стабилен между запросами.
     *
     * @param leagueId  идентификатор лиги
     * @param weekStart начало недели
     * @param offset    myRank - 3 (1-based), не меньше 0
     * @return 4 строки: [userId, name, avatarUrl, xp]
     */
    @Query(value = """
            SELECT u.id        AS user_id,
                   u.login     AS name,
                   u.avatar_url AS avatar_url,
                   uwx.xp      AS xp
            FROM user_weekly_xp uwx
            JOIN users u ON u.id = uwx.user_id
            WHERE u.current_league_id = :leagueId AND uwx.week_start = :weekStart
            ORDER BY uwx.xp DESC, uwx.user_id ASC
            LIMIT 4 OFFSET :offset
            """, nativeQuery = true)
    List<Object[]> findWindow(@Param("leagueId") Long leagueId,
                              @Param("weekStart") LocalDate weekStart,
                              @Param("offset") int offset);

    /**
     * Считает количество участников лиги с XP выше указанного (или с таким же XP, но user_id меньше).
     * Ранг пользователя = результат + 1.
     *
     * @param leagueId  идентификатор лиги
     * @param weekStart начало недели
     * @param myXp      текущий XP пользователя
     * @param myUserId  идентификатор текущего пользователя
     * @return количество пользователей впереди
     */
    @Query(value = """
            SELECT COUNT(*) FROM user_weekly_xp uwx
            JOIN users u ON u.id = uwx.user_id
            WHERE u.current_league_id = :leagueId
              AND uwx.week_start = :weekStart
              AND (uwx.xp > :myXp OR (uwx.xp = :myXp AND uwx.user_id < :myUserId))
            """, nativeQuery = true)
    long countAhead(@Param("leagueId") Long leagueId,
                    @Param("weekStart") LocalDate weekStart,
                    @Param("myXp") int myXp,
                    @Param("myUserId") Long myUserId);

    /**
     * Возвращает полное количество участников указанной лиги за неделю — всех пользователей
     * с {@code current_league_id = leagueId}, у которых есть строка в {@code user_weekly_xp}
     * за заданную {@code week_start}. Используется для поля {@code participantsCount} в ответе
     * лидерборда.
     *
     * @param leagueId  идентификатор лиги
     * @param weekStart начало недели (понедельник UTC)
     * @return количество участников
     */
    @Query(value = """
            SELECT COUNT(*)
            FROM user_weekly_xp uwx
            JOIN users u ON u.id = uwx.user_id
            WHERE u.current_league_id = :leagueId
              AND uwx.week_start = :weekStart
            """, nativeQuery = true)
    long countParticipantsInLeague(@Param("leagueId") Long leagueId,
                                   @Param("weekStart") LocalDate weekStart);

    /**
     * Архивирует прошлую неделю — проставляет league_id (по текущей лиге пользователя)
     * и final_rank (через ROW_NUMBER в рамках лиги). Идемпотентно: повторный запуск
     * не меняет уже заархивированные строки (WHERE final_rank IS NULL).
     *
     * @param weekStart начало архивируемой недели
     * @return количество заархивированных строк
     */
    @Modifying
    @Query(value = """
            UPDATE user_weekly_xp uwx
            SET league_id  = ranked.league_id,
                final_rank = ranked.rank
            FROM (
                SELECT uwx_inner.user_id,
                       uwx_inner.week_start,
                       u.current_league_id AS league_id,
                       ROW_NUMBER() OVER (
                           PARTITION BY u.current_league_id
                           ORDER BY uwx_inner.xp DESC, uwx_inner.user_id ASC
                       ) AS rank
                FROM user_weekly_xp uwx_inner
                JOIN users u ON u.id = uwx_inner.user_id
                WHERE uwx_inner.week_start = :weekStart
                  AND uwx_inner.final_rank IS NULL
            ) AS ranked
            WHERE uwx.user_id = ranked.user_id
              AND uwx.week_start = ranked.week_start
            """, nativeQuery = true)
    int archiveWeek(@Param("weekStart") LocalDate weekStart);
}
