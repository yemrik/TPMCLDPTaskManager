package com.taskmanager.model;

import java.time.LocalDate;

/**
 * Raw data collected from the user. It is the only argument of the factory
 * method, so adding a new task type never changes the creators' signature.
 */
public class TaskData {
    private String title;
    private Priority priority;
    private LocalDate dueDate;
    private Recurrence recurrence;

    public TaskData(String title, Priority priority, LocalDate dueDate, Recurrence recurrence) {
        this.title = title;
        this.priority = priority;
        this.dueDate = dueDate;
        this.recurrence = recurrence;
    }

    public String getTitle()           { return title; }
    public Priority getPriority()      { return priority; }
    public LocalDate getDueDate()      { return dueDate; }
    public Recurrence getRecurrence()  { return recurrence; }
    public void setTitle(String title) { this.title = title; }
}
