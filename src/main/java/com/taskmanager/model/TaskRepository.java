package com.taskmanager.model;

import java.util.List;
import java.util.Optional;

/** Storage abstraction (in memory here, could be a file or a database). */
public interface TaskRepository {
    /** Stores the task and assigns it a unique id. */
    void save(Task task);
    boolean delete(int id);
    Optional<Task> findById(int id);
    List<Task> findAll();
}
