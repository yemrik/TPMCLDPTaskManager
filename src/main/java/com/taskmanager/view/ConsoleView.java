package com.taskmanager.view;

import com.taskmanager.model.Priority;
import com.taskmanager.model.Recurrence;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskStatistics;
import com.taskmanager.model.TaskType;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** VIEW - everything the user sees and types. It contains no business logic. */
public class ConsoleView {
    private final Scanner in;
    private final PrintStream out;

    public ConsoleView() {
        this(System.in, System.out);
    }

    public ConsoleView(InputStream input, PrintStream output) {
        this.in = new Scanner(input);
        this.out = output;
    }

    // ----- output -----
    public void showMenu() {
        out.println();
        out.println("===== Task Manager =====");
        out.println("1. Add a task");
        out.println("2. View all tasks");
        out.println("3. View pending tasks");
        out.println("4. Edit a task");
        out.println("5. Complete a task");
        out.println("6. Delete a task");
        out.println("7. Statistics");
        out.println("8. Export tasks to CSV");
        out.println("0. Exit");
    }

    public void showMessage(String message) { out.println(message); }
    public void showError(String message)   { out.println("Error: " + message); }

    public void showTasks(String header, List<Task> tasks) {
        out.println("--- " + header + " ---");
        if (tasks.isEmpty()) {
            out.println("(no task)");
        }
        for (Task t : tasks) {
            out.println(t);
        }
    }

    public void showStatistics(TaskStatistics s) {
        out.println("Total: " + s.getTotal() + " | Pending: " + s.getPending()
                + " | Completed: " + s.getCompleted() + " | Overdue: " + s.getOverdue());
    }

    // ----- input -----
    public String askText(String prompt) {
        out.print(prompt);
        return in.nextLine();
    }

    public int askInt(String prompt) {
        while (true) {
            String line = askText(prompt).trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                showError("please enter a number.");
            }
        }
    }

    public TaskType askTaskType() {
        out.println("Type: 1. Simple  2. Urgent (deadline)  3. Recurring");
        while (true) {
            switch (askInt("Choice (1-3): ")) {
                case 1: return TaskType.SIMPLE;
                case 2: return TaskType.URGENT;
                case 3: return TaskType.RECURRING;
                default: showError("choose 1, 2 or 3.");
            }
        }
    }

    public Priority askPriority() {
        out.println("Priority: 1. High  2. Medium  3. Low");
        while (true) {
            switch (askInt("Choice (1-3): ")) {
                case 1: return Priority.HIGH;
                case 2: return Priority.MEDIUM;
                case 3: return Priority.LOW;
                default: showError("choose 1, 2 or 3.");
            }
        }
    }

    public Recurrence askRecurrence() {
        out.println("Repeat: 1. Daily  2. Weekly  3. Monthly");
        while (true) {
            switch (askInt("Choice (1-3): ")) {
                case 1: return Recurrence.DAILY;
                case 2: return Recurrence.WEEKLY;
                case 3: return Recurrence.MONTHLY;
                default: showError("choose 1, 2 or 3.");
            }
        }
    }

    public LocalDate askDate(String prompt) {
        while (true) {
            String line = askText(prompt + " (yyyy-MM-dd): ").trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException e) {
                showError("invalid date, example: 2026-12-31.");
            }
        }
    }
}
