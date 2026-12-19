package dev.batu.commit;

import com.intellij.openapi.vcs.changes.actions.SetChangesGroupingAction;

public final class ExtensionToggle extends SetChangesGroupingAction {
    @Override public String getGroupingKey() { return "batu.fileExtension"; }
}
