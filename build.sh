#!/bin/bash
set -eu
cd "$(dirname "$0")"
ide="${WEBSTORM_HOME:-$HOME/Applications/WebStorm.app/Contents}"
jdk="${JDK_HOME:-$ide/jbr/Contents/Home}"
version=$(python3 check_package.py --version)
cp="$ide/lib/*"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir -p "$out/classes/META-INF" "$out/CommitExtensions/lib" dist
"$jdk/bin/javac" -proc:none -cp "$cp" -d "$out/classes" src/dev/batu/commit/*.java
jar="$out/CommitExtensions/lib/CommitExtensions.jar"
# Use a stable file order and timestamps without touching source files.
cp resources/META-INF/{plugin.xml,pluginIcon.svg,pluginIcon_dark.svg} "$out/classes/META-INF/"
(
    cd "$out/classes"
    export LC_ALL=C
    touch -t 200001010000 dev/batu/commit/*.class META-INF/*
    zip -q -X "$jar" dev/batu/commit/*.class META-INF/*
)
"$jdk/bin/javac" -proc:none -cp "$jar:$cp" -d "$out/test" test/*.java
# The IDE's Tree component uses Swing internals during UI initialization.
"$jdk/bin/java" -ea --add-opens java.desktop/javax.swing=ALL-UNNAMED \
    -Djava.awt.headless=true -Didea.home.path="$ide" -cp "$out/test:$jar:$cp" dev.batu.commit.TestGrouping
touch -t 200001010000 "$jar"
(cd "$out" && zip -q -X plugin.zip CommitExtensions/lib/CommitExtensions.jar)
mv "$out/plugin.zip" "dist/CommitFileSorter-$version.zip"
