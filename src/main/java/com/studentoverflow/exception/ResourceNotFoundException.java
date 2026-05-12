package com.studentoverflow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Lanciata quando un'entità richiesta non esiste nel DB → HTTP 404
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    // Costruttore comodo: "Gruppo non trovato con uuid: abc-123"
    public ResourceNotFoundException(String resource, String field, Object value) {
        super(resource + " non trovato con " + field + ": " + value);
    }
}
