package io.github.rameshkumark24.bazaarboss.tools.content;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * content/strings.csv as rows (TRD §4.4): exactly the six columns {@code id,en,tanglish,hinglish,max_len,note},
 * in that order, under a header row that names them. Blank rows, which spreadsheets leave at the end, are
 * skipped. Straight apostrophes become the curly one DESIGN §7 uses (IN-2), so a writer can type either.
 */
final class StringTable {

    static final String FILE = "strings.csv";
    static final String HEADER = "id,en,tanglish,hinglish,max_len,note";
    static final String APOSTROPHE = "’";

    private StringTable() {
    }

    static List<StringRow> read(String text, Problems problems) {
        List<StringRow> rows = new ArrayList<>();
        List<Csv.Record> records = Csv.parse(text, FILE, problems);
        if (records.isEmpty() || !String.join(",", records.get(0).cells).equals(HEADER)) {
            problems.error(FILE + " line 1", "the first row must be the header " + HEADER + ", exactly");
            return rows;
        }
        for (Csv.Record record : records.subList(1, records.size())) {
            if (record.isBlank()) {
                continue;
            }
            if (record.cells.size() != 6) {
                problems.error(FILE + " line " + record.line, "has " + record.cells.size() + " cells, not 6. A line"
                        + " that holds a comma goes in double quotes, so the comma stays inside it.");
                continue;
            }
            List<String> cells = record.cells;
            rows.add(new StringRow(record.line, cells.get(0), apostrophes(cells.get(1)), apostrophes(cells.get(2)),
                    apostrophes(cells.get(3)), maxLen(cells.get(4)), cells.get(5)));
        }
        return rows;
    }

    /** One voice's lines, line ID to text, in the CSV's order: what tools:buildContent writes for that voice. */
    static Map<String, String> table(List<StringRow> rows, Voice voice) {
        Map<String, String> table = new LinkedHashMap<>();
        for (StringRow row : rows) {
            String text = row.text(voice);
            if (!text.isEmpty()) {
                table.put(row.id, text);
            }
        }
        return table;
    }

    /** DESIGN §7's apostrophe, ’, wherever a writer typed the straight one (IN-2). */
    static String apostrophes(String text) {
        return text.replace("'", APOSTROPHE);
    }

    private static int maxLen(String cell) {
        if (!cell.matches("[1-9][0-9]{0,3}")) {
            return -1;
        }
        return Integer.parseInt(cell);
    }
}
