#!/usr/bin/env bash
set -e
rm -rf out hanabi.jar
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
jar cfm hanabi.jar META-INF/MANIFEST.MF -C out .
rm -f sources.txt
java -jar hanabi.jar
