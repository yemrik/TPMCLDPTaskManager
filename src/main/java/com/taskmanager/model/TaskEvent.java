package com.taskmanager.model;

import java.util.Collections;
import java.util.List;

/** Immutable notification sent by the subject to its observers (push model). */
public class TaskEvent {
    private final TaskEventType type;
    private final Task task;
    private final List<Task> snapshot;

    public TaskEvent(TaskEventType type, Task task, List<Task> snapshot) {
        this.type = type;
        this.task = task;
        this.snapshot = Collections.unmodifiableList(snapshot);
    }

    public TaskEventType getType()  { return type; }
    public Task getTask()           { return task; }
    /** The whole task list as it is after the change. */
    public List<Task> getSnapshot() { return snapshot; }
}
