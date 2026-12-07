package org.example.pocketmath;

import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

/** Keeps the pending undo text across rotation and process death. */
public final class TextToolsViewModel extends ViewModel {

    private static final String UNDO = "undo_text";

    private final SavedStateHandle state;

    public TextToolsViewModel(SavedStateHandle state) {
        this.state = state;
    }

    String undoText() {
        return state.get(UNDO);
    }

    void setUndoText(String value) {
        state.set(UNDO, value);
    }
}
