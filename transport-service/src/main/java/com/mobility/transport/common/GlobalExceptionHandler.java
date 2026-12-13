package com.mobility.transport.common;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;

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

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDTO> handleUnreadableMessage(HttpMessageNotReadableException ex) {
        return response(HttpStatus.BAD_REQUEST, "Cuerpo de la solicitud inválido o con formato incorrecto.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        if (ex.getRequiredType() == Instant.class) {
            return response(
                    HttpStatus.BAD_REQUEST,
                    "Formato de fecha inválido para '" + ex.getName()
                            + "'. Use formato ISO-8601 UTC, por ejemplo: 2026-12-13T21:24:53Z.");
        }
        return response(
                HttpStatus.BAD_REQUEST,
                "Valor inválido para el parámetro '" + ex.getName() + "'.");
    }
}
