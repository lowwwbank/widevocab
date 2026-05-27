package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Лига лидерборда. Справочник из 6 записей, заполняется seed-миграцией.
 * Поля read-only после заполнения; изменения порогов — отдельной миграцией.
 */
@Entity
@Data
@Table(name = "leagues")
public class League {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ключ i18n для названия лиги (например, league.silver). */
    @Column(name = "name_key", nullable = false, unique = true, length = 64)
    private String nameKey;

    /** Минимальный all-time XP для вступления в лигу. */
    @Column(name = "min_total_xp", nullable = false)
    private long minTotalXp;

    /** Цвет лиги в hex-формате. */
    @Column(nullable = false, length = 16)
    private String color;

    /** Emoji-иконка лиги. */
    @Column(nullable = false, length = 16)
    private String icon;

    /** Порядок отображения (от низшей к высшей). */
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
}
