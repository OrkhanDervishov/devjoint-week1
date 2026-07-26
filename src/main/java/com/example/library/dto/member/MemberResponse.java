package com.example.library.dto.member;

import com.example.library.entity.MembershipStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "MemberResponse", description = "Member as returned by the API")
public record MemberResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        LocalDate membershipDate,
        MembershipStatus status
) {
}
