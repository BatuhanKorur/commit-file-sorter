#!/bin/bash
set -eu
cd "$(dirname "$0")"
ide="${WEBSTORM_HOME:-$HOME/Applications/WebStorm.app/Contents}"
jdk="${JDK_HOME:-$ide/jbr/Contents/Home}"
: "${VERIFIER_JAR:?Set VERIFIER_JAR to the absolute path of JetBrains Plugin Verifier CLI all-in-one JAR}"
test -r "$VERIFIER_JAR" || { echo "Cannot read $VERIFIER_JAR" >&2; exit 1; }
./build.sh
"$jdk/bin/java" -jar "$VERIFIER_JAR" check-plugin "$PWD/dist/CommitFileSorter-1.1.1.zip" "$ide" "$@"
