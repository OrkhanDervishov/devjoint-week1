package com.example.library.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable pagination envelope. Spring's {@code PageImpl} is deliberately not
 * serialized directly - its JSON shape is not part of the public API contract.
 */
@Schema(description = "Paged result wrapper")
public record PageResponse<T>(

        @Schema(description = "Items of the current page")
        List<T> content,

        @Schema(description = "Zero-based page index", example = "0")
        int page,

        @Schema(description = "Requested page size", example = "10")
        int size,

        @Schema(description = "Total number of matching rows", example = "42")
        long totalElements,

        @Schema(description = "Total number of pages", example = "5")
        int totalPages,

        @Schema(description = "True when this is the first page")
        boolean first,

        @Schema(description = "True when this is the last page")
        boolean last,

        @Schema(description = "Sort that was applied", example = "title: ASC")
        String sort
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                page.getSort().isSorted() ? page.getSort().toString() : "unsorted"
        );
    }
}
