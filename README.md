StereoDeck Gold 0.8 • Android 8+ • pro.weera.gold
Standalone test APK. Stop other monitors before launching. Landscape EQ opens on launch. FILE plays local music through the gold mixer. PLAYER opens a separate legacy player. Rotate to landscape. PHOTO recalls approximate settings read from the supplied screenshot. Drag vertically from any position within a band. LINK mirrors future band edits. The left edge controls each row's level separately. Red line shows fader gains, not measured spectrum. SAVE and LOAD retain one stereo scene. Trim is separate. Local player remains a separate Web Audio console.
USB stereo or mono mic (left EQ only) and optional Android 10+ YouTube capture. Capture depends on policy, may duplicate original and requires consent. Headphones recommended. STOP ALL ends services.
Build using JDK 17+, SDK build tools 35 in PATH, zip and exported SDK_JAR, KEYSTORE and KS_PASS. Run bash build.sh with your own signing key.
Run javac -d tmp Bank.java Sweep.java Fx.java Check.java then java -cp tmp pro.weera.gold.Sweep and java -cp tmp pro.weera.gold.Check
Peaking coefficients adapted from https://github.com/naudio/NAudio/blob/master/NAudio.Core/Dsp/BiQuadFilter.cs (MIT, see assets/LICENSE.txt).

IN cycles YouTube, mic or USB, and file. RTA toggles meters. The display reads YouTube input when listening is off, processed stream when listening is on, or processed monitor audio. FILE uses Web Audio spectral bins. The meter represents filtered peaks relative to full scale, not calibrated sound pressure. Mono input is on L. EQ 5, 10, 15 and 30 change the number of visible faders. Arrows page between them. The red line connects the faders.
MeterTest.java runs 60 stereo identification checks. Compile it with Bank.java and Meter.java.
Reviewed https://github.com/goog75464-cell/tagunner-neo-ui/tree/f9a16685914254a9dc2ff8ef620e2a33daaf16b6 (game FPS controls, no license file). No code or assets imported from that project.
