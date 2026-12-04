
package com.cibertec.examen.exception;

import com.cibertec.examen.controller.LibroController;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice(assignableTypes = LibroController.class)
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> manejarApiException(
            ApiException ex,
            HttpServletRequest request) {

        return respuesta(
                ex.getStatus(),
                ex.getMessage(),
                request
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        String mensaje = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": "
                        + error.getDefaultMessage())
                .findFirst()
                .orElse("Datos invalidos");

        return respuesta(
                HttpStatus.BAD_REQUEST,
                mensaje,
                request
        );
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<Map<String, Object>> manejarFormato(
            Exception ex,
            HttpServletRequest request) {

        return respuesta(
                HttpStatus.BAD_REQUEST,
                "JSON o parametro invalido",
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> manejarIntegridad(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        for (Throwable causa = ex;
             causa != null;
             causa = causa.getCause()) {

            if (causa instanceof SQLException sql &&
                    (sql.getErrorCode() == 1062 ||
                            "23505".equals(sql.getSQLState()))) {

                return respuesta(
                        HttpStatus.CONFLICT,
                        "El ISBN ya se encuentra registrado",
                        request
                );
            }
        }

        return manejarErrorInterno(ex, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> manejarErrorInterno(
            Exception ex,
            HttpServletRequest request) {

        log.error("Error interno de la API", ex);

        return respuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor",
                request
        );
    }

    private ResponseEntity<Map<String, Object>> respuesta(
            HttpStatus status,
            String mensaje,
            HttpServletRequest request) {

        Map<String, Object> body = new LinkedHashMap<>();

        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.value() == 422
                ? "Unprocessable Entity"
                : status.getReasonPhrase());
        body.put("message", mensaje);
        body.put("path", request.getRequestURI());

        return ResponseEntity.status(status).body(body);
    }
}
