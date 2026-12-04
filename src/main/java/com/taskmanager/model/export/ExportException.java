package com.taskmanager.model.export;

/** Thrown when the tasks cannot be exported (for example the file cannot be written). */
public class ExportException extends RuntimeException {
    public ExportException(String message, Throwable cause) {
        super(message, cause);
    }
}
