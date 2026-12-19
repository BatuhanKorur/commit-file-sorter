package dev.batu.commit;

import javax.swing.*;
import javax.swing.tree.*;
import com.intellij.openapi.vcs.changes.ui.*;
import com.intellij.ui.treeStructure.Tree;
import java.util.concurrent.atomic.AtomicReference;

final class TestRefresh {
    static void run() throws Exception {
        var tree = new AtomicReference<Tree>();
        var binding = new AtomicReference<Binding>();
        var order = new AtomicReference<>(SortOrder.EXTENSION);
        var first = ChangesBrowserNode.createRoot();
        var next = ChangesBrowserNode.createRoot();
        var original = new DefaultTreeModel(first);
        var replacement = new DefaultTreeModel(next);
        var a = new TestSort.FileNode("b.vue");
        var b = new TestSort.FileNode("c.md");
        var c = new TestSort.FileNode("a.ts");
        var d = new TestSort.FileNode("d.json");
        var filename = new AtomicReference<>("e.css");
        var inserted = new TestSort.FileNode(TestGrouping.path(filename::get, false).getFilePath());
        var status = new ChangesBrowserStringNode("Status");
        SwingUtilities.invokeAndWait(() -> {
            first.add(a); first.add(b);
            next.add(c); next.add(d);
            tree.set(new Tree(original));
            binding.set(new Binding(tree.get(), order::get, () -> false));
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(first,b,a);
            tree.get().setSelectionPath(new TreePath(a.getPath()));
            original.insertNodeInto(status, first, 1);
            original.insertNodeInto(inserted, first, 2);
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(first,inserted,status,b,a);
            assert tree.get().getSelectionPath().getLastPathComponent() == a;
            order.set(SortOrder.DEFAULT);
            binding.get().schedule();
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(first,a,status,inserted,b);
            order.set(SortOrder.EXTENSION);
            binding.get().schedule();
        });
        SwingUtilities.invokeAndWait(() -> {
            original.removeNodeFromParent(b);
            original.insertNodeInto(b, first, 0);
            tree.get().setModel(replacement);
            assert original.getTreeModelListeners().length == 0;
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(next,d,c);
            replacement.removeNodeFromParent(c);
            replacement.insertNodeInto(inserted, next, 1);
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(next,inserted,d);
            filename.set("e.yaml");
            replacement.nodeChanged(inserted);
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(next,d,inserted);
            next.insert(c, 0);
            replacement.reload();
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(next,d,c,inserted);
            binding.get().schedule();
            int listeners = replacement.getTreeModelListeners().length;
            binding.get().close();
            assert replacement.getTreeModelListeners().length == listeners - 1;
            TestSort.expect(next,c,d,inserted);
            replacement.insertNodeInto(b, next, 0);
        });
        SwingUtilities.invokeAndWait(() -> TestSort.expect(next,b,c,d,inserted));
        System.out.println("Passed in-place updates, model replacement, cleanup and cancellation tests.");
    }
}
