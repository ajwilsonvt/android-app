package org.example.pocketmath;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.example.pocketmath.history.HistoryDbHelper;
import org.example.pocketmath.history.HistoryRepository;
import org.example.pocketmath.history.Schema;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class HistoryMigrationTest {

    @Test
    public void versionOneRowsSurviveAndBecomeSearchable() {
        Context context = ApplicationProvider.getApplicationContext();
        String name = "migration-test.db";
        context.deleteDatabase(name);
        try (SQLiteDatabase old = context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null)) {
            old.execSQL(Schema.statements(0, 1).get(0));
            old.execSQL("INSERT INTO history (expression, result, created_at) VALUES ('1000 × 3', '3,000', 0)");
            old.setVersion(1);
        }
        try (HistoryDbHelper helper = new HistoryDbHelper(context, name)) {
            assertEquals(1, new HistoryRepository(helper).search("1000*3").size());
        }
        context.deleteDatabase(name);
    }
}
