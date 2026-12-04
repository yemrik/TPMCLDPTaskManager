package com.taskmanager.model.export;

import com.taskmanager.model.Task;
import com.thirdparty.csv.CsvFileWriter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ADAPTER - the Adapter (object adapter, by composition).
 * Implements the interface the model expects and wraps the third-party
 * {@link CsvFileWriter}: it converts the tasks into rows of strings, then
 * delegates the actual writing to the library.
 */
public class CsvExportAdapter implements TaskExporter {
    private static final String[] HEADER =
            {"id", "type", "title", "priority", "status", "due date", "created on"};

    private final CsvFileWriter writer;   // the adaptee

    public CsvExportAdapter(CsvFileWriter writer) {
        this.writer = writer;
    }

    @Override
    public void export(List<Task> tasks, String destination) {
        List<String[]> rows = new ArrayList<>();
        for (Task t : tasks) {
            rows.add(toRow(t));                                   // 1. convert the data
        }
        try {
            writer.writeFile(destination, HEADER, rows);          // 2. delegate to the adaptee
        } catch (IOException e) {
            throw new ExportException("Cannot write the file " + destination, e);
        }
    }

    private String[] toRow(Task t) {
        LocalDate due = t.getDueDate();
        return new String[] {
                String.valueOf(t.getId()),
                t.getType().name(),
                t.getTitle(),
                t.getPriority().name(),
                t.getStatus().name(),
                due == null ? "" : due.toString(),
                t.getCreatedOn().toString()
        };
    }
}
