package com.taskmanager.model;

/** Thrown when the data supplied for a task is invalid. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
