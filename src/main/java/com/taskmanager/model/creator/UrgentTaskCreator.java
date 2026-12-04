package com.taskmanager.model.creator;

import com.taskmanager.model.*;

public class UrgentTaskCreator extends TaskCreator {
    @Override
    protected Task createTask(TaskData d) {
        return new UrgentTask(d.getTitle(), d.getDueDate());
    }
}
