package com.taskmanager.model;

import java.time.LocalDate;

/** How often a recurring task comes back. */
public enum Recurrence {
    DAILY, WEEKLY, MONTHLY;

    /** Returns the next due date after {@code from}. */
    public LocalDate next(LocalDate from) {
        switch (this) {
            case DAILY:  return from.plusDays(1);
            case WEEKLY: return from.plusWeeks(1);
            default:     return from.plusMonths(1);
        }
    }
}
