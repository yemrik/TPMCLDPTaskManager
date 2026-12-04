package com.taskmanager.model;

/** An ordinary one-shot task. */
public class SimpleTask extends Task {
    public SimpleTask(String title, Priority priority) {
        super(title, priority);
    }

    @Override public void complete()      { markCompleted(); }
    @Override public TaskType getType()   { return TaskType.SIMPLE; }
}
