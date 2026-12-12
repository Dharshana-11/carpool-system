package com.carpool.carpool.exception;

public class DuplicateResourceException extends RuntimeException {

    private final String field;

    /** field = the form field the error belongs to ("email", "phone"), or null for a general error. */
    public DuplicateResourceException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}