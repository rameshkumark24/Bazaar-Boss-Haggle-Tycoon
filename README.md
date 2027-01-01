# Bazaar Boss: Haggle Tycoon

A haggling game for Android, set in an Indian bazaar: you buy from sellers, sell to buyers, bid at the morning scrap auction, and grow one small stall into a shop. It plays fully offline, for one player, with no account and no ads, and its characters speak English, Tanglish or Hinglish.

<img src="docs/store/pictures/screenshot-1-haggle.png" width="270" alt="A haggle: an antique collector offers ₹505 for a brass lamp, and the player is about to ask for ₹715">

Built with libGDX in Java. The version is in [CHANGELOG.md](CHANGELOG.md). It isn't on Google Play yet: the closed test comes first.

## What you need

| | Version | Notes |
|---|---|---|
| Git | any recent | On Windows, install Git for Windows: the commands below are for its **Git Bash** |
| JDK | 17 or newer | `java -version` must show it. Checked with 17.0.11 |
| Android SDK | Platform 36, Build-Tools 35.0.0, platform-tools | Android Studio's SDK Manager installs all three |
| A phone or an emulator | Android 7.0 (API 24) or newer | Only to run the game. On a phone, turn on USB debugging |
| Python | 3, with `fontTools` and Pillow | Only to redraw the app icon or the store pictures |

You don't install Gradle: `./gradlew` downloads the right version (8.14.9) and checks it.

Everything here was checked on Windows 11. macOS and Linux should work, but nobody has tried them. There, run `chmod +x gradlew` first.

## Set up, once

```bash
git clone https://github.com/rameshkumark24/Bazaar-Boss-Haggle-Tycoon.git
cd Bazaar-Boss-Haggle-Tycoon
git config core.hooksPath .githooks
```

The last line turns on the check that runs before every push.

Tell the build where the Android SDK is. In Git Bash, with the SDK where Android Studio puts it:

```bash
echo "sdk.dir=$(cygpath -m "$LOCALAPPDATA/Android/Sdk" | sed 's/:/\\:/')" > local.properties
```

It should now hold a line like `sdk.dir=C\:/Users/you/AppData/Local/Android/Sdk`. The backslash before the colon matters: Android Lint refuses the file without it. On macOS or Linux, write the line yourself: `sdk.dir=/path/to/the/sdk`. This file is never committed.

**Make the first build while you're online.** It downloads the libraries, which take about 650 MB on disk, and needs about five minutes:

```bash
./gradlew check :android:assembleDebug
```

It ends with `BUILD SUCCESSFUL`. After that, every build works offline with `--offline`, and the push check relies on that.

## Run it

**On a phone or an emulator** (plugged in, or already started):

```bash
./gradlew :android:installDebug
```

This installs on every device that's connected, and ends with `Installed on 1 device.` for one. Open **Bazaar Boss (dev)** from the phone's apps. It has its own name and its own save, so it sits beside the real game. Long-press the cash, top right, for the developer menu.

**On the computer,** in a phone-shaped window, for development only:

```bash
./gradlew :lwjgl3:run
```

## Test it

| What | Command |
|---|---|
| Everything: compile with warnings as errors, Android Lint, every test, the content and the release rules | `./gradlew check` |
| One test class | `./gradlew :logic:test --tests "*Dr08NoDealPastTheLineTest"` |
| The balance: seven bots play thousands of customers and market days | `./gradlew sim:run` |

`check` also fails if a build asks for a permission it shouldn't, ships a library nobody credited, or could break a player's save. [CLAUDE.md](CLAUDE.md) lists every command, with what it prints when it works.

## Environment variables

**The game and its build have none of their own.** The Android and Java tools read these, all optional. [.env.example](.env.example) lists the names.

| Name | What it's for |
|---|---|
| `ANDROID_HOME` | Where the Android SDK is, instead of `local.properties` |
| `JAVA_HOME` | Which JDK to use, if `java` isn't on the PATH |
| `GRADLE_USER_HOME` | Where Gradle keeps its downloads, instead of `.gradle` in your home folder |

## Build and sign a release

