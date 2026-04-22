package com.taskmanager.exception;

public class ClaudeServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ClaudeServiceException(String message) {
        super(message);
    }

    public ClaudeServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
