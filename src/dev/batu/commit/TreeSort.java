package dev.batu.commit;

import com.intellij.openapi.vcs.changes.ui.ChangesBrowserNode;
import javax.swing.JTree;
import javax.swing.tree.*;
import java.util.*;
import static dev.batu.commit.SortOrder.Item;

/** One snapshot per model. No paths are saved outside the current UI. */
final class TreeSort {
    private final Map<ChangesBrowserNode<?>, Integer> positions = new IdentityHashMap<>();

    void apply(JTree tree, SortOrder order, boolean descending) {
        if (!(tree.getModel() instanceof DefaultTreeModel model)
                || !(model.getRoot() instanceof ChangesBrowserNode<?> root)) return;
        if (order == SortOrder.DEFAULT && positions.isEmpty()) return;
        var selected = tree.getSelectionPaths();
        var lead = tree.getLeadSelectionPath();
        var expanded = tree.getExpandedDescendants(new TreePath(root));
        var open = expanded == null ? List.<TreePath>of() : Collections.list(expanded);
        var comparator = order == SortOrder.DEFAULT
                ? Comparator.<Item>comparingInt(i -> positions.getOrDefault(i.node(), Integer.MAX_VALUE))
                : order.comparator(descending);
        boolean changed = false;
        var pending = new ArrayDeque<ChangesBrowserNode<?>>();
        pending.push(root);
        while (!pending.isEmpty()) {
            var parent = pending.pop();
            var files = new ArrayList<Item>();
            var groups = new ArrayList<Item>();
            for (int i = 0; i < parent.getChildCount(); i++) {
                if (!(parent.getChildAt(i) instanceof ChangesBrowserNode<?> node)) continue;
                if (!node.isLeaf()) pending.push(node);
                Item item = Item.from(node);
                if (item == null) continue;
                positions.putIfAbsent(node, i);
                (node instanceof ExtensionFactory.Group ? groups : files).add(item);
            }
            changed |= reorder(parent, files, comparator);
            if (order == SortOrder.EXTENSION || order == SortOrder.DEFAULT)
                changed |= reorder(parent, groups, comparator);
            else
                changed |= reorder(parent, groups, SortOrder.NAME.comparator(false));
        }
        if (order == SortOrder.DEFAULT) positions.clear();
        if (!changed) return;
        model.reload();
        for (TreePath path : open) tree.expandPath(path);
        if (selected != null) tree.setSelectionPaths(selected);
        if (lead != null) tree.setLeadSelectionPath(lead);
    }

    // Replace only sortable slots. Keep status headers, directories and other helpers fixed.
    private static boolean reorder(ChangesBrowserNode<?> parent, List<Item> items, Comparator<Item> cmp) {
        if (items.size() < 2) return false;
        var sorted = new ArrayList<>(items);
        sorted.sort(cmp);
        if (items.equals(sorted)) return false;
        var children = Collections.list(parent.children());
        int j = 0;
        for (int i = 0; i < children.size() && j < items.size(); i++) {
            if (children.get(i) == items.get(j).node()) children.set(i, sorted.get(j++).node());
        }
        // Removing from the end avoids repeated shifts for large changelists.
        for (int i = children.size()-1; i >= 0; i--) parent.remove(i);
        for (var child : children) parent.add((MutableTreeNode)child);
        return true;
    }
}
