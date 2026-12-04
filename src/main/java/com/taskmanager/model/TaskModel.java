package com.taskmanager.model;

import com.taskmanager.model.creator.TaskCreatorProvider;
import com.taskmanager.model.export.TaskExporter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The model's entry point for the controller: it holds the business rules
 * (validation, creation through the Factory Method, storage, export).
 * OBSERVER - it is also the concrete Subject: every change is notified to the
 * attached observers.
 * ADAPTER - it is the Client: it exports through the {@link TaskExporter}
 * interface and never knows which library does the work.
 */
public class TaskModel {
    private final TaskRepository repository;
    private final TaskExporter exporter;
    private final TaskValidator validator = new TaskValidator();
    private final TaskCreatorProvider creators = new TaskCreatorProvider();
    private final List<TaskObserver> observers = new CopyOnWriteArrayList<>();

    public TaskModel(TaskRepository repository, TaskExporter exporter) {
        this.repository = repository;
        this.exporter = exporter;
    }

    // ----- Observer: subscription -----
    public void attach(TaskObserver o) { observers.add(o); }
    public void detach(TaskObserver o) { observers.remove(o); }

    private void notifyObservers(TaskEventType type, Task task) {
        TaskEvent event = new TaskEvent(type, task, repository.findAll());
        for (TaskObserver o : observers) {
            o.update(event);
        }
    }

    // ----- use cases -----
    public Task createTask(TaskType type, TaskData data) {
        validator.validate(type, data);                       // 1. check the rules
        Task task = creators.get(type).create(data);          // 2. Factory Method
        repository.save(task);                                // 3. store
        notifyObservers(TaskEventType.ADDED, task);           // 4. Observer
        return task;
    }

    public void editTask(int id, String title, Priority priority) {
        validator.validateTitle(title);
        Task task = get(id);
        task.setTitle(title.trim());
        if (priority != null && task.getType() != TaskType.URGENT) {
            task.setPriority(priority);   // an urgent task is always HIGH
        }
        notifyObservers(TaskEventType.UPDATED, task);
    }

    public void completeTask(int id) {
        Task task = get(id);
        task.complete();
        notifyObservers(TaskEventType.COMPLETED, task);
    }

    public void deleteTask(int id) {
        Task task = get(id);
        repository.delete(id);
        notifyObservers(TaskEventType.REMOVED, task);
    }

    /** Adapter: the model only talks to the target interface. */
    public int exportTasks(String destination) {
        List<Task> tasks = repository.findAll();
        exporter.export(tasks, destination);
        return tasks.size();
    }

    // ----- queries -----
    public Task get(int id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public List<Task> listTasks() {
        return repository.findAll();
    }

    public List<Task> listTasks(Status status) {
        List<Task> result = new ArrayList<>();
        for (Task t : repository.findAll()) {
            if (t.getStatus() == status) result.add(t);
        }
        return result;
    }

    public TaskStatistics statistics() {
        return new TaskStatistics(repository.findAll());
    }
}
