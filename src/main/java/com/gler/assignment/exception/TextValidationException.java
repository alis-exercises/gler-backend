package com.gler.assignment.exception;

public class TextValidationException extends IllegalArgumentException {
    
    public TextValidationException(String message) {
        super(message);
    }

    public TextValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
