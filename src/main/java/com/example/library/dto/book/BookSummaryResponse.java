package com.example.library.dto.book;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "BookSummaryResponse", description = "Compact book reference")
public record BookSummaryResponse(
        Long id,
        String title,
        String isbn
) {
}
