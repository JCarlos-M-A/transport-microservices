package com.mobility.transport.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ErrorDTO> notFound(ResourceNotFoundException exception) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(InvalidRequestException.class)
    ResponseEntity<ErrorDTO> invalid(InvalidRequestException exception) {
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

