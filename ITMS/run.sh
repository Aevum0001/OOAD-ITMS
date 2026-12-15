#!/bin/sh
# Start ITMS with the sample data in ./data (build first with ./build.sh).
cd "$(dirname "$0")"
java -cp out itms.Main data
