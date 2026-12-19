package dev.batu.commit;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.changes.ui.*;
import javax.swing.tree.DefaultTreeModel;
import java.util.Locale;

public final class ExtensionFactory extends ChangesGroupingPolicyFactory {
    @Override public ChangesGroupingPolicy createGroupingPolicy(Project project, DefaultTreeModel model) {
        return new Policy(model);
    }

    // Distinct key type because the IDE shares its cache across grouping policies.
    record Extension(String label) {
        static Extension of(String name) {
            int dot = name.lastIndexOf('.');
            return new Extension(dot <= 0 || dot == name.length() - 1
                    ? "No extension" : name.substring(dot).toLowerCase(Locale.ROOT));
        }
    }

    static final class Policy extends SimpleChangesGroupingPolicy<Extension> {
        Policy(DefaultTreeModel model) { super(model); }

        @Override protected Extension getGroupRootValueFor(StaticFilePath path, ChangesBrowserNode<?> node) {
            return path.isDirectory() ? null : Extension.of(path.getFilePath().getName());
        }

        @Override protected ChangesBrowserNode<?> createGroupRootNode(Extension key) {
            return new Group(key.label());
        }
    }

    static final class Group extends ChangesBrowserStringNode {
        Group(String label) {
            super(label);
            markAsHelperNode();
        }
        @Override public int compareUserObjects(String other) {
            return getUserObject().compareToIgnoreCase(other);
        }
        @Override public boolean shouldExpandByDefault() { return true; }
    }
}
