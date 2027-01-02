# Bazaar Boss: Haggle Tycoon

An offline, single-player Android haggling game, built with libGDX in Java.

## Read first

- **[README.md](README.md)** — for anyone new: what to install, set-up, run, test, a release, and the folders. **[CHANGELOG.md](CHANGELOG.md)** — what each release contains: add to it with every change a player would notice.
- **[docs/PRD.md](docs/PRD.md)** — the product, and the source of truth. Change the product there first.
- **[docs/TRD.md](docs/TRD.md)** — how it's built: the stack, the data model, the decision log.
- **[docs/APP-FLOW.md](docs/APP-FLOW.md)** — how the screens connect: navigation, back, launch routing, and one row per screen.
- **[docs/DESIGN.md](docs/DESIGN.md)** — how it looks, moves and speaks: the scales, the colour roles, the components, the copy rules, and the §10 visual checklist.
- **[docs/EDGE-CASES.md](docs/EDGE-CASES.md)** — what can go wrong, ranked, with the slice each case belongs to (§1.1) and verified ways to reproduce it (§7). Before building a slice, handle its cases.
- **[docs/LLD.md](docs/LLD.md)** — the low-level design: the feature packages and the dependency rule (§1–§2), where every PRD §7 rule lives (§2.4), the interfaces, errors, hot paths, and what tests each slice owes (§7.5). New code follows it; a change to it is a decision.
- **[docs/BUILD-PLAN.md](docs/BUILD-PLAN.md)** — the phases: 42 numbered, and the lettered ones added since. **"Build the next phase"** means:
  - read its CURRENT STATE
  - take the lowest-numbered phase that isn't DONE and whose DEPENDS ON are all DONE
  - follow its contract: plan mode first where it says so; PROGRESS updated during the phase; every DONE WHEN check shown with its evidence
  - update CURRENT STATE at the end, then stop and report
- **[docs/SECURITY.md](docs/SECURITY.md)** — the threat model, and every audit finding with its status. `/audit` adds to it. The repository is public: say what was wrong and how it's closed, not how to repeat it.
- **[docs/MONETISATION.md](docs/MONETISATION.md)** — how the game makes money: cosmetic purchases right after G3, ads only past ~3,000 installs a month. Read it before the purchase or ad slices.
- `docs/IDEA.md`, `docs/RESEARCH.md` and `docs/COMPETITORS.md` are the background they were built from.

## Rules that are easy to break

- **Work milestone by milestone.** After each one, stop: say what to test on the phone, list the known issues, and wait for "go".
- **Ask before installing or downloading anything.** Accounts, logins and signing keys are the owner's to create.
- **Free tools and free tiers only.** Anything paid needs the owner's explicit yes, with its price and the free option beside it.
- **No permission off the allowlist, and no SDK that sends data** (PRD §8.5, CR13). Change the data table in the PRD first.
- **Build scripts are Groovy and use `prop = value` assignments.** The space syntax is removed in Gradle 10.
- **Shipped Java compiles against the Java 8 API** (`--release 8`), with `-Xlint:all -Werror`. A warning fails the build.
- **Never modify the original engine or Bus Mudhalali repos.** Copy code in.
- **Every screen is proven by screenshot.** Screenshot it, including its empty and error states and XL text, and answer DESIGN.md §10's checklist. Any "no" is a bug.
- **Colours come only from `docs/design/palette.py`** (`python -I docs/design/palette.py` exits non-zero if any contrast pair fails). Spacing, type sizes and radii come only from DESIGN.md's scales.

## Commands

Every command below was run successfully on the owner's Windows 11 PC: on 2026-11-24 unless a later date is given, and in Git Bash unless it says PowerShell. In PowerShell or cmd, use `.\gradlew.bat` instead of `./gradlew`.

**Setup, once per machine:**
- JDK 17 or newer as `java` on PATH (here: Oracle JDK 17.0.11).
- The Android SDK path in `local.properties` (not in git). In Git Bash: `echo "sdk.dir=$(cygpath -m "$LOCALAPPDATA/Android/Sdk" | sed 's/:/\\:/')" > local.properties`.
- Once per clone: `git config core.hooksPath .githooks`, so every push runs the full check first.
- **The first build of a fresh clone must be online:** `./gradlew check :android:assembleDebug`. `check` alone doesn't download the game's native libraries, and then the push check, which is offline, fails (found 2027-01-02).

