package com.example.library.dto.author;

import com.example.library.dto.book.BookSummaryResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

/**
 * Returned by {@code GET /api/v1/authors/{id}} only. Books are flat summaries,
 * so the graph is Author -> BookSummary and stops - no back reference.
 */
@Schema(name = "AuthorDetailResponse", description = "Author with the books written by them")
public record AuthorDetailResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        LocalDate birthDate,
        String nationality,
        List<BookSummaryResponse> books
) {
}
