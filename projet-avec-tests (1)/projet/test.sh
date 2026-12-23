#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
BUILD_DIR="$(mktemp -d)"
trap 'rm -rf "$BUILD_DIR"' EXIT INT TERM
find src -name '*.java' -print > "$BUILD_DIR/sources.txt"
javac -encoding UTF-8 -d "$BUILD_DIR" @"$BUILD_DIR/sources.txt"
javac -encoding UTF-8 -cp "$BUILD_DIR" -d "$BUILD_DIR" test/SmokeTest.java
java -Dfile.encoding=UTF-8 -cp "$BUILD_DIR" SmokeTest
