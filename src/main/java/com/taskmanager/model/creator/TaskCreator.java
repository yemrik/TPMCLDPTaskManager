package com.taskmanager.model.creator;

import com.taskmanager.model.Task;
import com.taskmanager.model.TaskData;

/**
 * FACTORY METHOD - the Creator.
 * {@link #create} holds the code shared by every creator and delegates the
 * choice of the concrete class to the abstract factory method {@link #createTask}.
 */
public abstract class TaskCreator {

    /** Template: common clean-up, then the factory method. */
    public final Task create(TaskData data) {
        data.setTitle(data.getTitle().trim());
        return createTask(data);
    }

    /** The factory method: subclasses decide which Task to instantiate. */
    protected abstract Task createTask(TaskData data);
}
