package com.example.library.dto.author;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(name = "AuthorRequest", description = "Payload used to create or update an author")
public record AuthorRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 80, message = "First name must not exceed 80 characters")
        @Schema(example = "George", requiredMode = Schema.RequiredMode.REQUIRED)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 80, message = "Last name must not exceed 80 characters")
        @Schema(example = "Orwell", requiredMode = Schema.RequiredMode.REQUIRED)
        String lastName,

        @Past(message = "Birth date must be in the past")
        @Schema(example = "1903-06-25")
        LocalDate birthDate,

        @Size(max = 60, message = "Nationality must not exceed 60 characters")
        @Schema(example = "British")
        String nationality
) {
}
