package com.taskmanager;

import com.taskmanager.model.*;
import com.taskmanager.model.creator.*;
import com.taskmanager.model.export.*;
import com.thirdparty.csv.CsvFileWriter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Minimal test runner (no external library needed): run it with "java -cp out com.taskmanager.SelfTest". */
public class SelfTest {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS  " + name); }
        else           { failed++; System.out.println("FAIL  " + name); }
    }

    private static boolean throwsValidation(Runnable r) {
        try { r.run(); return false; } catch (ValidationException e) { return true; }
    }

    private static TaskModel newModel(TaskObserver... observers) {
        TaskModel m = new TaskModel(new InMemoryTaskRepository(), (tasks, destination) -> { });
        for (TaskObserver o : observers) m.attach(o);
        return m;
    }

    public static void main(String[] args) throws Exception {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // --- Factory Method ---
        Task s = new SimpleTaskCreator().create(new TaskData("  Buy milk ", Priority.LOW, null, null));
        check("factory: SimpleTaskCreator builds a SimpleTask", s instanceof SimpleTask);
        check("factory: template method trims the title", s.getTitle().equals("Buy milk"));
        Task u = new UrgentTaskCreator().create(new TaskData("Report", Priority.LOW, tomorrow, null));
        check("factory: UrgentTask is always HIGH", u instanceof UrgentTask && u.getPriority() == Priority.HIGH);
        Task r = new RecurringTaskCreator().create(new TaskData("Gym", Priority.MEDIUM, tomorrow, Recurrence.WEEKLY));
        r.complete();
        check("polymorphism: recurring task is rescheduled, not closed",
                r.getStatus() == Status.PENDING && r.getDueDate().equals(tomorrow.plusWeeks(1)));
        s.complete();
        check("polymorphism: simple task becomes COMPLETED", s.getStatus() == Status.COMPLETED);

        // --- Observer ---
        final List<TaskEventType> seen = new ArrayList<>();
        TaskObserver spy = e -> seen.add(e.getType());
        TaskModel f = newModel(spy);
        Task t = f.createTask(TaskType.SIMPLE, new TaskData("A", Priority.HIGH, null, null));
        f.editTask(t.getId(), "A2", Priority.LOW);
        f.completeTask(t.getId());
        f.deleteTask(t.getId());
        check("observer: ADDED, UPDATED, COMPLETED, REMOVED received in order",
                seen.equals(java.util.Arrays.asList(TaskEventType.ADDED, TaskEventType.UPDATED,
                        TaskEventType.COMPLETED, TaskEventType.REMOVED)));

        final int[] counter = {0, 0};
        TaskObserver o1 = e -> counter[0]++;
        TaskObserver o2 = e -> counter[1]++;
        TaskModel f2 = newModel(o1, o2);
        f2.createTask(TaskType.SIMPLE, new TaskData("B", Priority.LOW, null, null));
        check("observer: every attached observer is notified", counter[0] == 1 && counter[1] == 1);
        f2.detach(o2);
        f2.createTask(TaskType.SIMPLE, new TaskData("C", Priority.LOW, null, null));
        check("observer: a detached observer is no longer notified", counter[0] == 2 && counter[1] == 1);

        final int[] size = {-1};
        TaskModel f3 = newModel(e -> size[0] = e.getSnapshot().size());
        f3.createTask(TaskType.SIMPLE, new TaskData("D", Priority.LOW, null, null));
        check("observer: the event carries the updated list", size[0] == 1);

        // --- Model use cases ---
        TaskModel f4 = newModel();
        f4.createTask(TaskType.SIMPLE, new TaskData("one", Priority.LOW, null, null));
        Task second = f4.createTask(TaskType.SIMPLE, new TaskData("two", Priority.LOW, null, null));
        f4.deleteTask(1);
        Task third = f4.createTask(TaskType.SIMPLE, new TaskData("three", Priority.LOW, null, null));
        check("model: ids are unique even after a delete", third.getId() != second.getId());
        f4.completeTask(second.getId());
        TaskStatistics st = f4.statistics();
        check("model: statistics", st.getTotal() == 2 && st.getCompleted() == 1 && st.getPending() == 1);
        check("model: filter by status", f4.listTasks(Status.PENDING).size() == 1);
        check("model: empty title rejected",
                throwsValidation(() -> f4.createTask(TaskType.SIMPLE, new TaskData("   ", Priority.LOW, null, null))));
        check("model: urgent task without deadline rejected",
                throwsValidation(() -> f4.createTask(TaskType.URGENT, new TaskData("x", null, null, null))));
        check("model: deadline in the past rejected",
                throwsValidation(() -> f4.createTask(TaskType.URGENT,
                        new TaskData("x", null, LocalDate.now().minusDays(1), null))));
        check("model: recurring task without recurrence rejected",
                throwsValidation(() -> f4.createTask(TaskType.RECURRING, new TaskData("x", Priority.LOW, null, null))));
        boolean notFound = false;
        try { f4.completeTask(999); } catch (TaskNotFoundException e) { notFound = true; }
        check("model: unknown id raises TaskNotFoundException", notFound);

        // --- Adapter ---
        final List<String> calls = new ArrayList<>();
        TaskExporter fake = (tasks, destination) -> calls.add(tasks.size() + "@" + destination);
        TaskModel m5 = new TaskModel(new InMemoryTaskRepository(), fake);
        m5.createTask(TaskType.SIMPLE, new TaskData("E", Priority.LOW, null, null));
        check("adapter: the model exports only through the TaskExporter interface",
                m5.exportTasks("out.csv") == 1 && calls.equals(java.util.Arrays.asList("1@out.csv")));

        Path csv = Files.createTempFile("tasks", ".csv");
        TaskModel m6 = new TaskModel(new InMemoryTaskRepository(),
                new CsvExportAdapter(new CsvFileWriter(';')));
        m6.createTask(TaskType.SIMPLE, new TaskData("Buy milk; bread", Priority.LOW, null, null));
        m6.createTask(TaskType.URGENT, new TaskData("Report", null, tomorrow, null));
        m6.exportTasks(csv.toString());
        List<String> lines = Files.readAllLines(csv);
        check("adapter: CSV has a header and one row per task",
                lines.size() == 3 && lines.get(0).startsWith("id;type;title"));
        check("adapter: tasks are converted to rows for the library",
                lines.get(2).equals("2;URGENT;Report;HIGH;PENDING;" + tomorrow + ";" + LocalDate.now()));
        check("adapter: the library quotes a cell containing the separator",
                lines.get(1).startsWith("1;SIMPLE;\"Buy milk; bread\";"));
        Files.delete(csv);

        boolean exportFailed = false;
        try { m6.exportTasks(csv.resolve("missing-dir/x.csv").toString()); }
        catch (ExportException e) { exportFailed = true; }
        check("adapter: an I/O error becomes an ExportException", exportFailed);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
