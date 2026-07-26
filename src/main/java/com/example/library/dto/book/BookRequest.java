package com.example.library.dto.book;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(name = "BookRequest", description = "Payload used to create or update a book")
public record BookRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        @Schema(example = "Nineteen Eighty-Four", requiredMode = Schema.RequiredMode.REQUIRED)
        String title,

        @NotBlank(message = "ISBN is required")
        @Pattern(regexp = "^(\\d{10}|\\d{13})$", message = "ISBN must contain exactly 10 or 13 digits")
        @Schema(example = "9780451524935", requiredMode = Schema.RequiredMode.REQUIRED)
        String isbn,

        @NotNull(message = "Publication year is required")
        @Min(value = 1450, message = "Publication year must be 1450 or later")
        @Max(value = 2100, message = "Publication year must be 2100 or earlier")
        @Schema(example = "1949", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer publicationYear,

        @Size(max = 60, message = "Genre must not exceed 60 characters")
        @Schema(example = "Dystopian fiction")
        String genre,

        @NotNull(message = "Total copies is required")
        @Min(value = 1, message = "Total copies must be at least 1")
        @Max(value = 10000, message = "Total copies must not exceed 10000")
        @Schema(example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer totalCopies,

        @NotNull(message = "Author id is required")
        @Positive(message = "Author id must be a positive number")
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long authorId
) {
}
