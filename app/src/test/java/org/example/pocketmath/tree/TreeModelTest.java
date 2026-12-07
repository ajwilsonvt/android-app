package org.example.pocketmath.tree;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.example.pocketmath.engine.EvaluationException;
import org.example.pocketmath.engine.Evaluator;
import org.junit.Test;

public class TreeModelTest {

    private static TreeModel model(String input) throws EvaluationException {
        return TreeModel.of(input, Evaluator.evaluate(input));
    }

    @Test
    public void centersParentsAndKeepsReadingOrder() throws EvaluationException {
        TreeModel tree = model("(2 + 3) * -4");
        assertEquals(6, tree.items().size());
        assertEquals(3, tree.columns());
        assertEquals(3, tree.rows());
        assertEquals("×", tree.items().get(0).label);
        assertEquals(1.25, tree.items().get(0).column(), 0.0);
        assertEquals(0.5, tree.items().get(1).column(), 0.0);
        assertEquals(-20L, tree.items().get(0).value);
    }

    @Test
    public void mapsNodesToSourceTextAndSteps() throws EvaluationException {
        TreeModel tree = model("(2 + 3) * -4");
        assertEquals("(2 + 3) * -4", tree.items().get(0).source);
        assertEquals("(2 + 3)", tree.items().get(1).source);
        assertEquals(0, tree.items().get(1).step);
        assertEquals(-1, tree.items().get(2).step);
        assertEquals("-4", tree.items().get(4).source);
        assertEquals(10, tree.items().get(4).start);
        assertEquals(1, tree.items().get(4).step);
        assertEquals(2, tree.items().get(0).step);
    }

    @Test
    public void nodesOnOneRowNeverShareAColumn() throws EvaluationException {
        TreeModel tree = model("1+2*3-(4+5)*(6-7)^2");
        for (TreeModel.Item a : tree.items()) {
            for (TreeModel.Item b : tree.items()) {
                assertTrue(a == b || a.depth != b.depth || Math.abs(a.column() - b.column()) >= 1);
            }
        }
    }
}
