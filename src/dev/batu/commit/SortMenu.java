package dev.batu.commit;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.project.*;
import com.intellij.openapi.vcs.changes.ui.ChangesListView;
import java.util.ArrayList;

public final class SortMenu extends ActionGroup implements DumbAware {
    @Override public ActionUpdateThread getActionUpdateThread() { return ActionUpdateThread.EDT; }

    @Override public void update(AnActionEvent e) {
        var view = e.getData(ChangesListView.DATA_KEY);
        var project = e.getProject();
        e.getPresentation().setEnabledAndVisible(view != null && project != null);
        if (view == null || project == null) return;
        var service = project.getService(SortService.class);
        if (service.order != SortOrder.DEFAULT) service.bind(view);
        e.getPresentation().setDescription("Sort Changes: " + service.order.label +
                (service.order == SortOrder.DEFAULT ? "" : service.descending ? " (Z–A)" : " (A–Z)"));
    }

    @Override public AnAction[] getChildren(AnActionEvent event) {
        var actions = new ArrayList<AnAction>();
        for (var mode : SortOrder.values()) actions.add(new Choice(mode));
        actions.add(Separator.getInstance());
        actions.add(new Choice(null));
        actions.add(Separator.getInstance());
        var grouping = new ExtensionToggle();
        grouping.getTemplatePresentation().setText("Group by File Extension");
        grouping.getTemplatePresentation().setDescription("Show collapsible extension groups within each changelist");
        actions.add(grouping);
        return actions.toArray(AnAction[]::new);
    }

    private static final class Choice extends DumbAwareToggleAction {
        private final SortOrder mode;
        Choice(SortOrder mode) {
            super(mode == null ? "Reverse Order (Z–A)" : mode.label);
            this.mode = mode;
            getTemplatePresentation().setDescription(mode == null
                    ? "Reverse the selected sort order while keeping filename ties alphabetical"
                    : switch (mode) {
                        case DEFAULT -> "Restore the original file order and clear the reverse setting";
                        case NAME -> "Sort by filename, using the path to break ties";
                        case EXTENSION -> "Sort by the last extension, then by filename";
                        case PATH -> "Sort by the full file path within each section";
                    });
        }
        @Override public ActionUpdateThread getActionUpdateThread() { return ActionUpdateThread.EDT; }
        @Override public void update(AnActionEvent e) {
            super.update(e);
            e.getPresentation().setEnabled(e.getProject() != null && e.getData(ChangesListView.DATA_KEY) != null
                    && (mode != null || e.getProject().getService(SortService.class).order != SortOrder.DEFAULT));
        }
        @Override public boolean isSelected(AnActionEvent e) {
            if (e.getProject() == null) return false;
            var s = e.getProject().getService(SortService.class);
            return mode == null ? s.descending : s.order == mode;
        }
        @Override public void setSelected(AnActionEvent e, boolean state) {
            var view = e.getData(ChangesListView.DATA_KEY);
            if (view == null || e.getProject() == null) return;
            var s = e.getProject().getService(SortService.class);
            s.choose(view, mode == null ? s.order : mode, mode == null ? state : s.descending);
        }
    }
}
