# Offset Tracking speed bounds | Reproduction

Base 8dc6a77f689a605b800e6ab495501b1b537b39ac, candidate e094ae699c470437078d9fbc641e3adf2cd05114.
Run from this directory on Linux with JDK 21, Maven 3.9.11 and Python 3 with requests, rasterio, numpy and matplotlib. Maven uses mutable SNAP 15.0.0-SNAPSHOT dependencies.

    git clone -b offset-tracking-speed-range https://github.com/bayrammgok/microwave-toolbox.git
    git -C microwave-toolbox checkout e094ae699c470437078d9fbc641e3adf2cd05114
    (cd microwave-toolbox && mvn -B -pl sar-op-insar -am -Dtest=TestOffsetTrackingOp -Dsurefire.failIfNoSpecifiedTests=false test)
    bash nearby.sh
    bash bounds.sh
    python3 download.py
    bash real.sh base original
    bash real.sh opt
    python3 check.py
    python3 figure.py

Contains modified Copernicus Sentinel data (2024). Sentinel-1 RTC VV imagery via Microsoft Planetary Computer. Each JSON file records the asset URL, date, native window, transform and SHA-256 of the big-endian float32 subset. No source imagery or access tokens are bundled.

Real.java supplies two consecutive pairs from the same relative orbit (45), in EPSG:32628. The common 10 m raster grid is treated as a stack. The harness assigns the timestamps from the STAC item centers as representative acquisition times. It supplies intensity and spacing, then calls the production operator including FFT matching, averaging, gap filling and rasterization. No independent subpixel coregistration or ground velocity reference is available. This tests the software invariant only. The pairs share the August 16 image.

BoundsCheck.java supplies a controlled post-matching grid to computeTileStack. The input is a 5 by 5 box average of a step between 0.01 and 4.99 m/day. It compares the same window as a single tile and 36 tiles. The output columns are kernel, minimum, maximum, negative count, count outside [0,5] and array hash. The bound is the configured filter interval, not the observed extrema. No new values are inferred for missing data.

## Optional interpolation microbenchmark

    git clone --filter=blob:none --no-checkout https://github.com/senbox-org/snap-engine.git
    git -C snap-engine checkout 2f5428e3afb0babd8b1f2bb944c020928ef39b01 -- snap-core/src/main/java/org/esa/snap/core/dataop/resamp
    bash run.sh
    javac -d classes -cp classes BenchOp.java Compare.java
    java -cp classes Compare > accuracy3.csv
    java -cp classes Compare bench > timing3.csv

Modes 0, 1 and 2 correspond to original, rejected local envelope and submitted code. BenchOp contains the isolated helpers. Each timed pass scans 641 x 641 pixels, includes index lookup, interpolation, conversion and a checksum. Twelve warm-up rounds precede 30 rotating-order rounds. This excludes disk access, matching and rendering. The smooth reference is 2 + sin(0.31 x) cos(0.23 y). The front has no independent truth. Run figure.py directly on the included profiles for offline plotting.
