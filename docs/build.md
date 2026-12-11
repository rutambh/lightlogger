# Build — setup, variants, run, release

**Toolchain.** Android SDK (compileSdk 36), JDK 17, Gradle + AGP 8.5.1,
Kotlin 2.1.0 with the Compose compiler plugin. No Rust, NDK, or FFI toolchain is
needed.

**Layout.** Single Gradle project rooted at `android/`, one module `:app`
(`settings.gradle.kts:15-16`), `rootProject.name = "WindowLightLogger"`.

**Variants** [Verified] (`android/app/build.gradle.kts`):

| Flavor | applicationId | `BuildConfig.EDITION` | `app_name` |
|---|---|---|---|
| `lite` | `com.rutambh.lux` | `"lite"` | `Light Logger - Lux Meter` |
| `pro` | `com.rutambh.lux.pro` | `"pro"` | `Light Logger Pro - Lux Meter` |

Base `applicationId = "com.rutambh.lux"`; Lite adds no suffix, Pro adds `.pro`.
`minSdk 26`, `targetSdk 36`, `versionCode 1`, `versionName 1.0.0` (`-lite` /
`-pro` suffixes). `abiFilters` keeps `arm64-v8a`, `armeabi-v7a`, `x86_64`; the
only native files are Compose's small `libandroidx.graphics.path.so` per ABI.

**Release build type** [Verified]: `isMinifyEnabled`, `isShrinkResources`, R8
with `proguard-android-optimize.txt` + `proguard-rules.pro` (no custom keeps),
`ndk.debugSymbolLevel = "SYMBOL_TABLE"`. **It signs with the debug keystore**
(`signingConfig = signingConfigs.getByName("debug")`) — no release keystore is
configured.

**Native debug symbols.** The only native code is AndroidX's prebuilt
`libandroidx.graphics.path.so`, which arrives already stripped (no `.symtab` or
DWARF), so AGP produces no `native-debug-symbols.zip`. Play's "App Bundle
contains native code and you've not uploaded debug symbols" message is advisory
and does not block rollout. Keeping `SYMBOL_TABLE` means any future app-authored
native code will produce an uploadable symbols zip.

**Size choices** [Verified]: English-only resources (`resourceConfigurations`),
packaging excludes `DebugProbesKt.bin` and `kotlin-tooling-metadata.json`, IBM
Plex Mono ships only Regular + Medium, and no JNA/UniFFI or app-authored native
libraries are bundled. Release APK ≈ 1.72 MB per edition; debug ≈ 16.1 MB
(Compose tooling, unminified).

**Run**

```bash
cd android
./gradlew assembleLiteDebug      # or assembleProDebug
./gradlew test                   # JVM unit tests (SessionLogTypeTest, SessionAnalyzerTest)
```

**APK side-copy** [Verified]: a `doLast` hook on every `package*Debug/Release`
task copies produced APKs into the repo-root `apk/` directory
(`build.gradle.kts:68-81`). That is why `apk/*.apk` exists.

**Release AABs** (from `reference/android-release-checklist.md`):

```bash
cd android && ./gradlew bundleLiteRelease bundleProRelease
```

**Not present.** No CI (`.github/` absent), no signing config for release, no
version catalog, no lint baseline.

<!-- verified: 2026-12-11 · no-git · android/app/build.gradle.kts, android/build.gradle.kts, android/settings.gradle.kts, android/app/proguard-rules.pro -->
