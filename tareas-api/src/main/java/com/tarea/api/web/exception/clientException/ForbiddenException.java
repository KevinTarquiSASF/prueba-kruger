package com.tarea.api.web.exception.clientException;

import com.tarea.api.web.exception.ClientException;

public class ForbiddenException extends ClientException {
    public ForbiddenException(String message) {
        super(403, message != null ? message : "Forbidden");
    }
}
