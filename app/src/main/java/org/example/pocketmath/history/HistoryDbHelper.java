package org.example.pocketmath.history;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Creates and versions the on-device history database. */
public final class HistoryDbHelper extends SQLiteOpenHelper {

    static final String TABLE = "history";
    static final String COLUMN_ID = "_id";
    static final String COLUMN_EXPRESSION = "expression";
    static final String COLUMN_RESULT = "result";
    static final String COLUMN_CREATED_AT = "created_at";
    static final String COLUMN_SEARCH = "search_text";

    private static final String DATABASE_NAME = "history.db";
    public HistoryDbHelper(Context context) {
        this(context, DATABASE_NAME);
    }

    /** Lets tests use a database of their own. */
    public HistoryDbHelper(Context context, String name) {
        super(context.getApplicationContext(), name, null, Schema.VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        for (String statement : Schema.statements(0, Schema.VERSION)) {
            db.execSQL(statement);
        }
    }

    /** SQLiteOpenHelper runs this inside a transaction, so it applies fully or not at all. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        for (String statement : Schema.statements(oldVersion, newVersion)) {
            db.execSQL(statement);
        }
        if (oldVersion < 2) {
            backfillSearchText(db);
        }
    }

    private static void backfillSearchText(SQLiteDatabase db) {
        try (Cursor rows = db.query(TABLE, new String[] {COLUMN_ID, COLUMN_EXPRESSION, COLUMN_RESULT},
                null, null, null, null, null)) {
            while (rows.moveToNext()) {
                ContentValues values = new ContentValues();
                values.put(COLUMN_SEARCH, HistorySearch.indexText(rows.getString(1), rows.getString(2)));
                db.update(TABLE, values, COLUMN_ID + " = ?", new String[] {rows.getString(0)});
            }
        }
    }
}
