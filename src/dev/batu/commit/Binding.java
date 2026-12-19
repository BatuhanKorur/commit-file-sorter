package dev.batu.commit;

import com.intellij.ui.treeStructure.Tree;
import javax.swing.SwingUtilities;
import javax.swing.event.*;
import javax.swing.tree.TreeModel;
import java.beans.PropertyChangeListener;
import java.util.function.*;

/** EDT-only, owned by the tree through its property listener. */
final class Binding implements AutoCloseable, TreeModelListener {
    private final Tree view;
    private final Supplier<SortOrder> order;
    private final BooleanSupplier descending;
    private TreeModel model;
    private TreeSort sort;
    private boolean queued, closed, applying;
    private final PropertyChangeListener listener = event -> reset();

    Binding(Tree view, Supplier<SortOrder> order, BooleanSupplier descending) {
        this.view = view;
        this.order = order;
        this.descending = descending;
        view.addPropertyChangeListener("model", listener);
        reset();
    }

    private void reset() {
        if (model != null) model.removeTreeModelListener(this);
        model = view.getModel();
        if (model != null) model.addTreeModelListener(this);
        sort = new TreeSort();
        refresh();
    }

    private void refresh() {
        if (order.get() != SortOrder.DEFAULT) schedule();
    }

    @Override public void treeNodesInserted(TreeModelEvent e) { refresh(); }
    @Override public void treeNodesRemoved(TreeModelEvent e) { refresh(); }
    @Override public void treeNodesChanged(TreeModelEvent e) { refresh(); }
    @Override public void treeStructureChanged(TreeModelEvent e) {
        // TreeSort itself emits a structure event when it reloads the tree.
        if (!applying) refresh();
    }

    void schedule() {
        if (queued || closed) return;
        queued = true;
        // Run after the IDE restores the new model's expansion and selection.
        SwingUtilities.invokeLater(() -> {
            queued = false;
            if (closed) return;
            applying = true;
            try {
                sort.apply(view, order.get(), descending.getAsBoolean());
            } finally {
                applying = false;
            }
        });
    }

    @Override public void close() {
        closed = true;
        view.removePropertyChangeListener("model", listener);
        if (model != null) model.removeTreeModelListener(this);
        sort.apply(view, SortOrder.DEFAULT, false);
    }
}
