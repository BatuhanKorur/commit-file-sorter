package dev.batu.commit;

import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vcs.changes.ui.*;
import java.lang.reflect.Proxy;
import java.util.function.Supplier;
import javax.swing.tree.DefaultTreeModel;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;

public class TestGrouping {
    static StaticFilePath path(String name, boolean dir) {
        return path(() -> name, dir);
    }

    static StaticFilePath path(Supplier<String> name, boolean dir) {
        FilePath file = (FilePath) Proxy.newProxyInstance(FilePath.class.getClassLoader(),
                new Class<?>[]{FilePath.class}, (proxy, method, args) -> switch(method.getName()) {
                    case "getName" -> name.get().substring(name.get().lastIndexOf('/') + 1);
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "getPath", "toString" -> "/src/" + name.get();
                    case "isDirectory" -> dir;
                    case "isNonLocal" -> false;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        return new StaticFilePath(file);
    }

    public static void main(String[] args) throws Exception {
        var xml = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(TestGrouping.class.getResourceAsStream("/META-INF/plugin.xml"));
        var ep = (Element)xml.getElementsByTagName("changesGroupingPolicy").item(0);
        var action = (Element)xml.getElementsByTagName("action").item(0);
        assert Class.forName(action.getAttribute("class")) == ExtensionToggle.class;
        assert ep.getAttribute("key").equals(new ExtensionToggle().getGroupingKey());
        var factory = (ChangesGroupingPolicyFactory) Class.forName(ep.getAttribute("implementationClass"))
                .getConstructor().newInstance();
        var root = ChangesBrowserNode.createRoot();
        var model = new DefaultTreeModel(root);
        var policy = factory.createGroupingPolicy(null, model);
        for (String name : new String[]{"[id].vue", "guide.md", "Header.vue", "setup.md", "index.ts",
                "notes.md", "package.json", "README.MD", "pnpm-lock.yaml", "Badge.vue"}) {
            var node = new ChangesBrowserStringNode(name);
            var group = policy.getParentNodeFor(path(name,false),node,root);
            model.insertNodeInto(node,group,group.getChildCount());
        }
        assert root.getChildCount() == 5;
        assert root.getChildAt(0).getChildCount() == 3;
        assert root.getChildAt(1).getChildCount() == 4;
        assert policy.getParentNodeFor(path("Test.VUE",false),root,root) == root.getChildAt(0);
        var other = ChangesBrowserNode.createRoot();
        assert policy.getParentNodeFor(path("Test.vue",false),other,other) != root.getChildAt(0);
        assert policy.getParentNodeFor(path("folder.md",true),root,root) == null;
        for (String name : new String[]{"Dockerfile", ".env", "file."})
            assert ExtensionFactory.Extension.of(name).label().equals("No extension");
        assert ExtensionFactory.Extension.of("types.d.ts").label().equals(".ts");
        assert !ExtensionToggle.isLocal(DataContext.EMPTY_CONTEXT);
        javax.swing.SwingUtilities.invokeAndWait(TestSort::run);
        TestRefresh.run();
        System.out.println("Passed descriptor, grouping, subtree isolation and extension tests.");
    }
}
