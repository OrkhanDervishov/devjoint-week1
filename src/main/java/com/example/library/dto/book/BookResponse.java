package com.example.library.dto.book;

import com.example.library.dto.author.AuthorSummaryResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "BookResponse", description = "Book as returned by the API")
public record BookResponse(
        Long id,
        String title,
        String isbn,
        Integer publicationYear,
        String genre,
        int totalCopies,
        int availableCopies,

        @Schema(description = "Flat author reference - stops the object graph, no recursion")
        AuthorSummaryResponse author
) {
}
