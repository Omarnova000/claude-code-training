package com.kousen.cert.controller;

import com.kousen.cert.model.CertificateRequest.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @SuppressWarnings("unchecked")
    void shouldMapValidationExceptionToBadRequestWithFieldError() {
        // When
        ProblemDetail problem = handler.handleValidationException(
                new ValidationException("purchaserName", "Name is required"));

        // Then
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Validation Error");
        assertThat(problem.getDetail()).isEqualTo("Name is required");
        assertThat(problem.getProperties()).containsKey("timestamp");
        Map<String, String> errors = (Map<String, String>) problem.getProperties().get("errors");
        assertThat(errors).containsEntry("purchaserName", "Name is required");
    }

    @Test
    void shouldMapIllegalArgumentExceptionToBadRequest() {
        // When
        ProblemDetail problem = handler.handleIllegalArgumentException(
                new IllegalArgumentException("bad input"));

        // Then
        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getTitle()).isEqualTo("Bad Request");
        assertThat(problem.getDetail()).isEqualTo("bad input");
        assertThat(problem.getType().toString()).endsWith("/errors/bad-request");
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldHandleClassLevelBindingErrorsWithoutClassCastException() throws Exception {
        var binding = new org.springframework.validation.BeanPropertyBindingResult(new Object(), "certificateRequest");
        binding.addError(new org.springframework.validation.ObjectError("certificateRequest", "Request is inconsistent"));
        binding.addError(new org.springframework.validation.FieldError("certificateRequest", "bookTitle", "Invalid book title"));
        var ex = new org.springframework.web.bind.MethodArgumentNotValidException(
                new org.springframework.core.MethodParameter(Object.class.getMethod("toString"), -1), binding);

        ProblemDetail problem = handler.handleValidationExceptions(ex);

        Map<String, String> errors = (Map<String, String>) problem.getProperties().get("errors");
        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(errors).containsEntry("bookTitle", "Invalid book title")
                .containsEntry("certificateRequest", "Request is inconsistent");
    }
}
