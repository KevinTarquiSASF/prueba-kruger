package com.tarea.api.web.exception.clientException;

import com.tarea.api.web.exception.ClientException;

public class ConflictException extends ClientException {
    public ConflictException(String message) {
        super(409, message != null ? message : "Conflict");
    }
}
