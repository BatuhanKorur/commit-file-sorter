package dev.batu.commit;

import javax.swing.*;
import java.beans.PropertyChangeListener;
import java.util.function.*;

/** EDT-only, owned by the tree through its property listener. */
final class Binding implements AutoCloseable {
    private final JTree view;
    private final Supplier<SortOrder> order;
    private final BooleanSupplier descending;
    private TreeSort sort = new TreeSort();
    private boolean queued, closed;
    private final PropertyChangeListener listener = event -> reset();

    Binding(JTree view, Supplier<SortOrder> order, BooleanSupplier descending) {
        this.view = view;
        this.order = order;
        this.descending = descending;
        view.addPropertyChangeListener("model", listener);
    }

    private void reset() {
        sort = new TreeSort();
        if (order.get() != SortOrder.DEFAULT) schedule();
    }

    void schedule() {
        if (queued || closed) return;
        queued = true;
        // Run after the IDE restores the new model's expansion and selection.
        SwingUtilities.invokeLater(() -> {
            queued = false;
            if (!closed) sort.apply(view, order.get(), descending.getAsBoolean());
        });
    }

    @Override public void close() {
        closed = true;
        view.removePropertyChangeListener("model", listener);
        sort.apply(view, SortOrder.DEFAULT, false);
    }
}
