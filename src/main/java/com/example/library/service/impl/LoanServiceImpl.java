package com.example.library.service.impl;

import com.example.library.dto.common.PageResponse;
import com.example.library.dto.loan.LoanRequest;
import com.example.library.dto.loan.LoanResponse;
import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.LoanStatus;
import com.example.library.entity.Member;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.LoanMapper;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import com.example.library.service.LoanService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class LoanServiceImpl implements LoanService {

    /** How many books a single member may hold at the same time. */
    public static final int MAX_ACTIVE_LOANS_PER_MEMBER = 5;

    /** Default loan period when the request does not specify one. */
    public static final int DEFAULT_LOAN_DAYS = 14;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanMapper loanMapper;

    public LoanServiceImpl(LoanRepository loanRepository,
                           BookRepository bookRepository,
                           MemberRepository memberRepository,
                           LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanMapper = loanMapper;
    }

    @Override
    public PageResponse<LoanResponse> findAll(Long memberId, LoanStatus status, Pageable pageable) {
        Page<Loan> page;
        if (memberId != null && status != null) {
            page = loanRepository.findByMemberIdAndStatus(memberId, status, pageable);
        } else if (memberId != null) {
            page = loanRepository.findByMemberId(memberId, pageable);
        } else if (status != null) {
            page = loanRepository.findByStatus(status, pageable);
        } else {
            page = loanRepository.findAll(pageable);
        }

        return PageResponse.from(page.map(loanMapper::toResponse));
    }

    @Override
    public LoanResponse findById(Long id) {
        Loan loan = loanRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", id));

        return loanMapper.toResponse(loan);
    }

    @Override
    @Transactional
    public LoanResponse borrow(LoanRequest request) {
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", request.bookId()));

        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member", request.memberId()));

        if (!member.canBorrow()) {
            throw new BusinessRuleException(
                    "Member " + member.getId() + " cannot borrow while the membership is " + member.getStatus());
        }

        if (!book.hasAvailableCopy()) {
            throw new BusinessRuleException("No available copies left for book " + book.getId());
        }

        if (loanRepository.existsByBookIdAndMemberIdAndStatus(book.getId(), member.getId(), LoanStatus.ACTIVE)) {
            throw new BusinessRuleException("Member " + member.getId()
                    + " already holds an active loan for book " + book.getId());
        }

        long activeLoans = loanRepository.countByMemberIdAndStatus(member.getId(), LoanStatus.ACTIVE);
        if (activeLoans >= MAX_ACTIVE_LOANS_PER_MEMBER) {
            throw new BusinessRuleException("Member " + member.getId() + " already holds the maximum of "
                    + MAX_ACTIVE_LOANS_PER_MEMBER + " active loans");
        }

        int loanDays = (request.loanDays() == null) ? DEFAULT_LOAN_DAYS : request.loanDays();
        LocalDate today = LocalDate.now();

        Loan loan = new Loan(book, member, today, today.plusDays(loanDays));

        // Same transaction: the copy count and the loan row commit together.
        book.decreaseAvailableCopies();

        Loan saved = loanRepository.save(loan);
        return loanMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LoanResponse returnBook(Long loanId) {
        Loan loan = loanRepository.findWithDetailsById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", loanId));

        if (!loan.isActive()) {
            throw new BusinessRuleException("Loan " + loanId + " was already returned on " + loan.getReturnDate());
        }

        loan.markReturned(LocalDate.now());
        loan.getBook().increaseAvailableCopies();

        return loanMapper.toResponse(loanRepository.save(loan));
    }
}
