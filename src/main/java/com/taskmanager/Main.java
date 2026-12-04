package com.taskmanager;

import com.taskmanager.controller.TaskController;
import com.taskmanager.model.InMemoryTaskRepository;
import com.taskmanager.model.TaskModel;
import com.taskmanager.model.facade.TaskManagerFacade;
import com.taskmanager.view.ActivityLogView;
import com.taskmanager.view.ConsoleView;
import com.taskmanager.view.TaskListView;

/** Composition root: builds the objects and connects the three MVC layers. */
public class Main {
    public static void main(String[] args) {
        // Model
        TaskModel model = new TaskModel(new InMemoryTaskRepository());
        TaskManagerFacade facade = new TaskManagerFacade(model);

        // View
        ConsoleView console = new ConsoleView();

        // Observer wiring: the views subscribe to the model
        facade.addObserver(new TaskListView(console));
        facade.addObserver(new ActivityLogView(console));

        // Controller
        new TaskController(facade, console).run();
    }
}
