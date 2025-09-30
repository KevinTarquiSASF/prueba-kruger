package com.tarea.api.web.exception.serverException;

import com.tarea.api.web.exception.ClientException;

public class InternalServerErrorException extends ClientException {
    public InternalServerErrorException(String message) {
        super(500, message != null ? message : "InternalServerError");
    }
}
