#!/bin/bash
set -eu
cd "$(dirname "$0")"
ide="${WEBSTORM_HOME:-$HOME/Applications/WebStorm.app/Contents}"
jdk="${JDK_HOME:-$ide/jbr/Contents/Home}"
: "${VERIFIER_JAR:?Set VERIFIER_JAR to the absolute path of JetBrains Plugin Verifier CLI all-in-one JAR}"
test -r "$VERIFIER_JAR" || { echo "Cannot read $VERIFIER_JAR" >&2; exit 1; }
./build.sh
python3 check_package.py
version=$(python3 check_package.py --version)
mkdir -p build
reports=$(mktemp -d "$PWD/build/verification.XXXXXXXX")
"$jdk/bin/java" -Dplugin.verifier.home.dir="$PWD/build/verifier" -jar "$VERIFIER_JAR" check-plugin \
    "$PWD/dist/CommitFileSorter-$version.zip" "$ide" "$@" -offline -verification-reports-dir "$reports"

# The CLI can exit successfully after reporting incompatibilities.
verdicts=("$reports"/*/plugins/dev.batu.commit.extensions/"$version"/verification-verdict.txt)
if [ "${#verdicts[@]}" -ne "$(($# + 1))" ]; then
    echo "Expected one verifier verdict per IDE. Check $reports" >&2
    exit 1
fi
for verdict in "${verdicts[@]}"; do
    if [ ! -f "$verdict" ] || [ "$(cat "$verdict")" != Compatible ]; then
        echo "Missing or non-compatible verdict. Check $reports" >&2
        exit 1
    fi
done
