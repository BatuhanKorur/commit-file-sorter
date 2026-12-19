package dev.batu.commit;

import javax.swing.*;
import javax.swing.tree.*;
import com.intellij.openapi.vcs.changes.ui.*;
import java.util.concurrent.atomic.AtomicReference;

final class TestRefresh {
    static void run() throws Exception {
        var tree = new AtomicReference<JTree>();
        var binding = new AtomicReference<Binding>();
        var first = ChangesBrowserNode.createRoot();
        var next = ChangesBrowserNode.createRoot();
        var a = new TestSort.FileNode("b.vue");
        var b = new TestSort.FileNode("c.md");
        var c = new TestSort.FileNode("a.ts");
        var d = new TestSort.FileNode("d.json");
        SwingUtilities.invokeAndWait(() -> {
            first.add(a); first.add(b);
            next.add(c); next.add(d);
            tree.set(new JTree(new DefaultTreeModel(first)));
            binding.set(new Binding(tree.get(), () -> SortOrder.EXTENSION, () -> false));
            binding.get().schedule();
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(first,b,a);
            tree.get().setModel(new DefaultTreeModel(next));
        });
        SwingUtilities.invokeAndWait(() -> {
            TestSort.expect(next,d,c);
            binding.get().schedule();
            binding.get().close();
        });
        SwingUtilities.invokeAndWait(() -> TestSort.expect(next,c,d));
        System.out.println("Passed model refresh, cleanup and pending update cancellation tests.");
    }
}
