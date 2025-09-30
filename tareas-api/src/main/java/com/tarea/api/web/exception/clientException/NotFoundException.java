package com.tarea.api.web.exception.clientException;

import com.tarea.api.web.exception.ClientException;

public class NotFoundException extends ClientException {
    public NotFoundException(String message) {
        super(404, message != null ? message : "NotFound");
    }
}
