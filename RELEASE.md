# Release checklist

Built against WS-263.8311.213. Keep compatibility at 263.* until tested on later builds. The platform and VCS dependencies may also allow installation on other IntelliJ IDEs. Verify targeted products before advertising compatibility.

## Before uploading

- Run ./build.sh and inspect the ZIP. Only the plugin JAR belongs under CommitExtensions/lib.
- Obtain the CLI from https://github.com/JetBrains/intellij-plugin-verifier and set VERIFIER_JAR to its absolute path. Run ./verify.sh with any additional IDE home directories as arguments. Review binary compatibility, internal API usage, deprecated APIs and descriptor warnings. This check has not been run here.
- Install over 1.0.0 or 1.1.0 in a test IDE. Test the toolbar beside View Options, light and dark themes, a narrow tool window, and both directions in all modes.
- Use a disposable Git project with multiple changelists, similar filenames, an untracked file, a rename and a deletion. Check a subset of files, select a diff and collapse a group. Switch orders, edit a file, refresh and confirm inclusion and diff selection. Confirm a test commit includes only the selected files.
- Check combinations of Directory, Repository and File Extension. Restart the IDE and confirm the setting returns. Open another project and verify independent defaults. Confirm IDE Default and disable/uninstall restore the original view. Check IDE logs for exceptions.
- Add a working vendor website to the Marketplace profile. Confirm the unique listing name, license/EULA, target IDEs and distribution terms. Capture screenshots using a demo repository without personal paths. No license has been selected and no publication has been performed.
- Review https://plugins.jetbrains.com/docs/marketplace/jetbrains-marketplace-approval-guidelines.html and https://plugins.jetbrains.com/docs/marketplace/uploading-a-new-plugin.html before submission.

## Listing draft

Commit File Sorter brings filename, extension and path sorting to the Commit toolbar. Review Vue components together, scan Markdown updates or reverse the order to reach the end of a long list. Keep the list flat or add collapsible extension groups. Each project remembers its own sorting preference.

## Package checks

Run python3 check_package.py after ./build.sh. The check opens the actual ZIP and JAR, validates the plugin ID, version, vendor, SVG files and declared classes, and prints a SHA-256 digest. This complements the JetBrains Plugin Verifier step. The website is intentionally omitted in this preview. Verify the public vendor profile before submitting.

See marketplace/LISTING.md for ready-to-use copy and marketplace/SHARING.md for a preview announcement.
