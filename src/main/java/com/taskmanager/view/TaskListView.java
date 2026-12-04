package com.taskmanager.view;

import com.taskmanager.model.TaskEvent;
import com.taskmanager.model.TaskObserver;

/**
 * OBSERVER - concrete observer #1.
 * Redraws the task list by itself every time the model changes.
 */
public class TaskListView implements TaskObserver {
    private final ConsoleView console;

    public TaskListView(ConsoleView console) {
        this.console = console;
    }

    @Override
    public void update(TaskEvent event) {
        console.showTasks("Task list refreshed (" + event.getType() + ")", event.getSnapshot());
    }
}
