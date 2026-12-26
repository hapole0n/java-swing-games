#!/bin/bash
# A folder with the program and its own small Java, so nobody has to install anything: tools/package.sh
# Works on Linux, macOS and Windows (Git Bash), always for the system on which it runs. Result: target/package/
set -euo pipefail
cd "$(dirname "$0")/.."
[ -f target/desktop-games.jar ] || mvn -B -q package
rm -rf target/package target/package-in
mkdir -p target/package-in
cp target/desktop-games.jar target/package-in/
jpackage --type app-image --name desktop-games --app-version 1.1.0 --description "Five small programs on one desktop" \
  --input target/package-in --main-jar desktop-games.jar --main-class pl.cebularz.games.App \
  --add-modules java.desktop --jlink-options "--strip-debug --no-header-files --no-man-pages" --dest target/package
du -sh target/package/*
