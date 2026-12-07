package org.example.pocketmath.history;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Creates and versions the on-device history database. */
public final class HistoryDbHelper extends SQLiteOpenHelper {

    static final String TABLE = "history";
    static final String COLUMN_ID = "_id";
    static final String COLUMN_EXPRESSION = "expression";
    static final String COLUMN_RESULT = "result";
    static final String COLUMN_CREATED_AT = "created_at";

    private static final String DATABASE_NAME = "history.db";
    private static final int DATABASE_VERSION = 1;

    public HistoryDbHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_EXPRESSION + " TEXT NOT NULL, "
                + COLUMN_RESULT + " TEXT NOT NULL, "
                + COLUMN_CREATED_AT + " INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 is the first schema; future versions add ALTER steps here,
        // one per version, so existing history is migrated rather than dropped.
    }
}
