package com.example.library.mapper;

import com.example.library.dto.loan.LoanResponse;
import com.example.library.entity.Loan;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {

    private final BookMapper bookMapper;
    private final MemberMapper memberMapper;

    public LoanMapper(BookMapper bookMapper, MemberMapper memberMapper) {
        this.bookMapper = bookMapper;
        this.memberMapper = memberMapper;
    }

    public LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                bookMapper.toSummary(loan.getBook()),
                memberMapper.toSummary(loan.getMember()),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus(),
                loan.isOverdue()
        );
    }
}
