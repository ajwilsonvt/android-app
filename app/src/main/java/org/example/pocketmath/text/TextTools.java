package org.example.pocketmath.text;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Pure string clean-up operations used by the text tools screen. */
public final class TextTools {

    private TextTools() {
    }

    /**
     * Trims every line, collapses runs of spaces and tabs to one space, and
     * allows at most one blank line between paragraphs.
     */
    public static String cleanUp(String text) {
        String[] lines = text.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
        StringBuilder out = new StringBuilder(text.length());
        boolean blankPending = false;
        for (String line : lines) {
            String clean = line.replaceAll("[ \\t\\u00A0]+", " ").trim();
            if (clean.length() == 0) {
                blankPending = out.length() > 0;
                continue;
            }
            if (out.length() > 0) {
                out.append(blankPending ? "\n\n" : "\n");
            }
            out.append(clean);
            blankPending = false;
        }
        return out.toString();
    }

    public static String upperCase(String text, Locale locale) {
        return text.toUpperCase(locale);
    }

    public static String lowerCase(String text, Locale locale) {
        return text.toLowerCase(locale);
    }

    /** Capitalizes the first letter of each word and lowercases the rest. */
    public static String titleCase(String text, Locale locale) {
        StringBuilder out = new StringBuilder(text.length());
        boolean startOfWord = true;
        int i = 0;
        while (i < text.length()) {
            int codePoint = text.codePointAt(i);
            String character = new String(Character.toChars(codePoint));
            if (Character.isLetterOrDigit(codePoint) || codePoint == '\'' || codePoint == '’') {
                out.append(startOfWord ? character.toUpperCase(locale) : character.toLowerCase(locale));
                startOfWord = false;
            } else {
                out.append(character);
                startOfWord = true;
            }
            i += Character.charCount(codePoint);
        }
        return out.toString();
    }

    /** Removes repeated lines, keeping the first occurrence of each in order. */
    public static String removeDuplicateLines(String text) {
        String[] lines = text.replace("\r\n", "\n").split("\n", -1);
        Set<String> seen = new HashSet<String>();
        StringBuilder out = new StringBuilder(text.length());
        boolean first = true;
        for (String line : lines) {
            if (seen.add(line)) {
                if (!first) {
                    out.append('\n');
                }
                out.append(line);
                first = false;
            }
        }
        return out.toString();
    }
}
