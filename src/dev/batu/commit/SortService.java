package dev.batu.commit;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.changes.ui.ChangesListView;
import javax.swing.*;

import java.lang.ref.WeakReference;
import java.util.*;

public final class SortService implements Disposable {
    private static final String KEY = "dev.batu.commit.sort";
    private final PropertiesComponent prefs;
    private final Map<ChangesListView, WeakReference<Binding>> views = new WeakHashMap<>();
    SortOrder order;
    boolean descending;
    private volatile boolean disposed;

    public SortService(Project project) {
        prefs = PropertiesComponent.getInstance(project);
        try { order = SortOrder.valueOf(prefs.getValue(KEY, "DEFAULT")); }
        catch (IllegalArgumentException ignored) { order = SortOrder.DEFAULT; }
        descending = order != SortOrder.DEFAULT && prefs.getBoolean(KEY + ".reverse", false);
    }

    void bind(ChangesListView view) {
        if (disposed || view == null || views.containsKey(view)) return;
        Binding binding = new Binding(view, () -> order, () -> descending);
        views.put(view, new WeakReference<>(binding));
        binding.schedule();
    }

    void choose(ChangesListView view, SortOrder next, boolean reverse) {
        order = next;
        descending = next != SortOrder.DEFAULT && reverse;
        prefs.setValue(KEY, order.name(), "DEFAULT");
        prefs.setValue(KEY + ".reverse", descending, false);
        bind(view);
        for (var ref : new ArrayList<>(views.values())) {
            Binding b = ref.get();
            if (b != null) b.schedule();
        }
    }

    @Override public void dispose() {
        disposed = true;
        Runnable cleanup = () -> {
            for (var ref : new ArrayList<>(views.values())) {
                Binding b = ref.get();
                if (b == null) continue;
                b.close();
            }
            views.clear();
        };
        if (SwingUtilities.isEventDispatchThread()) cleanup.run();
        else ApplicationManager.getApplication().invokeLater(cleanup);
    }
}
