package org.example.pocketmath;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.google.android.material.color.MaterialColors;
import java.util.ArrayList;
import java.util.List;
import org.example.pocketmath.engine.Evaluation;
import org.example.pocketmath.engine.EvaluationException;
import org.example.pocketmath.engine.Evaluator;
import org.example.pocketmath.tree.TreeModel;

/**
 * The expression as a tree and as a text outline. Selecting a node in either
 * highlights its sub-expression and the derivation step that produced it.
 */
public class WorkbenchActivity extends ScreenActivity {

    static final String EXTRA_EXPRESSION = "org.example.pocketmath.EXPRESSION";
    private static final String STATE_SELECTED = "selected";

    private TreeModel tree;
    private Evaluation evaluation;
    private String input;
    private int selected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showScreen(R.layout.activity_workbench, true);
        input = getIntent().getStringExtra(EXTRA_EXPRESSION);
        try {
            evaluation = Evaluator.evaluate(input);
        } catch (EvaluationException e) {
            finish();
            return;
        }
        tree = TreeModel.of(input, evaluation);

        WorkbenchView view = findViewById(R.id.tree);
        view.setTree(tree);
        ListView outline = findViewById(R.id.outline);
        List<String> lines = new ArrayList<>();
        for (TreeModel.Item item : tree.items()) {
            String indent = new String(new char[item.depth * 3]).replace('\0', ' ');
            lines.add(indent + getString(R.string.outline_line, item.source, Explanations.number(item.value)));
        }
        outline.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_activated_1, lines));
        outline.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        outline.setOnItemClickListener((parent, row, position, id) -> {
            view.select(position);
            select(position);
        });
        view.setOnSelectListener(index -> {
            outline.setItemChecked(index, true);
            select(index);
        });

        int restored = savedInstanceState == null ? 0 : savedInstanceState.getInt(STATE_SELECTED);
        view.select(restored);
        outline.setItemChecked(restored, true);
        select(restored);
    }

    private void select(int index) {
        selected = index;
        TreeModel.Item item = tree.items().get(index);
        SpannableString marked = new SpannableString(input);
        int color = MaterialColors.getColor(findViewById(R.id.expression_text),
                com.google.android.material.R.attr.colorPrimaryContainer);
        marked.setSpan(new BackgroundColorSpan(color), item.start, item.start + item.source.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) findViewById(R.id.expression_text)).setText(marked);
        ((TextView) findViewById(R.id.step_text)).setText(item.step < 0
                ? getString(R.string.step_none, Explanations.number(item.value))
                : Explanations.step(getResources(), evaluation.steps.get(item.step), item.step));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SELECTED, selected);
    }
}
