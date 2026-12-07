package org.example.pocketmath.history;

/**
 * Reduces calculations and queries to one spelling, so "1000*3" finds a row
 * shown as "1,000 × 3".
 */
public final class HistorySearch {

    private HistorySearch() {
    }

    /** Drops spacing and digit grouping and unifies the operator symbols. */
    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c) || Character.isSpaceChar(c) || c == ',' || c == '.' || c == '\''
                    || c == '’') {
                continue;
            }
            if (c == '×') {
                c = '*';
            } else if (c == '÷') {
                c = '/';
            } else if (c == '−') {
                c = '-';
            }
            out.append(c);
        }
        return out.toString();
    }

    public static String indexText(String expression, String result) {
        return normalize(expression) + "=" + normalize(result);
    }

    /** A contains-pattern for LIKE with backslash as the escape character. */
    public static String likePattern(String needle) {
        return "%" + needle.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
