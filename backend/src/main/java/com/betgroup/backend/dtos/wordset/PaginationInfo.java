package com.betgroup.backend.dtos.wordset;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

/**
 * Метаданные пагинации в ответах API.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Метаданные пагинации")
public class PaginationInfo {

    @Schema(description = "Номер текущей страницы (с 0)", example = "0")
    private int page;

    @Schema(description = "Размер страницы", example = "20")
    private int size;

    @Schema(description = "Общее количество элементов", example = "42")
    private long totalElements;

    @Schema(description = "Общее количество страниц", example = "3")
    private int totalPages;

    @Schema(description = "Флаг последней страницы", example = "false")
    private boolean last;

    /**
     * Создаёт {@code PaginationInfo} из объекта {@link Page}.
     *
     * @param page объект страницы Spring Data
     * @return метаданные пагинации
     */
    public static PaginationInfo from(Page<?> page) {
        return new PaginationInfo(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast());
    }
}
