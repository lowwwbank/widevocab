package com.betgroup.backend.dtos.study;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO слова с переводом и аудио.
 */
@Data
@Schema(description = "DTO слова с переводом и ссылкой на аудио")
public class WordDto {

    @Schema(description = "Слово на изучаемом языке")
    private String word;

    @Schema(description = "Перевод слова на родной язык")
    private String translation;

    @Schema(description = "URL аудиофайла с произношением слова")
    private String audio;
}