```bash
SDK="$LOCALAPPDATA/Android/Sdk"          # the Android SDK on this PC
ADB="$SDK/platform-tools/adb.exe"
PKG=io.github.rameshkumark24.bazaarboss.dev   # debug builds since Phase 6 (BR-5); the Play build has no .dev
```

| What | Command | Proof it works |
|---|---|---|
| **Every check:** compile with `-Xlint:all -Werror`, Android Lint, unit tests, the content validator | `./gradlew check` | `BUILD SUCCESSFUL` |
| Typecheck only | `./gradlew :logic:compileJava :logic:compileTestJava :core:compileJava :lwjgl3:compileJava :android:compileDebugJavaWithJavac` | `BUILD SUCCESSFUL` |
| Lint only | `./gradlew :android:lintDebug` | `BUILD SUCCESSFUL`; report at `android/build/reports/lint-results-debug.html`. It says "No issues found" since Phase 30 gave the game its icon, verified 2027-01-01 |
| Tests only | `./gradlew :logic:test` | `SmokeTest > theTestRunnerRuns() PASSED` |
| Bake the fonts and icons | `./gradlew :tools:bakeFonts` | Four `FontBaker:` lines (rubik-400, rubik-700, rozha-one, icons), then `BUILD SUCCESSFUL`; the atlases land in `assets/fonts/` (not in git). Every Android build and the desktop window run it first, and it refuses a font that doesn't match its pin in `content/fonts/SHA256SUMS`. Verified 2026-11-29 (Phase 6); ten icons, two of them mute's, since Phase 23, verified 2026-12-25; Rubik instead of Roboto since Phase 30k, verified 2027-01-02. Rubik's two files are made by `python -I docs/design/rupee.py <Rubik-Regular.ttf> <Rubik-Bold.ttf> content/fonts` (fontTools; the same bytes each time), then pinned |
| Check and copy the sounds | `./gradlew :tools:copySounds` | `SoundFiles: 24 sounds, 261178 bytes`, then `BUILD SUCCESSFUL`; they land in `assets/sfx/` (not in git). Every Android build and the desktop window run it first, and it refuses a sound that doesn't match its pin in `content/sounds/SHA256SUMS`. To swap a recorded one: replace the file and its line there. Verified 2026-12-25 (Phase 23); 24 since Phase 30f, verified 2027-01-02 |
| Make the game's own sounds again | `python -I docs/design/sounds.py .`; to measure them only, `python -I docs/design/sounds.py . --check` | A line for each with its length, loudness and pitch, then `15 sounds, 0 wrong`; it exits 1 if one is out of range. The first writes `content/sounds/` and its pins, all in git. Needs `numpy` and `ffmpeg`, both on this PC; the app's build needs neither. Verified 2027-01-02 (Phase 30f) |
| Check the content (the release rules) | `./gradlew :tools:validateContent` | `Content: 904 lines, 0 errors, 0 warnings (release rules).`, then `BUILD SUCCESSFUL`. A problem prints as `error: strings.csv line 12, reason_opening.m (hinglish): …` and fails the task. It runs in `check` and before every release build (TRD TD-39). Verified 2026-12-01 (Phase 8); 289 lines since Phase 15 (its 40 items and their clues), verified 2026-12-19; 324 since Phase 17 (the rivals' names and the auction's words), 377 since Phase 18 (the Reveal, Sort and the godown), and 419 since Phase 19 (the kanakku, the tier-up and the teasers), 446 since Phase 20 (low cash and the loan), all verified 2026-12-22; 479 since Phase 20a (the specials, the welcome-back lot and the regulars), 490 since Phase 21 (sharing), 517 since Phase 22 (the voice picker, Settings and the hints), all verified 2026-12-23, 518 since Phase 23 (what a screen reader says), verified 2026-12-25, 520 since Phase 23a (the small window), 543 since Phase 25 (reports and Start over), 787 since Phase 26 (each personality's own lines), verified 2026-12-30, 828 since Phase 27 (what the rivals, the regulars and Periyappa say), verified 2026-12-31, 886 since Phase 30d (what Deepu, the genie, says), 887 since Phase 30b (his warning before a lowball), 900 since Phase 30e (what an offer gains or loses, and the marigolds), 904 since Phase 30i (what Accept gains or loses), and 908 since Phase 30j (the auction without grey buttons), all verified 2027-01-02. The licences in `content/licences/` are checked in the same run |
| Check that every shipped library is credited (F16 AC3) | `./gradlew :android:checkCredits` | `CreditsGuard: all 28 libraries the release ships are credited`, then `BUILD SUCCESSFUL`. It runs in `check`. A new dependency fails it until its licence is in `content/licences/credits.json`. Verified 2026-12-23 (Phase 22) |
| Compare this build with the last release (OP-1) | `./gradlew :android:checkRelease` | `ReleaseGuard: versionCode 3, save format 1 and the saves it shipped with are safe after v0.1.1-3`, then `BUILD SUCCESSFUL`. It names the newest tag `v<versionName>-<versionCode>`; a clone without tags has nothing to compare with. It runs in `check` and before every release build, and fails on a lower versionCode, save format or content version, or a changed `saves/v<n>.json`. Verified 2027-01-01 (Phase 30) |
| Write down the IDs saves can hold (BR-4) | `./gradlew :tools:recordShippedIds` | It adds any new ID to `content/ids-ever-shipped.txt`, never removes one, and fails until that file is committed. `bundleRelease` runs it first. Verified 2027-01-01 (Phase 30) |
| Draw the app icon again | `python -I docs/design/app_icon.py .` | It writes the icon's files in `android/src/main/res` and `docs/design/app-icon-512.png`, all in git. Needs `fontTools` and Pillow, both on this PC. Verified 2027-01-01 (Phase 30) |
| Make Google Play's pictures again | `python -I docs/design/store_assets.py . [<captures>]` | It writes `docs/store/pictures/`, all in git: the 512 px icon, the feature graphic and, from a folder of captures named `<n>-<name>.png`, the phone screenshots. A capture is the release build's own, on an emulator set to `wm size 1080x2046` at 420 dpi with gesture navigation (reset both afterwards). `StoreListingTest` then checks the sizes and the listing's text in `docs/store/`. Verified 2027-01-01 (Phase 30a) |
| Build the content | `./gradlew :tools:buildContent` | `Content: … (debug rules).`, then `Content: wrote pack.json and the three voices' strings to …ssets`. A voice's missing line is only a warning here: the game shows the English. Every Android build, the desktop window and `core`'s tests run it first; `assets/content` and `assets/strings` aren't in git. Verified 2026-12-01 (Phase 8) |
| Run the simulator: the bot tournament (DR11, DR11a), the buy-to-scrap bot (HE-2), the lots' prices (K26), whole market days (F11 AC4) and the minutes to the shop (F7 AC5) | `./gradlew sim:run` | `BotTournament: 7 bots, 2000 customers per type and direction, …`, a table of scores, then `DR11 holds: …`, `DR11a holds: only honest and last-price-first close every deal.`, `HE-2 holds: buying to scrap loses on every item. …`, `Lots with only the rivals bidding: 0 unsold; …`, `F11 AC4 holds: no dead end in 12800 market days by 32 players. …`, `F7 AC5 holds: the shop after about 37 minutes of play, …` and `BUILD SUCCESSFUL`; it writes the five reports in `sim/reports/`, which are committed (`check` fails if one is stale). It exits 1 if DR11, DR11a, HE-2, F11 AC4 or F7 AC5 fails. About 35 s. Verified 2026-12-06 (Phase 9); DR11a's line since Phase 12a, verified 2026-12-14; HE-2's since Phase 18, the lots' and F11 AC4's since Phase 20, verified 2026-12-22; F7 AC5's verified 2026-12-23 (42 since Phase 22, over 300 games a player), and 37 since Phase 29, with `pace.csv`, Check 3's prediction: verified 2026-12-31 |
| Open the dev menu (debug builds) | Long-press the cash, top right: `"$ADB" shell input swipe 950 125 950 125 1600` at M text and 420 dpi | "Dev menu", with the CPU's render time ("Render time on the CPU: p95 …", also logged; not the whole frame, K18), Switch to English, Tanglish and Hinglish, Open the text test, Open the haggle lab, Open the face sheet, Open the item sheet (every item at 72 and 40 dp, with its art kit), Play the golden replays (each hash logged as `replay <file> line <n>: <hash>`) and Crash the game (Phase 25; its own row below). At XL text the choices scroll. Verified 2026-12-01 (Phase 8); the rest 2026-12-10 (Phase 11); the item sheet 2026-12-15 (Phase 15) |
| The desktop window (development only) | `./gradlew :lwjgl3:run` | A 405 × 720 window opens; `BUILD SUCCESSFUL` once it closes. Verified 2026-11-25 (Phase 4): 8 s, even with `--offline` |
| List the virtual devices | `"$SDK/emulator/emulator.exe" -list-avds` | `Android7_API24`, `LowEnd_A9`, `Medium_Phone_API_36.1` (and other projects' own) |
| **Android 7.0**, the oldest we support (Phase 28): start it in the background | `"$SDK/emulator/emulator.exe" -avd Android7_API24 -no-snapshot -no-boot-anim -no-window -no-audio -gpu swiftshader_indirect -port 5570`; give every `adb` command `-s emulator-5570` | `getprop sys.boot_completed` is `1` after about 51 s. 720 × 1280 at density 2, 1 GB of memory, no email app, no vibrator. Made once with `echo no \| "$SDK/cmdline-tools/latest/bin/avdmanager.bat" create avd -n Android7_API24 -k "system-images;android-24;default;x86_64" -d "4.65in 720p (Galaxy Nexus)"`; its folder takes 7.7 GB. Verified 2026-12-31 |
| Start the emulator — run it in the background | `"$SDK/emulator/emulator.exe" -avd Medium_Phone_API_36.1 -no-snapshot-save -no-boot-anim` | A window opens; `"$ADB" devices` shows `emulator-5554 device`. **If it freezes or crashes** (once each on 2026-12-24, with the PC short of memory: 1.3 GB free just after), add `-no-window -no-audio`: screenshots and taps work the same, but Android may show "System UI isn't responding" soon after boot, so tap Wait and look at each capture. Verified 2026-12-25 (Phase 22a) |
| Wait until it has booted | The script below — run it in the background | `BOOTED after ~57s` |
| Install the debug build | `./gradlew :android:installDebug` | `Installed on 1 device.`, as `$PKG`, named "Bazaar Boss (dev)": it sits beside a Play install (BR-5). Verified 2026-11-26. **If it fails with "not enough space"** (`Medium_Phone_API_36.1` has about 200 MB free, under Android's 5% install threshold; other projects' apps share it): `"$ADB" shell settings put global sys_storage_threshold_percentage 1`, then `"$ADB" install -r android/build/outputs/apk/debug/android-debug.apk`, then `"$ADB" shell settings delete global sys_storage_threshold_percentage` → `Success`, then `Deleted 1 rows`. Verified 2026-12-10 |
| Force a lost GL context (EDGE-CASES LC-5; debug builds) | `"$ADB" shell am start -n $PKG/io.github.rameshkumark24.bazaarboss.android.AndroidLauncher --ez dropGlContext true`, then Home and back | The log says `dev: the GL context isn't kept on pause (dropGlContext)`, and after coming back `Managed textures/app: { 22 }`, with every drawn texture back. Verified 2026-12-10 on `Medium_Phone_API_36.1` and `LowEnd_A9` |
| Slow down every save (EDGE-CASES LC-4; debug builds) | `"$ADB" shell am force-stop $PKG`, then `"$ADB" shell am start -n $PKG/io.github.rameshkumark24.bazaarboss.android.AndroidLauncher --ei slowCommit 25000` | The log says `dev: every save waits 25000 ms before its rename (slowCommit)`; after a move, `run-as $PKG ls files/save` shows `game.json.tmp` until it lands. It counts only on the launch that starts the process. Verified 2026-12-30 (Phase 25) |
| Crash the game and read its note (SV-6, F19; debug builds) | The dev menu's **Crash the game**, then `"$ADB" shell run-as $PKG cat files/crash/crash-1.txt` | The versions and the stack trace; Android counts the crash too: `"$ADB" shell dumpsys dropbox \| grep data_app_crash`. The next Report a problem offers the note. Verified 2026-12-30 (Phase 25) |
| Launch the app | `"$ADB" shell am start -W -n $PKG/io.github.rameshkumark24.bazaarboss.android.AndroidLauncher` | `Status: ok`. The class keeps the original package, so it's written in full (the short `/.android…` form would look inside `.dev`). Verified 2026-11-26 (Phase 6) |
| **Screenshot — how every phase proves a screen** | `mkdir -p shots && "$ADB" exec-out screencap -p > shots/<name>.png` | A 1080 × 2400 PNG in `shots/` (not in git). Look at it before claiming a screen works. Right after a launch, wait about 5 s: `am start -W` returns before libGDX's first frame, so an earlier capture can be a plain grey window (verified 2026-11-25). The status bar and navigation bar show — the game draws behind them, so keep the UI inside the safe insets (TRD TD-25) |
| Simulate a first-ever open: remove the app, then install it again | `"$ADB" uninstall $PKG` | `Success` |
| See the first launch again without reinstalling | `"$ADB" shell pm clear $PKG`, then launch. To keep the settings and lose only the save (SV-9): `"$ADB" shell "run-as $PKG rm -r files/save"` | `Success`, then the voice picker; the second way, with the voice chosen before marked on it. Verified 2026-12-23 (Phase 22) |
| Install a save fixture (debug builds only; the USER-level tests, LLD §7.3) | `"$ADB" shell am force-stop $PKG`, then `MSYS_NO_PATHCONV=1 "$ADB" push game.json /data/local/tmp/game.json`, then `"$ADB" shell "run-as $PKG sh -c 'mkdir -p files/save && cp /data/local/tmp/game.json files/save/game.json && ls -l files/save'"` | `1 file pushed`, then `game.json` listed, owned by the app (`u0_a…`); its mode follows the pushed file's. The next launch loads it. Verified 2026-11-25 (Phase 5) on Android 16 and Android 9, and with `$PKG` on 2026-11-26 |
| Back up and restore the game with `bmgr`, on an emulator | The commands, their reset and three traps are in EDGE-CASES.md §7, "Back up and restore" | `Package …bazaarboss.dev with result: Success`; after an uninstall and an install, `run-as` lists what came back. Verified 2026-12-30 (Phase 24) on Android 16 and Android 9 |
| See the shared deal cards (debug builds) | `"$ADB" shell "run-as $PKG ls -l cache/share"`; one as a file: `"$ADB" exec-out run-as $PKG cat cache/share/<name>.png > shots/<name>.png` | `deal-card-<ms>.png`, about 91 KB, one a share; the next launch deletes those over an hour old. Verified 2026-12-23 (Phase 21) |
| List the permissions in the built app | `"$SDK/build-tools/35.0.0/aapt2.exe" dump permissions android/build/outputs/apk/debug/android-debug.apk` | `android.permission.VIBRATE` (since Phase 23) and AndroidX's app-private `…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (TRD TD-24) — no internet. The same for the release APK, `…/apk/release/android-release.apk` (Phase 7) |
| **The release build** (R8, signed with the upload key) | `./gradlew :android:assembleRelease :android:bundleRelease` | `Release: signed with the upload key named in C:\Users\Asus\keys\bazaarboss-upload.properties.`, then `BUILD SUCCESSFUL`: `android/build/outputs/apk/release/android-release.apk` and `…/bundle/release/android-release.aab`. That file is the owner's and holds the passwords: never open it. With no file the build says `Release: UNSIGNED…` (TRD §1.3, Ship). Verified 2026-12-09 (Phase 7) |
| Check the release's signature | `"$SDK/build-tools/35.0.0/apksigner.bat" verify --print-certs android/build/outputs/apk/release/android-release.apk` | `Signer #1 certificate SHA-256 digest: 3a44b429…`, the upload key's. Verified 2026-12-09 |
| Check 16 KB page alignment (ST-4) | `"$SDK/build-tools/35.0.0/zipalign.exe" -c -P 16 -v 4 android/build/outputs/apk/release/android-release.apk` | `lib/…/libgdx.so (OK)` for each of the four ABIs, then `Verification succesful` (sic). Verified 2026-12-09 |
| Install and launch the release build | `"$ADB" install android/build/outputs/apk/release/android-release.apk`, then `"$ADB" shell am start -W -n io.github.rameshkumark24.bazaarboss/io.github.rameshkumark24.bazaarboss.android.AndroidLauncher` | `Success`, then `Status: ok`. No `.dev`: it's the Play package, so uninstall it afterwards (a Play install, signed by Google, can't replace it). Verified 2026-12-09 |
| Stop the emulator | `"$ADB" shell sync`, then `"$ADB" emu kill` | `OK: killing emulator, bye bye`. Without the `sync`, a file copied in just before the stop can come back empty (seen 2026-12-22 on `Medium_Phone_API_36.1`); with it, a save was byte-identical after a restart. Verified 2026-12-22 |
| **The owner's phone:** see it | USB debugging on, the phone plugged in and "Allow" tapped, then `"$ADB" devices -l` | `<serial>  device … model:V2307`. With an emulator running too, give every command `-s <serial>` (the serial isn't written here). Verified 2026-12-13 (Phase 12): a vivo V2307, Android 15 |
| The owner's phone: install the G1 build | `"$ADB" -s <serial> install android/build/outputs/apk/release/android-release.apk`, then the release build's launch command above with `-s <serial>` | `Success`, then `Status: ok` (a first launch: `LaunchState: COLD`, `TotalTime` about 1,030 ms). Verified 2026-12-13 |
| The owner's phone: a screenshot, **only of the game** | `"$ADB" -s <serial> shell dumpsys window \| grep -m1 mCurrentFocus` must show `io.github.rameshkumark24.bazaarboss/`; only then `"$ADB" -s <serial> exec-out screencap -p > shots/<name>.png` | A 1080 × 2400 PNG of the game. The phone is the owner's own: if another app has focus, don't capture. A capture without the check caught a private screen once (2026-12-13) and was deleted at once. **The check doesn't see a banner drawn over the game,** such as an incoming call's (it got into one capture on 2026-12-22, deleted at once): first see that `"$ADB" -s <serial> shell dumpsys telephony.registry \| grep -m2 -oE "mCallState=[0-9]"` shows only `0`, look at every capture straight away, delete a private one, and crop the status bar off any you keep |
| The owner's phone: the debug build, beside the G1 build | `"$ADB" -s <serial> install -r android/build/outputs/apk/debug/android-debug.apk`, then the launch command above with `-s <serial>` | `Success`, then `Status: ok`, `TotalTime` about 1,600–1,700 ms. It's `$PKG`, "Bazaar Boss (dev)", with its own save: the G1 build's isn't touched. Verified 2026-12-22 (Phase 19) |

