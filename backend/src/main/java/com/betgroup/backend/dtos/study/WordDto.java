package com.betgroup.backend.dtos.study;

import com.betgroup.backend.dtos.WordAudioDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO слова с переводом и аудио.
 */
@Data
@Schema(description = "DTO слова с переводом и аудио")
public class WordDto {

    @Schema(description = "Идентификатор записи слова в словаре пользователя")
    private Long wordId;

    @Schema(description = "Слово на изучаемом языке")
    private String word;

    @Schema(description = "Перевод слова на родной язык")
    private String translation;

    @Schema(description = "Аудиозапись произношения (null для языков без backend TTS)")
    private WordAudioDto audio;
}
