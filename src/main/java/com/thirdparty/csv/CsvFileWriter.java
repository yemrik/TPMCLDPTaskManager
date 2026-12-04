package com.thirdparty.csv;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * ADAPTER - the Service (adaptee).
 * Stands for a third-party CSV library that we use as it is and do not modify.
 * Its interface knows nothing about tasks: it only writes rows of strings to a
 * file given by its path. This is why it cannot be used directly by the model.
 */
public class CsvFileWriter {
    private final char separator;

    public CsvFileWriter(char separator) {
        this.separator = separator;
    }

    /** Writes the header then every row, quoting the cells that need it. */
    public void writeFile(String path, String[] header, List<String[]> rows) throws IOException {
        StringBuilder sb = new StringBuilder();
        appendLine(sb, header);
        for (String[] row : rows) {
            appendLine(sb, row);
        }
        Files.write(Paths.get(path), sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private void appendLine(StringBuilder sb, String[] cells) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) sb.append(separator);
            sb.append(quote(cells[i]));
        }
        sb.append(System.lineSeparator());
    }

    private String quote(String cell) {
        if (cell == null) return "";
        boolean needsQuotes = cell.indexOf(separator) >= 0 || cell.contains("\"")
                || cell.contains("\n") || cell.contains("\r");
        return needsQuotes ? "\"" + cell.replace("\"", "\"\"") + "\"" : cell;
    }
}
