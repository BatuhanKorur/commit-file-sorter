# Commit File Sorter

![Commit File Sorter illustration](marketplace/CommitFileSorter.png)

Sort your WebStorm Commit list by extension, filename or path. Keep a flat list or collapse related files into groups.

**1.1.2 preview** · WebStorm 2026.3 · Local Changes view

This preview is available as a local build. Marketplace publication is pending. The plugin ID `dev.batu.commit.extensions` is unchanged from Commit File Extensions 1.0.0.

## Install

Build the ZIP using the instructions below or use a preview ZIP from the maintainer. Open Settings → Plugins → gear → Install Plugin from Disk… and select CommitFileSorter-1.1.2.zip without unpacking it. Restart if requested. The same plugin ID lets WebStorm recognize upgrades from 1.0.0 and 1.1.x. To roll back, uninstall the new build and install the original ZIP.

## Review changes

Open Commit and use Sort Changes next to the eye icon. Choose File Name, File Extension or File Path. The initial direction is A–Z. Reverse Order changes the primary key to Z–A. For ties, filenames then paths are ascending. IDE Default restores the order supplied by the IDE and resets the direction. Preferences are local to the project.

Group by File Extension is independent. Turn it on for collapsible sections or off for a flat list. To compare across all folders, turn off Directory in View Options → Group By as well. Sorts stay within each existing section. The File Extension option under Group By is available only in the local Changes view.

After sorting or resetting, you can continue a Shift selection from the same file. Folders expanded inside a collapsed group keep their state when you reopen the group.

The last suffix wins, so types.d.ts goes under .ts. Case is ignored. Dockerfile, .env and trailing-dot names use No extension. For renames the destination wins. Deletions use the old path.

When WebStorm adds, removes or renames a file, the list stays sorted. IDE Default restores the relative order of the remaining files and keeps new files in their insertion slots. A full refresh starts from the new order supplied by WebStorm.

The plugin reorders existing Swing nodes. It does not invoke Git, read file contents, send telemetry or store filenames. Unversioned groups that WebStorm summarizes without children cannot be sorted until the files appear as nodes. Remote development and the separate Git staging interface are untested.

## Build

On macOS, install WebStorm 2026.3, Bash, zip and Python 3. From the repository root run

```sh
./build.sh
python3 check_package.py
```

The installable preview is `dist/CommitFileSorter-1.1.2.zip`.

The default WEBSTORM_HOME is ~/Applications/WebStorm.app/Contents. Override that environment variable for a different installation. JDK_HOME can select a Java 25 JDK instead of the bundled runtime. The script compiles against the installed platform, runs headless tests against the built JAR and writes the installable archive into dist/. No Gradle download is required. See the [release checklist](RELEASE.md) to run JetBrains Plugin Verifier locally.

For a system-wide install, set `export WEBSTORM_HOME=/Applications/WebStorm.app/Contents` before building.

## Project documentation

- [Architecture and current status](docs/CONTEXT.md)
- [Changes by version](CHANGELOG.md)
- [Release checklist](RELEASE.md)
- [Development instructions](AGENTS.md)

## Support

Built by [Batuhan Korur](https://github.com/BatuhanKorur). For help, email [bkorur95@gmail.com](mailto:bkorur95@gmail.com). Include your IDE build and the steps that reproduce the issue.
