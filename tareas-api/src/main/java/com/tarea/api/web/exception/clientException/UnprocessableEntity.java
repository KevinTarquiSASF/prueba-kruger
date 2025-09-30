package com.tarea.api.web.exception.clientException;

import com.tarea.api.web.exception.ClientException;

public class UnprocessableEntity extends ClientException {
    public UnprocessableEntity(String message) {
        super(422, message != null ? message : "Unprocessable Entity");
    }
}