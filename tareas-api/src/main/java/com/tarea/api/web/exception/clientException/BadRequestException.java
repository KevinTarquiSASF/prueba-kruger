package com.tarea.api.web.exception.clientException;

import com.tarea.api.web.exception.ClientException;

public class BadRequestException extends ClientException {
    public BadRequestException(String message) {
        super(400, message != null ? message : "Bad Request");
    }
}