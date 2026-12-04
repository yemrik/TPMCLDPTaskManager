package com.taskmanager.model.export;

import com.taskmanager.model.Task;
import java.util.List;

/**
 * ADAPTER - the Client interface (target).
 * The only export protocol the model knows: "save these tasks to this destination".
 * The model never sees which library does the work.
 */
public interface TaskExporter {
    /** Exports the tasks and throws {@link ExportException} if it fails. */
    void export(List<Task> tasks, String destination);
}
