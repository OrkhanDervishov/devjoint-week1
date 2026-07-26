package com.example.library.dto.member;

import com.example.library.entity.MembershipStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(name = "MemberStatusRequest", description = "Payload used to change a membership status")
public record MemberStatusRequest(

        @NotNull(message = "Status is required (ACTIVE, SUSPENDED or EXPIRED)")
        @Schema(example = "SUSPENDED", requiredMode = Schema.RequiredMode.REQUIRED)
        MembershipStatus status
) {
}
