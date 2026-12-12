package com.carpool.carpool.exception;

public class BusinessRuleException extends RuntimeException {

    private final String field;

    /** field = the form field the message belongs to. */
    public BusinessRuleException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}