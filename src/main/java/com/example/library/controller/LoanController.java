package com.example.library.controller;

import com.example.library.dto.common.ErrorResponse;
import com.example.library.dto.common.PageResponse;
import com.example.library.dto.loan.LoanRequest;
import com.example.library.dto.loan.LoanResponse;
import com.example.library.entity.LoanStatus;
import com.example.library.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/loans")
@Tag(name = "Loans", description = "Borrow and return books")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    @Operation(summary = "List loans",
            description = "Paged and sorted. Example: ?page=0&size=10&sort=dueDate,asc&status=ACTIVE")
    @ApiResponse(responseCode = "200", description = "Page of loans")
    public ResponseEntity<PageResponse<LoanResponse>> findAll(
            @Parameter(description = "Only loans of this member", example = "1")
            @RequestParam(required = false) Long memberId,

            @Parameter(description = "Only loans in this state", example = "ACTIVE")
            @RequestParam(required = false) LoanStatus status,

            @ParameterObject
            @PageableDefault(size = 10, sort = "dueDate", direction = Sort.Direction.ASC) Pageable pageable) {

        return ResponseEntity.ok(loanService.findAll(memberId, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one loan")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loan found"),
            @ApiResponse(responseCode = "404", description = "Loan does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoanResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Borrow a book",
            description = "Creates a loan and takes one copy off the shelf")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Loan created; Location header points to it"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Book or member does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "No copies left, loan limit reached, or membership not active",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoanResponse> borrow(@Valid @RequestBody LoanRequest request) {
        LoanResponse created = loanService.borrow(request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "Return a borrowed book",
            description = "State transition on an existing loan, so it returns 200 OK and not 201 Created")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Loan closed and the copy is back on the shelf"),
            @ApiResponse(responseCode = "404", description = "Loan does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Loan was already returned",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<LoanResponse> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.returnBook(id));
    }
}
