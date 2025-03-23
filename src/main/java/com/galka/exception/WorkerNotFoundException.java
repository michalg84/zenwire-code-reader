package com.galka.exception;

public class WorkerNotFoundException extends RuntimeException {
    public WorkerNotFoundException(final String message) {
        super(message);
    }
}
