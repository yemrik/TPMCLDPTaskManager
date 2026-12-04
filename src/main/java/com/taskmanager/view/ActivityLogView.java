package com.taskmanager.view;

import com.taskmanager.model.TaskEvent;
import com.taskmanager.model.TaskObserver;

/**
 * OBSERVER - concrete observer #2.
 * Prints a one-line journal entry; shows that several observers can follow the
 * same subject without the model knowing about any of them.
 */
public class ActivityLogView implements TaskObserver {
    private final ConsoleView console;

    public ActivityLogView(ConsoleView console) {
        this.console = console;
    }

    @Override
    public void update(TaskEvent event) {
        console.showMessage("[LOG] " + event.getType() + " -> task #" + event.getTask().getId()
                + " \"" + event.getTask().getTitle() + "\"");
    }
}
