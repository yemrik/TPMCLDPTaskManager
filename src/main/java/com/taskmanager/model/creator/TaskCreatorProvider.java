package com.taskmanager.model.creator;

import com.taskmanager.model.TaskType;
import java.util.EnumMap;
import java.util.Map;

/** Maps each TaskType to its creator, so no if/switch is needed elsewhere. */
public class TaskCreatorProvider {
    private final Map<TaskType, TaskCreator> creators = new EnumMap<>(TaskType.class);

    public TaskCreatorProvider() {
        creators.put(TaskType.SIMPLE, new SimpleTaskCreator());
        creators.put(TaskType.URGENT, new UrgentTaskCreator());
        creators.put(TaskType.RECURRING, new RecurringTaskCreator());
    }

    public TaskCreator get(TaskType type) {
        return creators.get(type);
    }
}