**The zoom test** (Phase 3; TD-36 and LLD U20 rely on it). It enlarges one region of a screenshot 4× with no smoothing, so blur, notched edges and bleeding show. It runs in **PowerShell**, using .NET's built-in System.Drawing; nothing to install. Verified 2026-11-25: a PNG 4× the region's size. Keep the region inside the image: past an edge it fills with transparent pixels, with no error.

```powershell
Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile("C:\Bazaar Boss Haggle Tycoon\shots\<name>.png")
$z = 4; $r = New-Object System.Drawing.Rectangle 40, 440, 240, 46   # x, y, width, height of the region
$out = New-Object System.Drawing.Bitmap ($r.Width * $z), ($r.Height * $z)
$g = [System.Drawing.Graphics]::FromImage($out)
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$g.DrawImage($img, (New-Object System.Drawing.Rectangle 0, 0, $out.Width, $out.Height), $r, [System.Drawing.GraphicsUnit]::Pixel)
$out.Save("C:\Bazaar Boss Haggle Tycoon\shots\<name>-zoom.png"); $g.Dispose(); $out.Dispose(); $img.Dispose()
```

The boot wait, exactly as it ran:

```bash
for i in $(seq 1 120); do s=$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r'); if [ "$s" = "1" ]; then echo "BOOTED after ~$((i*3))s"; "$ADB" devices; exit 0; fi; sleep 3; done; echo "TIMEOUT: not booted after 360s"; "$ADB" devices; exit 1
```

**Not verified yet** — run one successfully before adding it to the table:
- Maestro (deferred until there are screens to tap through)

**Known harmless warning:** "SDK processing. This version only understands SDK XML versions up to 3…". Android Studio's newer SDK manager wrote files that AGP 8.13 only partly reads. The build is unaffected.

**Known harmless display:** Gradle's console on this PC prints `�` for a non-ASCII character in a task's output, such as FontBaker's `×` or the validator's `’`. The files the tasks write are unaffected.

**Git Bash rewrites device paths:** an adb argument starting with `/` becomes a Windows path (`/data` → `C:/Program Files/Git/data`). Prefix such commands with `MSYS_NO_PATHCONV=1`. Verified 2026-11-25, with more reproduction commands (process death, storage full, clock, font and display size, navigation mode) in [docs/EDGE-CASES.md](docs/EDGE-CASES.md) §7.
