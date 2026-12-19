# Project context

## Why this exists

A mixed WebStorm changelist can scatter Markdown, Vue and TypeScript files across an alphabetical list. The goal is to review one type at a time without maintaining extra changelists. The original version added extension groups. The current version also lets users keep a flat list and sort it directly.

## Current baseline

The 1.1.2 preview targets the 263.* platform branch. Local development used WebStorm 2026.3.1 build WS-263.8311.213 and its bundled Java 25 runtime. The platform and VCS dependencies may allow installation on other IDEs. Compatibility beyond this local target is unverified.

The public vendor is Batuhan Korur. The descriptor and README include the approved support email. The intended repository name is `commit-file-sorter`. The vendor website points to [Batuhan Korur](https://github.com/BatuhanKorur), verified against the connected GitHub account and public profile on 2026-12-19. No remote was configured. Add project and issue URLs once a public repository is verified. A Marketplace search found no exact name match on that date. Recheck during submission. No license or EULA has been selected and no publication is recorded.

## Architecture and decisions

| Component | Responsibility |
| --- | --- |
| `resources/META-INF/plugin.xml` | Plugin ID, version, build range, VCS dependency, project service, extension policy, toolbar and grouping action registration |
| `ExtensionToggle` and `ExtensionFactory` | Native grouping key `batu.fileExtension`. Both menu entries require `ChangesListView.DATA_KEY` because other views share Group By. A dedicated record keeps cache keys distinct from other grouping policies. |
| `SortMenu` | Popup after View Options in `ChangesViewToolbar.Shared`. Requires `ChangesListView.DATA_KEY`. |
| `SortService` | Project preferences `dev.batu.commit.sort` and `dev.batu.commit.sort.reverse`. Weak references avoid retaining closed views. |
| `Binding` | Listens for model replacement and in-place changes. Coalesces updates on the EDT and ignores its own reload. Detaches from the old model on replacement or disposal. |
| `SortOrder` | Extracts paths from changes, file paths and virtual files. Uses the after revision for moves and before revision for deletions. |
| `TreeSort` | Reorders sortable sibling slots, tracks original file and group order separately per parent and restores selected and expanded paths after reload. |

The grouping extension point supports native sections. Flat sorting uses the existing Swing tree because the inspected platform builder owns its comparator. This is the most version-sensitive part of the plugin. Check the installed IDE classes and test a real refresh before widening compatibility.

Extensions use the last suffix, case-insensitively. A bare dotfile or trailing dot belongs in No extension. Reverse changes the primary comparison only. Ties use ascending filename and path. IDE Default clears reverse and restores original positions. Grouping remains independent.

## Refresh behavior in 1.1.2

An insertion into the same tree model left a CSS file below a Markdown file in the 1.1.1 regression test. A property listener alone only caught model replacement. The new tree model listener handles inserts, removals, changes and structure events. On reset, the snapshot fills surviving slots in their original relative order, keeping new siblings in the slots where the IDE inserted them. Removed nodes disappear from the next snapshot. Replacing the entire model starts a fresh snapshot.

## Selection and expansion in 1.1.2

Reloading the model reset the starting point of a Shift selection and forgot expanded descendants below closed folders. TreeSort now restores both selection endpoints. It uses the IDE tree's expanded paths, including hidden branches, and closes previously collapsed ancestors again after restoring those paths. The build opens Swing to the headless test process so the tests can instantiate the IDE tree.

## Verification on 2026-12-19

- The local build and offline package checks passed. The updated ZIP has SHA-256 `a071aa31a1a314c7c93f7a5c249bf7a32cecb8ed5170618a4afda3637fea0218`. The descriptor supplies the version to both scripts. An extra JAR resource was rejected in a temporary negative test.
- Shift extension and hidden expansion tests failed before their respective fixes and passed afterwards. The single local root commit was amended to replace project-specific example names in one test line. A scan of reachable Git history found no remaining matches. No push was performed.
- `TestGrouping` runs the descriptor, grouping and extension tests plus `TestSort` and `TestRefresh`. The latter covers insertion, removal, changing the filename on the same node, reload, selection, reset, model replacement, listener cleanup and queued cancellation.
- JetBrains Plugin Verifier 1.411 returned `Compatible` offline for WS-263.8311.213. It warned about missing layout entries in the installed IDE. No plugin compatibility errors were reported. The GitHub workflow pins WebStorm 2026.3.2 and the verifier by checksum. YAML and shell syntax were checked locally. The hosted job has not run. A local test with a simulated zero-exit CLI and an incompatible verdict correctly failed the script.
- A temporary test plugin in an isolated WebStorm profile exercised both grouping entries. They were enabled for local Changes, hidden and inert in a simulated non-local context with grouping support. Extension sorting, reverse and reset passed on three synthetic changes. The saved extension order was restored after an IDE restart.
- In the disposable Git project's visible Commit tree, the toolbar button was showing and grouping was available. After reversing the sort, the included set, selection and diff input were unchanged. Show Diff opened a visible DiffRequestProcessorEditor. These were programmatic checks inside WebStorm. Diff contents, the actual Local History menu and a partial commit still need manual verification.
- A temporary headless Swing timing test alternated extension direction in a flat tree. Median EDT time over 11 warmed runs was 1.9 ms for 1,000 nodes and 8.5 ms for 10,000. The test excluded real IDE painting and file status work.

## Next session

- Complete the [release checklist](../RELEASE.md) in a disposable profile, including both themes, diff contents, an actual partial test commit, grouping across changelists, upgrade and uninstall. Capture real screenshots without private paths. The social card is an illustration.
- Check shared grouping in other VCS views and interactive performance on large changelists. Remote development and the separate staging UI remain untested.
- Keep the source repository authoritative. The ZIP under `dist/` is a derived artifact. Only publish or create remote resources with the maintainer's instruction.
