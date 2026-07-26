package com.example.library.dto.loan;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(name = "LoanRequest", description = "Payload used to borrow a book")
public record LoanRequest(

        @NotNull(message = "Book id is required")
        @Positive(message = "Book id must be a positive number")
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long bookId,

        @NotNull(message = "Member id is required")
        @Positive(message = "Member id must be a positive number")
        @Schema(example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long memberId,

        @Min(value = 1, message = "Loan period must be at least 1 day")
        @Max(value = 90, message = "Loan period must not exceed 90 days")
        @Schema(description = "Optional loan period in days; defaults to 14", example = "14")
        Integer loanDays
) {
}
