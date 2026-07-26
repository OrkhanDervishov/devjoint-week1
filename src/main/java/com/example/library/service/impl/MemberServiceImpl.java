package com.example.library.service.impl;

import com.example.library.dto.common.PageResponse;
import com.example.library.dto.member.MemberRequest;
import com.example.library.dto.member.MemberResponse;
import com.example.library.entity.LoanStatus;
import com.example.library.entity.Member;
import com.example.library.entity.MembershipStatus;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.MemberMapper;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import com.example.library.service.MemberService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;
    private final MemberMapper memberMapper;

    public MemberServiceImpl(MemberRepository memberRepository,
                             LoanRepository loanRepository,
                             MemberMapper memberMapper) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
        this.memberMapper = memberMapper;
    }

    @Override
    public PageResponse<MemberResponse> findAll(MembershipStatus status, Pageable pageable) {
        Page<Member> page = (status == null)
                ? memberRepository.findAll(pageable)
                : memberRepository.findByStatus(status, pageable);

        return PageResponse.from(page.map(memberMapper::toResponse));
    }

    @Override
    public MemberResponse findById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));

        return memberMapper.toResponse(member);
    }

    @Override
    @Transactional
    public MemberResponse create(MemberRequest request) {
        String email = request.email().trim().toLowerCase();

        if (memberRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Member", "email", email);
        }

        Member saved = memberRepository.save(memberMapper.toEntity(request));
        return memberMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));

        String email = request.email().trim().toLowerCase();
        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Member", "email", email);
        }

        memberMapper.updateEntity(member, request);
        return memberMapper.toResponse(memberRepository.save(member));
    }

    @Override
    @Transactional
    public MemberResponse updateStatus(Long id, MembershipStatus status) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));

        if (status != MembershipStatus.ACTIVE
                && loanRepository.existsByMemberIdAndStatus(id, LoanStatus.ACTIVE)) {
            throw new BusinessRuleException(
                    "Membership cannot be set to " + status + " while the member has active loans");
        }

        member.setStatus(status);
        return memberMapper.toResponse(memberRepository.save(member));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));

        if (loanRepository.existsByMemberIdAndStatus(id, LoanStatus.ACTIVE)) {
            throw new BusinessRuleException("Member cannot be deleted while they have active loans");
        }

        long loanHistory = loanRepository.countByMemberId(id);
        if (loanHistory > 0) {
            throw new BusinessRuleException("Member cannot be deleted: " + loanHistory
                    + " loan record(s) reference them");
        }

        memberRepository.delete(member);
    }
}
