package com.payflo.payflo.common.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {
    private final String resourceName;
    private final Object identifier;
    public ResourceNotFoundException(String resourceName, Object identifier) {
        super(String.format("Resource not found: %s with ID: %s", resourceName, identifier));
        this.resourceName = resourceName;
        this.identifier = identifier;
    }
}
