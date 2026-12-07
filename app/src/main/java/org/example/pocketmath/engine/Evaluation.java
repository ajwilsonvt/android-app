package org.example.pocketmath.engine;

import java.util.Collections;
import java.util.List;

/** The exact value of an expression and the ordered steps that produced it. */
public final class Evaluation {

    public final long value;
    public final List<Step> steps;
    public final Node tree;

    Evaluation(long value, List<Step> steps, Node tree) {
        this.value = value;
        this.steps = Collections.unmodifiableList(steps);
        this.tree = tree;
    }
}
