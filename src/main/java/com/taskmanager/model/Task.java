package com.taskmanager.model;

import java.time.LocalDate;

/** Abstract product of the Factory Method pattern. */
public abstract class Task {
    private int id;
    private String title;
    private Priority priority;
    private Status status = Status.PENDING;
    private final LocalDate createdOn = LocalDate.now();

    protected Task(String title, Priority priority) {
        this.title = title;
        this.priority = priority;
    }

    /** Each concrete type defines what "completing" means. */
    public abstract void complete();

    public abstract TaskType getType();

    /** Next date the task is due, or {@code null} when it has none. */
    public LocalDate getDueDate() {
        return null;
    }

    public boolean isOverdue() {
        LocalDate due = getDueDate();
        return status == Status.PENDING && due != null && due.isBefore(LocalDate.now());
    }

    protected void markCompleted() { this.status = Status.COMPLETED; }

    public int getId()               { return id; }
    public String getTitle()         { return title; }
    public Priority getPriority()    { return priority; }
    public Status getStatus()        { return status; }
    public LocalDate getCreatedOn()  { return createdOn; }

    public void setId(int id)                 { this.id = id; }
    public void setTitle(String title)        { this.title = title; }
    public void setPriority(Priority priority){ this.priority = priority; }

    /** Extra information shown after the common fields. */
    protected String details() { return ""; }

    @Override
    public String toString() {
        String extra = details();
        return String.format("#%d [%s] %s | %s | %s%s",
                id, getType(), title, priority, status, extra.isEmpty() ? "" : " | " + extra);
    }
}
