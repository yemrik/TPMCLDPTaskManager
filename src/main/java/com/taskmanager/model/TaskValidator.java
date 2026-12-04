package com.taskmanager.model;

import java.time.LocalDate;

/** Business rules applied to user input before a task is created or edited. */
public class TaskValidator {
    public static final int MAX_TITLE = 100;

    public void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("The title must not be empty.");
        }
        if (title.trim().length() > MAX_TITLE) {
            throw new ValidationException("The title must not exceed " + MAX_TITLE + " characters.");
        }
    }

    public void validate(TaskType type, TaskData d) {
        validateTitle(d.getTitle());
        if (type != TaskType.URGENT && d.getPriority() == null) {
            throw new ValidationException("A priority is required.");
        }
        if (type == TaskType.URGENT) {
            if (d.getDueDate() == null) {
                throw new ValidationException("An urgent task needs a deadline.");
            }
            if (d.getDueDate().isBefore(LocalDate.now())) {
                throw new ValidationException("The deadline cannot be in the past.");
            }
        }
        if (type == TaskType.RECURRING && d.getRecurrence() == null) {
            throw new ValidationException("A recurring task needs a recurrence.");
        }
    }
}
