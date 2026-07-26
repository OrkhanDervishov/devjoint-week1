package com.example.library.dto.author;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Flat author view embedded inside a book response. It has no {@code books}
 * field, so the object graph terminates here and JSON can never recurse.
 */
@Schema(name = "AuthorSummaryResponse", description = "Compact author reference")
public record AuthorSummaryResponse(
        Long id,
        String fullName
) {
}
