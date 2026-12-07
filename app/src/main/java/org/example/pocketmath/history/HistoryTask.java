package org.example.pocketmath.history;

import android.os.AsyncTask;
import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Runs one history operation on a background thread and delivers the
 * refreshed list on the main thread. The listener is held weakly so a task
 * that finishes after rotation cannot leak the old activity.
 */
public final class HistoryTask extends AsyncTask<Void, Void, List<HistoryEntry>> {

    /** Receives the refreshed history on the main thread. */
    public interface Listener {
        void onHistoryLoaded(List<HistoryEntry> entries);
    }

    private enum Action { LOAD, ADD, CLEAR }

    private final HistoryRepository repository;
    private final WeakReference<Listener> listener;
    private final Action action;
    private final String expression;
    private final String result;

    private HistoryTask(HistoryRepository repository, Listener listener, Action action, String expression,
                        String result) {
        this.repository = repository;
        this.listener = new WeakReference<Listener>(listener);
        this.action = action;
        this.expression = expression;
        this.result = result;
    }

    public static void load(HistoryRepository repository, Listener listener) {
        new HistoryTask(repository, listener, Action.LOAD, null, null).execute();
    }

    public static void add(HistoryRepository repository, Listener listener, String expression, String result) {
        new HistoryTask(repository, listener, Action.ADD, expression, result).execute();
    }

    public static void clear(HistoryRepository repository, Listener listener) {
        new HistoryTask(repository, listener, Action.CLEAR, null, null).execute();
    }

    @Override
    protected List<HistoryEntry> doInBackground(Void... ignored) {
        if (action == Action.ADD) {
            repository.add(expression, result);
        } else if (action == Action.CLEAR) {
            repository.clear();
        }
        return repository.recent();
    }

    @Override
    protected void onPostExecute(List<HistoryEntry> entries) {
        Listener target = listener.get();
        if (target != null) {
            target.onHistoryLoaded(entries);
        }
    }
}
