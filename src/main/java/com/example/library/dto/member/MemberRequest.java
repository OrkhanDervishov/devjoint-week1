package com.example.library.dto.member;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(name = "MemberRequest", description = "Payload used to create or update a member")
public record MemberRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 80, message = "First name must not exceed 80 characters")
        @Schema(example = "Ada", requiredMode = Schema.RequiredMode.REQUIRED)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 80, message = "Last name must not exceed 80 characters")
        @Schema(example = "Lovelace", requiredMode = Schema.RequiredMode.REQUIRED)
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a well-formed address")
        @Size(max = 120, message = "Email must not exceed 120 characters")
        @Schema(example = "ada.lovelace@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,

        @Pattern(regexp = "^[+]?[0-9 ()\\-]{7,30}$", message = "Phone must be 7-30 digits and may start with +")
        @Schema(example = "+994 50 123 45 67")
        String phone
) {
}
