#!/bin/bash
set -eu
cd "$(dirname "$0")"
ide="${WEBSTORM_HOME:-$HOME/Applications/WebStorm.app/Contents}"
jdk="${JDK_HOME:-$ide/jbr/Contents/Home}"
cp="$ide/lib/*"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir -p "$out/classes" "$out/CommitExtensions/lib" dist
"$jdk/bin/javac" -proc:none -cp "$cp" -d "$out/classes" src/dev/batu/commit/*.java
jar="$out/CommitExtensions/lib/CommitExtensions.jar"
(cd "$out/classes" && zip -q -r "$jar" dev)
(cd resources && zip -q -r "$jar" META-INF)
"$jdk/bin/javac" -proc:none -cp "$jar:$cp" -d "$out/test" test/*.java
"$jdk/bin/java" -ea -Djava.awt.headless=true -Didea.home.path="$ide" -cp "$out/test:$jar:$cp" dev.batu.commit.TestGrouping
(cd "$out" && zip -q -r plugin.zip CommitExtensions)
mv "$out/plugin.zip" dist/CommitFileSorter-1.1.1.zip
