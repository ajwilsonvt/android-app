package org.example.pocketmath.history;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes recent calculations. Methods touch the disk, so callers
 * run them off the main thread. Only the newest MAX_ENTRIES are kept.
 */
public final class HistoryRepository {

    public static final int MAX_ENTRIES = 50;

    private final HistoryDbHelper helper;

    public HistoryRepository(HistoryDbHelper helper) {
        this.helper = helper;
    }

    public void add(String expression, String result) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(HistoryDbHelper.COLUMN_EXPRESSION, expression);
            values.put(HistoryDbHelper.COLUMN_RESULT, result);
            values.put(HistoryDbHelper.COLUMN_CREATED_AT, System.currentTimeMillis());
            values.put(HistoryDbHelper.COLUMN_SEARCH, HistorySearch.indexText(expression, result));
            db.insertOrThrow(HistoryDbHelper.TABLE, null, values);
            db.delete(HistoryDbHelper.TABLE,
                    HistoryDbHelper.COLUMN_ID + " NOT IN (SELECT " + HistoryDbHelper.COLUMN_ID + " FROM "
                            + HistoryDbHelper.TABLE + " ORDER BY " + HistoryDbHelper.COLUMN_ID + " DESC LIMIT ?)",
                    new String[] {String.valueOf(MAX_ENTRIES)});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Newest first; a blank query returns everything. */
    public List<HistoryEntry> search(String query) {
        List<HistoryEntry> entries = new ArrayList<HistoryEntry>();
        String needle = HistorySearch.normalize(query);
        String where = needle.isEmpty() ? null : HistoryDbHelper.COLUMN_SEARCH + " LIKE ? ESCAPE '\\'";
        String[] arguments = needle.isEmpty() ? null : new String[] {HistorySearch.likePattern(needle)};
        Cursor cursor = helper.getReadableDatabase().query(HistoryDbHelper.TABLE,
                new String[] {HistoryDbHelper.COLUMN_ID, HistoryDbHelper.COLUMN_EXPRESSION,
                        HistoryDbHelper.COLUMN_RESULT, HistoryDbHelper.COLUMN_CREATED_AT},
                where, arguments, null, null, HistoryDbHelper.COLUMN_ID + " DESC", String.valueOf(MAX_ENTRIES));
        try {
            while (cursor.moveToNext()) {
                entries.add(new HistoryEntry(cursor.getLong(0), cursor.getString(1), cursor.getString(2),
                        cursor.getLong(3)));
            }
        } finally {
            cursor.close();
        }
        return entries;
    }

    public void clear() {
        helper.getWritableDatabase().delete(HistoryDbHelper.TABLE, null, null);
    }
}
