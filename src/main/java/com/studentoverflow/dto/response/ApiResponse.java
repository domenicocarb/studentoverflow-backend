package com.studentoverflow.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

import java.time.Instant;

// Wrapper uniforme per tutte le risposte API:
// { "success": true, "data": {...}, "message": "...", "timestamp": "..." }
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL) // omette i campi null nel JSON
public class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final String message;
    private final Instant timestamp;

    // Costruttore privato: si usano i factory method statici sotto
    private ApiResponse(boolean success, T data, String message) {
        this.success   = success;
        this.data      = data;
        this.message   = message;
        this.timestamp = Instant.now();
    }

    // Risposta di successo con dati e messaggio opzionale
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, data, null);
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, data, message);
    }

    // Risposta di successo senza corpo (es. 204 No Content logico)
    public static <T> ApiResponse<T> ok(String message) {
        return new ApiResponse<>(true, null, message);
    }

    // Risposta di errore: success = false, data = null
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, null, message);
    }
}
