package com.taskmanager.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;   // a counter: ids are never reused after a delete

    @Override public void save(Task task) {
        task.setId(nextId++);
        tasks.put(task.getId(), task);
    }
    @Override public boolean delete(int id)           { return tasks.remove(id) != null; }
    @Override public Optional<Task> findById(int id)  { return Optional.ofNullable(tasks.get(id)); }
    @Override public List<Task> findAll()             { return new ArrayList<>(tasks.values()); }
}
