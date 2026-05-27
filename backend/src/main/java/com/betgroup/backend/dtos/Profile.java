package com.betgroup.backend.dtos;

import com.betgroup.backend.entities.Role;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.Map;

/**
 * Профиль пользователя с основной информацией и настройками языка.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Профиль пользователя")
public class Profile {

    @Schema(description = "Код нативного языка пользователя (язык интерфейса)")
    private String nativeLanguage;

    @Schema(description = "Код изучаемого языка")
    private String studyLanguage;

    @Schema(description = "Карта доступных нативных языков (код → название)")
    private Map<String, String> nativeLanguages;

    @Schema(description = "Карта доступных изучаемых языков (код → название)")
    private Map<String, String> studyLanguages;

    @Schema(description = "Имя пользователя")
    private String name;

    @Schema(description = "Электронная почта пользователя")
    private String email;

    @Schema(description = "Идентификатор пользователя")
    private String userId;

    @Schema(description = "URL аватара пользователя")
    private String avatarUrl;

    @Schema(description = "Дата последней тренировки", example = "01.04.2026")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd.MM.yyyy")
    private LocalDate lastDateTraining;

    @Schema(description = "Роль пользователя в системе. USER — обычный, ADMIN — доступ к управлению наборами слов.",
            example = "USER")
    private Role role;
}
