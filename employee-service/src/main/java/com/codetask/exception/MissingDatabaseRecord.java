package com.codetask.exception;

import lombok.Getter;

@Getter
public class MissingDatabaseRecord extends RuntimeException {

    private final String recordType;
    private final Long requestedId;

    public MissingDatabaseRecord(String recordType, Long requestedId) {
        super(String.format("%s is missing or invalid. Requested id was: %d", recordType, requestedId));
        this.recordType = recordType;
        this.requestedId = requestedId;
    }
}
