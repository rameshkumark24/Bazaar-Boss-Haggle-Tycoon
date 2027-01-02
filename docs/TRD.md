# Bazaar Boss: Haggle Tycoon — Technical Requirements

> **How we build what [PRD.md](PRD.md) describes.** The PRD decides *what* and *why*; this file decides *how*. If a technical fact forces a product change, change the PRD first, then this file.
>
> **Reading the references:**
> - Every choice traces to the PRD — features **F#**, rules **DR#**, compliance **CR#**, open questions **Q#** — or to IDEA.md → Hardening (**H#-#**).
> - **[T#]** marks a source opened on 2026-11-24 (§Sources). "From memory" marks a number nobody checked today. **[A]** marks an assumption or estimate — a guess, said out loud.
>
> **Status (2026-12-24):**
> - **The game is being built,** phase by phase; [BUILD-PLAN.md](BUILD-PLAN.md) → CURRENT STATE says what's done. The commands are in `CLAUDE.md`.
> - A row that isn't built yet says so, or names the phase that builds it.
> - Nothing in this file costs money.
> - Installing tools is the owner's call. §1.3 lists what's on the PC and what's still missing.

---

## 0. ⭐ The numbers

Every later choice cites these. The user numbers come from the Business verdict in IDEA.md, which labels its own estimates; the arithmetic is shown.

### 0.1 Users

| | Worst | Likely | Best | Arithmetic / source |
|---|---|---|---|---|
| Closed test | 14 testers, ≥ 12 opted in | | | PRD CR17 |
| Installs, launch month | — | **≈ 710** | — | 311 launch burst + 402 that month (Business verdict §2) |
| Installs a month by Nov 2027 | 77 | **402** | 3,232 | Business verdict §2 |
| Installs in year one | ≈ 680 | **≈ 3,600** | ≈ 32,300 | Business verdict §2 |
| Days an install plays, in total | 2.31 | 2.92 | 5.32 | Business verdict §4 |
| Players on a typical day, launch month | — | **≈ 68** | — | 710 × 2.92 ÷ 30.4 |
| Players on a typical day, month 12 | 6 | **39** | 565 | 402 × 2.92 ÷ 30.4 (verdict §4) |
| **We design for** | | **10× likely: ≈ 400–700 players a day** | | §12 says what breaks first |

### 0.2 Requests

| Who calls whom | v1 | With ads (Milestone 4) | With purchases |
|---|---|---|---|
| **The app → a server of ours** | **0.** No server exists (PRD §5) | 0 | 0 |
| **The app → anything on the internet** | **0.** v1 has no internet permission (CR13) | Ad loads. Likely: 39 players × 0.60 views × 1.5 loads per view [A] ≈ **35 a day**. Best: 565 × 1.20 × 1.5 ≈ **1,020 a day** = 0.012 a second | + one purchase query per app start: likely 39 × 2 starts [A] ≈ **80 a day** |
| ↳ busiest minute | 0 | Best case, if 10% of a day's loads fall in one hour [A]: ≈ 1.7 a minute. All to Google, none to us | ≈ 2 a minute, to Google |
| **People → GitHub Pages** (waitlist page, privacy policy) | Likely ≈ 76,000 waitlist views a year (verdict §2) ≈ 208 a day | + a few policy and notice views, and AdMob's crawler for app-ads.txt | — |
| ↳ busiest minute | A post in a 1,000-person WhatsApp group with 10% opening it in the same minute [A]: 100 views ≈ 200 requests ≈ **3.3 a second**, static files | | |
| ↳ bandwidth | 76,000 views × ~100 KB (22 KB page + 77 KB share image) ≈ 7.6 GB a year ≈ **0.63 GB a month**, against GitHub Pages' soft limit of 100 GB a month [T19] | | |

**What follows:** we run no infrastructure. The only request budgets are Google's and GitHub's, and we use under 1% of either.

### 0.3 Data

**On the phone, per install** [A — estimates, measured at M0]

| What | Files | Typical / worst | Arithmetic |
|---|---|---|---|
| The save | `game.json` plus 2 backups | **≈ 15 KB / ≤ 50 KB** each | Godown: 60 items (the Q9 limit) × ~110 B = 6.6 KB. Day state: visits, haggle, today's deals, auction ≈ 4 KB. Records ≈ 1.5 KB. Stats ≈ 0.3 KB. Keys and IDs make up the rest |
| Settings | 1 preferences file | < 1 KB | |
| Crash notes | ≤ 3 files | ≤ 16 KB each | Stack traces are cut at 16 KB |
| Share cache | One PNG a share, for the last hour's shares (*as built, Phase 21; it said ≤ 1*) | About 90–110 KB each, measured over all 40 items; deleted at the first launch more than an hour later | A 1080 × 1080 PNG of flat shapes |
| *Later:* age/consent record, ad counter, owned items | 2 preferences files | < 1 KB | |
| **Total** | **≤ 9 files** | **≈ 200 KB, plus the transient PNG** | Under 1% of Android Auto Backup's 25 MB per app [T12] |

**After a year**
- **On any server of ours:** 0 bytes — there is none.
- **In players' own Google Drives:** ≈ 50 KB per player × 3,600 ≈ 180 MB in total. None of it is ours to read (PRD §8.5).
- **In the owner's Google account:**
  - waitlist rows: 63 in a likely test week, ≤ 1,600 at "go" (≈ 130 KB)
  - the requests log: tens of rows
  - support email: tens of messages a month [A]

**App download** [A — measured with Play Console's size report at M0]
- The libGDX native library is ≈ 70–85 KB per CPU type, compressed [T29], and Play delivers one CPU type per phone.
- Fonts and icons baked to images ≈ 0.53 MB: four distance-field atlases, the three faces and the icons, measured in Phase 6 (TD-36) and again in Phase 30g (TD-41). Sound effects 0.26 MB: 24 files, measured in Phase 30f. Content and strings ≈ 0.5 MB. Code and AndroidX ≈ 2–4 MB.
- **Estimate: 5–10 MB**, against PRD F20's budget of about 50 MB. **As built (Phase 22): the signed release APK, with all four CPU types, is 1.8 MB** (1,815,477 bytes), since R8 strips the code nothing uses. **With the nine sounds (Phase 23): 1,950,655 bytes.**

### 0.4 Speed

| What | Target | Traces to | How it's met and measured |
|---|---|---|---|
| Tap → the customer starts to react | **p95 ≤ 100 ms** | §3 core loop; F2 | The logic step takes < 1 ms [A]. The save commit took p95 8–20 ms on the emulators (Phase 5), and 3.5 ms on the owner's phone (Phase 29a; LLD U6), and runs while a 300 ms reaction animation plays. The encode before it took p95 12–22 ms warm, and 30 ms on the first tap after a cold start (U5), so the codec is warmed while loading. No cheap phone was measured (PRD Q13; BUILD-PLAN K48) |
| Frame time in the haggle, auction and reveal | **p95 ≤ 33 ms** (never below 30 fps); aim for 16.7 ms | F20 AC3 | Shapes are cached as textures, and nothing is allocated per frame (§4.10). The dev menu shows, *since Phase 11,* the p95 of the render's own time on the CPU (act and draw) over the last 300 frames drawn (`core.app.FrameTimes`). That's a lower bound: the whole frame adds the GPU and the buffer swap, measured in Phase 29a: p95 17 ms in all three on the owner's phone, and 33.3 ms on `LowEnd_A9`, 30 fps exactly. *The auction, Phase 16, on `LowEnd_A9`:* between frames p95 19–22 ms compiled (the CPU's part 1.6–2.8 ms), the same pace as an empty screen there (LLD U11) |
| Cold start → first screen | **p95 ≤ 4 s** [A] | F1 AC3 (first offer within 30 s) | A stopwatch on the test phone |
| Loading the save at launch | **≤ 100 ms** | F15 | ≤ 50 KB to parse: p95 16 ms on `LowEnd_A9` (Phase 5) |
| Commit of a deal, bid, scrap, loan or upgrade | Finishes **before** its result is shown | F15 AC2; §7.10 of the PRD | §3.2 |

### 0.5 How long it may be down

| Part | May it be down? | What the player sees |
|---|---|---|
| **The game** | **Never** — everything it needs is on the phone (F20) | — |
| A bad release | It can't be rolled back on Play: the fix is a new upload plus review, hours to days (from memory) | Hence staged rollouts and the release checklist (§10) |
| Privacy policy page (GitHub Pages) | Hours, rarely | Settings → Privacy policy fails to load in the browser. Old builds link to the same URL forever (§6) |
| *Later:* AdMob | Any time | "No ad right now" — nothing lost (DR32) |
| *Later:* Google Play billing | Any time | "Can't reach Google Play", or "Payment pending" (DR38) |
| Gmail, Forms | Any time | A report waits in the player's email outbox; a waitlist sign-up fails |

### 0.6 What may be stale, and what must never be

| May be stale | By how much | Must never be stale |
|---|---|---|
| *Later:* ad availability | Per request | **The save.** Every committed action is on disk before its result is shown (F15 AC2) |
| *Later:* product names and prices | Fetched when the shop opens | **The ad gate:** adult + consent + current notice version, read at every ad offer (DR30) |
| *Later:* owned items | Until the next successful launch check; refunds re-lock then (DR38) | **The daily ad count**, across clock changes (DR33) |
| Android vitals | About a day (from memory) | **A consent withdrawal** — it takes effect at once (DR34) |
| Share my stats | A snapshot when sent | **The permission allowlist**, checked at every build (CR13) |
| Today's special | One calendar day | — |

---

## 1. The stack

### 1.1 Your defaults, argued

| Default | Verdict | Why it doesn't fit this app |
|---|---|---|
| **Expo (React Native) + TypeScript** | **No** | Expo's three big wins are cloud iOS builds, over-the-air updates, and a managed native layer. The first two are things this product refuses: Android only (PRD §5), and no over-the-air content (§5 Dropped; v1 has no internet permission, CR13).<br><br>The game is a continuously animated scene — faces whose brows and mouth carry the mood, the gunny-bag reveal, later dust peeling off. It's drawn "from shapes in code" (IDEA D2) at 60 fps on 2–3 GB phones (F20). React Native would need a GL or Skia view and a JS runtime on top.<br><br>And libGDX is already decided [F] (IDEA §6), with the owner's own Java engine to reuse (Q11) |
| **Expo Router** | **No** | There are no URLs or deep links in v1 (§7). Screens are game states with custom back behaviour (F15 AC6), not routes |
| **TanStack Query** | **No** | There is no server state: 0 requests (§0.2) |
| **Supabase** | **No** | No server and no accounts, ever (PRD §5 "Online"; ₹0 running cost). Its free projects also pause after a week without activity, and only 2 can be active [T22] — and a single-player offline game generates no activity |
| **Sentry** | **No** | Crash SDKs are on the PRD's Never list (§8.5). Data safety must say "No data collected" (CR14), and v1 can't reach the internet (CR13). Android vitals plus the opt-in crash note replace it (F19, H5-3). Its free Developer plan is limited to one user [T23]; error quota from memory: 5,000 a month |
| **EAS Build** | **No** | Local Gradle builds are free, unlimited and need no queue. EAS Free gives 15 Android builds a month on a low-priority queue [T24], and iOS isn't planned |
| **EAS Update** | **No** | Over-the-air code is the exact risk Hardening dropped (H1-3): a hijacked account could push anything to every player overnight. It also needs the internet. Its free tier covers updates to 1,000 monthly users [T24] |
| **RevenueCat** (your tool list) | **No** | Its price isn't the problem: free up to $2,500 a month in tracked revenue, then 1% [T25]. The problem is a third company receiving purchase data and an app user ID — a new row in the data table — to manage two cosmetic products. Play Billing directly is enough (§9) |

**What would change my mind:** wanting iOS built from Windows (Expo), cross-device accounts (Supabase), or live content (EAS Update). Each of those is a PRD change first.

**The close alternative, and the tiebreaker.** Native Android — Kotlin with Jetpack Compose and Canvas — is the strongest alternative, and in two ways it beats libGDX:
- It shapes Tamil and Devanagari script for free — Q10's native-script menus would cost almost nothing.
- Android's screen reader (TalkBack) can read a Compose UI; it can't read a libGDX game screen.

**Tiebreaker:** libGDX is already decided [F]; the owner's engine is Java and libGDX (Q11); and libGDX's desktop window runs the whole game on the PC for fast iteration and the haggle lab. **It would flip if** Q10 becomes "yes" or screen-reader support becomes a requirement (§11, decision 1).

**Also considered:**
- **Godot 4:** editor-based, its own scripting language; can't reuse the owner's Java.
- **Flutter + Flame:** Dart; good UI; same reuse problem.
- **Unity:** heavier runtime, and licensing churn (from memory).

All three lose on reuse, and on a decision already made.

### 1.2 What we use

Every row costs **₹0 at 1,000 players**: nothing here charges per player.

| Layer | Choice and version (2026-11-24) | Why — traces to | Free-tier limit, and what happens past it |
|---|---|---|---|
| Engine | **libGDX 1.14.2**, the latest release (2026-06-05) [T1][T2]. Since 1.13.0 it supports Android's predictive back [T4], but its callback asks for no frame, so the game routes back itself (TD-35); and since 1.13.5 its minimum Android is 21 [T4]; its Android libraries are aligned for 16 KB memory pages (RESEARCH S27) | IDEA §6 [F]; CR9; F15 AC6; F20 | Apache-2.0 — no limits |
| Project layout | **Written by hand from gdx-liftoff's template** (v1.14.2.4 [T3]). Same shape: `core`, `android`, `lwjgl3`, plus libGDX's native-library unpacking step | Liftoff only runs as a click-through window app; it has no command-line mode [T33]. The hand-written build runs entirely from the command line and is checked into git (TD-21) | Free |
| Gradle | **8.14.9**, through the Gradle wrapper, with the download's SHA-256 pinned in `gradle-wrapper.properties` | The newest 8.x release (2026-12-10) [T30]: 8.14.8's patch for two vulnerabilities, neither of which reaches this build (Groovy scripts, no repository content filter; *Phase 15a, the owner's yes 2026-12-19*); AGP 8.13 needs Gradle 8.13 or newer [T8]. With the wrapper, nobody installs Gradle by hand; the checksum blocks a tampered download | Free |
| Language | **Java**, compiled for Java 8 (`--release 8`) in every module that ships | One language for the game, the logic, the simulator and the tests; the owner's engine is Java (Q11). `--release 8` stops code from calling Java 9+ APIs that Android 7 doesn't have — crash-safety on the oldest supported phones (F20 AC6). It doesn't stop Java 8 APIs that Android 7 lacks (`java.nio.file`, `String.join` and others); the Android 7 API test does (§4.11). Cheap to raise later | — |
| Build JDK | **JDK 17 or newer** [T5][T8]. Verified on the owner's PC with Oracle JDK 17.0.11, the `java` on PATH. Android Studio's bundled JDK 21.0.9 is also there (TD-22) | Gradle 8.10+ and the Android plugin need JDK 17 or newer [T5][T8]. Liftoff's "21 recommended" is a preference, not a requirement | Free |
| Android Gradle plugin (AGP) | **8.13.2** — maximum API level 36.1; needs Gradle 8.13 and JDK 17 [T8] | **Liftoff's default is 8.9.3 [T6], and AGP 8.9 supports API 35 at most [T7].** Play has required API 36 since 31 Aug 2026 [T10]. AGP 9.5 (Oct 2026, up to API 37 [T9]) is a major version that libGDX's templates haven't adopted — TD-08 | Free |
| SDK levels | **compileSdk 36 · targetSdk 36 · minSdk 24** | target: Play's requirement [T10], CR9. min: PRD F20 (Android 7.0); also exactly what the ads SDK needs from 25.5.0 [T17]; liftoff's default is 21 [T3] | — |
| UI | scene2d.ui (part of libGDX), with **styles built in code** — no Skin JSON | Skin JSON is loaded by reflection, which release-build code shrinking can break. Building in code also matches D2 | — |
| Art | Shapes drawn in code on the CPU (`core.art`), every edge a one-pixel ramp, at the screen's density, then kept as textures (TD-40). Faces and items come from "kits"; each customer is drawn once, when they arrive | IDEA D2; F20 (smooth on 2–3 GB phones) | — |
| Fonts and icons | **Rubik** 400 and 700, with a ₹ of our own, for all text since *Phase 30k* (TD-42), and **Rozha One**, painted, for the game's name. Both are SIL OFL. They're baked at build time into distance-field atlases, one per face, which draw every size of DESIGN.md's type scale at every text-size step (S, M, L, XL) and density (TD-36). **The files are pinned:** Rubik 1.100 as `docs/design/rupee.py` cuts it down and adds the ₹ to it, and Rozha One from `github.com/google/fonts`. They live in `content/fonts/` with their licences, `content/fonts/SHA256SUMS` pins them, and the baker refuses a font that doesn't match its pin (Phase 6).<br>**The character set:** Latin, ₹, curly quotes, …, the en dash and the minus sign.<br>**Material Symbols** (Apache-2.0): only the glyphs we use (pause, add, remove, the coin, info, error, the back arrow, the gear, and sound on and off, *Phase 23*; DESIGN §2.5 has the list), through the same distance-field baker (LLD U20).<br>**Replaces Noto Sans** (TD-26) | DESIGN.md §2.2, §2.5; L-11 (no FreeType at runtime); F13 AC3; CR6 | — |
| Sound | Nine CC0 effects from Kenney's "RPG Audio" (*Phase 23*), and fifteen of the game's own, made by `docs/design/sounds.py` with numpy and ffmpeg, both on the owner's PC and neither needed by the build (*Phase 30f*). All are OGG, played by libGDX `Sound`. They're pinned by SHA-256 in `content/sounds/`, as the fonts are; `:tools:copySounds` checks each one and its size (400 KB for all) and copies it to `assets/sfx/` before every build. **They load once the first screen has its drawings,** in `SoundId`'s order, the haggle's first: loading all 24 at once held the first face up by about 2.5 s on a slow emulator | F14, CR6 | — |
| Content | CSV and JSON in git → a build-time validator → JSON assets (§4.4) | IDEA D3; F13 AC1; DR24 | — |
| Android library | **AndroidX Core 1.17.0** — libGDX's Android backend already brings it in (verified 2026-11-24). The game uses its FileProvider (*Phase 21*), so `android/build.gradle` names it at the version libGDX brings; nothing new ships. It adds one app-private permission (TD-24) | F12, F18 — sharing without any storage permission | Apache-2.0 |
| Tests | **JUnit 5.14.5**, the newest 5.x [T31] (*from 5.14.4 in Phase 19a, the owner's yes 2026-12-22*) — used only in tests, never shipped. JUnit 6 exists but needs Java 17 | Unit tests, migration tests, guards | EPL-2.0, test-only (L-11) |
| Simulator | A plain Java program in the `sim` module, running the real `logic` | DR11, F11 AC4, F7 AC5, Check 3 | — |
| Desktop dev window | libGDX's LWJGL3 desktop backend — for development only, never shipped | Fast iteration on Windows; the haggle lab | — |
| Source control | The existing private GitHub repo | — | Free |
| CI | **None hosted in v1.** A versioned pre-push hook, `.githooks/pre-push`, runs `./gradlew check :android:assembleDebug` on every push; it's switched on once per clone with `git config core.hooksPath .githooks` (LLD §8) | The guards run inside the Gradle build itself, so they hold on any machine. GitHub Actions is optional later; its free allowance for private repos is now counted in money, not minutes — check it before relying on it [T21] | — |
| Web hosting | **GitHub Pages** (rameshkumark24.github.io): the privacy policy, notice pages, app-ads.txt and the waitlist page | CR15, CR21, CR25; already owned | Site ≤ 1 GB; **100 GB a month bandwidth (soft)**; 10 builds an hour (soft); deploys time out after 10 minutes [T19]. Past a soft limit, GitHub may ask us to reduce use. **Not for e-commerce or commercial transactions** [T19] — policy and notice pages are fine |
| Distribution | **Google Play** (personal account, already paid) | IDEA §9 | $25, already paid |
| Crash data | **Android vitals** in Play Console | H5-3 | Free |
| Waitlist, support, requests log | Google Forms, Gmail, Sheets — on the owner's own Google account (PRD CR12, decided 2026-11-25; it was the game's own account) | H2-10, H2-11 | **Gmail: more than 500 recipients in one email, or more than 500 emails in a day, hits the sending limit** [T20] — see §12 |
| *Later:* ads | Google Mobile Ads SDK: Legacy **25.5.0** (2026-09-17, minimum Android API 24) [T17], or the Next-Gen SDK [T18] — chosen at Milestone 4 (TD-16) | Milestone 4; CR19–CR27 | Free; it earns. AdMob pays out at $100 (Business verdict B15) |
| *Later:* purchases | **Play Billing Library 9.x** — 9.1.0 is the latest (2026-06-18) [T14]. Version 8 is deprecated for new apps and updates from 31 Aug 2027 [T15] | CR29; purchases ship right after G3, ≈ May 2027 at the earliest (PRD Q19) | 15% service fee on purchases (RESEARCH L-7) |
| *Later:* notifications | Android's AlarmManager, scheduled on the phone — no push service | DR39, H1-9 | Free |

### 1.3 Platforms, and the machine you have

**v1 ships on Android only** (PRD §5: iOS isn't planned). Everything below runs on the owner's Windows 11 PC.

| Step | How |
|---|---|
| **Already on the owner's PC** (checked 2026-11-24) | • Android Studio 2025.3, with its bundled JDK 21.0.9<br>• Oracle JDK 17.0.11, on PATH<br>• Android SDK: platforms 35, 36, 36.1; Build-Tools 34–36.1; platform-tools (adb); emulator 36.4.10, using Windows' hypervisor (WHPX), which reports "installed and usable"<br>• Two virtual devices: **Medium_Phone_API_36.1** (Google Play image) and **LowEnd_A9** (API 28) |
| **Downloaded for the empty project**, with the owner's yes | Gradle 8.14.8, and the build's dependencies: AGP 8.13.2, libGDX 1.14.2, JUnit 5.14.4. Nothing was installed system-wide |
| **Create** | Written by hand (TD-21). Every command that works is in `CLAUDE.md` → Commands |
| **Run while building** | `gradlew lwjgl3:run` — the whole game in a desktop window; the fastest loop. Verified in Phase 4 (CLAUDE.md) |
| **Run on a phone** | USB debugging on, then `gradlew android:installDebug` or Run in Android Studio. **Verified 2026-12-13** (Phase 12) on the owner's phone, a vivo V2307 with Android 15; the commands are in CLAUDE.md (*doc check 9*) |
| **Run on emulators** | **Verified:** Medium_Phone_API_36.1, started from the command line (CLAUDE.md). **LowEnd_A9** (API 28), in use since Phase 5 (*doc check 9*).<br>**Android7_API24** (API 24), the oldest Android we support, since Phase 28 (TD-23) |
| **Test** | • `gradlew check`: compiler lint, Android Lint, unit tests, the guards (the backup rules' since Phase 25) and the content validator; migration fixtures as they arrive<br>• Screen states for screenshots: save files, made for each proof and kept out of git so far (the `fixtures/screens/` folder isn't built: LLD §7.3; *doc check 9*), installed on a debug build through `run-as` (LLD §7.3; the commands are in CLAUDE.md since Phase 5)<br>• `gradlew sim:run`: the simulator's four reports, in `sim/reports/` (§2.3)<br>• A screenshot to prove any screen: `adb exec-out screencap -p > shots/<name>.png` (CLAUDE.md)<br>• Maestro, to tap through screens: later, with the owner's yes, once there are screens (decided 2026-11-24)<br>• The PRD's acceptance criteria, by hand, on the phone at each milestone |
| **Ship** | `gradlew android:bundleRelease` → an Android App Bundle (AAB) signed with the upload key → Play Console: internal testing → closed testing (14 days) → production, as a staged rollout.<br>**The release build (Phase 7, 2026-12-09):**<br>• **The upload key** is the owner's (made with the JDK's `keytool`, Phase 2): `bazaarboss-upload.jks`, alias `upload`, in `keys\` in the owner's home folder, backed up twice, never in git (CR11).<br>• **The signing config** reads `keys\bazaarboss-upload.properties` in the same folder (or `-Pbazaarboss.uploadKey=<path>`), which the owner writes and the agent never opens: `storeFile` (forward slashes), `storePassword`, `keyAlias=upload`, `keyPassword` (a PKCS12 keystore has one password, so both are the same). The build never prints a value from it. With no file, the release build is unsigned and says so (`Release: UNSIGNED…`); with a file that lacks a field, names a missing keystore, or was saved as `.properties.txt`, the release build stops and says which.<br>• **R8** shrinks code and resources (`minifyEnabled`, `shrinkResources`, `proguard-android-optimize.txt`). `android/proguard-rules.pro` keeps scene2d and every libGDX class's no-argument constructor, because scene2d's actions are made by reflection; our own code needs no rules (§4.5). Only a release build tests them (SV-1).<br>• **Checked:** the R8 APK is 1.69 MB and the bundle 1.63 MB; `aapt2 dump permissions` lists only AndroidX's app-private permission (*and `VIBRATE` since Phase 23; that APK is 1,950,655 bytes*); `zipalign -c -P 16` passes every `libgdx.so` (16 KB pages, ST-4); the R8 build, signed for the emulator with the SDK's debug key, played the slice, was killed twice and resumed.<br>• **Signed with the upload key (2026-12-09):** `Release: signed with the upload key named in …`; the APK (`apksigner verify --print-certs`) and the bundle (`keytool -printcert -jarfile`) carry the upload certificate, SHA-256 `3a44b429…bcea77380`, which Play Console shows under App integrity once the first bundle is up. The upload-signed APK played, was killed and resumed on the emulator.<br>• **Testing a password without showing it:** `keytool -list` accepts a blank password on a PKCS12 keystore (it lists the certificate and only warns that integrity wasn't checked), and `-certreq` exits 0 even after refusing three blanks. So `keys\check-upload-key.bat`, beside the key and outside git, asks the key to sign a throwaway request into a temporary file and looks for it: only the right password makes one.<br>• Every upload needs a higher `versionCode` than the last; the first internal-track bundle uses 1.<br>The Play Console forms were submitted on 2026-12-10 (Phase 7). Still missing: the final store listing's images, in Phase 30 (*doc check 9*).<br><br>No Mac and no paid plan are needed |
| **iOS** | **Not possible from this machine.** libGDX's iOS route needs a Mac with Xcode (from memory). Apple's $99 a year is pre-approved only if iOS ships, and it isn't planned |

---

## 2. The shape

### 2.1 Where each thing runs

| On the phone | On Google's servers (the owner configures them) | On GitHub Pages | On the owner's PC, at build time |
|---|---|---|---|
| **The whole game:**<br>• rules, content and saves<br>• settings and crash notes<br>• sharing, reports, the privacy link<br>• *later:* the age gate, consent, ad cap and owned items | • Android vitals; Play review; the closed-test tester list<br>• *later:* AdMob's console rules<br>• *later:* the product list and prices in Play Console; whether a purchase is paid | Static pages only: the privacy policy, notices, app-ads.txt, the waitlist page | • the content validator, font baking<br>• the manifest and backup-rule guards<br>• tests and the simulator<br>• signing the release |

**There is no server of ours, and none is added** (H4). Anything ever shared between players needs a server and a redesign first (H4-19).

### 2.2 What the phone must never decide

Hardening's rule of thumb (H4) applies. If getting around a rule only changes the cheater's own single-player game, the rule lives on the phone. If it touches money, children, the law or other people, it lives with Google wherever Google offers that — otherwise it's an accepted risk (H5).

| Rule | Who decides | Why the phone can't | Traces to |
|---|---|---|---|
| The real-money price of anything | Google Play — the product's price as Play formats it | A modified app could show any number | DR37, CR31 |
| Which products exist | Play Console's product list | A product missing there can't be bought at all | CR31, H4-8 |
| Whether a payment has cleared | Play Billing's purchase state. PENDING never grants anything | — | DR38 |
| Which ad categories and ratings may show | AdMob's console (and also the code) | A modified app could strip the code setting | CR23, H1-7 |
| Whether the app may use the network, or any permission | The build: the allowlist guard (§4.11), and Android itself | Android blocks network use without the permission | CR13, H4-1 |
| Whether a build contains real ad IDs | The build: only the release variant gets them, and they're kept out of git. Play's tester tracks get release builds, so at M4 testers' phones are registered as AdMob test devices (TD-32) | — | CR18, CR24, H4-4 |
| What the privacy policy says | The data table (PRD §8.5), written by the owner | — | CR15 |

**What the phone does decide, knowingly** (accepted risks):
- in-game cash, prices, limits, timers and saves (H5-1)
- the age gate and the consent record (H5-6, H5-7)
- the purchase check, for cracked apps (H5-11)

### 2.3 The modules

| Module | What it is | May depend on | Ships? |
|---|---|---|---|
| `logic` | **Pure Java.** The model, the commands (§5.2), the haggle, auction, day and economy rules, `Rng`, `Money`, `IndianNumberFormat`, the `Clock` interface, the save codec and its migrations, and the content model | **Only** libGDX's pure-Java JSON utilities (`com.badlogic.gdx.utils.Json*`). A unit test fails the build if `logic` imports anything else from libGDX | Yes |
| `core` | The libGDX game: screens, scene2d UI, shape kits, sound, `BackDispatcher` (from Phase 7), `SaveWriter`, and the `PlatformServices` interface | `logic`, libGDX | Yes |
| `android` | `AndroidLauncher`, the `PlatformServices` implementation (share, email, browser, cache folder, versions), FileProvider, the manifest, the backup rules, the crash handler. *Later:* the ads and billing adapters | `core`, AndroidX Core | Yes |
| `lwjgl3` | The desktop launcher, with a stub `PlatformServices` that logs instead of sharing | `core`, `devtools` | No — development only |
| `devtools` | The dev menu, the haggle lab, the face sheet, the item sheet (Phase 15), the golden replays, the text test and the screen-fixture loader (not built yet) | `core` | No — plugged in only by `android/src/debug` and `lwjgl3`, so release builds can't contain it (PRD §6; LLD L-1) |
| `sim` | The simulator and haggle-lab batch runs; writes CSV reports | `logic` | No |
| `tools` | The content validator and builder, the font baker (FreeType runs here, at build time only), and the repo's guards | `logic`, libGDX, gdx-freetype (desktop) | No |

**Package:** `io.github.rameshkumark24.bazaarboss.*` — the same as the permanent app ID (§11).

**As built (2026-12-06):** every module. `sim` arrived with Phase 9: the bot tournament (DR11), run by `./gradlew sim:run`, its report in `sim/reports/bot-tournament.csv`, and its gate in `check`. Phase 18 added the buy-to-scrap bot (HE-2) to the same run, with `sim/reports/buy-to-scrap.csv`; Phase 20 the lots' prices and whole market days (F11 AC4), with `lot-prices.csv` and `market-days.csv`; K31's fix the minutes of play to the shop (F7 AC5) (*written here by doc check 9*). Phase 6 made LLD L-2's two moves: `core`'s code is under `io.github.rameshkumark24.bazaarboss.core.*`, and `assets/` is generated by `tools` and wired into `android` and `lwjgl3`. Packages inside `logic` and `core` are split by feature (LLD §1).

---

## 3. The components

### 3.1 Every part, and what calls what

Dashed parts arrive later: purchases right after G3, and ads at Milestone 4 only if installs pass about 3,000 a month (PRD Q19). Here is what the template's boxes become in this app:
- **The API and the database:** there are none. The "API" is the in-process logic API (§5.2), and the "database" is files on the phone.
- **Cache:** `cache/share/`.
- **Background jobs:** the SaveWriter thread, the art worker (*Phase 11:* one daemon thread that draws a customer's faces, and *since Phase 15* items, as plain Java canvases, never GL or game state; *since Phase 21* it also writes a deal card's PNG and deletes the old ones), plus Android's own Backup Manager.
- **Push:** none, ever. Notifications are scheduled on the phone (DR39).

```mermaid
flowchart TB
  subgraph PHONE["Player's phone - Android 7.0 and later"]
    subgraph APP["Bazaar Boss app - one process - no INTERNET permission in v1"]
      LAUNCH["AndroidLauncher<br/>activity, back key, crash handler"]
      CORE["core - libGDX<br/>screens, scene2d UI, shape-kit art, sound"]
      LOGIC["logic - pure Java<br/>haggle, auction, day, economy, Rng, Money"]
      WRITER["SaveWriter<br/>one background thread"]
      ASSETS[("assets, read-only<br/>content pack, strings, fonts, sounds")]
      SAVE[("files/save<br/>game.json, bak1, bak2")]
      PREFS[("shared_prefs<br/>bb-settings")]
      CRASH[("files/crash<br/>up to 3 notes")]
      SHARE[("cache/share<br/>deal card PNG")]
      FP["FileProvider<br/>exposes cache/share only"]
      COMP[("shared_prefs bb-compliance<br/>never backed up")]:::later
      ADS["Google Mobile Ads SDK"]:::later
      BILL["Play Billing Library 9"]:::later
    end
    SHEET["Android share sheet"]
    MAIL["Email app"]
    WEB["Browser"]
    BACKUP["Android Backup Manager"]
    PLAYAPP["Play Store app"]:::later
  end
  subgraph GOOGLE["Google services"]
    DRIVE[("Player's own Google Drive<br/>Auto Backup copy")]
    CONSOLE["Play Console<br/>vitals, testers, listing, products"]
    INBOX["Owner's own Gmail, Forms, Sheets (CR12)<br/>support inbox, waitlist, requests log"]
    ADMOB["AdMob"]:::later
    PLAYBILLING["Google Play billing"]:::later
  end
  PAGES["GitHub Pages<br/>privacy policy, notices, app-ads.txt, waitlist page"]
  PC["Owner's PC at build time<br/>validator, font baker, guards, tests, simulator"]

  LAUNCH --> CORE
  CORE -->|command| LOGIC
  LOGIC -->|new state and a view| CORE
  CORE -->|serialized state| WRITER
  WRITER -->|tmp, fsync, rename| SAVE
  CORE --> ASSETS
  CORE --> PREFS
  LAUNCH -->|on crash| CRASH
  CORE -->|render PNG| SHARE
  SHARE --- FP
  FP -->|content URI with read grant| SHEET
  CORE -->|mailto intent| MAIL
  CORE -->|https intent| WEB
  WEB --> PAGES
  MAIL -->|only if the player presses send| INBOX
  BACKUP -->|saves and settings only| DRIVE
  PC -->|signed app bundle| CONSOLE
  PC -->|git push| PAGES
  CORE -.->|age and consent gate| COMP
  CORE -.->|only after the gate| ADS
  ADS -.-> ADMOB
  ADMOB -.->|crawls app-ads.txt| PAGES
  CORE -.-> BILL
  BILL -.-> PLAYAPP
  PLAYAPP -.-> PLAYBILLING
  classDef later stroke-dasharray: 5 5
```

### 3.2 The core loop — one haggle round

```mermaid
sequenceDiagram
  autonumber
  actor P as Player
  participant UI as core HaggleScreen (render thread)
  participant L as logic Game (HaggleCommands, HaggleRules)
  participant W as SaveWriter (background thread)
  participant F as Phone storage
  P->>UI: slide to ₹350, tap Offer
  UI->>L: offer(turn, 350)
  L->>W: commit(seq, bytes) through SaveSink, encoded on the render thread
  L-->>UI: HaggleStep (counter ₹420, mood Annoyed, reason), held by TapGuard
  W->>F: write game.json.tmp, fsync, rename over game.json
  F-->>W: ok
  W-->>UI: committed up to seq (posted back to the render thread)
  UI-->>P: counter ₹420, "Annoyed. You barely moved.", patience 3 of 5
  Note over UI,F: The reply is revealed only after the commit.<br/>If the app dies first, the next launch shows the round before the offer: done once, or not at all.
  opt the commit fails because storage is full
    W-->>UI: failed
    UI-->>P: "Couldn't save. Phone storage is full." Play goes on, and the next commit retries
  end
```

### 3.3 Payment (purchases, right after G3: ≈ May 2027 at the earliest)

```mermaid
sequenceDiagram
  autonumber
  actor P as Player
  participant S as core Shop screen
  participant B as Play Billing Library
  participant G as Play Store app and Google Play
  participant W as SaveWriter
  S->>B: queryProductDetails(dealer_pack, theme ids)
  B->>G: request
  G-->>S: names and formatted prices, as Play gives them
  P->>S: tap Dealer Pack
  S->>W: commit (save before leaving the game)
  S->>B: launchBillingFlow(dealer_pack)
  B->>G: Play's purchase sheet
  P->>G: pay by card or UPI
  alt PURCHASED
    G-->>B: onPurchasesUpdated(PURCHASED, token)
    B-->>S: purchase
    S->>W: commit owned items plus dealer_pack (cosmetic only)
    S->>B: acknowledgePurchase(token)
    S-->>P: the theme unlocks
  else PENDING, for example UPI
    G-->>S: PENDING
    S-->>P: "Payment pending" - nothing granted
  else cancelled or failed
    G-->>S: cancelled or error
    S-->>P: back in the shop, nothing changed
  end
  Note over S,G: At every launch: queryPurchasesAsync for one-time products. Owned means what Play returns.<br/>A pending purchase that completed is granted and acknowledged. A refunded one is re-locked.
```

### 3.4 Rewarded ad (Milestone 4, only if installs pass about 3,000 a month)

```mermaid
sequenceDiagram
  autonumber
  actor P as Player
  participant UI as core Auction screen
  participant Gate as AdGate (compliance record)
  participant A as Google Mobile Ads SDK
  participant W as SaveWriter
  P->>UI: tap "Watch an ad: extra peek"
  UI->>Gate: may this player see an ad?
  alt never asked
    UI-->>P: age screen, then for 18+ the notice: Allow and watch, or Not now
  else under 18 or no answer
    Gate-->>UI: no
    UI-->>P: Periyappa's tip instead, once a day
  else adult, consented, current notice, under 12 ads today
    Gate-->>UI: yes
    UI->>A: initialize (first time only), then load a rewarded ad
    A-->>UI: loaded, or failed: "No ad right now"
    UI->>W: commit the state with a pending-ad nonce (save before the ad)
    UI->>A: show
    A-->>UI: onUserEarnedReward
    UI->>UI: apply the reward once, only if the nonce matches, then clear it
    UI->>W: commit
    A-->>UI: dismissed
  end
```

### 3.5 What runs while the player waits, and what runs in the background

| While the player waits | Why |
|---|---|
| One logic step (well under 1 ms [A]) | The game is the logic |
| The save commit, hidden under a reaction animation | Exactly-once: the result shows only after the commit (PRD §7.10) |
| Loading the content pack and the save at launch (≤ 1–2 s on a cheap phone [A]) | Resume exactly where the player left off (F15) |
| *Later:* product details when the shop opens; an ad load after the tap | Prices come from Play (DR37). Ads load only when the player wants one — no ad requests otherwise |

| In the background | Run by | Why it's not in the foreground |
|---|---|---|
| Writing the save file | The SaveWriter thread: a single thread, so commits stay in order | File writes and fsync must never block a frame (F20) |
| Rotating the backups (at each day end, and after a load that found something new) | The SaveWriter thread | Day-level checkpoints are what PRD F15 AC3 restores from |
| Cleaning the share cache | At launch, on the art worker (*Phase 21, `core.share.Sharing`; doc check 10: it said the SaveWriter thread*) | Temporary files never pile up |
| Drawing a customer's five faces as they arrive (*Phase 11*), and an item the first time a screen shows it (*Phase 15*) | The art worker, one daemon thread (`core.ui.style.ArtWorker`, for `FaceTextures` and `ItemTextures`); the textures are made on the render thread | A face costs 8–33 ms on `LowEnd_A9`: drawn mid-haggle, it would drop frames (§4.10). An item at 72 dp is about half a face's pixels |
| Sharing a deal (*Phase 21*) | The art worker draws the item and writes the PNG; the render thread draws the card once, off screen | On this PC the PNG takes 84–131 ms and the card 31–45 ms (240 ms the first time). From the tap to the share sheet: 0.4 s on `Medium_Phone_API_36.1` |
| The Auto Backup to Drive | **Android itself:** every 24+ hours, when the phone is idle, on Wi-Fi (unless the player opted otherwise) [T12] | It's Android's job; we only supply the rules (§4.11) |
| *Later:* local notification alarms | AlarmManager | DR39 |
| **No queue, no scheduled job, no webhook** | — | No server exists. Play's real-time purchase notifications need a server, so we don't use them (H5-11) |

---

## 4. The data model

### 4.1 The shape: local-first documents

| Store | What | Why this shape |
|---|---|---|
| **The save document** | One versioned JSON document per game: `game.json` plus two backups | **One player, one phone, no sync.** The whole state is ≤ 50 KB (§0.3). Writing the whole document atomically for every action gives exactly-once for free (PRD §7.10): the file is either the old state or the new one, never half of each |
| **The content pack** | Read-only JSON shipped inside the app | Content ships only in app updates (H1-3) |
| **Two key-value stores** | Settings; *later* the compliance record (never backed up) and owned items | Small, independent of the game's progress, with different backup rules (H1-10) |
| **Crash notes** | Up to 3 text files | F19 |

**Rejected:**
- **SQLite / Room:** relational power we'd never use — no joins and no queries beyond in-memory filters (§4.9). It adds Android-only code, and the desktop simulator must run the same rules (DR11).
- **An event log:** exactly-once is already guaranteed by atomic commits. A log also grows forever, the opposite of "data per user" staying flat (§0.3), and migrating events is harder than migrating one document.
- **Preferences for the save:** many keys can't change together atomically.

### 4.2 Types for anything a human counts

| What | Type | Never |
|---|---|---|
| **Money** | `long`, in **whole rupees** — ₹1 = 1. There are no paise anywhere [A]. Arithmetic uses `Math.addExact` / `multiplyExact`, so an overflow is a loud bug, not a wrong number | `float`, `double`, formatted strings |
| Percentages, shares, chances | `int` in **basis points**: 1 bp = 0.01%, so −10% = 1,000 bp and a 25% fake chance = 2,500 | Floats |
| Price rounding | `Money.applyBp()` with half-up rounding, then `Money.toBazaarStep()`. The step table lives in content [A] — e.g. ≥ ₹100 rounds to ₹5, ≥ ₹1,000 rounds to ₹10 | Ad-hoc rounding |
| In-game time | `int dayNumber` (starts at 1), `int round` | — |
| A moment in real time | `long` epoch milliseconds, UTC, from the injected `Clock` | Naive date strings |
| A calendar day | `long localEpochDay` = `floorDiv(utcMs + zoneOffsetMs, 86_400_000)`, using the phone's time zone at that moment | `java.time` — missing on Android 7.x without desugaring |
| Durations (play time, auction countdown) | `long` milliseconds from a **monotonic** clock (`System.nanoTime()`), counted only while the game is in the foreground, and play time only within 60 s of the last tap (MS-4; `records.PlayClock`, *Phase 21*) | `Gdx.graphics.getDeltaTime()` — a float |
| IDs in content | `String` matching `^[a-z][a-z0-9_]{1,39}$`. **Permanent**: never renamed, reused or deleted — retired content gets `hidden: true` (§6) | — |
| IDs of instances in a save | `long` from the save's `nextId` counter: monotonic, unique within the save, never reused | Random UUIDs — they'd be identifiers we don't need |
| Enums | Their stable lowercase names as strings | Ordinal numbers |
| JSON numbers | Integers only. libGDX's JsonReader parses integers with `Long.parseLong`, without a detour through `double` [T28] | Decimal points in a save |
| Text made from numbers and dates | Our own `IndianNumberFormat`, and one fixed English date format. Any `String.format`, `toLowerCase` or `toUpperCase` takes `Locale.ROOT`. A test runs them under `mr-IN`, `bn-IN`, `ur-IN`, `ar-EG` and `tr-TR` (TD-29) | The phone's locale: it gives digits the font can't draw, and Turkish lowercasing breaks enum names |

### 4.3 Determinism

The simulator must predict the phone (Check 3, DR11), so the logic gives the same result on every machine:
- **Integer arithmetic only** (§4.2).
- **Our own random-number generator** (xoroshiro128\*\*, about 20 lines, public-domain algorithm). Its 2-long state is stored in the save. It's seeded once per new game from `SecureRandom`; the simulator seeds it explicitly.
- **No `HashMap` or `HashSet` iteration** in the logic. Iteration order can differ between Android's runtime and the desktop JDK. Use sorted lists or `TreeMap` when iterating; hash maps are only for lookups.
- **No wall clock inside the logic.** Time comes from the `Clock` interface, so tests and the simulator can fake it.

### 4.4 The content pack (read-only)

**Pipeline:**
1. The sources live in git: `content/strings.csv` (columns `id | en | tanglish | hinglish | max_len | note` — IDEA D3), `content/*.json` (items, customers and so on), and `content/banned/*.txt`.
2. `tools:validateContent` checks them, as part of `check` and before every release bundle (§4.11).
3. `tools:buildContent` writes `assets/content/pack.json` and `assets/strings/{en,tanglish,hinglish}.json`.
4. At runtime, only the chosen voice plus English (the fallback) are loaded (§12). The voice picker reads each voice's table once, for its one sample line, and keeps only that line (*Phase 22*).
5. **Credits & licences** (*Phase 22*) is content too, but not `strings.csv`'s: `content/licences/credits.json` lists each font, icon set and library, with the licence texts as files beside it. Names and licences are shown as their owners wrote them, in every voice, so the copy rules (no em dash, max_len, three voices) don't apply; the baked font's characters do. `tools` checks it and writes `assets/licences/credits.json`, 20 KB, which `core` reads only when the page opens.
6. The CSV's own rules (line pairs about a customer, ID families, the "Spoken" note, max_len at the longest fill, and the two rule sets) are TD-39.

| Entity | Fields — type — empty? | Notes |
|---|---|---|
| `ContentPack` | `contentVersion` int · `categories`, `clues`, `items`, `personalities`, `customerTypes`, `regulars`, `rivals`, `teasers`, `specials` — lists · `bazaarSteps` list of {from long, step long} · `tuning` (*doc check 9: `tiers` and `market` were planned and never built; the tiers are `player.Tier`, with their numbers in `tuning.json`*) | List order is the canonical order |
| `CategoryDef` | `id` · `nameLineId` String | About 6 in v1 |
| `ItemDef` | `id` · `categoryId` · `nameLineId` · `baseValue` long ₹ · `scrapValue` long ₹ · `rarity` enum common/uncommon/rare · `fakeChanceBp` int 0–10,000 · `conditionMin`/`conditionMax` int 1–5 [A] · `clues` list of 2–3 clue IDs from the pack's clues, each of a different kind · `artKit` String, `shape:material` (the item's drawing, Phase 15) · `hidden` bool (default false) | 40 in v1 (F4). The pack's first item is the first seller's (F1): a new game's first seller brings it, genuine (Phase 15) |
| `ClueDef` | `id` · `kind` enum weight/marks/wear · `genuineLineId` · `fakeLineId` String (never the same line) | A pool: items of one material share their clues, and every clue is used (Phase 15). Clues never lie (DR21). Their lines are English in every voice, as item names are (F13). Each Inspect shows one, in the item's order: mid-haggle it costs 1 point of patience, in the godown nothing (Q4, decided 2026-12-15) |
| `PersonalityDef` | `id` (tough_bargainer, emotional_seller, rushed_buyer, collector, con_artist) · `patienceStart` int · `params` map of String → int (bp or counts), iterated in sorted order · `lineSets` map of moment → list of lineIds, in order (*Phase 26*) | DR11. **`lineSets`, how each personality talks:** a moment is the rules' own line ID (`reason_opening`, `verdict_buy`), a counter's with its tone (`reason_counter_warm`, `_firm`, `_sore`), a parting (`farewell_deal`, `_left`, `_let_go`), or a regular's greeting (`reason_regular_bought`, `_sold`, `_found_out`; *Phase 27*: only for a personality that a regular has, and the ways that regular trades). `haggle.Dialogue` picks the line when it's shown, from the visit's id and how often the moment has come up in the haggle; the rules, the save and the replays keep the rules' own ID. The validator asks `Dialogue` which moments a personality can reach, and refuses one with no lines or a line set nobody asks for. *`punishes` was planned as an enum and never built: each personality is its own class* |
| `CustomerTypeDef` | `id` · `personalityId` · `nameLineId` · `gender` m/f · `faceKit` String · `buys` bool · `sells` bool (at least one) · `favouriteCategoryIds` list (may be empty) · `verdictBuyLineId` (null unless they sell) · `verdictSellLineId` (null unless they buy) | 8 in v1 (*Phase 26: `lineSets` went to the personality, since a regular shares their type's*). The validator asks the personality's rules whether it plays each way the type trades (Phase 9) |
| `RegularDef` | `id` · `customerTypeId` (no two share one) · `nameLineId` | 3 in v1, in `customers.json`. *Phase 20a, as built:* their first lines are the same for every regular (`reason_regular_bought`, `_sold`, `_found_out`), so there's no `memoryLineIds` |
| `RivalDef` | `id` · `nameLineId` · `gender` m/f · `budgetMin`/`budgetMax` long ₹ · `riskBp` int 5,000–15,000, the most of its own estimate it pays · `favouriteCategoryIds` list · `lineSets` map of moment → list of lineIds, in order (*Phase 27*) | 2 per auction in v1 (PRD §7.6), from `content/rivals.json`; the pack refuses fewer. **`lineSets`, how each rival talks:** `dealer_bid` (its line names the price), `dealer_out`, `dealer_won` and `dealer_lost`; the pack refuses a rival with none for one of them, or a set of any other name. `auction.RivalWords` picks who speaks and which line from the auction as it stands, so nothing about it is saved. Its face comes from its id and gender, as a customer's from the visit, so there's no face kit field (*Phase 17, as built*; it said `faceKit`) |
| `TierDef` | `id` (stall/shop/showroom/gallery) · `goalTarget` long ₹ · `displaySlots` int · `reachableInV1` bool | Q6, Q7. *Phase 19:* not built. v1 has two tiers and one step between them, so `player.Tier` names them and their numbers are in `tuning.json`; the showroom's update brings the table |
| `MarketDef` | `id` (coimbatore) · `itemIds`, `customerTypeIds` lists · `peekMs` int = 10,000 · `rivalsPerAuction` int = 2 · `auctionsPerDay` int = 1 · `customersPerDayMin`/`Max` int · `godownLimit` int [A: 60, Q9] | F5, F6. *Phase 17, as built:* the auction's numbers (the peek, the countdown, a lot's size and what the peek shows, the bid steps) are in `tuning.json`'s `auction`, beside the stall's; the godown's limit is on its own since Phase 18, as buying from sellers reads it too, and v1 has one market, so there's no `MarketDef` yet |
| `TeaserDef` (`teasers.json`, *Phase 19*) | `id` · `lineId` · `customerTypeId` · exactly one of `wantsCategoryId` (they buy) and `bringsItemId` (they sell); at least one teaser brings something, so one can always come true | DR27 |
| `SpecialDef` (`specials.json`, *Phase 20a*) | `id` · `lineId` · either `lotCategoryId` (a themed lot) or `customerTypeId` and `bringsItemId` (a visitor who sells it) | DR26. 10 in v1. *It said `effect`, a typed spec: the two kinds need no more than these fields* |
| `Tuning` (tuning.json) | `startingCash` long ₹ · `conditionBp` int[5] · `scrapMarginBp` · `bohniBp` int 0–9,999 · `walkAwaySpreadBp` int 0–3,000 (DR6; Phase 12a) · `rarityWeights` int[3], common · uncommon · rare, each 0–10,000, at least one above 0 (F4; Phase 15) · `godownLimit` int ≥ a lot's most (PRD §7.6, HE-8; Phase 18) · `reputation` {`start` 0–100 · `fairDeal` ≥ 0 · `badFaith` < 0 · `patienceStep` 1–50 · `markupSwingBp` 0–9,999} · `goal` {`shopTarget` long ₹ ≥ 1 · `giftHeadStartBp` 0–9,999} · `stall` {`displaySlots` ≥ 1 · `shopDisplaySlots` > `displaySlots` (F7; Phase 19) · `customersMin` ≥ 1 · `customersMax` ≥ `customersMin` · `waitingAtOnce` ≥ 1} (F6, DR40; Phase 14) · `auction` {`peekMs` · `countdownMs` · `lotMin` · `lotMax` · `peekShown` · `bidSteps` · `openingBp` · `estimateErrorBp` · `favouriteBp` · `rivalWaitMinMs` · `rivalWaitMaxMs`} (F5; Phase 17) · `floor` {`brokeBelow` long ₹ · `loan` long ₹ · `repayShareBp`} (F11; Phase 20) · `comeBack` {`welcomeGapDays` · `starterItems` · `starterPriceBp` · `visitorOffBp` · `regularEveryDays`} (F3, F6; Phase 20a) (*the last three added by doc check 9*) | The numbers are in the [tuning table](#tuning-table). In code, each named group is a class of its own beside `Tuning` (*Phase 20b*) |
| String row (per voice) | `id` → text, with `{placeholders}` | Validated: present in all three voices, the same placeholders in each, ≤ `max_len`, no banned word, **every character in the baked font**. That last check prevents missing-glyph boxes |

### 4.5 The save document — `files/save/game.json`

**File format:**
- Line 1 is a header: `BBSAVE <crc32-hex> <byteLength>`.
- Line 2 is the JSON.
- The header lets the loader reject a damaged file before parsing it.
- **Explicit keys, no reflection.** The codec reads with `JsonReader`/`JsonValue` and writes with `JsonWriter`, every key a string literal. Never libGDX's reflection-based `Json`: release builds' R8 renames fields, and renaming a field in code would change the file. The content pack (§4.4) is read the same way. Migration fixtures compare values, not just "it parsed" (TD-27).

| Entity | Fields — type — empty? | Notes |
|---|---|---|
| **GameState** (root) | `formatVersion` int, from 1 · `writtenBy` int — the app versionCode · `contentVersion` int · `createdAtUtcMs` long · `nextId` long, from 1 · `rng` long[2] · `player` PlayerState · `godown` list of OwnedItem (may be empty) · `day` DayState · `records` Records · `stats` Stats · `hintsSeen` sorted list of String (may be empty) · `owed` list of OwedResult, at most one of each kind: deal, auction, Lesson, tier-up (LLD L-5; EDGE-CASES LC-3) | The only root. **No owner field — see §4.7** |
| **PlayerState** | `cash` long ≥ 0 (DR2) · `reputation` int 0–100 [A] · `tierId` String · `dayNumber` int ≥ 1 · `goalProgress` long ₹ — profit earned since the last tier. It only rises, and starts at 20% of the target (Periyappa's gift). Q6, decided 2026-11-24 (PRD F7) · `loan` Loan or **null** · `periyappaGiftGiven` bool | |
| **Loan** | `principal` long > 0 · `repaid` long, from 0 to principal · `repayShareBp` int 1–10,000 · `takenOnDay` int | One at a time (DR3). It's set to null when fully repaid, and a save that still holds a repaid one is repaired to null (SV-3; *Phase 20*). When Periyappa adds to it (DR3), `principal` grows and `repaid` stays |
| **OwnedItem** | `id` long · `itemDefId` · `condition` int · `giveawayClueId` String or **null** (null: genuine; a fake's one wrong clue, one of its item's, fixed when it was made, DR20, DR21; Phase 15) · `cluesSeen` sorted list of clue IDs (may be empty) · `paid` long ≥ 0 (0 for a gift) · `acquiredDay` int · `displaySlot` int from 0 or **null** (null = in the godown only). Below the stall's slot count, one item a slot; on load, a slot the stall doesn't have, or one another item already holds, goes back to the godown (`persist.Repairs`, SV-3; Phase 14). New stock takes the first empty slot (F6 AC8, `stock.Display`) · `reservedByVisit` long or **null** | Reserved while a buyer is haggling for it, so it can't be sold twice (§7.10 of the PRD). Only the open haggle's buyer holds an item, and they hold the one they want: a save where that fails is unreadable (Phase 9) |
| **DayState** | `phase` enum morning/trading/evening · `auction` Auction or **null** · `reveal` Reveal or **null** · `visits` list of Visit (may be empty) · `haggle` Haggle or **null** · `deals` list of DealRecord — today's only (may be empty) · `bohniDone` bool (Q8, accepted 2026-12-01) · `toCome` list of customer type ids still to come today, in order (may be empty; Phase 14, DR40) · `kanakku` {`open` bool · `foundOutChange` int ≤ 0 · `deals` list of DealRecord}, in the evening and only then, or **null** (*Phase 19*) · `cheapSellersToday` bool · `cheapSellersNext` bool, the next day to open brings sellers the player can pay (F11; *Phase 20*) · `auctionDone` bool, whether the morning's own auction has opened (a special lot's doesn't count) · `starterLot` {`items` list of OfferedItem · `price` long · `seen` bool, whether its card has opened by itself} or **null** (DR28) · `pendingAd` {nonce long, offer enum} or **null** (Milestone 4) | Cleared at the day end, in the commit that makes the kanakku: it takes a copy of the day's deals, so a restart comes back to it (APP-FLOW §1.3) until the next morning clears it (*Phase 19*) |
| **Visit** | `id` long · `customerTypeId` · `regularId` String or **null** · `direction` enum buys/sells · `wantsItemId` long or **null** (buys: an item the player owns; in the godown until the stall, Phase 14) · `brings` OfferedItem or **null** (sells) · **`walkAway` long ₹** · `openingPrice` long · `patience` int ≥ 0 · `patienceMax` int ≥ 1, ≥ `patience` (what they arrived with) · `mood` int −100–100 [A] · `status` enum waiting/haggling/done/left · `calledBack` bool | `walkAway` is fixed when the visit is made (DR6). It never leaves `logic` except as the verdict (DR7, §5.2). `patienceMax` holds the reputation the customer arrived with (DR23), so the haggle view and the call-back's chance never read reputation again (Phase 9) |
| **OfferedItem** | `itemDefId` · `condition` int · `giveawayClueId` String or **null**, as on OwnedItem · `cluesSeen` sorted list (may be empty) | Made by `stock.ItemFactory`. Becomes an OwnedItem, with a new `id`, when bought or kept |
| **Haggle** | `visitId` long · `round` int ≥ 0 · `offers` list of Offer (may be empty) · `lastPriceUsed` bool | At most one at a time. No count of Inspect taps: the item's clues seen say it (Phase 15) |
| **Offer** | `by` enum player/customer · `price` long · `moodAfter` int · `reasonId` String (a line ID) | The history shown with reasons (F2 AC2) |
| **DealRecord** | `seq` long (from `nextId`) · `visitId` long · `itemDefId` · `direction` · `price` long · `costBasis` long · `profit` long or **null** (null when the player bought) · `loanRepaid` long ≥ 0, what of a sale paid back Periyappa's loan (DR3; *Phase 20*) · `reputationDelta` int, the change that applied · `reputationReasonId` String or **null** (null exactly when the change is 0; F8 AC1) · `walkAway` long (for the verdict) · `marketPrice` long ₹, the item's worth in its condition as the deal was made, for the result's "below market" or "above market" line (F2 AC5; Phase 12a: a sold item's condition leaves with it); for a fake the player had found out, its scrap value (Phase 15) · `knownFake` bool, whether the item was a fake whose giveaway had been found when the deal was made, so the deal card can say what it was (Phase 15) · `unknownFake` bool, whether a sale was of a fake the player hadn't found out, above its scrap value, so its buyer finds out by the evening (Q5; Phase 19) · `day` int | Copies the item's content ID rather than pointing at the item instance, so nothing dangles after the item is gone |
| **Auction** | `lotSeq` long · `lot` list of OfferedItem — **fixed at creation (DR15)** · `peekIndices` sorted list of int · `rivals` list of RivalState · `openingBid` long · `currentBid` long, the opening bid until someone bids · `leader` String (none / player / a rival ID) · `peekRemainingMs` int · `countdownMs` int · `status` enum peek/bidding/sold/left · `paused` bool | Committed at every bid, because bids are final (DR17), and at the peek's end, the hammer, a pause and a resume; never for the clock alone. *Phase 17, as built:* `openingBid` and `paused` added, and `special` bool, a special lot's (*Phase 20a*); no `skipped` status, since opening the stall in the morning skips the auction |
| **RivalState** | `rivalDefId` · `budget` long · `estimate` long (fixed at the peek, shown after the hammer — DR19) · `out` bool | Rivals see only `peekIndices` (DR16) |
| **Reveal** | `lotSeq` long, the day's auction's · `itemIds` list of the godown ids of the items out so far, in the lot's order (may be empty) | Interrupted reveals resume here (F5). With every item out it's the Sort list, until the player decides. *Phase 18:* `itemIds` replaced `nextIndex`, since Sort needs to know which godown items are the lot's; `decisions` is dropped, since the marks are the screen's until they're confirmed, and a restart finds every item on Keep |
| **Records** | `bestDealEver` DealRecord or **null** · `discovered` sorted list of itemDefIds (may be empty): each kind once, added as the first haggle over it opens, so a new game's first lamp counts (F4's "Found X of 40"; Phase 15) · `regulars` a sorted map of regularId → RegularMemory · `lastSpecialEpochDay` long (−1 = never) · `maxEpochDaySeen` long (the clock-back guard) · `pendingTeaserId` String or **null** (null from the moment the stall opens and the teased customer is in the line; *Phase 19*) | *Phase 20a:* no `lastWelcomeBackEpochDay`: the gap is counted from `maxEpochDaySeen`, and an offered lot waits in the day's `starterLot` |
| **RegularMemory** | `itemDefId` · `price` long · `theyBought` bool · `soldFake` bool (only what they bought can be) · `day` int | F3 AC2. *Phase 20a:* `theyBought` added; one per regular, their last deal only |
| **Stats** | `firstPlayedEpochDay` long · `lastPlayedEpochDay` long · `daysPlayed` int · `gameDaysStarted` int · `gameDaysFinished` int · `haggles` int · `deals` int · `playTimeMs` long · `playTimeToShopMs` long or **null** | Exactly what Share my stats needs (F18, §12.2 of the PRD) |
| **OwedResult** | `kind` enum deal/lesson/auction (the auction since Phase 17), or tier_up (*Phase 19*), which needs no other field: only at an open kanakku, with the shop just reached · `dealSeq` long, for a deal: the `DealRecord` it shows · for an auction, `lotSeq` long: the morning's sold `Auction` · for a Lesson, `visitId` long (the visit that left: the player chooses whom to serve, so the last to leave isn't always it; Phase 14), `lessonLineId` String, `reputationDelta` int and `reputationReasonId` String or **null** (bad faith shows on the Lesson too: F8 AC1) | Only the fields its kind needs. At most one is owed at a time |

**Format v1, as built (Phase 6, `persist.SaveFormat`; Phase 9 added `bohniDone`, the godown's items, `Visit.patienceMax`, `DealRecord.reputationReasonId` and a Lesson's reputation change; Phase 12a added `DealRecord.marketPrice`, and while a result shows, the next customer is saved as a `waiting` visit, exactly one, holding their item if they buy; Phase 14 added the day's `toCome` and an owed Lesson's `visitId`, and reads each item's `displaySlot`; Phase 15 replaced each item's `fake` with its `giveawayClueId`, added `DealRecord.knownFake`, and fills `Records.discovered`; Phase 17 writes the day's `auction`, with its `openingBid` and `paused`, and the owed auction result; Phase 18 writes the day's `reveal`; Phase 19 writes the evening's `kanakku`, `DealRecord.unknownFake`, the owed tier-up and `pendingTeaserId`; Phase 20 writes the `loan`, `DealRecord.loanRepaid`, and the day's `cheapSellersToday` and `cheapSellersNext`; Phase 20a writes the `regulars`, `Visit.regularId`, the auction's `special`, and the day's `auctionDone` and `starterLot`, and drops the day's `specialId` and `lastWelcomeBackEpochDay`, which nothing read):** this table without its one conditional field, the day's `pendingAd` (Milestone 4). Since Phase 20a no field waits for a later feature. **Until the first closed-test build (Phase 30a), v1's shape changes in place,** as BUILD-PLAN's save-format rule says: a new field joins v1, and the fixture `logic/src/test/resources/saves/v1.json`, a real v1 save, is made again by the build that adds it. Where the tests lean on the fixture's shape (its item, waiting buyer and ids, which `RepairsTest`, `LoadOrderTest` and `SaveLoaderTest` name), the build edits it in place instead, writing each new field as a save from this build would have it, and recomputes the header: Phase 14 added `toCome` that way, and Phase 15 its clue fields and `knownFake`. **From Phase 30,** each change raises `formatVersion`, with a migration and a fixture (§6.2, LLD §9), and every later build must read every released fixture.

### 4.6 The device's other stores

| Store | Where | Fields | Backed up? |
|---|---|---|---|
| Settings | libGDX Preferences `bb-settings` → Android SharedPreferences [T27] | *Built in Phase 22* (`core.persist.PreferencesSettings`). `voice` enum en/tanglish/hinglish · `voiceChosen` bool · `soundOn` bool · `vibrationOn` bool · `genieOn` bool, true when it isn't there (*Phase 30d*) · `textSize` enum s/m/l/xl, or none to follow Android's font scale (DESIGN §2.2) | **Yes** (H1-10) |
| Crash notes | `files/crash/crash-1…3.txt` | Time (UTC ms), versionCode, save formatVersion, Android SDK level, stack trace ≤ 16 KB. No IDs, no device model | **No** |
| Share cache | `cache/share/deal-card-<ms>.png`, named after the moment it's shared, so no name is ever used again (HO-4; *doc check 9: it was one fixed name; built in Phase 21*) | The deal cards shared in the last hour | No — Android never backs up the cache folder [T12] |
| *M4:* compliance | Preferences `bb-compliance` | `ageStatus` enum unknown/adult/minor · `ageAskedAtUtcMs` long or null · `consent` enum allowed/declined/withdrawn, or null · `consentAtUtcMs` long or null · `noticeVersion` int or null · `minorRecheckAtUtcMs` long or null · `adsShownToday` int · `adsCountEpochDay` long · `maxEpochDaySeen` long | **Never** (H1-10, H4-13) |
| *Purchases:* owned items | Preferences `bb-entitlements` | `owned` a sorted set of product IDs · `lastVerifiedUtcMs` long | Yes — harmless, since it's re-checked with Play at every launch |

### 4.7 ⭐ Ownership — who owns each record, and what proves it

*The threat model and the audits are in [SECURITY.md](SECURITY.md).*

| Data | Owner | What proves ownership | How it's enforced, in this store |
|---|---|---|---|
| The save, settings, crash notes, the compliance record, owned items | **The one player of this install** | **No field does, deliberately.** A field can't prove anything on a phone the player controls. The proof is *where the file lives*: the app's private storage, under Android's per-app Linux user ID (libGDX's "local" files are Android internal storage [T26]) | **Android's app sandbox:**<br>• files are private to the app<br>• no component is exported except the launcher activity, and AndroidX's `ProfileInstallReceiver`, which only callers holding the system's `DUMP` permission can reach (verified 2026-11-25, TD-30)<br>• the FileProvider exposes `cache/share/` only<br>• the backup rules list what may leave (§4.11) |
| The content pack | The developer | The signature on the app bundle (Play App Signing) | Assets are read-only. A tampered app only changes the tamperer's own game (H5-1) |
| Waitlist rows, the requests log, the support inbox | The owner's own Google account (PRD CR12) | Access to that account | Google's access controls. 2-step verification (CR11). Sheets are private — never "anyone with the link" |
| Testers' email addresses | The owner's Play Console | Console access | Google's access controls, with 2-step verification |
| *Later:* ad data | Google (AdMob), for consenting adults | — | The ad gate (DR30); data flows as listed in the PRD's data table |
| *Later:* orders | Google Play | — | Play Console. The app keeps only the owned product IDs |

**⚠ Flags — the places a leak would come from, with the rule that closes each:**
1. **FileProvider paths.** `res/xml/share_paths.xml` declares only `<cache-path name="share" path="share/"/>`. Exposing `files/` would let the share sheet reach the save. Guarded by a unit test (`tools`' `FileProviderGuardTest`, *Phase 21*), which also holds the provider unexported, granting each read, with its authority from `${applicationId}`.
2. **Two sets of backup rules.** Android 12+ reads `dataExtractionRules`; Android 11 and older read `fullBackupContent`. Forgetting one would back up the compliance record on some phones. Both are checked (§4.11). Inside `dataExtractionRules`, `<cloud-backup>` and `<device-transfer>` are separate sections: without the second, a phone-to-phone transfer copies everything, and `allowBackup` doesn't stop it (TD-30). *Confirmed on Android 16 and 9 in Phase 24 (LLD U13): with both sections only the save, its two backups and `bb-settings` come back.* API 36.1's third section, `<cross-platform-transfer>`, isn't needed: it does nothing for an app that names no iPhone app.
3. **The Google Form's "view results summary" setting** must be off. If it's on, respondents can see other people's answers, including their emails. This is on the owner's form checklist (site/README.md).
4. **The report email is built field by field** (§5.3). Never "attach the save" or "dump the state".
5. **Release builds don't log.** The log facade is a no-op in release, and the crash note holds stack traces only.
6. **No WebView.** The policy opens in the player's browser, so there's no in-app web content and no JavaScript bridge.
7. **The crash handler passes the crash on to Android's own handler.** Otherwise Android vitals would never see the crash.

### 4.8 What happens on delete, for every relationship

| When… | …then | Why |
|---|---|---|
| **Start over** (F17) | Delete `crash/`, `cache/share/`, `save/` (with `broken/` and the backups; `game.json` last) and then the values in `bb-settings`, all on the save writer's thread (*Phase 25*). Two empty files stay, with nothing about the player in them: `bb-settings.xml` with no values, and the `seen-save` marker; *later*, `bb-compliance` too. Owned purchases are **not** deleted: they're Google's records and come back at the next launch check | F17 AC2; PRD §7.9 |
| An owned item is sold or scrapped | It's removed from the godown. Its `displaySlot` is freed. A `reservedByVisit` blocks the sale until that haggle ends, so no other customer can buy it meanwhile | Never sold twice |
| A visit ends | `reservedByVisit` on its item is cleared. The `haggle` becomes null. The visit stays in `visits` until the day ends (a Lesson owed names it) | — |
| The day ends | Anyone still waiting ("Close for the day") leaves quietly, and what they held is freed. `deals` feed `bestDealEver` (the sale with the highest profit, the earlier on a tie). *Phase 19:* each `unknownFake` deal costs reputation, tomorrow's teaser is drawn (`pendingTeaserId`), and the deals move to the `kanakku`, which opens. `visits`, `toCome`, `auction`, `reveal` and `haggle` are cleared. The backups rotate | §3.5; DR40; F10 |
| The stall opens (*Phase 19*) | The teased customer arrives first, with what the teaser named, and `pendingTeaserId` becomes null | DR27 |
| The next morning | The `kanakku` is cleared | F10 |
| A deal record outlives its item | Fine: it holds the content ID, not the instance | — |
| The loan is repaid | `loan` becomes null | DR3 |
| A content item is retired in an update | It's marked `hidden: true` and stays in the pack forever. Saves that reference it still load (§6) | The old-build rule |
| A regular's memory | Keyed by the permanent `regularId`, and kept for the life of the save | F3 |
| Uninstall | Android deletes everything on the phone. The Drive backup follows Android's own retention (from memory) | H5-2 |

### 4.9 The queries this app actually runs

| Query | When | What makes it fast | Stable order |
|---|---|---|---|
| Load and parse the save | At launch | ≤ 50 KB (§0.3) | — |
| Godown: filter by category, sort by price paid / condition / newest | The godown screen | n ≤ 60 (the Q9 limit), held in memory | **Key, then `id`** — unique and monotonic, so ties always break the same way |
| Items on display | Every stall frame | Kept as an array indexed by slot | By slot number |
| Today's deals | The kanakku | ≤ 9 a day: 8 customers and a special visitor (*doc check 9*) | By `seq` |
| Best deal of the day / ever | The kanakku, and every sale | One comparison per sale | Highest profit, then lowest `seq` |
| Found counter | The stall and the godown | `discovered.size()` | Sorted by ID |
| A regular's memory | When a regular arrives | TreeMap lookup | — |
| Is Today's special available? | The stall | `today > lastSpecialEpochDay` and `today ≥ maxEpochDaySeen`. If `today < maxEpochDaySeen − 2`, it's a clock correction: both dates restart at today, and it's offered (DR26; *Phase 20a: measured from the last day seen, not the last special*) | — |
| Content by ID | Everywhere | HashMaps built once at load, for lookups only | Iterate in the pack's list order |
| Share my stats | On tap | Read straight from `Stats` | Fixed field order (§5.3) |

**Pagination:** there are no paginated lists. If one ever arrives, its sort ends with `id` or `seq` as the tiebreaker.

### 4.10 The save, step by step

**Writing (every action):**
1. Serialize the state on the render thread, which owns the state. ≈ 15 KB in a few milliseconds [A].
2. The SaveWriter thread writes `save/game.json.tmp`, calls `FileOutputStream.getFD().sync()`, closes it, then `renameTo("save/game.json")`. A rename is atomic within one directory on Android's file systems (from memory). `renameTo`'s result is checked: `false` is a failed commit.
3. On success, post "committed" back to the render thread.

**Bytes, not objects** (LLD §3.3): `game` encodes the state and hands `SaveSink.commit(seq, bytes)` to the writer, so the writer thread never sees `GameState`. The writer keeps at most one pending document; a newer one replaces an older one that hasn't started, and it reports "committed up to n".

**As built (Phase 6, `core.persist`):**
- **The files:** `files/save/game.json`, its temp file `game.json.tmp`, the backups `bak1.json` and `bak2.json` (Phase 13), and `broken/` for unreadable files. Two markers, neither holding anything about the player (Phase 13): `files/save/loading`, while a load is under way (step 0), and `seen-save` in Android's no-backup folder (`Context.getNoBackupFilesDir()`), which Auto Backup never copies (step 5).
- **One sink per game:** `SaveWriter.sinkFor(listener, poster)` hands each game object its own sink, and each commit's result goes back to the game that made it, so a rebuilt game never hears the old one's. The poster is that game's own `PlatformServices.post`, never `Gdx.app`'s: a duplicate launcher repoints `Gdx.app` at itself until the live activity resumes, and a result posted there is lost, leaving the buttons busy (LC-1; code review, 2026-12-05).
- **The rename:** Android's `File.renameTo` replaces the save atomically. On Windows it can't replace an existing file (SV-4), so the desktop window passes its own replace, `Files.move` with `REPLACE_EXISTING` and `ATOMIC_MOVE`.
- **Failures:** ENOSPC becomes STORAGE_FULL; any other failure, a failed rename included, becomes IO; and the writer goes on to the next commit.

**One writer per process** (TD-28): the `SaveWriter` outlives any one game object. A new game object waits for its queue before loading. That alone covers a rebuild, where libGDX calls no `dispose()` (Phase 5, TD-38). The game's `pause()` drains the queue, waiting at most 2 s, so a process killed in the background can't take a pending write with it. libGDX kills the process itself if `pause()` takes more than 4 s. `dispose()` runs only when the activity finishes, and it drains too. Start over raises a generation number, and the writer drops writes from older generations.

**Checkpoints:**
- At each day end, after the kanakku commit, the backups rotate: `bak2 ← bak1`, then `bak1 ← game`. Each copy is itself written to a temp file and renamed. Phase 13 builds the rotation; days end from Phase 14, which runs it there. A rotation never deletes a file to make room: on a full disk the copy fails and the older backups stay as they were.
- After a successful load, the rotation runs only if the loaded file differs from `bak1`; otherwise two launches in a row would make all three copies identical (TD-27).

**Loading:**
0. If the previous launch never finished loading, try the save once more, then start from the next file. Before each file is tried, the `loading` marker is written with its name (`game`, `bak1` or `bak2`); it's cleared after the first frame. A launch that finds `game` tries the save again and writes `game-again`; one that finds `game-again`, `bak1` or `bak2` starts from the file after it, and that file counts as failed (TD-27; *Phase 13; the second try, Phase 23*). A marker that can't be read counts as `game-again`. The crash note arrives with crash notes, Phase 25.
1. Try `game.json`: check the header, the CRC and the length, then parse, migrate (§6) and check the invariants (cash ≥ 0, unique IDs, references resolve). What can be repaired is repaired (a reservation for a visit that ended, a display slot past the slot count); only what can't be repaired fails the load (TD-27).
2. If anything fails, try `bak1`, then `bak2` — "Couldn't read your save; restored your backup from <time>" (F15 AC3). The time is the backup's last write, as "14 Dec 2026, 9:40 pm" in the phone's time zone, in one fixed English format (`Locale.ROOT`; CL-3). The save it replaces goes to `broken/`, kept for a report, and the restored game is written as the save at once, so the next launch loads it as the save and the card shows once (*Phase 13*).
3. If all three fail, move them to `broken/` and start a new game, saying so plainly. The card's Report a problem button opens the message with "lost progress" and what the loader found (*Phase 25*). Never a silent blank game.
4. **A newer save** (`formatVersion` or `writtenBy` above this build's, or content this build doesn't have) is never touched (TD-27). The game shows "This save is from a newer version. Update the game to keep playing.", with a button to the Play listing, and blocks play until then — so the save can't be overwritten (F15 AC7). A newer backup met in step 2 blocks the same way: nothing after it is tried, and no file is moved or rotated (*Phase 13*).
5. **A restore** (*Phase 13*, decided by the owner 2026-12-14): a good save, with no `seen-save` marker in the no-backup folder, arrived through Android's backup onto this install. "Welcome back. Your progress from <last played date> is here." shows once, then the marker is written; the first load of any save writes it. The date is `stats.lastPlayedEpochDay` as it was saved, in the fixed English format ("14 Dec 2026"); a launch on a later calendar day then sets it to today and counts one more day played (F18's "Days played"), and a clock set back changes neither (DR26). Both are written with the next commit. A save from a build before Phase 13 has no marker either, so the owner's phone sees the card once.

**Performance rules** (F20 AC3):
- No allocation per frame in the hot screens.
- **A customer's faces are drawn when the customer arrives, every mood, and never mid-haggle** (Phase 10, LLD U12). A face costs 8–33 ms on `LowEnd_A9` compiled, and more as first installed, so one drawn when a mood changes costs a frame or four. Their canvases are drawn on a worker thread (the canvas is plain Java, with no GL) and uploaded on the render thread, 1–2 ms each. They're disposed when the customer after next arrives, so the last customer's face can fade out: at most two customers' faces at once, 144 KiB a face at density 2 (`core.ui.style.FaceTextures`, Phase 11).
- **Every texture drawn in code can redraw itself from its inputs** (the kit, the mood, the size, the density) after a lost GL context. libGDX reloads only the textures it loaded from files, and Phase 10 found every drawn texture black after a lost context (EDGE-CASES LC-5; BUILD-PLAN K15). **How (Phase 11):** each is a `Texture` over `core.art.CanvasTextureData`, a `TextureData` that says it's managed and keeps the recipe of its canvas, not the canvas. libGDX lists managed textures and, when the context is new, reloads each one, which draws its canvas again on the render thread. A face first drawn on the worker hands its finished Pixmap in, so it isn't drawn twice. A lost context costs a redraw of everything at once: about the launch's cost (the styles, the tag, a customer's five faces).
- Textures are disposed on screen exit.

### 4.11 The guards that hold the data rules

| Guard | Runs | Fails the build when… | Traces to |
|---|---|---|---|
| `tools:validateContent` | Part of `check`, and before every release bundle | IDs are malformed or duplicated; a reference doesn't resolve; an item lacks 2–3 clues, or has two of one kind; a clue no item uses, or whose fake line is its genuine one; a clue's line has text in a voice (Phase 15); a number is out of range, or doesn't fit an `int` where the game holds one; a personality has no rules in the game, or lacks a number its rules read or holds one outside their range (asked of the rules themselves, `HaggleRules.contentProblems`); no customer type sells, so no game could open (PRD F1); a voice is missing a line; a personality or a rival has no line for a moment it can reach (*Phases 26, 27*); placeholders differ between voices; a line is too long; a banned word appears; a character isn't in the baked font; **an ID listed in `content/ids-ever-shipped.txt` has been removed** (*this last one comes with the file, in Phase 30*) | F13 AC1, DR24, CR2, §6 |
| `android:checkRelease`, running `tools`' `ReleaseGuard` (*Phase 30*) | `check`, and before every release build. Before `bundleRelease`, `checkReleaseBundle` too | Compared with the release tag `v<versionName>-<versionCode>` that has the highest versionCode: `versionCode`, `SaveFormat.CURRENT` or `contentVersion` is lower; a fixture in `saves/` changed or went; a format has no fixture. A tag looks like a version but isn't in that form. For a bundle: another commit has already released this `versionCode`. With no tag yet, it says so and passes | §6.2, OP-1, SV-1 |
| `tools:recordShippedIds` (*Phase 30*) | Before `bundleRelease` | It adds every ID a save from this build could hold to `content/ids-ever-shipped.txt`, each as a kind and an ID (`item wall_clock`), and never removes one. It fails until that file is committed | §6.1, BR-4 |
| The icon's colours test (*Phase 30:* `IconColoursTest`) | `check` | An icon or theme file under `android/src/main/res` uses a colour that isn't in `palette.json`, or a density has no PNG | DESIGN §2.3, §8 |
| `tools:copySounds` (*Phase 23*) | Before every build that packs the assets | A sound in `content/sounds/` doesn't match its pin or has none, a pin has no file, one isn't OGG Vorbis, or they pass 400 KB together | F14 AC4, F20 |
| `android:check<Variant>MergedManifest`, running `tools`' `ManifestGuard` | After each variant's manifest merge, in `check`. **Built in Phase 6:** the permission and exports checks. Phase 8a adds the launcher's `singleTask`, the back callback, `appCategory` and a debuggable release; Phase 25 the backup attributes and the FileProvider | It asks for any permission off the allowlist. v1's allowlist: `VIBRATE`, plus `<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` — a signature-level permission AndroidX Core declares for the app's own receivers, which grants no access to anything (TD-24)<br>• `allowBackup`, `dataExtractionRules`, `fullBackupContent`, `enableOnBackInvokedCallback="true"` or `appCategory="game"` is missing<br>• anything is exported besides the launcher and AndroidX's `ProfileInstallReceiver` (while it keeps the `DUMP` permission)<br>• the launcher isn't `launchMode="singleTask"`, or lacks `taskAffinity=""` (SECURITY S-1)<br>• the FileProvider is exported<br>• a release build is debuggable | CR13, H2-8, H4-1, F15 AC6 |
| The backup-rules unit test (*built in Phase 25:* `BackupRulesTest`) | `check` | Either XML lists anything beyond `save/game.json`, the two backups and `bb-settings`, or misses one of them, or `dataExtractionRules` lacks a `<device-transfer>` section matching `<cloud-backup>`. The rules name what goes, so a new file, such as M4's compliance record, stays out unless it's added. *Phase 24 proved the draft rules by hand with `bmgr` (LLD U13; the commands are in EDGE-CASES §7)* | H4-13, H1-10, TD-30 |
| The logic-imports test (row 1 of `DependencyRulesTest`) | `check` | `logic` imports libGDX beyond its JSON utilities, or uses them outside `persist` | §2.3, DR11, LLD L-3 |
| The dependency-matrix test (in `tools`) | `check` | A feature package imports one it may not (LLD §2.3): a domain feature anything to its right, `shop` or `ads` anything but `kernel` and `content`, `core` an entity or a `*Rules` class. `logic` reads the wall clock, starts a thread or touches a file (LLD §2.1) | LLD §2.3, DR5, DR25, DR36 |
| The catch and size guards (in `tools`) | `check` | An empty catch block, even one holding a comment; a broad catch (`Throwable`, `Exception`, `RuntimeException`, `Error`) outside the four allowed places; a class over 500 lines, tests included | LLD §4.4, §9 |
| The palette test (L-8) | `check` | `core.ui.style.Palette` differs from `docs/design/palette.json`, which `python -I docs/design/palette.py --json` writes; or other code writes a colour of its own: `new Color(…)` from numbers, a named libGDX colour other than white, a clear or tint from numbers | CLAUDE.md, DESIGN §2.3 |
| The Android 7 API test | `check` | `logic`, `core` or `devtools` uses `java.nio.file`, `java.time`, `java.util.Base64`, `String.join` or `File.toPath`: all API 26, which `--release 8` allows (verified 2026-11-25) | F20 AC6, TD-30 |
| `android:checkCredits`, running `tools`' `CreditsGuard` (*Phase 22*) | `check` | The release build's runtime classpath holds a library that `content/licences/credits.json` doesn't cover (28 today). A new dependency fails until its licence is looked up and added | F16 AC3 |
| The FileProvider-paths test (*built in Phase 21:* `FileProviderGuardTest`, on the source manifest; in the merged one, `ManifestGuard` above fails any provider that's exported) | `check` | Any path other than `cache/share/` is exposed; the provider is exported, or its authority is written out | §4.7, flag 1 |
| *M4:* `checkAdIds` | Every non-release variant | It contains anything but Google's published test ad-unit IDs | CR24, H4-4 |
| *Purchases:* the price-literal test | `check` | The shop code contains a "₹" price literal | DR37, H4-9 |

---

## 5. The API

### 5.1 There is no network API — in v1, or of ours ever

v1 can't open a connection: it has no internet permission (CR13). The app's real interfaces are:
1. the **logic API** that the screens call (§5.2)
2. the **intents** it hands to Android (§5.3)
3. a few **static URLs** (§5.4)
4. *later*, **Google's SDK calls** (§5.5)

"Explicit shapes, never whole rows" applies to each of them.

### 5.2 The logic API — commands and results

Screens never touch `GameState` directly. They send a command and get back a **view**: a small object holding only what that screen may show. **Never the whole state.**

A rule is enforced by the types here: `HaggleView` has no walk-away field, so a screen can't leak one. The walk-away price exists only in `DealResult.verdictPrice` (DR7). Every command except `ShareStats` is one atomic commit (§3.2). Every command also carries the `TurnRef` it answers (the number of the last command applied); a stale one returns `Rejected` and changes nothing (TD-31, LLD §3.1).

| Command | Request | Result (the view) |
|---|---|---|
| `NewGame` | — | The `Game`, with its first haggle open. *As built (Phase 22; doc check 10):* it takes no voice, which is a setting (§4.6), and it's made only once a voice is tapped |
| `StartDay` | — | `StallStep`, in its morning (*built as `startNextDay`, below; no `MorningView` was*) |
| `OpenAuction` / `SkipAuction` | — | `PeekView` {visible: [{itemDefId, condition}], rivals: [{rivalDefId}], peekRemainingMs} / none: opening the stall skips it |
| `PlaceBid` | `rupees` long | `AuctionView` {currentBid, leader, countdownMs, minNextBid, maxAffordable} or `Rejected` {reason: over_cash / too_low / leading / godown_full} |
| `AuctionTick` | `elapsedMs` long (monotonic; at most 100 per tick, so a stalled frame slows the auction instead of skipping it) | `AuctionView` or `AuctionResult` {winner, price, rivalEstimates: [{rivalDefId, estimate}]} |
| `LeaveAuction` | — | `StallStep` (nothing paid — DR18) |
| `RevealNext` / `RevealAll` / `DecideSort` | — / — / `scrapIds`: the lot's items marked to scrap, none to keep them all | `RevealStep` {turn, cash, lotSize, items: [`OwnedItemView`]} for the first two; the `StallStep` for the last (*as built in Phase 18*: `OwnedItemView` {id, itemDefId, artKit, categoryId, condition, knownFake, paid, scrapValue, onDisplay, reserved}) |
| `Inspect` | Mid-haggle (Phase 15): the item on the table, the seller's when buying and the player's own when selling. From the godown or the Sort list: `itemId`, free (Phase 18), giving an `ItemStep` {item, inspect, marketPrice} | One clue more, for a point of patience mid-haggle (Q4): the `HaggleView` again, its `inspect` {itemDefId, artKit, condition, rows: [{kind, lineId (only once found), givesAway}], knownFake, patienceCost}, and `lookEndsHaggle`, whether the next look takes the last point (*Phase 15a*). Or `WalkedAway` {lessonLineId} when the look took the last point (HE-12). `Rejected` {not_available} when every clue is found |
| `ServeVisit` | `visitId` | `HaggleView` {visitId, customerTypeId, direction, itemDefId, condition, priceOnTable, faceMood int, moodWordId, patience, patienceMax, offers: [{by, price, reasonId}], lastPriceAvailable bool, maxAffordable long, artKit, knownFake bool, inspectAvailable bool} (a found-out fake shows its scrap value as its market price; Phase 15) |
| `Offer` | `rupees` long | `HaggleView`, `DealResult`, or `WalkedAway` {lessonLineId} |
| `AskLastPrice` / `Accept` | — | `HaggleView` with `firmPrice` (−1 until asked) and `lastPriceAvailable` false / `DealResult` |
| `WalkAway` | — | A call-back: the `HaggleView` again, with the better price on the table and `calledBack` true. Or `WalkedAway` {lessonLineId} |
| — (result shape) | — | `DealResult` {itemDefId, price, costBasis, profit?, reputationDelta, reputationReasonId?, **verdictPrice**, verdictLineId, shareable bool, knownFake bool} |
| `PutOnDisplay` / `TakeOffDisplay` | `itemId`, `slot` / `itemId` | `StallView` |
| `Scrap` | `itemIds` list, all of them or none: one a buyer has asked for refuses the tap | `StallStep` (*Phase 18*) |
| `TakeLoan` / `CheapSellerDay` | — | `StallStep`, with `loanLeft()`, and `lowCash()` while the player is still broke (*Phase 20*) |
| `EndDay` | — | `KanakkuView` {bestToday?, profitToday long, reputation, deals: [{itemDefId, price, profit?}], bestEver?, teaserLineId, upgradeAvailable bool}. *Not a command of its own, as built (Phase 19):* the day ends inside the stall's Continue or "Close for the day" |
| `Upgrade` | — | `DayStep`, with the owed `TierUpView` {slotsBefore, slotsNow} (*Phase 19*) |
| `ClaimSpecial` | — | *As built (Phase 20a)*, in `game.ComeBackCommands`: `meetVisitor` → `StallStep`, with the haggle open; `openLot` → `AuctionStep` |
| `TakeStarterLot` / `PutOffStarterLot` | — | `StallStep` (*Phase 20a*; DR28). `Rejected` {over_cash / godown_full} for the first |
| — (`noteDay`) | the `Clock` | Nothing, and no commit: at launch, on coming back on screen (LC-7) and as an in-game day starts (*Phase 20a*). The next commit writes it |
| `ShareStats` | — | `StatsText` (§5.3) — no commit |

`StallView` is {cash, reputation, dayNumber, tierId, displaySlots: [{slot, itemId?, itemDefId?}], goal: {targetTierId, progress, target}, specialId?, foundCount, foundTotal}.

*Phase 14, as built* (*written here by doc check 6*): the stall's commands are `game.StallCommands`, each returning a `StallStep`, which is the `StallView` above as far as it's built (the phase, the slots, the items off display, the customers waiting, whether the day can close, a notice, the found count): `openStall` (morning to trading), `serve(visitId)` (the `ServeVisit` row: it opens that customer's haggle), `putOnDisplay(itemId, slot)` and `takeOffDisplay(itemId)`, `closeForTheDay` (trading to evening; anyone waiting leaves quietly) and `startNextDay` (evening to the next morning). The haggle's Continue (`continueToNext`) answers with the stall's step, and the day ends there after its last result (DR40). *Phase 19, as built:* the day's end commits the kanakku with the stall's step, and `game.DayCommands` answers from there with a `DayStep` (the cash, the reputation, the goal, the `KanakkuView`, whether the upgrade is there, and the owed `TierUpView`): `current`, `upgrade`, `dismissTierUp`, then `close`, which answers with the stall's evening step. *Phase 17, as built:* the auction's commands are `game.AuctionCommands`, each returning an `AuctionStep`: the running auction's `AuctionView` (the `PeekView` and the `AuctionView` above, as one, with each bid button's amount and its refusal) or, after the hammer, the owed `AuctionResult` (LC-3). `open`, `bid`, `tick`, `pause`, `resume`, then `leave` or `continueToStall`, which answer with the stall's step. There's no `SkipAuction` or `MorningView`: the stall's morning step says whether the auction is still to come (`auctionAvailable`) or over (`auctionDone`), and opening the stall skips it. A tick that only moves the clock commits nothing. *Phase 15:* each item it shows, and each waiting customer's, carries its `artKit`, so the screens draw it without an entity (LLD §2.3). Which screen is open, Inspect or the haggle, is the UI's: a restart reopens the haggle, and the clues found are in the save.

### 5.3 The intents v1 hands to Android

All of them are started from the Android main thread through `PlatformServices`. Every one is the player's own action (CR13); the app reads nothing back.

| Action | Intent | Exact contents | If nothing can handle it |
|---|---|---|---|
| **Share the deal card** (F12) | `ACTION_SEND`, type `image/png`, inside a chooser | `EXTRA_STREAM` = `content://io.github.rameshkumark24.bazaarboss.share/share/deal-card-<ms>.png` with `FLAG_GRANT_READ_URI_PERMISSION`, and the same file as the `ClipData`, on both the send and the chooser (HO-4). The PNG holds only its picture: `IHDR`, `IDAT`, `IEND`<br>`EXTRA_TEXT` = "{item}: bought for ₹{paid}, sold for ₹{price}. Game money. No real money. Bazaar Boss" [A — wording; *"→" went in Phase 21: no font of ours has it*] | "Couldn't share" |
| **Share my stats** (F18) | `ACTION_SEND`, `text/plain`, inside a chooser | Exactly these lines, in this order:<br>• `Bazaar Boss stats`<br>• `First played: {date}` · `Last played: {date}`<br>• `Days played: {n}` · `Game days started / finished: {a} / {b}`<br>• `Haggles: {n} ({per day} per day played)`<br>• `Deals: {n}` · `Best deal: {item}, bought for ₹{paid}, sold for ₹{price}`<br>• `Tier: {tier}` · `Play time to shop: {mm} min`<br>• `App {versionName} ({versionCode}), save v{formatVersion}`<br><br>Nothing else. *As built (Phase 21, `records.StatsText`):* each on a line of its own, eleven in all, in English in every voice. The dates are ISO; one from before 24 Nov 2026, when no build existed, or more than a day ahead of the phone's, is `unknown` (TC-1). `{per day}` is to the nearest tenth. The best deal counts today's, before the day has ended; with no sale at a profit it's `none yet`. The time to the shop is `not yet` at the stall. No "→" and no "·": the fonts have neither | "Couldn't share" |
| **Report a problem** (F19) | `ACTION_SENDTO`, `mailto:{game email}`, with no subject or body in the link: Thunderbird would use those and drop the report (*confirmed in Phase 24, LLD U14*) | `EXTRA_SUBJECT` = "Bazaar Boss: {reason}"<br>`EXTRA_TEXT`, in this order (*Phase 25*) = the reason · app {versionName} ({versionCode}) · save format {n} · Android {release} (API {n}) · for "lost progress", what the loader found, if it found anything (LLD §4.3) · the crash note, only if ticked · and last, "What happened:" for the player to fill in, because Gmail opens at the end of the message<br><br>No IDs, no device model, no save contents. The game shows every word first, with the address beside it (F19 AC2, AC5) | The game shows the email address to write to (F19 AC5) |
| **Report this line** (F19 AC4) | As above | Reason = "a line that offends"; the body adds `Line: {lineId} "{text}"` | As above |
| **Privacy policy** (F16) | `ACTION_VIEW`, https | The policy URL (§5.4) | The game shows the URL (F16) |
| **Terms** (Phase 7) | `ACTION_VIEW`, https | The terms URL (§5.4) | The game shows the URL, as for the policy |
| **Update the game** (F15 AC7) | `ACTION_VIEW`, `market://details?id=io.github.rameshkumark24.bazaarboss`, falling back to the https Play URL | — | The game shows the Play link |
| **Write to us** (F15 AC7, the newer-save card; *Phase 13*) | `ACTION_SENDTO`, `mailto:{game email}` | `EXTRA_SUBJECT` = "Bazaar Boss: newer save"<br>`EXTRA_TEXT` = "My save is from a newer version." · app {versionName} ({versionCode}) · what the loader found: the file, and its format, `writtenBy` and content version, or the content it names that this build lacks (*as built, Phase 13*) | The game shows the address |

The game starts each intent and catches `ActivityNotFoundException`, rather than checking first. That way the manifest needs no `<queries>` block (Android 11+ package visibility) — one less declaration.

### 5.4 The static URLs (GitHub Pages) — permanent (§6)

| Method and path | What | Called by |
|---|---|---|
| `GET https://rameshkumark24.github.io/bazaar-boss/` | The waitlist page (built) | People |
| `GET …/bazaar-boss/privacy/` | Privacy policy, current version (CR15): v1, live since 2026-12-09 (Phase 7) | The app's Settings; Play Console; people |
| `GET …/bazaar-boss/privacy/v1/`, `…/v2/` | Every dated version, kept forever | Old builds (§6); the audit trail (H2-10) |
| `GET …/bazaar-boss/terms/` | Short terms, current version (Phase 7): game money has no value, no prizes, no warranty, Indian law, the contact. v1, live since 2026-12-09 | The app's Settings; people |
| `GET …/bazaar-boss/terms/v1/`, `…/v2/` | Every dated version, kept forever (decided by the owner 2026-12-07) | Old builds (§6) |
| `GET …/bazaar-boss/notice/ta/`, `…/notice/hi/` (M4) | The ads notice in Tamil and Hindi (CR21) | The consent screen's links |
| `GET https://rameshkumark24.github.io/app-ads.txt` (M4) | AdMob's publisher line — it must sit at the root of the developer website named on Play (RESEARCH L-6) | AdMob's crawler |

There's no authentication on any of them: they're public by design and hold no personal data.

### 5.5 *Later:* Google's SDK calls — the shapes we use

| SDK | Calls | What we send | What we keep |
|---|---|---|---|
| **AdMob** (M4) | Initialize — only after the gate passes (DR30). Set `maxAdContentRating = T` in code too (CR23). Load a rewarded ad for one unit ID → loaded or failed. Show → earned reward → dismissed. Method names follow the SDK chosen at M4 (TD-16) | The ad unit ID | Nothing from the SDK. Our own: the reward once (by nonce) and the daily count |
| **Play Billing 9** | Build the client with pending purchases enabled for one-time products [T16] → connect → query product details for INAPP product IDs → launch the billing flow → acknowledge → query purchases (INAPP) at each launch | Product IDs | Owned product IDs only. **Purchase tokens are never stored** after acknowledgement (PRD §8.5 "Never collected") |

---

## 6. ⭐ The old-build rule

### 6.1 What an eight-month-old build still "calls" here

There's no API of ours for an old build to break. Its whole world is offline. But every build carries promises baked into it, and **every one of those is permanent**:

| Baked into every build | The rule |
|---|---|
| The privacy-policy URL, the terms URL and the notice-page URLs | Never moved or deleted. A new policy version is added at `/privacy/vN/` and becomes the page at `/privacy/`; the terms, the same at `/terms/vN/`. Old versions stay. The current policy must describe **every build still installed**: the ads version covers the ad-free builds too.<br>*Doc check 12:* a policy takes the next free number. v2 is the one that names crash notes, before the closed test (Phase 30); the purchases' and the ads' policies, which the docs also called v2, come after it |
| The game's email address (used by Report a problem) | Kept for as long as any build that uses it may exist |
| *M4:* the AdMob app ID and ad-unit IDs | Never deleted while any build ships them. New placements get new units; old ones stay alive |
| *Purchases:* product IDs | Never deleted or reused. A changed product gets a new ID; the old one stays restorable |
| The content IDs referenced by saves (items, customers, regulars, clues, the line IDs in a haggle's history) | Permanent. The `ids-ever-shipped.txt` guard (§4.11) fails the build if one goes missing. Every release adds its own to the list (*Phase 30*); the menus' words (`ui_…`), categories, personalities and Today's specials aren't on it, because no save names them |
| The save format | Every build reads every older format (§6.3). No build writes an older format. A newer format is never touched (§4.10) |
| *M4:* consent notice versions | Each version's text is archived on GitHub Pages. A new version asks again (DR34) |

### 6.2 The version numbers

| Number | Where | Rule |
|---|---|---|
| `versionCode` | The Android build | +1 for every upload to any track, never reused: `bundleRelease` refuses one that a tag already has (*Phase 30*) |
| `versionName` | Shown in Settings | `MAJOR.MINOR.PATCH` |
| `formatVersion` | The save | +1 for any change to the save's shape. Each change ships with a migration function and a test fixture |
| `contentVersion` | The content pack | +1 for every content change; written into the save for diagnostics |
| `noticeVersion` (M4) | The consent record | +1 whenever the ads notice text changes |

### 6.3 Migrations

**How they work:**
- `SaveMigrator` runs a chain of pure functions, `v1 → v2 → … → current`, on the parsed JSON, before it becomes a `GameState`.
- **Every released format leaves a fixture behind:** a real save from that build, in `logic/src/test/resources/saves/vN.json`. `v1.json` is one: day 2, in the middle of a haggle, written by a release build and still byte-identical after the next release was installed over it (*Phase 30*).
- A test loads every fixture and migrates it to the current format, and that must succeed forever.

**Three more cases:**
- **Auto Backup restoring across versions:** an old backup restored into a new build migrates normally. Android doesn't restore a backup from a *newer* app version unless `android:restoreAnyVersion` is set; we don't set it. *Confirmed on Android 16 and 9 in Phase 24 (LLD U13):* the older build starts with no files, so the player gets a new game, not the newer-save block. That block is for a save already on the phone.
- **Old builds on players' phones:** they keep working forever, because nothing they need is remote.
- **No forced updates:** there's no server to force one (IDEA §4). The only "update" message is the newer-save guard.

---

## 7. Auth, sessions and deep links

| Topic | This app |
|---|---|
| **How a user signs in** | **They don't.** No accounts, sign-in or names (PRD §5 "Online", F1 AC1, F16) |
| Where a token lives; how it refreshes | No tokens exist, so there's nothing to refresh, expire or fail mid-action |
| What replaces a "session" | The save. "Mid-action" failures are a process death (§4.10: done once or not at all) and a full phone (F15 AC4) |
| Signing out here, or from another device | Doesn't exist. The nearest thing is **Start over** (F17). Data held off the phone (support emails, the waitlist) is deleted on request by email, within 7 days (CR12) |
| *Later:* Google Play's account | Play Billing uses whichever Google account the Play Store has signed in; the app never sees credentials. Owned items follow Play's answer at each launch |
| *Later:* the age and consent "session" | The compliance record is read at every ad offer (DR30). A withdrawal takes effect at once (DR34). It's never backed up, so a new phone asks again (DR35) |
| **Deep links** | **None in v1.** The app's own only intent filter is MAIN/LAUNCHER: no app links, no custom schemes. The one other exported component is AndroidX's `ProfileInstallReceiver`, which only callers with the system's `DUMP` permission can reach (§4.7, TD-30). AndroidX also merges in `androidx.startup`'s `InitializationProvider`, not exported, which runs the profile installer at start-up and sends nothing (verified in the built APK, 2026-11-25). Nothing can open the app into a particular screen |
| A cold start | Always the voice picker (first launch), or exactly where the save says: the stall, a haggle in progress, or a paused auction (F15) |
| Cold start into a "protected" screen | There are none. Ads, the consent screen and Start over can't be reached by any external link — only by taps inside the game |
| *Later:* notification taps (DR39) | An explicit, immutable PendingIntent to the launcher with `open=workshop&itemId={id}`.<br>• **Cold start:** load the save, then go to the workshop if the item still exists. If it doesn't, go to the stall with a one-line note (IDEA §4 "This no longer exists").<br>• **Already running** (`onNewIntent`): stay where the player is, and show a banner. Never leave a haggle or an auction.<br>• **The game in the foreground:** no notification is posted at all (APP-FLOW.md §1.6) |
| *Later:* returning from the billing sheet | It returns to the same activity; the purchase arrives through the listener (§3.3) |

---

## 8. State

| Kind | What | Where |
|---|---|---|
| **Server state** | **None in v1.** *Later:* owned products, product details and ad availability — held in memory, refreshed at launch or when the shop opens | Memory, plus the `bb-entitlements` cache (§4.6) |
| **Local UI state** (never saved) | The screen stack, animations, the slider before a commit, godown filter and sort [A — not remembered between visits], scroll positions, hint bubbles, the pause overlay, whether "Earlier offers" was opened (*Phase 11:* a restart shows the history collapsed again) | Memory, on the render thread |
| **Persisted device state** | The save, its backups, settings, crash notes. *Later:* compliance and owned items | Files and preferences (§4.5, §4.6). **Secure storage: none needed** — nothing on the phone is secret: no tokens, no keys. The upload key never touches the phone. **MMKV:** that's a React Native library — not used |
| **Derived — never stored** | Everything below is computed from the facts above:<br>• the mood word (from `mood` and the personality)<br>• the goal bar's percentage<br>• the found count<br>• haggles per day played<br>• today's profit and the kanakku totals<br>• formatted ₹ text<br>• "can afford" flags<br>• whether Today's special is available<br>• whether the player is "broke" (F11)<br>• the reputation label<br>• Share my stats' text | Storing these would let them disagree with the facts |
| **Stored on purpose, although it looks derivable** | `walkAway` (fixed at the start of a haggle, DR6) · rivals' `estimate` (fixed at the peek; rivals bid from it) · `lot` (fixed before the peek, DR15) · the `rng` state | They're inputs, not views. Recomputing them could change them |

**Who may touch the state:** only the render thread mutates `GameState`. Android callbacks (billing, ads, intents) come in on the main thread and hand work over with `PlatformServices.post`, the activity's own `postRunnable`, never `Gdx.app`'s (LC-1).

---

## 9. Third parties

| Third party | Why | Cost | When it's down | Native code? | Player data it receives (→ PRD §8.5) |
|---|---|---|---|---|---|
| **libGDX** (+ its native library) | The engine (TD-01) | ₹0 | Can't be down — it's bundled | **Yes** (`libgdx.so`). That doesn't cost us anything: we have no over-the-air updates, so every change is a Play release anyway (TD-10) | **None** |
| **AndroidX Core** (FileProvider) | Share files without a storage permission | ₹0 | Bundled | No | None |
| **Google Play** (distribution, Android vitals, the tester list) | The store | Already paid | New installs and updates wait; installed games are unaffected | — | Crash and freeze reports, through Android, from players who allow diagnostics. Testers' emails. (Data-table rows) |
| **Android Auto Backup** | Progress survives a new phone (F15 AC5) | ₹0 | Backups are delayed | — (the OS) | Save + settings → **the player's own Drive**, end-to-end encrypted on Android 9+ phones that have a lock screen [T12]. We can't read it |
| **GitHub Pages** | Policy, notices, app-ads.txt, the waitlist page | ₹0 | The policy link fails to load for a while | — | Visitors' IP addresses, logged by GitHub (data-table row) |
| **Google Forms / Sheets / Gmail** | The waitlist, the requests log, the support inbox | ₹0 | Sign-ups fail; mail waits | — | Waitlist rows; requests; reports the player chose to send (data-table rows) |
| **Build-time only:** gdx-freetype, JUnit 5, Gradle, Android Studio. gdx-tools isn't used: the font baker writes its own files (Phase 6) | Building | ₹0 | Can't build until it's back | — | **Nothing — never shipped** |
| *M4:* **Google Mobile Ads SDK** | Rewarded ads | ₹0 (it earns) | "No ad right now" (DR32) | Yes — a library that needs a Play release, like everything else | IP address, interactions, diagnostics, advertising ID, app set ID — **consenting adults only** (the SDK row of the data table) |
| *M4, only if ever shipped to the EEA/UK:* Google's consent SDK (UMP) | EEA/UK consent | ₹0 | — | Yes | Consent signals — **redo the data table first** (CR27) |
| *Purchases:* **Play Billing Library 9** | Cosmetic purchases | 15% of sales | "Can't reach Google Play" / "Payment pending" (DR38) | Yes | Order data, held by Google Play (data-table row) |
| **Rejected:** Sentry, Firebase Analytics/Crashlytics, Supabase, RevenueCat, Expo/EAS, ad mediation networks | — | — | — | — | Each would add a recipient of player data to the table. That's why they're out (§1.1) |

---

## 10. Observability

**What's logged:**
- **Development builds only:** structured lines such as `BB/haggle event=offer price=350 mood=-20 patience=3 round=2`. Game numbers only — there's no personal data to log.
- **Release builds:** nothing of ours. A build that isn't debuggable sets libGDX's log level to none (Phase 8a), and the manifest guard keeps every release build that way; the crash note is the only record (F19). libGDX's GL view still writes two lines about its GL context straight to Android's log, with no data in them (BUILD-PLAN K9).
- **Never logged, in any build:** the compliance record, purchase tokens, ad identifiers. We never read the advertising ID ourselves.

**The three numbers that say the core loop is healthy:**

| # | Number | Healthy | Where it comes from |
|---|---|---|---|
| 1 | **User-perceived crash rate and ANR rate** | Below Play's bad-behaviour thresholds — **crash 1.09%, ANR 0.47%** overall, **8%** per phone model [T13]. Aim for half of that [A] | Android vitals, automatically, for every player who shares diagnostics |
| 2 | **Haggles per day played** | **≥ 20** — PRD Check 2 | Share my stats — testers, and players who choose to send it |
| 3 | **Game days finished ÷ game days started** | **≥ 70%** [A]. A day abandoned halfway means the loop broke, or the day dragged | Share my stats |

**The honest limit:** after the public launch, only number 1, plus Play Console's retention and ratings, are visible without asking anyone. Numbers 2 and 3 come only from testers and players who send their stats. That's the price of collecting nothing (H3), and it's accepted.

**Where crashes go:**
- **Android vitals** (Play Console).
- The **crash note on the phone**, which leaves only inside a report the player sends (F19).
- The crash handler passes every crash on to Android's own handler, so vitals still counts it (§4.7, flag 7).

**What alerts the owner** — there's no paging; a weekly review of about 15 minutes fits the 5 hours a week:
- Play Console email notifications, including Android vitals — **ME: switch them on in Play Console.**
- A Gmail filter on "Bazaar Boss:" subjects: label and star.
- *M4:* AdMob policy emails, and the ad review center checked weekly (H2-6).

**Development-time measurements:**
- The dev menu on the phone (debug builds): *since Phase 11,* the p95 of the render's time on the CPU, act and draw, over the last 300 frames drawn (`core.app.FrameTimes`). It leaves out the GPU's work and the buffer swap, so it isn't F20 AC3's whole frame: Phase 29a measured that with `dumpsys SurfaceFlinger --latency` (BUILD-PLAN K18). Commit time and heap aren't shown: Phase 29a read the heap with `dumpsys meminfo` and timed the commits in a throwaway build.
- The simulator report: bot results by personality (DR11), dead-end count (F11), predicted time to the shop (Check 3).

**Shipping safely** — a bad release can't be rolled back (§0.5):
1. Internal track first, then closed testing.
2. A staged production rollout: 20% → 50% → 100% [A].
3. The release checklist from H4-17: merged-manifest permissions ↔ Data safety ↔ the data table; a screenshot of AdMob's console (M4).
4. Test the **release** build on the phone before uploading — code shrinking only happens in release builds.

---

## 11. The five decisions that are expensive to reverse

| # | Decision | What it rules out |
|---|---|---|
| 1 | **libGDX + Java, Android only** (TD-01, TD-02) | Native Tamil and Devanagari text (Q10 would need a separate text renderer). **Screen readers** — TalkBack can't read a GL game screen. iOS without a Mac. The React Native and Compose ecosystems. Changing it means rewriting every screen; `logic` would survive (§2.3) |
| 2 | **No server, no accounts; one local save document** (TD-03, TD-04) | Cross-device saves beyond Android's own backup. Leaderboards, gifting, trading, live events. Server-checked purchases. Remote config and A/B tests. Funnels. Adding any of these is a redesign (H4-19) |
| 3 | **The save format: one versioned JSON document, integer money and time, permanent IDs** (TD-04, TD-05) | Ever dropping an old format. Migration code only grows, and every released format must load forever (§6). Paise never existed (in-game money only — fine) |
| 4 | **App identity: app ID `io.github.rameshkumark24.bazaarboss`, Play App Signing, the upload key** | Changing the app ID means a brand-new app with zero installs. Play App Signing can't be switched off. A lost upload key needs Google's reset (H5-5) |
| 5 | **No over-the-air updates; content inside the app; no internet in v1** (TD-10) | Hot-fixing a line or an economy number without Play review (hours to days). Remote kill switches. Fetched events. Over-the-air experiments. Every fix is a release (§10) |

**Close runners-up:** Latin-only baked fonts (part of decision 1), minSdk 24 (raising it later is easy), portrait-only (shielded on tablets by `appCategory="game"` [T11]), and integer-only deterministic logic (cheap to keep, costly to retrofit).

---

## 12. What breaks at 10× the numbers in §0

At 10× we have no server, so nothing of ours runs out of capacity. Here is what *does* break, in the order it would hit:

| Order | At 10× … | The specific first thing that breaks | Fix, decided now |
|---|---|---|---|
| **1st** | The waitlist: 1,600 sign-ups at "go" → **16,000** | **The one launch email.** Gmail stops at more than 500 recipients in one email, or more than 500 emails a day [T20]. 16,000 ÷ ≈ 450 a day = **36 days** of sending, and mass email from a free account invites spam flags. Even at 1× it takes 4 days | ≤ 1,600 sign-ups: send in daily batches of ≤ 450, BCC, oldest first. More than that: before sending, choose between a Google Group, as Gmail itself suggests [T20], and a free tier of an email service. Either one **adds a recipient of the list — update the data table first and tell the list** (PRD §8.5) |
| 2nd | Players: 39 → **390** a day in month 12 | **The owner's inbox against 5 hours a week.** At 1 report per 50 monthly players [A], ~80 emails a month at ~7 minutes each ≈ 9 hours a month — nearly half the budget. *With purchases:* the 48-hour acknowledgement promise (CR32) | Canned replies for the top 5 reasons; bring the Help page forward (IDEA screen 22); log every request (H2-10) |
| 3rd | One player's godown: 60 → **600** items (if Q9's limit isn't set) | **The godown screen's layout.** A scene2d table of ~600 rows is thousands of UI objects, and the layout stutters on a 2–3 GB phone. The save grows to ~150 KB per commit — still fine | Q9's limit (60) prevents it. Otherwise, a recycled list that draws only the visible rows |
| 4th | Content: 40 → **400** items; ~1,500 → **15,000** lines per voice [A] | **The human read-through** (CR4): weeks per voice for the Hinglish reader. Memory is fine — only one voice plus English is loaded (≈ 2 MB) | Write short (IDEA §5.2). Budget the reading per update |
| — | Ads: 35 → **350** loads a day | Nothing technical. The invalid-traffic risk grows (H5-10) | The cap, completed-only rewards, test ads for testers |
| — | GitHub Pages: 0.63 → **6.3 GB** a month | Nothing: under the 100 GB soft limit [T19] | — |

---

## Tuning table

These are the economy numbers that Q9 leaves to tuning. Fill this table as the simulator and the haggle lab settle each value. The PRD holds the targets; this table holds the numbers.

*Phase 29 (2026-12-31) tried every number that can move the pace, one at a time.* "38 minutes" below is the median to the shop, over 120 games for each of `Pace`'s three players, with everything else as it is now; samples that size stray by about 2 minutes, so a smaller difference says nothing. The prediction itself plays 300 games a player and says **37 minutes** (`sim/reports/pace.csv`). A number moved only if a target needed it. One did: the starting cash. [A] stays on each number until people have played: the simulator can't say how a number feels.

| Parameter | Value | Set on | Simulator run / evidence | Target it serves |
|---|---|---|---|---|
| Godown limit | 60 [A — Q9 recommendation] | 2026-12-22 (`tuning.json`'s `godownLimit`; under `auction` until Phase 18) | *Tried 2026-12-31 (Phase 29):* 30 or 100 changes nothing: these players never fill it | §12, 3rd |
| Welcome-back gap | 3 calendar days [A — Q9 recommendation] | 2026-12-23 (Phase 20a; `tuning.json`'s `comeBack.welcomeGapDays`) | *Tried 2026-12-31 (Phase 29):* 7 days changes nothing. The simulated player comes back after such a gap every third sitting, and takes the lot | DR28 |
| The welcome-back lot: items · price | 4 · 3,000 bp of their worth, never below what scrapping them pays and its margin [A] | 2026-12-23 (Phase 20a) | *Tried 2026-12-31 (Phase 29):* 6 items, or 5,000 bp, changes nothing. `market-days.csv`'s `starter_lots`: no dead end, and the minutes to the shop don't move | DR28, HE-2 |
| A special visitor: how far below the usual their walk-away price is · a regular comes | 1,500 bp of the worth · every 2nd in-game day [A] | 2026-12-23 (Phase 20a) | *Tried 2026-12-31 (Phase 29):* none or 3,000 bp, and a regular every 4th day: 38 minutes each. `market-days.csv`'s `specials`: over 900 games, 40.9 minutes to the shop with them and 40.7 without (*measured in Phase 20a*) | DR26, F3 |
| In the simulator: market days a sitting · sittings to a 3-day break | 8 · 3 [A] | 2026-12-23 (Phase 20a) | A guess at how people come back, until Check 1 measures it | DR26, DR28 |
| Bohni: how much lower a buyer's walk-away price is before the day's first sale | 500 bp [A] | 2026-12-06 (Phase 9) | *Tried 2026-12-31 (Phase 29):* none gives 32 minutes and 1,000 bp gives 42, and DR11 and DR11a hold at both. Kept: it is a small gift a day, felt but not a strategy | PRD F2, Q8 |
| Walk-away spread: how far each walk-away price is drawn either side of the personality's usual share of the item's worth | 1,000 bp of the worth [A] | 2026-12-14 (Phase 12a) | Phase 12a, item 3. *Tried 2026-12-31 (Phase 29):* 500 bp gives 39 minutes and 1,500 gives 35; DR11 and DR11a hold at both | PRD DR6: no two customers of a kind take the same price, so a price can't be learned by rote |
| Goal: the shop's target · Periyappa's head start | ₹8,000 · 2,000 bp, so ₹1,600 [A] | 2026-12-23 (K31; ₹25,000, so ₹5,000, since Phase 12a) | `market-days.csv`: careful players who close deals (`honest`, `last-price-first`, `reader`) had the shop after about 42 minutes, on day 12 to 14, with ₹2,500 to start; 37 since the ₹3,000 (Phase 29, below) (*41 before Phase 22's second seller, EF-1*). **The gate plays 300 games a player since Phase 22:** it played 10, and samples of 10 swing from 32 to 51 minutes, so it passed or failed by luck. At ₹25,000 it was 71–95 minutes. *Tried 2026-12-31 (Phase 29):* ₹7,000 and ₹9,000 move it by about 3 minutes each way. Tried and dropped, each at ₹12,000: more customers a day, a fifth display slot, ₹4,000 to start with. The first two make each day longer, not each minute worth more; the third helps weak play most, and still leaves the reader at 58 minutes | PRD F7 AC1, AC5 |
| How long a person takes, in the simulator (`sim.PlayTime`) | A tap at the stall 2 s · a haggle opening 5 s · each move 4 s · a result 4 s · an item from the sack 1 s · Sort 6 s · the kanakku 8 s; the auction by its own clock [A]. A day comes to about 3 minutes | 2026-12-23 (K31) | Nobody's play has been timed yet: the owner can, on the phone (BUILD-PLAN K46), then Check 3 | PRD F7 AC5 |
| Reputation: start · a fair deal · bad faith · patience step · markup swing | 50 · +1 · −3 · 25 points a round · 3,000 bp [A] | 2026-12-06 (Phase 9) | *Tried 2026-12-31 (Phase 29):* a start of 25: 36 minutes; +2 a fair deal: 39; −6 for bad faith: 37; 10 points a round: 38; no markup swing: 35; 6,000 bp: 37, but the reader needs 56, so a bigger swing punishes the most careful player | PRD F8: "−3 reputation: lowballed a collector" (AC1); a change applies from the next customer (DR23) |
| Display slots in the shop · what a found-out fake costs | 6 · −1 each, a third of bad faith's −3 and at least 1 [A] | 2026-12-22 (Phase 19) | The pace ends at the shop, so the simulator does not judge the slots there. The fake: a third of bad faith, because the player may not have known (Q5) | PRD F7, DR22 (Q5) |
| The stall: display slots · customers a day · waiting at once | 4 · 5–8 · 3 [A] | 2026-12-14 (Phase 14) | Phase 14, item 4. *Tried 2026-12-31 (Phase 29), with ₹2,500:* 3 slots 41 minutes, 5 slots 45, against 42; 4–7 customers 42, 6–9 41. With ₹3,000, 2 waiting at once: 37 | PRD F6, DR40 |
| Rarity weights: how often a seller brings a common, an uncommon or a rare item | 60 · 30 · 10 [A] | 2026-12-15 (Phase 15) | `ItemFactoryTest` draws 40,000. *Tried 2026-12-31 (Phase 29):* 70 · 25 · 5 gives 44 minutes, 50 · 30 · 20 gives 28: the strongest lever of all, and the one that decides whether a rare find feels rare, so it stays | PRD F4: a rare find stays rare; the pack holds 17 common, 16 uncommon and 7 rare items |
| The auction: peek · countdown | 10 s (PRD §7.6) · 5 s, starting again at every bid and on resuming [A] | 2026-12-22 (Phase 17) | *Tried 2026-12-31 (Phase 29):* an 8 s countdown: 38 minutes. How long a peek and a countdown should feel is for people, not the simulator | PRD F5 AC2; HE-6 |
| The auction: a lot's size · items the peek shows | 3–5 · 2 [A] | 2026-12-22 (Phase 17) | *Tried 2026-12-31 (Phase 29):* 3–4 items: 39 minutes; 4–6: 34; a peek of 1: 37. A peek of 3 is not allowed with a lot of 3: something must stay unseen | PRD F5: part of the lot; a lot is drawn as sellers' items are (F4) |
| The auction: bid steps · where bidding opens | +₹50, +₹100 (APP-FLOW §2.2) · 3,300 bp of the lot's worth as the peek shows it, and never above the lower rival's `budgetMin` [A] | 2026-12-22 (Phase 17; the cap in Phase 20, K26) | *Tried 2026-12-31 (Phase 29):* opening at 3,000 bp: 37 minutes; steps of ₹100 and ₹200: 35. `sim/reports/lot-prices.csv`: 0 of 4,000 lots unsold; without the cap 38% of the big ones were | PRD F5: a morning always has an auction worth watching |
| The rivals: an estimate's stray · a favourite's worth · answering a bid | ±2,000 bp · +2,500 bp on a peeked favourite · 0.8–2.5 s [A] | 2026-12-22 (Phase 17) | *Tried 2026-12-31 (Phase 29):* a stray of 1,000 bp: 37 minutes, 3,000: 35; no favourite: 32, and small lots go for 48% of their worth; 5,000 bp on one: 40 | PRD F5, DR16: they bid from the peek only |
| The rivals: budgets · risk | Murugan ₹1,500–4,000 · 5,000 bp; Selvi ₹1,200–3,500 · 6,000 bp [A]: a dealer pays about half of what they think a lot is worth | 2026-12-22 (Phase 20, K26; ₹1,500–3,500 · 9,000 and ₹1,200–3,000 · 10,500 since Phase 17) | `lot-prices.csv`: with only the rivals bidding, a lot under ₹2,500 goes for 53% of its worth, one to ₹5,000 for 45%, a bigger one for 27%. Before, 82%, 53% and 31%, so the lots a new player can pay for made the least. Dearer rivals were tried too: every one slowed the shop down. **Again on 2026-12-31 (Phase 29), for the big lots:** Murugan to ₹5,000 or ₹6,000, or both ₹1,000 or ₹2,000 richer, lifts them from 27% to 32% of their worth at the very most, and that costs about 7 minutes. Kept: a big lot is a bargain for whoever has saved the cash, and it still takes about ₹2,000 to win (K26) | PRD F5: each has a budget and a risk appetite; the stall → shop pacing |
| The floor: "broke" · the loan · its share of each sale | cash and known stock worth under ₹500 together · ₹1,000 · 2,000 bp, at least ₹1 [A] | 2026-12-22 (Phase 20) | `sim/reports/market-days.csv`: no dead end in 12,800 days, with the player broke 906 times (*954 with ₹2,500 to start; 879 before Phase 20a's specials and starter lots; doc check 9*). *Tried 2026-12-31 (Phase 29):* broke at ₹300 or ₹800, a loan of ₹500 or ₹1,500, a share of 1,000 or 3,000 bp: no dead end with any, and careful players never go broke. ₹300 leaves a player poor for longer (1,440 times), and ₹500 lent means more loans (373 against 260) | PRD F11, DR3, DR4 |
| Starting cash | ₹3,000 | 2026-12-31 (Phase 29; ₹2,500 since Phase 6) | `sim/reports/pace.csv`: 37 minutes to the shop. Over four separate sets of 900 games, ₹2,500 gave 41–42, ₹2,750 38–39, ₹3,000 36–37 and ₹3,250 35. Why move it: 42 sat near the top of 30–45, real players make mistakes these three don't, and Check 3 also asks for ±25% of the prediction, which from 37 covers all of 30–45 and from 42 doesn't. It also leaves the first seller's price further inside the cash (EF-1) | Stall → shop in 30–45 min (Check 3); no dominant bot (DR11); no dead end (F11) |
| Item and scrap prices | 40 items, ₹300–6,000; scrap ₹10–500 (`items.json`) [A] | 2026-12-15 (Phase 15) | *Tried 2026-12-31 (Phase 29):* every item 10% cheaper gives 40 minutes, 10% dearer 32; scrap 20% lower changes nothing. HE-2 holds: the best item bought to scrap loses ₹40 | Stall → shop in 30–45 min (Check 3); HE-2 |
| Tier prices | One tier in v1, the shop: the goal's row above | 2026-12-23 (K31) | The goal's row | PRD F7 |
| Patience per personality | Emotional 4 · tough 5 · rushed 1 · collector 5 · con artist 6 (`customers.json`) [A] | 2026-12-14 (Phase 12a) | *Tried 2026-12-31 (Phase 29), with ₹2,500:* one more or one fewer for the four others: 42 and 41 minutes against 42, and DR11 holds. The rushed buyer at 2 breaks DR11a: `impatient` then closes every deal too, so careless play couldn't lose | DR11, DR11a, F3 |
| Bazaar rounding steps | To ₹1 under ₹100, then ₹5; ₹10 from ₹1,000; ₹50 from ₹10,000; ₹100 from ₹1,00,000 (`market.json`) | 2026-12-01 (Phase 8) | *Tried 2026-12-31 (Phase 29):* ₹10 only from ₹2,000: 43 minutes against 42, so nothing | Prices a bazaar would say (PRD §7) |

---

## Findings for the PRD

Writing this file turned up four things for the PRD. **All four were applied on 2026-11-24, as recommended** — see the PRD's change log.

1. **DR26's clock guard could punish an honest player.** If a phone's date jumps a year ahead by mistake and is then corrected, the old rule meant no Today's special for a year. **Applied:** a backward jump of more than 2 days counts as a clock correction and resets to today (PRD DR26, F6, §7.7).
2. **Screen readers can't read the game** (§11, decision 1). **Applied:** recorded in PRD §5 as a known limit.
3. **Q6 changes one save field** (`goalProgress`). **Applied:** Q6 is decided — the bar counts profit earned since the last tier, and the upgrade costs no cash (PRD F7). The field stays (§4.5).
4. **Large screens are handled.** Android 16 ignores the portrait lock on screens ≥ 600 dp unless the app is a game, and `android:appCategory="game"` covers that [T11]. No PRD change — noted so nobody removes the attribute.

**Found by the empty project (2026-11-24):**

5. **AndroidX adds an app-private permission.** **Applied** as a precision fix: PRD F20 AC2 and CR13 now name it (TD-24). The product promise is unchanged: no device permission besides vibration, and no internet.
6. **Android showed "Viewing full screen" at first launch.** It covered the first screen within the first 5 seconds, against PRD F1's "nothing in the way" (AC1, AC4). **Applied 2026-11-24, as recommended:** the status bar stays visible (TD-25).
   - The cause wasn't only the theme. libGDX's `useImmersiveMode` defaults to true, and its `initialize()` always sets `FLAG_FULLSCREEN` [T34].
   - **Verified** on a fresh install, with Android's record of dismissed notices cleared: the status bar and navigation bar both show, and no notice appears.

---

## Decision log

Append new entries; never overwrite. Each entry's "rules out" is what the decision costs.

| ID | Date | Decision | Options considered | Why | Rules out |
|---|---|---|---|---|---|
| TD-01 | 2026-11-24 | **Engine: libGDX 1.14.2, Java** | Expo/React Native; native Kotlin + Compose; Godot 4; Flutter + Flame; Unity | Already decided [F] (IDEA §6). The owner's engine is Java (Q11). Game-style rendering on cheap phones (F20). A desktop window for iteration. **Tiebreaker over Compose:** the decision and the reuse | Free Indic text shaping; screen readers; the RN/Compose ecosystems |
| TD-02 | 2026-11-24 | **Android only** | + iOS through libGDX (needs a Mac and Xcode); Expo's cloud builds | PRD §5 (iOS not planned); the owner's Windows PC; Apple's $99 a year only if iOS ships | iOS until there's a Mac and a yes |
| TD-03 | 2026-11-24 | **No server, no accounts** | Supabase; Firebase | PRD §5 (Online, ₹0 to run), CR13, H4. Supabase's free projects pause after a week idle [T22] | Everything listed in §11, decision 2 |
| TD-04 | 2026-11-24 | **The save: one versioned JSON document, atomic commits (temp + fsync + rename), 2 backups, CRC header** | SQLite/Room; an event log; Preferences | Exactly-once with no journal (PRD §7.10); ≤ 50 KB; the same code runs in the simulator | Ever dropping an old format (§6) |
| TD-05 | 2026-11-24 | **Types: `long` rupees, `int` basis points, `long` epoch ms and epoch days, monotonic durations** | `double`; `BigDecimal`; `java.time` | No float error; deterministic; no `java.time` on Android 7 | Paise (never needed) |
| TD-06 | 2026-11-24 | **Determinism: our own PRNG, integer math, sorted iteration, injected Clock** | `java.util.Random`; floats; HashMap iteration | The simulator must predict the phone (Check 3, DR11) | Nothing significant |
| TD-07 | 2026-11-24 | **Modules: `logic` (pure Java) / `core` / `android` / `lwjgl3` / `sim` / `tools`** | One module | Tests and the simulator run the real rules; an import guard keeps `logic` pure | — |
| TD-08 | 2026-11-24 | **Build: AGP 8.13.2, compile/target SDK 36, minSdk 24, JDK 21, Java `--release 8`** | Liftoff's default AGP 8.9.3; AGP 9.5; Java 17 language level | AGP 8.9 supports API 35 at most [T7], but Play requires 36 [T10]; 8.13 supports 36.1 [T8]. AGP 9 is a major version that libGDX's templates haven't adopted. `--release 8` blocks APIs missing on Android 7. **Tiebreaker for 8.13 over 9.5:** match the templates; move when target API 37 becomes required (expected ≈ Aug 2027 — not yet published [T10]) | AGP 9 features until then |
| TD-09 | 2026-11-24 | **No crash or analytics SDK. Android vitals + an opt-in crash note** | Sentry; Firebase Crashlytics/Analytics | PRD §8.5 Never; CR13, CR14; H5-3 | Funnels and live crash alerts |
| TD-10 | 2026-11-24 | **No over-the-air updates; content inside the app** | EAS Update; remote JSON | H1-3 (hijack risk; needs the internet); CR13 | Hot fixes without review |
| TD-11 | 2026-11-24 | **Content: CSV and JSON in git → validator → assets; an `ids-ever-shipped` guard** | Live Google Sheets; hand-written JSON | Reviewable diffs; no network in the build; the old-build rule | — |
| TD-12 | 2026-11-24 | **Fonts: Noto Sans baked at build time — Latin + ₹, 3 sizes; a charset check** | FreeType at runtime | L-11; size; F13 AC3; no missing-glyph boxes | Native Indic script (Q10) |
| TD-13 | 2026-11-24 | **Sharing through FileProvider (`cache/share/` only) and intents** | MediaStore; uploading from the app | No storage permission; nothing leaves without the player (F12, F18) | — |
| TD-14 | 2026-11-24 | **Reports through a `mailto:` intent** | An in-app form posting to a server | No internet, no server (CR13); the player sees everything first (F19) | Structured bug reports |
| TD-15 | 2026-11-24 | **Guards inside the build: permission allowlist, both backup-rule files, the FileProvider paths, exported components** | CI-only checks; manual checks | They hold on any machine (H2-8, H4-1, H4-13) | — |
| TD-16 | 2026-11-24 | **Ads (M4): Google's SDK — Legacy 25.5.0 (min API 24 [T17]) or Next-Gen [T18], chosen at M4. Rewarded only; loaded after the tap; initialized only after the gate; no mediation** | Interstitials (dropped); mediation; preloading at launch | DR30–DR33; data minimisation. **Tiebreaker at M4:** whichever Google recommends for new apps, with the same data disclosure. **Check at M4 that the SDK makes no network call before `initialize()`** (H4-2) | Ad income from other networks |
| TD-17 | 2026-11-24 | **Purchases: Play Billing 9.x, client-only, no RevenueCat, no server check** | RevenueCat; a verification server | v8 is deprecated from Aug 2027 [T15]; H5-11; one fewer data recipient | Server-verified receipts |
| TD-18 | 2026-11-24 | **Hosting: GitHub Pages, with versioned policy URLs** | Netlify and similar | Already owned; free; versioned in git; within its limits [T19] | E-commerce on that host [T19] |
| TD-19 | 2026-11-24 | **UI: scene2d.ui with styles built in code** | Skin JSON; a custom UI | Release-build shrinking breaks reflection; D2 | — |
| TD-20 | 2026-11-24 | **Edge-to-edge with safe insets; `appCategory="game"`; predictive back via `enableOnBackInvokedCallback` + `setCatchKey(BACK)`** | Opting out (no longer possible at API 36 [T11]) | API 36's rules [T11]; libGDX support [T4]; F15 AC6 | — |
| TD-21 | 2026-11-24 | **The project is written by hand from liftoff's template, not generated with liftoff.** *Corrects §1.2 and §1.3* | Running the liftoff app; hand-writing | Liftoff has no command-line mode [T33], and this step had to be reproducible from the command line. The hand-written build has the same shape and lives in git | Liftoff's one-click extras (none are needed) |
| TD-22 | 2026-11-24 | **Toolchain as verified:** JDK 17 (the PC's `java`) runs the build; the Gradle 8.14.8 wrapper with a pinned SHA-256; JUnit 5.14.4; Groovy build scripts using `prop = value` assignments; javac `-Xlint:all -Werror` on the pure-Java modules; Android Lint with `abortOnError`, and its 4 intentional warnings suppressed in the manifest, with reasons. *Corrects TD-08's "JDK 21"* | JDK 21 (also on the PC); Gradle 9.x; JUnit 6 | JDK 17 is AGP's minimum and is already the default `java` [T8]. Gradle 8.14.x is the line AGP 8.13 is built for [T8][T30]. JUnit 6 needs Java 17. The old Groovy assignment syntax is removed in Gradle 10. Warnings fail the build from day one | Gradle 9 and AGP 9 features until the planned move (TD-08) |
| TD-23 | 2026-11-24 | **Test devices on this PC: Medium_Phone_API_36.1 (verified); LowEnd_A9 (API 28) for low-memory checks. API 24 is not testable yet**<br>**Updated 2026-12-31 (Phase 28): it is now.** `Android7_API24`, on Google's plain x86_64 image (revision 8, 400 MB, the owner's yes), with 1 GB of memory. The game installs and plays there, debug and release (LLD U17) | Download an API 24 image now; skip API 24 | The PRD's floor is Android 7.0 (F20 AC6), but this PC has no API 24 image. Download one with the owner's yes before the closed test. The real 2–3 GB phone is still Q13 | — |
| TD-24 | 2026-11-24 | **The permission allowlist includes AndroidX's app-private `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.** *Corrects §4.11's "VIBRATE only"* | Exclude AndroidX (impossible: libGDX's Android backend depends on it); strip the entry from the manifest | Found in the first build (`aapt2 dump permissions`). It's signature-level, defined by the app for its own receivers, and grants nothing. Stripping it could break AndroidX receivers on Android 13+. PRD F20 AC2 and CR13 now say so | — |
| TD-25 | 2026-11-24 | **The system bars stay visible: no immersive mode, no full screen.**<br>• `AndroidLauncher`: `useImmersiveMode = false`, and clear `FLAG_FULLSCREEN` after `initialize()`<br>• theme `Theme.Material.NoActionBar`<br>• also `useAccelerometer = false` and `useCompass = false`<br><br>At API 36 the game draws edge-to-edge behind the bars, so the UI keeps to the safe insets (TD-20) | Immersive full screen, accepting Android's notice; full screen without immersive mode | Android shows "Viewing full screen" over the first screen of an app that hides the bars — the first haggle (PRD F1). libGDX hides them by default [T34]. Turning off the unused motion sensors saves battery (F20) | Full-bleed, bar-free screens. The status bar's height is permanent UI overhead (≈ 80 px at 1080 × 2400) |
| TD-26 | 2026-11-24 | **Fonts: Roboto (UI) and Rozha One (what characters say), baked per text-size step; icons from Material Symbols.** *Supersedes TD-12's Noto Sans* | Noto Sans; Yatra One for the display face; Lucide or game-icons.net icons | DESIGN.md: the platform's own face for the UI, plus one display face picked for the subject. Rozha One stays crisp at 26 dp, where Yatra One blurs. Material Symbols are what Android players already read. All three licences allow bundling (DESIGN.md §8). If baked bitmaps look soft on high-density screens, M0 switches to distance-field fonts | Font-engine features at runtime (still none, L-11) |
| TD-27 | 2026-11-25 | **The save codec: explicit keys, no reflection. Repair before reject; a loading marker against crash loops; "newer" judged by `formatVersion`, `writtenBy` and unknown content; backups rotate at load only when something changed** | libGDX's reflection-based `Json`; reject on any invariant failure; rotate at every load | EDGE-CASES SV-1, SV-3, SV-6, SV-7, SV-8: R8 renames reflected fields, so every update would lose every save; a fixable save shouldn't cost a day; a crash in load mustn't repeat at every launch. *Changed in Phase 23 (the owner, 2026-12-25; BUILD-PLAN K36):* the marker can't tell a crash from a kill, so the save is given up only after two launches in a row die loading it. A backup still gets one try: `bak1` is often a copy of the save that failed, so a second try there would only add crashes | Saving an object by reflection |
| TD-28 | 2026-11-25 | **One game per process.** `launchMode="singleTask"`, plus finishing a launcher instance that isn't its task's root; one `SaveWriter` per process, drained on dispose; a generation number for Start over; `configChanges` adds `density\|fontScale\|uiMode\|locale\|layoutDirection\|smallestScreenSize` | The default launch mode; a writer per game object | Verified 2026-11-25: the current manifest allows two instances in one process, and font size, display size, dark mode and language changes recreate the activity (EDGE-CASES LC-1, LC-2, LC-4) | — |
| TD-29 | 2026-11-25 | **Text is locale-proof:** `Locale.ROOT` everywhere, our own number and date formats, and a test under `mr-IN`, `bn-IN`, `ur-IN`, `ar-EG` and `tr-TR` | The phone's locale | Verified on JDK 17: Marathi, Bengali, Assamese and Urdu give non-Latin digits, and Turkish lowercasing changes `I` (EDGE-CASES DV-1, CL-3) | Localised digits (not wanted: the voices are Latin-only) |
| TD-30 | 2026-11-25 | **More build guards and settings:** the Android 7 API test; the exported-components allowlist names `ProfileInstallReceiver`; the backup rules need `<device-transfer>`; javac adds `-this-escape` only on JDK 21 and newer; debug builds use `applicationIdSuffix '.dev'`, with the FileProvider authority from `${applicationId}`. *Corrects §4.7's "no component is exported except the launcher"* | — | Verified 2026-11-25 (EDGE-CASES SV-2, BR-1, BR-2, BR-3, BR-5). JDK 17 rejects `-Xlint:-this-escape`, so the flag depends on the JDK. When the debug suffix lands (slice 1), CLAUDE.md's launch and uninstall commands change with it | — |
| TD-31 | 2026-11-25 | **Commands name the round they answer; `AuctionTick` advances at most 100 ms; `PlaceBid` is rejected while the player leads or the godown is full** | — | EDGE-CASES IN-1, HE-4, HE-5; PRD DR17, §7.6 | — |
| TD-32 | 2026-11-25 | **At M4, testers' phones are registered as AdMob test devices.** To confirm at M4 | A separate tester build with test IDs | Play's tester tracks get release builds, which carry the real ad IDs (§2.2), but CR18 forbids a real ad in a tester build (EDGE-CASES MN-1) | — |
| TD-33 | 2026-11-25 | **Purchases before ads:** Play Billing (TD-17) ships right after G3; the ads SDK (TD-16) only if installs pass about 3,000 a month | Ads first, with purchases after AdMob's first payout | PRD Q19 and MONETISATION.md: purchases earn about 4× ads per install, and Play pays out monthly from ₹100 while AdMob holds money until about ₹9,293 | Ad income below about 3,000 installs a month |
| TD-34 | 2026-11-25 | **The low-level design ([LLD.md](LLD.md)) is adopted.** Features as packages inside the layer modules; the dependency matrix, catch, size and palette guards (§4.11); a `devtools` module; `core` under `….core.*` and an `assets/` folder; `SaveSink` takes bytes and coalesces; `owed` results in the save; screen fixtures through `run-as`; a pre-push hook in place of hosted CI | Hosted CI; ArchUnit; a DI framework; presenters per screen (LLD §0) | LLD §11, L-1 to L-8: each keeps a later change cheap, and none costs money or a download | — |
| TD-35 | 2026-11-25 | **Back on Android 13+ comes through `android`'s own `OnBackInvokedCallback`, and the insets come from the view's `WindowInsets`.** *Corrects TD-20's `setCatchKey(BACK)`.*<br>• `android` registers its callback only while `core` catches back, and hands each back to `core` with `postRunnable`, which also asks for a frame. Below Android 13, `setCatchKey(BACK)`, acting on the key-down<br>• `core` ignores BACK key events on Android 13+, so an injected key isn't counted twice<br>• `android` reads `WindowInsets` (system bars plus cutout) in the view's `OnApplyWindowInsetsListener`, passes them through `PlatformServices.safeInsets()`, and asks for a frame when they change. Never `Gdx.graphics.getSafeInset*()` | libGDX's `setCatchKey(BACK)` alone (TD-20); AndroidX Activity's `OnBackPressedDispatcher` (a new dependency); continuous drawing; libGDX's safe insets | Phase 4's spike on the Android 16 emulator (LLD §10 U1, U2, U4):<br>• libGDX's back callback never asks for a frame, so with drawing on demand (DV-5) back waited for the next touch: 9 s with the 3-button bar, 3 s with a gesture<br>• an injected back key arrived twice<br>• libGDX's insets leave out the bars, so buttons sat under them<br>• the launcher's callback reached the game within 1 ms in both navigation modes. Read from libGDX 1.14.2's bytecode and confirmed on the device | Relying on libGDX for back on Android 13+, until a libGDX release asks for a frame in its callback |
| TD-36 | 2026-11-25 | **Fonts: distance-field atlases, baked at build time, one per face, drawn at every size with libGDX's `DistanceFieldFont`.** *Corrects TD-26's "baked per text-size step".*<br>• `tools` bakes them with gdx-freetype and our own exact distance transform. Nothing new ships, and there's no font engine at runtime (L-11)<br>• each face's base size fits its largest use, so no glyph is magnified much past 1.5× on a 3.5-density phone: about 128 px for Roboto 500 (`price`, `tag`), 96 px for Rozha One and 64 px for Roboto 400, with a spread of 1/8 of the base. Phase 6 checks the bases with Phase 3's zoom test<br>• one-channel (Alpha) textures, at most 2,048 px (DV-4); about 0.4 MB of PNG in all<br>• every size and text-size step, on every density and display size, comes from the same three atlases | Bitmaps baked once at a high density and scaled down; bitmaps per density bucket; FreeType at runtime | Phase 3's spike on the Android 16 emulator (LLD §10 U3):<br>• bitmaps baked for the exact pixel size are the sharpest, but a build can't know the phone's density, and FreeType at runtime cost 0.5 s of start-up even warm<br>• bitmaps baked at density 4.0 and scaled were soft, bled thin lines from neighbouring glyphs, and took 16–20 MB of atlases per step<br>• distance fields matched exact bitmaps at every step, at 420 dpi, 316 dp and 280 dpi<br>• a 64 px base showed notched edges at 2.7× magnification, where a 128 px base was smooth | Per-pixel hinting at the smallest sizes; any font engine at runtime |
| TD-37 | 2026-11-25 | **Distance-field text sets its own edge smoothing from its size on screen, and sits at fractional positions.** *Refines TD-36's "drawn at every size with libGDX's `DistanceFieldFont`"; from the code review of Phase 3.*<br>• libGDX sets the smoothing when it draws, as `distanceFieldSmoothing × font.getScaleX()`. A scene2d `Label` puts the font's scale back before it draws, and the formula never sees the stage's units. So the game's distance-field label sets it: the spread × screen pixels per atlas pixel (the label's font scale × the font's scale × screen pixels per world unit)<br>• integer positions off (`setUseIntegerPositions(false)`): by default libGDX rounds each glyph to whole world units, which is a whole dp in a dp stage<br>• icons drawn from a distance-field atlas follow the same rule (LLD U20) | A stock `Label` on one shared `DistanceFieldFont`; one font per size, scaled in world units; libGDX's default integer positions | The code review's test on the PC, with TD-36's atlases (`shots/p03-review-*`). Edge width is part-covered pixels per edge; about 0.6 is a clean edge:<br>• the spike's way (pixel space, the font's scale set before each draw): 0.56–0.68 at 24, 52 and 126 px<br>• a stock `Label`: 0.19 at 24 px, stair-stepped; 0.99–1.07 when magnified 1.6–1.8×, soft<br>• one font per size in a dp stage: 2.0–2.2, plainly blurred<br>• this rule, in a pixel stage and in a dp stage: 0.60–0.68<br>• integer positions in a dp stage spaced ten tabular 1s 28.0 to 31.7 px apart; with them off, within 0.4 px<br>• with this rule, TD-36's bases hold from 0.19× (`label` at S on a 280-dpi phone) to 1.77× (`price` at XL on density 4.5): edges like those at mid sizes, no notches, and ink within 2% of FreeType bitmaps made at the exact size | A stock scene2d `Label` for distance-field text; batching across labels, since each sets its own smoothing and flushes |
| TD-38 | 2026-11-25 | **The SaveWriter drains in the game's `pause()`, waiting at most 2 s; nothing relies on `dispose()`.** *Corrects TD-28's "drained on dispose".*<br>• A rebuild (font size, navigation mode, cutout) calls `pause()` but never `dispose()`. The new game waits for the writer's queue before loading, as TD-28 already said<br>• `pause()` drains, so a process killed in the background after going home can't take a pending write with it<br>• the 2 s cap stays under libGDX's 4 s limit on `pause()`, past which it kills the process<br>• `dispose()` still drains when the activity finishes | Draining in `dispose()` (TD-28), which never runs on a rebuild; waiting only before loading, which loses a write when the process dies in the background; an uncapped drain | Phase 5's spike (LLD U7), on Android 9 and 16:<br>• no `dispose()` on a rebuild<br>• with no drain, a write still pending when the process died in the background was lost; with the drain in `pause()`, it was kept<br>• `AndroidGraphics.pause` waits 4,000 ms, then kills the process (libGDX 1.14.2) | Relying on `dispose()`; any drain longer than 2 s. When storage stalls (HO-3), going home can wait up to 2 s |
| TD-39 | 2026-12-01 | **strings.csv’s rules, and how the game reads the built content (Phase 8).** *Refines §4.4; the owner chose paired IDs on 2026-12-01.*<br>• **A line about a customer is two rows,** `<id>.m` and `<id>.f`, and the CSV keeps its six columns. Logic hands out `<id>`; a view resolves it to the customer’s row (`HaggleView.aboutCustomer`), and a result carries the row itself (`WalkedAway`, `DealResult`), so `core` never handles a gender. The validator requires both rows for the families `mood`, `reason`, `lesson`, `verdict` and `farewell` (*Phase 26*), and for any line whose English says he or she (CL-1)<br>• **A line ID’s family** (the word before its first `_`) says how it’s written. `ui`, `item` and `customer` are the game’s own words: English in every voice (F13), so their other two cells stay empty and the game shows the English. Every other family is voiced. *Phase 27 added three:* `dealer` and `periyappa`, one row each, since only one person ever says the line and it's in their own gender, and `welcome`, the game's own line to a player who was away. A new family is added to `tools`’ `Families` before its first row<br>• **A note that starts “Spoken”** marks what a character says: it may exclaim (DESIGN §7), and `banned/not-in-menus.txt` doesn’t apply. `banned/never.txt` applies to every line; `banned/allowed.txt` holds the reviewed phrases that may hold a banned word (CL-4)<br>• **max_len** counts characters with each placeholder at its longest: `{price}` ₹99,99,999, `{n}` 9999, `{percent}` −100, `{item}` the longest item name (CL-2). devtools’ text test fills them the same way: since Phase 8a both use `logic.content.LongestFills`, made from the voices’ tables as the builder writes them<br>• **Two rule sets:** `validateContent` (in `check`, and before every release build) makes a voice’s missing line an error; `buildContent` (before every debug build and the desktop window) makes it a warning, and the game shows the English. Everything else stops both<br>• **The game reads the built files** through `ContentPackReader.readBuilt` and `readBuiltStrings`, which treat a file that doesn’t read as a bug: the validator passed it. The validator and the tests use `read`, `readStrings` and `fromSources`, which report a `ContentFormatException`<br>• `core` declares `logic` as Gradle `api`, since its own API hands out `logic`’s types (`Voice`, the views); §2.3’s guard still decides which of them `android`, `lwjgl3` and `devtools` may use | A gender column in the CSV (Phase 8's ASK FIRST IF: the owner chose paired IDs) | The CSV keeps TRD §4.4's six columns. Phase 8's 81 validator fixtures prove each rule, failing and passing (BUILD-PLAN Phase 8, DONE WHEN 1). *These three cells were missing; doc check 2 filled them in from Phase 8's record* | A line about a customer written once for both genders; a seventh CSV column; a release build with any voice's line missing |
| TD-40 | 2026-12-01 | **Art is drawn in code on the CPU, then kept as textures** (`core.art`, Phase 6). *Replaces §1.2's "ShapeRenderer and polygon sprites"; written down by doc check 2.*<br>• a canvas of premultiplied floats, where every edge is a one-pixel ramp from each shape's signed distance<br>• circles, rings, ellipses, rounded rectangles, strokes, polygons, holes, SVG-style paths, and a box blur for the one shadow<br>• drawn at the screen's density, one texture pixel per screen pixel: the styles' fills and shadows (`Drawables`), the tag and the face, once at launch and again on a font or display-size change | libGDX's `ShapeRenderer` and polygon sprites, drawn every frame; images made outside the game | IDEA D2: shapes in code, no image files. Every edge comes out anti-aliased to one pixel on any phone, with no multisampling (from memory: `ShapeRenderer`'s edges are hard without it), and a frame draws only textures (LLD §6 row 9). Measured in Phase 6, in the debug build on the emulator: the styles 0.4 s and the face 0.5 s, after fixes from 6.2 s and 1.3 s. **Phase 10 on `LowEnd_A9`, in a build that isn't debuggable** (LLD U12): the styles 84–171 ms as first installed and 14–27 ms compiled; a 192 px face 8–33 ms compiled; the cold start 1.0–1.55 s, against §0.4's 4 s | Launch time: paid again on each font or display-size change (under 200 ms on `LowEnd_A9`). **A lost GL context loses every drawn texture** (Phase 10; EDGE-CASES LC-5): they must redraw themselves from their inputs (§4.10's performance rules; BUILD-PLAN K15). *Done in Phase 11 (2026-12-10), written down by doc check 3:* a customer's faces are drawn as they arrive, on a worker, not at launch; every drawn texture is a managed `core.art.CanvasTextureData` that redraws itself after a lost context (K15 resolved) |
| TD-41 | 2027-01-02 | **Painted lettering: a shade drawn from the same glyphs, and amounts set in figures of one width.** *Extends TD-36 and TD-37* (Phase 30g; the owner: "i felt fontography need more attraction").<br>• `DfLabel` draws a painted style's laid-out text first in its shade's colour, 2 to 5 times, stepped down and to the right over 4.5% of its size, then once in its own colour. Same texture, same shader, so still one draw call a label<br>• the baker puts Rozha One's ten figures in its atlas a second time, at U+F130 to U+F139, each centred in a rectangle as wide as its cell (0.54 em), and `DfLabel` lays out an amount with those. `getText()` still gives the real text, for a screen reader or a report<br>• bases follow the largest use, as TD-36 says: Rozha One 144 px (a price at 42 dp), Roboto 500 64 px, now that it's 15 dp at most. The four PNGs are 0.53 MB together, as they were | A second shader, or an outline in the shader; libGDX's `setFixedWidthGlyphs`; a new typeface (Baloo 2, free, needs a download and the owner's yes) | • the shade is flat and hard-edged, as a sign painter's is, and needs nothing the font shader doesn't do already<br>• Rozha One has no tabular figures (a 1 is 0.38 em, a 0 is 0.57), so a price moved about as it slid<br>• libGDX ends a line at its last glyph's ink, so without a rectangle as wide as the cell, an amount set from the right still shifted as its last figure changed; `setFixedWidthGlyphs` leaves the padding out of that width, and the line comes out an eighth of an em short<br>• Roboto 500 at 128 px cost 0.22 MB for sizes nothing uses any more | A figure's own width in an amount |
| TD-42 | 2027-01-02 | **One text face, Rubik, with a ₹ made for it; painted letters only on the sign.** *Supersedes TD-26's faces and narrows TD-41* (Phase 30k; the owner: "that font style doesnt suits here").<br>• `docs/design/rupee.py` cuts Rubik Regular and Bold down to the game's characters with fontTools, draws a ₹ for each from that weight's stroke, and adds the no-break space. The same input gives the same bytes; the two results are pinned in `content/fonts/`<br>• the baker sets `rubik-700`'s figures a second time in cells of 0.67 em, as TD-41 did Rozha One's<br>• bases: `rubik-400` 64 px, `rubik-700` 96 px, `rozha-one` 144 px<br>• letter-spacing is gone from `DfLabel`: nothing uses it | Baloo 2, Mukta or Poppins, each with a ₹ of its own (a download, and the owner's yes); a third weight made by interpolating the two (60 glyphs differ in their points) | • it was already on this PC, its licence lets us change and ship it, and it reads well from 12.5 dp to 34<br>• a borrowed ₹ from another face looked thinner than the figures beside it | A mix of faces in one price |
| TD-42 | 2027-01-02 | **The light behind the screens: a small picture drawn in code for each hour of the market day, held brighter than it's seen, with a grain put on as it's drawn.** *Extends TD-40; DESIGN §2.4's "no gradient" makes room for this one* (Phase 30h; the owner: "color grading").<br>• `core.art.LightArt` draws the hour `logic.game.TimeOfDay` gives, one pixel for 6 dp: 69 × 153 on a 411 × 914 dp phone, 42 KB, on the art worker<br>• `core.ui.Backdrop`, one actor behind every screen, keeps it as a managed texture (`CanvasTextureData`), fades each hour's in over the last in 0.6 s, and asks for no frame in between<br>• the picture holds its colours 2.5 times as bright as they're seen; the backdrop's own small shader turns them down again and adds less than one step of even noise (interleaved gradient noise) | A picture at the screen's size; a gradient from the four corners' colours, in the batch as it is; an image file | • colours this dark move one step of 255 over many pixels, and stretched from a byte a channel each step shows as a band; held brighter there are 2.5 times as many steps, and the grain hides the rest. Measured on the emulator: between two rows of 4 pixels the wall never changes by more than 0.15 of a step<br>• at the screen's size the picture would be 10 MB and 250 times as many pixels to draw on the CPU; this one takes about 2 ms on the owner's PC once warm, 28 ms the first time<br>• four corners can't put a pool of light behind the customer<br>• `palette.py` can check every word against one colour an hour, because the picture is a mix that's never lighter than its `-light` role (`LightArtTest`) | One more full-screen draw a frame, in a shader of its own. If a phone can't compile that shader, the wall is plain, as it was before |

---

## Sources

All opened on 2026-11-24.

| ID | Source | What it gave |
|---|---|---|
| T1 | [Maven Central — gdx metadata](https://repo1.maven.org/maven2/com/badlogicgames/gdx/gdx/maven-metadata.xml) | Latest release 1.14.2 |
| T2 | [GitHub — libGDX latest release](https://github.com/libgdx/libgdx/releases/latest) | 1.14.2, published 2026-06-05 |
| T3 | [GitHub — gdx-liftoff latest release](https://github.com/libgdx/gdx-liftoff/releases/latest) | v1.14.2.4, published 2026-11-24 |
| T4 | [libGDX CHANGES](https://raw.githubusercontent.com/libgdx/libgdx/master/CHANGES) | Predictive back since 1.13.0 (needs `enableOnBackInvokedCallback`); minSdk 21 since 1.13.5; safe-area inset fixes in 1.14.1; built with Java 17 |
| T5 | [gdx-liftoff README](https://github.com/libgdx/gdx-liftoff/blob/master/README.md) | Build with JDK 17 or newer, 21 recommended; Gradle 8.10+ needs JDK 17+ |
| T6 | [gdx-liftoff Data.kt](https://github.com/libgdx/gdx-liftoff/blob/master/src/main/kotlin/gdx/liftoff/data/project/Data.kt) | Defaults: androidSdkVersion "36", androidPluginVersion "8.9.3"; the Android template sets minSdkVersion 21 |
| T7 | [AGP 8.9 release notes](https://developer.android.com/build/releases/past-releases/agp-8-9-0-release-notes) | "The maximum API level that Android Gradle plugin 8.9 supports is API level 35" |
| T8 | [AGP 8.13 release notes](https://developer.android.com/build/releases/past-releases/agp-8-13-0-release-notes) | Maximum API level 36.1; minimum Gradle 8.13, JDK 17, Build-Tools 35.0.0; patches 8.13.0–8.13.2 |
| T9 | [AGP release notes (current)](https://developer.android.com/build/releases/gradle-plugin) | AGP 9.5.0 (October 2026), maximum API level 37 |
| T10 | [Play — target API level requirements](https://developer.android.com/google/play/requirements/target-sdk) | From 31 Aug 2026, new apps and updates must target API 36; no 2027 date published yet |
| T11 | [Android 16 behavior changes](https://developer.android.com/about/versions/16/behavior-changes-16) | The edge-to-edge opt-out is gone; predictive back is on by default and KEYCODE_BACK isn't sent; orientation and resizability are ignored on screens ≥ 600 dp, **except for games** (`android:appCategory`) |
| T12 | [Android — Auto Backup](https://developer.android.com/identity/data/autobackup) | 25 MB per app; runs after 24 h, idle, on Wi-Fi; client-side encryption on Android 9+; `dataExtractionRules` vs `fullBackupContent`; the cache folder is excluded |
| T13 | [Android vitals](https://developer.android.com/topic/performance/vitals) | Bad-behaviour thresholds: crash 1.09% / 8% per device; ANR 0.47% / 8% per device |
| T14 | [Play Billing release notes](https://developer.android.com/google/play/billing/release-notes) | 9.1.0 (2026-06-18), 9.0.0 (2026-05-19); 8.1.0 raised minSdk to 23 |
| T15 | [Play Billing deprecation FAQ](https://developer.android.com/google/play/billing/deprecation-faq) | Version 8: deadline 31 Aug 2027 (extension to 1 Nov 2027) |
| T16 | [Play Billing — integrate](https://developer.android.com/google/play/billing/integrate) | Pending purchases for one-time products; grant only on PURCHASED; acknowledge within 3 days or it's refunded |
| T17 | [AdMob — GMA SDK (Legacy) release notes](https://developers.google.com/admob/android/rel-notes) | 25.5.0 (2026-09-17) raised the minimum Android API to 24 |
| T18 | [AdMob — GMA Next-Gen SDK](https://developers.google.com/admob/android/next-gen/quick-start) | A Next-Gen Android SDK exists, with a migration guide |
| T19 | [GitHub Pages limits](https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits) | 1 GB site; 100 GB a month soft bandwidth; 10 builds an hour soft; 10-minute deploy timeout; not for e-commerce |
| T20 | [Gmail — sending limits](https://support.google.com/mail/answer/22839?hl=en) | More than 500 recipients in one email, or more than 500 emails a day, hits the limit; suggests a Google Group |
| T21 | [GitHub Actions billing](https://docs.github.com/en/billing/concepts/product-billing/github-actions) | Included usage for private repos is now metered as money |
| T22 | [Supabase pricing](https://supabase.com/pricing) | Free projects pause after 1 week of inactivity; 2 active projects; 500 MB database; 50,000 monthly users |
| T23 | [Sentry pricing](https://sentry.io/pricing/) | Developer plan: free, one user |
| T24 | [Expo pricing](https://expo.dev/pricing) | Free: 15 Android and 15 iOS builds a month, low-priority queue; updates to 1,000 monthly users |
| T25 | [RevenueCat pricing](https://www.revenuecat.com/pricing/) | Free up to $2,500 monthly tracked revenue, then 1% |
| T26 | [libGDX wiki — file handling](https://libgdx.com/wiki/file-handling) | Local files live in Android's internal (private) storage |
| T27 | [libGDX wiki — preferences](https://libgdx.com/wiki/preferences) | On Android, Preferences are SharedPreferences |
| T28 | [libGDX JsonReader source](https://github.com/libgdx/libgdx/blob/master/gdx/src/com/badlogic/gdx/utils/JsonReader.java) | Integers are parsed with `Long.parseLong`; only numbers with a decimal point or exponent become doubles |
| T29 | [Maven Central — gdx-platform 1.14.2 natives](https://repo1.maven.org/maven2/com/badlogicgames/gdx/gdx-platform/1.14.2/) | Native library jars of 70–85 KB per CPU type |
| T30 | [Gradle — all versions](https://services.gradle.org/versions/all), [the 8.14.9 checksum](https://services.gradle.org/distributions/gradle-8.14.9-bin.zip.sha256) and [gradle.org's release checksums](https://gradle.org/release-checksums/) | 8.14.9 is the newest 8.x (built 2026-12-10); the newest overall is 9.9.4. SHA-256 `a74b0d61…4cb8ff`, the same on both hosts (checked 2026-12-22). Before it, 8.14.8 (built 2026-11-19), `94da8969…7af651` |
| T31 | [Maven Central — JUnit BOM](https://repo1.maven.org/maven2/org/junit/junit-bom/maven-metadata.xml) | The newest 5.x is 5.14.5, released 2026-11-27 (6.2.0-M1 is the newest overall) |
| T32 | [Google Maven — AGP versions](https://dl.google.com/android/maven2/com/android/tools/build/gradle/maven-metadata.xml) | 8.13.2 is the newest 8.13 patch |
| T33 | [gdx-liftoff README](https://github.com/libgdx/gdx-liftoff/blob/master/README.md) | Setup is click-through only: Project Options → Next → Generate. No command-line mode |
| T34 | [libGDX 1.14.2 — AndroidApplication](https://github.com/libgdx/libgdx/blob/1.14.2/backends/gdx-backend-android/src/com/badlogic/gdx/backends/android/AndroidApplication.java) and [AndroidApplicationConfiguration](https://github.com/libgdx/libgdx/blob/1.14.2/backends/gdx-backend-android/src/com/badlogic/gdx/backends/android/AndroidApplicationConfiguration.java) | `initialize()` always sets `FLAG_FULLSCREEN`. `useImmersiveMode` defaults to **true**; `useAccelerometer` and `useCompass` default to true |

**Not opened today, and used as standard Android behaviour:**
- [FileProvider](https://developer.android.com/reference/androidx/core/content/FileProvider)
- package visibility (`<queries>`)

Each is marked "from memory" where it appears, and is confirmed at the milestone that first uses it.
