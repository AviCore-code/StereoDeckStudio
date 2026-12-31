#!/bin/bash
set -eu
# Set SDK_JAR, add Android build-tools 35 to PATH, set KEYSTORE and KS_PASS
mkdir -p out/classes
aapt2 link -I "$SDK_JAR" --manifest AndroidManifest.xml -A assets -o out/base.apk
if [ -n "${ECJ:-}" ]; then java -jar "$ECJ" -8 -classpath "$SDK_JAR" -d out/classes AutoGate.java Meter.java Panel.java Deck.java Monitor.java Bank.java Music.java Live.java Fx.java
else javac -source 8 -target 8 -classpath "$SDK_JAR" -d out/classes AutoGate.java Meter.java Panel.java Deck.java Monitor.java Bank.java Music.java Live.java Fx.java; fi
d8 --min-api 26 --lib "$SDK_JAR" --output out out/classes/pro/weera/gold/*.class
(cd out && zip -q base.apk classes.dex)
zipalign -f 4 out/base.apk out/aligned.apk
apksigner sign --ks "$KEYSTORE" --ks-pass env:KS_PASS --out StereoDeckAuto.apk out/aligned.apk
apksigner verify --verbose StereoDeckAuto.apk
