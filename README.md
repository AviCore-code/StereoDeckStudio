StereoDeck Studio 0.7 • Android 8+ • pro.weera.studio
Standalone test APK. Stop other monitors before launching. Open Live then 30 BAND L/R. Rotate to landscape. PHOTO recalls approximate settings read from the supplied screenshot. Drag vertically from any position within a band. LINK mirrors future band edits. The left edge controls each row's level separately. Red line shows fader gains, not measured spectrum. SAVE and LOAD retain one stereo scene. Trim is separate. Local player remains a separate Web Audio console.
USB stereo or mono mic (left EQ only) and optional Android 10+ YouTube capture. Capture depends on policy, may duplicate original and requires consent. Headphones recommended. STOP ALL ends services.
Build using JDK 17+, SDK build tools 35 in PATH, zip and exported SDK_JAR, KEYSTORE and KS_PASS. Run bash build.sh with your own signing key.
Run javac -d tmp Bank.java Sweep.java Fx.java Check.java then java -cp tmp pro.weera.studio.Sweep and java -cp tmp pro.weera.studio.Check
Peaking coefficients adapted from https://github.com/naudio/NAudio/blob/master/NAudio.Core/Dsp/BiQuadFilter.cs (MIT, see assets/LICENSE.txt).

RTA button cycles through YouTube, mic or USB, and off. The display reads YouTube input when listening is off, processed stream when listening is on, or processed monitor audio. No data is shown for the local file player. The meter represents filtered peaks relative to full scale, not calibrated sound pressure. Mono input is on L. ALL 30 cycles through 10-band pages and back. The red line connects the faders.
MeterTest.java runs 60 stereo identification checks. Compile it with Bank.java and Meter.java.
Reviewed https://github.com/goog75464-cell/tagunner-neo-ui/tree/f9a16685914254a9dc2ff8ef620e2a33daaf16b6 (game FPS controls, no license file). No code or assets imported from that project.
