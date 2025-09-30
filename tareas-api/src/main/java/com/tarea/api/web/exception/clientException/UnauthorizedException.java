package com.tarea.api.web.exception.clientException;

import com.tarea.api.web.exception.ClientException;

public class UnauthorizedException extends ClientException {
    public UnauthorizedException(String message) {
        super(401, message != null ? message : "Unauthorized");
    }
}