```bash
./gradlew :android:assembleRelease
```

This makes `android/build/outputs/apk/release/`. Without the upload key it works too, and says `Release: UNSIGNED`.

**The key is never in this repository.** The owner keeps it, and a file named `bazaarboss-upload.properties` beside it, in the `keys` folder of their home folder. That file has four lines: `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. To keep it elsewhere, add `-Pbazaarboss.uploadKey=<its path>`.

To make the file Google Play takes:

1. In `android/build.gradle`, raise `versionCode` and set `versionName`. A number that's already tagged is refused.
2. Run `./gradlew check :android:bundleRelease`. The file is `android/build/outputs/bundle/release/android-release.aab`. If the build says `content/ids-ever-shipped.txt` changed, commit that file and run it again.
3. Install the new build over the last one and see that the saved game is still there.
4. Tag the commit `v<versionName>-<versionCode>`, such as `v0.1.1-3`. Later builds are compared with the newest tag.
5. Keep the `.aab` and `android/build/outputs/mapping/release/mapping.txt` in `releases/<versionName>-<versionCode>/`, which isn't in git. Crash notes can't be read without that `mapping.txt`.
6. Follow [the release checklist](docs/store/release-checklist.md) for Play Console.

[docs/LLD.md](docs/LLD.md) §8 has the detail.

## What's where

| Folder | What's in it |
|---|---|
| `logic/` | Every rule of the game, in plain Java: haggling, the auction, the day, the save. Nothing here knows about Android or the screen |
| `core/` | The game on screen, in libGDX: screens, drawing, words, sounds |
| `android/` | The Android app around it, and the release settings |
| `content/` | What you edit: items, customers, prices, every line of text, fonts, sounds, licences |
| `assets/` | Made from `content/` by the build. Don't edit it |
| `tools/` | The build's own checks, and what turns `content/` into `assets/` |
| `sim/` | The simulator, and its reports |
| `devtools/`, `lwjgl3/` | The developer menu and the desktop window. Neither ships |
| `site/` | The game's web pages: the waitlist, the privacy policy and the terms |
| `docs/` | Everything written down |

**Where to start reading:** [PRD](docs/PRD.md) says what the game is, and wins any argument. [TRD](docs/TRD.md) and [LLD](docs/LLD.md) say how it's built. [DESIGN](docs/DESIGN.md) says how it looks and speaks, and [APP-FLOW](docs/APP-FLOW.md) how the screens connect. [EDGE-CASES](docs/EDGE-CASES.md) and [SECURITY](docs/SECURITY.md) say what can go wrong. [BUILD-PLAN](docs/BUILD-PLAN.md) has the phases, what's true now (CURRENT STATE) and every known issue.

**To change something:** change a rule in the PRD first, then the code. A line of text or a price is only in `content/`. Work on a branch: the push check must pass.

## Known limits

The full list, with the reason for each, is KNOWN ISSUES in [docs/BUILD-PLAN.md](docs/BUILD-PLAN.md).

- **No real player has finished it yet.** The time to the shop, about 37 minutes, is the simulator's guess (K46).
- **Slow phones:** it runs at about 60 frames a second on a phone with 7.6 GB of memory, and 30 on an emulator with 2 GB. No phone with a slow chip has run it (K48).
- **The suggested offer can be a loss:** the slider may start above the market price when you buy, or below what you paid when you sell (K54).
- **Screen readers:** TalkBack can't read the game. It says so once.
- **Largest text on the smallest phones:** a first-time hint or a storage warning can cover part of a haggle until it's closed (K38, K50).
- **Android 7.0:** the privacy and terms pages may not open in an old browser (K45), and the small-window card can stay faint in split screen (K44).
- **Saves:** they're on the phone only, plus Android's own backup. The game can't tell an edited save from a real one if its checksum is right (K51).
- **Android only,** menus in English only.

## Licence

There's no licence file, so the code is public to read but all rights are reserved. The fonts, sounds and libraries keep their own free licences: they're in `content/fonts/`, `content/sounds/` and `content/licences/`, and the game shows them under Settings.
