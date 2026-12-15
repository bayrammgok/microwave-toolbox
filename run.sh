#!/usr/bin/env bash
set -eu
src=snap-engine/snap-core/src/main/java/org/esa/snap/core/dataop/resamp
mkdir -p classes
javac -d classes "$src"/*Resampling.java GlacierProbe.java Front.java
java -cp classes GlacierProbe > results.csv
java -cp classes Front > front.csv
