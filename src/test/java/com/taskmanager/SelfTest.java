package com.taskmanager;

import com.taskmanager.model.*;
import com.taskmanager.model.creator.*;
import com.taskmanager.model.facade.TaskManagerFacade;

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

    private static TaskManagerFacade newFacade(TaskObserver... observers) {
        TaskManagerFacade f = new TaskManagerFacade(new TaskModel(new InMemoryTaskRepository()));
        for (TaskObserver o : observers) f.addObserver(o);
        return f;
    }

    public static void main(String[] args) {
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
        TaskManagerFacade f = newFacade(spy);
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
        TaskManagerFacade f2 = newFacade(o1, o2);
        f2.createTask(TaskType.SIMPLE, new TaskData("B", Priority.LOW, null, null));
        check("observer: every attached observer is notified", counter[0] == 1 && counter[1] == 1);
        f2.removeObserver(o2);
        f2.createTask(TaskType.SIMPLE, new TaskData("C", Priority.LOW, null, null));
        check("observer: a detached observer is no longer notified", counter[0] == 2 && counter[1] == 1);

        final int[] size = {-1};
        TaskManagerFacade f3 = newFacade(e -> size[0] = e.getSnapshot().size());
        f3.createTask(TaskType.SIMPLE, new TaskData("D", Priority.LOW, null, null));
        check("observer: the event carries the updated list", size[0] == 1);

        // --- Facade ---
        TaskManagerFacade f4 = newFacade();
        f4.createTask(TaskType.SIMPLE, new TaskData("one", Priority.LOW, null, null));
        Task second = f4.createTask(TaskType.SIMPLE, new TaskData("two", Priority.LOW, null, null));
        f4.deleteTask(1);
        Task third = f4.createTask(TaskType.SIMPLE, new TaskData("three", Priority.LOW, null, null));
        check("facade: ids are unique even after a delete", third.getId() != second.getId());
        f4.completeTask(second.getId());
        TaskStatistics st = f4.statistics();
        check("facade: statistics", st.getTotal() == 2 && st.getCompleted() == 1 && st.getPending() == 1);
        check("facade: filter by status", f4.listTasks(Status.PENDING).size() == 1);
        check("facade: empty title rejected",
                throwsValidation(() -> f4.createTask(TaskType.SIMPLE, new TaskData("   ", Priority.LOW, null, null))));
        check("facade: urgent task without deadline rejected",
                throwsValidation(() -> f4.createTask(TaskType.URGENT, new TaskData("x", null, null, null))));
        check("facade: deadline in the past rejected",
                throwsValidation(() -> f4.createTask(TaskType.URGENT,
                        new TaskData("x", null, LocalDate.now().minusDays(1), null))));
        check("facade: recurring task without recurrence rejected",
                throwsValidation(() -> f4.createTask(TaskType.RECURRING, new TaskData("x", Priority.LOW, null, null))));
        boolean notFound = false;
        try { f4.completeTask(999); } catch (TaskNotFoundException e) { notFound = true; }
        check("facade: unknown id raises TaskNotFoundException", notFound);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
