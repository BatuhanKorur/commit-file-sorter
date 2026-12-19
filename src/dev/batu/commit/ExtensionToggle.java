package dev.batu.commit;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.vcs.changes.actions.SetChangesGroupingAction;
import com.intellij.openapi.vcs.changes.ui.ChangesListView;

public final class ExtensionToggle extends SetChangesGroupingAction {
    @Override public String getGroupingKey() { return "batu.fileExtension"; }

    // ChangesView.GroupBy is also used by other trees, including Local History.
    static boolean isLocal(DataContext context) {
        return ChangesListView.DATA_KEY.getData(context) != null;
    }

    @Override public void update(AnActionEvent event) {
        if (isLocal(event.getDataContext())) super.update(event);
        else event.getPresentation().setEnabledAndVisible(false);
    }

    @Override public boolean isSelected(AnActionEvent event) {
        return isLocal(event.getDataContext()) && super.isSelected(event);
    }

    @Override public void setSelected(AnActionEvent event, boolean selected) {
        if (isLocal(event.getDataContext())) super.setSelected(event, selected);
    }
}
