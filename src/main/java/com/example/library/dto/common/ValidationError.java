package com.example.library.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ValidationError", description = "One rejected field")
public record ValidationError(

        @Schema(description = "Rejected field name", example = "isbn")
        String field,

        @Schema(description = "Value that was rejected", example = "123")
        Object rejectedValue,

        @Schema(description = "Why it was rejected", example = "ISBN must contain exactly 10 or 13 digits")
        String message
) {
}
