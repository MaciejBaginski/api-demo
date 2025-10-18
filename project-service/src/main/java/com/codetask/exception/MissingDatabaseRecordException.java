package com.codetask.exception;

import lombok.Getter;

@Getter
public class MissingDatabaseRecordException extends RuntimeException {

    private final String recordType;
    private final Long requestedId;

    public MissingDatabaseRecordException(String recordType, Long requestedId) {
        super(String.format("%s is missing or invalid. Requested id was: %d", recordType, requestedId));
        this.recordType = recordType;
        this.requestedId = requestedId;
    }
}
