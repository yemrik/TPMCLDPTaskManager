package com.taskmanager.model;

import java.time.LocalDate;

/** A task that is rescheduled instead of closed when it is completed. */
public class RecurringTask extends Task {
    private final Recurrence recurrence;
    private LocalDate nextDue;
    private int timesDone;

    public RecurringTask(String title, Priority priority, Recurrence recurrence, LocalDate firstDue) {
        super(title, priority);
        this.recurrence = recurrence;
        this.nextDue = firstDue;
    }

    @Override public void complete() {
        timesDone++;
        nextDue = recurrence.next(nextDue);   // stays PENDING
    }

    @Override public TaskType getType()      { return TaskType.RECURRING; }
    @Override public LocalDate getDueDate()  { return nextDue; }
    public int getTimesDone()                { return timesDone; }
    @Override protected String details() {
        return recurrence + ", next " + nextDue + ", done " + timesDone + "x";
    }
}
