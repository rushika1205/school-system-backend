
package com.schoolportal.User.Exception;

import com.schoolportal.studentSection.admission.exception.InvalidAdmissionException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Common response builder
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String error,
            String message,
            Object details) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("timestamp", LocalDateTime.now());
        response.put("status", status.value());
        response.put("error", error);
        response.put("message", message);

        if (details != null) {
            response.put("details", details);
        }

        return ResponseEntity.status(status).body(response);
    }

    // ==========================================
    // 404 - RESOURCE NOT FOUND
    // ==========================================

    // User / Admission ResourceNotFoundException
    @ExceptionHandler({
            com.schoolportal.studentSection.admission.exception.ResourceNotFoundException.class,
            com.schoolportal.schoolportal_teacher.exception.ResourceNotFoundException.class,
            com.schoolportal.Dept.Exception.ResourceNotFoundException.class
    })
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(
            RuntimeException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getMessage(),
                null
        );
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, Object>> handleNoSuchElement(
            NoSuchElementException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getMessage(),
                null
        );
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUrlNotFound(
            NoResourceFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Not Found",
                ex.getMessage(),
                null
        );
    }

    // ==========================================
    // 400 - BAD REQUEST
    // ==========================================

    // Admission exception
    @ExceptionHandler(InvalidAdmissionException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidAdmission(
            InvalidAdmissionException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid Admission Request",
                ex.getMessage(),
                null
        );
    }

    // Illegal argument
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(
            IllegalArgumentException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                ex.getMessage(),
                null
        );
    }

    // Validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        for (FieldError fieldError :
                ex.getBindingResult().getFieldErrors()) {

            errors.put(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
            );
        }

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                "Please check the submitted form fields",
                errors
        );
    }

    // Invalid parameter type
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        String message = "Invalid value '" + ex.getValue()
                + "' for parameter '" + ex.getName() + "'";

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid Parameter",
                message,
                null
        );
    }

    // ==========================================
    // 403 - FORBIDDEN
    // ==========================================

    @ExceptionHandler(EmailNotVerifiedException.class)
    public ResponseEntity<Map<String, Object>> handleEmailNotVerified(
            EmailNotVerifiedException ex) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Forbidden",
                ex.getMessage(),
                null
        );
    }

    // ==========================================
    // 405 - METHOD NOT ALLOWED
    // ==========================================

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException ex) {

        return buildResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Method Not Allowed",
                ex.getMessage(),
                null
        );
    }

    // ==========================================
    // 409 - DUPLICATE RESOURCE
    // ==========================================

    @ExceptionHandler(
            com.schoolportal.schoolportal_teacher.exception.DuplicateResourceException.class
    )
    public ResponseEntity<Map<String, Object>> handleDuplicateResource(
            com.schoolportal.schoolportal_teacher.exception.DuplicateResourceException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Conflict",
                ex.getMessage(),
                null
        );
    }

    // ==========================================
    // RESPONSE STATUS EXCEPTION
    // ==========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(
            ResponseStatusException ex) {

        HttpStatus status = HttpStatus.resolve(
                ex.getStatusCode().value()
        );

        if (status == null) {
            return ResponseEntity.status(ex.getStatusCode())
                    .body(Map.of(
                            "timestamp", LocalDateTime.now(),
                            "status", ex.getStatusCode().value(),
                            "error", "Request Failed",
                            "message", ex.getReason() != null
                                    ? ex.getReason()
                                    : "Request failed"
                    ));
        }

        return buildResponse(
                status,
                status.getReasonPhrase(),
                ex.getReason() != null
                        ? ex.getReason()
                        : "Request failed",
                null
        );
    }

    // ==========================================
    // 500 - INTERNAL SERVER ERROR
    // ==========================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(
            Exception ex) {

        ex.printStackTrace();

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Something went wrong. Please try again later.",
                null
        );
    }
}
