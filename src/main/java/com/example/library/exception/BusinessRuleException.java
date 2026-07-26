package com.example.library.exception;

/**
 * Mapped to HTTP 409 - the request is syntactically valid but conflicts with
 * the current state of the resource (no copies left, loan limit reached, ...).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
