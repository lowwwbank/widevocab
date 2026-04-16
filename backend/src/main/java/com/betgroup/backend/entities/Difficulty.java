package com.betgroup.backend.entities;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Уровень сложности набора слов.
 */
@Schema(description = "Уровень сложности набора слов")
public enum Difficulty {

    /** Начальный уровень. */
    @Schema(description = "Начальный уровень")
    BEGINNER,

    /** Средний уровень. */
    @Schema(description = "Средний уровень")
    INTERMEDIATE,

    /** Продвинутый уровень. */
    @Schema(description = "Продвинутый уровень")
    ADVANCED
}
