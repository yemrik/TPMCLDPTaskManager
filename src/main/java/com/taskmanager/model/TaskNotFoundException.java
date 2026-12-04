package com.taskmanager.model;

/** Thrown when no task exists for a given identifier. */
public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(int id) {
        super("No task with id " + id);
    }
}
