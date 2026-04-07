package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO аудиозаписи произношения слова.
 * Плоская структура без обратных ссылок на Word — используется для отдачи аудио
 * через эндпоинт /api/dictionary/word/audio, чтобы не утекала JPA-сущность WordAudio
 * с двусторонней связью (Jackson уходит в рекурсивный обход графа).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Метаданные аудиозаписи произношения слова")
public class WordAudioDto {

    @Schema(description = "Идентификатор аудиозаписи", example = "42")
    private Long id;

    @Schema(description = "Бинарные данные аудиофайла (base64)")
    private byte[] audioData;

    @Schema(description = "Формат аудиофайла", example = "mp3")
    private String format;

    @Schema(description = "Длительность аудио в секундах", example = "1.23")
    private double duration;
}
