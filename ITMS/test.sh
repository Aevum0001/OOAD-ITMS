#!/bin/sh
# Compile program + tests and run both test suites (no JUnit needed).
set -e
cd "$(dirname "$0")"
SOURCES="src/itms/*.java src/itms/entity/*.java src/itms/data/*.java src/itms/control/*.java src/itms/boundary/*.java"
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out $SOURCES test/itms/tests/*.java
java -cp out itms.tests.ModelSelfTests
echo
java -cp out itms.tests.FunctionalTests
