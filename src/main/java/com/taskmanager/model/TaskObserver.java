package com.taskmanager.model;

/** OBSERVER - the Observer interface. The model knows only this interface, never the views. */
public interface TaskObserver {
    void update(TaskEvent event);
}
