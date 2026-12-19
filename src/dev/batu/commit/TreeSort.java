package dev.batu.commit;

import com.intellij.openapi.vcs.changes.ui.ChangesBrowserNode;
import com.intellij.ui.treeStructure.Tree;
import javax.swing.tree.*;
import java.util.*;
import static dev.batu.commit.SortOrder.Item;

/** One snapshot per model. No paths are saved outside the current UI. */
final class TreeSort {
    private record Snapshot(List<ChangesBrowserNode<?>> files, List<ChangesBrowserNode<?>> groups) {}
    private Map<ChangesBrowserNode<?>, Snapshot> originals = new IdentityHashMap<>();

    void apply(Tree tree, SortOrder order, boolean descending) {
        if (!(tree.getModel() instanceof DefaultTreeModel model)
                || !(model.getRoot() instanceof ChangesBrowserNode<?> root)) return;
        if (order == SortOrder.DEFAULT && originals.isEmpty()) return;
        var snapshots = new IdentityHashMap<ChangesBrowserNode<?>, Snapshot>();
        var comparator = order == SortOrder.DEFAULT ? null : order.comparator(descending);
        var groupComparator = order == SortOrder.EXTENSION || order == SortOrder.DEFAULT
                ? comparator : SortOrder.NAME.comparator(false);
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
                (node instanceof ExtensionFactory.Group ? groups : files).add(item);
            }
            if (files.isEmpty() && groups.isEmpty()) continue;
            var previous = originals.get(parent);
            var snapshot = new Snapshot(
                    nativeOrder(files, previous == null ? List.of() : previous.files()),
                    nativeOrder(groups, previous == null ? List.of() : previous.groups()));
            if (order != SortOrder.DEFAULT) snapshots.put(parent, snapshot);
            changed |= reorder(parent, files, snapshot.files(), comparator);
            changed |= reorder(parent, groups, snapshot.groups(), groupComparator);
        }
        originals = snapshots;
        if (!changed) return;
        var selected = tree.getSelectionPaths();
        var anchor = tree.getAnchorSelectionPath();
        var lead = tree.getLeadSelectionPath();
        // Unlike JTree.getExpandedDescendants, this includes open branches hidden
        // below a closed ancestor. Expanding them also opens their ancestors.
        var open = tree.getExpandedPaths();
        var closed = new HashSet<TreePath>();
        for (var path : open) {
            for (var p = path.getParentPath(); p != null && !open.contains(p); p = p.getParentPath()) {
                if (p.getParentPath() != null || tree.isRootVisible()) closed.add(p);
            }
        }
        model.reload();
        tree.expandPaths(open);
        tree.collapsePaths(closed);
        if (selected != null) tree.setSelectionPaths(selected);
        tree.setAnchorSelectionPath(anchor);
        tree.setLeadSelectionPath(lead);
    }

    // Keep new nodes at their insertion slots. Fill the remaining slots with
    // surviving siblings in their original order, forgetting removed nodes.
    private static List<ChangesBrowserNode<?>> nativeOrder(List<Item> items, List<ChangesBrowserNode<?>> previous) {
        if (items.isEmpty()) return List.of();
        var nodes = new ArrayList<ChangesBrowserNode<?>>(items.size());
        for (var item : items) nodes.add(item.node());
        if (previous.isEmpty()) return nodes;
        var current = new IdentityHashMap<ChangesBrowserNode<?>, Boolean>();
        for (var node : nodes) current.put(node, false);
        int retained = 0;
        for (var node : previous) {
            if (current.replace(node, true) != null) retained++;
        }
        if (retained == nodes.size() && retained == previous.size()) return previous;
        int slot = 0;
        for (var node : previous) {
            if (!current.containsKey(node)) continue;
            while (!current.get(nodes.get(slot))) slot++;
            nodes.set(slot++, node);
        }
        return nodes;
    }

    // Replace only sortable slots. Keep status headers, directories and other helpers fixed.
    private static boolean reorder(ChangesBrowserNode<?> parent, List<Item> items,
                                   List<ChangesBrowserNode<?>> original, Comparator<Item> cmp) {
        if (items.size() < 2) return false;
        var sorted = cmp == null ? original : items.stream().sorted(cmp).map(Item::node).toList();
        int first = 0;
        while (first < items.size() && items.get(first).node() == sorted.get(first)) first++;
        if (first == items.size()) return false;
        var children = Collections.list(parent.children());
        int j = 0;
        for (int i = 0; i < children.size() && j < items.size(); i++) {
            if (children.get(i) == items.get(j).node()) children.set(i, sorted.get(j++));
        }
        // Removing from the end avoids repeated shifts for large changelists.
        for (int i = children.size()-1; i >= 0; i--) parent.remove(i);
        for (var child : children) parent.add((MutableTreeNode)child);
        return true;
    }
}
