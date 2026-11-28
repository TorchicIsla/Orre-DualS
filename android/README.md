# Android app (dual-screen fork)

The Gradle project around the port's native libraries, built by `.github/workflows/android-dualscreen.yml`.

- Package `net.pokemonxdpc.port` (the native code expects it), so it replaces the official app:
  export your saves first (launcher > Save > Export...), uninstall the official app, then install this one.
- Signed with your own key from the repository secrets `XD_KEYSTORE_B64` (the .jks file, base64) and
  `XD_KEYSTORE_PASSWORD`. The same key every build means later builds install over earlier ones and keep your saves.
  No key is stored in the repository.
- Updates from the official feed are switched off in this build.
- `companion/` (the bottom-screen page) is packed into the APK's assets.
