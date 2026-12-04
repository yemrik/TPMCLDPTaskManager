package com.taskmanager.controller;

import com.taskmanager.model.*;
import com.taskmanager.model.export.ExportException;
import com.taskmanager.view.ConsoleView;

import java.time.LocalDate;
import java.util.NoSuchElementException;

/**
 * CONTROLLER - reads the user's choices from the view and calls the model.
 * It never touches the repository, the creators, the validator or the exporter
 * directly, and it does not refresh the view: observers do that.
 */
public class TaskController {
    private final TaskModel model;
    private final ConsoleView view;

    public TaskController(TaskModel model, ConsoleView view) {
        this.model = model;
        this.view = view;
    }

    public void run() {
        try {
            boolean running = true;
            while (running) {
                view.showMenu();
                int choice = view.askInt("Your choice: ");
                try {
                    running = handle(choice);
                } catch (ValidationException | TaskNotFoundException | ExportException e) {
                    view.showError(e.getMessage());
                }
            }
        } catch (NoSuchElementException endOfInput) {
            // input stream closed (e.g. piped input ended): leave quietly
        }
        view.showMessage("Goodbye!");
    }

    /** @return false when the user wants to quit */
    private boolean handle(int choice) {
        switch (choice) {
            case 1: addTask(); break;
            case 2: view.showTasks("All tasks", model.listTasks()); break;
            case 3: view.showTasks("Pending tasks", model.listTasks(Status.PENDING)); break;
            case 4: editTask(); break;
            case 5: model.completeTask(view.askInt("Task id to complete: ")); break;
            case 6: model.deleteTask(view.askInt("Task id to delete: ")); break;
            case 7: view.showStatistics(model.statistics()); break;
            case 8: exportTasks(); break;
            case 0: return false;
            default: view.showError("unknown option.");
        }
        return true;
    }

    private void addTask() {
        TaskType type = view.askTaskType();
        String title = view.askText("Title: ");
        Priority priority = null;
        LocalDate date = null;
        Recurrence recurrence = null;

        if (type != TaskType.URGENT) {
            priority = view.askPriority();
        }
        if (type == TaskType.URGENT) {
            date = view.askDate("Deadline");
        }
        if (type == TaskType.RECURRING) {
            recurrence = view.askRecurrence();
            date = view.askDate("First due date");
        }
        model.createTask(type, new TaskData(title, priority, date, recurrence));
    }

    private void exportTasks() {
        String file = view.askText("File name (e.g. tasks.csv): ").trim();
        int count = model.exportTasks(file);
        view.showMessage(count + " task(s) exported to " + file);
    }

    private void editTask() {
        int id = view.askInt("Task id to edit: ");
        String title = view.askText("New title: ");
        Priority priority = view.askPriority();
        model.editTask(id, title, priority);
    }
}
