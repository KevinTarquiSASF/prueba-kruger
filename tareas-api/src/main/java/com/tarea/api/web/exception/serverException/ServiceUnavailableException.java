package com.tarea.api.web.exception.serverException;

import com.tarea.api.web.exception.ClientException;

public class ServiceUnavailableException extends ClientException {
    public ServiceUnavailableException(String message) {
        super(503, message != null ? message : "Service Unavailable");
    }
}
