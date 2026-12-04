package com.taskmanager.model;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * OBSERVER - the concrete Subject. It owns the data (through the repository),
 * applies the changes and notifies every attached observer.
 */
public class TaskModel {
    private final TaskRepository repository;
    private final List<TaskObserver> observers = new CopyOnWriteArrayList<>();

    public TaskModel(TaskRepository repository) {
        this.repository = repository;
    }

    public void attach(TaskObserver o) { observers.add(o); }
    public void detach(TaskObserver o) { observers.remove(o); }

    private void notifyObservers(TaskEventType type, Task task) {
        TaskEvent event = new TaskEvent(type, task, repository.findAll());
        for (TaskObserver o : observers) {
            o.update(event);
        }
    }

    public Task add(Task task) {
        repository.save(task);
        notifyObservers(TaskEventType.ADDED, task);
        return task;
    }

    public void edit(int id, String title, Priority priority) {
        Task task = get(id);
        task.setTitle(title);
        if (priority != null && task.getType() != TaskType.URGENT) {
            task.setPriority(priority);   // an urgent task is always HIGH
        }
        notifyObservers(TaskEventType.UPDATED, task);
    }

    public void complete(int id) {
        Task task = get(id);
        task.complete();
        notifyObservers(TaskEventType.COMPLETED, task);
    }

    public void remove(int id) {
        Task task = get(id);
        repository.delete(id);
        notifyObservers(TaskEventType.REMOVED, task);
    }

    public Task get(int id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public List<Task> findAll() {
        return repository.findAll();
    }
}
