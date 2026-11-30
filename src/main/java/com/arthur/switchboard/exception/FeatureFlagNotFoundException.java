package com.arthur.switchboard.exception;

public class FeatureFlagNotFoundException extends RuntimeException {
    public FeatureFlagNotFoundException(String message) {
        super(message);
    }
}
