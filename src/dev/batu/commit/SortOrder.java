package dev.batu.commit;

import com.intellij.openapi.vcs.FilePath;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.changes.ui.ChangesBrowserNode;
import com.intellij.openapi.vfs.VirtualFile;
import java.util.Comparator;

enum SortOrder {
    DEFAULT("IDE Default"), NAME("File Name"), EXTENSION("File Extension"), PATH("File Path");
    final String label;
    SortOrder(String label) { this.label = label; }

    record Item(ChangesBrowserNode<?> node, String name, String path, String extension) {
        static Item from(ChangesBrowserNode<?> node) {
            if (node instanceof ExtensionFactory.Group group) {
                String key = group.getUserObject();
                return new Item(node, key, key, key);
            }
            if (!node.isLeaf()) return null;
            Object value = node.getUserObject();
            if (value instanceof Change change) {
                var rev = change.getAfterRevision();
                if (rev == null) rev = change.getBeforeRevision();
                if (rev == null) return null;
                value = rev.getFile();
            }
            if (value instanceof FilePath file && !file.isDirectory())
                return file(node, file.getName(), file.getPath());
            if (value instanceof VirtualFile file && !file.isDirectory())
                return file(node, file.getName(), file.getPath());
            return null;
        }
        private static Item file(ChangesBrowserNode<?> node, String name, String path) {
            return new Item(node, name, path, ExtensionFactory.Extension.of(name).label());
        }
    }

    Comparator<Item> comparator(boolean descending) {
        var ci = String.CASE_INSENSITIVE_ORDER;
        Comparator<Item> name = Comparator.comparing(Item::name, ci);
        Comparator<Item> primary = switch (this) {
            case EXTENSION -> Comparator.comparing(Item::extension, ci);
            case PATH -> Comparator.comparing(Item::path, ci);
            case NAME -> name;
            default -> throw new IllegalStateException("Native order uses the original positions");
        };
        // Keep filename tie-breaks ascending even when extensions run Z to A.
        return (descending ? primary.reversed() : primary)
                .thenComparing(name).thenComparing(Item::path, ci).thenComparing(Item::path);
    }
}
