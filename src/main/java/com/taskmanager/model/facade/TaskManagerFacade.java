package com.taskmanager.model.facade;

import com.taskmanager.model.*;
import com.taskmanager.model.creator.TaskCreatorProvider;
import java.util.ArrayList;
import java.util.List;

/**
 * FACADE - the single entry point of the model for the controller.
 * It hides the subsystem (validator, creators, model/repository, statistics)
 * behind a few use-case oriented methods.
 */
public class TaskManagerFacade {
    private final TaskValidator validator = new TaskValidator();
    private final TaskCreatorProvider creators = new TaskCreatorProvider();
    private final TaskModel model;

    public TaskManagerFacade(TaskModel model) {
        this.model = model;
    }

    public Task createTask(TaskType type, TaskData data) {
        validator.validate(type, data);                       // 1. check the rules
        Task task = creators.get(type).create(data);          // 2. Factory Method
        return model.add(task);                               // 3. store + notify
    }

    public void editTask(int id, String title, Priority priority) {
        validator.validateTitle(title);
        model.edit(id, title.trim(), priority);
    }

    public void completeTask(int id) { model.complete(id); }
    public void deleteTask(int id)   { model.remove(id); }

    public List<Task> listTasks()    { return model.findAll(); }

    public List<Task> listTasks(Status status) {
        List<Task> result = new ArrayList<>();
        for (Task t : model.findAll()) {
            if (t.getStatus() == status) result.add(t);
        }
        return result;
    }

    public TaskStatistics statistics() { return new TaskStatistics(model.findAll()); }

    public void addObserver(TaskObserver o)    { model.attach(o); }
    public void removeObserver(TaskObserver o) { model.detach(o); }
}
