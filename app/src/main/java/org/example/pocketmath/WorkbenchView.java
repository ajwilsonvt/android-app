package org.example.pocketmath;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import androidx.customview.widget.ExploreByTouchHelper;
import com.google.android.material.color.MaterialColors;
import java.util.List;
import org.example.pocketmath.tree.TreeModel;

/**
 * Draws the expression tree. Each node is also a virtual accessibility view,
 * so TalkBack can explore and activate nodes that exist only on the canvas.
 */
public final class WorkbenchView extends View {

    /** Told when the user picks a node by touch, keyboard or screen reader. */
    public interface OnSelectListener {
        void onSelect(int index);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float cell;
    private final float radius;
    private final Helper helper = new Helper();
    private TreeModel tree;
    private OnSelectListener listener;
    private int selected;

    public WorkbenchView(Context context, @Nullable AttributeSet attributes) {
        super(context, attributes);
        float density = getResources().getDisplayMetrics().density;
        // A cell wider than 48dp keeps every node a comfortable touch target.
        cell = 72 * density;
        radius = 26 * density;
        paint.setTextSize(16 * getResources().getDisplayMetrics().scaledDensity);
        paint.setTextAlign(Paint.Align.CENTER);
        setFocusable(true);
        ViewCompat.setAccessibilityDelegate(this, helper);
    }

    public void setTree(TreeModel model) {
        tree = model;
        requestLayout();
        helper.invalidateRoot();
        invalidate();
    }

    public void setOnSelectListener(OnSelectListener value) {
        listener = value;
    }

    public void select(int index) {
        selected = index;
        helper.invalidateRoot();
        invalidate();
    }

    private void choose(int index) {
        select(index);
        if (listener != null) {
            listener.onSelect(index);
        }
    }

    private float x(TreeModel.Item item) {
        return (float) (item.column() + 0.5) * cell;
    }

    private float y(TreeModel.Item item) {
        return (item.depth + 0.5f) * cell;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = tree == null ? 0 : Math.round(tree.columns() * cell);
        int height = tree == null ? 0 : Math.round(tree.rows() * cell);
        setMeasuredDimension(resolveSize(width, widthSpec), resolveSize(height, heightSpec));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (tree == null) {
            return;
        }
        List<TreeModel.Item> items = tree.items();
        int line = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutline);
        int fill = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurfaceVariant);
        int text = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        int accent = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary);
        int onAccent = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnPrimary);

        paint.setStrokeWidth(radius / 12);
        paint.setColor(line);
        for (TreeModel.Item item : items) {
            if (item.parent >= 0) {
                TreeModel.Item parent = items.get(item.parent);
                canvas.drawLine(x(parent), y(parent), x(item), y(item), paint);
            }
        }
        for (int i = 0; i < items.size(); i++) {
            TreeModel.Item item = items.get(i);
            paint.setColor(i == selected ? accent : fill);
            canvas.drawCircle(x(item), y(item), radius, paint);
            paint.setColor(i == selected ? onAccent : text);
            float baseline = y(item) - (paint.ascent() + paint.descent()) / 2;
            canvas.save();
            canvas.clipRect(new RectF(x(item) - radius, y(item) - radius, x(item) + radius, y(item) + radius));
            canvas.drawText(item.label, x(item), baseline, paint);
            canvas.restore();
        }
    }

    private int nodeAt(float px, float py) {
        if (tree != null) {
            for (int i = 0; i < tree.items().size(); i++) {
                TreeModel.Item item = tree.items().get(i);
                if (Math.hypot(px - x(item), py - y(item)) <= cell / 2) {
                    return i;
                }
            }
        }
        return ExploreByTouchHelper.INVALID_ID;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int index = nodeAt(event.getX(), event.getY());
        if (index == ExploreByTouchHelper.INVALID_ID) {
            return super.onTouchEvent(event);
        }
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            choose(index);
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean dispatchHoverEvent(MotionEvent event) {
        return helper.dispatchHoverEvent(event) || super.dispatchHoverEvent(event);
    }

    /** Left and right move through the nodes in reading order. */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        int next = keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? selected + 1
                : keyCode == KeyEvent.KEYCODE_DPAD_LEFT ? selected - 1 : -1;
        if (tree != null && next >= 0 && next < tree.items().size()) {
            choose(next);
            announceForAccessibility(describe(next));
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    String describe(int index) {
        TreeModel.Item item = tree.items().get(index);
        return getResources().getString(R.string.node_description, item.source,
                Explanations.number(item.value), item.depth + 1);
    }

    private final class Helper extends ExploreByTouchHelper {

        Helper() {
            super(WorkbenchView.this);
        }

        @Override
        protected int getVirtualViewAt(float px, float py) {
            return nodeAt(px, py);
        }

        @Override
        protected void getVisibleVirtualViews(List<Integer> ids) {
            if (tree != null) {
                for (int i = 0; i < tree.items().size(); i++) {
                    ids.add(i);
                }
            }
        }

        @Override
        protected void onPopulateNodeForVirtualView(int id, @NonNull AccessibilityNodeInfoCompat node) {
            TreeModel.Item item = tree.items().get(id);
            node.setContentDescription(describe(id));
            node.setSelected(id == selected);
            node.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK);
            int half = Math.round(cell / 2);
            int cx = Math.round(x(item));
            int cy = Math.round(y(item));
            node.setBoundsInParent(new Rect(cx - half, cy - half, cx + half, cy + half));
        }

        @Override
        protected boolean onPerformActionForVirtualView(int id, int action, @Nullable Bundle arguments) {
            if (action == AccessibilityNodeInfoCompat.ACTION_CLICK) {
                choose(id);
                invalidateVirtualView(id);
                return true;
            }
            return false;
        }
    }
}
