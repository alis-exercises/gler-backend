package com.gler.assignment.exception;

import com.gler.assignment.dto.ErrorResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleUpstreamApiException_returnsBadGateway() {
        ResponseEntity<ErrorResponse> response = handler.handleUpstreamApiException(
                new UpstreamApiException("boom"),
                request("/api/v1/forcast")
        );

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(502, response.getBody().getStatus());
        assertEquals("Upstream API Unreachable", response.getBody().getError());
        assertEquals("Connection to the upstream is unreachable", response.getBody().getMessage());
    }

    @Test
    void handleCallNotPermittedException_returnsServiceUnavailable() {
        CircuitBreaker cb = CircuitBreaker.ofDefaults("openmeteo-api");
        CallNotPermittedException ex = CallNotPermittedException.createCallNotPermittedException(cb);

        ResponseEntity<ErrorResponse> response = handler.handleCallNotPermittedException(
                ex,
                request("/api/v1/forcast")
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(503, response.getBody().getStatus());
        assertEquals("Service Temporarily Unavailable", response.getBody().getError());
    }

    @Test
    void handleHttpMessageNotReadableException_handlesEmptyAndInvalidJson() {
        ResponseEntity<ErrorResponse> emptyResponse = handler.handleHttpMessageNotReadableException(
                new HttpMessageNotReadableException("No content to map due to end-of-input"),
                request("/api/v1/forcast")
        );
        ResponseEntity<ErrorResponse> invalidResponse = handler.handleHttpMessageNotReadableException(
                new HttpMessageNotReadableException("Unexpected character"),
                request("/api/v1/forcast")
        );

        assertEquals(HttpStatus.BAD_REQUEST, emptyResponse.getStatusCode());
        assertEquals("Request body cannot be empty", emptyResponse.getBody().getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, invalidResponse.getStatusCode());
        assertEquals("Invalid JSON request body", invalidResponse.getBody().getMessage());
    }

    @Test
    void handleConstraintViolationException_usesViolationMessage() {
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = Mockito.mock(ConstraintViolation.class);
        Mockito.when(violation.getMessage()).thenReturn("Date is required");

        ConstraintViolationException ex = new ConstraintViolationException(Set.of(violation));
        ResponseEntity<ErrorResponse> response = handler.handleConstraintViolationException(ex, request("/api/v1/forcast"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Date is required", response.getBody().getMessage());
    }

    @Test
    void handleValidationExceptions_usesFieldErrorMessage() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "date", "Date is required"));

        Method method = DummyMethods.class.getDeclaredMethod("dummyMethod", String.class);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(
                new org.springframework.core.MethodParameter(method, 0),
                bindingResult
        );

        ResponseEntity<ErrorResponse> response = handler.handleValidationExceptions(ex, request("/api/v1/forcast"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Date is required", response.getBody().getMessage());
    }

    @Test
    void handleMissingParams_returnsBadRequestWithParameterName() {
        MissingServletRequestParameterException ex = new MissingServletRequestParameterException("text", "String");
        ResponseEntity<ErrorResponse> response = handler.handleMissingParams(ex, request("/api/v1/replace"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Required parameter 'text' is missing", response.getBody().getMessage());
    }

    @Test
    void handleTextValidationException_returnsBadRequest() {
        ResponseEntity<ErrorResponse> response = handler.handleTextValidationException(
                new TextValidationException("text must be at least 2 characters"),
                request("/api/v1/replace")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("text must be at least 2 characters", response.getBody().getMessage());
    }

    @Test
    void handleIllegalArgumentException_returnsBadRequest() {
        ResponseEntity<ErrorResponse> response = handler.handleIllegalArgumentException(
                new IllegalArgumentException("invalid value"),
                request("/api/v1/replace")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("invalid value", response.getBody().getMessage());
    }

    @Test
    void handleGenericException_returnsInternalServerError() {
        ResponseEntity<ErrorResponse> response = handler.handleGenericException(
                new RuntimeException("boom"),
                request("/api/v1/forcast")
        );

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("An unexpected error occurred", response.getBody().getMessage());
    }

    private HttpServletRequest request(String uri) {
        HttpServletRequest req = Mockito.mock(HttpServletRequest.class);
        Mockito.when(req.getRequestURI()).thenReturn(uri);
        return req;
    }

    private static class DummyMethods {
        @SuppressWarnings("unused")
        public void dummyMethod(String value) {
        }
    }
}
