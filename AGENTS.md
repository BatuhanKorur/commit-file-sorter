# Working on Commit File Sorter

Start with [project context](docs/CONTEXT.md), [README](README.md) and the latest [changelog](CHANGELOG.md). Inspect the working tree and recent commits before editing. For a release, read [RELEASE.md](RELEASE.md). Keep this file about durable working conventions and put changing status in the context document.

## Product boundaries

- Keep sorting and grouping independent. A flat extension sort and collapsible extension groups are both first-class workflows.
- Operate on the local Changes view. Preserve changelists, directory boundaries, node identity, inclusion state, selection and expansion. Never change the index, commit files, or read file contents as a side effect of sorting.
- Keep plugin ID `dev.batu.commit.extensions` stable across renames. Preserve the existing action IDs, grouping key and preference keys so upgrades retain settings.
- Keep user-facing strings in English. Use the IDE toolbar icon. The two custom 40×40 SVG logos belong in the plugin manager.
- Keep the plugin local. Do not introduce telemetry or save file paths in preferences.

## Implementation and validation

- Java 25 sources live in `src/dev/batu/commit/`. Use the bundled WebStorm SDK and the repository scripts. The current build compiles top-level Java files in that package and in `test/`.
- Keep Swing mutations on the event dispatch thread. Rebind after model replacement and detach listeners on disposal. Avoid blocking I/O in action updates.
- Run `./build.sh` then `python3 check_package.py` from the repository root. Add a regression case for changed behavior. Tests use Java assertions enabled by the build script.
- Smoke-test toolbar, inclusion, diffs and persistence in a disposable project after UI changes. Record what actually ran. Headless tests do not prove live IDE behavior.
- Keep generated ZIPs in ignored `dist/`. Never commit tokens, signing keys, local IDE settings, private screenshots or user-specific absolute paths.

## Keep the handoff current

When behavior or release status changes, update `docs/CONTEXT.md` with the decision, reason, evidence and next step. Add user-visible changes to `CHANGELOG.md`. Keep the README, plugin descriptor and listing consistent. Version changes also affect `build.sh` and `verify.sh`. Never mark a release published without verification. Do not choose a license, publish, push or create remote resources without the maintainer's instruction.
