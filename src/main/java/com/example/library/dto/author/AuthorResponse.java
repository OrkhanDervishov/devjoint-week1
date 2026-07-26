package com.example.library.dto.author;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "AuthorResponse", description = "Author as returned by the API")
public record AuthorResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        LocalDate birthDate,
        String nationality
) {
}
