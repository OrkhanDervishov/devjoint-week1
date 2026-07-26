package com.example.library.dto.member;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "MemberSummaryResponse", description = "Compact member reference")
public record MemberSummaryResponse(
        Long id,
        String fullName,
        String email
) {
}
