package org.example.pocketmath;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.example.pocketmath.engine.Evaluation;
import org.example.pocketmath.engine.EvaluationException;
import org.example.pocketmath.engine.Evaluator;
import org.example.pocketmath.history.HistoryEntry;
import org.example.pocketmath.history.HistoryExport;

/**
 * Calculator screen: evaluates exact integer expressions, explains each step,
 * and searches, shares and exports recent calculations.
 */
public class MainActivity extends ScreenActivity {

    private MainViewModel model;
    private EditText expression;
    private TextView result;
    private TextView error;
    private TextView steps;
    private View workbench;
    private ArrayAdapter<HistoryEntry> historyAdapter;
    private List<HistoryEntry> shownHistory = new ArrayList<>();

    // The system file picker grants access to the one file chosen, so no storage permission is needed.
    private final ActivityResultLauncher<String> createCsv = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/csv"), this::writeCsv);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_main, false);
        model = new ViewModelProvider(this).get(MainViewModel.class);

        expression = findViewById(R.id.expression);
        result = findViewById(R.id.result);
        error = findViewById(R.id.error);
        steps = findViewById(R.id.steps);
        workbench = findViewById(R.id.open_workbench);

        findViewById(R.id.evaluate).setOnClickListener(v -> evaluate());
        expression.setOnEditorActionListener((v, actionId, event) -> {
            boolean enterKey = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_DONE || enterKey) {
                evaluate();
                return true;
            }
            return false;
        });
        workbench.setOnClickListener(v -> startActivity(new Intent(this, WorkbenchActivity.class)
                .putExtra(WorkbenchActivity.EXTRA_EXPRESSION, model.shownExpression())));

        setUpHistory();
        if (model.shownExpression() != null) {
            show(model.shownExpression(), false);
        }
    }

    private void setUpHistory() {
        historyAdapter = new ArrayAdapter<HistoryEntry>(this, R.layout.item_history, new ArrayList<>()) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                TextView row = (TextView) super.getView(position, convertView, parent);
                HistoryEntry entry = getItem(position);
                row.setText(getString(R.string.history_item, entry.expression, entry.result));
                return row;
            }
        };
        ListView list = findViewById(R.id.history);
        list.setAdapter(historyAdapter);
        list.setEmptyView(findViewById(R.id.history_empty));
        list.setOnItemClickListener((parent, view, position, id) -> {
            HistoryEntry entry = historyAdapter.getItem(position);
            expression.setText(entry.expression);
            expression.setSelection(entry.expression.length());
            show(entry.expression, false);
        });
        model.history().observe(this, entries -> {
            shownHistory = entries;
            historyAdapter.clear();
            historyAdapter.addAll(entries);
        });

        EditText search = findViewById(R.id.search);
        search.setText(model.query());
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals(model.query())) {
                    model.search(s.toString());
                }
            }
        });
    }

    private void evaluate() {
        show(expression.getText().toString(), true);
    }

    /** Evaluates and displays the expression; successful results are optionally saved. */
    private void show(String input, boolean record) {
        model.setShownExpression(input);
        try {
            Evaluation evaluation = Evaluator.evaluate(input);
            String value = Explanations.number(evaluation.value);
            result.setText(value);
            error.setVisibility(View.GONE);
            steps.setText(Explanations.steps(getResources(), evaluation.steps));
            steps.setVisibility(View.VISIBLE);
            workbench.setVisibility(View.VISIBLE);
            if (record) {
                model.record(input.trim(), value);
            }
        } catch (EvaluationException e) {
            result.setText("");
            error.setText(Explanations.error(getResources(), e));
            error.setVisibility(View.VISIBLE);
            steps.setVisibility(View.GONE);
            workbench.setVisibility(View.GONE);
            highlight(e.getPosition());
        }
    }

    /** Selects the offending character so the user sees exactly where the problem is. */
    private void highlight(int position) {
        int length = expression.getText().length();
        if (position >= 0 && position < length) {
            expression.requestFocus();
            expression.setSelection(position, position + 1);
        }
    }

    private void writeCsv(Uri target) {
        if (target == null) {
            return;
        }
        try (OutputStream out = getContentResolver().openOutputStream(target, "wt")) {
            if (out == null) {
                throw new IOException("no stream");
            }
            out.write(HistoryExport.csv(shownHistory).getBytes(StandardCharsets.UTF_8));
            toast(R.string.export_done);
        } catch (IOException e) {
            toast(R.string.export_failed);
        }
    }

    private void share() {
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, HistoryExport.text(shownHistory));
        startActivity(Intent.createChooser(send, getString(R.string.menu_share)));
    }

    private void toast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_text_tools) {
            startActivity(new Intent(this, TextToolsActivity.class));
        } else if (id == R.id.action_share) {
            share();
        } else if (id == R.id.action_export) {
            try {
                createCsv.launch("calculations.csv");
            } catch (ActivityNotFoundException e) {
                toast(R.string.export_failed);
            }
        } else if (id == R.id.action_clear_history) {
            model.clearHistory();
            toast(R.string.history_cleared);
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }
}
