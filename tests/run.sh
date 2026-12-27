#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
python3 tests/make_android_stubs.py "$tmp/stubs"
python3 tests/extend_launcher_stubs.py "$tmp/stubs"
mkdir -p "$tmp/classes"
mapfile -t stubs < <(find "$tmp/stubs" -name '*.java')
mapfile -t sources < <(find src -name '*.java')
if command -v javac >/dev/null; then compiler=(javac); else compiler=(java com.sun.tools.javac.Main); fi
"${compiler[@]}" -source 8 -target 8 -d "$tmp/classes" "${stubs[@]}" "${sources[@]}" tests/CoreTest.java tests/EditorGestureTest.java tests/ConfigTest.java
java -cp "$tmp/classes" io.github.fncreborn.android.CoreTest
java -cp "$tmp/classes" io.github.fncreborn.android.EditorGestureTest
java -cp "$tmp/classes" dev.rexglue.app.udb.ConfigTest
g++ -std=c++17 -Wall -Wextra -Werror -pthread -Itests/bridge-stubs tests/bridge_test.cpp -o "$tmp/bridge"
"$tmp/bridge"

python3 tests/test_hooks.py
