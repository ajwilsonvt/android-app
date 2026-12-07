package org.example.pocketmath;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import org.example.pocketmath.engine.Evaluation;
import org.example.pocketmath.engine.EvaluationException;
import org.example.pocketmath.engine.Evaluator;
import org.example.pocketmath.history.HistoryDbHelper;
import org.example.pocketmath.history.HistoryEntry;
import org.example.pocketmath.history.HistoryRepository;
import org.example.pocketmath.history.HistoryTask;

/**
 * Calculator screen: evaluates exact integer expressions, explains each step,
 * and keeps recent calculations in local storage.
 */
public class MainActivity extends AppCompatActivity implements HistoryTask.Listener {

    // The expression whose result is on screen. Re-evaluating it after
    // rotation is instant and deterministic, so only the text is saved.
    private static final String STATE_SHOWN_EXPRESSION = "shown_expression";

    private EditText expression;
    private TextView result;
    private TextView error;
    private TextView stepsLabel;
    private View stepsScroll;
    private TextView steps;
    private TextView historyEmpty;
    private ArrayAdapter<HistoryEntry> historyAdapter;
    private HistoryRepository history;
    private String shownExpression;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        expression = (EditText) findViewById(R.id.expression);
        result = (TextView) findViewById(R.id.result);
        error = (TextView) findViewById(R.id.error);
        stepsLabel = (TextView) findViewById(R.id.steps_label);
        stepsScroll = findViewById(R.id.steps_scroll);
        steps = (TextView) findViewById(R.id.steps);
        historyEmpty = (TextView) findViewById(R.id.history_empty);
        history = new HistoryRepository(new HistoryDbHelper(this));

        Button evaluate = (Button) findViewById(R.id.evaluate);
        evaluate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                evaluate(true);
            }
        });
        expression.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                boolean enterKey = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN;
                if (actionId == EditorInfo.IME_ACTION_DONE || enterKey) {
                    evaluate(true);
                    return true;
                }
                return false;
            }
        });

        setUpHistoryList();

        if (savedInstanceState != null) {
            shownExpression = savedInstanceState.getString(STATE_SHOWN_EXPRESSION);
            if (shownExpression != null) {
                show(shownExpression, false);
            }
        }
        HistoryTask.load(history, this);
    }

    private void setUpHistoryList() {
        historyAdapter = new ArrayAdapter<HistoryEntry>(this, R.layout.item_history, new ArrayList<HistoryEntry>()) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView row = (TextView) super.getView(position, convertView, parent);
                HistoryEntry entry = getItem(position);
                row.setText(getString(R.string.history_item, entry.expression, entry.result));
                return row;
            }
        };
        ListView list = (ListView) findViewById(R.id.history);
        list.setAdapter(historyAdapter);
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                HistoryEntry entry = historyAdapter.getItem(position);
                expression.setText(entry.expression);
                expression.setSelection(entry.expression.length());
                show(entry.expression, false);
            }
        });
    }

    private void evaluate(boolean record) {
        show(expression.getText().toString(), record);
    }

    /** Evaluates and displays the expression; successful results are optionally saved. */
    private void show(String input, boolean record) {
        shownExpression = input;
        try {
            Evaluation evaluation = Evaluator.evaluate(input);
            String value = Explanations.number(evaluation.value);
            result.setText(value);
            error.setVisibility(View.GONE);
            steps.setText(Explanations.steps(getResources(), evaluation.steps));
            setStepsVisible(true);
            if (record) {
                HistoryTask.add(history, this, input.trim(), value);
            }
        } catch (EvaluationException e) {
            result.setText("");
            error.setText(Explanations.error(getResources(), e));
            error.setVisibility(View.VISIBLE);
            setStepsVisible(false);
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

    private void setStepsVisible(boolean visible) {
        int visibility = visible ? View.VISIBLE : View.GONE;
        stepsLabel.setVisibility(visibility);
        stepsScroll.setVisibility(visibility);
    }

    @Override
    public void onHistoryLoaded(List<HistoryEntry> entries) {
        historyAdapter.clear();
        for (HistoryEntry entry : entries) {
            historyAdapter.add(entry);
        }
        historyEmpty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_SHOWN_EXPRESSION, shownExpression);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_text_tools) {
            startActivity(new Intent(this, TextToolsActivity.class));
            return true;
        }
        if (id == R.id.action_clear_history) {
            HistoryTask.clear(history, this);
            Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
