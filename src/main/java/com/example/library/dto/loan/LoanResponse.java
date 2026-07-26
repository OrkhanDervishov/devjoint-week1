package com.example.library.dto.loan;

import com.example.library.dto.book.BookSummaryResponse;
import com.example.library.dto.member.MemberSummaryResponse;
import com.example.library.entity.LoanStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "LoanResponse", description = "Loan as returned by the API")
public record LoanResponse(
        Long id,
        BookSummaryResponse book,
        MemberSummaryResponse member,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status,

        @Schema(description = "True when the loan is still active and past its due date")
        boolean overdue
) {
}
