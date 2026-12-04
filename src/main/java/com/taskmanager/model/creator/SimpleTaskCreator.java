package com.taskmanager.model.creator;

import com.taskmanager.model.*;

public class SimpleTaskCreator extends TaskCreator {
    @Override
    protected Task createTask(TaskData d) {
        return new SimpleTask(d.getTitle(), d.getPriority());
    }
}
