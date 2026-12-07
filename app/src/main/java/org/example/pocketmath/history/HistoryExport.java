package org.example.pocketmath.history;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Formats history for sharing as plain text or saving as CSV. */
public final class HistoryExport {

    private HistoryExport() {
    }

    public static String text(List<HistoryEntry> entries) {
        StringBuilder out = new StringBuilder();
        for (HistoryEntry entry : entries) {
            out.append(entry.expression).append(" = ").append(entry.result).append('\n');
        }
        return out.toString();
    }

    public static String csv(List<HistoryEntry> entries) {
        SimpleDateFormat time = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        time.setTimeZone(TimeZone.getTimeZone("UTC"));
        StringBuilder out = new StringBuilder("expression,result,created_at\r\n");
        for (HistoryEntry entry : entries) {
            out.append(field(asText(entry.expression))).append(',')
                    .append(field(entry.result)).append(',')
                    .append(time.format(new Date(entry.createdAtMillis))).append("\r\n");
        }
        return out.toString();
    }

    /** Stops a spreadsheet from running a cell that starts like a formula. */
    private static String asText(String value) {
        return !value.isEmpty() && "=+-@".indexOf(value.charAt(0)) >= 0 ? "'" + value : value;
    }

    private static String field(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
