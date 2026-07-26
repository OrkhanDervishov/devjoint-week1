package com.example.library.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.util.List;

/** Single error shape returned by every failing endpoint. */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(name = "ErrorResponse", description = "Standard error payload")
public record ErrorResponse(

        @Schema(description = "When the error was produced")
        OffsetDateTime timestamp,

        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "HTTP reason phrase", example = "Not Found")
        String error,

        @Schema(description = "Human readable explanation", example = "Book not found with id: 15")
        String message,

        @Schema(description = "Request path", example = "/api/v1/books/15")
        String path,

        @Schema(description = "Per-field problems, present only for validation errors")
        List<ValidationError> fieldErrors
) {

    public static ErrorResponse of(HttpStatus status, String message, String path) {
        return new ErrorResponse(OffsetDateTime.now(), status.value(), status.getReasonPhrase(), message, path, null);
    }

    public static ErrorResponse of(HttpStatus status, String message, String path, List<ValidationError> fieldErrors) {
        return new ErrorResponse(OffsetDateTime.now(), status.value(), status.getReasonPhrase(), message, path, fieldErrors);
    }
}
