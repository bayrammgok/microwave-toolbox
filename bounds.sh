#!/usr/bin/env bash
set -eu
xml=$(find microwave-toolbox/sar-op-insar/target/surefire-reports -name 'TEST-*TestOffsetTrackingOp.xml' | head -1)
cp=$(python3 -c 'import xml.etree.ElementTree as ET,sys;print(next(p.get("value") for p in ET.parse(sys.argv[1]).iter("property") if p.get("name")=="java.class.path"))' "$xml")
mkdir -p original runner
git -C microwave-toolbox show 8dc6a77f689a605b800e6ab495501b1b537b39ac:sar-op-insar/src/main/java/eu/esa/sar/insar/gpf/OffsetTrackingOp.java > original/OffsetTrackingOp.java
javac -proc:none -cp "$cp" -d original original/OffsetTrackingOp.java
javac -proc:none -cp "$cp" -d runner BoundsCheck.java
java -Djava.awt.headless=true -cp "original:runner:$cp" BoundsCheck > before2.txt
java -Djava.awt.headless=true -cp "runner:$cp" BoundsCheck verify > after2.txt
cat before2.txt after2.txt
