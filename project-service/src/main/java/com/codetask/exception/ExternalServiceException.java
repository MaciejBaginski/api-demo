package com.codetask.exception;

import lombok.Getter;

@Getter
public class ExternalServiceException extends RuntimeException {

    private final Long requestedId;

    public ExternalServiceException(String message, Long requestedId) {
        super(message);
        this.requestedId = requestedId;
    }
}

