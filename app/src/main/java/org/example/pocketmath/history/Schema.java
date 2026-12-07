package org.example.pocketmath.history;

import java.util.ArrayList;
import java.util.List;

/** The history schema as an ordered list of changes, one entry per version. */
public final class Schema {

    public static final int VERSION = 2;

    private static final String[][] CHANGES = {
        {"CREATE TABLE history (_id INTEGER PRIMARY KEY AUTOINCREMENT, expression TEXT NOT NULL, "
                + "result TEXT NOT NULL, created_at INTEGER NOT NULL)"},
        {"ALTER TABLE history ADD COLUMN search_text TEXT NOT NULL DEFAULT ''"},
    };

    private Schema() {
    }

    /** Statements that take a database from one version to another; 0 means empty. */
    public static List<String> statements(int from, int to) {
        List<String> statements = new ArrayList<>();
        for (int version = from; version < to; version++) {
            for (String statement : CHANGES[version]) {
                statements.add(statement);
            }
        }
        return statements;
    }
}
