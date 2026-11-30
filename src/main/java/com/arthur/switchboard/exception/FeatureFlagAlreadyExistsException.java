package com.arthur.switchboard.exception;

public class FeatureFlagAlreadyExistsException extends RuntimeException {
    public FeatureFlagAlreadyExistsException(String message) {
        super(message);
    }
}
