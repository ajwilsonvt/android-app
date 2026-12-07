package org.example.pocketmath;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.lifecycle.ViewModelProvider;
import java.util.Locale;
import org.example.pocketmath.text.TextStats;
import org.example.pocketmath.text.TextTools;

/** Text clean-up tools with live word, character and line counts and one-step undo. */
public class TextToolsActivity extends ScreenActivity {

    private EditText text;
    private TextView stats;
    private Button undo;
    private TextToolsViewModel model;

    private interface Transform {
        String apply(String input, Locale locale);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_text_tools, true);
        model = new ViewModelProvider(this).get(TextToolsViewModel.class);

        text = findViewById(R.id.text);
        stats = findViewById(R.id.stats);
        undo = findViewById(R.id.undo);

        text.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateStats();
            }
        });

        bind(R.id.clean_up, new Transform() {
            @Override
            public String apply(String input, Locale locale) {
                return TextTools.cleanUp(input);
            }
        });
        bind(R.id.upper, new Transform() {
            @Override
            public String apply(String input, Locale locale) {
                return TextTools.upperCase(input, locale);
            }
        });
        bind(R.id.lower, new Transform() {
            @Override
            public String apply(String input, Locale locale) {
                return TextTools.lowerCase(input, locale);
            }
        });
        bind(R.id.title_case, new Transform() {
            @Override
            public String apply(String input, Locale locale) {
                return TextTools.titleCase(input, locale);
            }
        });
        bind(R.id.dedupe, new Transform() {
            @Override
            public String apply(String input, Locale locale) {
                return TextTools.removeDuplicateLines(input);
            }
        });
        undo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (model.undoText() != null) {
                    replaceText(model.undoText());
                    setUndo(null);
                }
            }
        });

        setUndo(model.undoText());
        updateStats();
    }

    private void bind(int buttonId, final Transform transform) {
        findViewById(buttonId).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String before = text.getText().toString();
                String after = transform.apply(before, Locale.getDefault());
                if (!after.equals(before)) {
                    setUndo(before);
                    replaceText(after);
                }
            }
        });
    }

    private void replaceText(String value) {
        text.setText(value);
        text.setSelection(value.length());
    }

    private void setUndo(String value) {
        model.setUndoText(value);
        undo.setEnabled(value != null);
    }

    private void updateStats() {
        TextStats counts = TextStats.of(text.getText().toString());
        stats.setText(getString(R.string.text_stats, counts.words, counts.characters, counts.lines));
    }
}
