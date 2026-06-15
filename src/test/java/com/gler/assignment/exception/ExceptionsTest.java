package com.gler.assignment.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ExceptionsTest {

    @Test
    void textValidationException_supportsMessageAndCause() {
        RuntimeException cause = new RuntimeException("root");
        TextValidationException withMessage = new TextValidationException("invalid text");
        TextValidationException withCause = new TextValidationException("invalid text", cause);

        assertEquals("invalid text", withMessage.getMessage());
        assertEquals("invalid text", withCause.getMessage());
        assertSame(cause, withCause.getCause());
    }

    @Test
    void upstreamApiException_supportsMessageAndCause() {
        RuntimeException cause = new RuntimeException("root");
        UpstreamApiException withMessage = new UpstreamApiException("upstream down");
        UpstreamApiException withCause = new UpstreamApiException("upstream down", cause);

        assertEquals("upstream down", withMessage.getMessage());
        assertEquals("upstream down", withCause.getMessage());
        assertSame(cause, withCause.getCause());
    }
}
