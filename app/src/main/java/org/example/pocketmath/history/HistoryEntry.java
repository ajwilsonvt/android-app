package org.example.pocketmath.history;

/** One saved calculation. */
public final class HistoryEntry {

    public final long id;
    public final String expression;
    public final String result;
    public final long createdAtMillis;

    public HistoryEntry(long id, String expression, String result, long createdAtMillis) {
        this.id = id;
        this.expression = expression;
        this.result = result;
        this.createdAtMillis = createdAtMillis;
    }
}
