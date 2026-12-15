#!/usr/bin/env bash
set -eu
xml=$(find microwave-toolbox/sar-op-insar/target/surefire-reports -name 'TEST-*TestOffsetTrackingOp.xml' | head -1)
cp=$(python3 -c 'import xml.etree.ElementTree as ET,sys;print(next(p.get("value") for p in ET.parse(sys.argv[1]).iter("property") if p.get("name")=="java.class.path"))' "$xml")
java -Djava.awt.headless=true -cp "$cp" org.junit.runner.JUnitCore eu.esa.sar.insar.gpf.TestOffsetTrackingOp eu.esa.sar.insar.gpf.coregistration.{TestGCPManager,TestGslcOffsetFieldFit,TestStackAveragingStatistics,TestWarpOpTooFewGCPs,TestCreateStackMasterModelParams}
