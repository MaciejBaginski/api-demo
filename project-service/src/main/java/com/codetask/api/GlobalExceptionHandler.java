package com.codetask.api;

import com.codetask.exception.ExternalServiceException;
import com.codetask.exception.MissingDatabaseRecordException;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestControllerAdvice
@Log4j2
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "Invalid parameter");
        body.put("parameter", ex.getName());
        body.put("value", ex.getValue());
        body.put("message", "Invalid value for parameter '" + ex.getName() + "'. Expected type: "
                + Optional.ofNullable(ex.getRequiredType()).map(Class::getSimpleName).orElse("[Unknown]"));

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(MissingDatabaseRecordException.class)
    public ResponseEntity<Map<String, Object>> handleMissingRecordException(MissingDatabaseRecordException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getRecordType() + " not found", "requestedId", ex.getRequestedId()));
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<Map<String, Object>> handleExternalServiceException(ExternalServiceException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error", "Error happened when trying to fetch data from external service",
                        "requestedId", ex.getRequestedId(),
                        "details", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal Error", "message", ex.getMessage()));
    }
}
