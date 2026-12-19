# Commit File Sorter

**By Batuhan Korur** · [Support](mailto:bkorur95@gmail.com)

Sort changed files by extension, name, or path in the Commit tool window. Review Markdown files together, find Vue components across folders, or compare files with the same name.

## How it works

Open **Sort Changes** beside View Options on the Commit toolbar.

- **File Extension** puts related files next to each other. For a flat list across folders, turn off Directory and extension grouping.
- **Group by File Extension** adds collapsible sections like .md, .ts, and .vue.
- **File Name** sorts alphabetically. **File Path** sorts by location.
- **Reverse Order** switches to Z–A. **IDE Default** restores the original order.

The plugin remembers your sort preference for each project and keeps changelists separate. Designed for the local Changes view in WebStorm 2026.3.

## Privacy

Sorting happens locally. The plugin uses file paths from the IDE's change list and stores the sort choice and direction in project preferences. It does not read file contents, send telemetry, stage files, or run Git commands.

## What's new in 1.1.1

New light and dark logos, clearer menu descriptions, and updated help for switching between a flat list and collapsible groups.

## Support

Email bkorur95@gmail.com with your IDE build, plugin version, active grouping options, and steps to reproduce the issue. Remove private paths and repository details from screenshots.
