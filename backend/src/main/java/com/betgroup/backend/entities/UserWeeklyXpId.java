package com.betgroup.backend.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Композитный ключ записи недельного XP: (user_id, week_start).
 */
@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class UserWeeklyXpId implements Serializable {

    /** Идентификатор пользователя. */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Понедельник UTC, с которого стартует неделя. */
    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;
}
