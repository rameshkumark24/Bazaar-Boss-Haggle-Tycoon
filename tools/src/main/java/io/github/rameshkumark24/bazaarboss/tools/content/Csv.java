package io.github.rameshkumark24.bazaarboss.tools.content;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * RFC 4180's CSV, as Excel and Google Sheets write it (IN-2): cells split by commas; a cell that holds a
 * comma, a quote or a line break is wrapped in double quotes, and a quote inside it is written twice.
 */
final class Csv {

    /** One row of cells, and the line of the file it starts on. */
    static final class Record {
        final int line;
        final List<String> cells;

        Record(int line, List<String> cells) {
            this.line = line;
            this.cells = Collections.unmodifiableList(cells);
        }

        boolean isBlank() {
            for (String cell : cells) {
                if (!cell.isEmpty()) {
                    return false;
                }
            }
            return true;
        }
    }

    private Csv() {
    }

    static List<Record> parse(String text, String file, Problems problems) {
        List<Record> records = new ArrayList<>();
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        int line = 1;
        int recordLine = 1;
        boolean inQuotes = false;
        boolean closed = false;
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (inQuotes) {
                if (c == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') {
                    cell.append('"');
                    i += 2;
                    continue;
                }
                if (c == '"') {
                    inQuotes = false;
                    closed = true;
                } else {
                    if (c == '\n') {
                        line++;
                    }
                    cell.append(c);
                }
                i++;
                continue;
            }
            if (c == ',') {
                cells.add(cell.toString());
                cell.setLength(0);
                closed = false;
            } else if (c == '\r' || c == '\n') {
                cells.add(cell.toString());
                records.add(new Record(recordLine, cells));
                cells = new ArrayList<>();
                cell.setLength(0);
                closed = false;
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                line++;
                recordLine = line;
            } else if (c == '"' && cell.length() == 0 && !closed) {
                inQuotes = true;
            } else {
                if (c == '"') {
                    problems.error(file + " line " + line, "a double quote in the middle of a cell. Put the whole cell"
                            + " in double quotes and write each quote inside it twice (\"\"), or use curly quotes “ ”.");
                } else if (closed) {
                    problems.error(file + " line " + line, "text after a cell’s closing quote. A quoted cell ends at"
                            + " its closing quote: put the whole cell inside the quotes.");
                    closed = false;
                }
                cell.append(c);
            }
            i++;
        }
        if (inQuotes) {
            problems.error(file + " line " + recordLine, "a double quote opens a cell that never closes. Close it,"
                    + " or write a quote inside a quoted cell twice (\"\").");
        }
        if (cell.length() > 0 || !cells.isEmpty() || closed) {
            cells.add(cell.toString());
            records.add(new Record(recordLine, cells));
        }
        return records;
    }
}
