package com.example.library.mapper;

import com.example.library.dto.member.MemberRequest;
import com.example.library.dto.member.MemberResponse;
import com.example.library.dto.member.MemberSummaryResponse;
import com.example.library.entity.Member;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class MemberMapper {

    public MemberResponse toResponse(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getFullName(),
                member.getEmail(),
                member.getPhone(),
                member.getMembershipDate(),
                member.getStatus()
        );
    }

    public MemberSummaryResponse toSummary(Member member) {
        return new MemberSummaryResponse(member.getId(), member.getFullName(), member.getEmail());
    }

    /** Membership date and status are server-owned, never taken from the request. */
    public Member toEntity(MemberRequest request) {
        return new Member(
                request.firstName().trim(),
                request.lastName().trim(),
                request.email().trim().toLowerCase(),
                normalize(request.phone()),
                LocalDate.now()
        );
    }

    public void updateEntity(Member member, MemberRequest request) {
        member.setFirstName(request.firstName().trim());
        member.setLastName(request.lastName().trim());
        member.setEmail(request.email().trim().toLowerCase());
        member.setPhone(normalize(request.phone()));
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
