package com.example.library.service;

import com.example.library.dto.common.PageResponse;
import com.example.library.dto.loan.LoanRequest;
import com.example.library.dto.loan.LoanResponse;
import com.example.library.entity.LoanStatus;
import org.springframework.data.domain.Pageable;

public interface LoanService {

    PageResponse<LoanResponse> findAll(Long memberId, LoanStatus status, Pageable pageable);

    LoanResponse findById(Long id);

    /** Borrow a copy: creates the loan and decreases the available copies. */
    LoanResponse borrow(LoanRequest request);

    /** Give the copy back: closes the loan and increases the available copies. */
    LoanResponse returnBook(Long loanId);
}
