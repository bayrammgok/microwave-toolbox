#!/usr/bin/env bash
set -eu
source <(head -4 bounds.sh)
javac -proc:none -cp "$cp" -d runner Real.java
java -XX:ActiveProcessorCount=4 -Xmx4g -Djava.awt.headless=true -cp "${2:-runner}:runner:$cp" Real "$1"
