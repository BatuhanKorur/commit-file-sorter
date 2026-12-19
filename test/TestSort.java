package dev.batu.commit;

import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vcs.changes.ui.*;
import javax.swing.*;
import javax.swing.tree.*;
import java.util.*;

final class TestSort {
    static final class FileNode extends ChangesBrowserNode<FilePath> {
        FileNode(String name) { super(TestGrouping.path(name, false).getFilePath()); }
        @Override public String toString() { return getUserObject().getName(); }
    }
    static void expect(ChangesBrowserNode<?> parent, Object... expected) {
        assert Collections.list(parent.children()).equals(Arrays.asList(expected))
                : Collections.list(parent.children()) + " expected " + Arrays.toString(expected);
    }
    static void run() {
        var menu = new SortMenu();
        var entries = menu.getChildren(null);
        assert entries.length == 8;
        for (int index : new int[]{0,1,2,3,5,7}) {
            String help = entries[index].getTemplatePresentation().getDescription();
            assert help != null && !help.isBlank();
        }
        assert entries[7].getTemplatePresentation().getText().equals("Group by File Extension");
        var root = ChangesBrowserNode.createRoot();
        var list = new ChangesBrowserStringNode("Changes");
        var other = new ChangesBrowserStringNode("Unversioned Files");
        root.add(list); root.add(other);
        var vue = new FileNode("a/Z.vue");
        var md = new FileNode("c/A.MD");
        var ts = new FileNode("b/C.ts");
        var md2 = new FileNode("b/A.md");
        var fixed = new ChangesBrowserStringNode("Status");
        list.add(ts); list.add(fixed); list.add(vue); list.add(md); list.add(md2);
        var x = new FileNode("x.ts"); var y = new FileNode("y.md");
        other.add(x); other.add(y);
        var tree = new JTree(new DefaultTreeModel(root));
        var selected = new TreePath(vue.getPath());
        var second = new TreePath(md.getPath());
        tree.expandPath(new TreePath(list.getPath()));
        tree.setSelectionPaths(new TreePath[]{selected,second});
        var sort = new TreeSort();
        sort.apply(tree,SortOrder.EXTENSION,false);
        expect(list,md2,fixed,md,ts,vue);
        expect(other,y,x);
        assert tree.isPathSelected(selected) && tree.isPathSelected(second);
        assert !tree.isExpanded(new TreePath(other.getPath()));
        sort.apply(tree,SortOrder.EXTENSION,true);
        expect(list,vue,fixed,ts,md2,md);
        sort.apply(tree,SortOrder.PATH,false);
        expect(list,vue,fixed,md2,ts,md);
        sort.apply(tree,SortOrder.PATH,true);
        expect(list,md,fixed,ts,md2,vue);
        sort.apply(tree,SortOrder.NAME,false);
        expect(list,md2,fixed,md,ts,vue);
        sort.apply(tree,SortOrder.NAME,true);
        expect(list,vue,fixed,ts,md2,md);
        sort.apply(tree,SortOrder.DEFAULT,false);
        expect(list,ts,fixed,vue,md,md2);
        expect(root,list,other);
        expect(other,x,y);
        var group1 = new ExtensionFactory.Group(".md");
        var group2 = new ExtensionFactory.Group(".vue");
        root.add(group1); root.add(group2);
        group1.add(md); group1.add(md2);
        group2.add(vue);
        tree.setModel(new DefaultTreeModel(root));
        sort = new TreeSort();
        sort.apply(tree,SortOrder.EXTENSION,true);
        expect(root,list,other,group2,group1);
        expect(group1,md2,md);
        sort.apply(tree,SortOrder.DEFAULT,false);
        expect(root,list,other,group1,group2);
        expect(group1,md,md2);
        System.out.println("Passed menu, ascending/descending, duplicate paths, selection, collapse, group and reset tests.");
    }
}
