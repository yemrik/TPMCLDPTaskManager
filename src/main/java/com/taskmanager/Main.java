package com.taskmanager;

import com.taskmanager.controller.TaskController;
import com.taskmanager.model.InMemoryTaskRepository;
import com.taskmanager.model.TaskModel;
import com.taskmanager.model.export.CsvExportAdapter;
import com.taskmanager.view.ActivityLogView;
import com.taskmanager.view.ConsoleView;
import com.taskmanager.view.TaskListView;
import com.thirdparty.csv.CsvFileWriter;

/** Composition root: builds the objects and connects the three MVC layers. */
public class Main {
    public static void main(String[] args) {
        // Model, with the third-party CSV library plugged in through the adapter
        TaskModel model = new TaskModel(new InMemoryTaskRepository(),
                new CsvExportAdapter(new CsvFileWriter(';')));

        // View
        ConsoleView console = new ConsoleView();

        // Observer wiring: the views subscribe to the model
        model.attach(new TaskListView(console));
        model.attach(new ActivityLogView(console));

        // Controller
        new TaskController(model, console).run();
    }
}
