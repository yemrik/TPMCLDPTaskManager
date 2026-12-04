package com.taskmanager.model.creator;

import com.taskmanager.model.*;
import java.time.LocalDate;

public class RecurringTaskCreator extends TaskCreator {
    @Override
    protected Task createTask(TaskData d) {
        LocalDate first = d.getDueDate() != null ? d.getDueDate() : LocalDate.now();
        return new RecurringTask(d.getTitle(), d.getPriority(), d.getRecurrence(), first);
    }
}
