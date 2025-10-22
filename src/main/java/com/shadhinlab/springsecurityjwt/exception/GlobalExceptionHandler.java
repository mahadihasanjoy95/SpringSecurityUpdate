// src/main/java/com/shadhinlab/springsecurityjwt/exception/GlobalExceptionHandler.java
package com.shadhinlab.springsecurityjwt.exception;

import com.shadhinlab.springsecurityjwt.dto.ApiError;
import com.shadhinlab.springsecurityjwt.dto.CommonResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse<Object>> validation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        var fields = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiError.FieldError(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());
        var meta = java.util.Map.of(
                "error", new ApiError("VALIDATION_ERROR", "Validation failed", fields)
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(CommonResponse.fail("Invalid request", req.getRequestURI(), meta));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<CommonResponse<Object>> pathValidation(ConstraintViolationException ex, HttpServletRequest req) {
        var fields = ex.getConstraintViolations().stream()
                .map(cv -> new ApiError.FieldError(cv.getPropertyPath().toString(), cv.getMessage()))
                .collect(Collectors.toList());
        var meta = java.util.Map.of("error", new ApiError("VALIDATION_ERROR", "Validation failed", fields));
        return ResponseEntity.badRequest().body(CommonResponse.fail("Invalid request", req.getRequestURI(), meta));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse<Object>> other(Exception ex, HttpServletRequest req) {
        var meta = java.util.Map.of("error", new ApiError("SERVER_ERROR", ex.getMessage(), null));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(CommonResponse.fail("Internal server error", req.getRequestURI(), meta));
    }
}
