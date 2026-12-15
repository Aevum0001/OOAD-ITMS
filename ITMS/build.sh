#!/bin/sh
# Compile ITMS (Linux / macOS / WSL). Run from anywhere: ./build.sh
# If you add a new package folder under src/itms, add it to SOURCES below and in build.bat.
set -e
cd "$(dirname "$0")"
SOURCES="src/itms/*.java src/itms/entity/*.java src/itms/data/*.java src/itms/control/*.java src/itms/boundary/*.java"
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out $SOURCES
echo "Build OK. Start the program with: ./run.sh"
