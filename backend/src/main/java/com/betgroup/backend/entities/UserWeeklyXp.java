package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Запись недельного XP пользователя.
 * Актуальная неделя: league_id и finalRank равны null.
 * Архивная неделя: league_id и finalRank проставлены LeaderboardScheduler в момент rollover.
 */
@Entity
@Data
@Table(name = "user_weekly_xp")
public class UserWeeklyXp {

    @EmbeddedId
    private UserWeeklyXpId id;

    /** Накопленный XP за неделю. */
    @Column(nullable = false)
    private int xp;

    /** Лига, в которой пользователь соревновался на момент rollover. NULL — неделя ещё актуальна. */
    @Column(name = "league_id")
    private Long leagueId;

    /** Финальный ранг в лиге по итогам недели. NULL — неделя ещё актуальна. */
    @Column(name = "final_rank")
    private Integer finalRank;
}
