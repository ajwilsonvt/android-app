package org.example.pocketmath.tree;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.example.pocketmath.engine.Evaluation;
import org.example.pocketmath.engine.Node;
import org.example.pocketmath.engine.Step;

/**
 * Positions the nodes of an evaluated expression and pairs each with its value
 * and derivation step. Pure Java, so the drawing and the text outline share one
 * tested model.
 *
 * Layout: leaves take successive columns from left to right and each parent is
 * centered over its children, so subtrees never overlap.
 */
public final class TreeModel {

    /** One node. The index in the list is its identity for drawing and accessibility. */
    public static final class Item {
        public final String label;
        public final String source;
        /** Offset of the source text within the whole expression. */
        public final int start;
        public final long value;
        /** Zero-based derivation step, or -1 for a number that needed none. */
        public final int step;
        public final int parent;
        public final int depth;
        private double column;

        Item(String label, String source, int start, long value, int step, int parent, int depth) {
            this.start = start;
            this.label = label;
            this.source = source;
            this.value = value;
            this.step = step;
            this.parent = parent;
            this.depth = depth;
        }

        public double column() {
            return column;
        }
    }

    private final List<Item> items = new ArrayList<>();
    private final Map<Node, Integer> steps = new IdentityHashMap<>();
    private final String input;
    private final List<Step> derivation;
    private int columns;
    private int rows;

    private TreeModel(String input, Evaluation evaluation) {
        this.input = input;
        this.derivation = evaluation.steps;
        for (int i = 0; i < derivation.size(); i++) {
            steps.put(derivation.get(i).node, i);
        }
    }

    public static TreeModel of(String input, Evaluation evaluation) {
        TreeModel model = new TreeModel(input, evaluation);
        model.place(evaluation.tree, -1, 0);
        return model;
    }

    /** Nodes in reading order: each parent before its children. */
    public List<Item> items() {
        return items;
    }

    public int columns() {
        return columns;
    }

    public int rows() {
        return rows;
    }

    private double place(Node node, int parent, int depth) {
        rows = Math.max(rows, depth + 1);
        Integer step = steps.get(node);
        String label;
        long value;
        if (node instanceof Node.Literal) {
            value = ((Node.Literal) node).value;
            label = Long.toString(value);
        } else {
            value = derivation.get(step).result;
            label = node instanceof Node.Binary ? ((Node.Binary) node).operator.symbol() : "−";
        }
        Item item = new Item(label, input.substring(node.start(), node.end()), node.start(), value,
                step == null ? -1 : step, parent, depth);
        int index = items.size();
        items.add(item);
        if (node instanceof Node.Binary) {
            double left = place(((Node.Binary) node).left, index, depth + 1);
            double right = place(((Node.Binary) node).right, index, depth + 1);
            item.column = (left + right) / 2;
        } else if (node instanceof Node.Negate) {
            item.column = place(((Node.Negate) node).operand, index, depth + 1);
        } else {
            item.column = columns++;
        }
        return item.column;
    }
}
