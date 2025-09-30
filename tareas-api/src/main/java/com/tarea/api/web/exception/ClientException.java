package com.tarea.api.web.exception;

public class ClientException extends RuntimeException {
    private final int statusCode;

    public ClientException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
