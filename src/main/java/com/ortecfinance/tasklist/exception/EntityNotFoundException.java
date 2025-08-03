package com.ortecfinance.tasklist.exception;

public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String entityName, Object id) {
        super(entityName + " with ID/Name " + id + " was not found.");
    }
}