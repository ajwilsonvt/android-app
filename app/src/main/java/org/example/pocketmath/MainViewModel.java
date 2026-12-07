package org.example.pocketmath;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.example.pocketmath.history.HistoryDbHelper;
import org.example.pocketmath.history.HistoryEntry;
import org.example.pocketmath.history.HistoryRepository;

/**
 * Calculator state that outlives the activity. The shown expression and search
 * text are saved for process death; results are recomputed from them.
 */
public final class MainViewModel extends AndroidViewModel {

    private static final String SHOWN = "shown_expression";
    private static final String QUERY = "query";

    private final SavedStateHandle state;
    private final HistoryDbHelper helper;
    private final HistoryRepository repository;
    // One thread keeps writes and the reads that follow them in order.
    private final ExecutorService disk = Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<HistoryEntry>> history = new MutableLiveData<>();

    public MainViewModel(@NonNull Application application, @NonNull SavedStateHandle state) {
        super(application);
        this.state = state;
        helper = new HistoryDbHelper(application);
        repository = new HistoryRepository(helper);
        refresh();
    }

    LiveData<List<HistoryEntry>> history() {
        return history;
    }

    String shownExpression() {
        return state.get(SHOWN);
    }

    void setShownExpression(String expression) {
        state.set(SHOWN, expression);
    }

    String query() {
        String query = state.get(QUERY);
        return query == null ? "" : query;
    }

    void search(String query) {
        state.set(QUERY, query);
        refresh();
    }

    void record(String expression, String result) {
        disk.execute(() -> repository.add(expression, result));
        refresh();
    }

    void clearHistory() {
        disk.execute(repository::clear);
        refresh();
    }

    private void refresh() {
        String query = query();
        disk.execute(() -> history.postValue(repository.search(query)));
    }

    @Override
    protected void onCleared() {
        disk.execute(helper::close);
        disk.shutdown();
    }
}
