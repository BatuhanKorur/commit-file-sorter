# Project context

## Why this exists

A mixed WebStorm changelist can scatter Markdown, Vue and TypeScript files across an alphabetical list. The goal is to review one type at a time without maintaining extra changelists. The original version added extension groups. The current version also lets users keep a flat list and sort it directly.

## Current baseline

The 1.1.1 preview targets the 263.* platform branch. Local development used WebStorm 2026.3 build WS-263.8311.213 and its bundled Java 25 runtime. The platform and VCS dependencies may allow installation on other IDEs. Compatibility beyond this local target is unverified.

The public vendor is Batuhan Korur. The descriptor and README include the approved support email. The intended repository name is `commit-file-sorter`. Once a public repository exists, use its verified URL for the project page and issue tracker, and the maintainer's public profile for the vendor website. No license has been selected. MIT was suggested only. No Marketplace publication is recorded.

## Architecture and decisions

| Component | Responsibility |
| --- | --- |
| `resources/META-INF/plugin.xml` | Plugin ID, version, build range, VCS dependency, project service, extension policy, toolbar and grouping action registration |
| `ExtensionToggle` and `ExtensionFactory` | Native grouping key `batu.fileExtension`. A dedicated record keeps cache keys distinct from other grouping policies. |
| `SortMenu` | Popup after View Options in `ChangesViewToolbar.Shared`. Requires `ChangesListView.DATA_KEY`. |
| `SortService` | Project preferences `dev.batu.commit.sort` and `dev.batu.commit.sort.reverse`. Weak references avoid retaining closed views. |
| `Binding` | Watches Swing model replacement. Defers and coalesces updates so the IDE can restore state first. |
| `SortOrder` | Extracts paths from changes, file paths and virtual files. Uses the after revision for moves and before revision for deletions. |
| `TreeSort` | Reorders sortable sibling slots, snapshots original positions per model and restores selected and expanded paths after reload. |

The grouping extension point supports native sections. Flat sorting uses the existing Swing tree because the inspected platform builder owns its comparator. This is the most version-sensitive part of the plugin. Check the installed IDE classes and test a real refresh before widening compatibility.

Extensions use the last suffix, case-insensitively. A bare dotfile or trailing dot belongs in No extension. Reverse changes the primary comparison only. Ties use ascending filename and path. IDE Default clears reverse and restores original positions. Grouping remains independent.

## Verification and next session

- `TestGrouping` is the headless entry point. It exercises descriptor wiring, group caching and extension rules, then calls `TestSort` and `TestRefresh` for menu descriptions, direction, selection, collapse, model replacement and disposal.
- Local build, headless tests and package inspection passed on the baseline. The verifier CLI could not be downloaded in the original environment. No live 1.1.1 UI test, performance benchmark or Marketplace approval is recorded.
- Next, install the built ZIP in a test IDE. Confirm the dropdown appears alongside View Options. Select a partial commit and verify the same files remain included after sorting, refreshing and resetting. Check that grouping still works independently. Follow the full release checklist before submission.
- Check large changelists for EDT latency, in-place model changes that do not replace the model, and the effect of the shared grouping action on other VCS views. The separate staging UI and remote development are untested.
- Keep the source repository authoritative. The ZIP under dist is a derived artifact. The illustrated social card is not an IDE screenshot.
