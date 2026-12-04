package com.taskmanager.model;

import java.util.List;

/** Read-only summary of the task list. */
public class TaskStatistics {
    private final int total, pending, completed, overdue;

    public TaskStatistics(List<Task> tasks) {
        int p = 0, c = 0, o = 0;
        for (Task t : tasks) {
            if (t.getStatus() == Status.COMPLETED) c++; else p++;
            if (t.isOverdue()) o++;
        }
        this.total = tasks.size();
        this.pending = p;
        this.completed = c;
        this.overdue = o;
    }

    public int getTotal()     { return total; }
    public int getPending()   { return pending; }
    public int getCompleted() { return completed; }
    public int getOverdue()   { return overdue; }
}
