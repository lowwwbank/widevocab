package com.betgroup.backend.dtos.wordset;

import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.util.List;

/**
 * Запрос на обновление набора слов (админ).
 * Все поля опциональны. Если передан список words — выполняется полная замена.
 */
@Data
@Schema(description = "Запрос на обновление набора слов")
public class CatalogUpdateWordSetRequest {

    @Schema(description = "Новое название", nullable = true)
    private String name;

    @Schema(description = "Новое краткое описание", nullable = true)
    private String shortDescription;

    @Schema(description = "Новое полное описание", nullable = true)
    private String fullDescription;

    @Schema(description = "Новая сложность", nullable = true)
    private Difficulty difficulty;

    @Schema(description = "Новая категория", nullable = true)
    private Category category;

    @Schema(description = "Новый URL обложки", nullable = true)
    private String imageUrl;

    @Schema(description = "Новый список слов. Если передан — все старые слова удаляются, создаются новые.", nullable = true)
    @Valid
    private List<CatalogCreateWordSetRequest.WordItemRequest> words;
}
