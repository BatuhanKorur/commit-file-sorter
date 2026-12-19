# Release checklist

The 1.1.2 preview targets WebStorm 2026.3 (263.*). See [project context](docs/CONTEXT.md) for tests actually completed. Repeat these checks on the final artifact after any source or descriptor change.

## Build and verify

From the repository root, with the [build prerequisites](README.md#build) installed, run

```sh
./build.sh
python3 check_package.py
```

The descriptor supplies the version. The check prints the SHA-256 of the installable ZIP and checks the nested JAR, vendor contact, build range, logos and declared classes. Keep ZIPs under ignored `dist/`.

To run the [JetBrains Plugin Verifier](https://github.com/JetBrains/intellij-plugin-verifier) used for this preview on macOS, run

```sh
mkdir -p build
export VERIFIER_JAR="$PWD/build/verifier-cli-1.411-all.jar"
curl -fsSL --retry 3 -o "$VERIFIER_JAR" https://repo.maven.apache.org/maven2/org/jetbrains/intellij/plugins/verifier-cli/1.411/verifier-cli-1.411-all.jar
echo "d6cc1c1f17761bb5efff187f98b63fb792c7ef2a2fb9202bb5dbea05ebc02bfa  $VERIFIER_JAR" | shasum -a 256 -c - && ./verify.sh
```

`verify.sh` rebuilds, runs the tests and package checks, then verifies offline against the installed IDE. Supply additional IDE homes as arguments for distinct builds. Each build must report `Compatible`. Read the fresh reports under `build/verification.*/` for warnings about dependencies, internal or deprecated APIs, and descriptor issues. The platform and VCS dependencies may permit installation on other IDEs. Verify each product before advertising it.

## Test in a disposable IDE profile

- [ ] Install the ZIP from disk, then separately test an upgrade from a previous version. Find Sort Changes beside View Options in both themes and a narrow window.
- [ ] Use a disposable Git project with multiple changelists, duplicate filenames, untracked files, a rename and a deletion. Check two files, select a third for diff preview and collapse a group.
- [ ] Try both directions for each mode. Edit a file and refresh. Check the same files remain included, the diff stays selected and collapsed groups stay closed.
- [ ] Select b.ts through c.ts in a.ts–d.ts, reverse the filename sort and press Shift+Up. Expect b.ts, c.ts and d.ts. With recursive collapse off, close a parent, sort, reopen it and check expanded subfolders. Confirm File Extension is available in local Changes and absent from directory Local History.
- [ ] Combine Directory, Repository and File Extension. Restart and verify the saved preference. Open a second project to check independent defaults.
- [ ] Confirm a local test commit contains only the included files. Check reset, disable and uninstall, then review the IDE log.

## Prepare GitHub

- [ ] Confirm the maintainer's license decision and review tracked files for private data. Keep signing keys, local settings, verifier reports and generated archives out of Git.
- [ ] With maintainer authorization, create or use the public `commit-file-sorter` repository. Verify its public page and Issues link before adding them to the README, descriptor and listing. Rebuild after changing metadata.
- [ ] Check the [verification workflow](.github/workflows/verify.yml) on GitHub. It uses WebStorm 2026.3.2 on Linux and publishes nothing.
- [ ] For an authorized release, match the tag to the descriptor version, use [changelog](CHANGELOG.md) notes and attach the exact verified ZIP with its SHA-256. Check that the downloaded asset matches.

## Prepare JetBrains Marketplace

- [ ] Review the [approval guidelines](https://plugins.jetbrains.com/docs/marketplace/jetbrains-marketplace-approval-guidelines.html) and [upload instructions](https://plugins.jetbrains.com/docs/marketplace/uploading-a-new-plugin.html). Recheck name availability and select relevant tags.
- [ ] Confirm the vendor profile, [website](https://github.com/BatuhanKorur) and support email. The maintainer must choose the license/EULA, distribution terms and channel, and accept the Marketplace Developer Agreement. Include the public source link for an open-source license.
- [ ] Review the [listing draft](marketplace/LISTING.md), description and change notes. Capture the menu, flat list and groups in the demo project without personal paths. The [social illustration](marketplace/SHARING.md) is separate.
- [ ] Upload only with maintainer authorization. Record submission and approval separately. Verify the public page, version and install before marking a release published.
