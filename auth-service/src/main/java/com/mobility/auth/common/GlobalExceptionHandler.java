package com.mobility.auth.common;

import com.mobility.auth.auth.InvalidCredentialsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ErrorDTO> unauthorized(InvalidCredentialsException exception) {
        return response(HttpStatus.UNAUTHORIZED, exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ErrorDTO> badRequest(IllegalArgumentException exception) {
        return response(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorDTO> validation(MethodArgumentNotValidException exception) {
        return response(HttpStatus.BAD_REQUEST, "Los datos de la solicitud no son válidos");
    }

    private ResponseEntity<ErrorDTO> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorDTO(status.value(), status.name(), message));
    }
}

