package com.taskmanager.model;

import java.time.LocalDate;

/** A task with a mandatory deadline; its priority is always HIGH. */
public class UrgentTask extends Task {
    private final LocalDate deadline;

    public UrgentTask(String title, LocalDate deadline) {
        super(title, Priority.HIGH);
        this.deadline = deadline;
    }

    @Override public void complete()          { markCompleted(); }
    @Override public TaskType getType()       { return TaskType.URGENT; }
    @Override public LocalDate getDueDate()   { return deadline; }
    @Override protected String details()      { return "deadline " + deadline + (isOverdue() ? " (OVERDUE)" : ""); }
}
