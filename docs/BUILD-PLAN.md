# Bazaar Boss: Haggle Tycoon — Build Plan

The phase-by-phase plan for building the game. Written 2026-11-25 from all seven planning docs, each read first: [PRD.md](PRD.md) · [TRD.md](TRD.md) · [APP-FLOW.md](APP-FLOW.md) · [DESIGN.md](DESIGN.md) · [EDGE-CASES.md](EDGE-CASES.md) · [MONETISATION.md](MONETISATION.md) · [LLD.md](LLD.md). None is missing.

---

## How to use this file

**When the owner says "build the next phase":**
1. Read **CURRENT STATE** at the bottom.
2. Take the **lowest-numbered phase that isn't DONE, whose DEPENDS ON are all DONE**. If it's an owner phase, ask the owner where it stands instead of building.
3. If **PLAN MODE: yes**, present a plan and get the owner's approval before writing code.
4. Set **STATUS: IN PROGRESS**, and write the plan into **PROGRESS**.
5. Build. **Update PROGRESS as you go**: what's done, what's left, and where each piece of evidence is. A compaction, a crash or a closed window then loses nothing.
6. Check every item in **DONE WHEN** and record its evidence in PROGRESS.
7. Set **STATUS: DONE**, and update **CURRENT STATE**: what's built, what's next, sessions used.
8. Stop and report:
   - what to test on the phone
   - the known issues; anything you choose to live with goes in KNOWN ISSUES, not only in the chat
   - whether the doc check is due (the rule below), so the owner can run `/doc-check`
   - then wait for the owner's "commit" and "go"

**Rules for every phase:**
- **DONE WHEN belongs to the owner.** A check changes only when the owner says so. If a check turns out wrong or impossible, stop and ask.
- **Evidence:**
  - screenshots go in `shots/p<NN>-<screen>-<state>[-xl].png` (not in git), each with DESIGN §10's 16 answers in PROGRESS
  - command output goes in PROGRESS, trimmed to the lines that prove the check
  - the commands are CLAUDE.md's, and EDGE-CASES §7's
- **Spikes** run on a throwaway branch, `spike/<name>`. Only the written answer is kept, in the doc it affects. Code kept by accident is a bug. The spike branch stays local, never pushed, and is deleted once its phase merges.
- **Branches and merges** (as practised since Phase 1, written down 2026-11-25):
  - each phase gets a branch, `phase-N-<name>`, cut from `main`
  - if `main` lacks an unmerged decision the phase needs, the branch is cut from the branch that holds it, and they merge in order (Phase 4 did this)
  - the phase branch is pushed after each commit, so a new session can resume from GitHub
  - a phase merges only on the owner's word, by fast-forwarding `main` to the branch tip, or with a merge commit when `main` has moved, as GitHub's pull requests do (PR #1 merged Phase 3)
- **The doc check:** `/doc-check` runs after every third DONE phase, or when the owner asks. The first ran on 2026-11-25 at the owner's request, after Phases 3 and 4; the second on 2026-12-01, after Phases 5, 6 and 8; the third on 2026-12-10, after Phases 8a, 9, 10, 7 and 11; the fourth on 2026-12-13, at the owner's request, after Phase 11a; the fifth on 2026-12-14, after Phases 12, 12a and 13; the sixth on 2026-12-19, after Phases 13a, 14 and 15; the seventh on 2026-12-22, after Phases 15a, 16 and 17; the eighth on 2026-12-22, after Phases 17a, 18 and 19; the ninth on 2026-12-23, after Phases 19a, 20 and 20a; the tenth on 2026-12-24, after Phases 20b, 21 and 22; the eleventh on 2026-12-30, after Phases 22a, 23 and 23a; the twelfth on 2026-12-31, after Phases 24, 25 and 28, with 26 and 27 built and waiting for their reads; the thirteenth on 2027-01-01, after Phases 26, 29 and 29a. The next is due after three more DONE phases, and step 8's report says so. A refactor phase a doc check adds takes a letter after the phase it follows (Phase 8a), so no phase number moves.
- **Owner phases:** the agent prepares checklists and templates; the owner acts; the owner's confirmation is the evidence. Keys, accounts and logins stay the owner's (CLAUDE.md).
- **Free tools only.** A download (a font, a library, a system image) needs the owner's yes first. Anything paid stops the build.
- **The save format:** `formatVersion` stays at 1, and its shape may change freely, until the first closed-test build (Phase 30a). The owner's own internal-track save may be reset before then. From Phase 30a's tag on, every change needs a migration and a fixture (TRD §6.3).
- **Gates stop the plan:**
  - **Phase 1** (the waitlist test): stop ends it; the middle band builds only through Phase 12, then the Business verdict is re-run. **Changed 2026-11-25 by the owner (PRD Q1):** the build starts before day 7, so Phases 2–5 don't wait for Phase 1. The thresholds don't move; on day 7 they apply to the build in progress.
  - **Phase 12** (G1): failure means reworking the haggle at most twice, then stopping.
  - **Phase 31** (G2) and **Phase 33** (G3) decide what follows.

**Size: v1 genuinely needs 32 phases, not about 12.** *(The first count. With the splits and refactors since, v1 has 52, as the table adds up.)*

| Kind | Count | What |
|---|---|---|
| Build phases | 31 | About one sitting each (*20 until doc check 8 split Phase 20; 21 until the owner split Phase 23, 2026-12-25; 22 until the owner split Phase 29, 2026-12-31; 23 until the owner split Phase 30, 2027-01-01; 24 until the final check, 2027-01-02, which added Phase 30b and counted Phase 12a, left out until then; 26 until the owner asked for Phase 30d, the same day; 27 until they asked for the game-feel phases, 30e to 30h, the same day*). They match the Business verdict's 17 build slices, split finer |
| Spikes | 7 | Each answers one or more of LLD's unknowns before the phase that needs it |
| Owner and waiting phases | 5 | The waitlist test, long-lead setup, G1, the 14-day closed test, the production review |
| Refactor phases | 9 | Phase 8a, from doc check 2 (2026-12-01), Phase 11a, from doc check 3 (2026-12-10), Phase 13a, from doc check 5 (2026-12-14), Phase 15a, from doc check 6 (2026-12-19), Phase 17a, from doc check 7 (2026-12-22), Phase 19a, from doc check 8 (2026-12-22), Phase 20b, from doc check 9 (2026-12-23), Phase 22a, from doc check 10 (2026-12-24), and Phase 30c, from the final check (2027-01-02): code health, never fixed in passing inside a feature phase |

**What could be cut without breaking the product, in order:**
1. ~~**The deal card** (half of Phase 21): the PRD names it the first cut (F12)~~: built (*doc check 10*).
2. ~~**The haggle lab's on-phone screen** (part of Phase 11)~~: built (*doc check 9*).
3. ~~**Today's special** (part of Phase 20a)~~: built (*doc check 9*). So nothing is left to cut.

**Cutting more would break the product or the law.** The auction is half the stock loop. The kanakku is the day's end. Settings, reports and Start over are compliance (CR15, F17, F19). The three voices are the USP. The spikes guard the save and the screen.

---

## Milestones

| Group | Phases | Build sessions, estimated | Calendar waits | Ends with |
|---|---|---|---|---|
| **Before M1** — the go decision | 1–2 | 0: owner work | 7 days (the waitlist test) | Go, G1 only, or stop |
| **M1** — the core loop: haggle after haggle, saved; then G1 | 3–12, with 8a, 11a and 12a | **16**, re-estimated 2026-12-02 (was 9) | About a week to run G1 with 5 people | A haggle loop on the phone, judged at G1 |
| **M2** — every v1 feature | 13–29a, with 13a, 15a, 17a, 19a, 20a, 20b, 22a and 23a | **About 38**, re-estimated 2026-12-22 (was 24, and 17 before 2026-12-14); it includes 13a, 15a and 17a | — | Every v1 screen and feature, on the phone |
| **M3** — ready for strangers | 30–32, with 30a to 30r | **8** (7 phases, plus fixes during the test; 5 until 30b to 30d, 2027-01-02) | 14 days (closed test) + up to 7 days (production review) | Public in India |
| After M3 — money, behind gates | 33–42 | 4 for purchases; 4 for ads, only if they ever ship | 30 days (G3); the advisers' answers | Purchases; ads only past ~3,000 installs a month |

**v1 is about 31 build sessions**, against the Business verdict's 34 (17 slices × 2). The spikes add about 5; finer phases absorb the review sessions. At ~2.5 sessions a week (5 hours), that's about **12–13 weeks of building, plus about 4 weeks of waiting** (the test, G1, the closed test and the review). CURRENT STATE tracks sessions against these numbers. **A milestone that slips by half is a signal to re-plan, not to push.**

*Re-estimated 2026-12-02, by the owner's decision after doc check 2:* M1 takes about 16 sessions, not 9, because Phase 6 laid the architecture in 5 sessions against 1; Phase 8 ran on estimate. So v1 is about 38 sessions, about 15 weeks of building. M1 keeps its scope. M2 is re-planned after G1, which decides whether it's built at all.

*Re-estimated 2026-12-14, by the owner's decision after G1:* M1 ran at about 1.4 times its estimate (about 22 sessions against 16), so M2 is about 24 sessions, not 17. Its scope stays, except what Phase 12a pulls forward from Phases 15, 19 and 22. v1 is then about 56 sessions in all: about 22 used, about 5 for Phase 12a, about 24 for M2 and 5 for M3. That's about 34 still to build, about 14 weeks at 2.5 sessions a week.

*Re-estimated again 2026-12-22, by the owner's decision after doc check 7:* M2's first 7 phases took about 14 sessions, about 1.6 times their share, so M2 is about 38 sessions, not 24, and keeps its scope. v1 is then about 70 sessions in all: about 22 for M1, about 5 for Phase 12a, about 38 for M2 and 5 for M3. About 29 are still to build (24 of M2 and M3's 5), about 12 weeks at 2.5 sessions a week.

---

# Before M1 — the go decision

## Phase 1 — The waitlist test

STATUS: CLOSED (2026-12-14) by the owner: the waitlist test is skipped. DONE WHEN 2 passes; 1 is partly confirmed; 3 won't be met (PROGRESS)

GOAL: Know whether to build at all: the day-7 count of unique sign-ups against go (≥ 1,600) and stop (< 370).

BUILD:
- **Owner:**
  - ~~make the game's Gmail (IDEA H2-11)~~: not needed. The contact address is the owner's own Gmail (PRD CR12, decided in this phase)
  - make the Google Form exactly as `site/README.md` says, including "View results summary: off" and no "submit another response" link
  - send the form link and the game's email
- **Agent:** fill `CONFIG` in `site/bazaar-boss/index.html`, then check the page at 360 px.
- **Owner:**
  - publish the `bazaar-boss` folder to the `rameshkumark24.github.io` repo
  - record the 20–30 s Tanglish clip; post it on your own account, and once in each of 3 communities
- **Day 7:** count the raw and unique emails (`=COUNTUNIQUE(ARRAYFORMULA(LOWER(TRIM(B2:B))))`), note each post's views, and record both in PRD §12.1.

OUT OF SCOPE: Any game code (it's built in its own phases, from Phase 3); paid promotion; moving the thresholds after seeing the count.

EDGE CASES: MS-1 (duplicates and bots), OP-3 (the form's results summary), AB-6 (removal requests checked by reply).

TESTS: None: there's no code. The live page is checked by eye on a phone.

READS: IDEA → Business verdict §7; PRD §12.1 and Q1; `site/README.md`; EDGE-CASES MS-1, OP-3.

DONE WHEN:
1. USER — The live page opens on a phone, the haggle plays in all three voices, and "Join the waitlist" opens the form → phone screenshots of the page and the form.
2. PRODUCT — The form's settings match `site/README.md` → screenshots of its Responses and Presentation settings.
3. PRODUCT — Day 7's raw and unique counts, each post's views, and the decision (go / G1 only / stop) are in PRD §12.1 → the PRD change.

ASK FIRST IF: The form demands a sign-in to submit; anything costs money; the unique count lands within 10% of a threshold. The decision is then the owner's, by the verdict's rule.

DEPENDS ON: None.

PLAN MODE: No: no code. The form collects emails, so it follows `site/README.md` exactly.

PROGRESS:
- **Plan** (2026-11-25; plan mode not needed):
  1. Agent: bring `site/README.md`'s day-7 count into line with PRD §12.1, counting unique emails. **Done.**
  2. The game's email and the Google Form. **Done:**
     - the owner's own Gmail is the contact address; the decision is in PRD CR12 and §8.5
     - no connector can make Google Forms, so at the owner's request the agent built the form in the owner's Chrome with Claude in Chrome, exactly as `site/README.md` says
  3. Agent: publish the form (with the owner's OK), copy its shortened responder link, fill `formUrl`, render the page at 360 px, commit. **Done.**
  4. Publish the `bazaar-boss` folder: **done by the agent, at the owner's request.** Owner: check the live page on your phone (DONE WHEN 1). **Done, except the three voices.**
  5. Owner: record and post the clip, and send the date of the first post; the seven days start then. On day 7, send the counts and each post's views. Agent: record them, with the decision, in PRD §12.1 (DONE WHEN 3). **Waiting.**
- **Done:**
  - branch `phase-1-waitlist-test`, cut from `main` at `e406a8d`
  - the README's day-7 step now uses unique emails and the bot flag
  - the page's share tags checked: `og:url` and `og:image` are absolute, so WhatsApp can show the picture
  - `contactEmail` filled in the page's `CONFIG`
  - the Google Form "Bazaar Boss: launch waitlist", in the owner's Drive: its title, description, two questions and settings, each checked in the editor and in the responder preview
  - **the form, published** 2026-11-25 with the owner's OK (`shots/p01-form-live.jpg`). Its shortened link, `https://forms.gle/KGxi4apVkGwpkabMA`, is the page's `formUrl`
  - **the page, published** 2026-11-25: commit `ad8bf3b` in `rameshkumark24.github.io` adds only `bazaar-boss/index.html` and `bazaar-boss/og.png`; the repo's other files are untouched. Live at https://rameshkumark24.github.io/bazaar-boss/ within a minute of the push
- **Checks so far:**
  - DONE WHEN 1: **PARTLY CONFIRMED.** The owner confirmed in chat on 2026-11-25 that the page opens on their phone and "Join the waitlist" opens the form. Not confirmed yet: the haggle in all three voices on the phone. No screenshots were sent; the owner's word stands in for them. What the agent checked from the PC passes:
    - the live page returns HTTP 200 and is byte-identical to `site/bazaar-boss/index.html` (SHA-256 `b721bd1f…`, line endings normalised); `og.png` returns 200 `image/png` and is byte-identical (`48ed8fd5…`)
    - `forms.gle/KGxi4apVkGwpkabMA` lands on the form's `viewform` page, which shows its title and both questions and isn't closed to responses
    - the live page at 360 px in headless Edge: `shots/p01-page-360-live.png`. "Join the waitlist" is enabled, which happens only when `formUrl` is a Google Forms link
  - DONE WHEN 2: **PASS**, the settings match `site/README.md`:
    - `shots/p01-form-responses-settings.jpg`: email by responder input; no copy to responders; no editing; "Limit to 1 response" off
    - `shots/p01-form-presentation-settings.jpg`: the confirmation message; no "submit another response" link; no results summary
    - the responder's view: `shots/p01-form-preview-top.jpg` and `shots/p01-form-preview-bottom.jpg`
  - DONE WHEN 3: waits for day 7
- **Closed by the owner (2026-12-14):** no clip, no posts and no day-7 count, so the Business verdict's go or stop count isn't taken (PRD §12.1, Q1). G1 has been played, and the owner goes on after one rework (PRD §12.3); G2 and G3 are the next measures. The page and its form stay live as the launch waitlist, and any request to be removed goes in the requests log (Phase 2, item 2). Never checked: the haggle in all three voices on the phone (DONE WHEN 1).

## Phase 2 — Long-lead setup

STATUS: IN PROGRESS

GOAL: Every account, key, person and phone that takes calendar time is ready before a phase has to wait for it.

BUILD (owner; the agent writes each checklist and the exact commands):
- 2-step verification on the Google account and on GitHub (CR11, H2-12).
- A private requests-log sheet (H2-10). No separate Gmail: the contact address is the owner's own (PRD CR12, decided in Phase 1).
- **The upload key:** the agent gives the `keytool` command, and the owner runs it. The keystore and its passwords go in a password manager plus an offline copy, never in git. Phase 7 needs it.
- **The Play Console app entry:** "Bazaar Boss: Haggle Tycoon", a free game. Phase 7 needs it.
- **People:**
  - 16–18 closed testers whose phones run Android 7 or later, each confirming the Google account on their phone (ST-1)
  - a native Hindi reader for the Hinglish lines (Q2, CR18)
  - 5 G1 playtesters, booked for after Phase 11
- **A borrowed 2–3 GB RAM phone** (Q13). Phases 10, 16 and 29 use it.
- **Answers to the downloads the plan needs:**
  - Roboto, Rozha One and Material Symbols (Google Fonts and Google; OFL and Apache)
  - gdx-freetype and gdx-tools (Maven)
  - an API 24 emulator image
  - CC0 sound packs, or jsfxr in the browser

OUT OF SCOPE: Anything paid; the CA or lawyer (Phase 34, after the public release).

EDGE CASES: ST-1 (testers), OP-4 (key backup), AB-5 (GitHub 2-step), BR-5 (the owner's phone holds Play and debug builds side by side).

TESTS: None.

READS: PRD CR11, CR12, CR17, Q2, Q13; IDEA H2-10 to H2-12; EDGE-CASES ST-1, OP-4.

DONE WHEN:
1. PRODUCT — 2-step verification is on for Google and GitHub → the owner confirms in chat. No codes or screenshots of codes.
2. PRODUCT — The requests log exists, and the contact address is the one in PRD CR12 → the owner confirms. *(Reworded by the owner on 2026-11-25: the contact address is the owner's own Gmail.)*
3. PRODUCT — The upload keystore exists outside git, backed up twice → the owner confirms; `git status` shows no `.jks` or `.keystore`.
4. PRODUCT — The Play Console app entry exists → a screenshot of its dashboard.
5. PRODUCT — Testers (count, and each one's Android version), the Hinglish reader and the 5 G1 playtesters are lined up → counts in PROGRESS. No names in git.
6. PRODUCT — A 2–3 GB phone is available → its model and RAM in PROGRESS. *No longer needed: the owner accepted `LowEnd_A9` and their own phone in its place (2027-01-01, Phase 29a, the last phase that used it).*
7. PRODUCT — Each download is answered yes or no → recorded in PROGRESS.

ASK FIRST IF: Anything costs money; a tester's phone is older than Android 7; Play Console asks for a verification step that isn't done yet.

DEPENDS ON: Phase 1 says go or G1 only.

PLAN MODE: No: no code. Keys and accounts are the owner's.

PROGRESS:
- **Started 2026-11-25,** when the owner chose to build before day 7 (PRD Q1). It runs alongside the spikes, Phases 3–5.
- **The owner's checklist.** The agent's part is this list and its commands:
  1. **2-step verification** on Google (myaccount.google.com → Security → 2-Step Verification) and on GitHub (Settings → Password and authentication). Say "done" in chat. Never send codes.
  2. **The requests log:** a private Google Sheet with four columns: Date in · Request · Acknowledged · Done. A row is deleted 12 months after Done (CR12). The agent can make it in the owner's Drive, if asked.
  3. **The upload key.** In Git Bash, outside the repo:
     ```bash
     mkdir -p ~/keys && keytool -genkeypair -v -storetype PKCS12 -keystore ~/keys/bazaarboss-upload.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
     ```
     - It asks for a password, twice, then a name and an organisation. Any answers work; they aren't shown to players.
     - Put the password in a password manager.
     - Copy the `.jks` file to two places off this PC, for example a USB drive and your own cloud drive.
     - Never put it in the repo; `.gitignore` already blocks `*.jks` and `*.keystore`.
  4. **The Play Console app entry:** Play Console → Create app.
     - Name: "Bazaar Boss: Haggle Tycoon"; language: English (India), if offered; Game; Free.
     - Read and tick the declarations, then create the app.
     - Send a screenshot of the new app's dashboard.
  5. **People.** For each tester, kept privately, never in git:
     - their phone's Android version (Settings → About phone), which must be 7 or later
     - the Google account on that phone (ST-1)
     - then choose the 5 G1 playtesters, and the native Hindi speaker who reads the Hinglish lines (Q2)
  6. **A 2–3 GB RAM phone** to borrow: its model and RAM.
  7. **Downloads, yes or no to each:**
     - for Phase 3: Roboto and Rozha One (Google Fonts, OFL), and gdx-freetype (libGDX, Apache 2.0, from Maven Central)
     - later: Material Symbols (Apache 2.0), which Phase 6 needs for its icon atlas (LLD U20); gdx-tools, which may not be needed now that the font baker writes its own files (TD-36; Phase 6 decides); an Android 7 (API 24) emulator image (Phase 28); CC0 sounds or jsfxr (Phase 23)
- **Done:**
  - **People:** 20 people are ready to play (the owner, 2026-11-25). That's enough for 16–18 closed testers plus the 5 G1 playtesters, who can be among them. Their Android versions aren't checked yet.
  - **Item 7, in part:** yes to Roboto, Rozha One and gdx-freetype (the owner, 2026-11-25), so Phase 3 can start. Material Symbols, gdx-tools, the API 24 image and the sounds aren't answered yet.
  - **Item 7, more:** yes to Material Symbols (the owner, 2026-11-26), for Phase 6's icon atlas (LLD U20). gdx-tools, the API 24 image and the sounds aren't answered yet.
- **Done on 2026-12-07, by the owner, with the agent's step-by-step guide:**
  - **Item 1:** 2-step verification is on for Google and GitHub (the owner confirmed in chat).
  - **Item 3:** the upload key exists outside git, at `C:\Users\Asus\keys\bazaarboss-upload.jks` (PKCS12, alias `upload`, RSA 4096, 10,000 days). Its password is in a password manager, and the file is backed up twice (the owner confirmed). `git status` shows no `.jks` or `.keystore`. In Git Bash `keytool` isn't on the PATH, and a pasted command picked up invisible characters, so the key was made by double-clicking `make-upload-key.bat` in that folder: it runs the JDK's `keytool` in a Windows console, where the password stays hidden.
  - **Item 4:** the Play Console app entry exists: "Bazaar Boss: Haggle Tycoon", a free game, package `io.github.rameshkumark24.bazaarboss` (a screenshot of its dashboard, 2026-12-07). Play Console shows a "Declare your trader status" banner (the EU's Digital Services Act); it doesn't block the internal track.
  - Phase 7's needs from this phase are met: the upload key, the Play Console entry, and the game's email (the owner's own, PRD CR12).
- **Item 5, the G1 part (the owner, 2026-12-13):** the 5 G1 playtesters are picked from the 20, and each can play by 24 Dec. **Decided by the owner the same day:** Phase 12 starts on that; the rest of this phase carries on alongside, since only Phases 16, 23, 28, 29 and 30 need it.
- **Decided by the owner (2026-12-14):**
  - **Item 2, the requests log:** made by the agent at the owner's request, a private Google Sheet in the owner's Drive named "Bazaar Boss requests log", with the four columns Date in · Request · Acknowledged · Done. Not shared with anyone. A row goes in only when someone asks; it's deleted 12 months after Done (CR12).
  - **Item 7, the rest:** "download what's needed". gdx-tools isn't needed (the font baker writes its own files, TRD), so no. The Android 7 (API 24) emulator image: yes, for Phase 28. Sounds: yes, CC0 packs or jsfxr, for Phase 23. Each download is still named, with its source and size, when its phase starts.
- **Left:** item 5's testers (each one's Android version and Google account). Phase 31 needs them. The Hinglish read is done (the owner, 2027-01-01). Item 6, the borrowed phone, isn't needed any more (the owner, 2027-01-01).

---

# M1 — The core loop: haggle after haggle, saved; then G1

## Phase 3 — Spike: text on screen

STATUS: DONE

GOAL: Know how text will be drawn: baked bitmap fonts or distance-field fonts, crisp at XL on a 420-dpi screen, with ₹ in both faces. Also know whether Android writes non-Latin digits under Marathi (LLD U3, U9).

BUILD (on branch `spike/text`, thrown away):
- Bake Roboto and Rozha One with gdx-freetype at each text-size step.
- Draw one test screen: "₹1,25,000", "Annoyed. You barely moved.", curly quotes, the minus sign. Screenshot it at S, M, L and XL at 420 dpi, and at `wm density 546` (316 dp).
- Compare a distance-field version.
- Print `String.format` under `mr-IN` on the device.
- Write the answers into LLD §10, and into TRD TD-26 if the font method changes.

OUT OF SCOPE: The real font pipeline and its full character set (Phase 6); the icon atlas; any screen.

EDGE CASES: DV-1 (digits), DV-4 (font atlases at most 2,048 px), CL-3 (formats).

TESTS: None kept: it's a spike.

READS: DESIGN §2.2, §2.5; TRD §1.2 (fonts and icons), TD-26; LLD §10 U3, U9.

DONE WHEN:
1. LLD §10's U3 and U9 rows carry a dated answer with its evidence: `shots/p03-text-{s,m,l,xl}.png` at 420 dpi and at 316 dp; the digits the phone printed under `mr-IN`; the chosen font method, recorded in a TRD entry that corrects TD-26, if it changed. *(Reworded by the owner on 2026-11-26, as the code review recommended: the decision log is never overwritten.)*

ASK FIRST IF: The fonts or gdx-freetype aren't approved yet (Phase 2); distance-field fonts need a new dependency.

DEPENDS ON: Phase 1 (go or G1 only); Phase 2's answer on the font downloads.

PLAN MODE: No: throwaway code.

PROGRESS:
- **Started 2026-11-25.**
  - The answers go on branch `phase-3-text-spike`, cut from `main` at `aeb69a3`.
  - The throwaway code goes on `spike/text`, which stays local.
  - The owner said yes to the downloads on 2026-11-25: Roboto, Rozha One and gdx-freetype.
- **A gap in the docs that this spike has to fill:** DESIGN §2.2 and TRD §1.2 say the fonts are "baked at build time, per text-size step", but not at which screen density. A build can't know the phone's density, and "Display size" changes it too.
- **Plan:**
  1. Download the fonts from Google's own sources into a new folder, check that they're TrueType, and note their SHA-256. gdx-freetype comes through Gradle.
  2. On `spike/text`, one test screen per text-size step (from Android's font scale, as DESIGN §2.2 says), drawn three ways:
     - **A:** baked at this phone's exact pixel size: what a build could only do per density, or FreeType at runtime (which L-11 rules out)
     - **B:** baked once at density 4.0 and scaled down with mipmaps: one realistic build-time bake
     - **C:** a distance-field font, one atlas per face, generated in the spike (no new library)
     - each way shows Rozha One `display` in curly quotes with ₹, a Roboto 500 `price` "₹1,25,000" with "−10%", `body` "Annoyed. You barely moved." and `caption`
  3. Log:
     - which glyphs each face has: ₹, curly quotes, the minus sign, the en dash, the ellipsis
     - whether Roboto's digits are tabular
     - each way's time to make its fonts, and its atlas sizes against the 2,048 px limit (DV-4)
     - U9: `String.format` and `NumberFormat` under `mr-IN` and other locales, explicit and as the app's language; and JDK 17 for comparison
  4. Screenshots at S, M, L and XL at 420 dpi, and again at `wm density 546` (316 dp), plus zoomed crops to compare the three ways.
  5. Write the answers into LLD §10 (U3, U9), and into the TRD if the font method changes.
- **Done:** steps 1–5. Tests ran on the `Medium_Phone_API_36.1` emulator (Android 16, 420 dpi) and in the desktop window (JDK 17). Every emulator setting was put back: font scale 1.0, density 420, no app language.
- **The downloads,** from Google's own sources (the owner said yes):
  - **Roboto 400 and 500:** the static files the Google Fonts API serves (v51).
    - 400: SHA-256 `dece7c71bbe61710787f0839c722c65e87355dd2eb4a823e6b5488121ff81e4b`
    - 500: SHA-256 `4d984240cefb093a74300bcae4b5dbd49f700e0af501eaaa079c56aa64142d2f`
  - **Rozha One:** `RozhaOne-Regular.ttf` from `github.com/google/fonts`, SHA-256 `8491b838c31f30272aa6da67e4749afabab8297db82a055fd2d0aa689f500ee3`.
  - All three are TrueType under the SIL OFL, and the licence texts came with them.
  - **gdx-freetype 1.14.2** and its natives came through Gradle.
- **What the spike found:**
  - **Glyphs:** all three faces have ₹, “ ” ‘ ’, the en dash, the minus sign and the ellipsis. Roboto 500's digits are tabular: the advances were 20 px at 36 px, 54 at 95, and 98 at 172.
  - **A, bitmaps for the exact pixel size:** crisp everywhere. Making them on the phone took 0.3–0.5 s warm (1.8 s cold), and 10–16 MB of atlases per step.
  - **B, bitmaps baked once at density 4.0 and scaled:** softer, with thin lines bleeding from neighbouring glyphs ("left", "it", "late", and before "Okay"). It took 16–20 MB of atlases per step.
  - **C, distance fields:** close to A at S–XL, at 420 dpi, 316 dp and 280 dpi, from three 1024 px atlases of about 75 KB each as PNG.
    - Making them took 0.4 s on the PC but 3.3 s warm on the emulator, so it's a build step.
    - Magnified 2.7× (the price at XL on 316 dp), the 64 px base shows notched edges. A 128 px base is smooth (`shots/p03-text-zoom-base64-vs-128.png`) and costs 215 KB as PNG.
  - **U9:** as LLD §10 records. Android writes non-Latin digits under `mr-IN` and other locales, also as the app's language, and its `NumberFormat` groups the Indian way, unlike JDK 17.
- **The decision:** distance-field atlases baked at build time (TRD TD-36). TD-26 already said to switch "if baked bitmaps look soft". TD-26 itself stays as written, because the decision log only grows, so TD-36 corrects it, as TD-35 did for TD-20. DESIGN §2.2, TRD §0 and TRD §1.2 now point to TD-36.
- **For Phase 6 and later:**
  - **The font baker in `tools`:**
    - TD-36's base sizes, checked with the zoom test
    - FreeType's padding, with each glyph moved back by it, because gdx-freetype pads the bitmap but leaves the offsets at the ink
    - one-channel textures
  - **Drawing:** scene2d labels need the distance-field shader while they draw. That means a label that swaps the batch's shader, at the cost of one batch flush per swap.
  - **Android natives:** the build's natives task keeps only the first natives jar per ABI. That's fine while FreeType stays at build time. If a second native library ever ships, copy every matching jar in one `fs.sync` (KNOWN ISSUES K2).
  - **Icons:** Material Symbols is a font, so the icon atlas can use the same baker.
- **DONE WHEN 1: NOT VERIFIED as written; waiting on the owner** (found in the code review, 2026-11-25). The check says the chosen method is "copied into TRD TD-26", but the TRD's decision log never overwrites an entry, so the method went into TD-36, which corrects TD-26. Meeting a check in a way other than as it's written is the owner's call, so the phase isn't DONE until the owner accepts it (CURRENT STATE). Everything else the check names is here: LLD §10's U3 and U9 rows carry dated answers, with this evidence:
  - **The four steps at 420 dpi:** `shots/p03-text-s.png`, `-m.png`, `-l.png`, `-xl.png`
  - **The four steps at 316 dp:** `shots/p03-text-s-316dp.png` … `-xl-316dp.png`, plus `-xl-316dp-c.png`, which shows C on its own because three blocks overflow at XL
  - **Zoomed crops:** `shots/p03-text-zoom-s-caption.png`, `-zoom-xl-display.png`, `-zoom-s-280dpi-caption.png`, `-zoom-xl-316dp-price.png`, `-zoom-base64-vs-128.png`, with `p03-text-s-280dpi.png`
  - **The digits the phone printed under `mr-IN`:** the logcat lines in LLD §10 U9, plus `shots/p03-text-mr-IN.png` and `-mr-IN-header.png`
  - **The chosen method:** TRD TD-36
- **Handoff, 2026-11-25** (the session stopped here at the owner's request):
  - **Done:** the whole phase. Its answers are committed and pushed on `phase-3-text-spike`: LLD §10 U3 and U9; TRD TD-36, §0 and §1.2; DESIGN §2.2's font sentence; EDGE-CASES DV-1.
  - **Half-finished:** nothing.
    - Nothing uncommitted belongs to the work. The untracked `.vscode/settings.json` was made by VS Code's Java tooling; leave it out of git.
    - The screenshots live only in `shots/` on this PC, which git ignores.
    - The emulator was stopped with every setting put back.
  - **Left, in order:**
    1. **The owner** reviews `phase-3-text-spike` and says whether to merge. It fast-forwards `main` from `aeb69a3`, as Phases 1 and 4 did.
    2. **The agent**, on the owner's "merge": fast-forward `main`, push it, and delete the local throwaway branches `spike/text` and `spike/df-smoothing` (the code review's test). Their code was never pushed and isn't needed; the answers are in the docs.
    3. **The next phase is Phase 5,** the save spike (CURRENT STATE). Cut its branch from the updated `main`.
  - **Waiting on the owner, so not in any doc as a decision yet:**
    - **DESIGN §2.2:** the agent changed one sentence to point at TD-36 ("baked to bitmaps" became "distance-field atlases"). The faces, sizes and steps are unchanged. The owner was asked whether that edit is all right; if not, revert that line and keep TD-36 in the TRD only.
    - **Phase 1 and Phase 2 items:** whether the waitlist haggle played in all three voices on the owner's phone (Phase 1, DONE WHEN 1), and the owner's Phase 2 list. Both are in their phases' PROGRESS and in CURRENT STATE.
- **Code review, 2026-11-25:** DONE WHEN 1 is reopened (above), so the phase is IN PROGRESS again. Nothing is left to build: it waits on the owner's word on DONE WHEN 1, then its review and merge. The review also added TRD TD-37 (how distance-field text sets its smoothing), with its evidence in LLD §10 U3.
- **DONE, 2026-11-26.** The owner accepted the code review's recommendation and reworded DONE WHEN 1. TD-36 is that TRD entry, so **DONE WHEN 1: PASS**, with the evidence above. Its review is done and PR #1 merged it; the handoff note merges with the doc check's branch.

## Phase 4 — Spike: the Android 16 shell

STATUS: DONE

GOAL: Know how libGDX 1.14.2 handles four things on Android 16: back, the safe area, drawing only on demand, and the desktop window (LLD U1, U2, U4, U19).

BUILD (on branch `spike/shell`, thrown away):
- A two-screen scene2d prototype in which back opens a pause card, tested in gesture and 3-button navigation.
- A layout bound to the insets, with and without a cutout.
- Non-continuous rendering, with a running action and input.
- `./gradlew :lwjgl3:run`.
- Answers go into LLD §10, TRD TD-20 and TD-25 if needed, and CLAUDE.md if the desktop window works.

OUT OF SCOPE: The real app shell (Phase 6); predictive-back animations.

EDGE CASES: DV-3 (system bars), IN-4 (the back swipe and the slider), DV-5 (drawing on demand).

TESTS: None kept.

READS: TRD TD-20, TD-25, §0.4; DESIGN §2.6, §4; LLD §10 U1, U2, U4, U19; EDGE-CASES §7 (the navigation-mode commands).

DONE WHEN:
1. LLD §10's U1, U2, U4 and U19 rows carry dated answers with their evidence:
   - `shots/p04-shell-*.png` in both navigation modes, showing back opening the pause card and the layout inside the insets
   - frames drawn per second, idle and while animating
   - the output of `:lwjgl3:run`
   - CLAUDE.md's verified table updated if `:lwjgl3:run` works

ASK FIRST IF: Back needs an AndroidX Activity dependency or a libGDX upgrade, either of which is a new download.

DEPENDS ON: Phase 1.

PLAN MODE: No.

PROGRESS:
- **Started 2026-11-25.**
  - The answers go on branch `phase-4-android-shell`. It's cut from `phase-1-waitlist-test`, not `main`, because `main` doesn't have the build-now decision (PRD Q1) yet, so Phase 1's branch merges first.
  - The throwaway code goes on `spike/shell`, which stays local.
- **Plan:**
  1. Read libGDX 1.14.2's Android backend, already in Gradle's cache, for back and insets. **Done**, with `javap`:
     - **Back:** on Android 13+ (API 33), `setCatchKey(BACK, true)` registers an `OnBackInvokedCallback`, and `false` removes it. The callback queues a key-down only (no key-up), and **it doesn't ask for a frame**. Touches, ordinary key events and `postRunnable` do ask for one.
     - **Insets:** `getSafeInset*()` reads only the display cutout (API 28+), never the status or navigation bars.
  2. On `spike/shell`, a two-screen scene2d prototype:
     - The Stall opens the Haggle. In the Haggle, back opens a pause card, and back again closes it. The Stall doesn't catch back, so Android takes it.
     - Drawing only on demand, with frames counted and logged each second.
     - `android` reads the window insets and passes them to `core`. Both sets are drawn on screen, and the layout can switch between them.
     - Two back routes: libGDX's own, and one through the launcher.
  3. On the Android 16 emulator, in gesture and 3-button navigation, with and without a cutout:
     - screenshots
     - back by key and by edge swipe
     - frames per second, idle and while animating
     - back while nothing is drawing
  4. `./gradlew :lwjgl3:run --offline`.
  5. Write the answers into LLD §10 (U1, U2, U4, U19), into TRD TD-20 and TD-25 if they change, and into CLAUDE.md if the desktop window works.
- **Done:** steps 1–5. Tests ran on the `Medium_Phone_API_36.1` emulator (Android 16, 1080 × 2400, 420 dpi), on `LowEnd_A9` (Android 9), and in the desktop window. Every emulator setting was put back: 3-button navigation, no cutout.
- **What the spike found:**
  - **Back with libGDX's own route (`setCatchKey`), Android 16:**
    - the 3-button bar's back reached the game 9 s late, only when the screen was next touched
    - a gesture back reached it 3 s late, the same way
    - an injected `input keyevent 4` arrived twice, so the card opened and closed in 14 ms
  - **Back with the launcher's own callback, Android 16:** both modes opened and closed the card, reaching the game within 1 ms each time. Only the injected key still arrived twice, hence TD-35's rule: `core` ignores BACK key events on Android 13+.
  - **Back on Android 9:** libGDX's route is right there: one key-down and one key-up per press, with no stall.
  - **Insets on Android 16:**

    | Setup | Android's insets for the view | libGDX's safe insets |
    |---|---|---|
    | 3-button | top 63, bottom 126 px | all 0 |
    | Gesture | top 63, bottom 63 px | all 0 |
    | Gesture with a punch-hole cutout, cold start | top 136, bottom 63 px | top 136, bottom 0 |

    Inside libGDX's insets, the title and Mute sit under the status bar, and the bottom button under the 3-button bar.
  - **Insets on Android 9:** the surface is 720 × 1136, between the bars, and the view gets no insets. A padding of 0 is correct there.
  - **Drawing on demand:** 0 frames a second when idle; 180 frames in the 3 s animation; 15–18 for each 250 ms card.
  - **The Stall doesn't catch back:** Android took it and showed the home screen.
  - **Desktop:** `./gradlew --offline :lwjgl3:run` was `BUILD SUCCESSFUL` in 8 s.
  - **For Phase 5 (U7):** a navigation-mode or cutout change recreates the activity, and libGDX didn't dispose the old game. Its timer thread kept logging.
  - **For Phase 6 (IN-4):** the back-gesture zone is 30 dp (`config_backGestureInset`), so DESIGN §2.7's 24 dp slider margin is too small. Raised with the owner.
- **Where the answers went:** LLD §10 (U1, U2, U4, U19, plus a lead on U7) and `PlatformServices` in LLD §4; TRD TD-35, which corrects TD-20; CLAUDE.md's verified table; EDGE-CASES IN-4 and §7.
- **DONE WHEN 1: PASS.** LLD §10's U1, U2, U4 and U19 rows carry dated answers, with this evidence:
  - **3-button navigation:**
    - `shots/p04-shell-3button-stall.png`: the layout inside Android's insets
    - `shots/p04-shell-3button-stall-gdxinsets.png`: the failure inside libGDX's insets
    - `shots/p04-shell-3button-haggle-navback-launcher.png`: back opened the pause card
    - libGDX's route: `…-back-idle-libgdx.png`, `…-navback-libgdx.png`, `…-navback-libgdx-aftertap.png`
  - **Gesture navigation:**
    - `shots/p04-shell-gesture-haggle.png`: the layout
    - `shots/p04-shell-gesture-haggle-swipe-launcher.png`: back opened the pause card
    - `…-swipe-libgdx.png`, `…-card.png`, `…-animating.png`, `…-stall-back-home.png`
  - **The cutout:** `shots/p04-shell-gesture-cutout-hole-stall.png` and `…-cold.png`.
  - **Android 9:** `shots/p04-shell-android9-stall.png`, `…-haggle-back.png`.
  - **Frames a second:** the logcat lines above, from the spike's once-a-second counter.
  - **Desktop:** the output of `:lwjgl3:run` and `shots/p04-shell-desktop.png`. CLAUDE.md's verified table now has `:lwjgl3:run`.
- **Checks on this branch:** `./gradlew --offline check` → `BUILD SUCCESSFUL in 12s`. The branch holds no spike code; that stays on the local branch `spike/shell`, to be deleted after the review.

## Phase 5 — Spike: the save on a cheap phone

STATUS: DONE

GOAL: Know the save's costs and risks before building it (LLD U5–U8):
- U5: how fast libGDX's JSON reader and writer are with literal keys, and whether longs stay exact
- U6: the commit's p95 time on LowEnd_A9
- U7: the order of events when the activity is recreated
- U8: whether a fixture can be installed through `run-as`

BUILD (on branch `spike/save`, thrown away):
- A synthetic 50 KB state and a 0.5 MB pack; time encoding and decoding on LowEnd_A9.
- Time write, fsync and rename, 200 times; report p50 and p95.
- Change the font scale while a write is pending, and log dispose, drain and GL-context events. Also switch the navigation mode, which no `configChanges` value absorbs. First settle whether `dispose()` runs on a recreation at all: Phase 4 saw only `pause()` (EDGE-CASES LC-2).
- Copy a fixture with `run-as` from `/data/local/tmp`.
- Write the answers into LLD §10, TRD §0.4 and §4.10, and EDGE-CASES LC-2 and T-3. If the drain moves out of `dispose()`, a new TRD entry corrects TD-28. Add the fixture commands to CLAUDE.md if U8 works.

OUT OF SCOPE: The real codec and writer (Phase 6); backups and repairs (Phase 13).

EDGE CASES: SV-4 (a partial write), LC-2 (recreation), LC-5 (the GL context), HO-3 (a slow fsync), DV-4 (cold start).

TESTS: None kept.

READS: TRD §0.3, §0.4, §4.5, §4.10; LLD §3.3, §6 rows 1–2, §10 U5–U8; EDGE-CASES §7.

DONE WHEN:
1. LLD §10's U5–U8 rows carry dated answers with their evidence: encode and decode times for 50 KB and the pack, on LowEnd_A9; commit p50 and p95; the recreation sequence, as logcat lines; the fixture commands and their output, copied into CLAUDE.md if they work.

ASK FIRST IF: The commit's p95 is over 100 ms, which would break the tap-to-reaction budget; the design then changes before Phase 6.

DEPENDS ON: Phase 1.

PLAN MODE: No.

PROGRESS:
- **Started 2026-11-25.**
  - The answers go on branch `phase-5-save-spike`. It's cut from `doc-check-2026-11-25` at `385a955` (the doc check and its code review), because this phase's build list and LC-2's note live there and not yet in `main`. So it merges after that branch.
  - The throwaway code goes on `spike/save`, which stays local.
  - No downloads: libGDX's JSON classes are in `gdx` core, already in Gradle's cache.
- **Plan:**
  1. **U5:** a synthetic `GameState`, shaped like TRD §4.5, at about 15 KB (typical) and 50 KB (worst), plus a synthetic 0.5 MB pack.
     - Encode with `JsonWriter`, every key a literal, plus CRC32 and the `BBSAVE` header; decode with `JsonReader`, walking every field.
     - Time encode and decode on `LowEnd_A9` (Android 9, 2 GB), with warm-up, as p50 and p95.
     - Round-trip extreme longs: ±2⁶³, 2⁵³ + 1, and an RNG state.
  2. **U6:** on a writer thread, 200 commits each of 15 KB and 50 KB: write the `.tmp` file, `getFD().sync()`, close, `renameTo`, with the result checked. p50, p95 and maximum on `LowEnd_A9`, and on the Android 16 emulator for comparison. A real cheap phone waits for Phase 2's borrowed phone.
  3. **U7:** log the order of events through a rebuild:
     - the activity's lifecycle, with `isFinishing` and `isChangingConfigurations`
     - the game's `create`, `pause`, `resume` and `dispose`, with an instance number
     - the EGL context's handle
     - a process-wide writer holding a deliberately slow pending write (1.5 s)
     - triggered by a font-scale change, a navigation-mode switch, going home followed by `am kill`, and back on the root screen
     - the question: is `dispose()` called, and does the new game load the pending write?
  4. **U8:** push a valid fixture (`BBSAVE` header, CRC and length) to `/data/local/tmp`, copy it into `files/save/` with `run-as`, relaunch, and log what loads. On Android 16 and Android 9.
  5. **Write the answers** into LLD §10 (U5–U8), TRD §0.4 and §4.10, and EDGE-CASES LC-2 and T-3; add a new TRD entry correcting TD-28 if the drain moves; and add the fixture commands to CLAUDE.md if U8 works.
- **Done:** steps 1–5.
  - Tests ran on `LowEnd_A9` (Android 9, 2 GB) and `Medium_Phone_API_36.1` (Android 16), both on debug builds.
  - Every emulator setting was put back: font scale 1.0, 3-button navigation.
- **U5, on `LowEnd_A9`, warm, launched with `--ez bench true`:**
  ```
  U5 longs: 8/8 exact; text: {"v":[9223372036854775807,-9223372036854775808,9007199254740993,-9007199254740993,0,-1,1764000000123,-7046029254386353131]}
  U5 typical save, 14074 bytes: encode+CRC: p50 2.92 ms  p95 22.25 ms | check+decode: p50 2.27 ms  p95 12.00 ms
  U5 worst save, 49639 bytes: encode+CRC: p50 5.79 ms  p95 20.33 ms | check+decode: p50 5.58 ms  p95 15.75 ms
  U5 pack, 524343 bytes, 1945 entries: parse+walk: p50 30.81 ms  p95 41.36 ms
  ```
  The first run measured the typical save at encode p50 2.87 / p95 11.80 and decode p50 2.29 / p95 7.57, and the pack at p50 10.93 / p95 25.99 ms.
- **U6, on `LowEnd_A9`, 200 commits each:**
  ```
  U6 typical commit, 14064 bytes: write+fsync+rename: p50 7.54 ms  p95 11.55 ms  max 20.80 ms
  U6 worst commit, 49647 bytes: write+fsync+rename: p50 7.96 ms  p95 11.21 ms  max 18.71 ms
  ```
  Android 16 measured p95 7.9–19.8 ms, max 65 ms. **Under 100 ms, so ASK FIRST didn't trigger.**
- **Cold code, on Android 16:**
  - Just after install and boot, the 50 KB encode's p95 was 177 ms and its decode's 359 ms. A minute later they were 19 and 17 ms.
  - The first taps after a cold launch encoded in 29.6, 11.7, 9.5, 8.6 and 7.1 ms.
  - `cmd package compile -m speed` left the debug build at `status=verify`, because debuggable apps aren't compiled ahead of time.
- **U7, the order of events.** On Android 9, the font scale went to 1.3 with a 1.5 s write pending:
  ```
  game #1 tap: queued seq 1 (14056 bytes, slow: 1.5 s)
  activity #1 onPause begins (finishing=false, changingConfigurations=true)
  game #1 pause (EGL context 0x7d97d2af3b00)
  writer: seq 1 committed in 1524 ms
  game #1 pause: drained in 1273 ms (idle=true, committed up to 1)
  activity #1 onPause returned, onStop, onDestroy (changingConfigurations=true)
  activity #2 onCreate (restoring=true)
  game #2 create (EGL context 0x7d97c92eb800)
  game #2 load: nextId 1 from 14056 bytes, header and CRC ok
  ```
  - **There's no `game #1 DISPOSE` line.** Android 16 with the navigation-mode switch did the same: drained in 1006 ms, and game #2 loaded nextId 6.
  - **With no drain,** the rebuild went straight on. Game #2 "waited 974 ms for the writer before loading" and loaded nextId 2.
  - **Process death:**
    - with no drain, a 4 s write pending, then home and `am kill`: the relaunch loaded nextId 3, so seq 4 was lost
    - with the drain and a 1.5 s write: "pause: drained in 1122 ms", and the relaunch loaded nextId 4
  - **Back on the root screen:** `onPause begins (finishing=true)`, then `pause` (drained in 1139 ms), then `game #1 DISPOSE`, `onStop` and `onDestroy`.
  - **libGDX's limit:** `AndroidGraphics.pause` waits `4000l` ms, then logs "waiting for pause synchronization took too long; assuming deadlock and killing" and calls `Process.killProcess`.
- **U8, on Android 9 and 16:** `1 file pushed`, then `-rw------- 1 u0_a231 u0_a231 432 … game.json`, then `game #1 load: nextId 777 from 432 bytes, header and CRC ok`. A damaged file gave `load: REJECTED, CRC mismatch`.
- **Where the answers went:**
  - LLD §10 U5–U8, and §6 rows 1–2
  - TRD §0.4, §4.10, and TD-38, which corrects TD-28
  - EDGE-CASES LC-2 and T-3
  - CLAUDE.md's fixture row
  - Phase 6's build list: TD-38, and warming the codec
  - KNOWN ISSUES: K5 resolved
- **For Phase 6 and later:**
  - **One writer per process, and no threads or timers inside a game object.** The old game object is never disposed on a rebuild, so anything it owns outlives it.
  - **The drain in `pause()` holds Android's `onPause` while it waits:** normally milliseconds (U6), at most 2 s.
  - **Warm the codec while loading** by encoding the loaded state once.
  - **Phase 29 measures a release build on the borrowed phone.** A baseline profile may matter for the first taps.
- **DONE WHEN 1: PASS.** LLD §10's U5–U8 rows carry dated answers, with this evidence, all above:
  - the encode and decode times for 50 KB and the pack, on `LowEnd_A9`
  - the commit's p50 and p95
  - the recreation sequence, as logcat lines
  - the fixture commands and their output, now in CLAUDE.md

## Phase 6 — The vertical slice: one haggle, saved and resumed

STATUS: DONE

GOAL: On the phone, a walk-in seller offers a brass lamp. You haggle with −10%, −25%, the slider and Offer, then Accept or Walk away. The deal result shows the verdict. Every round is saved, and after Android kills the game it resumes at the same round.

BUILD:
- **The skeleton (LLD §1, TD-34):**
  - `core` moves under `….core.*`; an `assets/` folder is wired in
  - the `devtools` module (a dev-menu stub) and the `tools` module with its guards: dependency matrix, catches, file size, Android 7 APIs, palette
  - the merged-manifest guard: the permission allowlist and the exports allowlist, including `ProfileInstallReceiver` (BR-1)
  - `.githooks/pre-push`
  - `palette.py --json`, writing `palette.json`, and `Palette.java`
  - debug builds get `applicationIdSuffix '.dev'`, with the FileProvider authority taken from `${applicationId}` (BR-5); CLAUDE.md's commands are updated to match and run again
- **`logic`:**
  - `kernel`: `Money`, `Bp`, `BazaarSteps`, `IndianNumberFormat`, `Dates`, `Clock`, `Rng`, `Outcome`, `Rejected`, `Check`
  - `content`: a hand-written pack with one item and one personality, in English
  - `haggle`: `VisitFactory` (the walk-away price fixed at creation and never below scrap), `HaggleRules.respond`, `QuickButtons` (buying), `DealResult`, `WalkedAway`
  - `player.Wallet`
  - `game`: the `Game` façade, `TurnRef`, the owed deal result, `SaveSink`
  - `persist`: `SaveFormat` v1, `SaveCodec` (header, CRC, literal keys), `SaveLoader` (game file and first launch only)
- **`core`:**
  - the shell: `BazaarBossGame`, `ScreenRouter`, `ModalQueue`, `BackDispatcher` (in the haggle, back opens Pause), `TapGuard`, `RenderOnDemand` (as Phase 4 found)
  - the components it needs: Button (with its busy state), Quick-offer chip, Offer slider (bazaar steps, − and + nudges; its target 32 dp clear of each edge, and excluded from the back gesture on Android 10+), Price tag, Speech line, Meter, Panel, Modal card, Banner
  - fonts as Phase 3 found (TD-36): the distance-field baker in `tools`, with TD-36's base sizes, the glyph-offset fix and one-channel atlases, checked on the phone with the zoom test (CLAUDE.md), including the extremes: `label` at S on 280 dpi and `price` at XL on density 4.5; and a label that draws with the distance-field shader, sets its smoothing from its size on screen, and turns integer positions off (TD-37)
  - the icon atlas from Material Symbols through the same baker (LLD U20; the download needs the owner's yes first)
  - a placeholder face (shapes plus the mood word)
  - `SaveWriter` (one per process, coalescing), `FileSaveFiles`. The new game waits for the writer before loading, and `pause()` drains it, for at most 2 s (TD-38)
  - the codec warmed while loading, so the first tap isn't paying for cold code (U5)
  - the haggle screen, the deal result card and the pause card
- **`android`:** `singleTask` and the task-root check (LC-1); the wider `configChanges` (LC-2); pause on focus loss.
  - the view's `WindowInsets` passed to `core` (TD-35)
  - back through the launcher's own callback on Android 13+, through `PlatformServices.catchBack` (TD-35); the manifest comment that still says back is "routed to libGDX" is corrected with it
  - `excludeFromBackGesture` over the slider on Android 10+ (DESIGN §2.7, IN-4)

OUT OF SCOPE:
- Other personalities, selling and walking away's call-back (Phase 9)
- The 3 voices (Phase 8); faces (Phase 11); the stall (Phase 14)
- Backups and repairs (Phase 13); Settings (Phase 7); sound (Phase 23)

EDGE CASES: SV-1, SV-2, SV-4, LC-1, LC-2, LC-3 (the deal result), IN-1, IN-3, IN-4, HE-1 (buying), DV-1, DV-3, DV-5, DC-1, HO-2, HO-3, BR-1, BR-5.

TESTS:
- **CODE:**
  - DR6, DR7, DR8, DR10 and DR12 (the slice's subset); DR1 and DR2 on `Wallet`
  - the `Money` and `IndianNumberFormat` table
  - dates and a save round trip under `mr-IN`, `bn-IN`, `ur-IN`, `ar-EG` and `tr-TR`
  - the codec round trip, plus a renamed-field check
  - every guard
- **INTEGRATION:** the writer with real files: a kill at each of the 4 commit steps; coalescing; a stale turn.
- **USER:** the haggle screen's states through fixtures (if Phase 5's U8 works) or by playing; process death, then resume.

READS: LLD §1–§4, §7.1–§7.3, §9; TRD §4.2, §4.5, §4.10, §5.2; PRD F2, DR6–DR12, F15 AC1; DESIGN §2, §4, §10; APP-FLOW §1.7, §1.8 row 3; EDGE-CASES as listed.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, listing the DR tests, the locale tests and every guard.
2. CODE — the pre-push hook blocks a push when a test fails → the hook's output, from a deliberately failing test that is then reverted.
3. INTEGRATION — the kill-point test reloads after a kill at each of the 4 commit steps, and each reload equals "before" or "after", never between → the test report.
4. INTEGRATION — on the emulator: two offers, then `am kill`, then relaunch. The same seller, offers, mood and patience come back → screenshots before and after; the save's first line, `BBSAVE <crc> <len>`, read through `run-as`.
5. USER — the haggle screen in 5 states (first offer, counter, deal result, walked away, paused), at M, and at XL on 316 dp, in both navigation modes → `shots/p06-*.png`; all 16 checklist answers yes.
6. USER — a double tap on Accept makes one deal → the save's deal count, read through `run-as`, is 1.
7. PRODUCT — F2 AC1, AC2 (no walk-away price shown), AC3, AC4, AC5, and AC10 (buying); F15 AC1 → each checked on the emulator, noted in PROGRESS.
8. PRODUCT — the empty project's commands still work with the `.dev` package (`installDebug`, `am start`, `screencap`) → CLAUDE.md updated, with each command's output.

ASK FIRST IF: A spike's answer forces a design change, such as distance-field fonts needing a new library; the save needs fields beyond LLD's; anything needs a new permission.

DEPENDS ON: Phases 3, 4 and 5; Phase 2's answer on the Material Symbols download (the icon atlas).

PLAN MODE: Yes. It lays the architecture, and the save is the player's data.

PROGRESS:
- **Started 2026-11-26** on branch `phase-6-vertical-slice`, cut from `main` at `08ddf56`. **The owner approved the plan, decisions A–F included, on 2026-11-26.**
- **Size:** about **4 sessions**, not one. It is LLD slices 1, 3, 4 and 6 in part. Seven checkpoints, each committed and pushed, so a stop anywhere loses nothing.
- **The plan, in checkpoints:**
  1. **The skeleton.**
     - `core` moves under `….core.*`; `assets/` is wired into `android` and `lwjgl3`.
     - New `devtools` and `tools` modules; `.githooks/pre-push` runs `./gradlew check :android:assembleDebug`, as LLD §8 says (enabled once, with `git config core.hooksPath .githooks`).
     - `palette.py --json` writes `palette.json`, and `core.ui.style.Palette` is generated from it.
     - Debug builds get the `.dev` suffix, with CLAUDE.md's commands re-run.
     - Proof: `check` passes, and the hook blocks a deliberately failing test (DONE WHEN 2, 8).
  2. **The guards in `tools`, each with a failing fixture first:**
     - the dependency matrix (LLD §2.3)
     - empty and broad catches
     - classes over 500 lines
     - Android 7 APIs
     - the palette
     - `android`'s merged-manifest check: the permission allowlist, and the exports allowlist with `ProfileInstallReceiver`
  3. **`logic`, with tests written alongside:**
     - `kernel`: `Money`, `Bp`, `BazaarSteps`, `IndianNumberFormat`, `Dates`, `Clock`, `Rng`, `Outcome`, `Rejected`, `Check`
     - `content`: the hand-written slice pack
     - `haggle`: `VisitFactory`, `HaggleRules.respond`, `QuickButtons`, `DealResult`, `WalkedAway`
     - `player.Wallet`
     - `game`: `Game`, `TurnRef`, the owed deal result, `SaveSink`
     - `persist`: `SaveFormat` v1, `SaveCodec`, `SaveLoader`
     - Tests: DR6, DR7, DR8, DR10, DR12, DR1 and DR2; the money table; the five locales; the codec round trip and the renamed-field check
  4. **Saving in `core.persist`:**
     - `SaveWriter`, one per process and coalescing; the new game waits for it before loading, and `pause()` drains it, at most 2 s (TD-38). `FileSaveFiles`.
     - The integration tests: a kill at each of the 4 commit steps, coalescing, a stale turn (DONE WHEN 3)
     - The codec is warmed while loading (U5).
  5. **Fonts and icons:**
     - **Fonts:** the distance-field baker in `tools` (TD-36): gdx-freetype at build time, the glyph-offset fix, one-channel atlases at most 2,048 px, with the base sizes TD-36 sets
     - **Icons:** the Material Symbols icon atlas through the same baker (U20)
     - **The label:** one that sets its smoothing from its size on screen, with integer positions off (TD-37)
     - **Proof:** the zoom test on the phone, at the extremes: `label` at S on 280 dpi, and `price` at XL on density 4.5
  6. **The shell and the screens:**
     - the shell: `BazaarBossGame`, `ScreenRouter`, `ModalQueue`, `BackDispatcher`, `TapGuard`, `RenderOnDemand`
     - the nine components the slice needs; the placeholder face
     - the haggle screen, the deal result card and the pause card
     - **`android`:** `singleTask` and the task-root check; the wider `configChanges`; pause on focus loss; the view's `WindowInsets`; back through the launcher's own callback (TD-35, fixing the stale manifest comment); the slider's gesture exclusion
  7. **Proof on the emulator:**
     - process death, then resume (DONE WHEN 4)
     - the 5 states at M and at XL on 316 dp, in both navigation modes, with all 16 answers (DONE WHEN 5)
     - a double tap on Accept (DONE WHEN 6)
     - F2's acceptance criteria and F15 AC1 (DONE WHEN 7)
- **Decisions the docs leave open, for the owner to approve with the plan:**
  - **A. A placeholder haggle model.** PRD Q9 leaves the numbers to tuning, so these live in the slice pack, marked as placeholders. Phases 9, 11 and 12 (G1) tune them.
    - **The seller:** one personality, the emotional walk-in seller selling a brass lamp, as on the waitlist page.
    - **The walk-away price** comes from the item's value, its condition and the personality, and is never below scrap plus a margin (DR6, DR9).
    - **The opening price** is a markup on the walk-away price, and patience is a number of rounds.
    - **Each offer below the table price** changes the mood, more for a lowball, with a reason line (DR10). The seller then concedes part of the gap toward the higher of the offer and the line, never past the line, rounded to a bazaar step (DR8).
    - **When patience runs out,** they accept if the offer meets the line, and walk if not.
  - **B. The words** live in one English `Strings` table keyed by line ID, never in a screen, until Phase 8 moves them into `strings.csv`.
  - **C. Font and icon files** are committed under `content/fonts/` with their licences, and the baker checks their SHA-256 pins. The baked atlases are **generated at build time** into `assets/` (kept out of git), so they can't drift from their sources.
  - **D. Icons:** Material Symbols Outlined at DESIGN §2.5's settings, as a subset with only the slice's icons (pause, add, remove, the coin), from Google Fonts. No other icons are downloaded. *On 2026-12-01, with the owner's yes, the subset gained `info` and `error`, for the banners.*
  - **E. Out of the slice:**
    - "Last price?" and the call-back (Phase 9)
    - reputation changes (later phases), so the deal result shows the cost and the verdict
    - the godown (Phase 18), so a bought lamp isn't kept yet
    - after a deal, Continue brings the next walk-in seller, so play can go on
  - **F. Starting cash** is a placeholder of ₹2,500, as in the waitlist demo.
- **Edge cases handled in this phase:** SV-1, SV-2, SV-4, LC-1, LC-2, LC-3, IN-1, IN-3, IN-4, HE-1, DV-1, DV-3, DV-5, DC-1, HO-2, HO-3, BR-1 and BR-5. Each is placed in the plan's checkpoints above.
- **Checkpoint 1, the skeleton: done 2026-11-26** (commit `a04c520`; this evidence in the next commit).
  - **Built:**
    - `core` under `….core.app` and `….core.ui.style`; `assets/` wired into `android` and `lwjgl3`, its generated files kept out of git
    - `devtools`: a dev-menu stub, in debug builds only, through `DevToolsHook` (`android/src/debug`) and a no-op twin (`android/src/release`)
    - `tools`: the guards' home (checkpoint 2)
    - `.githooks/pre-push`, with LF endings pinned in `.gitattributes`
    - `palette.py --json --java`, writing `palette.json` and `Palette.java`
    - debug builds: `applicationIdSuffix = '.dev'`, named "Bazaar Boss (dev)"
  - **DONE WHEN 2 — PASS.** A deliberately failing `HookProofTest` in `logic`, then `git push`. The hook printed `pre-push: ./gradlew --offline check`, then `2 tests completed, 1 failed` and `pre-push: a check failed, so the push is blocked.` Git answered `error: failed to push some refs`, and nothing reached GitHub. The test was deleted, and `a04c520` then went through the same hook: `pre-push: every check passed`.
  - **DONE WHEN 8 — PASS.** CLAUDE.md now sets `PKG=io.github.rameshkumark24.bazaarboss.dev`, and each command ran again with it, on Medium_Phone_API_36.1 (2026-11-26):
    - `adb uninstall $PKG` → `Success`
    - `./gradlew :android:installDebug --offline` → `Installed on 1 device.`, `BUILD SUCCESSFUL in 5s`
    - `am start -W -n $PKG/io.github.rameshkumark24.bazaarboss.android.AndroidLauncher` → `Status: ok`, `LaunchState: COLD`, `TotalTime: 1434`. The short `/.android…` form no longer works: the class keeps its package, and the short form looks inside `.dev`.
    - `screencap` → `shots/p06-dev-package.png`: the empty-project label on the dusk surface
    - the fixture route through `run-as $PKG` → `1 file pushed`, then `game.json` owned by `u0_a234`; removed afterwards
    - `pm list packages` shows only `….dev`. `aapt2 dump permissions` lists only `io.github.rameshkumark24.bazaarboss.dev.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Logcat shows `dev menu: a stub (Phase 6)`.
  - **The release build carries no dev tools.** In `android-release-unsigned.apk`, `classes.dex` has no `DevMenu`, only the release `DevToolsHook` (a no-op). The package is `io.github.rameshkumark24.bazaarboss`, labelled "Bazaar Boss".
  - **BR-5's FileProvider half waits for Phase 21.** There is no FileProvider yet. When sharing adds one, its authority is `${applicationId}.fileprovider`, never written out.
- **Checkpoint 2, the guards: done 2026-11-26.**
  - **Built,** in `tools`: the rules and their tests in `src/test`, and `ManifestGuard` in `src/main`, so `android` can run it.
    - `DependencyRulesTest`: LLD §2.3's rows, with the matrix in `DependencyRules`
    - `CatchGuardTest` (LLD §4.4)
    - `FileSizeGuardTest` (LLD §9, tests included)
    - `Android7ApiGuardTest` (SV-2), over `logic`, `core` and `devtools`
    - `PaletteGuardTest`: `Palette` against `palette.json`, and no colour written anywhere else
    - `ManifestGuardTest`; and in `android`, `checkDebugMergedManifest` and `checkReleaseMergedManifest`, part of `check`: the permission allowlist and the exports allowlist (BR-1)
    - `tools`' test task now lists every module's sources, the palette and `settings.gradle` as inputs, so a change anywhere reruns the guards instead of leaving them UP-TO-DATE.
  - **Fixtures first.** The 46 tests first ran against rules that found nothing: `46 tests completed, 29 failed`, one failure for each "is caught" case. With the real rules, all 46 passed.
  - **The way around each guard, tried and refused.** Real files that compile were planted, then removed:
    - `haggle` imports an `auction` class, and `core` uses it → `DependencyRulesTest`: "haggle may not use auction: a domain feature uses only those to its left…" and "uses logic.auction.ProofLot: outside logic, only game, kernel, views…"
    - `System.currentTimeMillis()` in `logic` → "reads the wall clock: take a Clock (DR25; LLD §2.1)"
    - `catch (RuntimeException e) { }` → `CatchGuardTest`: "an empty catch block…" and "catches RuntimeException, which swallows bugs too…"
    - `String.join` → `Android7ApiGuardTest`: "String.join is API 26: it compiles under --release 8, then crashes on Android 7"
    - a 502-line class → `FileSizeGuardTest`: "502 lines. A class over 500 fails the build…"
    - `new Color(1f, 0f, 0f, 1f)` in `core` → `PaletteGuardTest`: "a colour written outside the palette…"
    - `Palette.SURFACE` edited by hand → "Palette's surface is #000000, but palette.json says #101b2b"
    - `INTERNET`, plus an exported receiver, in the manifest → `checkDebugMergedManifest`: "asks for android.permission.INTERNET, which is off the permission allowlist…" and "exports the receiver ….ProofReceiver. Only the launcher, and AndroidX's ProfileInstallReceiver behind DUMP, may be exported…"
    - The result: `46 tests completed, 6 failed`, and the manifest task failed. With the plants removed, `./gradlew check` → `BUILD SUCCESSFUL`, and both manifests pass.
  - **A real find:** the empty project cleared the screen with a hand-written colour. It now uses `Palette.SURFACE`. `/verify` on the emulator read `#101b2b` at three points, with the label still drawn.
  - **The hook now runs `check :android:assembleDebug`,** as LLD §8 and TRD §1.2 say. The plan had shortened it to `check`.
  - **Doc changes:**
    - LLD §2.3: rows 1 and 4 made precise to match §3.1, and a row for §2.1's JDK rule
    - TRD §4.11: the guard rows describe what was built
    - Phase 25: its list gains TRD's `singleTask` and the backup-rule attributes
- **Checkpoint 3, `logic`: done 2026-11-29.**
  - **Built,** in `logic`: 46 classes, the largest 219 lines.
    - `kernel`: `Money`, `Bp`, `BazaarSteps`, `IndianNumberFormat`, `Dates`, `Clock`, `Rng` (xoroshiro128**), `Outcome`, `Rejected`, `Check`
    - `content`: `ContentPack` and its defs, `Voice`, `LineId`, `Tuning`, and `SlicePack`, the hand-written pack: the brass lamp (worth ₹700, scrap ₹150, condition 2–5), the emotional walk-in seller, ₹2,500 of starting cash. Every number is marked a placeholder (Q9).
    - `stock.OfferedItem`; `player`: `PlayerState`, `Wallet`
    - `haggle`: `Visit`, `Haggle`, `Offer`, `VisitFactory`, `HaggleRules`, `EmotionalSeller`, `QuickButtons`, `HaggleView`, `DealResult`, `WalkedAway`, `DealRecord`
    - `day.DayState`; `records`: `Records`, `Stats`
    - `game`: `Game`, `HaggleCommands`, `HaggleStep`, `TurnRef`, `GameState`, `OwedResult`, `SaveSink`, `SaveHealth`, `NewGame`
    - `persist`: `SaveFormat` v1, `SaveCodec` (the header, the CRC, literal keys read strictly), `SaveLoader` (the game file and the first launch), `SaveFiles`, `LoadOutcome`, `ContentPackReader`
    - `logic` now uses libGDX's JSON utilities, in `persist` only, as the guard checks.
  - **Tests: 139, all passing** in `./gradlew check`, beside the guards' 46.
    - The rules, each named for its rule: `Dr01OneCurrencyTest`, `Dr02CashNeverBelowZeroTest`, `Dr06WalkAwayFixedAtStartTest`, `Dr07HiddenUntilTheDealTest`, `Dr08NoDealPastTheLineTest`, `Dr10EveryRoundExplainsItselfTest`, `Dr12PatienceCountsRoundsTest`
    - The money table: `MoneyTest` and `IndianNumberFormatTest` (₹0, ₹1, −₹350, ₹1,25,000, 99,99,999 → ₹1Cr, `Long.MIN_VALUE`), with `DatesTest`
    - `RngTest`, against xoroshiro128**'s published vector and a separate Python implementation
    - `LocaleTest`: numbers, dates and a save round trip under `mr-IN`, `bn-IN`, `ur-IN`, `ar-EG` and `tr-TR`, byte for byte the same as under `Locale.ROOT` (DV-1)
    - `SaveCodecTest`:
      - the round trip
      - the v1 fixture, read value by value and written back byte for byte
      - a key renamed on disk is caught, never read as 0 (SV-1)
      - unknown, repeated and mistyped keys are refused
      - damaged bytes are refused before parsing
    - `SaveLoaderTest`; `QuickButtonsTest` (HE-1, DC-1); `VisitFactoryTest` (HE-2); `HaggleRulesTest`
    - `GameTest`: a stale turn changes nothing (IN-1); a double tap on Accept makes one deal; a result owed across a restart (LC-3); a resume at the same seller, offers, mood and patience (F15 AC1)
  - **The tests bite.** Nine rules were broken in the code, one at a time, and each broke its tests:
    - DR8: a counter conceding past the line
    - DR2: a payment beyond cash
    - SV-1: an unknown key let through
    - HE-1 and DC-1: a chip that doesn't move a full step
    - DV-1: digits from the phone's language
    - IN-1: a stale turn going through
    - LC-3: an owed result skipped
    - DR12: patience not spent
    - DR7: the verdict showing the deal price

    DR8's property test missed its mutation at first. With the slice's numbers, any offer that isn't an insult already meets the line, so a counter never comes near it. The test now also haggles with 3,000 made-up sellers, and has a direct case.
  - **The v1 fixture,** `logic/src/test/resources/saves/v1.json`, is a real save from this build: one lamp bought for ₹610 (verdict: ₹320), and the next seller's haggle under way. `.gitattributes` keeps its bytes exact (`-text`), since the header's CRC covers every byte.
  - **Decisions the slice made, for the owner to confirm:**
    - **Offers only rise.** An offer below your own last one is refused, the slider starts at your last offer, and a quick chip that would go below it is greyed out. Without this, after two rounds "−10%" offered less than you already had, and annoyed the seller: a one-tap trap. **Recommended:** keep it, and let G1's playtests check it. **Confirmed by the owner, 2026-12-01.**
    - **The placeholder model's details (decision A):**
      - a deal at the offer when it meets the line and is within one step of the table
      - an insult, below 55% of the table, costs 2 patience and 35 mood
      - the emotional seller leaves at mood −60, but never from an offer that meets the line
      - a counter gives up 40% of the gap, plus 0.2 points for each point of mood
    - **Format v1** leaves out TRD §4.5's three conditional fields, as TRD §4.5 now says.
    - **Until the day loop (Phase 14),** a new walk-in seller replaces the finished visits, so the save stays small. *(It said Phase 10, LLD's slice number; corrected by doc check 2.)*
  - **Known limit of the slice:** there's no income yet, so after four to six lamps the player can only haggle and walk away. Selling arrives in Phase 9, and the godown in Phase 18.
- **Checkpoint 4, saving in `core.persist`: done 2026-11-29.**
  - **Built:**
    - `SaveWriter`: one per process (`shared`), on its own daemon thread. It writes the temp file, fsyncs, closes, then renames, and reports "committed" only after all of that. It keeps at most one pending document, so commits queued behind a slow write coalesce. Each game gets its own sink (`sinkFor`), and hears only its own results. `awaitIdle(ms)` is what a new game calls before loading, and what `pause()` calls with its 2 s cap (TD-38). A second writer on the same folder refuses to start (LC-1).
    - `SaveDisk`, the commit's three disk steps, and `FileSaveDisk`. The rename is pluggable: Android's `File.renameTo`, and `Files.move` for the Windows desktop (SV-4).
    - `FileSaveFiles` (logic's `SaveFiles` port) and `SaveFolder`: `files/save/game.json`, `game.json.tmp`, `bak1.json`, `bak2.json`, `broken/`
    - `Game.warmUp()` in `logic`: the codec runs once, unsaved, while loading (U5). `core` calls it when the screens arrive in checkpoint 6.
    - `core` now has JUnit tests: on the JVM, with real files, no GL.
  - **DONE WHEN 3 — PASS.** `SaveWriterKillPointTest` kills the process at each step of a commit with the real `Game`, the real writer and real files. The next launch then loads exactly the state from before the command or after it. A dying commit is never reported as saved, and only a kill after the rename keeps the command:
    - `killed BEFORE_THE_TEMP_WRITE PASSED`
    - `killed AFTER_A_PARTIAL_TEMP_WRITE_BEFORE_FSYNC PASSED`
    - `killed AFTER_FSYNC_BEFORE_THE_RENAME PASSED`
    - `killed AFTER_THE_RENAME_BEFORE_THE_CALLBACK PASSED`
  - **The rest of the INTEGRATION tests,** in `SaveWriterTest` and `GameThroughTheWriterTest`, 21 tests in `core` in all:
    - coalescing: four commits behind a slow write make two writes, and "committed 4" covers them
    - a stale turn: a double tap on Accept reaches the disk as one deal (IN-1; the logic half of DONE WHEN 6)
    - a failed rename is a failed commit, and the save keeps its old bytes (SV-4)
    - a full phone is STORAGE_FULL, and the next commit that lands clears it (SV-5)
    - a surprise inside a write is reported, and the writer lives on
    - a load waits for the pending write (TD-38); `awaitIdle` stops at its limit
    - a leftover temp file is overwritten, never loaded
    - after a kill, the next launch resumes at the same seller, offers, mood and patience (F15 AC1)
  - **The tests bite.** Five writer faults were put in on purpose, and each broke its tests: writing over the save with no temp file, counting a failed rename as saved, `awaitIdle` not waiting, reporting "committed" before the disk steps, and no coalescing.
- **Checkpoint 5, fonts and icons: done 2026-11-29.**
  - **The fonts, in `content/fonts/`:**
    - Roboto 400 and 500, and Rozha One: the files Phase 3 downloaded, still matching their pins
    - the Material Symbols subset, downloaded with the owner's yes of 2026-11-26 from Google Fonts' own API, at DESIGN §2.5's settings. It holds only the slice's icons: pause, add, remove, and `currency_rupee_circle` for the coin.
    - their licences beside them (the OFL twice, Apache 2.0), and `SHA256SUMS` pinning all four. `*.ttf` is binary in git.
  - **The baker,** `tools`' `FontBaker` (TD-36):
    - FreeType renders each glyph unhinted at 4× the base size. An exact distance transform (Felzenszwalb and Huttenlocher's) runs at that size, and the field is sampled at each base pixel's centre.
    - Each cell sits on the base pixel grid from the pen, padded by the spread, so every offset is a whole pixel: the glyph-offset fix.
    - It writes one-channel PNGs (the smallest power-of-two rectangle that fits), and BMFont files whose padding is the spread.
    - `./gradlew :tools:bakeFonts` writes them to `assets/fonts/`, which git ignores. android's `preBuild` and lwjgl3's `processResources` run it first. It refuses a font that isn't pinned, or doesn't match its pin.
    - **Baked:** Roboto 500 at 128 px (spread 16) into 2,048 × 1,024; Rozha One at 96 (12) into 1,024 × 1,024; Roboto 400 at 64 (8) into 1,024 × 512; the icons at 96 (12) into 256 × 256. That's 0.53 MB of PNG in all (TD-36 estimated about 0.4 MB), and about 3.5 MB of Alpha textures.
  - **10 tests in `tools`:**
    - the distance transform equals brute force on 40 random images
    - every character of every face is there, read back by libGDX's own `BitmapFont` parser
    - the padding is the spread; the atlases are one-channel and within 2,048 px; Roboto's digits are tabular
    - baking twice gives the same bytes; an unpinned or changed font is refused
  - **The runtime in `core`:**
    - `core.ui.style`: `Type` (DESIGN §2.2's scale), `Face`, and `TextSize` (picked from Android's font scale)
    - `core.text.Fonts`, which loads the four atlases
    - `core.ui.DfLabel`. It sets `u_smoothing` to the spread × the font scale × the density, and keeps fractional positions (TD-37).
    - `PlatformServices.fontScale()` and `density()`, in LLD §3.1
  - **A bug found on the emulator, and fixed.** Labels of one face share a font, so a label's glyphs were built at the scale of whichever label set it last: titles and prices drew spaced apart. `DfLabel` now sets its own scale before each use.
  - **The proof: the zoom test on the emulator,** with a type specimen that stands in for the haggle screen until checkpoint 6:
    - `label` at S on 280 dpi (0.18× its base): `shots/p06-zoom-label-s-280dpi.png`, crisp, with no blur or bleeding
    - `price` at XL on density 4.5 (1.77×): `shots/p06-zoom-price-xl-720dpi.png`, smooth, with no notches
    - the icons at 24 dp on 280, 420 and 546 dpi: `shots/p06-zoom-icons-*.png`, clean. LLD U20 is answered.
    - Measured across vertical stems at 280, 420, 546 and 720 dpi, every edge has exactly one part-covered pixel: as sharp as an edge off the pixel grid can be.
    - The whole screens are `shots/p06-fonts-m-420dpi.png`, `-s-280dpi`, `-xl-720dpi` and `-m-546dpi`. Every setting was put back: density 420, font scale 1.0.
    - The desktop window draws the specimen too.
  - **Not done yet:** DESIGN §2.2's −1% tracking on `display` and `price`, since libGDX lays text out by whole advances. Checkpoint 6 adds it to `DfLabel`, with the price components.
- **Checkpoint 6 comes in three parts,** each committed and pushed: 6a the platform port and the android pieces, 6b the components, 6c the shell and the screens.
- **Checkpoint 6a, the platform port and the android pieces: done 2026-12-01.**
  - **`core.platform.PlatformServices`** now has everything the slice uses: `safeInsets()`, `catchBack()`, `backComesAsKey()`, `excludeFromBackGesture()`, `onFocusChange()`, `onConfigChange()`, `versions()`, `filesDir()` and `replace()`. LLD §3.1 lists the four it adds: `backComesAsKey`, `onConfigChange`, `filesDir` and `replace`.
  - **`android`:**
    - **Insets:** read in the view's `OnApplyWindowInsetsListener` (the system bars plus the cutout), with a frame asked for when they change. Never libGDX's (TD-35).
    - **Back:** on Android 13+, the launcher's own `OnBackInvokedCallback`, registered only while `core` catches back, handing each back over with `postRunnable`, which also asks for a frame. Below 13, `setCatchKey(BACK)`.
    - **The rest of the port:**
      - the gesture exclusion on Android 10+
      - focus and configuration changes, posted to the render thread
      - the version code from the package
      - the files folder, with `File.renameTo`
      - all through the activity's own application, never libGDX's `Gdx` statics
    - **The manifest:**
      - `launchMode="singleTask"`
      - `configChanges` gains `smallestScreenSize|density|fontScale|uiMode|locale|layoutDirection`
      - the stale "routed to libGDX" comment on back is corrected
    - **The duplicate check (LC-1).** The launcher closes a second copy: one started while another lives in the process, or a launcher tap stacked on the game instead of bringing it forward.
      - **A finding:** libGDX 1.14.2's `onDestroy()` uses a field that only `initialize()` sets. A launcher that finishes before `initialize()` would crash the process, and the live game with it (read from the bytecode).
      - So the copy starts an empty application with sound off, then finishes.
  - **`lwjgl3`:** Escape plays back; no insets; saves go in `~/.bazaar-boss-dev`, replaced with an atomic replacing move.
  - **Proof on the emulator** (Medium_Phone_API_36.1, Android 16, 2026-11-29; the install, launch and LC-1 run again on 2026-12-01 before the commit):
    - **LC-1:** EDGE-CASES' reproduction (`am start … -f 0x18000000`) printed "Activity not started, intent has been delivered to currently running top-most instance", leaving one instance.
    - **LC-1's back-up check:** with `singleTask` taken out for the test only, the second launcher (`LAUNCH_MULTIPLE` in logcat) closed itself. One instance remained, in the same process (PID 3846 before and after); the crash buffer was empty, and the game still drew.
    - **LC-2:** `font_scale 1.3`, `wm density 546` and night mode each left the game running, with the same process and activity. Its only log lines were "WindowInsets changed": the bars grew from 63 to 82 px and from 126 to 164 px, then shrank back. Every setting was put back.
    - `./gradlew check` passes. Android Lint finds only the expected `MissingApplicationIcon`; both merged manifests pass the guard.
  - **Not wired yet:** nothing calls these until 6c's shell. The specimen screen still reads the font scale and density once.
- **Checkpoint 6b, the components: done 2026-12-01.**
  - **Shapes in code, `core.art`** (IDEA D2; TRD TD-19):
    - a canvas of premultiplied floats where every edge is a one-pixel ramp, from each shape's signed distance
    - circles, rings, ellipses, rounded rectangles with a radius per corner, strokes, polygons, holes
    - SVG-style paths, so the waitlist sketch's face carried over
    - a three-box blur for the shadow
    - `FaceArt`: the placeholder face in five moods. `TagArt`: the paper tag, with its notch, hole and shadow.
  - **Styles, `core.ui.style`:**
    - `Space` (S4 to S48, with DESIGN §2.1's named gaps), `Radius`, `Motion`, `Surfaces`
    - `Drawables`: every rounded fill, both shadows, the thumb and the marks, drawn at the screen's density, one texture pixel per screen pixel, white and tinted to their role
    - `Styles`: all of it for one density and text size, made again on a config change
    - `palette.py` gained a `shadow` role, black, for shadow-raised: the colour guard rightly refused `Color.BLACK`. Every contrast pair still passes; DESIGN §2.4 says so.
  - **`core.text.Strings`:** the English for every `LineId` and every UI word (decision B). The seller's opening, counter and hold lines are what he says; the player's reasons explain the mood.
  - **The components, `core.ui`:**
    - `GameButton` (primary, secondary, text, icon) with pressed, disabled and busy
    - the quick-offer chips, as secondary buttons with a true minus sign
    - `OfferSlider`, with `OfferRange` putting its stops on the bazaar grid; − and + nudges
    - `PriceTag`, `SpeechLine`, `PatienceMeter`, `Panel`, `ModalCard` over `ModalLayer`'s scrim, `Banner`, `MoodFace` (a 150 ms crossfade)
    - `ActionRow`: a row of buttons that stacks when it doesn't fit
    - `DfLabel`: DESIGN's −1% tracking on display and price; wrapped lines that settle within the frame, as libGDX's own Label does
  - **22 new tests in `core`:**
    - every line ID and UI word has English, kept to DESIGN §7: curly quotes, an ellipsis, no em dashes, no "please", exclamation marks only in what characters say
    - the slider's stops are always on the grid and inside the view's range
    - the canvas: one-pixel edges, painting over, holes, and a blur that keeps its weight and matches its sigma
  - **Proof on the emulator** (Medium_Phone_API_36.1, with a component specimen that 6c replaces):
    - at M on 420 dpi: `shots/p06-components-m-420dpi.png`
    - pressed (Accept at 0.97 in its pressed colour): `shots/p06-components-pressed.png`
    - busy (the tapped Offer says "Saving…" after 400 ms, keeping its width): `shots/p06-components-busy.png`
    - the deal card and the pause card over the scrim, with the screen's own buttons resting, so one marigold shows: `shots/p06-components-deal-card.png`, `-pause-card.png`
    - XL text on 316 dp (`font_scale 1.3`, `wm density 546`): `shots/p06-components-xl-316dp*.png`. It arrived as a config change, same process, and the styles were rebuilt.
    - the zoom test on the 13 dp caption, the 36 dp price, the tilted tag and the thumb: `shots/p06-zoom-components-*.png`, all clean
    - every setting was put back: density 420, font scale 1.0
  - **Found on the emulator, and fixed:**
    - a wrapped label asked for its height before it had a width, so the banner filled the screen
    - at XL on 316 dp, the three actions didn't fit and clipped the panel on both sides: they now stack (DESIGN §2.7 row 1 says so)
    - the content above the panel ran behind it: it now scrolls (DESIGN §4's ScrollPane)
    - a busy button shrank to "Saving…" and moved its neighbours
  - **DESIGN §10 on the specimen:** 15 yes. Question 10 meets a conflict inside DESIGN; see the owner's questions below.
    - On question 8: the bottom panel's fill runs behind the navigation bar, as an edge-to-edge sheet does; no control or text is under any bar.
  - **For the owner:**
    - **Concentric corners in the modal card.** DESIGN §2.4 wants nested corners concentric (outer = inner + padding), but §2.7 gives the card radius 24 with 24 padding around radius-8 buttons, and 8 + 24 isn't 24. The panel is fine (8 + 16 = 24). *Recommended:* the card's actions sit 16 dp from its bottom and right edges, so its corner button is concentric, while its text keeps 24.
    - **The banner's icon.** DESIGN §2.7 gives banners an icon, but the icon subset holds only pause, add, remove and the coin (decision D). *Recommended:* yes to downloading Material Symbols' `error` and `info` into the subset, the same way as before; until then, banners have no icon.
- **Checkpoint 6c, the shell and the screens: done 2026-12-01.**
  - **The shell, `core.app.BazaarBossGame`** (TRD §4.10):
    - it takes the process's one writer and waits for it before loading (TD-38), then loads: a first launch starts a new game; an unreadable save moves to `broken/` and a new game starts, with an info banner saying so; a newer save is never touched, and the newer-save screen blocks the game (F15 AC7)
    - it warms the codec while loading (U5), draws on demand, and drains the writer in `pause()`, at most 2 s
    - back comes through the launcher's callback on Android 13+, and as a key below it and as Escape on the desktop (TD-35)
    - a lost focus pauses the haggle; a font or display size change rebuilds the styles and the screen, while the game and the flow carry on (LC-2)
  - **`core.app`:** `TapGuard` holds each command's step until its commit is on disk, then shows it (HO-2, HO-3); `RenderOnDemand`'s frame time (a frame over 100 ms acts as 1/60 s); `SystemClock`; `NewerSaveScreen`.
  - **`core.haggle`:**
    - `HaggleFlow` sends each command with the turn it showed (IN-1) and keeps what's only the UI's: the slider's choice, Pause, and the last haggle, drawn behind its result after a rebuild. Its `back()` is APP-FLOW §1.7's rule for the slice: Pause resumes, a result continues, the haggle pauses and never walks away.
    - `HaggleScreen`, in the waitlist sketch's order; `OfferHistory`; `Cards` (the deal result, the Lesson, Pause)
    - the slider starts at your last offer; before your first, at −25%, held inside what you may offer, so never at ₹1 when cash is short
  - **Not built as their own classes yet:** `ScreenRouter`, `ModalQueue` and `BackDispatcher`. The slice has one screen and one card at a time, so the shell holds the screen, `ModalLayer` the card, and `HaggleFlow.back()` the back rule. They come with the second screen (Phase 7's Settings).
  - **13 tests in `core`:** `HaggleFlowTest` against a real game from the slice pack: a step shows only once its commit is on disk; a double tap on Accept makes one deal; a failed commit still shows its step, and the banner clears on the next save; back pauses and never walks away; back on a result continues; a result that lands while paused takes Pause down; the slider's start, including short of cash; a rebuilt screen gets the same step, choice and Pause. `RenderOnDemandTest`.
  - **Found on the emulator, and fixed:**
    - before the first offer, the empty reason line kept a blank row
    - an owed result shown first after a restart had the haggle's empty parts behind it
    - at XL on 316 dp the three actions stacked into 170 dp: the row now keeps Walk away and Accept on one line above a full-width Offer, and a text button pads 12 dp, not 16
    - short of cash, the slider started at ₹1
    - after a rebuild, a result card had nothing behind it
- **Checkpoint 7, the proof on the emulator: done 2026-12-01** (Medium_Phone_API_36.1, Android 16).
  - **DONE WHEN 1 — PASS.** `./gradlew check` → `BUILD SUCCESSFUL`: logic 140 tests, core 56, tools 56, none failing. They include `Dr01OneCurrencyTest`, `Dr02CashNeverBelowZeroTest`, `Dr06WalkAwayFixedAtStartTest`, `Dr07HiddenUntilTheDealTest`, `Dr08NoDealPastTheLineTest`, `Dr10EveryRoundExplainsItselfTest`, `Dr12PatienceCountsRoundsTest`, `LocaleTest`, `SaveCodecTest`, and every guard: `DependencyRulesTest`, `CatchGuardTest`, `FileSizeGuardTest`, `Android7ApiGuardTest`, `PaletteGuardTest`, `ManifestGuardTest`, with both merged manifests passing. Lint: only K1.
  - **DONE WHEN 4 — PASS.** Two offers (₹455, then ₹475; he countered ₹545, then ₹520), Home, `am kill`: the process was gone. The relaunch was cold, in a new process, and showed the same seller, four lines with their reasons, "Hopeful", "You barely moved.", 2 left and the slider at ₹475: `shots/p06-kill-before.png`, `p06-kill-after.png`. The save's first line through `run-as`: `BBSAVE eafcbb2b 1446`.
  - **DONE WHEN 6 — PASS.** Two taps on Accept at the same instant, from the device's shell (`input tap … & input tap … & wait`): the save through `run-as` holds **1** deal (₹520, walk-away ₹320), cash ₹2,500 → ₹1,980, `stats.deals` 1, the deal owed.
  - **DONE WHEN 7 — PASS,** each on the emulator:
    - **F2 AC1:** an offer brings a counter, and one line explains the mood ("Weighing your first offer.", "You barely moved."): `p06-haggle-counter-*.png`
    - **F2 AC2:** the face, mood word and patience; the item and the price on the tag; the offers so far, each with its reason. No walk-away price anywhere in a haggle (`HaggleView` has none, DR7). Mood is the face plus its word.
    - **F2 AC3:** with ₹95 against a ₹695 seller, the slider's top stop is ₹95, + is disabled, and so are Accept and both chips: `p06-haggle-cash-limit-m-3button.png`
    - **F2 AC4:** three more offers at ₹700 ran his patience out; ₹700 met his ₹410 line, so he accepted (`p06-f2-ac4-patience-out.png`). Below the line, he walks: ₹390 (an insult, 2 patience), then ₹395 and ₹400 against the same ₹780 seller ended in "Lesson: he ran out of patience…", with no deal and cash unchanged; the save owes `lesson_out_of_patience` (`p06-f2-ac4-out-of-patience-walks.png`; also `dr08_patienceOut_offerBelowLine_walks`).
    - **F2 AC5:** the deal result shows the cost and "He’d have taken ₹320."; reputation waits for a later phase (decision E)
    - **F2 AC10:** one tap on −10% made the offer at once, "You offered ₹700" from ₹780, and both chips greyed out once neither could beat the table: `p06-f2-ac10-quick-chip.png`
    - **F15 AC1:** an offer, `am force-stop`, a cold relaunch: the same customer, item, offers, mood and patience (`p06-f15-ac1-*-force-stop.png`)
    - **And:** a kill while the deal card was up brought the card back once (LC-3, `p06-owed-deal-after-kill.png`); back on Android 16, through the launcher's callback, continued the deal card, paused the haggle and resumed it; Walk away ended in the Lesson (F2 AC7, AC8); switching the navigation mode recreated the activity in the same process, and the new game reloaded the owed Lesson.
    - The slider's track is kept from the back gesture: `dumpsys window` shows `mSystemGestureExclusion=SkRegion((189,1928,892,2054))`, its 48 dp target, 72 dp in from each edge (IN-4).
  - **DONE WHEN 5 — PASS on 2026-12-01, once the owner had settled question 10 (below). Until then: all 20 screenshots taken; 15 answers yes; question 10 waited for the owner.**
    - `shots/p06-haggle-{first-offer,counter,deal-result,walked-away,paused}-{m,xl}-{3button,gesture}.png`: at M on 420 dpi, and at XL on 316 dp (`font_scale 1.3`, `wm density 546`), in both navigation modes. The zoom test: `shots/p06-zoom-haggle-*.png`, clean.
    - Yes to 1–9 and 11–16. On 8, the bottom panel's fill runs behind the navigation bar, as an edge-to-edge sheet does; no control or text is under a bar. On 12, at XL the middle scrolls and the actions reflow; nothing clips.
    - **Question 10 is a conflict inside DESIGN** (raised in 6b): the modal card's radius 24 and 24 padding can't be concentric with its radius-8 button. It needs the owner's decision; the check isn't edited.
  - Every setting was put back: density 420, font scale 1.0, 3-button navigation.
- **Closed 2026-12-01: the owner approved all three recommendations** ("approve all recommended; close phase 6").
  - **The modal card's corners (DESIGN §10, question 10):** its actions now sit 16 dp from its sides and bottom, its text 24, so a button in a corner is concentric (24 = 8 + 16). DESIGN §2.1 and §2.7 row 9 say so.
  - **The banner's icon:** the Material Symbols subset was downloaded again from Google Fonts' own API, as on 2026-11-26, with `info` (U+E88E) and `error` (U+F8B6) added. It's a 3,652-byte TrueType font, checked against its own character map, and its pin in `SHA256SUMS` is new: `dcb12d1b…`. The baker draws 6 icons. Error banners show `error`, info banners `info`; DESIGN §2.7 row 10 says so.
  - **Offers only rise:** kept, as built; checkpoint 3's note records the confirmation.
  - **Found while retaking the screenshots, and fixed:**
    - **Every label was coloured twice.** `DfLabel` gave the glyph layout its colour, and then tinted the cache with it again: text-muted came out near half its brightness, disabled text almost vanished, and a button laid out while disabled kept its grey once enabled (Accept, after a rebuild during a result). The layout is now white and the tint applies the colour once. On the emulator the colours now read exactly #f5f1ea (`text`) and #b6becb (`text-muted`).
    - **The first frame waited seconds for the art drawn in code.** Measured in the debug build on the emulator: the styles took 6.2 s on the first launch after install and about 2.1 s later, and the face 1.3 s. Now the shadows are drawn at half a pixel per dp with only their opacity blurred; the pixels go into a Pixmap in one bulk copy; the copy and fill loops make no method calls per pixel; polygons and strokes measure only the edges near a pixel; a curve has 8 pieces, not 12; the price tag's paper and shadow are separate textures. The styles now take about 0.4 s and the face about 0.5 s; from the tap to the first screen is about 4 s in the debug build, where this code runs interpreted. The release build is measured on the phone later (K6).
  - **The evidence, from the final build:**
    - DONE WHEN 5's 20 screenshots, all taken again after both fixes: `shots/p06-haggle-{first-offer,counter,paused,deal-result,walked-away}-{m,xl}-{3button,gesture}.png`. All 16 answers yes. On 10: the card's corner button now nests in its corner.
    - The banners with their icons: `shots/p06-banner-info-unreadable.png` (a broken save moved to `broken/`, a new game, the info banner gone after 4 s) and `shots/p06-banner-error-storage-full.png` (storage filled with `fallocate`: the offer's save failed, the error banner said so and play went on; with the space freed, the next save succeeded and the banner went: `p06-banner-error-cleared.png`, F15 AC4).
    - The other evidence above is behaviour (kills, deal counts, the acceptance checks) and stands; its screenshots predate the colour fix.
    - `./gradlew check`: logic 140 tests, core 57, tools 56, all passing; Lint, only K1.

## Phase 7 — The legal pages and the first Play upload

STATUS: DONE (2026-12-10). The owner moved its three Play checks to Phase 30 (PROGRESS)

GOAL: The privacy policy and short terms are live at public URLs and linked inside the game, and the vertical slice is installed on the owner's phone from Play's internal testing track.

BUILD:
- **Privacy policy v1**, written only from PRD §8.5 and CR15: `site/bazaar-boss/privacy/index.html` and `privacy/v1/`.
- **Short terms v1:** game money has no value; no prizes; no warranty; Indian law; the contact. RESEARCH L-14 requires terms only with purchases; these are written now so testers have them.
- The owner publishes both through the same GitHub Pages route as the waitlist.
- **A minimal Settings screen, reached from Pause:**
  - Privacy policy, opened in the browser; with no browser, the URL is shown instead
  - Terms
  - the app version and the save version (F16 AC2, AC4)
- **The shell's router,** since Settings is the first routed screen: `ScreenRouter`, `ModalQueue` and `BackDispatcher` (LLD §1.2). Phase 6 deferred them to here, and devtools' screens are overlays. APP-FLOW §1.7's rows move from `HaggleFlow.back()` into `BackDispatcher`'s one table.
- **The release build:** a signing config that reads the key from a file outside git; R8 on; `bundleRelease`.
- **Play Console**, the owner following the agent's checklist:
  - the privacy URL
  - Data safety, "No data collected or shared", and the ad ID set to "No"
  - the content-rating questionnaire, after reading its gambling definitions (Q16)
  - target audience: 18+
  - the internal testing track, with the owner as tester; upload the bundle
- The refund terms wait for purchases (Phase 38): v1 takes no money.

OUT OF SCOPE: The store listing's text and images (Phase 30); the closed track; the rest of Settings (Phase 22).

EDGE CASES: SV-1 (the release build reads its own saves), ST-2 (forms that match the build), ST-4 (16 KB, checked at upload), OP-5 (the policy URL is permanent).

TESTS: CODE: the Settings view shows both versions. INTEGRATION: `aapt2 dump permissions` on the release APK. USER: Settings' states; the browser hand-off, and its no-browser fallback.

READS: PRD §8.1, §8.2 (CR13–CR18), §8.5; RESEARCH L-14; TRD §1.3 (Ship), §5.3, §5.4, §6.1; APP-FLOW §1.7; DESIGN §7.

DONE WHEN:
1. CODE — `./gradlew check :android:assembleRelease :android:bundleRelease` succeeds → the output.
2. INTEGRATION — `aapt2 dump permissions` on the release APK lists nothing beyond AndroidX's app-private permission → the output.
3. INTEGRATION — the release (R8) build plays the slice, is killed, and resumes → screenshots before and after.
4. USER — Settings (from Pause) shows Privacy policy, Terms and both versions. Privacy policy opens the live page; with no browser, the URL shows → screenshots.
5. PRODUCT — the policy and the terms are live at `…/bazaar-boss/privacy/`, `…/privacy/v1/` and `…/terms/` → the URLs and 360-px screenshots.
6. PRODUCT — Play Console has the privacy URL, Data safety "No data collected or shared", the ad ID set to "No", the content rating, and target audience 18+ → a screenshot of each.
7. PRODUCT — the internal-track build is installed on the owner's phone from Play → a screenshot from the phone.

ASK FIRST IF: Play Console asks for anything paid, or for identity steps not yet done; the rating questionnaire's answers aren't clear (Q16); Play flags 16 KB pages or the target API.

DEPENDS ON: Phase 6; Phase 2 (the upload key, the Play Console entry, the game's email).

PLAN MODE: Yes. It makes statements about user data, and it handles the signing key.

PROGRESS:
- **Started 2026-12-07** on branch `phase-7-legal-and-play`, cut from `main` at `1994f16` (Phase 10 merged, PR #11), once Phase 2's upload key, Play Console entry and 2-step verification were done (Phase 2's PROGRESS). Plan mode: the plan below waits for the owner's approval before any code.
- **Found while reading:**
  - TRD §5.4 and §6.1 name the policy's URLs but not the terms', which DONE WHEN 5 names (`…/terms/`); §5.3 has no intent row for Terms.
  - `PlatformServices` can't open a URL yet. libGDX's `Gdx.net.openURI` checks for a browser first, which Android 11+ hides without a `<queries>` block, so TRD §5.3's rule (start the intent, catch `ActivityNotFoundException`) needs our own method.
  - The icon subset has no back arrow (pause, add, remove, coin, info, error), so Settings' way back needs either a new icon (a download) or a text button.
  - `AppVersions` holds only the versionCode; Settings shows the versionName too (F16 AC4). The save's version is `SaveFormat.CURRENT`.
  - LLD lists `LaunchRouter` with the router for Phase 7, but this phase's BUILD doesn't; launch routing stays in `BazaarBossGame` until Phase 22's first launch.
- **Approved by the owner (2026-12-07), with every recommendation:**
  1. The pages name the developer as **Rameshkumar Kannan**, with the contact email `rameshkumaroff@gmail.com` (PRD CR12; already public on the waitlist page).
  2. Settings' way back is Material Symbols' **back arrow**, added to the icon subset: a download from Google Fonts' own API (Apache-2.0), pinned like the rest.
  3. The release build reads the key's path and password from **`C:\Users\Asus\keys\bazaarboss-upload.properties`**, which the owner makes from the agent's template. It stays outside git, and the agent never opens it.
  4. The agent **publishes the pages** to `rameshkumark24.github.io` once the owner has read them, as in Phase 1.
  5. Play's **"Declare your trader status"** (the EU's Digital Services Act) waits until an EU release; v1 is India only (PRD CR10).
  6. The terms keep a **`…/terms/v1/`**, as the policy keeps `…/privacy/v1/` (TRD §6.1).
- **The plan, one commit per item:**
  1. **Docs first:** TRD §5.3 (a Terms row, like the policy's), §5.4 and §6.1 (`…/terms/` and `…/terms/v1/`, permanent); LLD (what `ScreenRouter`, `ModalQueue` and `BackDispatcher` own); APP-FLOW's Settings row for v1; DESIGN's Settings screen; the PRD data table checked unchanged (Settings shows versions and opens two pages; nothing is collected).
  2. **The pages:** privacy policy v1 at `site/bazaar-boss/privacy/` and `privacy/v1/`, written only from PRD §8.5 and CR15; short terms v1 at `terms/` and `terms/v1/` (game money has no value; no prizes; no warranty; Indian law; the contact). Styled like the waitlist page: no cookies, trackers or outside loads. 360-px screenshots. Published after the owner reads them.
  3. **The router:** `core.app.ScreenRouter` (a stack: the haggle, Settings; the newer-save block as a root), `ModalQueue` (one card at a time) and `BackDispatcher` (APP-FLOW §1.7's rows, moved out of `HaggleFlow.back()`). Tests for the back table and the stack.
  4. **Settings, from Pause:** a Settings button on the Pause card; the screen holds Privacy policy and Terms (opened in the browser through a new `PlatformServices.openUrl`; with no browser, a card shows the address), the app version (versionName and versionCode) and the save version. Its lines in `strings.csv`. Tests: the view shows both versions (CODE).
  5. **The release build:** a signing config read from a properties file outside git (with none, the release build is unsigned and says so); R8 with shrinking, and keep rules for libGDX; `assembleRelease` and `bundleRelease`; `aapt2 dump permissions`; the R8 build plays the slice, is killed and resumes, on the emulator.
  6. **Play Console, with the owner** (a step-by-step checklist): the privacy URL; Data safety "No data collected or shared"; ads "No"; the advertising ID "No"; the content rating, after reading its gambling definitions (Q16); target audience 18+; app access; then the internal testing track, Play App Signing, the bundle uploaded, the owner as tester, and the build installed on the owner's phone from Play.
  7. **The proof:** every DONE WHEN check.
- **Item 1 done (2026-12-07): the docs.** TRD §5.3 (a Terms row), §5.4 (`…/terms/`, `…/terms/v1/`) and §6.1 (the terms URL permanent); LLD (the router's three classes and what each owns; `LaunchRouter` with Phase 22); APP-FLOW row 9 (v1's Settings from Pause, back to the paused haggle); DESIGN §2.5 (the subset's icons, `arrow_back` added); PRD CR15 (the developer's name) and its change log. **The data table is unchanged:** Settings shows two versions and opens two pages, and collects nothing.
- **Item 2 done (2026-12-07): the pages,** waiting for the owner's read before they're published.
  - `site/bazaar-boss/privacy/v1/` and `privacy/` (identical), the privacy policy v1, effective 7 December 2026: each section traces to a row of PRD §8.5 and a point of CR15 (who: Rameshkumar Kannan, the contact email; no personal data, ads, analytics or accounts; saves on the phone; Android's backup to the player's own Drive; shares only where sent; emails kept 12 months; crash reports are Google's own; testers' list; the waitlist; not for children; requests within 7 days; changes and the version addresses).
  - `site/bazaar-boss/terms/v1/` and `terms/` (identical), the short terms v1: game money has no value and can't be traded; no prizes; for 18 and over; no warranty; the privacy link; Indian law; changes; the contact.
  - Styled like the waitlist page, from the palette and DESIGN's scales: no cookies, trackers, scripts or outside loads, and long addresses wrap. Checked against DESIGN §7: no em dash, "!", "Please", "Oops" or "Successfully"; curly apostrophes.
  - Rendered at a true 360 px (headless Chrome and Edge lay pages out wider than 360, so each page was framed at 360 px): `shots/p07-privacy-360-local.png`, `shots/p07-terms-360-local.png`.
- **Item 3 done (2026-12-07): the router.**
  - `core.app.ScreenRouter`: a stack of screens on their own layer; only the top one is on it, and a screen that comes back to the top re-renders (`Screen.shown`). `root` keeps the new root's own card; `push` and `pop` clear the cards.
  - `core.app.ModalQueue`: the app's one card layer, above every screen, replacing `HaggleScreen`'s own: one card at a time, a screen's own card replacing the one up, an offered card waiting its turn.
  - `core.app.BackDispatcher`: APP-FLOW §1.7's table in one place: a card up takes its own safe choice; otherwise the haggle pauses (never a walk-away, and not while a step is saving), Settings goes one level up, the newer-save block leaves the app. `HaggleFlow.back()` became `backFromHaggle()`, the haggle's own row.
  - `HaggleScreen` and `NewerSaveScreen` are routed screens; `BazaarBossGame` builds the stage as the screens' layer under the cards' layer, and a whole-screen devtools overlay hides both.
  - Tests: `BackDispatcherTest` (6: each row, a card first, the stack), and `HaggleFlowTest`'s back tests split into the haggle's row, waiting while saving, and a result's Continue. `./gradlew check`: 491 tests, 0 failures.
  - On the emulator (Medium_Phone_API_36.1): back paused the haggle, back on Pause resumed it, back on the deal card brought the next customer; the crash buffer stayed empty.
- **Item 4 done (2026-12-07): Settings, from Pause.**
  - The Pause card gains a text button, Settings, before Resume. `core.settings.SettingsScreen` is a routed screen: the back arrow and the title, then DESIGN's list rows (`core.ui.ListRow`, component 11: a `label` over a `caption`, 72 dp, a divider inset 16, a tonal fill while pressed). The middle scrolls, never sideways. `SettingsRows` holds what it lists, with no GL: Privacy policy and Terms ("Opens in your browser"), App version ("0.0.1 (1)": versionName and versionCode) and Save version (`Game.saveFormat()`, since core can't reach `logic.persist.SaveFormat`).
  - `PlatformServices.openUrl(url, noBrowser)`: Android starts `ACTION_VIEW` and catches `ActivityNotFoundException` (TRD §5.3, so no `<queries>` block); the desktop uses `Gdx.net.openURI`. With no browser, a card shows the address to type in elsewhere; Close and back close it. `AppVersions` now carries the versionName.
  - The icon `arrow_back` (U+E5C4) was added to the subset with the owner's yes: downloaded from Google Fonts' own API (`fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@24,400,0,0&icon_names=add,arrow_back,currency_rupee_circle,error,info,pause,remove`, then the `fonts.gstatic.com` file it names), 3,980 bytes, the old six glyphs plus the arrow. Pinned in `SHA256SUMS` as `ec891b94…`; `bakeFonts` bakes 7 icons.
  - 9 lines in `strings.csv` (117 in all; the validator: 0 errors). Rebuilding the UI (a voice switch) puts Settings back if it was open.
  - Tests: `SettingsRowsTest` (the view shows both versions, the CODE test; the pages open their permanent addresses). `./gradlew check`: 493 tests, 0 failures; Lint shows only `MissingApplicationIcon`.
  - On the emulator: Pause → Settings (`shots/p07-pause-with-settings.png`, `p07-settings.png`); Privacy policy handed off to Chrome (`p07-privacy-hands-to-chrome.png`: Chrome's own first-run screen, whose terms weren't accepted; the live page waits for publishing); with Chrome disabled, the no-browser card showed the address and back closed it (`p07-no-browser.png`; Chrome was re-enabled); back from Settings returned to the paused haggle with its Pause card (`p07-back-to-paused-haggle.png`); XL text (font scale 1.4) at 316 dp wide fits with nothing clipped (`p07-settings-xl-316dp.png`). The crash buffer stayed empty. The emulator itself crashed after that last capture (a `gfxstream` segfault on the host, while the display density was put back), not the app.
- **Item 5 built (2026-12-09): the release build; signing waits for the owner's properties file.**
  - `android/build.gradle`: a signing config read from `keys\bazaarboss-upload.properties` in the home folder (TRD §1.3, Ship, has the fields), never printed. With no file the release is unsigned and `checkUploadKey` says so; a file missing a field, naming an absent keystore, or saved as `.properties.txt` stops the release build with its reason (each tried with a dummy file in the scratchpad). R8 on, with resource shrinking; `android/proguard-rules.pro` keeps scene2d and libGDX's no-argument constructors (scene2d's actions are made by reflection). `.gitignore` also ignores `bazaarboss-upload.properties*`.
  - `./gradlew check :android:assembleRelease :android:bundleRelease`: `BUILD SUCCESSFUL`, with `Release: UNSIGNED…` until the file exists. The R8 APK is 1.69 MB, the bundle 1.63 MB. `aapt2 dump permissions` on the release APK: only `…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. `zipalign -c -P 16 -v 4`: all four `libgdx.so` OK (ST-4).
  - On the emulator, the R8 APK (signed for the test only with the SDK's debug key, in the scratchpad): it opened on the walk-in seller (`shots/p07-r8-first-open.png`), took an offer and countered (`p07-r8-after-offer.png`), was killed mid-haggle and came back at the same counter (`p07-r8-resumed-after-kill.png`), made the deal with its card (`p07-r8-deal-card.png`), brought the bohni buyer, paused, opened Settings (`p07-r8-pause.png`, `p07-r8-settings.png`), and after a second kill resumed with the deal's cash (`p07-r8-resumed-after-deal.png`). No game line in the crash buffer, and no reflection error in logcat. Uninstalled afterwards.
  - **Left for item 5:** the owner writes the properties file; then the signed `bundleRelease`, and DONE WHEN 3 again on the upload-signed APK.
- **Item 5 done (2026-12-09): signed with the upload key.**
  - The owner found the key's password in their password manager, tested it with `keys\check-upload-key.bat` (made for this, beside the key, outside git: it asks the key to sign a throwaway request, because `keytool -list` takes a blank password on a PKCS12 keystore; TRD §1.3), and wrote `keys\bazaarboss-upload.properties`. The agent never opened it.
  - `./gradlew check :android:assembleRelease :android:bundleRelease`: `Release: signed with the upload key named in …`, `BUILD SUCCESSFUL`. The APK (`apksigner verify --print-certs`) and the bundle (`keytool -printcert -jarfile`) both carry the upload certificate, SHA-256 `3a44b429…bcea77380`. `aapt2 dump permissions` on the signed APK: only AndroidX's.
  - On the emulator, the upload-signed APK: an offer and a counter, then Home and `am kill` at the counter, and the relaunch came back to the same counter, history and patience (`shots/p07-signed-before-kill.png`, `p07-signed-after-kill.png`). No game line in the crash buffer, no reflection error in logcat. The emulator's own System UI stalled once just after its boot; the game paused behind that dialog, as it should. Uninstalled afterwards.
- **The pages published (2026-12-09),** after the owner's "pages ok".
  - The effective date became **9 December 2026**, the day they went live, as the agent recommended; the owner didn't ask to keep 7 December.
  - Commit `dcf46d0` in `rameshkumark24.github.io` adds only `bazaar-boss/privacy/`, `privacy/v1/`, `terms/` and `terms/v1/`. The waitlist page is untouched, so K4 still waits for its next publish.
  - All four addresses return 200 `text/html` and match the repo byte for byte (line endings normalised). Rendered live at 360 px: `shots/p07-privacy-360-live.png`, `p07-terms-360-live.png`.
- **Q16, the Data safety half, read (2026-12-09):** Google's Data safety guidance defines collecting as "transmitting data from your app off a user's device" and says nothing about Android vitals. The game has no internet permission, so it transmits nothing: "No data collected or shared" stands. PRD §8.5 records it once the owner submits the form.
- **Q16, the rating's gambling half, read (2026-12-10, from the owner's screenshot):** the questionnaire asks "Does the game contain gambling, simulations of casino gambling/bingo or gambling themes?" Answered **No**. This build has only the haggle: there is no stake, no prize, no casino game and no bingo, and the validator blocks gambling words in all three voices (PRD CR2). "Bohni … for luck" is the custom of the day's first sale. The auction (Phase 17) isn't built yet, so Phase 30 asks this question again (Q16). The content checked for Language, Controlled Substance and Crude Humour: no swearing, no drugs, alcohol or tobacco, no crude jokes, so all three are No.
- **DONE WHEN so far:** 1 PASS (signed); 2 PASS; 3 PASS (upload-signed APK); 4 the four rows, the hand-off and the no-browser card PASS, "opens the live page" waits for the owner's phone (the emulator's Chrome wants its own terms accepted first); 5 PASS; 6 and 7 wait for item 6.
- **Item 6, the owner's part (2026-12-10):** the dashboard's App content list is all ticked: privacy policy, sign-in details (App access "No", nothing restricted), ads, content rating, target audience, Data safety, and the Government apps, Financial features and Health declarations. The store contact details are saved. The bundle is uploaded to internal testing, and "Send changes for review" is enabled, so the release waits for Google's review. "Set up your Store Listing" is still open, and the internal track doesn't need it.
- **Scope change, the owner's call (2026-12-10):** "Send app for review" stays disabled until the store listing is complete, even for the internal track, so an interim listing is added to Phase 7: the short and full descriptions, a 512 px icon, a 1024 × 500 feature graphic and two release-build screenshots. All of them come from `docs/design/store_interim.py`, and the text is in `shots/store-interim/listing.txt` (not in git). Phase 30 replaces all of it.
- **Sent for review (2026-12-10):** the owner filled in the interim store listing and sent the app for review. Before that, a closed-testing draft release, started by mistake, was discarded. Play didn't show the review's result. The branch merged into `main` as PR #12.
- **Decided by the owner (2026-12-10):** "all playstore work can be done after build the entire app; that will be correct way". So the checks that need Play, or the build installed from Play, move to Phase 30's DONE WHEN 8. The rest of Phase 7 is proven, and the phase is DONE.
- **DONE WHEN, at the close:**
  1. PASS: the signed `check :android:assembleRelease :android:bundleRelease` (item 5).
  2. PASS: `aapt2 dump permissions` lists only AndroidX's own, on the unsigned APK and on the signed one (item 5).
  3. PASS: the upload-signed APK was killed mid-haggle and resumed (`shots/p07-signed-before-kill.png`, `p07-signed-after-kill.png`).
  4. PASS for Settings' rows, both versions, the hand-off to the browser and the no-browser card (item 4). **MOVED to Phase 30:** "opens the live page", on the phone.
  5. PASS: the four pages live, byte-identical, with 360-px screenshots.
  6. **MOVED to Phase 30:** a screenshot of each form. The owner submitted them all, and the dashboard's App content list is all ticked (the owner's screenshot, 2026-12-10).
  7. **MOVED to Phase 30:** the build installed on the owner's phone from Play.
- **Left:** nothing. Item 7's proof is the list above.

## Phase 8 — The words: the content pipeline and three voices

STATUS: DONE

GOAL: Every line the game shows comes from `content/strings.csv`, checked by the validator. Switching the voice in the dev menu turns the haggle's next line into Tanglish or Hinglish.

BUILD:
- **The content sources:** `content/strings.csv` (`id | en | tanglish | hinglish | max_len | note`), `items.json`, `customers.json`, `market.json`, `tuning.json`, `banned/*.txt`.
- **`tools:validateContent`**, which fails on:
  - IDs: malformed, duplicated, or failing to resolve
  - placeholders that differ between voices
  - `max_len`, checked against the longest possible fill (CL-2)
  - banned words, matched as whole words, with a reviewed allowlist (CL-4)
  - a line about a customer without both gender variants (CL-1)
  - encoding: UTF-8 only; a byte-order mark stripped; invisible characters named by code point, line and voice (IN-2)
  - any character missing from the baked font
- **`tools:buildContent`**, writing `assets/content/pack.json` and `assets/strings/{en,tanglish,hinglish}.json`.
- **`persist.ContentPackReader`**: one parser, used by both the game and the validator.
- **`core.text.Strings`**: the chosen voice plus English; in debug builds, English fills a missing line.
- **The text test screen** in `devtools`, listing every line in all three voices.
- **Voice switching** in the dev menu.
- The slice's lines move into the CSV, with sample Tanglish and Hinglish for the haggle.

OUT OF SCOPE: Writing the full dialogue (Phases 26–27); the voice picker (Phase 22); the `ids-ever-shipped` baseline (Phase 30).

EDGE CASES: IN-2, CL-1, CL-2, CL-4, DV-1 (the font check covers formatted numbers), BR-4 (the guard is built now; its baseline comes at release).

TESTS: CODE: a failing fixture and a passing fixture for each validator rule. INTEGRATION: CSV → pack → loaded by the game; a release build fails on a missing line. USER: the text test screen in 3 voices, at M and XL.

READS: TRD §4.4, §4.11, §12; PRD F13, DR24, CR2, CR4; DESIGN §7; LLD §5 (validation), §6 row 11; EDGE-CASES IN-2, CL-1, CL-2, CL-4.

DONE WHEN:
1. CODE — `./gradlew check` passes; each validator rule has a fixture that fails and one that passes → the output, listing them.
2. INTEGRATION — editing a line in `strings.csv` and rebuilding changes it on the emulator. A release build with a missing Hinglish line fails to build → the build output and a screenshot.
3. USER — the text test screen shows the haggle's lines in English, Tanglish and Hinglish, at M and at XL on 316 dp → screenshots; all 16 checklist answers yes.
4. PRODUCT — F13 AC1: the validator stops a build with a missing line, a broken placeholder, an over-length line or a banned word → the test output.

ASK FIRST IF: The CSV needs columns beyond TRD §4.4's (for example, the gender variants: a new column or paired IDs; the owner chooses).

DEPENDS ON: Phase 6.

PLAN MODE: No.

PROGRESS:
- **Started and finished 2026-12-01,** on top of `phase-6-vertical-slice`, in one session. **The owner chose paired IDs** for the gender variants (ASK FIRST IF), on 2026-12-01.
- **Built:**
  - **The sources:** `content/strings.csv` (69 rows: every line the slice shows), `items.json`, `customers.json` (the seller now has a gender), `market.json`, `tuning.json`, and `banned/never.txt`, `not-in-menus.txt`, `allowed.txt`. The hand-written `SlicePack` is gone: the tests read `content/` through the one parser (`logic.testing.Packs`, `core.testing.Content`).
  - **`tools.content`:** the CSV reader (RFC 4180, UTF-8 only), the validator and the builder. `ContentTool validate` is `tools:validateContent`, in `check` and before every release build. `ContentTool build` is `tools:buildContent`, before every debug build, the desktop window and `core`'s tests.
  - **`persist.ContentPackReader`:** `fromSources`, `assemble`, `read` and `readStrings` for the validator and the tests; `readBuilt` and `readBuiltStrings` for the game, where a built file that doesn't read is a bug.
  - **`core.text.Strings`** loads English and the chosen voice from `assets/strings`; a line the voice lacks is the English one.
  - **Genders:** a view resolves a line about the customer to the customer's row (`HaggleView.aboutCustomer`), and a result carries the row itself (`WalkedAway`, `DealResult`). "He asks", "He asked" and the pause card's line are pairs too.
  - **devtools:** the dev menu (a long press on the cash; debug builds and the desktop window), with voice switching and the text test screen. `core.app.DevTools` and `DevContext` are the hook; the release build's `DevToolsHook` plugs in nothing.
  - The rules are TRD TD-39.
- **Decided on the way, within the docs:**
  - **Families** (TD-39): `ui`, `item` and `customer` are English in every voice (F13), so their other cells stay empty. `mood`, `reason`, `lesson` and `verdict` are about the customer, so they're pairs.
  - **"Spoken" in the note** marks what a character says. The CSV has no other place for it, and its six columns are fixed.
  - **The DR7 test pins `WalkedAway` to one method,** so the lesson's row is resolved when the result is made, not by a new method. `GameTest`'s two lesson checks now expect the seller's row, `lesson_you_walked.m`.
  - **`core` declares `logic` as Gradle `api`:** devtools needs `Voice` and the formats, and LLD §2.3's guard row already covers `devtools`.
  - **The text test** names each voice in sentence case (DESIGN §1: no caps labels) and has a Roboto title, since `display` is for speech (DESIGN §2.2).
- **DONE WHEN 1 — CODE, passes.** `./gradlew check --offline --rerun-tasks`: `BUILD SUCCESSFUL in 34s`. logic 140 tests, core 57, tools 137 (81 of them the content fixtures), 0 failures. Lint: only the expected `MissingApplicationIcon`. Each rule's failing and passing fixtures, by test class:
  - `EncodingRulesTest` (IN-2): Windows-1252 file / the same in UTF-8; a ₹ lost as `?` / a question; a byte-order mark in front (dropped) / one inside a line; a zero-width space / plain spaces; a no-break space; a quoted comma / an unquoted one; a doubled quote; an unclosed quote; a straight apostrophe (made curly) / a straight double quote; a wrong header; blank rows and CRLF
  - `IdRulesTest`: malformed / well-formed IDs; a duplicate; an unknown family; a line the pack names but the CSV lacks; a pack line about a customer without its pair; a `LineId` the CSV lacks / every line resolved; a shipped ID gone / all still here (BR-4); pack JSON the game can't read / can read
  - `VoiceAndGenderRulesTest` (F13 AC1, CL-1): a missing Hinglish line fails a release / is a warning in debug / all three voices; empty English; the game's own words in another voice / English only; one variant; a line about the customer written once / as a pair; "he" without a pair / with one; the man's row saying "she"; a pair with different placeholders; a line written once and as a pair
  - `PlaceholderAndWordRulesTest` (F13 AC1, CL-2, CL-4): broken placeholders in each voice / whole ones; `{prize}`; placeholders differing between voices; a line that fits as written but not filled in; `{item}` at the longest item name; `max_len` not a number / within it; "jackpot" / "betel box and a better lamp"; "satta" in dialogue / "sattai"; "loot box"; "hurry" and "oops" in the game's words / in a character's; the allowed deal-card line / "real money" outside it
  - `TextRulesTest`: Devanagari and an emoji / the typography the font has; a font without − (DV-1) / the baked font; `!` outside dialogue / in it; an em dash; an en dash outside a range / in one; a hyphen range; three dots / the ellipsis; a hyphen as minus / the true minus and "Walk-in"; "OK" and "Learn more" alone / "Close the card"; spaces around or doubled
  - `ContentBuildTest` (INTEGRATION): the repository's content passes the release rules with no warning; what the builder writes reads back through the game's parser as the CSV and the JSON say; content with an error is never built
- **DONE WHEN 2 — INTEGRATION, passes.**
  - **An edited line reaches the phone:** "Pure brass" was changed to "Solid brass" in `strings.csv`, then `installDebug`: `shots/p08-edited-line-xl.png` shows "Solid brass, sir. ₹865 only." The line is back as it was.
  - **A missing Hinglish line stops a release:** with `reason_opening.m`'s Hinglish cell empty, `./gradlew :android:assembleRelease --offline` failed. Its output: `> Task :tools:validateContent FAILED`, `error: strings.csv line 12, reason_opening.m (hinglish): is missing. A character’s line needs all three voices (F13 AC1). A release build stops here.`, `BUILD FAILED in 5s`.
  - **The same content builds for debug** with `warning: … This debug build shows the English.` In Hinglish the haggle shows that one line in English (`shots/p08-missing-hinglish-fallback-xl.png`), and the text test says "Missing: the game shows the English." (`shots/p08-text-test-missing-{m,xl}.png`).
- **DONE WHEN 3 — USER, passes.** The text test at M (`shots/p08-text-test-m-1…8.png`) and at XL on 316 dp (`wm density 546`, `font_scale 1.3`: `shots/p08-text-test-xl-1…18.png`), every line in its three voices with the placeholders at their longest. The voice switch on the haggle: `shots/p08-haggle-{en,tanglish,tanglish-counter,hinglish}.png`, and the dev menu: `shots/p08-dev-menu.png`. DESIGN §10, all 16 yes:
  1. Gaps 4, 12 and 16. 2. Sizes 13, 15 and 20, times the step. 3. No marigold; Close is secondary. 4. All text left-aligned. 5. No mood or profit is shown, only listed words. 6. ₹99,99,999, Indian grouping, Roboto's tabular digits. 7. No Rozha One on the screen. 8. 16 dp clear of the status and navigation bars. 9. Close is 48 dp, the only target. 10. Corners 8. 11. No shadow, no border. 12. At XL on 316 dp nothing is clipped or overlaps, over 18 pages. 13. The screen's own words are clean; the `!` lines are a character's. 14. None of §1's patterns: the voice names are sentence case. 15. A dev screen, not a game screen; the ink surface, the cream text and the ₹ figures are this game's. 16. The zoom test is clean on the title at XL and the captions at XL and M (`shots/p08-text-test-*-zoom-*.png`).
- **DONE WHEN 4 — PRODUCT, passes.** F13 AC1, the four failures, from DONE WHEN 1's fixtures: a missing line (`aMissingHinglishLineFailsARelease`), a broken placeholder (`aBrokenPlaceholderFails`), an over-length line (`aLineThatFitsAsWrittenButNotFilledInFails`), a banned word (`aBannedWordFails`, `aBannedWordInHinglishFailsEvenInDialogue`).
- **Closed 2026-12-01, with the owner's decisions, all as recommended:**
  - the seller calls every player "boss", not "sir", in all three voices (DR24). The screenshots above were taken before this change; `shots/p08-boss.png` shows it.
  - the sample Tanglish and Hinglish lines get CR4's human read, and the Hinglish ones Q2's native read, before the closed test
  - the Hinglish reader also reviews the Hinglish words in `content/banned/never.txt` (PRD Q2)
  - the `max_len` budgets stay
  - Q8: bohni in v1, as one engine rule and a few lines (now in PRD F2); throw-ins after G1. Phase 9 can start.
- **Committed** on branch `phase-8-content-pipeline`, cut from `phase-6-vertical-slice`.

## Phase 8a — Refactor: doc check 2's code-health findings

STATUS: DONE

GOAL: Fix the five code-health problems doc check 2 found (2026-12-01), before Phase 9 builds on them. Nothing the player sees changes.

BUILD:
- **One home for the longest fills.** `tools.content.Placeholders` and `devtools.DevText` each hold the longest value of every placeholder (₹99,99,999, 9999, −100, the longest item name), and each fills lines with them, though TRD TD-39 promises that the text test fills "the same way" as the validator. Move both into one class in `logic.content`, which `tools` and `devtools` can both reach, and name it in LLD §2.3's row 4.
- **The emotional seller's numbers into content.** `EmotionalSeller` writes its mood-word thresholds (40, 10, −15, −45) and the concession's 10–90% bounds in code, while the rest of the slice's model is in `content/customers.json` (LLD §2.4: tunable numbers live in content). Move them into the personality's params, so Phase 9's five personalities and G1's tuning change content, not code.
- **Guard what the manifest already holds.** `ManifestGuard` checks the permission and exports allowlists only (TRD §4.11). Add the checks whose subjects exist now: the launcher's `singleTask` (LC-1), `enableOnBackInvokedCallback="true"` (TD-35), `appCategory="game"` (the portrait lock, TRD §11) and a release build that isn't debuggable. The backup attributes and the FileProvider stay with Phase 25.
- **Release builds log nothing** (TRD §10): set libGDX's log level to none in release builds. Today `BazaarBossGame`'s one error line, a failed move to `broken/`, would reach logcat.
- **Two comments** in `logic.day` (`DayPhase`, `DayState`) give the day loop as Phase 10, LLD's slice number; it's Phase 14.

OUT OF SCOPE: Anything the player sees; new features; the backup rules (Phase 25).

EDGE CASES: LC-1 (the guard keeps `singleTask`), BR-1.

TESTS: CODE: the existing suite, unchanged and green; a failing and a passing fixture for each new manifest check; one test that the validator and the text test fill a line identically.

READS: LLD §2.3, §2.4, §4.4, §9; TRD §4.11, §10, TD-39.

DONE WHEN:
1. CODE — `./gradlew check` passes, naming the new manifest fixtures and the shared fill's test → the output.
2. CODE — each new manifest check, tried and refused: `singleTask` taken out, the back callback taken out, `appCategory` taken out, a debuggable release → each failure's message, then the plant reverted.
3. CODE — no tunable number of the emotional seller is left in `logic`'s code, and no existing test changes its expectation → the diff of `EmotionalSeller` and `customers.json`, and the test output.

ASK FIRST IF: Moving a number would change a test's expected result: that's a behaviour change, not a refactor.

DEPENDS ON: Phase 8.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-06** on branch `phase-8a-refactor`, cut from `main` at `91f0833` (Phases 6 and 8 and doc check 2 merged).
- **The plan, one commit per item:**
  1. **`logic.content.LongestFills`:** the longest value of each placeholder, and `of(tables…)`, which finds the longest item name in a voice's tables and fills a line. The validator builds the same tables from the CSV's rows that the builder writes, and the text test reads the built ones, so both call it identically. `Placeholders.LONGEST` and `DevText`'s copy go. LLD §2.3's row 4 and the guard's `DependencyRules` name it. Test: for every line in every voice, the validator's fill and the text test's fill (from the built files, read back) are equal.
  2. **The emotional seller's numbers:** `pleasedFromMood` 40, `hopefulFromMood` 10, `firmFromMood` −15, `annoyedFromMood` −45, `concedeMinBp` 1,000 and `concedeMaxBp` 9,000 join its params in `customers.json`. `EmotionalSeller.problems` checks them: present, in range, the mood steps falling, and min ≤ max. The existing tests keep their expectations; `theContentCheckCoversEveryNumberTheShippedPersonalityHas` covers the six new numbers by itself.
  3. **`ManifestGuard`:** the launcher's `launchMode="singleTask"`, `enableOnBackInvokedCallback="true"`, `appCategory="game"`, and no `android:debuggable="true"` in a release variant (`android/build.gradle` passes the build type). A failing and a passing fixture each.
  4. **Release builds log nothing:** `AndroidLauncher` sets libGDX's log level to none before `initialize()` unless the app is debuggable, which the guard now refuses for a release build.
  5. **`DayPhase` and `DayState`:** the day loop is Phase 14.
- **Done:**
  - **Item 1 (2026-12-06):** `logic.content.LongestFills` holds the fills; `Placeholders.LONGEST`, `Placeholders.fill`, `ContentValidator.longestItem` and `DevText`'s copy are gone. The validator makes its fills from `StringTable.table`, the per-voice tables `ContentBuilder` now writes from, and the text test from the built files. LLD §2.3's row 4, the guard's `DependencyRules` and TD-39 name it. Tests: `ContentBuildTest.theValidatorAndTheTextTestFillEveryLineAlike` and `LongestFillsTest`.
  - **Item 2 (2026-12-06):** the six numbers are the personality's params in `content/customers.json`; `EmotionalSeller` reads them and checks them (present, in range, the mood steps falling, the least share no more than the most). No existing test changed its expectation, so ASK FIRST IF didn't arise. New fixtures in `CustomerRulesTest`: falling and rising mood steps, and a concession's least share above its most and equal to it. The literals left in `EmotionalSeller` are rules, not tuning: the ranges the rules play (a mood −100 to 100, a share 0 to 10,000, a move ±200, an insult costing at least one patience), the "no offer yet" sign, and DR12's one patience a round.
  - **Item 3 (2026-12-06):** `ManifestGuard.settingProblems` checks the launcher's `singleTask`, `enableOnBackInvokedCallback="true"`, `appCategory="game"` and, when the build type is `release`, no `android:debuggable="true"`. `android/build.gradle` passes the build type. It sits beside the allowlists, so `ManifestGuardTest` is unchanged; `ManifestSettingsTest` has a failing and a passing manifest for each check. Both real manifests pass.
  - **Item 4 (2026-12-06):** `AndroidLauncher` sets libGDX's log level to none before `initialize()` when the app isn't debuggable, and item 3's guard keeps every release build that way. Checked on the emulator in the proof.
  - **Item 5 (2026-12-06):** `DayPhase` and `DayState` say Phase 14.
- **Left:** nothing. The branch waits for its review and merge.
- **DONE WHEN 1 — PASS.** `./gradlew check --offline --rerun-tasks`: `BUILD SUCCESSFUL in 38s`; logic 146 tests, core 63, tools 154, 0 failing; lint only the expected `MissingApplicationIcon`; both manifest checks print "…and the launcher, back and category settings hold". The new tests, all `PASSED`: `ManifestSettingsTest` (`todaysDebugAndReleaseShapesPass`, `aLauncherThatIsntSingleTaskIsRefused`, `aManifestWithoutTheLauncherIsRefused`, `anApplicationWithoutTheBackCallbackIsRefused`, `anApplicationThatIsntAGameIsRefused`, `aDebuggableReleaseIsRefused_aDebuggableDebugBuildIsnt`), the shared fill's `ContentBuildTest.theValidatorAndTheTextTestFillEveryLineAlike` with `LongestFillsTest`'s three, and `CustomerRulesTest`'s four for the new numbers.
- **DONE WHEN 2 — PASS.** Each planted, refused, and reverted (`git status` clean after each):
  - `singleTask` taken out: `ManifestGuard, debug: launches the launcher without launchMode="singleTask", so a second copy of the game could write the save beside the first (LC-1; TRD TD-28, §4.11)`
  - the back callback taken out: `ManifestGuard, debug: lacks enableOnBackInvokedCallback="true" on <application>, so back on Android 13+ wouldn't reach the launcher's callback (TD-35; TRD §4.11)`
  - `appCategory` taken out: `ManifestGuard, release: lacks appCategory="game" on <application>, so Android 16 would drop the portrait lock on large screens (TRD §11, §4.11)`
  - `debuggable = true` on the release build type: `ManifestGuard, release: is a release build marked debuggable, so anyone could attach to it and read its files (TRD §4.11)`
  - each with `> Task :android:check…MergedManifest FAILED` and `BUILD FAILED`
- **DONE WHEN 3 — PASS.** `git diff main` on `EmotionalSeller` replaces `1_000`, `9_000`, `40`, `10`, `-15` and `-45` with the fields read from `customers.json`, which gains the six params with those values. What's left in the class is rules, not tuning (item 2). In the existing tests, only two lines changed, both inputs: the fixture personality's six new numbers, and the guard's port list naming `LongestFills`. `theMoodWordFollowsTheMood` (40/39, 10/9, −15/−16, −45/−46) and every other test pass unchanged.
- **On the emulator (Android 16, not a real phone):** the haggle is pixel-identical to Phase 8's below the status bar (`shots/p8a-haggle.png` against `shots/p08-boss.png`), and so is the text test's first page (`shots/p8a-text-test-m.png`). An insult lands on the content's Firm step at mood −15. A build planted with `debuggable = false` wrote none of libGDX's log lines (0, against AndroidGraphics' and AndroidInput's in the debug build), apart from K9's two.

## Phase 9 — The full haggle: five personalities, both directions

STATUS: DONE

GOAL: Haggle with all five personalities, buying from sellers and selling to customers:
- "Last price?", walking away and the call-back
- a lesson after a walk-away, and a verdict after a deal
- customers one after another

The simulator shows that no habit wins.

BUILD:
- **`haggle.Personalities`**: five, each punishing one habit (F3).
- **`HaggleRules`**:
  - DR8, DR10, DR12
  - DR13: one "Last price?", always on the customer's side of the line (HE-10)
  - DR14: one call-back
  - lessons (F2 AC8)
- **`QuickButtons`** in both directions: +10% and +25% when selling (HE-1).
- **Your price only comes down when selling** (PRD F2, decided 2026-12-02): the mirror of buying's "offers only rise", in `HaggleRules`, the view's range and the quick buttons.
- **Bohni** (PRD F2; Q8, decided 2026-12-01): one engine rule and a few lines. `bohniDone` joins save format v1 in place, and `saves/v1.json` is made again (the save-format rule above; TRD §4.5).
- **`BadFaith`** says when bad faith happened (DR22). **`player.Reputation`** applies the change from the next customer (DR23).
- **A customer chain:** after each result, the next customer comes, with cash and stock carried over. It's a minimal queue in `game`; the real stall is Phase 14.
- **Personality lines** in English, through the pipeline.
- **The `sim` module:** 7 bots (lowballer, creeper, splitter, impatient, honest, walker, last-price-first; HE-3), and a `BotTournament` report.

OUT OF SCOPE: Faces (Phase 11); Inspect (Phase 15); the stall (Phase 14); final tuning (Phase 29); the full dialogue (Phase 26).

EDGE CASES: HE-1 (selling), HE-3, HE-10, DC-1 (quick buttons at small prices), LC-3 (the walk-away Lesson is an owed result).

TESTS:
- **CODE:**
  - DR6–DR14 and F2's criteria, as unit tests
  - bohni: once a day, on the first sale only (F2)
  - offers only move toward the deal, in both directions (F2)
  - properties over 1,000 seeds × 5 personalities: HE-10, and DR2 (cash never below ₹0)
  - a golden replay
- **INTEGRATION:** the replay through `Game` and real files.
- **USER:** the haggle with each personality, including the call-back, "Last price?" and a lesson.

READS: PRD F2, F3, F8, DR6–DR14, DR22, DR23; TRD §4.3, §5.2; LLD §2.4, §7.1; EDGE-CASES HE-1, HE-3, HE-10.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, listing the DR6–DR14 tests and the property tests.
2. CODE — `./gradlew sim:run`: each of the 7 bots loses against at least one personality → the report, committed.
3. USER — a call-back; "Last price?" used, with its chip greyed out; a lesson after a walk-away; selling with +10% and +25% → screenshots; all 16 answers yes.
4. PRODUCT — F2 AC6–AC10 (both directions); F3 AC1 (the simulator); F8 AC1, AC2, AC5 → each checked on the emulator or in the simulator, noted in PROGRESS.

ASK FIRST IF: The tournament shows a habit that wins and tuning can't fix within the phase: that's a design change to a DR.

DEPENDS ON: Phases 6, 8 and 8a.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-06** on branch `phase-9-full-haggle`, cut from `main` at `a141079` (Phase 8a merged, PR #9). Four questions went to the owner before code: the con artist and F2 AC9, the collector, bohni, and the lines' voices.
- **Decided by the owner (2026-12-06), all as recommended:**
  1. **The con artist, until Phase 15:** a walk-in seller who opens high and comes down fast, but never sells below about the item's worth, so a quick deal that looks like a bargain still overpays: it punishes accepting without knowing what the item is worth. Phase 15 gives their items fakes with giveaway clues. **F2 AC9 is checked in this phase by a unit test per personality and the simulator's report,** and again in the haggle lab in Phase 11 (PRD F3).
  2. **The collector buys and sells,** and loves categories. Content gains categories now, as TRD §4.4 describes them: one, `brass`, until Phase 15's 40 items. Buying from a collector, an insulting lowball on a loved item costs reputation (DR22), shown on the deal result or the Lesson. Selling to one, they pay more for what they love (PRD F3).
  3. **Bohni is the stall's own first sale of the day.** Until it happens, a buyer arrives asking a little off "for luck": their walk-away price is that much lower, fixed when they arrive (DR6). After the first sale, no more that day (PRD F2).
  4. **The new lines are written in all three voices,** as Phase 8's samples were, and marked for CR4's human read and Q2's native Hinglish read before the closed test. `check` keeps the release rules (TRD TD-39).
- **The plan, one commit per item:**
  1. **Content:** categories, and each item's category; a customer type's `buys`, favourite categories and selling verdict; tuning's reputation and bohni numbers. The validator asks the rules whether each customer type's personality plays its directions. Five customer types, one per personality, men and women.
  2. **The haggle both ways:** `haggle.Side` holds every price rule's mirror (which way is better for the player, which side of the line is the customer's, which way to round). The five personalities, each its own class over a shared base. Buyers' visits, for an item the player owns. `QuickButtons` +10% and +25%. Your price only comes down: a higher one is `Rejected.TOO_HIGH`, and `offerMax` starts at your last price. DR6–DR10 and DR12 tested both ways, and each personality's reaction to its habit (F2 AC9).
  3. **"Last price?" (DR13) and the call-back (DR14),** each on the customer's side of the line after rounding (HE-10). The call-back's chance falls with the patience used, and the rushed buyer never calls back (HE-3).
  4. **Stock, bohni, bad faith, reputation and the chain:** `stock.OwnedItem` and `stock.Godown` (the save's godown, each item reserved while a buyer haggles for it); `Wallet.receiveForSale`; `haggle.BadFaith`; `player.Reputation`, read when a customer arrives (DR23); the bohni rule; the customer chain in `game`, with cash and stock carried over. Save format v1 changes in place (`bohniDone`, the godown, a deal's reputation reason, a Lesson's reputation change), and `saves/v1.json` is made again. The invariants follow.
  5. **The screen:** selling (the tag says what they offer, +10% and +25%, the slider coming down), the "Last price?" chip, greyed once used, the call-back, and the reputation line on the deal result and the Lesson. The deal result after a sale says what it sold for and the profit: on the emulator after item 4 it still says "you paid ₹330".
  6. **`sim`:** 7 bots, `BotTournament`, the report committed, and DR11's gate as a test in `check`.
  7. **The golden replay** (CODE) and **the replay through `Game` and real files** (INTEGRATION); the properties over 1,000 seeds × 5 personalities (HE-10, DR2, HE-2).
  8. **The proof:** every DONE WHEN check, and the emulator.
  Each item brings its own lines in `strings.csv`, since the validator refuses a line ID with no row.
- **Item 1 done (2026-12-06): content.**
  - `content.CategoryDef`, and `categories` in items.json (one, `brass`, family `category_`, English only); each item's `categoryId`. The pack refuses an item or a favourite in an unknown category.
  - `CustomerTypeDef`: `buys`, `favouriteCategoryIds` and `verdictSellLineId`. A type buys, sells or both, and has the verdict for each way it trades and none for the others.
  - `Tuning`: `bohniBp` 500 and `reputation` {start 50, fair deal +1, bad faith −3, patience step 25, markup swing 3,000 bp}, all [A], in TRD's tuning table. A new game's reputation now comes from tuning, not `NewGame`.
  - The validator asks `HaggleRules.contentProblems(type, personality)` whether the personality plays each way the type trades (`Personality.plays`).
  - Tests: `CategoryAndTuningRulesTest` (9) and 6 more in `CustomerRulesTest`. The validator's tests now count CSV lines from the fixture, not by hand.
  - **Changed from the plan:** the five customer types arrive in item 2, with their personalities' rules. The validator refuses a personality with no rules, so they can't come first.
- **Item 2 done (2026-12-06): the haggle both ways.**
  - `haggle.Side` (BUYING, SELLING) holds every price rule's mirror: which price is better for the player, whether the customer agrees, which way a counter moves, and which way to round (the customer's side of the line for their prices, the player's for the player's, F2 AC10). `HaggleRules`, `QuickButtons`, `HaggleView` and `DealResult` ask it, so no rule is written twice.
  - **The five personalities,** each its own class over `BasePersonality` (LLD §9), every number in `content/customers.json`:
    - `EmotionalSeller` (sells): hurt by a lowball, warms to a fair move.
    - `ToughBargainer` (both): concedes slowly, and punishes creeping (tiny moves) hardest.
    - `RushedBuyer` (buys): every round after the first annoys them more (`reason_hurry`); they never call back (HE-3).
    - `Collector` (both): loves categories. They pay more for a loved item and ask more for one, and an insult on it is bad faith (`reason_insult_loved`; reputation in item 4).
    - `ConArtist` (sells), the owner's stand-in habit until Phase 15: opens very high, comes down fast, but never below about the item's worth, so accepting early overpays.
  - `Personalities` is a registry of kinds. The validator asks each kind's own `problems` (ranges, the mood steps falling, the rushed buyer's call-back chance 0).
  - **Buyers' visits:** `VisitFactory.buyer` makes one for an item the player owns. Their walk-away price is a share of the item's worth in its condition (DR6, DR9), floored to the grid; they open below it. The game serves them from item 4, once it holds stock: `HaggleCommands.settle` says so with a `Check`.
  - **Selling's rules:** your price only comes down. A higher one is `Rejected.TOO_HIGH`, and `HaggleView.offerMax` starts at your last price (before the first, at twice the table). Accept is always available when selling (no cash needed). The quick buttons are +10% and +25%.
  - **K8, the rules half:** an off-grid offer is `Rejected.OFF_GRID` either way, no longer a crash.
  - **A new game's first customer is the walk-in seller** (PRD F1). Later sellers are random among the four that sell.
  - **Lines,** in all three voices with `.m` and `.f`: `reason_buyer_opening`, `reason_buyer_holds`, `reason_hurry`, `reason_insult_loved`, `lesson_asked_too_much`, `lesson_you_walked_selling`, `verdict_sell`; and four customers' names. Content: 91 lines, 0 errors, 0 warnings (release rules).
  - **Tests:** `SideTest`, `PersonalitiesTest` (F2 AC9: each personality reacts to its own habit; five types, men and women; the con artist never below worth; the collector both ways; the rushed buyer never calls back), `OffersMoveTowardTheDealTest`; selling cases added to DR2, DR6, DR7 (the buyer's verdict), DR8 (1,000 seeds × every type and direction), DR10, DR12 and `QuickButtonsTest`. `./gradlew check`: 416 tests, 0 failures.
- **Item 3 done (2026-12-06): "Last price?" and the call-back.**
  - `HaggleRules.lastPrice` (DR13): the customer names a firm price, the personality's `lastPriceBp` share of the gap between the table and their line, rounded on their side. `refuseLastPrice` makes it once per haggle (`Rejected.ALREADY_USED`); `HaggleCommands.askLastPrice` is the command, and `HaggleView` has `lastPriceAvailable` and `firmPrice` (TRD §5.2).
  - `HaggleRules.playerWalksAway` (DR14): once a visit, the customer may call back with a better price (`callBackConcedeBp` of the gap), and the haggle goes on; `HaggleView.calledBack` tells the screen. The chance is `callBackChanceBp` × patience left ÷ patience at the start, drawn from the game's own `Rng`, so a replay draws the same. The rushed buyer's is 0 (HE-3). No better price to give, no call-back.
  - **Decided while building, for the owner's review** (in PRD DR13 and DR14, and its change log): "Last price?" is firm, so the counters after it hold there; asking costs no patience; the firm price is never better for the player than their own last offer. A call-back puts a better price on the table and the haggle goes on; a second walk-away is final. *Why the hold:* without it, asking first and then haggling from the lower table would always beat not asking, a habit that wins everywhere (HE-3).
  - **HE-10 holds by construction:** every walk-away price sits on the bazaar grid, and a promised price gives up at most the whole gap (the validator caps the shares at 10,000 bp), so rounding on the customer's side can't cross the line. A mutation test showed the property tests catch a price past the line (7 failures) and restored the code.
  - Lines, in all three voices: `reason_last_price` ("{price}. My last price, boss.") and `reason_call_back` ("Okay okay, come back! {price}, done.", with PRD F2's Tanglish and Hinglish). Content: 95 lines, 0 errors, 0 warnings (release rules).
  - Tests: `Dr13LastPriceOnceTest` (7), `Dr14OneCallBackTest` (7), `He10PromisedPricesStayOnTheLineTest` (1,000 seeds × every type and direction, both prices), and the chance's formula in `HaggleRulesTest`. `./gradlew check`: 433 tests, 0 failures.
  - On the emulator (Medium_Phone_API_36.1): Walk away brought a call-back, "Okay okay, come back! ₹465, done." with ₹465 on the table, and walking away again showed the Lesson. The crash buffer stayed empty. The "Last price?" chip arrives with the screen in item 5.
- **Item 4 done (2026-12-06): stock, bohni, bad faith, reputation and the chain.**
  - `stock.OwnedItem` and `stock.Godown`: what the player bought goes in at what it cost; a buyer's item is reserved for their visit while they haggle, sold only to them (`removeSold`), and released if they leave. `Wallet.receiveForSale` is the one credit for a sale (DR1).
  - **The chain** (`NewGame.serveNext`): with stock no buyer holds, the next customer is a buyer half the time, for a random buyer type and a random unreserved item; otherwise a random seller. The game's own `Rng` draws it (TRD §4.3). Cash and stock carry over.
  - **Bohni:** until the stall's first sale, a buyer arrives with their walk-away price `bohniBp` lower, fixed as they arrive (DR6), and opens with `reason_bohni` ("Bohni, boss! {price}, for luck."). `DayState.bohniDone` is set by the first sale. Buying from a seller isn't a sale.
  - **Reputation** (`player.Reputation`): a fair deal +1, bad faith −3, kept within 0–100; the change that applied is on the deal result or the Lesson, with its line (F8 AC1), or nothing when it's 0. It's read only as a customer arrives (DR23): their starting patience (one round per 25 points from the middle, never below 1) and their opening gap (narrowed up to 30% at the top, widened as much at the bottom).
  - **Bad faith** (`haggle.BadFaith.in(visit, haggle)`): while buying from a collector, an offer they called an insult on something they love.
  - **Save format v1, changed in place:** `day.bohniDone`, the godown's items, `Visit.patienceMax`, `DealRecord.reputationReasonId`, and a Lesson's `reputationDelta` and `reputationReasonId` (TRD §4.5). `saves/v1.json` was made again by playing seed 1,795,667,400 (two lamps bought, one sold as bohni, a buyer haggling for the other). `persist.Invariants` checks that only the open haggle's buyer holds an item, and holds the one they want.
  - **Decided while building, for the owner's review:**
    1. **Reputation changes when a haggle ends,** and only `VisitFactory` reads it, as a customer arrives: LLD's DR23 row said "a pending change"; this has the same effect with no extra state. LLD corrected.
    2. **`Visit.patienceMax`, a new save field:** the patience a customer arrived with. The view's "patience 3 of 5" and the call-back's chance read it, so they never read reputation again.
    3. **Bad faith is the lowball only** (DR22's wording): asking a collector far too much for a loved item still gets their "an insult" line, but costs no reputation. LLD's DR22 row says so.
  - **Hot paths, at TRD §0's numbers:** a customer's arrival scans the godown once for unreserved items, O(n) at n ≤ ~70 (Q9's limit, Phase 18); `BadFaith.in` scans the haggle's offers once at its end, O(rounds) ≤ ~20. Neither runs per frame.
  - **Tests:** `GodownTest` (4), `ReputationTest` (4), `Dr22BadFaithCostsReputationTest` (7: F8 AC1, AC2), `Dr23ReputationFromTheNextCustomerTest` (3: F8 AC4, AC5, over 50 seeds), `BohniOnTheFirstSaleTest` (4, over 30 seeds), `CustomerChainTest` (6), the reservation invariants in `SaveLoaderTest`, and `SaveCodecTest`'s fixture value by value. Content: 99 lines, 0 errors, 0 warnings (release rules).
  - Known limits, in KNOWN ISSUES: K10 (no stock and too little cash), K11 (buyers want godown items until the stall), K12 (bohni and today's deals reset only with the day loop).
  - On the emulator (Medium_Phone_API_36.1, a fresh install): bought the walk-in seller's lamp for ₹695 (cash ₹1,805, reputation 51); the next customer was a buyer, the shrewd trader, for that lamp, opening "Bohni, boss! ₹330, for luck."; sold at ₹330 (cash ₹2,135, the godown empty, `bohniDone` true, reputation 52); then, with no stock, a seller. The saved state, read with `run-as`, matched at each step, and the crash buffer stayed empty. The screen doesn't show the reputation line or the sale's wording yet: item 5.
- **Item 5 done (2026-12-06): the screen.**
  - **Selling:** the tag says "She offers" (`ui_offers`), the history "She offered ₹530" and "You asked ₹585" (`ui_offered`, `ui_you_asked`); the chips are +10% and +25% (from `QuickButtons`); the slider starts at the +25% chip's price, then at your last price, its highest stop, since your price only comes down.
  - **"Last price?"** (`ui_last_price`): a chip after the quick chips, `HaggleFlow.lastPrice` → `askLastPrice`; greyed once used (F2 AC6). The chips wrap onto a second row when they don't fit.
  - **The call-back** needs nothing new: the customer's line ("Okay okay, come back! ₹830, done.") and the new price show as any counter; a second walk-away ends in the Lesson (DR14).
  - **The cards:** a sale says "Brass lamp: you sold it for ₹550." and "−₹45 loss" or "+₹80 profit", in the loss or profit colour, always with the word (DESIGN §2.3); a deal or a Lesson that moved reputation says "+1 reputation: a fair deal." or "−3 reputation: lowballed a collector." (F8 AC1), with a true minus sign (`Strings.signed`).
  - **K8 resolved:** `HaggleView`'s buying range is floored to the bazaar grid at its source (cash ₹2,045 on a ₹10 grid stops the slider at ₹2,040), so `HaggleFlow.startingOffer`, which stays inside the range or on a chip's price, is always on the grid.
  - **Found while proving it, and fixed:** at XL text on a 316 dp screen, the con artist's six patience marks made the patience row wider than the screen, so the haggle's middle scrolled sideways and clipped the speech line. The meter now wraps onto a second row (DESIGN §2.7, Meter, updated), and the middle never scrolls sideways (`setScrollingDisabled(true, false)`), so no row can widen it again. At that size the middle is short and scrolls: EDGE-CASES DV-2, whose full fix is Phase 12's.
  - **Tests:** `HaggleFlowTest` (+3: selling's slider, "Last price?" once, the slider always on the grid over 30 customers), `CardsTest` (+2: profit and loss words, the reputation line), DR2's off-grid cash. `./gradlew check`: 468 tests, 0 failures. Content: 108 lines, 0 errors, 0 warnings (release rules).
  - **On the emulator** (Medium_Phone_API_36.1, a fresh install): "Last price?" got "₹595. My last price, boss." with the chip greyed and patience unchanged; the deal card said "+1 reputation: a fair deal."; lowballing the antique collector at ₹1 on a brass lamp got "₹1, for something she loves? An insult.", and walking away showed "−3 reputation: lowballed a collector." (reputation 51 → 48); the next buyer opened "Bohni, boss! ₹530, for luck." under "She offers"; +10% asked ₹585 with both + chips then greyed; the sale card said "you sold it for ₹550.", "−₹45 loss", "+1 reputation: a fair deal." and "She'd have gone to ₹820."; the smooth talker called back, "Okay okay, come back! ₹830, done.", which survived a restart, and the second walk-away showed the Lesson. Font scale and density were put back; the crash buffer stayed empty. Item 8 takes the proof screenshots into `shots/`.
- **Item 6 done (2026-12-06): `sim`, the bot tournament.**
  - **The module:** `sim` (Gradle's own `application` plugin; nothing downloaded; depends on `logic` only, never shipped). `./gradlew sim:run` runs `sim.BotTournament` and writes `sim/reports/bot-tournament.csv`, committed.
  - **The tournament:** each customer type, each way it trades, 2,000 seeded customers; every bot meets an identical copy of each customer, with the same randomness for the call-back, through `HaggleRules` exactly as `HaggleCommands` calls them (`sim.Match`), at the middle of the reputation meter, before bohni. A bot sees only what the screen shows (`sim.Table`: no walk-away price, DR7).
  - **The seven bots** (`sim.Bots`; HE-3), each the same buying and selling: the lowballer (opens 60% past the customer's price, gives up a tenth of the gap a round), the creeper (the bigger chip, then one bazaar step a round), the splitter (the bigger chip, then half the gap), the impatient (the smaller chip, then takes what comes), the honest (takes the first price), the walker (walks away at once, takes the call-back), and last-price-first (asks "Last price?", takes it).
  - **Decided by the owner (2026-12-06), after the first run:** a bot's score is the money it makes per customer in basis points of the item's worth (buying, worth − price; selling, price − worth; no deal, 0), and it **loses** to a personality when another bot makes at least 500 bp more there (PRD DR11, its change log, LLD's DR11 row). My first rule, "below the median bot", failed four bots: a lowballer who drives everyone off scores 0, exactly the median, though the best bots make +5–6% of worth there. The tough bargainer not punishing creeping in money is logged as K13, for the haggle lab (owner's choice).
  - **The result** (content 1): every bot loses somewhere, and none is best against all five: the lowballer to the rushed buyer (628 bp behind) and the emotional seller (543); the creeper to the con artist (9,077), the collector and the tough bargainer; the walker to the con artist (4,341), the rushed buyer and the collector; last-price-first to the con artist (4,182), the collector and the tough bargainer; the splitter, the impatient and the honest bots to most. `DR11 holds`. About 2 s for 98,000 haggles.
  - **Tests:** `Dr11NoHabitWinsTest` (4: the gate over the full 2,000 seeds; seven bots and five personalities; the committed report equals a fresh run, so it can't go stale; determinism), `BotsTest` (8: each bot's habit, both ways, and only moves the rules allow). `./gradlew check`: 480 tests, 0 failures.
  - CLAUDE.md gains `./gradlew sim:run`, and the validator's count is now 108 lines.
- **Item 7 done (2026-12-06): the golden replays, the replay through real files, and the properties.**
  - **Golden replays** (CODE; LLD §7.1): `logic/src/test/resources/replays/both-ways-seed-11.txt` and `…-12.txt`, each a seed and its first 14 customers' commands, with the state's hash after every result. Between them: buying and selling, "Last price?", both quick chips, offers, walk-aways with a call-back, bohni and a lowballed collector. The hash is the save's own header CRC32, so the phone can print the same one (slice 6). `testing.Replay` reads and plays them (LLD's `ReplayRunner`, renamed in LLD). `ReplayTest`: every hash matches straight through, and from every checkpoint the game resumed from its save plays on to the same hashes (F15 AC1, LC-3).
  - **The replay through `Game` and real files** (INTEGRATION; LLD §7.2): `core`'s `ReplayThroughTheWriterTest` plays the same files through the real `SaveWriter` thread to real files; at every checkpoint `game.json` on disk has the replay's hash, and halfway the game is dropped, loaded from disk and played on to the same hashes. Its clock is the same instant as logic's `FakeClock.sliceDay`.
  - **The properties over 1,000 seeds × every personality** (LLD §7.1): DR2, random play through the game with every command, both ways: cash never below ₹0 after any command, a refused one moves nothing, each game's save still loads (its invariants hold), and all five personalities are met (4 s). HE-2: every selling personality's walk-away price above scrap plus the margin, at both ends of the reputation meter. HE-10 was already over 1,000 seeds × every type and direction (item 3).
  - `./gradlew check`: 484 tests, 0 failures.
- **Item 8 done (2026-12-06): the proof.** Every DONE WHEN check passes:
  1. **CODE — PASS.** `./gradlew check` from clean test results: `BUILD SUCCESSFUL in 37s`, 484 tests passed, 0 failed. It lists every DR6–DR14 test (`Dr06…` with DR9's cases, `Dr07…`, `Dr08…`, `Dr10…`, `Dr11NoHabitWinsTest` in `sim`, `Dr12…`, `Dr13…`, `Dr14…`) and the properties: `Dr02CashNeverBelowZeroTest > dr02_cashNeverGoesBelowZero_howeverThePlayerPlays` (1,000 seeds), `VisitFactoryTest > aSellersWalkAwayIsNeverBelowScrapPlusTheMargin` (HE-2), `He10PromisedPricesStayOnTheLineTest` (2), `Dr08…anyPersonality_eitherWay`, plus `ReplayTest` (3) and `ReplayThroughTheWriterTest`.
  2. **CODE — PASS.** `./gradlew sim:run`: `DR11 holds: every bot loses to at least one personality, and none is best against all.`, in about 2 s; `sim/reports/bot-tournament.csv`, committed in item 6, came out unchanged.
  3. **USER — PASS**, on the emulator (Medium_Phone_API_36.1, a fresh install), screenshots in `shots/`:
     - "Last price?" used with its chip greyed: `p09-last-price-used.png` (buying, "₹465. My last price, boss.") and `p09-selling-last-price.png` (selling, "₹520. My last price, boss.").
     - A call-back: `p09-call-back.png` (a seller, ₹610 → "Okay okay, come back! ₹465, done.") and `p09-call-back-buyer.png` (a buyer, ₹370 → ₹410).
     - A Lesson after a walk-away: `p09-lesson-after-call-back.png` (the second walk-away is final), `p09-lesson-selling.png` ("walking away keeps your item, but the sale is gone"), `p09-lesson-bad-faith.png` ("−3 reputation: lowballed a collector.").
     - Selling with +25% and +10%: `p09-selling-bohni.png`, `p09-selling-plus25.png` (asked ₹520 in one tap; +25% then rests), `p09-selling-plus10.png` (asked ₹505), and the sale's card `p09-deal-sold.png` ("+₹10 profit", "+1 reputation: a fair deal.").
     - Also `p09-buying-chips.png`, `p09-deal-bought.png`, and XL text at 316 dp: `p09-xl-316dp-eight-marks.png`, `…-scrolled.png`, `p09-xl-316dp-lesson.png`.
     - **DESIGN §10, all 16 yes:** 1 the new gaps are `Space.GAP` (8) and S4/S8; 2 every size is a `Type`; 3 one marigold element, Offer, or the card's Continue (the controls behind a card take the tonal fill); 4 text left-aligned, labels centred only inside buttons; 5 a face plus a word, and "+₹10 profit" / "−₹45 loss" carry their words; 6 ₹, Indian grouping (₹1,060, ₹2,510), Roboto's tabular digits; 7 Rozha One only for what's said; 8 nothing under the bars; 9 chips 48 dp high, 8 dp apart; 10 corners 8 and 24; 11 shadows only on the panel, the cards and the tag; 12 at XL on 316 dp nothing is clipped or overlapping: the patience row and the chips wrap, and the middle scrolls (cramped with a four-digit Accept: K14); 13 no em dash, "Oops", "Please" or "Successfully", and "!" only in what customers say; 14 none of §1's patterns; 15 the price tag on every haggle; 16 the 4× zooms `p09-zoom-caption-she-offers.png`, `p09-zoom-price-505.png` and `p09-zoom-profit-line.png` are sharp.
  4. **PRODUCT — PASS**, each checked on the emulator or in the simulator:
     - F2 AC6, both ways: the firm price, accepted with one tap (₹465 bought), the chip greyed. AC7, both ways: a call-back from a seller and from a buyer, with a better price; a second walk-away ends it; the rushed buyer never called back (HE-3). AC8, both ways: the buying and the selling Lessons, never a walk-away price. AC9: each personality's reaction to its habit is `PersonalitiesTest` (F2 AC9, per the owner's decision 1) and the simulator's report; on the emulator the collector's "An insult." and the mood words. AC10, both ways: −10% and −25% buying; +25% then +10% selling, each one tap, a chip that can't beat the table greyed.
     - F3 AC1: the tournament, above.
     - F8 AC1: "+1 reputation: a fair deal." on the deal cards, "−3 reputation: lowballed a collector." on the Lesson. AC2: lowballing the antique collector at ₹1 on a brass lamp took reputation 52 → 49. AC5: a save fixture with reputation set to 100 mid-haggle: the shrewd trader in progress kept 5 of 5 patience (`p09-rep100-in-progress.png`); the next customer, the smooth talker (6 to start), came with 8 (`p09-rep100-next-customer.png`).
  - All five personalities met on the emulator, in both directions where they trade. Font scale and density put back; the crash buffer stayed empty throughout.

## Phase 10 — Spike: faces on a cheap phone

STATUS: DONE

GOAL: Know what drawing faces into textures costs in memory and time on a 2–3 GB phone, and whether screen tests need libGDX's headless backend (LLD U12, U18).

BUILD (on branch `spike/faces`, thrown away):
- Draw 8 faces with `core.art` (TRD TD-40) into textures, on LowEnd_A9 and on the borrowed phone if it's in hand; measure milliseconds and megabytes.
- Time the same art path for the styles (`Drawables`), at launch and on a font-size change, and the cold start from the tap, in a build that isn't debuggable, since the debug build runs this code interpreted (K6). If it's over TRD §0.4's 4 s, say what changes before Phase 11 builds the face kit on it: keep the drawn textures between launches, or draw the face after the first frame.
- Force a context loss, and watch what happens.
- Decide U18 from how much logic the screens hold.
- Write the answers into LLD §10, and the performance rules into TRD §4.10.

OUT OF SCOPE: The real face kit (Phase 11).

EDGE CASES: LC-5 (the GL context), DV-4.

TESTS: None kept.

READS: IDEA D2; DESIGN §2.7 (#5, Face); TRD §0.4, §4.10, TD-40; LLD §6 row 13, §10 U12, U18; KNOWN ISSUES K6.

DONE WHEN:
1. LLD §10's U12 and U18 rows carry dated answers with their evidence: milliseconds per face and megabytes for 8 faces on LowEnd_A9 (and on the borrowed phone, if available); what happens on context loss; a screenshot of the 8 faces; the styles' time at launch and on a font-size change, and the cold start from the tap, in a build that isn't debuggable (K6). *The last item was added by the owner on 2026-12-02, after doc check 2.*

ASK FIRST IF: The answer to U18 is "yes": the headless backend is a download.

DEPENDS ON: Phase 6.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-06** on branch `phase-10-faces-spike`, cut from `main` at `e91e89a` (Phase 9 merged, PR #10). The answers go on this branch; the throwaway code on `spike/faces`, which stays local (as Phase 5 did).
- **On `LowEnd_A9` only:** Android 9, 2 GB, 720 × 1280 at 320 dpi (density 2), so a 96 dp face is 192 × 192 pixels. Phase 2's borrowed phone isn't in hand.
- **Found while reading, before any code:** every texture the art draws (the styles' fills and shadows, the tag, the face) is made from a Pixmap, and libGDX doesn't reload such unmanaged textures when the GL context is lost. That's LC-5's blank face, and it reaches the styles too. Item 3 tries it.
- **The plan:**
  1. **The harness** (`spike/faces`): a face-spike mode, switched on by an intent extra, that draws 8 faces into textures (the placeholder's 5 moods, and 3 heavier faces with the extra shapes a kit face adds: a cap, a bindi, earrings, a saree border) and shows them in a grid; timings to logcat through `System.out` (a build that isn't debuggable logs nothing through libGDX, Phase 8a); the build planted with `debuggable = false` on the debug signing, as Phase 8a did, and compiled ahead of time.
  2. **Measure on `LowEnd_A9`,** 5 runs each, debuggable and not: milliseconds per face, and megabytes for 8 (the textures' bytes, and `dumpsys meminfo` before and after); the styles at launch and on a font-size change; the cold start from the tap to the first frame (logcat's `START` to the first frame's line).
  3. **Force a context loss:** the GL view set not to keep its context when paused, then Home and back; and Android 9's "Don't keep activities". Screenshot what happens.
  4. **Decide U18** from how much logic the screens hold.
  5. **Write the answers:** LLD §10's U12 and U18 rows, LLD §6 row 13, TRD §4.10's performance rules and TD-40, K6, DV-4 and LC-5.
- **Items 1–4 done (2026-12-06), on `spike/faces` (local, commit `176fd35`):** a face-spike mode behind an intent extra (`--ez faceSpike true`) drew 8 faces into textures in a 3-column grid; `System.out` timings for the fonts, the strings, the load, the styles, the face, the screen and the first frame; the build planted with `debuggable = false` (flags without `DEBUGGABLE`, installed at `speed-profile`), and once compiled with `cmd package compile -m speed -f`; a second extra (`--ez dropContext true`) told the GL view not to keep its context on pause. A parser read each run's logcat, from `START u0` to the first frame's line.
  - **Changed from the plan:** four faces of 96 dp don't fit across a 360 dp screen, so the grid has three columns.
- **Item 5 done (2026-12-06): the answers,** in LLD §10 (U12, U18) and §6 row 13, TRD §4.10's performance rules and TD-40, EDGE-CASES LC-5 and DV-4, K6 (now Low) and the new K15. The numbers are in U12.
- **The proof.** DONE WHEN 1 passes:
  - **U12** carries its dated answer: on `LowEnd_A9` (density 2, a 192 px face), a face 7.5–33 ms in a build that isn't debuggable and is compiled (a mean of 14.5–18.5 ms; 116–148 ms for 8; 40–78 ms as first installed), and 1.13 MB of textures for 8; a lost context blanks every drawn texture, not only the faces, with nothing crashing; the 8 faces in `shots/p10-eight-faces.png`; the styles 84–171 ms at launch as first installed (14–27 ms compiled) and 21–72 ms on a font-size change (9–58 ms compiled); the cold start from the launch intent to the first frame 1.0–1.55 s as first installed and 0.96–1.10 s compiled, against 1.4–3.1 s for the debug build.
  - **U18** carries its dated answer: no. The screens hold no logic of their own, and the 65 tests in `core` run on the JVM with no GL. Nothing to download, so ASK FIRST IF didn't apply.
  - **Not available:** Phase 2's borrowed phone (the DONE WHEN asks for it only if it's in hand). `LowEnd_A9` is an emulator on the PC's CPU, so a real cheap phone will be slower: Phase 29 measures one.
  - **Evidence** in `shots/` (not in git): `p10-eight-faces.png`, `p10-eight-faces-debuggable.png`, `p10-context-before.png`, `p10-context-after.png`, `p10-context-after-resume.png`, `p10-dont-keep-activities.png`.
- **What worried me:** K15. A phone that drops the GL context while the game is paused shows a broken screen until the game restarts. It's for Phase 11, with the face kit, and Phase 11's BUILD list should name it: that's the owner's call.

## Phase 11 — Faces and the haggle lab: the G1 build

STATUS: DONE (2026-12-10). DONE WHEN 1–5 pass; the owner moved 6 to Phases 12 and 30 (PROGRESS)

GOAL: Customers have drawn faces that show their mood beside the mood word, a stranger can play mixed haggles for more than 10 minutes, and debug builds have the haggle lab.

BUILD:
- **`core.art.FaceKit`** (IDEA D2):
  - skin and hair colours from the palette's scene colours
  - an expression for each mood, with a 150 ms crossfade (100 ms with animations off, DV-8)
  - redrawn after a context loss (LC-5)
- **The haggle screen at XL on 316 dp:** the history collapses to the last two rounds plus "Earlier offers" (DV-2).
- **The haggle lab** in `devtools`:
  - choose a personality, an item and a seed; play N rounds with one habit
  - debug builds only: the hidden walk-away price shows here
- **The replay hash**, printed on the phone from the dev menu.
- **The G1 build:** a mixed chain of buying and selling, with cash carried over, uploaded to the internal track.

OUT OF SCOPE: The stall (Phase 14); the rest of the art (the stall scene, items); sound.

EDGE CASES: LC-5, DV-2, DV-8.

TESTS: CODE: the view builders. INTEGRATION: the replay's hash on the phone equals the JVM's. USER: faces in 3 moods for each personality; XL on 316 dp; the lab.

READS: DESIGN §2.7 (Face, Speech line, Meter), §4 (motion), §6, §10; PRD F2 AC2, F3 AC3, F20 AC3; LLD §6 row 9, §7.3.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. INTEGRATION — the golden replay's hash, printed on the phone from the dev menu, equals the JVM test's → both outputs.
3. USER — each personality's face in 3 moods, at M and at XL on 316 dp, in both navigation modes. The offer history never pushes Offer off screen → screenshots; all 16 answers yes.
4. USER — 10 minutes of mixed haggles on the emulator with no dead end → a screenshot about every 2 minutes.
5. PRODUCT — F2 AC2 (face, mood word and patience shown; mood never by colour alone); F3 AC3 (women and men over a week of customers, checked in the lab); F20 AC3 (frame time p95 on LowEnd_A9, from the dev overlay) → each noted.
6. PRODUCT — the G1 build is on the internal track and installed on the owner's phone → a screenshot from the phone.

ASK FIRST IF: Faces miss the frame budget on LowEnd_A9 after Phase 10's rules are applied.

DEPENDS ON: Phases 9 and 10; Phase 7 (the internal track).

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-10** on branch `phase-11-faces-and-lab`, cut from `main` at `0549df6` (Phase 7 merged, PR #12). Its first commit closes Phase 7 by the owner's decision (Phase 7's PROGRESS).
- **Found while reading:**
  - Every customer shows Phase 6's one placeholder man with glasses and a moustache, even a woman ("She offers"). Customer types have a fixed gender (`customers.json`), and `HaggleView` hides it behind `aboutCustomer`, so the face can't tell yet.
  - The simulator's habits (`sim.Bot`, `Bots`, `Table`, `Match`) are package-private in `sim`, which the phone can't use (it reads files with `java.nio.file`, past the Android 7 API guard). The lab needs the same habits on the phone.
  - The golden replays' runner (`logic.testing.Replay`) is test code, and core's `ReplayThroughTheWriterTest` keeps its own copy of the lines that apply a command. The phone needs a third.
  - There's no dev overlay for frame time yet; DONE WHEN 5 reads F20 AC3 from one.
  - DV-8 already holds by construction: `TapGuard` shows a reply only once its commit is on disk, and nothing waits on an animation. What's left is the face's 100 ms crossfade with animations off; the cards' scale goes in Phase 23, whose edge cases include DV-8.
  - DONE WHEN 6 puts the G1 build on the internal track. The owner has just decided that the Play Store work waits until the app is built (Phase 7), so how the G1 build reaches the owner's phone is the owner's call, asked at the proof.
- **Decided while planning, for the owner's review** (each written into its doc in item 1):
  1. **A face belongs to a visit, not a personality.** The kit picks a look from the visit's id and the customer's gender: face shape, skin, hair, and a moustache, glasses, a cap, a bindi, earrings or a saree border. Nothing about the look comes from the personality, so no look can tie one to a community (F3 AC4). Regulars get a lasting look in Phase 20.
  2. **The simulator's habits move into `logic.game`**, shared by the simulator and the lab: one copy. The tournament's committed report must come out unchanged, which proves the move changed nothing.
  3. **The lab is a use case, `logic.game.HaggleLab`.** It shows the walk-away price, so a guard row lets only `devtools`, `sim` and tests use it (DR7).
  4. **"Earlier offers" collapses the history only when the haggle's middle can't hold it all** (DV-2); a tap shows every round again.
  5. **Every texture drawn in code is managed:** it keeps its recipe and redraws itself when libGDX reloads textures after a lost context (K15, LC-5). A debug-only launch extra stops libGDX keeping the context on pause, so the emulator can prove it.
  6. **The dev menu shows frame time:** the p95 of the render's own time over the last 300 frames drawn, for F20 AC3 on `LowEnd_A9`.
- **The plan, one commit per item:**
  1. **Docs first:** TRD §4.10 and TD-40 (managed drawn textures; faces drawn on a worker as a customer arrives); LLD (`core.art.FaceKit`, the habits and `HaggleLab` in `game`, `game.Replay`, the guard row); DESIGN §2.7 component 5 (the kit's parts and colours) and "Earlier offers"; the data table checked unchanged (a look is drawn from the visit's id; nothing is collected).
  2. **Textures that survive a lost context:** `core.art.CanvasTextureData`, a managed `TextureData` that redraws its canvas from its recipe; `Drawables` and the tag make every texture through it. Tests: the data is managed, and preparing it again draws again.
  3. **The face kit:** `core.art.FaceKit` (a `Look` from a seed and gender; the face for a look and a mood) replaces `FaceArt`. `HaggleView` gives the look's seed and whether the customer is a woman. A customer's five moods are drawn on a worker as they arrive and uploaded on the render thread; `MoodFace` crossfades in 150 ms, or 100 ms with animations off (`PlatformServices.animatorScale()`). Tests: looks are deterministic, women never get a moustache or men a bindi, every colour is the palette's, and every mood draws a different face.
  4. **The offer history at XL on 316 dp:** the last two rounds plus "Earlier offers" when the middle can't hold them all (DV-2). The line in `strings.csv`. Tests: which rounds show, collapsed and expanded.
  5. **The habits shared, and the haggle lab:** `sim`'s habits move to `logic.game` (the tournament's report unchanged); `logic.game.HaggleLab` plays a habit against a customer type, an item, a direction and a seed, round by round, with the walk-away price, and counts a week of customers by personality and gender (F3 AC3); the guard row. In `devtools`, the lab screen: pick the type, the way, the habit and the seed, play, and read each round with its face; a sheet of every personality's face in three moods. Tests: the lab's rounds match `Match`'s; the guard bites.
  6. **The replay hash on the phone:** `logic.game.Replay` (the parser and the commands, from the test code) shared by the tests and `devtools`; the dev menu plays the golden replays in memory, on the replays' own day and version, and prints each hash.
  7. **Frame time in the dev menu**, as decided above.
  8. **The G1 build:** a mixed chain of buying and selling with cash carried over (Phase 9's chain), played 10 minutes on the emulator; how it reaches the owner's phone, asked.
  9. **The proof:** every DONE WHEN, on `Medium_Phone_API_36.1` and `LowEnd_A9`.
- **Item 1 done (2026-12-10): the docs.** TRD §4.10 (how a drawn texture redraws itself: a managed `CanvasTextureData` with its recipe); LLD §5 (the replays, habits, lab, faces and drawn textures, each with its home) and §2.3 (the guard row for `HaggleLab`); DESIGN §2.7 component 5 (the kit's parts and colours, the look from the visit, the crossfade with animations off). **The data table is unchanged:** a face is drawn from the visit's id and the customer type's gender, which the game already has, and nothing leaves the phone.
- **Item 2 done (2026-12-10): drawn textures that survive a lost context.**
  - `core.art.CanvasTextureData`: managed, holding its recipe; made by drawing once, or with a Pixmap drawn on a worker; a reload draws again and must come back the same size.
  - `Drawables` makes every texture through it: the fills, shadows, thumb, marks, the tag's paper and shadow, and the face. It was the only place making textures from Pixmaps.
  - A debug-only launch extra, `--ez dropGlContext true`, makes the GL view drop its context on pause (`DevToolsHook.afterInitialize`; the release twin does nothing). The emulator proof runs with item 3's faces.
  - `core`'s tests get libGDX's desktop natives (`gdx-platform:natives-desktop`, already in the Gradle cache for `lwjgl3`), so they can make Pixmaps. `CanvasTextureDataTest` (6): managed; drawn once when made; a reload draws again at the same size and pixels; a worker's Pixmap is used first; a size change or a double prepare is a bug. `./gradlew check`: `BUILD SUCCESSFUL`.
- **Item 3 done (2026-12-10): the face kit.**
  - `core.art.FaceKit` replaces Phase 6's placeholder `FaceArt`. A `Look` comes from the visit's id and the customer's gender: face shape, skin-1 to skin-5, hair, clothes and glasses; a man may have a moustache or a cap, a woman a bindi, earrings or a saree border. `HaggleView` gives `lookSeed()` (the visit's id) and `customerIsWoman()`.
  - `core.ui.style.FaceTextures`, held by `Styles`, draws a customer's five faces on a daemon worker as they arrive and uploads them on the render thread through `PlatformServices.post`. Each is a managed `CanvasTextureData`, so it redraws after a lost context. The last customer's faces are kept until the next customer's arrive, so theirs can fade out (TRD §4.10 and LLD §5 updated to say so).
  - `MoodFace`: the last customer's face fades out at once and the new one fades in once drawn; a mood change crossfades in 150 ms, or 100 ms with "Remove animations" (`PlatformServices.animatorScale()`, `Motion.faceCrossfade`).
  - Tests:
    - `FaceKitTest` (6): the same seed gives the same look and face; women never get a moustache or a cap, men never a bindi, earrings or a saree; every part turns up over 2,000 visits; the cheek is the look's skin role; every solid pixel is a palette colour; each mood is its own face.
    - `FaceTexturesTest` (4): drawn once, off the render thread; faces for a customer who has gone, or after the styles went, are dropped.
    - `MotionTest` (1): the crossfade's two lengths.
    - `CustomerChainTest`: each look comes from its visit and the type's gender (F3 AC4).
    - `./gradlew check`: `BUILD SUCCESSFUL`.
  - **On `Medium_Phone_API_36.1` (`/verify`), which is also item 2's emulator proof:**
    - Launched with `--ez dropGlContext true`, then Home and back. libGDX logged `Managed textures/app: { 22 }`, a new context, and the face, tag, panel, buttons, patience marks and the Pause card all came back drawn (`shots/p11-face-after-context-loss.png`). Phase 10 found every one of them black.
    - Customers in turn, each with their own face (`shots/p11-faces-women-and-men.png`): walk-in sellers, a smooth talker in a cap, a busy shopper, shrewd traders and an antique collector as women, with "She offers" beside them.
    - With "Remove animations" on, a change to Annoyed showed cleanly (`shots/p11-face-annoyed-animations-off.png`); the setting was put back.
    - The zoom test: one-pixel edges, the same after the lost context. The crash buffer stayed empty.
  - **A slip, owned:** item 2 was committed before its emulator proof, against the rule that `/verify` runs before a code commit. This item is that proof.
- **Item 4 done (2026-12-10): the offer history at XL on 316 dp (DV-2).**
  - `OfferHistory` collapses when the haggle's middle can't hold every round. `HaggleScreen.layout()` decides once the wrapped lines have settled. The last two rounds stay, under an "Earlier offers" text button whose words line up with the rows.
    - A round is one of your offers and the answer to it. The opening price is a round of its own, and a call-back stays in the round it answers.
    - A tap shows every round for the rest of that haggle. A new customer's history starts whole.
    - The line is `ui_earlier_offers` in `strings.csv`: `Content: 118 lines, 0 errors, 0 warnings`.
  - **Found while proving it, and fixed:** a new customer arrived with the middle still scrolled where the last haggle left it, so at XL their face and name were hidden. The middle now starts at the top for each new customer.
  - Docs: DESIGN §6 says how the history collapses; EDGE-CASES DV-2 and K14 say what's done and what's left for Phase 12 (the panel's height at that size).
  - Tests: `OfferHistoryTest` (4), through a real game: every line shows when whole; two rounds or fewer hide nothing; collapsed keeps your last two offers and their answers; a call-back stays in its round. `./gradlew check`: `BUILD SUCCESSFUL`.
  - **On `Medium_Phone_API_36.1`, at `font_scale 1.3` and `wm density 546` (`/verify`):**
    - After three rounds the history showed "Earlier offers" and the last two rounds (`shots/p11-xl-316dp-earlier-offers.png`).
    - A tap showed the opening again (`…-expanded.png`), and it stayed that way after another round (`…-still-expanded.png`).
    - The next customer started at the top, with their face (`…-new-customer-at-top.png`). Offer stayed on screen throughout. The settings were put back.
  - **The emulator's storage:** `Medium_Phone_API_36.1` has 209 MB free of 5.8 GB, under Android's 5% install threshold, so `adb install` failed with "not enough space". For each install here, `sys_storage_threshold_percentage` was set to 1 and deleted straight after. The space is used by the image and other projects' apps, which were left alone.
- **Item 5 done (2026-12-10): the habits shared, and the haggle lab.**
  - **Moved, not copied:** `sim`'s `Bot`, `Bots`, `Table` and `Match` are now `logic.game`'s `Habit`, `Habits`, `HabitTable` and `HabitMatch` (`git mv`, so their history follows). `HabitMatch` also builds the tournament's seeded customer (`customer`, `condition`, `callBack`), so the lab and the tournament make the same one. `BotsTest` became `logic`'s `HabitsTest` (8).
    - **The tournament's report came out unchanged:** `./gradlew sim:run` → `DR11 holds`, and `git diff sim/reports/bot-tournament.csv` shows 0 lines. `Dr11NoHabitWinsTest` (4) passes, `theCommittedReportIsTodays` among them.
  - **`logic.game.HaggleLab`:** one habit against the seed's customer of a type, a way and an item, round by round through `HabitMatch`. Each round has the move, the answer, and a `HaggleView` of the haggle as the answer left it. The run carries the walk-away price and the item's worth. `week(pack, seed)`: 56 customers (8 a day [A], the kanakku's most, for 7 days) through the real `Game`, the player taking each price the cash covers, counted by personality and gender (F3 AC3).
  - **The guard row (LLD §2.3):** `DependencyRules` lets only `devtools` name `HaggleLab` of the modules it holds. `DependencyRulesTest.onlyDevtoolsMayUseTheHaggleLab` proves it bites for `core`, `android` and `lwjgl3`, by import or by full name.
  - **devtools:** the dev menu opens the lab and the face sheet.
    - The lab picks the customer type, the way, the item, the habit and the seed, then plays and shows each round with the customer's face, mood and patience. "Count a week" shows who came.
    - The face sheet shows each type's face in Pleased, Firm and Annoyed, with the mood words, and "Other faces" draws the next visits.
    - Both draw their own faces (`DevFaces`, freed when the screen leaves), never the styles' `FaceTextures`, which hold the haggle screen's customer. `DevScreen` is the shared frame, extracted at its third use (the text test now uses it). `DevContext` gives the pack.
  - Tests: `HaggleLabTest` (4): the lab's rounds equal `HabitMatch`'s for every type, way and habit over 25 seeds; each round shows the haggle as its answer left it, and no deal passes the walk-away line (DR8); every week of 100 meets women and men; a week without the rushed buyer names them.
  - **Found while proving it, and fixed:** a walk-away's Lesson line reached the lab as the bare ID, which has only `.m` and `.f` rows, and crashed the lab on the phone. The lab now hands out the customer's variant, as `Game` does, and the test checks it. The dev screens' "·" separator isn't in the baked font and drew as a gap; they use commas.
  - **Found by the lab: F3 AC3 doesn't always hold** (BUILD-PLAN K16, PRD change log). Over 1,000 seeded weeks, women and men came every week, but the rushed buyer was missing from 119 (12%). The busy shopper is the only rushed buyer and only buys, and buyers come only with stock. Phase 14's stall queue decides who comes.
  - **On `Medium_Phone_API_36.1`:**
    - The walk-in seller against the lowballer (seed 1): opens ₹695, Hopeful; ₹275 costs him two patience (Firm); ₹305 runs him out, "he ran out of patience" (Hurt). Walk-away ₹365 shown (`shots/p11-lab-emotional-seller-vs-lowballer.png`). F2 AC9's "reacts visibly", for the emotional seller.
    - "Count a week", seed 1: 13, 14, 3, 16, 10 by personality, 30 women and 26 men, the JVM's numbers exactly (`shots/p11-lab-week-seed-1.png`).
    - The face sheet: all five types, three moods each (`shots/p11-face-sheet-m.png`, `…-scrolled.png`). The crash buffer stayed empty after the fix.
  - Docs: PRD §6 (three dev screens) and its change log, TRD §2, APP-FLOW, LLD §1 and §5.
- **Item 6 done (2026-12-10): the replay hash on the phone.**
  - `logic.game.Replay`, moved from the test code (`git mv`): it parses a replay, plays it against a `Game` and checks each hash line (`Check`), and `playInMemory` plays a whole one with a sink of its own. Its game runs on the replays' own day and version (`SLICE_DAY`, `VERSION_CODE`), which the lab's week now shares. It uses nothing past Android 7 and no files.
  - The tests' `testing.Replays` lists the files and fails on a differing hash. `ReplayTest` and core's `ReplayThroughTheWriterTest` both play through `game.Replay`; core's copy of the parser and the commands is gone.
  - `devtools` carries the golden replays as resources: its `copyReplays` task copies `logic/src/test/resources/replays` with an index, so only debug builds and the desktop window have them. The dev menu's "Play the golden replays" plays each in memory and shows every hash beside the file's, and logs each one.
  - Tests: `ReplayTest.playedInMemory_asOnThePhone_eachHashIsTheFiles` plays the phone's way and prints the hashes. `ReplayTest` (4) and `ReplayThroughTheWriterTest` (1) pass.
  - **DONE WHEN 2's evidence, on `Medium_Phone_API_36.1`:** the phone printed 30 hashes, 15 a replay, and `diff shots/p11-replay-hashes-jvm.txt shots/p11-replay-hashes-phone.txt` is empty: the same 30 as the JVM's, line for line. The screen says "All 30 hashes are the files'" (`shots/p11-replay-hashes-phone.png`).
- **Item 7 done (2026-12-10): frame time in the dev menu.**
  - `core.app.FrameTimes` is a fixed ring of the last 300 frames' render time, act and draw, measured in `BazaarBossGame.render`. Recording allocates nothing; reading sorts a copy. The p95 is by nearest rank.
  - The dev menu shows "Frame time: p95 …, the slowest …, over the last N frames drawn" and logs it. `DevContext` gives the ring. TRD §0's row now says how it's measured.
  - Tests: `FrameTimesTest` (4): nothing before a frame; the nearest rank; only the last 300 count; 16 slow frames of 300 set the p95 and 15 don't.
  - On `Medium_Phone_API_36.1`, after three offers: "p95 18.5 ms, the slowest 798.4 ms, over the last 201 frames drawn" (`shots/p11-frame-time-medium.png`). The slowest is the first frame after launch. F20 AC3 is read on `LowEnd_A9` in the proof.
- **Item 8 done (2026-12-10): the G1 build, played 10 minutes.**
  - **The G1 build** is the release: `./gradlew :android:assembleRelease :android:bundleRelease` → "Release: signed with the upload key …", versionCode 1 and versionName 0.0.1 as before. Its checks:
    - `apksigner`: the upload key's digest, `3a44b429…`
    - `aapt2 dump permissions`: only the app-private receiver permission
    - `zipalign -c -P 16`: `Verification succesful`
    - no replays and no devtools inside; the debug APK carries the replays
  - **Ten minutes of mixed haggles on the release build**, by a script that mixes the quick chips, "Last price?", the slider's offers and walk-aways customer by customer, and always ends the haggle and continues.
    - 55 customers in 606 s, buyers and sellers, cash carried over (₹2,500 → 1,270 → 195 → 60 → 470), each customer with their own face. The app stayed up and the crash buffer stayed empty. A screenshot every 2 minutes: `shots/p11-g1-every-2-minutes.png`, and `p11-g1-00min.png` to `p11-g1-10min.png`.
  - **No dead end, even nearly broke.** The script's habit of taking first prices had spent the cash by minute 6, and most sellers then asked more than it had.
    - Holding the most the cash allows until patience ran out, the third seller took ₹430 (`shots/p11-g1-recovery-deal-at-470.png`).
    - With that lamp in stock, buyers came, offering ₹435 and ₹460 (`shots/p11-g1-buyers-come-for-the-lamp.png`).
    - So a broke player climbs back by buying low and selling. K10's case, no stock and less than any seller would take, needs even less cash.
  - The release build was uninstalled afterwards: it's the Play package (CLAUDE.md).
  - **Left for the proof:** how the G1 build reaches the owner's phone (DONE WHEN 6), which is the owner's call.
- **Item 9, the proof (2026-12-10), on `Medium_Phone_API_36.1` and `LowEnd_A9`:**
  - **Found while proving it, and fixed:**
    - At XL text on 316 dp the dev menu card was taller than the screen: its title sat under the status bar and Close under the navigation bar. The choices now scroll inside the card (`shots/p11-devmenu-xl-316dp*.png`). A first try scrolled the frame-time line too, and the clip took its first letters; that line stays a card line now.
    - The face sheet centred its mood words, where DESIGN §10 (4) wants text left-aligned. They're left-aligned now.
  - **DONE WHEN, one by one:**
    1. **PASS:** `./gradlew check` → `BUILD SUCCESSFUL`.
    2. **PASS:** the phone's 30 replay hashes are the JVM's, and `diff` is empty (item 6).
    3. **PASS:**
       - The face sheet, every type in Pleased, Firm and Annoyed, at M and at XL on 316 dp, in three-button and gesture navigation: `shots/p11-sheet-{m,xl316}-{3button,gesture}-*.png`, plus `p11-sheet-lowend-m-*.png` on Android 9.
       - The haggle screen at XL on 316 dp in both modes, with "Earlier offers": Offer always on screen (`p11-xl-316dp-*.png`, `p11-haggle-xl316-gesture*.png`, `p11-haggle-m-gesture.png`).
       - DESIGN §10's 16 answers are below, all yes after the two fixes.
    4. **PASS:** ten minutes of mixed haggles on the release build, with no crash and no dead end, even nearly broke (item 8). The play was scripted; G1's five people are the human version.
    5. **PASS, noted:**
       - **F2 AC2:** every round shows the face, the mood word and its reason, and patience as marks and "N left"; the walk-away price never shows. Mood is never colour alone: a face and a word, the face's colours fixed per customer.
       - **F3 AC3 as this check words it,** women and men over a week: every one of 100 seeded weeks in the test, and of 1,000 in the lab. **AC3's five personalities don't always hold:** the rushed buyer was missing from 12% of weeks (K16, for Phase 14).
       - **F20 AC3:** on `LowEnd_A9`, after 2.5 minutes of haggles in the debug build, p95 11.0 ms and the slowest 23.4 ms over the last 300 frames drawn, against a p95 of 33 ms (`shots/p11-lowend-frame-time.png`).
    6. **NOT VERIFIED:** the G1 build on the internal track and installed on the owner's phone. It conflicts with the owner's decision of 2026-12-10 that the Play Store work waits until the app is built, and it needs the owner's phone. Asked in the report.
  - **K15 is resolved** (LC-5, verified on both emulators: `Managed textures/app: { 22 }`, everything drawn after Home and back).
  - **DESIGN §10, for the haggle screen with faces and "Earlier offers" (M and XL on 316 dp, both navigation modes) and the dev screens (the menu, the lab, the face sheet, the replays):**
    1. Yes: gaps come from `Space`. "Earlier offers" cancels its own 12 dp padding to line its words up with the rows.
    2. Yes: `Type` roles only.
    3. Yes: one marigold each: Offer, or the dev menu's Close, or the lab's Play.
    4. Yes, after the face sheet's fix.
    5. Yes: a face plus a word on the haggle screen and in each of the lab's rounds. No new profit or loss figures.
    6. Yes: ₹ with Indian grouping (`IndianNumberFormat`), and Roboto's digits are tabular.
    7. Yes: Rozha One only for speech. The dev titles are Roboto.
    8. Yes, after the dev menu's fix.
    9. Yes: every new target is a 48 dp button with at least 8 dp between.
    10. Yes: no new corners. The face's disc is art.
    11. Yes: no new shadows.
    12. Yes, after the two fixes.
    13. Yes: the only "!" are customers' lines.
    14. Yes.
    15. Yes on the haggle screen (the tag and the face). The dev screens aren't game screens.
    16. Yes: zooms of the face and of the history's text show one-pixel edges, the same after a lost context.
- **Closed 2026-12-10, on the owner's word:** "close phase 11 if work done; open PR; … from next phase i connect mobile".
  - **DONE WHEN at close:** 1 to 5 PASS (item 9). 6 MOVED, by the owner:
    - the G1 build installed on the owner's phone goes to Phase 12, when the owner connects the phone (its DONE WHEN 2)
    - the internal track goes to Phase 30, with the rest of the Play work, by the owner's decision of the same day (Phase 7); Phase 30's DONE WHEN 8 already asks for a build installed from Play
  - **The G1 build to install:** `android/build/outputs/apk/release/android-release.apk`. It's versionCode 1, signed with the upload key, built from `589cd4b`; nothing after that changes the release build, only devtools and docs. A build in `build/` isn't kept, so Phase 12 rebuilds it with CLAUDE.md's release command. A Play upload later needs versionCode 2 or more, since 1 is already uploaded.
  - **Left:** nothing in this phase. The PR is for the owner to open and merge; `gh` isn't on this PC.
- **Code review and its fixes (2026-12-10), after the merge,** on branch `phase-11-review-fixes`. Nine findings, each answered:
  1. **Fixed (important):** a replay that left the file's path played on against the wrong state, and a refused command threw, which would crash the dev menu on the phone in the very case it's for. `Replay.play` now stops at the first check that fails, and a refused command is a failed check with its reason. Core's replay test, which ignored what `play` returned, now fails on a refusal. Tests: `ReplayDivergenceTest` (3), failing first with `IllegalStateException`.
  2. **Fixed (important):** a wrapped line that found a new line mid-frame left the layout unsettled. libGDX leaves the retry to a parent group that has already laid out, and drawing on demand no frame followed, so "Earlier offers" could wait for a touch. Any frame that leaves the layout unsettled now asks for another (`RenderOnDemand.needsAnotherFrame`), for every screen. Test: `RenderOnDemandTest`, failing first. Idle stayed idle on `Medium_Phone_API_36.1`: `top -b -n 1 -p <pid>` three times, 2 s apart, showed 0.0% CPU each time, and the process's CPU time went 0:45.47 → 0:45.49 → 0:45.49.
  3. **Fixed:** "Earlier offers", once opened, folded up again when a font or display-size change rebuilt the screen. The flow keeps it for the visit. Reproduced by hand at XL on 316 dp, `font_scale` 1.3 to 1.4, then the same steps on the fix (`shots/p11fix-f3-*.png`). Test: `HaggleFlowTest`.
  4. **Not changed (K19):** the last customer's faces are kept until the next arrive, on purpose, so the face can fade out.
  5. **Fixed in the words (K18):** the dev menu said "frame time", but it's the CPU's render time, without the GPU and the swap. It now says so, and so do TRD §0 and §10 and CLAUDE.md. DONE WHEN 5's 11.0 ms is a lower bound for F20 AC3.
  6. **Not changed (K20):** new games repeat their faces in order, since a look comes from the visit's id. A product decision, for Phase 20.
  7. **Fixed:** the lab's week ignored a refused step, which would have counted a customer twice without a sound. It now fails loudly on a refusal or a repeated customer, and the 100 seeded weeks run through both checks.
  8. **Fixed:** the replay screen cut its line labels out of the file name. A check carries its line number (`ReplayDivergenceTest.theLineNumber_doesntDependOnTheFileName`).
  9. **Fixed:** `Replay.SLICE_DAY`'s comment named 25 Nov; the instant is 26 Nov 2026, 10:00 IST.

## Phase 11a — Refactor: doc check 3's code-health findings

STATUS: DONE (2026-12-13)

GOAL: Fix the two code-health problems doc check 3 found (2026-12-10). Nothing a player sees changes, and the release build behaves as the G1 build does.

BUILD:
- **One fixed clock for `core`'s tests.** `HaggleFlowTest`, `OfferHistoryTest` and `TestDisks` each write their own anonymous `Clock`. Phase 11 made the third copy, against LLD §5's rule to extract on the third. One `core.testing` clock, at the replays' slice day, replaces them.
- **The guard covers the habit classes.** `game.HabitMatch.customer()` hands out a `Visit`, an entity that carries the walk-away price, from a class the screens' row allows (`game.*`). Nothing outside `sim` and the tests calls it today. The guard row "Who may use `game.HaggleLab`" grows to `HabitMatch`, `HabitTable` and `Habits`: only `sim` and tests, and `devtools` only through `HaggleLab` (DR7). LLD §2.3 changes first.

OUT OF SCOPE: anything the player or the G1 build sees; `HaggleScreen`'s size (K17).

EDGE CASES: None: nothing on screen changes.

TESTS: CODE: the guard's new fixtures bite; every test that used a copied clock still passes.

READS: LLD §2.3, §5.

DONE WHEN:
1. CODE — `./gradlew check` passes, and the guard's fixture fails when `core` names `HabitMatch` → the output.
2. CODE — `grep -rn "new Clock()" core/src/test` finds only the shared clock → the output.
3. CODE — the golden replays' hashes are unchanged (`ReplayTest`, `ReplayThroughTheWriterTest`) → the output.

DEPENDS ON: Phase 11.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-13** on branch `phase-11a-refactor`, cut from `main` at `e2672c4` (Phase 11, doc check 3 and the review fixes merged, PRs #13–#15).
- **Found while reading:** `TestDisks.CLOCK` is already the slice day (`1_795_667_400_000`). `HaggleFlowTest` and `OfferHistoryTest` use `1_795_000_000_000`, a day nothing in them depends on. `devtools` names `game.Habit`, for the lab's move kinds, and `game.HaggleLab`; nothing outside `logic` names `HabitMatch`, `HabitTable` or `Habits`.
- **The plan, one commit per item:**
  1. **One fixed clock:** `core.testing.Clocks.SLICE_DAY`, the only anonymous `Clock` left in `core`'s tests. `TestDisks.CLOCK` and the two haggle tests' copies go. LLD §5's test-helpers row names it.
  2. **The guard:** LLD §2.3's row first: `HabitMatch`, `HabitTable` and `Habits` may be named only by `sim` and tests, and `HaggleLab` by `devtools` too; `Habit`, the move kinds, stays open. Then `DependencyRules` and fixtures that bite: `core` or `devtools` naming `HabitMatch`, by import or full name, fails; `sim` naming it passes.
  3. **The proof:** every DONE WHEN with its output.
- **Item 1 done (2026-12-13): one fixed clock.** `core.testing.Clocks.SLICE_DAY` replaces `TestDisks.CLOCK` and the copies in `HaggleFlowTest` and `OfferHistoryTest`; `GameThroughTheWriterTest` and `SaveWriterKillPointTest` use it too. The two haggle tests moved from `1_795_000_000_000` to the slice day, and nothing in them depended on the day. LLD §5's test-helpers row names it. `./gradlew :core:test`: `BUILD SUCCESSFUL`.
- **Item 2 done (2026-12-13): the guard covers the habit classes.** LLD §2.3's row first: `HabitMatch`, `HabitTable` and `Habits` only in `sim` and tests, `HaggleLab` in `devtools` too, and `Habit` open. Then `DependencyRules.HABIT_CLASSES`. `DependencyRulesTest.theHabitClassesStayInSimAndTests` failed first, then passed: `devtools` or `core` naming one, by import or full name, fails; `devtools` naming `Habit` and `HaggleLab`, or `sim` naming `HabitMatch`, passes. `theRepositoryFollowsTheMatrix` still passes.
- **The proof (2026-12-13):**
  1. **PASS:** `./gradlew check` → `BUILD SUCCESSFUL`. With a `HabitMatch` import added to `core`'s `RenderOnDemand` for the test, the guard failed the build: `core/…/core/app/RenderOnDemand.java:4: uses HabitMatch, whose match hands out a customer's walk-away price: only the simulator and tests may; devtools goes through HaggleLab (DR7; LLD §2.3)`. The import was taken out again. The fixture also asserts `core` naming `HabitMatch`.
  2. **PASS:** `grep -rn "new Clock()" core/src/test` → only `core/testing/Clocks.java:12:    public static final Clock SLICE_DAY = new Clock() {`.
  3. **PASS:** `ReplayTest` 4/4, `ReplayDivergenceTest` 3/3, `ReplayThroughTheWriterTest` 1/1. `git diff origin/main -- logic/src/test/resources/replays sim/reports` is empty: the hashes and the tournament's report are as they were.
- **Nothing on screen changed,** so there are no screenshots and no DESIGN §10 answers.
- **Left:** nothing.
---

## Phase 12 — G1: is the haggle fun?

STATUS: DONE (2026-12-14). G1, round 1, didn't pass (0 of 5); the owner chose one rework, Phase 12a, then M2 without a re-test (PROGRESS)

GOAL: Know whether to go on. G1 passes when at least 3 of 5 people keep playing past 10 minutes without being asked, or ask to keep playing (PRD §12.3; LLD U10).

BUILD:
- **Owner:** hand the phone with the G1 build to each of the 5 playtesters, one at a time. Use a stopwatch, and don't coach. Note the minutes played, whether they asked to continue, and one quote each, or *declined* if the player prefers.
- **Agent:** a G1 sheet to fill in; afterwards, the result goes into PRD §12.3 and LLD U10.
- **If it fails:** rework the haggle (Phases 9 and 11, at most 2 rounds), then G1 again. After two failed reworks, stop.

OUT OF SCOPE: Changing the build during the playtest.

EDGE CASES: None: this is a measurement.

TESTS: None.

READS: PRD §12.3 (G1), §3; IDEA → Business verdict §8.

DONE WHEN:
1. PRODUCT — five rows (minutes, asked to continue, a quote, or *declined* if the player prefers) and the decision (go, rework, or stop) are in PRD §12.3 and LLD U10 → the doc change.
2. PRODUCT — *Moved here from Phase 11 by the owner (2026-12-10):* the G1 build is installed on the owner's phone, connected to the PC for the first time, and plays → a screenshot from the phone.

ASK FIRST IF: Fewer than 5 people can play within two weeks of Phase 11.

DEPENDS ON: Phase 11; Phase 2 (the playtesters).

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-13** on branch `phase-12-g1`, cut from `phase-11a-refactor` at `c46a88c`: PR #16 merged only Phase 11a's first commit, and the owner chose to build on 11a's branch, so this phase's PR carries 11a's last four commits too (the branch rule, as Phase 4 did). Phase 2's playtesters are picked, and the owner decided Phase 12 starts on that (Phase 2's PROGRESS). The 5 can each play by 24 Dec, inside ASK FIRST IF's two weeks.
- **The plan:**
  1. **The G1 sheet** (`docs/G1-SHEET.md`): how to reset the game before each player, what to say, when to stop the stopwatch, what to write down, and the pass rule. Players are P1–P5; no names in git.
  2. **The G1 build on the owner's phone** (DONE WHEN 2): the release build from this branch, signed with the upload key, installed over USB once the owner connects the phone, then launched and played, with screenshots from the phone. It's the first real-phone install, so CLAUDE.md gets the commands once they've run.
  3. **The owner's five playtests**, by 24 Dec, with the build unchanged throughout.
  4. **The result:** the five rows and the decision (go, rework or stop) in PRD §12.3 and LLD U10 (DONE WHEN 1); then CURRENT STATE, and M2's re-plan, as decided after doc check 2.
- **Item 1 done (2026-12-13): the G1 sheet**, `docs/G1-SHEET.md`. It covers:
  - setting up the phone once
  - resetting the game before each player (Settings → Apps → Bazaar Boss → Storage → Clear storage), so each starts as a new player at the walk-in seller
  - the one sentence to say, and when the stopwatch starts and stops
  - one question afterwards for the quote
  - the five rows (P1–P5, no names), and the pass rule from PRD §12.3
- **Item 2 done (2026-12-13): the G1 build is on the owner's phone, and plays.** DONE WHEN 2: **PASS**.
  - **The phone:** a vivo V2307 on Android 15 (API 35), 1080 × 2400 at 440 dpi, 8 GB RAM. It's connected to the PC for the first time, with USB debugging allowed.
  - **The build:** the release from this branch, signed with the upload key (`apksigner`: `3a44b429…`), versionCode 1.
  - **Install and launch:** `adb install` → `Success`; the first launch: `Status: ok`, `LaunchState: COLD`, `TotalTime: 1028` (1.03 s against TRD §0.4's 4 s; the cheap phone is still Phase 29's).
  - **It plays** (`shots/p12-phone-g1-launch.png`): mid-haggle with a shrewd trader, the face, the mood word, patience, the history and the tag all drawn.
  - **A deal** (`shots/p12-phone-g1-deal.png`): "you sold it for ₹380", "−₹140 loss" in the loss colour with its word, "+1 reputation: a fair deal", the verdict line and "Game money. No real money." The crash log holds nothing from the game.
  - **The zoom test:** the smallest caption and the speech line have one-pixel edges, with no blur or bleeding.
  - **One capture caught another app** the owner was using when the game had been sent to the back. It was deleted at once, unkept. Since then every capture from the phone first checks that the game is in focus (`dumpsys window`'s `mCurrentFocus`) and skips otherwise; the next one did.
  - CLAUDE.md now has the real-phone commands, run as recorded here.
- **Item 3 done (2026-12-14): the five playtests.** The owner ran them on the G1 build, unchanged, before 24 Dec, and reported them together (no names):
  - P1–P5: each stopped before 10 minutes, and none asked to keep playing. **0 of 5; G1 needs 3.**
  - The shared reaction: the haggle felt random and too easy, and on first play it wasn't clear what was happening or what came next. It felt like a game played once, then deleted.
  - Exact minutes and each player's quote weren't recorded.
  - The owner's own play: 5 minutes, with the same reaction.
- **Item 4 done (2026-12-14): the decision, by the owner.** Rework the haggle once (Phase 12a), then go straight to M2 without a second G1; the owner judges the rework on the phone. In PRD §12.3 and LLD U10. The gate's rule allowed up to two reworks, each followed by G1 again; the owner skipped the re-test.
- **DONE WHEN 1: met, short of its detail.** The result and the decision are in PRD §12.3 and LLD U10, but the rows say "under 10 minutes" rather than the minutes, and carry no quotes. The owner closed the review with what was recorded (2026-12-14).
- **What the bot tournament already showed** (Phase 9): 5 of 7 bots close every deal with every personality, even `honest`, which takes the first price. That matches "too easy", and Phase 12a starts from it.
- **Also decided the same day:** the waitlist test is skipped (Phase 1), so its middle-band stop no longer applies.

## Phase 12a — The haggle rework: clear, with something at stake

STATUS: DONE

GOAL: G1's players found the haggle random, too easy, and unclear on first play (PRD §12.3). After this phase, a first-time player knows what's happening and what a good price is, careless play visibly costs the deal or money, and good play visibly earns more. The owner judges it on the phone, in place of a second G1 (the owner's decision, 2026-12-14).

BUILD (decided in the plan, the PRD first; these are the leads):
- **Too easy.** The bot tournament (`sim/reports/bot-tournament.csv`, Phase 9) shows it: 5 of the 7 bots close every deal with every personality, even `honest`, which takes the first price without haggling. It loses money on average, but never a deal, so nothing a player does ends a haggle badly.
- **Random.** The player has nothing to judge a price against, so a profit or a loss on the deal card arrives without a visible cause. Give the player an anchor before they offer, such as what the item is roughly worth, and make each round's line say why the customer moved (DR10), without ever showing or hinting the walk-away price (DR7).
- **Unclear on first play.** Who is buying, who is selling, and what a good deal is: a few first-time hints on the first customers, pulled forward from Phase 22; and a visible goal for the day, pulled forward in a small form from Phase 19.
- **One item.** Every customer brings the same brass lamp. *Added by the owner (2026-12-14):* 4–5 more everyday items, plain (no clues or fakes), pulled forward from Phase 15.

OUT OF SCOPE: The stall, the auction, clues, fakes and Inspect, sound, new art, the voice picker and Settings (Phases 14–23); a save-format change beyond what a new rule needs.

EDGE CASES: From the plan; at least HE-3 (the call-back and "Last price?") and every rule the tuning touches.

TESTS: The bot tournament re-run, with DR11 still holding and the stakes check the plan sets; the haggle lab's weeks; the golden replays re-recorded where a rule changes, each change explained.

READS: PRD §7.2, F1–F3, §12.3; LLD's haggle and haggle-screen parts; DESIGN for the haggle screen and hints; `sim/reports/bot-tournament.csv`; EDGE-CASES for the haggle.

DONE WHEN (approved by the owner with the plan, 2026-12-14):
1. PRODUCT — Each rule the rework changes or adds is in the PRD first, with its why: the condition and market price in the haggle, the walk-away spread (DR6), the stakes rule, the first-time hints, the goal bar, who's here and who's next, and the new items; DESIGN has the screen's changes; PRD's data table has the two new saved fields → the doc changes.
2. TESTS — `./gradlew check` passes, and the bot tournament shows DR11 holding and no habit but `honest` and `last-price-first` closing every deal with every personality → its report.
3. USER — Screenshots of a seller's and a buyer's haggle with the condition and market price, the first hints, a deal card against the market price, and the goal bar, at M and XL text, answered against DESIGN §10 → the screenshots.
4. USER — The owner plays it fresh on the phone (storage cleared) and says whether it's still random, too easy or unclear → the owner's word in chat. It stands in for G1's re-test (2026-12-14).

ASK FIRST IF: The rework needs more than about 5 sessions; a fix would show or hint the walk-away price (DR7); DR11 can't hold together with the stakes.

DEPENDS ON: Phase 12.

PLAN MODE: Yes: it changes the haggle's rules, so the PRD changes first.

PROGRESS:
- **The plan, approved by the owner (2026-12-14),** with the 4–5 new items added. About 5 sessions. It starts on its own branch, cut from `main` once Phase 12 is merged.
  1. **The docs first.** PRD: the condition and market price in the haggle (F2, and F4 until Inspect arrives); DR6's spread; a stakes rule beside DR11; the first-time hints (pulled from Phase 22); the goal bar fed by haggled profit (pulled from Phase 19); who's here and who's next; the new items; the data table's two new saved fields (goal progress, hints seen). DESIGN: the haggle screen's value row, the hint, the goal bar and the deal card's market line.
  2. **The rules** (`logic`): each walk-away price drawn up to 10% either side of the personality's usual share of the item's worth, seeded per visit and fixed when the haggle starts (DR6); never below DR9's floor. The market price (the item's worth in its condition) in the haggle's view; DR7 still hides the walk-away. Goal progress and hints seen in the save.
  3. **The tuning:** the haggle lab and the bot tournament, until a deal is no longer certain: stalling and insults make customers walk more often. A new test beside DR11's: no habit but `honest` and `last-price-first` closes every deal with every personality.
  4. **The screen** (`core`): the condition and market price; "a seller with a lamp" or "a buyer for your lamp" on arrival, and who's next on the deal card; the first-time hints, each once; the goal bar; the deal card against the market price ("₹140 below market").
  5. **The items and the lines:** 4–5 plain everyday items with base and scrap values, and every new line in all three voices.
  6. **The proof:** `check`; the tournament's report; the golden replays re-recorded, each change explained; screenshots at M and XL on the emulator; then the release build on the owner's phone, played fresh, for the owner's verdict (DONE WHEN 4).
- **Started 2026-12-14** on branch `phase-12a-haggle-rework`, cut from `phase-12-g1` at `4155242`: Phase 12 is in `main` (PR #21), and the plan's commit is in PR #22.
- **Corrected while reading the code:** the save already holds both fields the plan called new. `PlayerState.goalProgress` and `GameState.hintsSeen` have been saved since Phase 6, unused; the data table now names them.
- **Changed while building item 2:** the save gains one field after all, each deal's `marketPrice`: the deal result compares the price with it, and a sold item's condition leaves the godown with it. It joins format 1 in place, as the plan's save-format rule says until Phase 30 (TRD §4.5), and `saves/v1.json` is made again from this build. So a G1 save doesn't load in this build: on the owner's phone it would start a new game, with the "Couldn't read your save" banner, which the rule allows, and DONE WHEN 4 clears storage first anyway. *I first raised it to format 2 with a migration, against that rule; it's undone, and no migration code remains.*
- **Found while reading the code, and why the haggle felt random:** this build's only item, the brass lamp, comes in conditions 2–5, so it's worth ₹490–₹700 (`tuning.conditionBp`), and nothing on screen said which. The next customer is drawn only when the previous result is dismissed (`NewGame.serveNext`), so showing who's next means drawing them when the haggle ends.
- **Item 1 done (2026-12-14): the docs first.** PRD: F2 (what it's worth, who's here and who's next, first-time hints; AC2, AC5, AC11–AC13; a "Does not"), DR6's spread, DR11a, F4's early items, F7's bar on the haggle screen, F1's early hints, the data table, and the change log. DESIGN: the goal bar's place, hints as a Banner, and the haggle screen after G1. LLD §2.4: DR6's spread and DR11a.
- **Item 2 done (2026-12-14): the rules** (`logic`).
  - **DR6's spread:** `VisitFactory` draws each walk-away price up to `walkAwaySpreadBp` (1,000 bp of the worth) either side of the personality's usual share, one draw a visit, always taken; DR9's floor still holds.
  - **What it's worth:** `HaggleView.marketPrice`, each `DealRecord.marketPrice`, and `DealResult.marketGain`.
  - **Who's next:** the next customer is drawn as a haggle ends and waits (`NewGame.queueNext`); the result names them (`HaggleStep.next`); Continue serves exactly them. The save's invariants require exactly one waiting customer while a result shows.
  - **The goal bar:** `player.Goal` and `GoalView`: Periyappa's ₹5,000 head start at a new game; only a sale's profit fills it. `tuning.goal` holds ₹25,000 and 2,000 bp.
  - **The hints:** `records.Hints` picks one per moment, in order: buying and patience on a haggle, selling on the first sale, the goal on the first deal result, none on a Lesson. `game.records().dismissHint` saves "Got it", and the Replay files say `got-it`. Their lines, `LineId.HINT_*`, are in `strings.csv` in all three voices, a new `hint` family beside `reputation`.
  - **Proof:** `./gradlew check` passes. New tests: `GoalTest`, `FirstTimeHintsTest`, `DealAgainstTheMarketTest`, the who's-next test in `CustomerChainTest`, the spread's in `Dr06WalkAwayFixedAtStartTest` and `VisitFactoryTest`, `aResultWithNobodyWaiting_isUnreadable` (failing without its rule first), and the tuning's limits in `tools`. The bot tournament: DR11 still holds with the spread.
  - **The golden replays, recorded again:** each customer's moves are kept, and an offer the new prices refuse moved to the nearest one allowed (5 a file); "Got it" on each hint. Seed 11 no longer meets a lowballed collector; seed 12 still does, so the two together keep every case the header names.
  - **Seen while proving it:** "Last price?" then Accept loses money on most sales (7 of 8 in one run of seed 7), so careless play already costs money. Item 3 decides how much it costs the deal.
  - **On the emulator** (`Medium_Phone_API_36.1`, the debug build, a first-ever open; 2026-12-14): it launched (`Status: ok`) into the first seller. Then:
    - Two sellers ended in deals and one in "No deal" after Walk away, with Continue serving the next customer each time; then a busy shopper's sale.
    - The save showed one customer waiting while each result showed, and none during a haggle. Each deal saved its market price (₹490 for a condition-2 lamp).
    - The two condition-2 sellers both drew ₹310: the same ₹10 step by chance, since the condition-5 seller after them drew ₹400.
    - The sale lost ₹95 against what the lamp cost, and the goal bar stayed at the ₹5,000 head start.
    - A force-stop at a result brought back the same Lesson with the same customer waiting; one mid-haggle brought back the same offers and patience.
    - The crash buffer stayed empty.
  - **For item 4:** after a relaunch at a result, the card shows over an empty stall: the customer and item behind it are gone. `core` is unchanged by item 2, so this is how `main` behaves too. Item 4's result card, with "Next:", is where it gets fixed.
- **Item 3 done (2026-12-14): the tuning** (content, with one rule fix).
  - **Why deals were certain:** a customer never walks while the offer meets their line (DR8), and every personality opened 60–150% above its line, so the −25% chip already met it. Tuning content alone was enough (LLD §2.4).
  - **The numbers** (`content/customers.json`):
    - The rushed buyer opens 8% below his limit (`buyOpenBelowBp` 2,500 → 800) and takes one counter (`patienceStart` 2 → 1). Asking him 10% more loses him; "Last price?" or a small nudge sells. His hurry (`hurryMood`) only acts from a second round, so it waits until his patience is raised again.
    - The tough bargainer asks 25% above his limit (`markupBp` 6,000 → 2,500), so a −25% opening falls short and creeping wears out his patience. K13 resolved.
  - **The tournament:** DR11 still holds, and DR11a holds. `creeper` closes 50% of deals with the tough bargainer; `creeper`, `splitter` and `impatient` close none with the rushed buyer, and `last-price-first` makes the most from him. The report is refreshed, and `sim:run` now prints DR11a and exits 1 if it fails.
  - **A rule fix it exposed (F2 AC8):** a busy shopper asked too much walked with "he ran out of patience. Bigger moves close a deal sooner", the wrong advice. Now patience running out on a first offer or an insult gives the "start nearer their price" Lesson; creeping and slow moves keep "bigger moves". Two DR8 tests pinned the old Lesson for a first offer at one patience; their DR8 checks are unchanged, and only the expected Lesson moved.
  - **Tests:** `sim.Dr11aCarelessPlayCanLoseTest` (failed on the old numbers, passes now); two in `PersonalitiesTest` (the busy shopper's one counter, and creeping keeps "bigger moves"). `./gradlew check` passes; the haggle lab's tests pass unchanged.
  - **The golden replays, recorded again:** both files' customers, and each one's deal or walk-away, are as before. Each busy shopper gets one offer within his price (3 customers); one offer the tough bargainer now refuses moved to ₹540, then was dropped, because it closed the deal before seed 11's walk-away and call-back. Each file's header says so.
  - **On the emulator** (`Medium_Phone_API_36.1`, the debug build, a fresh install): after five customers taken at their price, a busy shopper offered ₹500 with one patience. The +10% chip sent ₹550, and he left with "Lesson: asking that much cost him patience and mood. Start nearer his price." The crash buffer stayed empty.
  - **For item 4:** the slider starts at +25% ("Your offer ₹625" against his ₹500), so tapping Offer at once always loses a busy shopper. Item 4 decides where it starts for a customer with one patience.
- **Item 4 done (2026-12-14): the screen** (`core`).
  - **What it's worth:** the goods come right after the customer, before the speech line: the item, "Good condition, market price ₹560", and the tag. With the goal bar, the market price fell under the panel at M when the speech came first (DESIGN, "The goods first").
  - **Who's here and who's next:** "Walk-in seller, selling to you" under the face, wrapping at XL; "Next: Busy shopper, buying" on each deal and Lesson card. `logic.haggle.NextCustomer` became `NextCustomerView`, so the dependency guard lets `core` name it.
  - **The deal card against the market:** "₹140 below market" in the profit colour, "above market" in the loss colour, "at the market price" when equal (`Cards.marketLine`).
  - **The goal bar:** `ui.GoalBar` under the top bar, "Shop: ₹5,000 of ₹25,000" over an 8 dp track.
  - **The hints:** a Banner with "Got it" at the top of the haggle's middle, so it scrolls with it. At XL on 316 dp, a hint above the middle was taller than the room left above the panel, and its "Got it" sat under the panel (`shots/p12a-xl316-hint.png` before the move; DESIGN row 10 changed first). On a result the hint is a line on the card, and Continue dismisses it with the card, so a card keeps one action (PRD F2, DESIGN row 10, LLD's hints row; `HaggleCommands.continueToNext` saves it as seen).
  - **The slider for a one-patience customer** starts next to their price, so Offer straight away closes the deal; any other customer's start is unchanged (DESIGN §2.7, item 3). It answers item 3's note.
  - **The content:** 15 `ui_` lines; `ui_worth` is "{condition}, market price {price}", a comma because the font has no middle dot. `LongestFills` gains `{customer}`, `{condition}`, `{progress}` and `{target}`, so the text test and the validator fill them with their longest values. The validator: 137 lines, 0 errors, 0 warnings.
  - **Tests:** `HaggleWordsTest` (new: the who line, the worth line, every condition word, the goal's words); `CardsTest` (the market line, who's next); `HaggleFlowTest` (Got it, the one-patience start); `FirstTimeHintsTest` (Continue dismisses a result's hint, failing first); `LongestFillsTest` (the new placeholders, failing first). `./gradlew check` passes.
  - **On the emulator** (`Medium_Phone_API_36.1`, the debug build, fresh installs; 2026-12-14; the crash buffer empty throughout):
    - **M text:** a seller's haggle with the first hint (`shots/p12a-m-seller-hint.png`), the second (`…-hint2.png`) and none (`p12a-m-seller.png`); the deal card with "₹140 above market", "Next: Smooth talker, selling" and the goal hint (`p12a-m-deal-card.png`), after which Continue brought the smooth talker and the save's `hintsSeen` held all three (these three taken again with the final build, the hint in the middle); a collector's wrapped who line (`p12a-m-collector.png`); a Lesson card with who's next (`p12a-m-lesson-card.png`); a buyer's haggle with the selling hint (`p12a-m-buyer-hint.png`, `p12a-m-buyer.png`): a one-patience busy shopper, the slider at ₹660 against his ₹655, and Offer at once sold (`p12a-m-sale-card.png`: "−₹230 loss", "₹40 below market").
    - **XL text on 316 dp** (`font_scale 1.4`, `wm density 546`): a haggle (`p12a-xl316-seller.png`, `…-seller-goods.png` scrolled), the sale card (`p12a-xl316-sale-card.png`). After the hint moved: the first hint scrolled to its "Got it" (`p12a-xl316-hint-scrolled.png`), the second hint after it (`p12a-xl316-hint2.png`), and the deal card with the goal hint, all of it on screen (`p12a-xl316-deal-card.png`). Settings put back: `font_scale 1.0`, density reset.
    - **The zoom test:** the goal caption, the bar's ends and the offer price are sharp at 4×.
    - **A relaunch at a result** (item 2's note): the card says what was traded and who's next, over an empty stall (`p12a-m-relaunch-at-result.png`). Logged as K21.
  - **What it costs, seen on the screen:** at M the speech line and the history now start under the goods, so a long haggle scrolls sooner; at XL on 316 dp the panel leaves the middle about a fifth of the screen, and a hint fills it until "Got it". The selling hint ("start above the market price") also shows when the first buyer is a busy shopper, whose one patience makes a high start lose him; the Lesson then says why.
- **Item 5 done (2026-12-14): the items and the lines** (content).
  - **Five plain items** beside the lamp, none a brand, coin, idol or temple piece (F4 AC3): a steel tiffin box (₹400, scrap ₹90, conditions 1–5), a wooden spice box (₹500, ₹50, 2–5), a copper water pot (₹900, ₹300, 2–5), a wind-up wall clock (₹1,100, ₹100, 1–5) and an old table radio (₹1,200, ₹150, 1–4). Two new categories, kitchen and home; the antique collector still loves only brass. PRD F4 names them.
  - **The first seller's price fits the starting cash** (F1), now that he can bring any item: `FirstSellerFitsTheCashTest`, over 1,000 seeds per item. It failed first, with the radio at ₹2,000 (seed 46 asked ₹2,510 against ₹2,500); at ₹1,200 it passes.
  - **The lines:** each item's and category's name (English only, as the validator requires), and the seller's opening line, which said "Pure brass, boss" in all three voices: now "Good piece, boss. {price} only." / "Nalla piece, boss. {price} dhaan." / "Badhiya cheez hai, boss. {price} mein de dunga/dungi." The Hinglish line waits for Phase 2's native reader, like the rest. The validator: 144 lines, 0 errors, 0 warnings.
  - **The tournament,** now over all six items: DR11 and DR11a still hold; the report is refreshed.
  - **The golden replays, recorded again** with a throwaway recorder (not committed): each offer keeps its share of the price on the table. With dearer items the player runs short of cash, so where a buy can't be paid for, that customer is a walk-away instead (seed 11's customer 5, seed 12's customer 6), and the customers after follow from there. Seed 12's chips went with it, so its last customer takes a −25% chip. Both still have "Last price?", chips, offers, walk-aways, call-backs, bohni and each "Got it"; seed 12 keeps its lowballed collector. Each file's header says so.
  - **Three tests that assumed the lamp:** `HaggleLabTest`'s week without the rushed buyer is seed 10's now (K16 updated); `SaveLoaderTest`'s seed 42 brings a ₹305 tiffin box, and its unknown-item check now renames whatever item the save holds, and checks that it did; DR22's collector test looks for a collector selling something they love, since the rule is about that and not every item is brass now. No check was loosened.
  - **On the emulator** (`Medium_Phone_API_36.1`, the debug build, a fresh install, M text): the first seller brought a steel tiffin box, "Good condition, market price ₹320", "Good piece, boss. ₹390 only." (`shots/p12a-m-item-tiffin.png`); a busy shopper bought it, "₹15 below market" (`p12a-m-item-tiffin-sold.png`); then a collector's brass lamp and a walk-in seller's copper water pot, "market price ₹720" (`p12a-m-item-copper.png`). The crash buffer stayed empty.
- **Item 6, the proof** (2026-12-14), DONE WHEN by DONE WHEN:
  1. **PRODUCT: PASS.** Each rule is in the PRD with its why: F2 (what it's worth, who's here and next, hints; AC2, AC5, AC11–AC13), DR6's spread, DR11a, F4's six items (item 5), F7's bar, F1's early hints, the data table and the change log. DESIGN has the screen's changes (the goal bar, hints at the top of the middle, the goods first, the result card's hint line); LLD §2.4 has DR6's spread, DR11a and the hints row.
  2. **TESTS: PASS.** `./gradlew check` passes (the pre-push hook, at `c64b108`). The tournament, over all six items: "DR11 holds: every bot loses to at least one personality, and none is best against all." and "DR11a holds: only honest and last-price-first close every deal."; `sim/reports/bot-tournament.csv` is refreshed. The golden replays are recorded again in items 2, 3 and 5, each change in its file's header.
  3. **USER: PASS** on the emulator (`Medium_Phone_API_36.1`), every screenshot in `shots/`:
     - **M text:** a seller's haggle with the first hint (`p12a-m-seller-hint.png`), the second (`…-hint2.png`) and with a new item (`p12a-m-item-tiffin.png`, `p12a-m-item-copper.png`); a buyer's haggle with the selling hint (`p12a-m-buyer-hint.png`); deal cards against the market with the goal hint (`p12a-m-deal-card.png`) and after a sale (`p12a-m-item-tiffin-sold.png`, `p12a-m-sale-card.png`); a Lesson card with who's next (`p12a-m-lesson-card.png`).
     - **XL text on 316 dp:** a seller's haggle (`p12a-xl316-seller.png`, `…-seller-goods.png`); the first hint, scrolled to its "Got it" (`p12a-xl316-hint-scrolled.png`), and the second (`p12a-xl316-hint2.png`); a buyer's haggle with the selling hint (`p12a-xl316-buyer-hint.png`, `…-buyer-hint-scrolled.png`) and its goods, "Like new, market price ₹900", "She offers ₹585" (`p12a-xl316-buyer-goods.png`); the deal card with the goal hint (`p12a-xl316-deal-card.png`) and a sale card (`p12a-xl316-sale-card.png`). Settings put back afterwards.
     - **DESIGN §10, every answer yes:** (1) gaps from the scale: the goal bar's S8, the hint's BETWEEN; (2) sizes from the scale: the goal and the who line in caption, the hint in body; (3) one marigold element: Offer on the haggle, Continue on a card, with the panel under the scrim; (4) all text left-aligned, the who line wrapping left at XL; (5) the face with its word, and every figure with its word ("₹70 above market", "−₹85 loss"); (6) ₹, Indian grouping, tabular figures; (7) Rozha One only for the speech line; (8) nothing under the bars; (9) "Got it" is a text button, 48 dp; (10) the goal bar R4, the banner and cards as before; (11) no new shadow or border: the goal bar is a fill on a track; (12) nothing clipped at XL on 316 dp, now that a hint scrolls with the middle; (13) no em dash, "Oops", "Please" or "Successfully", and the only exclamation mark is dialogue ("Bohni, boss!"); (14) none of §1's patterns; (15) the price tag on every haggle; (16) the zoom test: the goal caption, the bar's ends and the offer price are sharp at 4×.
     - **The release build** (R8, signed with the upload key, `3a44b429…`; only the app-private permission): installed on the emulator, played fresh to a deal with the goal hint and who's next (`p12a-release-deal-card.png`), an empty crash buffer, then uninstalled.
  4. **USER: PASS** (2026-12-14). The phone wasn't seen over USB, so the owner installed the release APK (`android/build/outputs/apk/release/android-release.apk`) on it themselves, with the old G1 install removed first, and played it fresh. Their word in chat: *"played it, feels clear now, not random; proceed next phase"*. They didn't say whether it's still too easy; the tournament's DR11a (DONE WHEN 2) is the evidence there, and G2 is the next measure.
  - **Seen while proving it,** for the owner's play: taking the first seller's price costs a lot now. In one release run the first seller asked ₹1,520 for an old table radio worth ₹1,080, and the deal card said "₹440 above market", leaving ₹980. That's DR11a working, and the market price on screen is the warning. At XL on 316 dp the middle is about a sixth of the screen, so the goods and a hint need scrolling; DV-2's rest is Phase 23's.
- **Left:** nothing. Phase 12a is DONE (2026-12-14).

---

# M2 — Every v1 feature

## Phase 13 — Saves that survive anything

STATUS: DONE

GOAL: A damaged, unreadable, newer or half-written save never costs the player more than it must, and every case shows its card. A full phone shows a lasting banner while play goes on.

BUILD:
- **Backups:** `bak1` and `bak2`, rotated at day end, and at load only when the file changed (SV-8).
- **`Invariants` and `Repairs`:** repair before reject (SV-3).
- **A newer save is blocked**, judged by `formatVersion`, `writtenBy` or content this build doesn't know (SV-7). Its card offers Update on Play and Write to us.
- **The loading marker**, so a crash during load starts from `bak1` next time (SV-6).
- **Storage full:** a lasting banner, "Couldn't save. Phone storage is full. Free up some space and the game will save again." (SV-5)
- **Launch routing follows the save file** (SV-9).
- **The launch cards:** Restored your backup; Couldn't read any save, with Report prefilled with "lost progress"; Newer save, blocking play; Welcome back from an Android restore.
- The desktop build replaces the save file through `PlatformServices` (SV-4).

OUT OF SCOPE: Auto Backup's rules (Phase 25); Start over (Phase 25); migrations beyond the v1 fixture's scaffolding.

EDGE CASES: SV-3, SV-4 (desktop), SV-5, SV-6, SV-7, SV-8, SV-9, CL-3 (the card's date is fixed English).

TESTS:
- **CODE:** a fixture for every boundary state loads (SV-3); the v1 fixture loads and its values compare.
- **INTEGRATION:**
  - a damaged `game.json`; all three files damaged; a newer `writtenBy`; the marker present; ENOSPC
  - each through real files, with `FaultySaveFiles`
- **USER:** the four launch cards and the banner, through fixtures.

READS: TRD §4.5, §4.10, §6; PRD F15, §6 (overlays); APP-FLOW §1.3; LLD §4; EDGE-CASES SV-3 to SV-9, §7 (storage full).

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, listing the repair fixtures.
2. INTEGRATION — damaged `game.json` → the backup loads, with its card. All three damaged → the files move to `broken/`, and a new game starts, with its card. Newer `writtenBy` → the block card, the files untouched, the same hash before and after. The marker → loads from `bak1` → the test report.
3. INTEGRATION — on the emulator, fill storage with `fallocate` (EDGE-CASES §7) and play: the banner shows and the last good save stays intact. Free the space: the next commit clears the banner → screenshots, and `df` before and after.
4. USER — the four launch cards and the banner, at M and at XL on 316 dp → screenshots; all 16 answers yes.
5. PRODUCT — F15 AC2, AC3, AC4 and AC7 → each checked, noted in PROGRESS.

ASK FIRST IF: The save needs fields beyond TRD §4.5 and LLD L-5.

DEPENDS ON: Phase 12a (G1 didn't pass; the owner chose to go on after one rework, 2026-12-14); Phase 6.

PLAN MODE: Yes: the player's saved data.

PROGRESS:
- **The plan** (approved by the owner 2026-12-14, with three decisions):
  - **Restore detection:** a marker in Android's no-backup folder, which Auto Backup never copies. A good save without the marker came from a restore: "Welcome back" shows once, then the marker is written. The owner's phone sees it once, the first time it runs this build.
  - **"Couldn't read any save":** the card, the broken files kept and the reason "lost progress" now; its Report button arrives with Report a problem in Phase 25. The loading marker's crash note waits for Phase 25's crash notes too.
  - **The branch:** cut from `main` after PR #23 merged Phase 12a.
  - **Also in the plan:** there's no day end until Phase 14, so this phase builds the rotation and runs it at load only, and Phase 14 runs it at each day end. "Write to us" opens the email app with the game's contact address (CR12), the first time the app carries it. The Welcome back card's date is `stats.lastPlayedEpochDay`, which nothing updates today: the phase updates it at each launch. No new save field, so ASK FIRST isn't met.
  - **Items,** each a commit:
    1. **The docs first:** TRD §4.10 and §5.3 (the marker's contents, the no-backup marker, a replaced save kept in `broken/`, Write to us), APP-FLOW §1.3, PRD §6's cards; Phase 14's build list gains the day-end rotation, Phase 25's the card's Report button.
    2. **Repair before reject (SV-3), in `logic`:** `Repairs` beside `Invariants`. A reservation held by a customer who has left is cleared; a buyer haggling or waiting whose item is free is given it again; a fully repaid loan becomes null; an id counter behind the ids in use is raised. Legal edges (₹0, reputation 0, an empty godown) load as they are. A fixture and a test for each; the v1 fixture compared value by value.
    3. **The load in order, in `logic`:** the marker, then the save, `bak1`, `bak2`; a newer one at any step blocks, untouched (SV-7); all three damaged go to `broken/` and a new game starts; a save a backup replaced goes to `broken/` too. The outcome says which file loaded and its time. Tests over `MemorySaveFiles`.
    4. **The files, in `core`:** the loading marker (written before the load, holding the file being loaded; cleared after the first frame; SV-6); the rotation, `bak2 ← bak1 ← game`, each through a temp file and a rename, at load only when the save differs from `bak1` (SV-8), never deleting to make room; the desktop's replace for each (SV-4). Integration tests through real files with `FaultySaveFiles`: a damaged save, all three, a newer `writtenBy` (the files' hashes the same before and after), the marker, ENOSPC.
    5. **Launch routing and the cards, in `core`:** routing from the load's outcome alone (SV-9); Restored your backup from <date>; Couldn't read your save or its backups; the newer save with Update on Play and Write to us; Welcome back after a restore. Dates in one fixed English format (CL-3).
    6. **The proof:** `check`; the storage fill on the emulator (DONE WHEN 3); the cards and the banner at M and XL on 316 dp (DONE WHEN 4); F15 AC2, AC3, AC4 and AC7 (DONE WHEN 5).
- **Item 1, the docs** (2026-12-14): TRD §4.10 (the two markers; step 0's marker names the file being loaded; step 2's time format and the replaced save kept in `broken/`; a newer backup blocks too; step 5, a restore; the rotation never deletes to make room) and §5.3 (Write to us); APP-FLOW §1.3; LLD §4.1's rows; PRD §6's card, the data table's launch-markers row and the change log; Phase 14 gains the day-end rotation, Phase 25 the card's Report button and a crash note while loading.
- **Item 2, repair before reject** (2026-12-14): `persist.Repairs` runs after the decode and before `Invariants`, and a load it changed is `REPAIRED`, its notes kept for a report (the player sees nothing, LLD §4.1). It releases a reservation held by anyone but a buyer haggling or waiting for that item; gives a buyer haggling or waiting their item when it's free; and raises an id counter behind the ids in use. `Game.resume` takes any outcome with a game in it (`LoadOutcome.hasGame`). Tests: `RepairsTest`, 7, each repair from a v1-fixture variant, a repaired save playing on, and ₹0 cash with reputation 0 loading untouched; `SaveCodecTest` already compares the v1 fixture value by value.
  - **Changed in the old tests, by the plan's rule:** three cases `SaveLoaderTest` held unreadable (a reservation left behind, a waiting buyer holding nothing, an id counter of 1) are repaired now, and moved to `RepairsTest`, which checks the repaired values. What can't be repaired stays refused there: a buyer wanting an item that's gone, an item on a display that doesn't exist yet, an id used twice, broken owed results.
  - **Not repairable yet:** the plan's "fully repaid loan" repair has nothing to fix until the loan exists, so it moved to Phase 20; a display slot past the count arrives with the display, Phase 14.
- **Item 3, the load in order** (2026-12-14): `SaveLoader` tries the save, `bak1`, then `bak2`, writing the loading marker (`SaveFiles.beginLoad`) before each. A launch that finds the marker (`interruptedLoad`) starts after the file it names, which counts as failed. A newer file at any step blocks with nothing moved. The files that failed go to `broken/` only once a later one loads, or all have failed. A backup that loads is `RESTORED_FROM_BACKUP`, with the file and its last write (`writtenAtMs`) for the card, and each failure in the report's problem; a backup that needed a repair is still restored. A missing save with a backup restores the backup. A marker that can't be written (a full disk) doesn't stop the load. The game shell resumes a restored backup, and no longer moves files itself. Tests: `LoadOrderTest`, 13, over `MemorySaveFiles`, which now keeps the marker, what began and what went to `broken/`.
  - **Half-finished, on purpose:** `core`'s `FileSaveFiles` answers the marker as absent and writes none; item 4 makes it real, with the rotation.
- **Item 4, the files** (2026-12-14):
  - **The marker:** `FileSaveFiles` writes `files/save/loading` with the slot's name before each try (no fsync: a lost marker only means the next launch tries the same file), reads it back (an unreadable one means `game`), and `endLoad()` deletes it after the game's first frame.
  - **The rotation:** `SaveDisk.rotateBackups(onlyIfChanged)` copies `bak1` to `bak2`, then the save to `bak1`, each through a `.tmp` beside it, synced and renamed. A failed copy throws and leaves the older backups as they were; nothing is deleted to make room. `SaveWriter` now keeps one ordered queue, so a rotation runs after the commits before it and before the ones after it, and a new commit still replaces only a commit waiting at the end.
  - **Wired in:** after a `LOADED` or `REPAIRED` load the game asks for a rotation only if the save differs from `bak1` (SV-8), and logs the result.
  - **Found on the emulator and fixed (a decision, now in TRD §4.10 step 2):** a restored backup wasn't written as the save, so every later launch restored the same backup again and would have shown the card again. `Game.resume` now commits a restored game at once. `GameTest.aRestoredBackupIsSavedAtOnce_aLoadedSaveIsNot` failed first.
  - **Tests:** `BackupRotationTest` (8), `LoadFromDiskTest` (6: real files, with `FaultySaveFiles` failing a marker write with ENOSPC or a move), and 3 more in `FileSaveFilesTest`. `FaultySaveFiles` lives in `core`'s tests, as it wraps the real files; LLD's helpers row says so.
  - **On the emulator** (`Medium_Phone_API_36.1`, the debug build): with `bak1` and no save, launch 1 restored `bak1`, wrote it as `game.json` and cleared the marker. Launch 2 loaded the save and logged `backups unchanged: the save is bak1's` (`shots/p13-item4-second-launch.png`). After Continue, launch 3 logged `backups rotated`: `bak2` held the old `bak1` (6,045 bytes), `bak1` equalled the save (5,865 bytes), with no `.tmp` and no marker left. The crash buffer stayed empty.
- **Item 5, launch routing and the cards** (2026-12-14):
  - **Routing (SV-9):** `core.app.LaunchRouter` picks what shows first from the load's outcome and the `seen-save` marker alone: a newer save blocks; a restored backup says so, then Welcome back if the marker was missing; every copy unreadable says a new game started; a first launch shows nothing. `LaunchRouterTest` (5).
  - **The marker:** `core.persist.SeenSaveMarker`, an empty file in `PlatformServices.noBackupDir()` (Android's `getNoBackupFilesDir()`; a folder beside the save on the desktop), written by every launch that has a game. `SeenSaveMarkerTest` (2).
  - **The cards:** `LaunchCards` (title, one line, Continue, which back takes too). `ModalQueue.launch` puts them before anything a screen shows; once the last is gone the top screen shows its own card again, so a deal card the backup owes comes after them. A rebuild shows the ones not yet dismissed again. The old "couldn't read" banner, and `HaggleScreen.inform`, are gone.
  - **The newer-save block:** Update on Play (`market://`, then the https listing, then a card with the link) and Write to us (`PlatformServices.composeEmail`, `ACTION_SENDTO`; with no email app, a card with the address, CR12's). Back takes the card's own safe choice: the block leaves the game, an address card comes back to the block. "Close the game" is gone; back still leaves.
  - **Dates (CL-3):** `Dates.formatTime`, "14 Dec 2026, 9:40 pm", and `{time}` and `{date}` in `LongestFills`, so the validator measures the cards at their longest. A launch on a later day sets the last day played and counts a day played; a clock set back changes neither (`GameTest`).
  - **Decisions written down:** TRD §4.10 step 5 (the day played) and §5.3 (Write to us carries what the loader found, not only `writtenBy`); APP-FLOW §1.7's newer-save row; LLD's `composeEmail` and `noBackupDir`.
  - **On the emulator** (debug build, M text): a damaged save with a good `bak1` and no marker showed Backup restored ("from 14 Dec 2026, 6:54 pm"), then Welcome back ("from 26 Nov 2026"), then the backup's own deal card; `game.json` was written, the damaged one went to `broken/`, and `no_backup/seen-save` appeared, empty (`shots/p13-card-restored-m.png`, `p13-card-welcome-back-m.png`, `p13-after-launch-cards-m.png`). A plain relaunch showed no card. All three damaged: New game started, all three in `broken/` (`p13-card-unreadable-m.png`). A newer `writtenBy` (999): the block with both buttons (`p13-card-newer-save-m.png`), the save's SHA-256 the same before and after. Update on Play opened the Play Store; Write to us opened Gmail (nothing sent). With Gmail disabled for the test and enabled again after, Write to us showed the address card (`p13-card-no-email-m.png`), and back came back to the block; back on the block left the game. The crash buffer stayed empty.
- **Item 6, the proof** (2026-12-14), DONE WHEN by DONE WHEN. On the emulator only (`Medium_Phone_API_36.1`, the debug build); no real phone:
  1. **CODE: PASS.** `./gradlew --offline check --rerun-tasks` → `BUILD SUCCESSFUL`, every test run afresh. The repair fixtures, each the v1 save with one change: `RepairsTest > aReservationHeldByACustomerWhoLeft_isReleased_andTheWaitingBuyerGetsTheItem()`, `aWaitingBuyerWhoseItemIsFree_isGivenItAgain()`, `anIdCounterBehindTheIdsInUse_isRaisedPastThem()`, `aRepairedSave_playsOn()`, `whatCantBeRepaired_isStillRefused()`, `legalEdges_loadAsTheyAre()`, `aGoodSave_isLoaded_notRepaired()`, all PASSED.
  2. **INTEGRATION: PASS.** The test report: `LoadFromDiskTest` (6) on real files: `aDamagedSave_restoresBak1_andTheDamagedSaveIsKeptInBroken`, `allThreeDamaged_goToBroken_andANewGameStarts`, `aNewerWrittenBy_blocks_andEveryFileHashesTheSameAfter`, `theMarker_startsFromBak1`, and two with a disk that refuses (a marker it won't take, a file that won't move aside); `LoadOrderTest` (13), `LaunchRouterTest` (5), `BackupRotationTest` (8), `SeenSaveMarkerTest` (2), all PASSED. The cards that go with them are DONE WHEN 4's screenshots; on the emulator the newer save hashed `227e930d…` before and after (item 5).
  3. **INTEGRATION: PASS.** `df /data` before: 265,292 KB free. `fallocate` plus `dd` to 0 free; an offer showed "Couldn’t save. Phone storage is full. Free up some space and the game will save again." (`shots/p13-banner-storage-full-m.png`), `game.json` hashed `f1fa7d0e…` before and during, with only a partial `game.json.tmp` beside it. Freed: 265,296 KB free; the next commit landed (`ecbdc70b…`, 6,157 B, no `.tmp`) and the banner left (`shots/p13-banner-cleared-m.png`). Repeated after the banner fix below, at XL on 316 dp then M: the same, `f1fa7d0e…` intact while full, `da621d62…` (6,129 B) once freed, crash buffer empty.
  4. **USER: PASS,** after two fixes. Screenshots at M and at XL on 316 dp (`font_scale` 1.3, `wm density 546`; both put back): `shots/p13-card-restored-*`, `p13-card-welcome-back-*`, `p13-card-unreadable-*`, `p13-card-newer-save-*` with `p13-card-no-email-*` and `p13-card-no-play-xl-316`, `p13-after-launch-cards-*`, `p13-banner-storage-full-*` and `p13-banner-cleared-m`. DESIGN §10, all 16 yes: 1 every gap is the scale's (the cards are `ModalCard`, the banner `Banner`, its row `Space.BETWEEN`); 2 `title` and `body` only; 3 one marigold, Continue or Update on Play, and none on the banner, where Offer stays the one; 4 left-aligned, labels centred only in buttons; 5 behind the cards the face shows with its word, and no card carries a profit or loss; 6 the haggle's ₹2,890, ₹25,000; 7 Rozha One only for the speech line; 8 nothing under the bars; 9 Continue, Update on Play and Write to us are 48 dp, and stack at XL; 10 the card's 24, buttons' 8; 11 only the cards and the panel cast shadows; 12 nothing clipped at XL on 316 dp, after the fixes, though a date can wrap inside itself (K22); 13 no em dash, "Please" or exclamation mark in the new lines; 14 none of §1's patterns; 15 over a save mid-haggle the price tag and the counter show behind Backup restored and Welcome back (re-shot that way), behind New game started the counter shows, and the newer save is a block screen, not a game screen, on the game's ink and marigold (Phase 8's precedent); over a save that owes a result card the stall behind is bare, which is K21; 16 the zoom test at 4× on a card's title and its smallest line and on the banner: sharp, no notches or bleeding.
     - **Fixed, found at XL on 316 dp:** "Can’t open Google Play" didn't wrap and widened its card past the screen, so Close sat off the card: `ModalCard`'s title now wraps like its lines (DESIGN row 9). The storage-full banner sat above the scrolling middle and the panel covered its last line, which no scroll could reach (`shots/p13-banner-storage-full-xl-316.png` before the fix): it now sits at the top of the middle, above any hint, like the hints since Phase 12a, and the middle scrolls to it when it appears (DESIGN §2, "The error banner"). Re-shot: the whole line scrolls into view (`shots/p13-banner-storage-full-xl-316-scrolled.png`), and at M it looks as before. No other screen has a banner. No layout test can build the haggle screen without its fonts, so these were found and checked by hand.
  5. **PRODUCT: PASS.** F15 AC2: a commit is one file written beside the save and renamed over it, so a death leaves the round done once or not at all (`SaveWriterKillPointTest`, 4, a kill at each step; `GameThroughTheWriterTest`, 3); this phase keeps that for the backups (each copied through a temp file and renamed) and for a death while loading (the marker starts the next launch from the next copy). AC3: a damaged save loads the newest good backup and says "Couldn’t read your save; restored your backup from 14 Dec 2026, 7:10 pm." (`shots/p13-card-restored-m.png`). AC4: "Couldn’t save. Phone storage is full.", the last good save intact, and the next save tried and landed (DONE WHEN 3). AC7: a newer save is left untouched, the same hash before and after, and the card says the game needs an update (`shots/p13-card-newer-save-m.png`).
  - **Logged:** K22 (a date wraps inside itself at XL), K23 (`BannerColumn` and `Banner.Kind.INFO` unused); K21 now notes the launch cards.
- **Left:** nothing. Phase 13 is DONE (2026-12-14).

## Phase 13a — Refactor: doc check 5's code-health finding

STATUS: DONE

GOAL: Lift the launch out of `BazaarBossGame` before Phase 14 adds the stall to it. Nothing a player sees changes (*added by doc check 5, 2026-12-14; accepted by the owner the same day*).

BUILD:
- **`core.app.Launch`** takes what Phase 13 put in `BazaarBossGame`: the load (waiting for the writer, `SaveLoader`, the two markers), the launch cards still to show with their time and date, the rotation's log, and clearing the loading marker after the first frame. `BazaarBossGame` keeps the lifecycle, the stage, the router and the dev hook. It's 390 lines against the size guard's 500 (LLD §4.11), about 110 of them the launch; Phase 14 adds the stall's routing to it and Phase 22 the first launch, so the split would otherwise land inside a feature phase.

OUT OF SCOPE: anything a player sees; `HaggleScreen`'s size (K17).

EDGE CASES: None: nothing on screen changes. SV-6, SV-8 and SV-9 keep their tests.

TESTS: CODE: `LaunchRouterTest`, `LoadFromDiskTest`, `BackupRotationTest` and `SeenSaveMarkerTest` pass unchanged.

READS: LLD §1, §4.11; TRD §4.10.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. CODE — `BazaarBossGame` is under 300 lines, and in `core.app` only `Launch` names `SaveLoader` and `SeenSaveMarker` → `wc -l` and a grep.
3. USER — on the emulator, a damaged save with a good `bak1` still shows "Backup restored", then the backup's own card; a relaunch shows none → screenshots.

DEPENDS ON: Phase 13.

PLAN MODE: No.

PROGRESS:
- **Branch:** `phase-13a-launch`, cut from `main` at `96a33e1` (doc check 5 merged, PR #25). Started 2026-12-14.
- **The plan** (PLAN MODE No):
  1. **`core.app.Launch`** (package-private, final): constructed with the platform services and the process's writer. `load()` holds today's `BazaarBossGame.load()` after the writer is made: the wait, the pack, `SaveLoader`, the newer-save block, `SeenSaveMarker`, the cards from `LaunchRouter`, the sink, the game by outcome, the rotation and its log (`RotationLog` moves with it), the restored time and the welcome date, `notePlayed`, the marker, `warmUp`, the flow. It answers `pack()`, `flow()` (null while a newer save blocks) and `newerSaveFound()`; `showCards(styles, modals, after)` shows the cards not yet dismissed, each removing itself when done; `firstFrameDrawn()` clears the loading marker once (SV-6).
  2. **`BazaarBossGame`** keeps the lifecycle, the writer (for `pause()`'s drain and `DRAIN_MS`), the stage, the router, the back table and the dev hook; `create()` makes the writer, then the launch, and reads the pack and flow from it.
  3. **Docs:** LLD's package tree lists `Launch`, and its "wired by hand in one place" line names both.
  4. **Proof:** DONE WHEN 1–3; 3 on `Medium_Phone_API_36.1` with a debug build, using Phase 13's `stage.sh` way of putting a damaged save and a good `bak1` in place.
- **Done:**
  - **Items 1–3** (2026-12-14): `core.app.Launch` (172 lines) holds the load, the cards, the rotation's log and the loading marker, as planned. `BazaarBossGame` is 265 lines (was 390): `create()` makes the writer, then `new Launch(platform, writer).load()`, and reads `pack()` and `flow()`; `rebuild()` calls `launch.showCards(styles, modals, …)`; `render()` calls `launch.firstFrameDrawn()`, a boolean check after the first frame. LLD's package tree and its "wired by hand" line name `Launch`. `./gradlew check` passes, with `LaunchRouterTest`, `LoadFromDiskTest`, `BackupRotationTest` and `SeenSaveMarkerTest` unchanged.
  - **Item 4, the proof** (2026-12-14), on `Medium_Phone_API_36.1` with a debug build; no real phone:
    1. **PASS.** `./gradlew --offline check --rerun-tasks`: `BUILD SUCCESSFUL in 1m 33s`. The save tests all PASSED: `LoadOrderTest` 13, `BackupRotationTest` 8, `RepairsTest` 7, `LoadFromDiskTest` 6, `LaunchRouterTest` 5, `SeenSaveMarkerTest` 2. The pre-push checks passed on every push.
    2. **PASS.** `wc -l` gives `265 …/core/app/BazaarBossGame.java`; `grep -rln "SaveLoader\|SeenSaveMarker" core/src/main/java/…/core/app` lists only `Launch.java`.
    3. **PASS.** Phase 13's damaged `game.json` (its last bytes changed) and a good `bak1.json` owing a deal card, staged with the seen-save marker kept: `shots/p13a-backup-restored.png` shows "Backup restored … from 14 Dec 2026, 9:23 pm."; Continue, then `shots/p13a-backups-own-card.png` shows the backup's own "Deal done" card (Brass lamp, ₹570, "₹80 above market", "Next: Shrewd trader, buying"). The damaged copy went to `broken/`. Continue, then a cold relaunch (`LaunchState: COLD`): `shots/p13a-relaunch-no-card.png` shows the haggle with the shrewd trader and no card. The log says `backups rotated` (the rotation's log, moved into `Launch`); `files/save` has no loading marker after either launch; the crash buffer has nothing from the game.
  - **DESIGN §10:** no screen changed; the three screenshots match Phase 13's for the same states, so its 16 answers stand.
  - **The emulator:** the storage threshold was lowered to 1% for the install only and deleted after (`null`); font scale 1.0 and density 420 untouched; the two fixtures pushed are removed. Phase 13 left `mid.json` and `newer.json` in `/data/local/tmp`: harmless, removed the next time the emulator runs. A "System UI isn't responding" dialog right after boot was the emulator's own; Wait cleared it.
- **Left:** nothing.

## Phase 14 — The stall and the market day

STATUS: DONE

GOAL: The stall is home. A day brings 5–8 customers (sellers and buyers asking for what's on display), you choose whom to serve, the day ends to "Day N done", and "Start Day N+1" begins the next.

BUILD:
- **`day.DayState`** with its phases: morning, trading, evening.
- **`DayPlanner`:** 5–8 visits; buyers want displayed items; walk-in sellers bring items.
  - **Who comes over a week** (K16; *added by doc check 3, accepted by the owner 2026-12-13*): every personality at least once, women as well as men (PRD F3 AC3 [A]). Today's chain misses the rushed buyer in 12% of weeks, because the busy shopper only buys. Check it with `game.HaggleLab.week`, moved onto the day planner.
- **`stock.Display`:** slots, auto-display (F6 AC8), and taking items off display.
- **The stall screen:**
  - cash in Indian grouping, with the coin icon; reputation; the day number; display slots ("Empty"); waiting customers; mute
  - its three states; the morning has no auction yet
- **The evening:** "Day N done", with "Start Day N+1". A placeholder for the kanakku until Phase 19.
- **The backups rotate at each day end** (TRD §4.10; SV-8): Phase 13 built the rotation and runs it at load; the day end runs it after the day's last commit (*added by Phase 13's plan, 2026-12-14*).
- **The goal bar on the stall** (F6 AC1, F7): Phase 12a built it on the haggle screen until the stall existed (*doc check 5; accepted by the owner, 2026-12-14*).
- **The save's error banner on the stall too** (SV-5; DESIGN row 10), under its top bar, in `core.ui.BannerColumn` (K23; *doc check 5*).
- **The stall between customers is a legal save:** `persist.Invariants` refuses "nothing is owed, and no haggle is open" today, which at the stall is the normal state (K7; *doc check 5*).
- **A display slot past the slot count is repaired** (SV-3; `persist.Repairs`): the item goes back to the godown (*moved here by Phase 13, 2026-12-14; written here by doc check 5*).
- Back at the stall asks "Leave the game?" (F15 AC6).
- **The customer whose item has gone** asks for another, or leaves quietly (HE-7).
- The scene: the awning, the counter and the price tag (DESIGN §0).

OUT OF SCOPE: The auction (Phase 17); the kanakku and tier-up (Phase 19; the goal bar itself is built, Phase 12a); low cash and Today's special (Phase 20).

EDGE CASES: HE-7, IN-1 (serving), LC-3 (owed results as the day changes).

TESTS: CODE: `DayPlanner`, auto-display, HE-7. INTEGRATION: a whole day replayed through `Game` and real files. USER: the stall's three states; journey 2 without the auction.

READS: PRD F6, §3, §6 (stall); APP-FLOW §1.2, §1.8 row 2, §2.2; DESIGN §0, §2.7, §5; EDGE-CASES HE-7.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. INTEGRATION — a replayed day leaves exactly its deals in the save, read through `run-as` → the test report.
3. USER — the stall in morning, trading and evening, with empty slots and the "Leave the game?" card → screenshots; all 16 answers yes.
4. USER — journey 2 without the auction: start the day, serve the customers, the day ends, start the next. Each sale takes 3 taps → a screenshot per step, and the tap counts.
5. PRODUCT — F6 AC1 without Today's special and mute (Phases 20 and 23), AC2, AC3, AC5, AC7 with a placeholder "Day N done" card until Phase 19's kanakku, AC8; F15 AC6 (at the stall) → each checked. *Reworded by the owner, 2026-12-14: it named AC1 and AC7 whole, but Today's special, the sound and the kanakku are later phases'.*

ASK FIRST IF: The day loop needs a rule PRD §7 doesn't have.

DEPENDS ON: Phases 13a and 9 (*doc check 5:* it said Phase 12, but G1's rework, 12a, and Phase 13 came between; 13a follows 13, which follows 12a, and the day end runs Phase 13's rotation).

PLAN MODE: No.

PROGRESS:
- **Branch:** `phase-14-stall-day`, cut from `main` at `ea6a60e` (Phase 13a merged, PR #26). Started 2026-12-14.
- **The owner's answers** (2026-12-14), each written into its doc:
  - DONE WHEN 5 reworded (above).
  - **F6 AC2 from the stall** until Phase 18's godown: tap an "Empty" slot to choose an item, tap a displayed item to take it off (PRD F6 AC2; APP-FLOW §1.2).
  - **DR40, the day's customers:** 5–8 planned a day [A], up to 3 waiting at once [A], the next arriving as one is served; the day ends when the last has gone, or on "Close for the day", when anyone waiting leaves quietly with no reputation change. **4 display slots** at the stall [A] (PRD §7.5, F6).
  - **The gear icon:** download Material Symbols Outlined once more (the same file as Phase 6, 10.7 MB, Apache-2.0), add `settings` to the subset, pin it, delete the download. Mute's icons wait for Phase 23 (DESIGN §2.5).
- **Decided while planning** (written into DESIGN as each is built): the morning shows only "Open the stall" until the auction (Phase 17); the result card's last line, "Next: Busy shopper, buying" since 12a, names who's waiting at the stall now that the player chooses; the stall's layout, which DESIGN doesn't have yet.
- **The plan** (PLAN MODE No):
  1. **Docs first:** the answers above. *Done with this commit.*
  2. **The gear icon:** the subset re-cut with `settings`, `SHA256SUMS`, `core.ui.Icons.SETTINGS`, the baker's glyph list.
  3. **`stock.Display`** (logic): 4 slots from `tuning.displaySlots`, auto-display (F6 AC8), put on and take off; `OwnedItem.displaySlot` read and written for real; `Invariants` (a slot under the count, one item a slot); `Repairs` (a slot past the count goes back to the godown, SV-3). Tests: auto-display, the repair fixture.
  4. **The day** (logic): `day.DayPlanner` (5–8 visits, every personality and both genders over a week, K16, checked with `HaggleLab.week` moved onto it; buyers want displayed items); `DayState` with its phases, the waiting line of 3 and the day's remaining arrivals; `StallCommands` (open the stall, serve a visit, put on and take off display, close for the day, start the next day) and a `StallView`; Continue after a result goes back to the stall; `ServeVisit` checks the item again (HE-7); the day end feeds `bestDealEver`, clears the day, counts `gameDaysFinished`, and bohni resets each morning; `Invariants` accept the stall between customers (K7); owed results hold across the day's change (LC-3). Tests: `DayPlanner`, HE-7, a whole day replayed through `Game` and real files (DONE WHEN 2).
  5. **The stall screen** (core): the top bar (cash with the coin, reputation, the day, the gear), the goal bar, the error banner in `BannerColumn`, the scene (awning and counter), the slots, the waiting customers, the three states, "Close for the day", the "Day N done" card, "Leave the game?" on back; the router puts the stall under the haggle; the launch lands where the save says.
  6. **The proof:** DONE WHEN 1–5 on `Medium_Phone_API_36.1`, at M and at XL on 316 dp.
- **Done:**
  - **Item 1, the docs** (2026-12-14).
  - **Item 2, the gear icon** (2026-12-14). Not the 10.7 MB file the question named: the same source as Phases 6 and 7, Google Fonts' own API, which serves only the icons named (`…css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@24,400,0,0&icon_names=add,arrow_back,currency_rupee_circle,error,info,pause,remove,settings`, then the `fonts.gstatic.com` file it names): 4,540 bytes, version 2.989 (was 2.987). The nine code points already used have outlines identical to the old subset's (checked with fontTools); `settings` is U+E8B8. Pinned in `SHA256SUMS` as `4a2f42b6…`; `core.ui.Icons.SETTINGS`; `bakeFonts` bakes 8 icons. The download's folder is deleted. `./gradlew check` passes.
  - **Item 3, the display** (2026-12-14). `stock.Display`: slots from 0, `autoDisplay` (new stock takes the first empty slot, F6 AC8; a purchase calls it), `putOn` (an empty slot the stall has; moving a displayed item counts as rearranging), `takeOff`, and `forBuyers` (displayed and not spoken for, in slot order: `NewGame.queueNext` now draws buyers from it). An item a buyer wants can't be moved or taken off (`NOT_AVAILABLE`). The tuning file gains `stall` {`displaySlots` 4, `customersMin` 5, `customersMax` 8, `waitingAtOnce` 3} (`Tuning.Stall`, read by `ContentPackReader`; the tools' fixture too). The save reads `displaySlot` for real (a negative one is unreadable); `Repairs` sends an item in a slot the stall doesn't have, or in one another item holds, back to the godown; `Invariants` hold the rest. Tests: `DisplayTest` (6), two repair cases and a legal edge (the last slot) in `RepairsTest`. Two tests' "a displayed item is refused until Phase 14" cases became "a slot below 0 is refused", the rule this phase meant to change. **The golden replays were recorded again:** every move still plays; only hashes changed (19 lines), since the save now keeps each bought item's slot. TRD §4.5 and the tuning table updated. `./gradlew check` passes.
  - **Item 4, the day** (2026-12-14), in `logic`:
    - **The plan:** `day.DayPlanner` plans 5–8 customers, every type once each day and the rest at random, then shuffles; a new game's walk-in seller comes first. The counts are tuning (`tuning.stall`).
    - **Arrivals** (`game.Customers.arrive`): the line of 3 fills as each haggle ends, when the stall opens, after a customer turned away, and at Continue (a no-op in play, so a loaded save with nobody waiting still has customers). A buyer asks for an item on display nobody holds, and holds it from arrival; a type that buys and sells buys half the time when there's such an item; one that only buys, with nothing for them, is moved to later, and dropped for the day when nobody waits.
    - **The stall** (`game.StallCommands`, `StallStep`): open, serve whom the player chooses, Close for the day, Start Day N+1, and items on and off display, each checking the turn (IN-1) and its phase. The day ends at Continue after its last result (`endIfOver`), so a result never crosses the day's end (LC-3), or on Close (those waiting leave quietly and free their items). The end feeds `bestDealEver`, clears the day and counts it; the next morning resets bohni and counts the day started. A new game opens Day 1 already trading.
    - **HE-7:** `Customers.serve` checks a buyer's item again. Its trigger can't happen in play (the hold from arrival), so it's a backstop for a save that arrives otherwise; EDGE-CASES HE-7 says so.
    - **The save:** `DayState.toCome`; an owed Lesson carries its `visitId` (the player chooses whom to serve, so "the last to leave" no longer finds it); visits stay all day. `Invariants`: waiting ≤ 3; outside trading, no visits, deals, plan or result; at most one result owed; a customer haggles exactly when their haggle is open; a trading stall with nothing to show has someone waiting; a waiting buyer whose item has gone loads (HE-7). The v1 fixture gained `toCome`. K7 and K16 resolved.
    - **Content:** `ui_stall_customer_left` (HE-7's line, English only like the other `ui_` lines: the validator refused a new `stall_` family) and `ui_next_day_over` ("That was the day's last customer", the result card's last line after the day's last).
    - **Core, interim:** until item 5's stall screen, `HaggleFlow.throughTheStall` passes through the stall as a player would (serves the first waiting; after the day's last, starts the next day and opens). Item 5 removes it. `StallStep` gives core `morning()`, `trading()` and `evening()`: core may not name `DayPhase` (LLD §2.3).
    - **Tests:** `DayPlannerTest` (5), `StallCommandsTest` (9: the line after the first customer, serving whom you choose, stale and out-of-phase taps, Close, the day's end and the next morning, the best deal, display, and both halves of HE-7), the lab's 100 weeks; tests that assumed Continue opens the next haggle now go through the stall (`Play.next`); the bohni test now checks that bohni comes back each morning; the loader's "result with nobody waiting" case became "the day's last result loads, and a stall with nobody to serve doesn't"; "a buyer who wants an item the godown doesn't hold" became a buyer *haggling* over one (a waiting one loads, HE-7).
    - **Golden replays recorded afresh:** the day's plan and the line changed every customer after the first, so each replay now plays three market days (open, serve 1st/2nd/3rd, Close on day 2, an item off and back on display, Start Day N+1) with the same kinds of haggle moves as before; a hash follows each result and each day's start and end. The headers say why.
    - `./gradlew --offline check`: `BUILD SUCCESSFUL`.
    - **DONE WHEN 2's test** (core, `ReplayThroughTheWriterTest.aReplayedDay_leavesExactlyItsDealsInTheSave`): both golden replays through the real `SaveWriter` and files; at every hash line the file on disk, read with the codec, holds exactly today's deals in order (one more after a deal, which is the one owed; none more after a Lesson), none in the morning or evening, and after each day the best deal ever is the best sale so far (the earlier on a tie).
  - **Item 5, the stall screen** (2026-12-15), in `core`:
    - **`core.stall`:** `StallScreen` (the top bar with the gear and the cash; the goal bar, moved off the haggle screen; the middle; the panel by the day's phase), `StallMiddle` (banners, the awning, the day and reputation, the counter with 4 slots in two columns, the customers waiting as list rows), `SlotTile`, `Scenery` (the awning and the counter, in the scene colours), and `StallFlow`, the haggle flow's twin: each tap goes with its turn and its step shows once saved; serving opens the haggle; a day's end, once saved, runs `SaveWriter.rotateBackups(false, …)`, which the writer's queue keeps after the day's last commit (TRD §4.10; SV-8).
    - **The router:** the stall is the root; a served customer's haggle is pushed over it (`BazaarBossGame.openHaggle`), and its Continue, once saved, pops back (`HaggleFlow.onBackAtStall`). A launch lands where the save says: a haggle or an owed result over the stall; a new game's first haggle over a stall it hasn't seen yet. `HaggleFlow.throughTheStall` is gone; `HaggleFlow.begin()` opens a served customer's haggle; `TapGuard` now holds what to show (a `Runnable`), so the haggle's Continue can hand the stall its step.
    - **Back:** `BackDispatcher`'s new stall row asks "Leave the game?" (Stay, back's own choice · **Leave game**; F15 AC6). The card says whether the stall is saved, as Pause does.
    - **The display from the stall** (F6 AC2, the owner's answer): an "Empty" slot opens "Put on display", the items off display as list rows; a displayed item comes off at once, with no question (DESIGN §7: it can be undone); an item a waiting buyer holds says so and takes no taps.
    - **Logic:** `StallStep.Item` and `Waiting` carry the item's name line, so core never looks an item up.
    - **Content:** 21 `ui_` lines (English only, like the rest of `ui_`); `ui_next_day_over`'s apostrophe made curly (DESIGN §7).
    - **`palette.py`:** the pair `text-muted` on `surface-tonal-pressed`, a pressed slot's caption: 4.53:1, passing 4.5.
    - **Docs:** DESIGN "The stall" (the layout, decided here) and the goal bar's row; LLD's `stall/`; APP-FLOW row 2's error state is a banner, as on every screen (it said a card).
    - **Tests:** `StallFlowTest` (8: a new game haggling over the stall, serving once saved however many taps, a stale tap, Close and the next morning with one rotation, the day's last customer bringing the evening, display off and back on, a failed commit's banner, a rebuild); `HaggleFlowTest` (Continue goes back to the stall once saved, where a haggle's taps do nothing; the rest serve the next customer at the stall); `BackDispatcherTest` (+2: the stall's row, and Pause on a haggle over the stall).
    - `./gradlew --offline check`: `BUILD SUCCESSFUL`.
  - **Item 6, the proof** (2026-12-15), DONE WHEN by DONE WHEN. On the emulator only (`Medium_Phone_API_36.1`, the debug build, installed fresh); no real phone. XL is `font_scale` 1.4 with `wm density 546` (about 316 dp); both, the navigation mode and the storage threshold were put back, and the fill files removed:
    1. **CODE: PASS.** `./gradlew --offline check --rerun-tasks` → `Content: 177 lines, 0 errors, 0 warnings (release rules).`, `BUILD SUCCESSFUL in 54s`; the test reports: 649 tests, 0 failures, 0 errors, 0 skipped, `StallFlowTest`'s 8 among them.
    2. **INTEGRATION: PASS.** The test report: `ReplayThroughTheWriterTest > aReplayedDay_leavesExactlyItsDealsInTheSave() PASSED` (item 4), with `everyReplay_onDisk_matchesItsHashes_andSurvivesAKillHalfway() PASSED`. On the emulator, after the days below, `run-as` read `files/save/game.json` (`BBSAVE 5396bf0f 2263`, with `bak1.json` and `bak2.json` beside it): Day 4, trading, cash 1,900, reputation 56, goal 5,090, `stats.deals` 6, exactly the three buys and three sales played (the pot, the spice box, the radio), and 3 days finished of 4 started.
    3. **USER: PASS,** after one fix. The stall at M: trading (`shots/p14-stall-trading-m.png`), every slot empty with "Nothing to put out…" (`p14-stall-empty-m.png`), an item put on display by itself (`p14-stall-auto-display-m.png`), taken off and "Put on display" (`p14-stall-taken-off-m.png`, `p14-put-on-display-card-m.png`, `p14-stall-put-back-m.png`), the evening (`p14-stall-evening-m.png`, `p14-stall-evening-day2-m.png`), the morning (`p14-stall-morning-m.png`), "Leave the game?" (`p14-leave-card-m.png`) and its unsaved wording (`p14-leave-card-unsaved-m.png`), the error banner (`p14-stall-error-banner-m.png`, storage filled as EDGE-CASES §7; 268,252 KB free before, 0 during, 266,304 after) and the next save clearing it (`p14-stall-banner-cleared-m.png` is the frame K24 left behind; the stall after it shows no banner). At XL on 316 dp: `p14-stall-trading-xl.png` and `-xl-scrolled.png`, `p14-leave-card-xl.png`, `p14-put-on-display-card-xl.png`, `p14-stall-evening-xl.png`, `p14-stall-morning-xl.png`, `p14-stall-error-banner-xl.png`. DESIGN §10, the stall: 1 yes (every pad is `Space`); 2 yes (`Type` only); 3 yes ("Open the stall" or "Start Day N" alone; none while trading, where "Close for the day" is a text button; a card's primary only while the stall's is disabled under it); 4 yes; 5 yes (no mood or money figure of its own; the haggle's cards are unchanged); 6 yes (₹1,900, "Shop: ₹5,090 of ₹25,000"); 7 yes (no Rozha One on the stall); 8 yes (both navigation modes); 9 yes (tiles at least 48 dp and 8 dp apart; rows, the gear and "Close for the day" 48 dp); **10 no, then yes:** the counter was radius 4 around radius-8 slots 16 dp in; now radius 24 with an 8 dp lip, 24 = 8 + 16 (`p14-stall-counter-r24-m.png`, the corner checked in a 4× zoom; DESIGN's stall block says so); 11 yes (the panel and cards only; dividers only under rows); 12 yes (wrapped at XL, nothing clipped, everything reachable by scrolling); 13 yes; 14 yes; 15 yes (the awning and the counter); 16 yes (4× zoom of "Tap to take it off display", `caption`, and "Day 1", `title`: crisp).
    4. **USER: PASS.** Journey 2 without the auction, taps from the stall: Day 1 opened into the first seller's haggle (a new game, PRD F1), the deal, Continue to the stall (`p14-first-launch.png`, `p14-stall-trading-m.png`). **The sales:** the antique collector in **3** (the buyer, +10%, Accept: `p14-sale2-tap1-buyer.png`, `-tap2-plus10.png`, `-tap3-accept.png`); two busy shoppers in **2** each (the buyer, Accept: `p14-sale3-tap1-buyer.png`, `-tap2-accept.png`, and the radio's). The first busy shopper started with one patience and walked at +10% (`p14-sale-tap1-buyer.png`, `-tap2-plus10.png`): Phase 12a's rule that careless play can lose a deal, so for a rushed buyer the short way is Accept. *I read "3 taps" as at most 3.* Overhead per customer: 2 (tap them; Continue). **The day ends:** Day 1 by "Close for the day" (the waiting trader left quietly, reputation stayed 53); Day 2 and Day 3 by their last customer, whose card said "That was the day’s last customer" (`p14-days-last-result-m.png`), then "Day 2 done" (`p14-stall-evening-day2-m.png`). Each end logged `BazaarBoss: backups rotated` once. **The next:** "Start Day 2", then "Open the stall" (`p14-stall-morning-m.png`, `p14-stall-day2-open-m.png`), 2 taps; the same for Days 3 and 4.
    5. **PRODUCT: PASS.** F6 AC1 without Today's special and mute: cash with the coin and Indian grouping, reputation, the day, 4 slots, the goal bar (`p14-stall-trading-m.png`). AC2: off display at a tap, on again from "Put on display", into the slot tapped; buyers asked for what was on display (the pot, the spice box, the radio). AC3: three waiting, any served first; "Close for the day" sent the rest away with no reputation change. AC5: a cold relaunch on Day 2's morning, and the emulator restarted mid-Day 3, each came back to the same stall, cash and customers (`p14-relaunch-morning-m.png`). AC7: the day's last customer, then "Day N done" in the panel, the kanakku's placeholder until Phase 19. AC8: the spice box and the radio went on display as bought. F15 AC6 at the stall: back asks "Leave the game?" and back again stays, with 3-button navigation and with the gesture (`p14-leave-card-gesture-m.png`, `p14-stall-trading-gesture-m.png`); back on a haggle over the stall pauses it (`p14-haggle-over-stall-back-pauses-gesture-m.png`); Settings from the gear and back (`p14-gear-settings-m.png`).
    - **Found while proving:**
      - **Fixed:** the counter's corners (DONE WHEN 3, §10 Q10).
      - **K24, logged:** with frames drawn on demand, a button can stay drawn pressed after its tap until the next frame. libGDX's 0.1 s "visual press" asks for no frame of its own (`ClickListener.isVisualPressed`, read in the 1.14.2 sources). Seen on "Walk away" after a call-back (`shots/p14-k-stale-pressed-before.png`, `-after.png`, one tap on empty space later). Older than this phase: `GameButton` and `RenderOnDemand` are unchanged.
      - **Not a game bug:** once, Continue looked stuck on its card for seconds. The emulator was swapping (1.9 of 2 GB used, 1.1 GB of swap) after the storage-full test, and its own clock and back button froze too; a card's fade sat half-done with no input and then finished. Restarted, the same walk-away-and-Continue rounds reached the stall within 1.5 s every time (3 of 3).
      - HE-7's notice can't be reached in play (EDGE-CASES HE-7, Phase 14); `StallCommandsTest` covers it.
      - On a key event, Android showed its keyboard over the game. The game has no text field, so the taps typed nothing; but a real phone's hardware keyboard could do the same. Not logged: no player sends one, and nothing was harmed.

## Phase 15 — Items, clues and Inspect

STATUS: DONE (2026-12-19)

GOAL: Forty items in about six categories, each with its condition, rarity, fake chance and 2–3 clues. Inspect shows the clues in words. A fake always has a clue that gives it away, and "Found X of 40" counts each new kind once.

BUILD:
- **Content:** 40 items, validated: every item has all six properties and 2–3 clues; every fake has a giveaway clue (DR21). *Phase 12a (2026-12-14)* adds 4–5 plain items and shows the condition and market price in the haggle; this phase gives those items their clues, and decides whether the condition stays shown before an Inspect.
- **`stock.ItemFactory`:** fake or genuine, fixed at creation (DR20).
- **`stock.Clues`** and Inspect, with Q4's recommended cost: each tap mid-haggle reveals one clue and costs a point of patience; in the godown, inspecting is free.
- **The Inspect screen,** reached from the haggle, with "Look closer" for clues not yet found.
- **When the last point of patience goes** while Inspect is open, Inspect closes and the walk-away shows (HE-12).
- **The found counter** (F4 AC4).
- **Items drawn as shapes** (`ItemKit`).

OUT OF SCOPE: Inspect from the godown (Phase 18); Q5's unknowing sale, if it's still open.

EDGE CASES: HE-12, CL-2 (item names in the worst-case fill).

TESTS: CODE: DR20, DR21, Q4's cost, HE-12; the validator over 40 items. USER: Inspect's states.

READS: PRD F4, DR20–DR21, Q4, Q5; TRD §4.4 (ItemDef, ClueDef); DESIGN §2.7; EDGE-CASES HE-12.

DONE WHEN:
1. CODE — `./gradlew check` passes, with the validator passing over all 40 items → the output.
2. USER — Inspect with clues found; "Look closer"; a fake given away; the customer leaving during Inspect → screenshots; all 16 answers yes.
3. PRODUCT — F4 AC1–AC4 → each checked.

ASK FIRST IF: Q4 (the cost of inspecting) or Q5 (selling a fake unknowingly) is still open. Their recommended answers are in PRD §10; the owner decides before code.

DEPENDS ON: Phases 12, 8 and 9.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-15** on `phase-15-items-clues`, cut from `main` after PR #27 (Phase 14).
- **The owner's decisions (2026-12-15), all as recommended; written into PRD F4, DR21, DR22 and §10 before code:**
  - **Q4:** each Inspect tap shows one clue; mid-haggle each tap costs the customer a point of patience, and in the godown it's free; clues are certain; a fake's giveaway isn't always its first clue.
  - **Q5:** an unknowing sale costs a third of a knowing one, at day end. Built in Phase 19, with the kanakku's Lessons; not here.
  - **The condition stays shown** before an Inspect, as Phase 12a made it.
  - **A fake's price:** until its giveaway is found, the haggle and the deal card show a genuine one's; once found, the haggle marks it a fake and shows its worth, its scrap value, and the deal card compares with that.
  - **DR22's fake half, in this phase:** a found-out fake sold for more than its scrap value is bad faith (−3, with its reason on the deal card). At or below it is fair.
- **The plan** (PLAN MODE: No). Numbers marked [A] are tuning or content, for Phase 29:
  1. **The decisions,** in the PRD (done with this commit).
  2. **The content model:** `ItemDef` gains `rarity`, `clues` (2–3) and `artKit`; `ClueDef` (`id`, `kind` weight/marks/wear, `genuineLineId`, `fakeLineId`) in a shared pool, so items of one material share their clues; tuning gains `rarityWeights` {common 60, uncommon 30, rare 10} [A]. The pack refuses an item without 2–3 clues, and the validator a name or clue line missing in any voice.
  3. **The 40 items:** six categories (brass, kitchen, home, textiles, toys, curios), names and clues in all three voices, none a real brand or design, coin, stamp, banknote, idol, temple artefact or film poster (F4 AC3). Common items ₹300–1,200, uncommon ₹1,000–2,500, rare ₹2,500–6,000 [A]; fake chances 0–25% [A]. Names short enough for CL-2's worst-case fill.
  4. **`stock.ItemFactory`:** a seller's item drawn by rarity; its condition; fake or genuine, and a fake's one giveaway clue, fixed at creation (DR20) and saved (`giveawayClueId` on the offered and owned item; TRD §4.5). A fake comes at the item's fake chance; **the con artist's items are always fakes** (F3, the owner 2026-12-06). **A new game's first seller brings the brass lamp, genuine** (F1: his price fits the starting cash, and the first haggle teaches haggling, not fakes). TRD's `Haggle.inspectTaps` goes: the clues seen say it. The golden replays and the bot tournament are made again, and DR11 and DR11a must still hold.
  5. **Inspect in `logic`:** `stock.Clues` (which clue is next, what each found one says); `game.haggle().inspect(turn)` reveals the next clue and costs a point of patience; the last point ends the haggle as a walk-away with its Lesson (HE-12). The haggle view carries the clues found and whether the item is a found-out fake, with its worth; the deal card compares with what the player knew. DR22's fake half in `BadFaith`. "Found X of 40": `records.discovered` gains an item's kind when its haggle opens, once (F4 AC4).
  6. **`ItemKit`:** items drawn as shapes, a handful of silhouettes in material colours, redrawn after a lost GL context like the faces. New colours only through `palette.py`, with their contrast pairs.
  7. **The screens:** the Inspect screen (DESIGN and APP-FLOW first: the item, its condition, the clues found, the rest not yet checked, "Look closer" with what it costs, and the patience left); "Inspect" on the haggle; the haggle's fake line; "Found X of 40" on the stall. HE-12 on screen: Inspect closes and the walk-away shows.
  8. **The proof:** DONE WHEN 1–3 on the emulator, at M and at XL on 316 dp.
- **Items 2–4, the content model, the 40 items and `stock.ItemFactory`** (2026-12-15):
  - **The model.** `content.Rarity` and `content.ClueDef` (`id`, `kind`, `genuineLineId`, `fakeLineId`; a fake line that is the genuine one is refused). The pack's `clues` are a pool: an item names 2–3, each of a different kind, every clue is used, and `ContentPackReader` reads the pool before the items. `ItemDef` gains `rarity`, `clues` and `artKit` (`shape:material`, item 6 draws it). Tuning gains `rarityWeights` [60, 30, 10] [A]. The validator: both lines of each clue, clue ids in `ids-ever-shipped`, and the `clue` family English-only (`Families.ENGLISH_ONLY`). TRD §4.4, §4.11 and the tuning table updated.
  - **The items.** 40, in six categories (brass, kitchen, home, cloth, toys, curios): 17 common, 16 uncommon, 7 rare. 26 clues (52 lines). The first six keep their ids, and the lamp stays first. Names are at most 18 characters, so CL-2's longest fill doesn't change. `validateContent`: 266 lines, 0 errors, 0 warnings. *Two corrections to the plan above:* item names and clue lines are **English in every voice**, as item and category names already were (F13 makes only characters speak in a voice), not "in all three voices"; and the textiles category is `cloth`.
  - **`stock.ItemFactory`.** `draw`: a rarity by weight among those with items, then an item evenly (2 draws). `make`: condition, fake or genuine at the item's chance, or always for the con artist (`Personality.sellsFakes`), then a giveaway clue drawn evenly from the item's clues (3 draws, whatever the item, so one item's fake chance never shifts the draws after it). `genuine`: the same 3 draws, never a fake. `OfferedItem` and `OwnedItem` carry `giveawayClueId` in place of `fake` (`knownFake()` once it's among the clues seen). The save writes and reads it; TRD §4.5 and `SaveFormat` say so, and TRD's `Haggle.inspectTaps` is gone. `Customers.sellerFor` draws by rarity; `Customers.firstSeller` gives a new game's first seller the pack's first item, genuine.
  - **A rule changed with it:** `FirstSellerFitsTheCashTest` checked the walk-in seller with *every* item. That held for 6 items but can't hold for 40 (a brass scale asks ₹3,030 against ₹2,500), and F1 only needs the first seller's price to fit. It now checks what F1 asks over 1,000 new games: the first seller is the walk-in seller, brings the lamp, genuine, and asks no more than the starting cash.
  - **Tests:** `ItemFactoryTest` (7: the same draws make the same item, DR20; every fake's giveaway is one of its own clues and each clue gives some fake away, DR21; fakes at the item's chance; the con artist always fakes; `genuine` takes `make`'s draws; rarity weights over 40,000 draws and every item comes; a rarity with no items is never drawn). `SaveCodecTest`: a fake's giveaway survives the save, offered and then bought (DR20). The tools' `ItemRulesTest` (10). Seed 42's first purchase now costs ₹535, not ₹280: two pinned cash values follow.
  - **Not yet green, on purpose:** the golden replays (3 tests) and the 18 tests that read `saves/v1.json` (its items still say `fake`). Both are made again once, in item 5, so the replays can hold Inspect moves and the fixture a fake with clues seen; the bot tournament is re-run there too. Nothing is pushed until `check` passes.
- **Item 5, Inspect in `logic`** (2026-12-15):
  - **`stock.Clues`:** `next` (the first clue not yet seen, in the item's order), `lineFor` (the fake line only for the item's giveaway: DR21) and `inspect`, which marks the next clue seen on an `OfferedItem` or `OwnedItem`, or changes nothing when all are found. **`stock.InspectView`:** the item, its condition, one row a clue (its kind; its line only once found; whether it gave the fake away), `found`, `moreToFind`, `knownFake` and the patience a look costs. It holds only what was found, so nothing says fake before the giveaway.
  - **`game.haggle().inspect(turn)`:** the next clue of the item on the table, the seller's when buying and the player's own when selling, for a point of the customer's patience (`HaggleRules.INSPECT_PATIENCE`, Q4). A look isn't a round, and nothing else moves. The look that takes the last point ends the haggle, in the same commit, as a walk-away with its own Lesson, `lesson_inspected` (HE-12). With every clue found: `NOT_AVAILABLE`. The replay format gains an `inspect` move.
  - **The haggle view** carries the `InspectView`, `knownFake` and `inspectAvailable` (clues left and patience left). **A found-out fake's market price is its scrap value** (`VisitFactory.knownWorth`), in the haggle and on the deal; before that, a genuine one's. `DealRecord` and `DealResult` gain `knownFake`, saved with each deal, so the deal card (item 7) can say what it was.
  - **DR22's fake half:** `BadFaith.soldKnownFake`, a found-out fake sold for more than its scrap value: −3 with its own line, `reputation_sold_known_fake`, "{n} reputation: sold a fake as genuine." At or below scrap value, or not found out, it's fair (Q5's unknowing sale is Phase 19).
  - **"Found X of 40":** `Records.discover` adds an item's kind once, in order, as a haggle over it opens (so a new game's first lamp counts: 1 of 40). `StallStep` gains `found` and `foundOf`.
  - **Decided while building:** looking at the player's own item while selling costs the buyer's patience too (Q4 says mid-haggle, whoever's item it is). A customer's walk-away stays as it was made (DR6): finding a fake out changes what the player knows, not what the customer will pay. The bot tournament plays without Inspect and scores against a genuine one's worth.
  - **Made again, as item 4 said:** both golden replays, recorded by a throwaway driver (deleted) that inspects, and inspects every clue when the smooth talker sells: seed 11 finds 3 fakes out, seed 12 finds 4 (122 and 136 lines). The bot tournament: "DR11 holds", "DR11a holds: only honest and last-price-first close every deal.", and `sim/reports/bot-tournament.csv` rewritten.
  - **`saves/v1.json` was edited in place, not played again** (a change from item 4's note, which planned a fake with clues seen in it): `RepairsTest`, `LoadOrderTest` and `SaveLoaderTest` name its item, its waiting buyer and its ids, as in Phase 14. Each item's `fake: false` became `giveawayClueId: null`, every deal gained `knownFake: false`, `discovered` holds the lamp, and the header was recomputed. A fake with clues seen surviving the save is tested by `SaveCodecTest` (offered, then bought) and `InspectTest`. TRD §4.5 now says when the fixture is edited in place.
  - **Tests:** `CluesTest` (4), `InspectRulesTest` (3: a look's cost; HE-12; DR22's boundary, ₹151 over a ₹150 scrap value is bad faith and ₹150 is fair), `InspectTest` (5: each look; a found-out fake bought from the con artist; HE-12 through `Game`; DR22 through `Game`; Found X of 40). `SaveCodecTest` reads the new fields from the fixture.
  - **Docs:** TRD §4.5 and §5.2; LLD's DR20–DR22 rows and the `HaggleCommands` interface; EDGE-CASES HE-12; the PRD's data table (game progress keeps the clues seen, `knownFake` and the kinds found) with its change-log line. `validateContent`: 269 lines, 0 errors, 0 warnings. `./gradlew --offline check`: `BUILD SUCCESSFUL`.
- **Item 6, the item kit** (2026-12-15):
  - **`core.art.ItemKit` and `ItemShapes`:** an art kit, `shape:material`, drawn in the face kit's 120-unit grid on its `surface-tonal` disc. 14 silhouettes (lamp, tiffin, box, vessel, disc, lock, scale, lantern, board, cloth, figure, car, horn, pen), the body in its material's colour, lines in `scene-ink` (`scene-steel` on a dark body), fittings in `scene-brass` (`scene-steel` on brass). A kit it doesn't know draws a steel box, never a crash.
  - **Seven new scene roles in `palette.py`,** the item materials: `scene-copper`, `scene-steel` (steel, tin and stone), `scene-wood`, `scene-dark`, `scene-glass`, `scene-indigo` (indigo and blue cloth), `scene-green`; brass, paper and red cloth reuse `scene-brass`, `scene-paper` and `scene-awning`. **New pairs:** every material but dark on `surface-tonal` at 3:1 (the lowest, indigo, 3.05:1), `scene-ink` on every material at 3:1 (the lowest 4.49:1), and `scene-steel` and `scene-brass` on `scene-dark` (10.4:1 and 7.8:1). *Decided while building:* a dark item is a near-black body, 1.7:1 on the disc like the faces' hair, whose steel and brass parts carry its shape; a dark mid-grey would have read as steel. `palette.json` and `Palette` regenerated; DESIGN §2.3 lists them.
  - **`core.ui.style.ItemTextures`,** held by `Styles`: each kind and size drawn once on the art worker, uploaded on the render thread, redrawn after a lost GL context (`CanvasTextureData`), kept for the styles' life (at most 40 kinds at the screens' sizes, about 4 MB at density 2). The faces' worker became `ArtWorker`, one daemon thread named "art", for both. **`core.ui.ItemPicture`:** the widget item 7's screens use; a drawing not yet made fades in, as a face does.
  - **The dev menu's item sheet** (`devtools.ItemSheetScreen`): every item at 72 dp and 40 dp beside its name and art kit, through `HaggleLab.itemArtKit` (the dependency guard keeps `ItemDef` out of the dev tools).
  - **Tests:** `ItemKitTest` (7: every item's kit is known and every silhouette and material is some item's; a kit draws the same every time; the body is its material's colour; every solid pixel is the palette's; nothing reaches past the disc; any two silhouettes differ by over 1,000 of 14,400 pixels; an unknown kit draws a steel box). `ItemTexturesTest` (3). `FaceKitTest`'s canvas helpers moved, unchanged, to `CanvasChecks` for both.
  - **Seen on `Medium_Phone_API_36.1`** (debug build, launched with `dropGlContext`): the item sheet draws all 40; after Home and back, `Managed textures/app: { 97 }` and every drawing came back; the crash buffer is empty. The 4× zoom shows one-pixel edges.
  - **Docs:** DESIGN §2.3 (item materials), §2.7 (component 14, the item drawing) and §8; TRD's background jobs and threads; LLD's art rows and the art worker; CLAUDE.md's dev menu row. `./gradlew --offline check`: `BUILD SUCCESSFUL`.
- **Item 7, the screens** (2026-12-15):
  - **The haggle's goods,** `core.haggle.GoodsRow`: the item's drawing at 72 dp (`ItemPicture.LARGE`), its name over its condition and market price, the price tag, and the secondary button **Inspect** under them (enabled while the haggle lasts, even with every clue found). A found-out fake's worth line, "Fair condition, but fake: worth ₹150 as scrap", in `loss` (a new pair in `palette.py`, `loss` on `surface`, 6.5:1).
  - **`core.haggle.InspectScreen`,** a second `HaggleDisplay` pushed over the haggle (`ScreenRouter.Kind.INSPECT`), sharing `HaggleFlow`: the top bar (back arrow, "Inspect"), the error banner, the item row (drawing, name, condition, a found-out fake's line, the price tag), "Clues" with one row a clue ("Not checked yet" until found; a giveaway under its line, after the `error` icon, in `loss`), and the panel: patience, what a look costs (or HE-12's warning on the last point, or "Every clue is checked."), and **Look closer**, which becomes **Back to the haggle**. Busy and Pause as on the haggle. `HaggleFlow` keeps `inspecting` (UI state: a rebuilt stack reopens Inspect, a restart doesn't); a look that ends the haggle closes Inspect, and the haggle shows the Lesson (HE-12). Back on Inspect closes it, unless a look is saving (`BackDispatcher`).
  - **The deal card** for a found-out fake compares with its scrap value: "₹2,020 above its scrap value: it’s a fake" (`Cards`). **The stall:** "Found X of 40 items" under the reputation, and each waiting customer's row leads with the item's drawing at 40 dp (`ItemPicture.ROW`; `ListRow` gained a leading-actor constructor); "Put on display" shows the drawings too. `StallStep`'s items and waiting customers, `HaggleView` and `InspectView` carry `artKit`, so no screen touches `ItemDef` (LLD §2.3).
  - **Words:** 20 `ui_` lines in `strings.csv`; `LongestFills` gained `{total}` for "Found {n} of {total} items".
  - **Decided while building:** Inspect's panel uses `ActionRow(false)`, so its one button sits at the end as the haggle's primary does. **Found by the proof, and fixed:** at XL text on 316 dp the drawing and a ₹2,170 tag left "table radio" a 35 dp column, which broke words ("tabl / e"); and a ₹655 tag left "Brass lamp" one word a line. `GoodsRow` now moves the tag under the name, left-aligned, whenever the name's column can't hold the name on one line or a word of the lines under it (`DfLabel.widestWord()` and `oneLineWidth()`; a wrapped label's preferred width is 0, which can't tell). **DESIGN §10 Q15 found Inspect with no awning, counter or tag:** Inspect's item row now carries the price tag too, through the same `GoodsRow`. DESIGN §2.7 says both.
  - **Tests:** `InspectFlowTest` (5: opening is free and a look shows once its commit is on disk; back waits while a look saves; a look waits for Pause and for a save in flight; a rebuilt stack opens Inspect again; HE-12 closes Inspect and the haggle shows the Lesson); `CardsTest` (a found-out fake's deal is against its scrap value); `BackDispatcherTest` (built with Inspect's close); `GoodsRowTest` (3: the tag beside at M, under at XL for a long tag, and under for a short tag that would split the name); `LongestFillsTest` (`{total}`).
  - **Docs:** DESIGN §2.7 ("Items and Inspect"), APP-FLOW row 4 and §1.7, TRD §5.2, LLD (the router; Inspect shares the haggle's flow), `palette.py`.
- **Item 8, the proof** (2026-12-15 to 2026-12-19), on `Medium_Phone_API_36.1` only, the debug build:
  1. **CODE: PASS.** `./gradlew --offline check` → `BUILD SUCCESSFUL in 53s`, 78 tasks; the pre-push hook ran every check again before item 7's push ("pre-push: every check passed"). The validator, run again on its own (`:tools:validateContent --rerun`): `Content: 289 lines, 0 errors, 0 warnings (release rules).` `content/items.json` holds 40 items, every one with `categoryId`, `baseValue`, a condition range, `rarity`, `fakeChanceBp` and 2–3 clues (none without).
  2. **USER: PASS,** after two fixes (both in item 7: the tag that broke the name at XL, and Inspect with no tag). Screenshots in `shots/`, at M on 420 dpi and at XL on 316 dp (`font_scale 1.3`, `wm density 546`; both put back each time):
     - **Inspect with clues found:** none found (`p15-inspect-none-m.png`, `-none-xl.png`); one genuine clue (`p15-inspect-genuine-one-m.png`); every clue (`p15-inspect-all-m.png`, `-all-xl.png`, `-all-xl-scrolled.png`), where Look closer becomes Back to the haggle and the line says "Every clue is checked."
     - **"Look closer":** its cost line, "Each look costs him a point of patience." (all of the above), and HE-12's warning on the last point, "He'll leave if you look again: it's his last point of patience." (`p15-inspect-last-m.png`, `-last-xl.png`, the player's own lamp while selling, "He offers ₹655").
     - **A fake given away:** the con artist's radio, its first look "The works inside are plastic, newer than the case." with "This gives it away: it’s a fake." and "Fake: worth ₹150 as scrap" (`p15-inspect-one-m.png`, `-one-xl.png`, `-one-xl-scrolled.png`); the haggle's line "Fair condition, but fake: worth ₹150 as scrap" (`p15-haggle-fake-m.png`, `-fake-xl.png`); the deal card, "₹2,020 above its scrap value: it’s a fake" (`p15-deal-fake-m.png`, `-xl.png`); selling it found out (`p15-sell-fake-m.png`, `p15-deal-sold-fake-m.png`, −3 reputation, DR22).
     - **The customer leaving during Inspect** (HE-12): the last look closes Inspect, and the haggle shows "No deal" with "Lesson: looking closer used up his patience. Inspect while he has some to spare." (`p15-he12-m.png`, `-xl.png`).
     - **Its other states:** Pause over Inspect (`p15-inspect-pause-m.png`, `-xl.png`); the save's error banner on Inspect, storage filled as EDGE-CASES §7 until `Available: 0`, then freed and the next save clearing it, an offer on the haggle (`p15-inspect-error-m.png`). The haggle's goods (`p15-haggle-m.png`, `p15-haggle-xl*.png`, `p15-haggle-selling-xl.png`, the tag under "Brass lamp"); the stall's "Found X of 40 items" and drawn rows (`p15-stall-m.png`, `-xl.png`, `-xl-scrolled.png`); "Put on display" (`p15-put-on-display-m.png`, `-xl.png`).
     - **DESIGN §10, all 16 yes:** 1 every gap is `Space`'s; 2 `Type`'s sizes only; 3 one marigold: Offer on the haggle (Inspect is secondary), Look closer or Back to the haggle on Inspect, Resume on Pause while the screen's own is disabled under it; 4 left-aligned, labels centred only in buttons; 5 the face with its word on the haggle, patience as dots and "N left" on Inspect, and every fake figure in words ("Fake: worth ₹150 as scrap", "₹2,020 above its scrap value: it’s a fake"); 6 ₹2,170, ₹150, Roboto's tabular digits; 7 Rozha One only for the speech line; 8 nothing under the bars; 9 Inspect, Look closer and the back arrow 48 dp, the stall's rows 48 dp; 10 buttons 8, the panel and cards 24, an item's disc a circle as a face's is; 11 shadows on the panel, the cards and the price tag only; **12 no, then yes:** at XL on 316 dp the tag broke "table radio" into pieces, and a short tag left "Brass lamp" one word a line; the tag now moves under (item 7), nothing clipped and everything reachable by scrolling; 13 no em dash, "Please" or exclamation mark outside dialogue ("Bohni, boss!" is the customer's); 14 none of §1's patterns; **15 no, then yes:** Inspect showed none of the awning, the counter or a tag, and now carries the price tag; the haggle has the tag, the stall the awning and counter, the cards show over them; 16 the 4× zoom test is crisp on `p15-inspect-zoom.png`, `p15-inspect-one-xl-zoom.png`, `p15-put-on-display-m-zoom.png`, and the tag on Inspect at M and XL (`p15-inspect-last-m-tag-zoom.png`, `p15-inspect-none-xl-tag-zoom.png`).
     - **Taken before a fix, not again:** `p15-inspect-error-m.png` was shot before Inspect gained its tag; the banner sits above the item row, which the tag doesn't change. The M shots of Inspect were taken before the tag's one-line rule, which keeps the tag beside at M for every name shown (seen again in `/verify`'s run on the final build: "Brass lamp" with "He offers ₹655" beside it).
  3. **PRODUCT: PASS.**
     - **F4 AC1:** an item offered (the seller's, while buying) and one I hold (my own lamp, while selling: "He offers") show their condition and clues in words on Inspect (`p15-inspect-genuine-one-m.png`, `p15-inspect-last-m.png`). From the godown is Phase 18, out of this phase's scope.
     - **F4 AC2:** every fake's giveaway is one of its own clues, and every clue gives some fake away (`ItemFactoryTest`, DR21); the giveaway's line is the fake one (`CluesTest`); on screen, `p15-inspect-one-xl-scrolled.png`.
     - **F4 AC3:** 40 items, each with all six properties and 2–3 clues (the validator and the count above; the tools' `ItemRulesTest`). The 40 names read: brass lamp, kettle, padlock, inkwell, door knocker, tray and scale; steel tiffin box, wooden spice box, copper water pot and tumblers, wind-up wall clock, old table radio, ship's compass, stone mortar, coffee filter, butter churn, table fan, hurricane lantern, carved mirror, gramophone, glass hanging lamp; silk saree, cushion cover, printed bedspread, woollen shawl, zari table runner, cotton rug; spinning top, tin toy car, carrom board, painted dolls, wooden ludo board, wind-up tin robot; box camera, fountain pen, pocket watch, typewriter, old botany print, jewellery box. None is a brand or a real design, a coin, stamp, banknote, idol, temple artefact or film poster.
     - **F4 AC4:** a kind counts once, as its haggle opens (`InspectTest`'s Found X of 40); on screen, the same stall said "Found 3 of 40 items" (`p15-stall-m.png`), then "Found 4 of 40 items" once the hurricane lantern's haggle had opened (`p15-stall-found-4-m.png`).
  - **Seen again, not fixed (out of scope):** K24 on Inspect's "Back to the haggle" at XL, drawn pressed after its tap until the next frame. Its row says so.
  - **The crash buffer** stayed empty through every run (`logcat -b crash -d`: 0 lines).
- **Done.** Every DONE WHEN passes, on the emulator only.

## Phase 15a — Refactor: doc check 6's code-health findings

STATUS: DONE

GOAL: Before the auction, the Reveal, Sort, the godown and the kanakku add five more screens, give the screens one frame, and put back four small things that drifted from LLD. Nothing a player sees changes (*added by doc check 6; accepted by the owner, 2026-12-19*).

BUILD:
- **One screen frame** (`core.ui`; LLD §5 extracts on the third copy): the top bar, the middle that scrolls, and the bottom panel, laid out inside the safe insets so nothing clips (DESIGN §6). `HaggleScreen`, `InspectScreen` and `StallScreen` each repeat that `layout()` today, about 25 lines each: the stall made the second copy (Phase 14) and Inspect the third (Phase 15). The haggle keeps what follows it, "Earlier offers" (DV-2) and the slider's gesture exclusion. `HaggleScreen` shrinks with it (K17).
- **The save's error banner and the Pause card, in one place:** `HaggleScreen` and `InspectScreen` repeat `saveHealth` and `showPause` almost line for line, with no comment naming the other (LLD §5). One helper for both; the stall's banner through it too, if it fits without changing what it shows.
- **HE-12's warning from the view:** `InspectScreen.costLineId` works out "this look takes the last point" itself, from the patience and a look's cost. A screen never works a rule out again (LLD §2.4): the view says whether the next look ends the haggle, and `HaggleRules` decides it.
- **A known fake, one rule:** `OfferedItem` and `OwnedItem` each define a fake's giveaway, the clues seen and `knownFake()` (F4, DR22), and `stock.Clues.inspect` has a copy for each. One place holds the rule, and both items use it.
- **The writer's answer reaches the game once:** `Launch`'s listener calls both flows, and each tells `Game`, so every commit reaches `Game.committed` (or `commitFailed`) twice. Harmless today, since `Game` keeps the highest, but a third flow (the auction's) would make it three. The listener tells the game once, then each flow.
- **Rule tests named for their rules** (LLD §2.4: `rules/Dr08…Test` finds DR8, and so it has through Phase 12a): DR20's and DR21's cases live in `ItemFactoryTest` and `CluesTest`, and DR40's in `DayPlannerTest` and `StallCommandsTest`. They move, or are added, as `rules/Dr20…Test`, `Dr21…Test` and `Dr40…Test`, none weaker.
- **Gradle 8.14.9** (*the owner's yes, 2026-12-19: a 137 MB download from services.gradle.org, free*): 8.14.8's patch, released 2026-12-10, fixes two security vulnerabilities, code injection in Kotlin DSL plugin accessors (rated 9.3) and a repository content filter's `includeModule` matching by regular expression (8.9). Neither applies here: the build scripts are Groovy, and none has a content filter. It's still the one tool that runs everything. The wrapper's URL and its pinned SHA-256; TRD §1.2's row and its source.

OUT OF SCOPE: anything a player sees; K24's fix, which changes what's drawn (the next phase that touches `GameButton`); JUnit 5.14.5, for tests only (the next time a test dependency changes).

EDGE CASES: None new. DV-2, HE-12, SV-5 and IN-1 keep their tests.

TESTS: CODE: `HaggleFlowTest`, `StallFlowTest`, `InspectFlowTest`, `BackDispatcherTest` and `RenderOnDemandTest` pass with every assertion unchanged (*the owner, 2026-12-22: the three flow tests' stand-in for the writer becomes the one listener; the other two pass unchanged*); the rule tests by name; the view's "the next look ends the haggle" agrees with `HaggleRules` at every patience.

READS: LLD §2.4, §5; DESIGN §2.7, §6; TRD §1.2.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. CODE — the three screens lay out through the one frame; in `core`'s main code, `game.committed` is called once, and `InspectScreen` compares no patience → `wc -l` and the greps.
3. USER — on the emulator, the haggle, Inspect and the stall at M and at XL on 316 dp, each once with the save's error banner, match Phase 14's and 15's screenshots → the screenshots side by side; DESIGN §10's 16 answers stand.
4. CODE — if the owner said yes to the download, `./gradlew --version` names Gradle 8.14.9 → the output.

ASK FIRST IF: the frame can't hold one of the three screens without changing what it shows.

DEPENDS ON: Phase 15.

PLAN MODE: No.

PROGRESS:
- **Branch** `phase-15a-refactor`, cut from `main` at `be9362e` (PR #29's merge), 2026-12-19.
- **The plan** (PLAN MODE No; a commit after each item):
  1. **`core.ui.ScreenFrame`:** an abstract `WidgetGroup` holding the top bar, an optional bar under it (the stall's goal), the middle in a `ScrollPane` that never scrolls sideways, and the bottom panel, laid out inside the safe insets, with `setInsets`. The three screens extend it. The haggle's DV-2 collapse and the slider's gesture exclusion run in a hook after the frame's layout. LLD §5 gets a row, §1.2's tree a line.
  2. **The save's error banner in the frame**, for all three screens: which problem shows, its words, and the middle scrolled to its top. Each screen still places it in its own middle, as now. **The Pause card** in one class, `core.haggle.PauseCard`, for the haggle and Inspect.
  3. **`HaggleRules.inspectEndsHaggle(patience)`**, which `inspected` uses too; `HaggleView.lookEndsHaggle()` from it; `InspectScreen.costLineId` reads the view. `InspectRulesTest` checks the view against the rule at every patience.
  4. **`stock.ItemClues`** (package-private): a fake's giveaway and the clues seen, with `fake()`, `knownFake()` and `see()`. `OfferedItem` and `OwnedItem` hold one each, and `Clues.inspect`'s two overloads share one body.
  5. **The writer's answer, to the game once:** `Launch`'s listener tells the game, then each flow's guard and display. *The owner decides first:* the flow tests play the writer by calling each flow's `committed`, and expect the game told through it, so "pass unchanged" and this item can't both hold.
  6. **`rules/Dr20…Test`, `Dr21…Test` and `Dr40…Test`**, from `ItemFactoryTest`, `CluesTest`, `DayPlannerTest` and `StallCommandsTest`, none weaker.
  7. **Gradle 8.14.9:** the wrapper's URL and SHA-256; TRD §1.2's row and its source.
  8. **The proof:** `check`; `wc -l` and the greps; the emulator at M and XL with the banner, beside Phase 14's and 15's shots; `--version`.
- **Item 1, done:** `core.ui.ScreenFrame` (117 lines) lays out the top bar, the stall's goal under it, the middle and the panel, and sets the insets; its `layout()` is final, and the haggle's DV-2 collapse and gesture exclusion run in its `laidOut()` hook. The three screens extend it: `HaggleScreen` 394 → 342 lines, `InspectScreen` 307 → 256, `StallScreen` 318 → 258. The frame's layout is the three's, line for line, so nothing moves. LLD §1.2's tree and §5's table have it. `core`'s 169 tests pass.
- **Item 2, done:** the frame keeps the save's error banner: which problem shows, its words, the middle scrolled to its top, and whether the last save worked (`saveHealthChanged`, `saveBanner`, `saved`). Each screen still puts it in its own middle, as before. `core.haggle.PauseCard` holds the Pause card for the haggle and Inspect. The stall's banner goes through the frame too, and "Leave the game?" reads `saved()`. Checked on the emulator, storage filled as EDGE-CASES §7: the banner on the haggle, Inspect and the stall; Pause and "Leave the game?" saying the last move isn't saved; the stall's banner where Phase 14's was; and the banner gone after the next save, once storage was freed. `HaggleScreen` is 316 lines now.
- **Item 3, done:** `HaggleRules.inspectEndsHaggle(patience)` decides whether a look takes the last point, and `inspected` uses it; `HaggleView.lookEndsHaggle()` carries it; `InspectScreen.costLineId` reads it and compares no patience. The new `InspectRulesTest.he12_theViewSaysALookEndsTheHaggle_exactlyWhenTheRuleEndsIt` checks the view against the rule at patience 1 to the most a customer starts with; `InspectFlowTest`, unchanged, still sees "He'll leave if you look again" at the last point. TRD §5.2's Inspect row and EDGE-CASES HE-12 say so.
- **Item 4, done:** `stock.ItemClues` (package-private, 53 lines) holds a fake's giveaway and the clues seen, with `fake()`, `knownFake()` and `see()`. `OfferedItem` (68 → 59 lines) and `OwnedItem` (132 → 123) each hold one and pass its answers on; `Clues.inspect`'s two overloads share one body. The save's fields are as they were. `logic`'s 342 tests pass. LLD §2.4's DR20 row says where the rule lives.
- **Item 6, done** (before item 5, which waits for the owner): nine tests moved word for word, each renamed `drNN_…`, and a script compared each body before and after: `rules/Dr20FakeOrGenuineFixedAtCreationTest` (2: the same draws make the same item; a new case, that nothing changes it, as its clues are found or when it's bought), `Dr21CluesNeverLieTest` (4, from `ItemFactoryTest` and `CluesTest`) and `Dr40TheDaysCustomersTest` (4, from `DayPlannerTest` and `StallCommandsTest`). `testing.Play` gains `atTheStall` and `waitingBuyer`, which `StallCommandsTest` and the DR40 test share. `logic`'s tests: 343, 0 failures (342 and the new one).
- **Item 7, done:** the wrapper names `gradle-8.14.9-bin.zip` and pins its SHA-256, `a74b0d61…4cb8ff`, which services.gradle.org and gradle.org's release checksums both give. The one download, 136,909,403 bytes, took about 3 minutes; `./gradlew --version` prints `Gradle 8.14.9`, built 2026-12-10. TRD §1.2's row and T30 say so.
- **Item 5, done** (*the owner's answer, 2026-12-22: build the one listener, every assertion unchanged; TESTS says so*): `core.app.SaveResults` (63 lines) is the writer's listener. It tells the game once, then each flow's `saved` or `saveFailed`, which let its tap guard go and show its screen the save health. `Launch` makes it before the game, which needs the writer's sink, and connects the game and both flows once they exist. `HaggleFlow` and `StallFlow` no longer tell the game. In the flow tests, the 32 calls to a flow's `committed` and 2 to `commitFailed` now go through `SaveResults` (30 and 2: where a test told both flows, it now tells the listener once); a diff shows no assertion line touched. `core`'s 169 tests pass, `HaggleFlowTest` 17, `StallFlowTest` 8, `InspectFlowTest` 5, `BackDispatcherTest` 8 and `RenderOnDemandTest` 5. LLD §1.2's app/ line and §4.3 step 3 say so.
- **Item 8, the proof (2026-12-22), on the emulator only** (`Medium_Phone_API_36.1`, Android 16):
  1. **DONE WHEN 1: PASS.** `./gradlew check` on `755724a`, the last code commit: `BUILD SUCCESSFUL in 35s`, the content validator's `289 lines, 0 errors, 0 warnings`, lint, the guards; 701 tests, 0 failures (`logic` 343, `core` 169, `tools` 184, `sim` 5). The pre-push hook passed every check again at each push.
  2. **DONE WHEN 2: PASS.** `extends ScreenFrame`: `HaggleScreen`, `InspectScreen` and `StallScreen`. In `core`'s main code, `game.committed(` and `game.commitFailed(` each appear once, in `core.app.SaveResults`. `InspectScreen` names patience only to show the view's (`patience.show(view.patience(), view.patienceMax())`) and compares none. `wc -l`: `ScreenFrame` 154, `HaggleScreen` 316 (394 before), `InspectScreen` 236 (307), `StallScreen` 244 (318), `PauseCard` 53, `SaveResults` 63, `HaggleFlow` 351, `StallFlow` 156, `Launch` 175.
  3. **DONE WHEN 3: PASS.** At M (density 420) and at XL (font scale 1.3, density 546, about 316 dp): the haggle, Inspect and the stall, each with and without the save's error banner, storage filled by EDGE-CASES §7's method (`shots/p15a-{haggle,inspect,stall}-{m,xl}.png`, `…-banner-{m,xl}.png`, `p15a-stall-xl-scrolled.png`, `p15a-stall-cleared-xl.png`). Side by side with Phase 13's, 14's and 15's shots in `shots/p15a-side-{haggle,inspect,stall}-{m,xl}.png`: the same layout every time; only the game's state differs (other customers and items, ₹305 in cash, and Phase 14's move of the goal bar from the haggle to the stall). The banner sits first in each middle, scrolled to its top, and goes at the next save (09:47 and 09:50). Items 1 and 2 had already shown 0 differing pixels on the same save, old build against new. A crash entry during the full-storage test was Google Play Services (`com.google.android.gms`, ENOSPC), not the game, whose process ran throughout. **DESIGN §10's 16 answers, for the three screens: all yes.** 1 gaps from the scale (the frame lays out as before, line for line); 2 type sizes from the scale; 3 one marigold element, the primary action (Offer, Look closer, Back to the haggle, Start Day 2); 4 left-aligned text; 5 mood is a face and a word ("Firm"), and every profit figure carries its word ("₹90 below market"); 6 ₹, Indian grouping, tabular figures; 7 Rozha One only for what a customer says; 8 nothing under the status or navigation bar; 9 targets 48 dp and 8 dp apart; 10 corners 4, 8 and 24, concentric; 11 shadows only on the panel, the cards and the price tag; 12 nothing clipped or overlapping at XL on 316 dp (the middles scroll, as in Phases 14 and 15); 13 no em dash, "Oops", "Please", "Successfully" or stray exclamation mark; 14 none of §1's patterns; 15 the awning, the counter or a price tag on each; 16 the 4× zoom of the smallest text (the banner at M, `p15a-stall-banner-m-zoom.png`) and the largest (Inspect's title at XL, `p15a-inspect-xl-title-zoom.png`) shows no blur, notch or bleed.
  4. **DONE WHEN 4: PASS.** `./gradlew --version`: `Gradle 8.14.9`, `Build time: 2026-12-10 14:57:38 UTC`.
- **Every emulator setting is back:** font scale 1.0, density 420, the fill files removed, the storage threshold unset.

## Phase 16 — Spike: the auction on a cheap phone

STATUS: DONE

GOAL: Know whether the auction holds 30 fps on LowEnd_A9 with two rival faces, the countdown, and the tick clamped at 100 ms (LLD U11).

BUILD (on branch `spike/auction`, thrown away):
- A synthetic auction scene with 2 faces and a live countdown.
- Force a 2 s frame stall and watch the countdown.
- Measure frame time p95 on LowEnd_A9, and on the borrowed phone.

OUT OF SCOPE: The real auction (Phase 17).

EDGE CASES: HE-5.

TESTS: None kept.

READS: PRD F5, DR16–DR17; TRD §0.4; LLD §6 row 3, §10 U11; EDGE-CASES HE-5.

DONE WHEN:
1. LLD §10's U11 row carries a dated answer with its evidence: frame time p95 on LowEnd_A9 (and on the borrowed phone), and how the countdown behaved through the forced stall.

ASK FIRST IF: 30 fps isn't reachable. The auction's design then changes.

DEPENDS ON: Phase 12.

PLAN MODE: No.

PROGRESS:
- **Branch** `phase-16-auction-spike`, for the answers, cut from `phase-15a-refactor` at `0103fd4` (Phase 15a DONE, not yet in `main`: CURRENT STATE and KNOWN ISSUES moved there), 2026-12-22. It merges after `phase-15a-refactor`. The throwaway code goes on `spike/auction`, which stays local, as Phases 5 and 10 did.
- **The plan** (PLAN MODE No):
  1. **The scene** (`spike/auction`): an auction spike mode behind an intent extra (`--ez auctionSpike true`), over the game, as Phase 10's face spike was. Two rival faces, 96 dp, drawn by `core.art.FaceKit` into textures as the game draws faces, each crossfading to a new mood when its rival bids (150 ms, as `MoodFace` does); the price and who leads; a countdown that starts again at every bid (F5 AC2), in figures and as a bar; two rivals bidding from their budgets each step (O(2), LLD §6 row 3); a new lot when the hammer falls, so a run goes on. While it's open, a frame is asked for every frame. **The step:** each frame's real time, clamped at 100 ms (HE-5).
  2. **The forced stall:** the render thread sleeps 2 s in one frame, at 20 s and 40 s into a run; the log gives that frame's real time, the clamped step, and the countdown before and after.
  3. **The numbers**, through `System.out` (a build that isn't debuggable logs nothing through libGDX, Phase 8a): every second, the p95 and the longest of the render's CPU time (`FrameTimes`, act and draw) and of the time between frames (GPU and the buffer swap included), over the last 300 frames, the stalled frame left out and counted on its own.
  4. **Measure on `LowEnd_A9`:** 3 runs of 60 s each, in the debug build and in one planted with `debuggable = false` and compiled, as Phase 10 did. **The borrowed phone:** the owner's, if it's in hand (TD-23).
  5. **The answer:** LLD §10's U11 row, dated, with the evidence; TRD §0.4's frame-time row and EDGE-CASES HE-5 if the numbers change them. Then delete nothing: `spike/auction` stays local and unmerged.
- **Items 1–3 done (2026-12-22), on `spike/auction` (local, `394ac8b`):** `core.spike.AuctionSpike` behind `--ez auctionSpike true`, read by the debug launcher's hook. The game under it is hidden, since the router takes the screen under a pushed one off the stage, so only the auction draws, as it will. Rivals' budgets ₹1,000–1,600, ₹50 a bid, about 0.6 bids a second each, a 5 s countdown; a new lot at each hammer.
- **A rehearsal, not the answer** (`Medium_Phone_API_36.1`, the PC's emulator, density 2.625, a 252 px face; the debug build, interpreted): between frames p95 19.9–21.0 ms, longest 27–36 ms; the CPU's render p95 9.8–11.5 ms. Both stalls: the frame took 2,008–2,009 ms, the step was 100 ms, and the countdown went 1.48 → 1.38 s and 0.65 → 0.55 s, no bid in that step: the stall slowed the auction, it didn't skip it, even with under a second left. The first try drew the game under the spike too, at p95 25–31 ms between frames: hiding it is what the real auction's screen gives.
- **The owner, 2026-12-22:** use `LowEnd_A9`; skip the borrowed phone. (By then the other `LowEnd_A9` had stopped, so this session started its own.) The owner's own phone is a good one, not a cheap one, and was asleep and locked: it isn't measured here.
- **Item 4 done (2026-12-22), on `LowEnd_A9`** (Android 9, 2 GB, 720 × 1280 at density 2, 60 Hz; x86_64 on the PC, the PC's GPU), after the boot had settled. `spike/auction` gained a control, `--ez auctionSpikeEmpty true` (the same loop and timing, only the background drawn), and the plant (`debuggable = false`, compiled with `cmd package compile -m speed -f`), in local commit `6e64e35`. Each run: force-stop, clear the log, launch, 64 s, then the log; the windows counted are the full 300-frame ones, from each run's own launch line (the first line in a log was the last run's last).

  | Build | Runs | Between frames, p95 (median) | Longest | Windows past 33.4 ms | CPU's render, p95 |
  |---|---|---|---|---|---|
  | Debug | 3 × 60 s, 162 windows | 29.0–37.8 ms (30.8–32.9) | 39–86 ms | 36 | 3.4–7.5 ms |
  | Debug, control | 1 × 60 s | 20.7–36.0 ms (31.2) | 95 ms | 9 | 0.8–2.1 ms |
  | Not debuggable, compiled | 3 × 60 s, 164 windows | 19.2–22.1 ms (19.7–20.2) | 25–29 ms | 0 | 1.6–2.8 ms |
  | Not debuggable, control | 1 × 60 s | 19.5–21.4 ms (20.0) | 32 ms | 0 | 0.4–0.9 ms |

  **The stalls,** 16 (2 a run): the frame took 2,003–2,020 ms, the step was 100 ms, the countdown fell 0.10 s each time (0.42 → 0.32 s at the closest), and no bid landed in a stalled step. Cold start in the compiled build: 559–602 ms (`TotalTime`).
- **Item 5 done:** LLD §10's U11 row carries the answer; TRD §0.4's frame-time row and EDGE-CASES HE-5 point to it. Nothing in the auction's design changes: 30 fps is reached with room in a build players get, and the clamp holds. `spike/auction` stays local and unmerged. `LowEnd_A9` is as it was: the spike build uninstalled (it had no copy of the game), the emulator stopped.
- **DONE WHEN 1: PASS** (the borrowed phone skipped, by the owner): U11 is dated, with frame time p95 on `LowEnd_A9` in both builds and the countdown through the forced stall.

## Phase 17 — The auction

STATUS: DONE

GOAL: Each morning: a 10-second peek, then live bidding against two rivals. The hammer, and the result with every rival's estimate. Leaving costs nothing. A won lot goes into stock.

BUILD:
- **`auction.LotFactory`:** the lot is fixed before the peek (DR15).
- **`AuctionRules`:**
  - rivals bid from their estimate, budget, risk and favourite categories, and see only the peek (DR16)
  - bids are final; a new bid must beat the last; never while leading (HE-4); never with a full godown (DR17, HE-8)
  - leaving (DR18); estimates shown afterwards (DR19)
  - the tick advances at most 100 ms (HE-5); a tap in the hammer's frame counts; a resumed auction restarts its countdown in full (HE-6)
- **The auction screen:** peek, bidding, result; "Not enough cash"; Skip.
- **Pause** hides the peek (HE-11), and losing focus pauses the auction (LC-6).
- **The owed auction result** (LC-3).
- The stall's morning card leads here. **A won lot goes straight into stock,** with a one-line card, until Phase 18 builds the Reveal and Sort.

OUT OF SCOPE: The Reveal and Sort (Phase 18); Today's special lot (Phase 20); the rivals' faces beyond the face kit.

EDGE CASES: HE-4, HE-5, HE-6, HE-8 (bidding), HE-11, LC-3, LC-6.

TESTS: CODE: DR15–DR19, HE-4 to HE-6. INTEGRATION: a kill in the last second resumes paused, with the bids kept. USER: every state, and the notification shade during bidding.

READS: PRD F5, DR15–DR19, §7.7; APP-FLOW §1.7, §1.8 row 5, §2.2; TRD §5.2 (the auction commands); LLD §6 row 3; EDGE-CASES HE-4 to HE-6, HE-11, LC-6.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, listing the DR15–DR19 tests.
2. INTEGRATION — `am kill` in the countdown's last second, then relaunch: the auction comes back paused, with its bids and a full countdown → screenshots before and after.
3. USER — peek; bidding while leading ("You lead"), behind, and with too little cash ("Not enough cash"); the result with estimates; "Leave the auction?" → screenshots; all 16 answers yes.
4. USER — pull the notification shade down for 5 s during bidding: the countdown doesn't move → two screenshots, 5 s apart.
5. PRODUCT — F5 AC1, AC2, AC3, AC4, AC5, AC7, AC8 → each checked.

ASK FIRST IF: Rivals need information beyond the peek to make bidding interesting. That would break DR16.

DEPENDS ON: Phases 14, 15, 15a and 16 (*15a: doc check 6, accepted by the owner 2026-12-19*; the auction is the first new screen on the shared frame).

PLAN MODE: No.

PROGRESS:
- **Branch** `phase-17-auction`, cut from `main` at `6495336` (PR #31's merge, after #30: Phases 15a and 16), 2026-12-22.
- **Read against the docs, before building:** DESIGN has no auction screen yet, so it's built from §2.7's components and written into DESIGN as it's decided. The numbers PRD and TRD leave to tuning are assumed here, each [A], and go into TRD's tuning table. F5 AC7's "walk-in sellers come instead" is read as: the day's customers come as on any day (DR40 brings a walk-in seller every day), and the cash is as it was. `StateReader`'s refusal of an auction still says "Phase 15".
- **The assumptions [A]**, tuning, not rules: a lot of 3–5 items drawn as sellers' are (`ItemFactory`, rarity and fakes as F4); the peek shows 2 of them; bids rise by ₹50 or ₹100 (APP-FLOW §2.2), from an opening price of a third of the peek's worth; the countdown is 5 s, starting again at every bid; each rival values the lot at the peek's worth times the lot's size over the peek's (it sees nothing more, DR16), moved by its own error, more for its favourite categories, and stops past its estimate or its budget; a rival answers a bid after 0.8–2.5 s; the godown's soft limit is 60 (PRD §7.6). The auction's own tuning goes in `tuning.json`, the rivals in a new `content/rivals.json`.
- **The plan** (PLAN MODE No; a commit after each item):
  1. **Content:** `rivals.json` (2 rivals: name, budget range, risk, favourite categories, face kit), the auction's tuning, the `ui_` lines (English in every voice, F13); `ContentPack.rivals()` and `Tuning.Auction`; the validator checks them. TRD §4.4 and the tuning table.
  2. **`logic.auction`:** `Lot` and `LotFactory` (fixed before the peek, DR15); `RivalState`; `Auction`; `AuctionRules` (the peek, the rivals' step from the peek only, DR16; a bid must beat the last, never over the cash, never while leading, never with a full godown, DR17, HE-4, HE-8; leaving pays nothing, DR18; the estimates after, DR19; a tick moves at most 100 ms, HE-5; a resumed auction starts its countdown again in full, HE-6); `PeekView`, `AuctionView`, `AuctionResult`. Tests `rules/Dr15…Dr19`, `He04…He06`.
  3. **`game.AuctionCommands` and the morning:** one auction a morning; open, skip, bid, tick, leave, pause and continue; a won lot into the godown, the price paid once (F5 AC5), each item's cost its share of the price by worth; the owed auction result (LC-3); a commit at the auction's every change but the countdown's (TRD §4.5: at every bid), so a tick between bids commits nothing. LLD §3.1.
  4. **The save:** the auction written and read, its invariants (only in the morning; the leader, the bids, the budgets and the peek hold), the v1 fixture made again (`SaveFormat`'s rule).
  5. **`core.auction`:** `AuctionFlow` (the frame's tick, clamped; taps before the tick in a frame, HE-6; a pause on focus loss, LC-6, and in the background, F5 AC8); `AuctionScreen` on `ScreenFrame`: the rivals' faces, the peek and the hidden items, the price and who leads, the countdown, the bid buttons ("You lead", "Not enough cash", "Godown full"); Pause hides the peek (HE-11); back asks "Leave the auction?" (DR18, DESIGN §6); the result card with every rival's estimate; a won lot's one-line card. The stall's morning: "Go to the auction" and "Open the stall"; once done, "Next auction: tomorrow morning". DESIGN gets the screen.
  6. **The proof:** `check`; the kill in the last second; every state at M and XL; the shade for 5 s; F5's ACs.
- **Item 1, done:** `content/rivals.json`, a fifth source for the pack (Murugan and Selvi: budgets, risk, favourite categories; `logic.content.RivalDef`; the pack refuses fewer than 2, PRD §7.6), and `tuning.json`'s `auction` (`Tuning.Auction`, each number checked as it's read). The rivals' names are a new English-only family, `rival`. Every caller of `ContentPackReader.fromSources` passes the new file. `tools`' `RivalRulesTest` (8): a budget upside down, a risk past 150%, an unknown favourite category, one rival, a name with no line, a peek showing the whole lot and a rival slower than the countdown each fail, naming what's wrong. The validator: `Content: 291 lines, 0 errors, 0 warnings (release rules).` `logic` 343, `core` 169, `tools` 192, `sim` 5 tests, 0 failures. TRD §4.4's `RivalDef` and `MarketDef` rows and the tuning table, CLAUDE.md's line count.
- **Item 2, done:** `logic.auction`: `Lot` and `LotFactory` (DR15), `RivalState`, `Auction`, `AuctionStatus` (peek, bidding, sold, left), `AuctionRules` (open, `nextBid`, `bidAmount`, `refusal`, `placeBid`, `tick`, `pause`, `resume`, `leave`), `AuctionView` (no estimate, no budget, no hidden item) and `AuctionResult` (DR19). A rival's estimate: the peek's worth in their eyes (a favourite category +2,500 bp), scaled to the lot's size, strayed ±2,000 bp; they pay at most the less of their budget and their estimate times their risk. Tests: `rules/Dr15ALotIsFixedBeforeThePeekTest` (3), `Dr16RivalsSeeWhatThePlayerSeesTest` (4), `Dr17BidsAreFinalTest` (4), `Dr18LeavingPaysNothingTest` (3), `Dr19EstimatesAfterTheHammerTest` (2), `He04…` (2), `He05…` (2), `He06…` (3), `He08…` (1); `logic` 367 tests, 0 failures. Two were wrong at first and fixed: DR16's poor player couldn't afford the opening bid, and DR17's watched only for a price rise, though the first bid is at the opening price. LLD §2.4's DR15–DR19 rows, TRD §4.5's `Auction` row.
  - **The tuning, measured** (a throwaway run over 1,000 lots, not kept): a lot is worth ₹4,210 on average; bidding opens near ₹1,360; with only the rivals bidding, a lot goes for ₹1,850, and 12% go unsold; a player with ₹2,500 who bids while the next bid is under 80% of the worth wins 36% of lots, for ₹1,950 against ₹4,150. The rivals' budgets bind before their estimates, so lots come cheap: **a question for the economy's tuning (Q9)**, not this phase.
- **Items 3 and 4, done together** (the game's tests read the state back through the save, so the save came first): `DayState.auction`, the morning's, cleared as the stall opens; `OwedResult.AUCTION`; the save writes and reads the auction, with its lot, rivals, opening bid and `paused`, and the owed result; `Invariants` hold an auction to the morning, its rivals named once, its leader known, a running one's bid within the cash or the rival's budget, nothing owed while it runs, and an owed result to a sold auction; an unknown item or rival in the lot marks a newer save. `game.AuctionCommands` (`current`, `open`, `bid`, `tick`, `pause`, `resume`, `leave`, `continueToStall`) and `AuctionStep`; `Game.haggling()` and `Game.inAuction()`, and `atStall()` is neither; `HaggleFlow` asks `haggling()`. A won lot: paid once, each item into the godown at its share of the price by worth, put on display where a slot is free, and found. A running auction loaded from the save comes back paused (F5 AC8). The stall's step says `auctionAvailable` and `auctionDone`.
  - Tests: `game.AuctionCommandsTest` (9: one a morning, a stale tap, only a change committed, a won lot paid once and into the godown, a lost lot's cash unchanged, leaving while leading, the result across a restart, a restart mid-bidding paused with its bids and a full countdown, pause and resume saved); `persist.AuctionSaveTest` (5: read back exactly, and four damaged auctions unreadable). `SaveCodecTest.aFeatureThisBuildDoesntHave_isRefused_notDropped` named the auction as the feature still to come; this build reads auctions, so it names the Reveal (Phase 18) instead, and an empty auction is refused as malformed. `logic` 381, `core` 169, `tools` 192, `sim` 5 tests, 0 failures. LLD §3.1, TRD §5.2's note, EDGE-CASES LC-3, `SaveFormat`'s note.
- **Item 5, done:** `core.auction`: `AuctionFlow` (the frame's clock, each frame clamped to 100 ms through `AuctionCommands.advance`, which makes no view, so a frame that only moves the clock makes nothing, LLD §6; taps before the tick, HE-6; Pause, focus loss and the background pause the auction itself, F5 AC8, LC-6; back asks "Leave the auction?" with the auction paused under it, or Continues on the result), `AuctionScreen` on `ScreenFrame`, `AuctionMiddle`, `AuctionCards` and `AuctionDisplay`. The rivals' faces: `Styles.rivalFaces`, two `FaceTextures`, and `MoodFace` takes its textures. The router's `AUCTION`, `BackDispatcher.row` for its back (the constructor, and `BackDispatcherTest`, unchanged), `SaveResults` tells the auction's flow too, and the app reopens the auction where the save says. The stall's morning: **Open the stall** and **Go to the auction** side by side, then "Next auction: tomorrow morning." 32 `ui_` lines and a `{rival}` placeholder (`LongestFills`); `Content: 323 lines, 0 errors`. DESIGN §2.7 gets the auction screen.
  - Tests: `core.auction.AuctionFlowTest` (6: the clamp, the peek to bidding, Pause, back's question and Stay, Leave to the stall's morning with nothing paid, the result and Continue). `LongestFillsTest` pinned the placeholder list; it now pins it with `{rival}` and checks its longest fill. `logic` 382, `core` 175, `tools` 192, `sim` 5 tests, 0 failures.
  - On the emulator: the morning's two buttons; the peek (two items, "1 more in the sack, unseen", 7 s left); bidding with ₹305, both buttons "Not enough cash"; a lot opening above both rivals' budgets, so "No sale" with both estimates; Continue to "Next auction: tomorrow morning."
- **Item 6, the proof (2026-12-22), on the emulator only** (`Medium_Phone_API_36.1`, Android 16; a fresh game, played to each next morning, its cash raised once to ₹6,000 through CLAUDE.md's save-fixture method for the XL run):
  1. **DONE WHEN 1: PASS.** `./gradlew check`: `BUILD SUCCESSFUL`; `logic` 382, `core` 175, `tools` 192, `sim` 5 tests, 0 failures; `Content: 324 lines, 0 errors, 0 warnings`. The DR15–DR19 tests: `Dr15ALotIsFixedBeforeThePeekTest` (3), `Dr16RivalsSeeWhatThePlayerSeesTest` (4), `Dr17BidsAreFinalTest` (4), `Dr18LeavingPaysNothingTest` (3), `Dr19EstimatesAfterTheHammerTest` (2); with `He04…` (2), `He05…` (2), `He06…` (3) and `He08…` (1).
  2. **DONE WHEN 2: PASS, with one gap.** Home with 730 ms on the countdown (a script read the time bar's fill from screenshots and pressed Home inside the last second; three earlier tries were late or saw a rival bid reset the clock), then `am kill` (the process gone), then a cold launch: the auction came back paused, the lot covered, the price as saved, and Resume started the countdown again in full (`shots/p17-side-kill-m.png`; the save read `paused true, countdownMs 730` before the kill). **The gap:** nobody had bid on that lot, so "its bids" kept is the opening price; a bid kept across a restart is `AuctionCommandsTest.aRestartMidBidding_resumesPaused_withItsBids_andAFullCountdown`. **The proof found a bug here, fixed** (`762f077`): the restart's Pause card didn't show, so back asked "Leave the auction?"; `AuctionScreen.shown()` now forgets the cards the router cleared.
  3. **DONE WHEN 3: PASS.** At M and at XL (font scale 1.3, density 546): the morning's two buttons (`p17-morning-m`, `-xl`), the peek (`p17-peek-final-m`, `p17-peek-xl`), Pause over the peek with the lot covered (`p17-pause-peek-m`, `-xl`), leading with "You lead" on both buttons (`p17-leading-final-m`, `p17-leading-xl`), behind (`p17-bidding-final-m`, `p17-behind-xl`), too little cash, "Not enough cash" (`p17-not-enough-m`, `p17-kill-before-m`), the result with every rival's estimate, won and lost (`p17-result-won-m`, `p17-result-lost-m`, `p17-result-xl`), "Leave the auction?" (`p17-leave-card-m`, `-xl`), "Next auction: tomorrow morning." (`p17-morning-done-xl`). **DESIGN §10's 16 answers: all yes,** after two fixes the questions found: the countdown on its own row fell below the fold at XL (12), and a plain price left the screen with no awning, counter or price tag (15); the price is now on the tag, with the countdown on its row (`p17-side-final.png`). 1 spacing and 2 type from the scales; 3 one marigold button (the least bid, Go to the auction, Resume, Leave auction, Continue); 4 left-aligned; 5 each rival a face and a word (Bidding, Leads, Out), money with its words ("paid", "thought it worth"); 6 ₹, Indian grouping, tabular; 7 no Rozha One (nobody speaks here); 8 inside the insets; 9 48 dp targets 8 dp apart; 10 corners 4, 8, 24; 11 shadows on the panel, the cards and the tag only; 12 nothing clipped at XL on 316 dp, the middle scrolls (K25); 13 no em dash, "Oops", "Please" or stray "!"; 14 none of §1's patterns; 15 the price tag; 16 the 4× zoom of the smallest text (a rival's word, `p17-caption-m-zoom.png`) and the largest (the price, `p17-price-m-zoom.png`): clean.
  4. **DONE WHEN 4: PASS.** The shade pulled down for 5 s during bidding: the auction paused at once and nothing moved; the save read `paused true, countdownMs 3887, ₹950, Selvi` at 11:44:39 and again at 11:44:44 (`shots/p17-side-shade-m.png`; the Pause card covers the figures on screen, so the save's countdown is the number compared).
  5. **DONE WHEN 5: PASS.** F5 AC1: a 10-second peek of 2 items, "N more in the sack, unseen", then bidding; Open the stall skips it. AC2: each bid shows the new price and who bid, and the countdown starts again (the shots, 5.0 s after a bid). AC3: "Not enough cash" on the buttons past the cash; a rival never past their budget (`Dr16…`). AC4: the result names the winner and the price, and every rival's estimate. AC5: won for ₹1,950, cash ₹2,500 → ₹550, once; 5 items into the godown, 4 on display, "Found 5 of 40" (`p17-after-won-m`; `AuctionCommandsTest`). AC7: lost to Selvi for ₹1,000, cash still ₹2,500; the day's customers came as any day. AC8: Home and the shade each paused it, saved, with nobody bidding.
  - **Also seen:** the owed result after a cold restart and after a reinstall (LC-3); a switch from XL to M mid-auction rebuilt the screen, which carried on (LC-2). Lots can open above both rivals' budgets and go unsold (K26). The emulator's `/data/local/tmp/game.json`, an older test save, now holds this run's save. Every setting is back: font scale 1.0, density 420, the storage threshold unset.

## Phase 17a — Refactor: doc check 7's findings

STATUS: DONE

GOAL: Before the Reveal, Sort and the godown add three more screens, fix the one bug the auction shipped with, and take out what's now written three times. Nothing else a player sees changes (*added by doc check 7, accepted by the owner, 2026-12-22*).

BUILD:
- **A result outranks Pause in the auction too (K27).** The hammer falls, its commit is still being written, and the game loses focus or goes to the background: `AuctionFlow` keeps Pause open, so the result card never shows, and after Resume every button is disabled. `HaggleFlow.show` already closes Pause when a result comes; the auction does the same. The failing test first. With it, focus lost while the auction is still opening: the peek must come up paused, not run under the shade (LC-6).
- **One home for what every flow does with a save** (`core.app`; LLD §5 extracts on the third copy): `HaggleFlow`, `StallFlow` and now `AuctionFlow` each define `saved`, `saveFailed`, `busy` and the busy check, almost line for line. Phase 18 would add three more.
- **The screens' wiring out of `BazaarBossGame`:** 348 lines (265 after Phase 13a, 314 before Phase 17), past the 300 at which LLD §9 splits a class, and its `rebuild` is past 50. What each flow opens and closes, and the methods that build each screen, move into one class in `core.app`, so a new screen adds a line there and nothing to the shell.

OUT OF SCOPE: anything else a player sees; K24; the auction's numbers (K26); the other classes between 300 and 400 lines, each still doing one job.

EDGE CASES: LC-3, LC-6, HE-6, IN-1.

TESTS: CODE: K27's two cases in `AuctionFlowTest`, each failing before its fix; `HaggleFlowTest`, `StallFlowTest`, `InspectFlowTest`, `AuctionFlowTest` and `BackDispatcherTest` pass with every existing assertion unchanged.

READS: LLD §2.4, §5, §9; EDGE-CASES LC-3, LC-6, HE-6; APP-FLOW §1.7.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, with K27's tests failing before the fix and passing after.
2. CODE — `saved` and `saveFailed` are defined once for the three flows, and `BazaarBossGame` is under 300 lines → the greps and `wc -l`.
3. USER — on the emulator, at M: the haggle, Inspect, the stall and the auction each open, pause, come back from Settings and close as before, and match Phase 15a's and 17's screenshots → screenshots; DESIGN §10's 16 answers stand.

ASK FIRST IF: one home can't hold the three flows without changing what one of them does.

DEPENDS ON: Phase 17.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-22** on `phase-17a-refactor`, cut from `main` at `49883a0` (doc check 7 merged, PR #33).
- **The plan** (no plan mode):
  1. **K27, the failing tests first,** in `AuctionFlowTest`: a pause while the hammer's commit is in flight still ends on the result, Pause gone; and focus lost while the auction is opening brings the peek up paused. Then the fix in `AuctionFlow`: `show` closes Pause when a result comes, as `HaggleFlow.show` does; `pause` reaches an auction that's opening, and `begin` reads whether it's paused from the game, as a restart does. In `AuctionScreen`, a card waits while Settings covers the screen (`shown` brings it), so a result can't open over Settings.
  2. **`core.app.ScreenFlow`,** the three flows' base: the game, the display, the tap guard, `saved`, `saveFailed`, busy and the busy check, once. Its `Display` holds the two methods every screen's display repeats. `submit` stays in each: they differ (the auction shows the latest step, not its own).
  3. **`core.app.Screens`:** what each flow opens and closes, the methods that build each screen, the router, the cards, back's table and the rebuild of the stack. `BazaarBossGame` keeps the lifecycle, the stage, the styles, the frame and the dev hook.
  4. **The proof:** `check`, the greps and `wc -l`, then the emulator at M against Phase 15a's and 17's screenshots; the docs (LLD §1.2, §2.4, §5, §9; EDGE-CASES LC-6, HE-6).
- **Item 1 done (2026-12-22), K27:** both tests failed first, on their own assertions ("a result outranks Pause" and "it comes up paused"), then passed; the 8 `AuctionFlowTest` cases and the other flow tests pass, no existing assertion touched. Seen on the emulator at M: the peek, Pause, Settings and back to Pause, "Leave the auction?" and Stay, the shade, a bid, the result and Continue, with nothing in the crash buffer.
- **Found while fixing it:** a result that lands while Settings covers the haggle opens its card over Settings, and its Continue then takes Settings away instead of the haggle (by reading; it needs Settings tapped within one save). The auction doesn't do it, since item 1 holds its cards back while it's covered. The haggle's is outside this phase: K28.
- **Item 2 done (2026-12-22):** `core.app.ScreenFlow` holds `saved`, `saveFailed`, the busy check and what the screen is told, once; `HaggleFlow` (351 → 322 lines), `StallFlow` and `AuctionFlow` extend it, and their displays share `ScreenFlow.Display`. `core`'s 177 tests pass, no existing assertion touched. On the emulator, 15 shots of the stall, the haggle, Inspect and Settings match item 1's build to the pixel, and the auction's 11 differ only in its moving time bar and countdown.
- **Item 3 done (2026-12-22):** `core.app.Screens` (209 lines) holds what each flow opens and closes, the methods that make each screen, the stack's rebuild and back's table. `BazaarBossGame` is 216 lines, from 348, and its `rebuild` 15. A new screen adds nothing to the shell.
- **Item 4, the proof (2026-12-22),** on `Medium_Phone_API_36.1` only, at M:
  - **DONE WHEN 1: PASS.** `./gradlew check` → `BUILD SUCCESSFUL`, 756 tests, 0 failures (logic 382, core 177, tools 192, sim 5). K27's two tests failed before the fix on their own assertions, and pass after it.
  - **DONE WHEN 2: PASS.** `grep -rnE "void (saved|saveFailed)\("` in `core/src/main` finds `ScreenFlow`, and the interface it implements in `SaveResults`; nothing else. `wc -l`: `BazaarBossGame` 216.
  - **DONE WHEN 3: PASS.** The same scripted walk on `main`'s build and this one: 15 shots of the stall, "Leave the game?", Settings, the haggle, Pause, Inspect, a look, an offer, the Lesson and the stall after it, **identical to the pixel** below the status bar. The auction's: the morning, Pause, Settings, Pause again, "Leave the auction?" and the shade identical; the peek and the bidding differ only in the moving time bar, the countdown, and the pictures' first second (K29). The result and the stall after it match item 1's build. Beside Phase 15a's and 17's shots: `shots/p17a-side-m.png`. DESIGN §10's 16 answers stand, since nothing drawn changed.
  - **Also:** a font-size change with Settings over Inspect over the haggle, and with the auction paused, makes the stack again as it stood; the dev menu opens and closes; a newer save shows its block, and back leaves the app (`shots/p17a-newer-save-m.png`); the shade straight after "Go to the auction" (`shots/p17a-opening-shade-m.png`). The crash buffer stayed empty.
  - **Not seen on a screen:** K27's own moment, one save of 8–20 ms, is too short to hit by hand; its proof is the test.

## Phase 18 — The Reveal, Sort and the godown

STATUS: DONE

GOAL: A won lot empties from the gunny bag, item by item (the game's one motion moment), then Sort keeps or scraps each item behind one confirmation. The godown lists everything, with a filter, sorting and two kinds of empty state.

BUILD:
- **The Reveal:**
  - each item takes 280 ms, then a 120 ms gap; a tap shows the next at once; back shows them all
  - with animations off, items simply appear
  - it resumes after a kill (F5)
- **Sort:**
  - every item starts as Keep; marking scrap and confirming shows one card, "Scrap 3 items for ₹120?"
  - back keeps everything
  - taps are ignored for the first 400 ms (IN-5)
- **The godown screen:**
  - filter by category; sort by price paid, condition or newest, with `id` as the tiebreak
  - "Found X of 40"; Inspect, display and scrap from each row
  - its empty states: never had any, and filtered to nothing; empty wins over filtered (EF-2)
- **The soft limit of 60:** at or over it, bids and purchases say "Godown full" (HE-8). *Phase 17* built the bids' half; buying from sellers is left, and reads the same number, which moves out of `tuning.json`'s `auction` since it's no longer the auction's alone (*doc check 7*).
- **Scrap prices.** The simulator's buy-to-scrap bot must lose money, and scrap never fills the goal bar (HE-2).

OUT OF SCOPE: Godown auctions (later, PRD §5); a recycled list (needed only if the limit ever goes).

EDGE CASES: IN-5, EF-2, HE-8, HE-2, DV-8 (the Reveal with animations off).

TESTS: CODE: Sort's decisions; the soft limit; the scrap price. The simulator: buy-to-scrap loses. INTEGRATION: a kill mid-reveal resumes, with the items already out in stock. USER: every state.

READS: PRD F5 AC6, AC9, AC10, F9, §7.6, §7.9; DESIGN §4 (the reveal); APP-FLOW §1.7, §1.8 rows 6a, 6b, 7; LLD §6 row 6; EDGE-CASES IN-5, EF-2, HE-2, HE-8.

DONE WHEN:
1. CODE — `./gradlew check` passes, and the simulator's buy-to-scrap bot loses money → the output and the report.
2. INTEGRATION — `am kill` mid-reveal, then relaunch: the items already out are in stock, and the rest come out → screenshots.
3. USER — the Reveal (normal, and with `animator_duration_scale 0`); Sort with the scrap card; the godown with items, filtered to nothing, never had any, and empty with a filter on → screenshots; all 16 answers yes.
4. PRODUCT — F5 AC6, AC9, AC10; F9 AC1–AC4 → each checked.

ASK FIRST IF: The soft limit needs a rule PRD §7.6 doesn't give.

DEPENDS ON: Phases 17, 17a and 15 (*17a: doc check 7*).

PLAN MODE: No.

PROGRESS:

- **Branch:** `phase-18-reveal-sort-godown`, cut from `main` at `657e993` (Phase 17a merged, PR #34).
- **The docs, checked before building:**
  - TRD's saved `reveal` was `{lotSeq, nextIndex, decisions}`. It becomes `{lotSeq, itemIds}`, the items already out, in order: Sort needs their ids, and a load can check each against the lot. **Sort's marks aren't saved:** they're the screen's until confirmed, so a restart finds every item on Keep.
  - Phase 17 put a won lot into the godown at the hammer. F5 wants each item in as it comes out, so that moves to the Reveal; `AuctionCommandsTest`'s won-lot case pinned the interim and changes with it. `SaveCodecTest` used the Reveal as its feature still to come.
  - "An all-junk lot" (PRD §6, 6b): the game can't call a lot junk without giving away a fake nobody has inspected. So it's the player's call: with every item marked, the button reads "Scrap all for ₹X".
- **The plan:**
  1. **The Reveal in the rules and the save.** `auction.Reveal`; the hammer takes the price and starts it; `game.RevealCommands`: next, all. Each item is one commit: into the godown at its share of the price, and found (F4). It goes on display once kept (F6 AC8), after Sort. The save's invariants.
  2. **Sort, scrap and the godown in the rules.** `stock.ScrapRules`, `RevealCommands.sort`, `game.StockCommands` (the list, a free Inspect, scrap), `stock.GodownView` (filter, order, `id` as the tiebreak). The limit moves to `tuning.json`'s top level, and buying from sellers reads it.
  3. **The simulator's buy-to-scrap bot,** its report, and its gate in `check`.
  4. **The Reveal and Sort screens,** with the gunny bag drawn in code.
  5. **The godown screen,** Inspect for the player's own items, the stall's way in, "Godown full" on the haggle, and K28.
  6. **The proof,** the docs, CURRENT STATE.
- **Item 1 done (2026-12-22), the Reveal in the rules and the save:** `auction.Reveal` and `RevealRules` (each item's share of the price, moved from the hammer), `game.RevealCommands` (next, all) and `RevealStep`, `stock.OwnedItemView` and `ScrapRules`, `Game.revealing`, the save's `reveal` and its invariants. `RevealCommandsTest` (6) and `RevealSaveTest` (5) are new; `AuctionCommandsTest`'s won-lot case now stops at the full bag, and `SaveCodecTest`'s feature still to come is the loan. **Until item 4 the app has no Reveal screen,** so a won lot stops at the stall on this branch.
- **Item 2 done (2026-12-22), Sort, scrap and the godown in the rules:** `RevealCommands.sort`; `game.StockCommands` (the list, a free Inspect, scrap) with `GodownStep` and `ItemStep`; `stock.GodownView` and `ScrapRules`; `Wallet.receiveForScrap`, which the goal bar never sees; `Tuning.godownFull`, which bids and buying both ask (`godownLimit` is `tuning.json`'s own now). `SortTest` (6), `StockCommandsTest` (6) and `GodownViewTest` (5) are new, and `He08TheGodownLimitTest` gains the buying half (2).
- **Item 3 done (2026-12-22), the buy-to-scrap bot:** `sim.BuyToScrap`, its report `sim/reports/buy-to-scrap.csv`, and its gate `He02BuyToScrapLosesTest` (3). `./gradlew sim:run` → `HE-2 holds: buying to scrap loses on every item. Bought at each seller's lowest price, 8000 items cost Rs 9010325 and scrap for Rs 1148000; the best single item made Rs -40.` The tournament's own report is unchanged. **Auctions checked too, by a throwaway run (not kept):** of 5,000 lots, 316 opened below their scrap value, and a bidder who bought only to scrap won none of them.
- **Item 4 done (2026-12-22), the Reveal and Sort screens,** and Inspect for the player's own item, moved here from item 5 because Sort's rows open it. In `core.auction`: `RevealFlow`, `RevealScreen`, `SortFlow`, `SortScreen`, `LotTile`; in `core.godown`: `ItemFlow`, `ItemScreen`; the bag in `core.art.SackArt`. A won lot's result now says "3 items are in the sack." with **Open the sack**. Drawn by more than one feature, so in `core.ui`: `GoodsRow` and `Scenery` (moved, `GoodsRowTest` with every assertion unchanged), `Purse`, `ClueList`, `ScrapCard`. New tests: `RevealFlowTest` (7), `SortFlowTest` (7), `ItemFlowTest` (2), `SackArtTest` (3), `TapListenerTest` (1), back's rows and the insets (2). **Found by looking at it, and fixed:**
  - After a restart the show was over before the bag was drawn: its clock now waits for the drawing, 2 s at the most.
  - A tapped tile stayed drawn pressed, as K24's buttons do: `core.ui.TapListener` asks for the frame that clears it, for tiles, list rows and the stall's slots. K24 stays open for buttons.
  - Sort's first frame was drawn under the status bar: `ScreenRouter` now gives a screen the insets as it comes on top.
  - At XL, marking a tile changed its height and moved the ones below: Inspect goes under the words there.
- **Item 5 done (2026-12-22), the godown screen:** `GodownScreen`, `GodownCards`, `GodownFlow`, `GodownDisplay`; `GodownView.full`; the stall's "Godown: 12 of 60" button; "Godown full" on the haggle's Offer button. `ListRow` gains a price at its end, a selected border, more than one note and a resting title. `ScreenFrame`: a hidden panel takes no height. `GodownFlowTest` (8) is new, and `GodownViewTest` gains the limit (1). **Decided:** the order is kept between openings, the filter isn't, so nobody comes back to a list that hides things; an item a waiting customer wants offers only Inspect (HE-7).
- **K28 reproduced, then fixed:** with a throwaway 4 s delay in the save writer, Accept, the shade down and up, then Settings put "Deal done" over Settings. With the fix Settings stays clean, and the card shows on the way back (`shots/p18-k28-before.png`, `p18-k28-after-settings.png`, `p18-k28-after-back.png`). By hand only: `core`'s tests don't build screens.
- **Item 6, the proof (2026-12-22),** on `Medium_Phone_API_36.1` only, a debug build. Screenshots are `shots/p18-…`, at M (`-m`), XL (`-xl`) and XL on 316 dp (`-xl-narrow`).
  - **DONE WHEN 1: PASS.** `./gradlew check` → `BUILD SUCCESSFUL`, 826 tests, 0 failures; the validator: 377 lines, 0 errors, 0 warnings. `./gradlew sim:run` → `HE-2 holds: buying to scrap loses on every item. Bought at each seller's lowest price, 8000 items cost Rs 9010325 and scrap for Rs 1148000; the best single item made Rs -40.` The report: `sim/reports/buy-to-scrap.csv`.
  - **DONE WHEN 2: PASS.** Home, then `am kill` with two of three items out: the save held those two, and the relaunch (`LaunchState: COLD`) showed them on the counter, brought out the third, then opened Sort (`p18-kill-mid-reveal.png`). A first try killed nothing (too soon after Home) and wasn't counted.
  - **DONE WHEN 3: PASS.** The Reveal (`p18-reveal-m.png`) and with `animator_duration_scale 0` (`p18-reveal-animations-off-m.png`: the items fade in where they belong); Sort, marked, and the scrap card; the godown with 12 items, by category and condition, filtered to nothing, empty, empty with a filter on after its last item was scrapped, and full at 60; an item's card, and one a customer wants; the haggle's "Godown full"; the player's own Inspect. The save error on all four new screens, with the storage full (`p18-…-error-m.png`). "Never had any" and "nothing held now" are one state with one wording. DESIGN §10: all 16 yes. *On 9:* Sort's Inspect button sits inside its tile, so a near miss marks the tile, which another tap undoes.
  - **DONE WHEN 4: PASS.** **F5 AC6:** every item starts on Keep with its scrap value; two marked gave "Scrap 2 items for ₹80?"; scrapping paid at once (item 4: ₹900 → ₹930). **AC9:** items drop one at a time, at one pace whatever they're worth, with no flash, count-up or coins; the reveal has no sound yet, so the sound half is checked when it gets one. **AC10:** back empties the bag at once (`p18-reveal-back-m.png`), and back on Sort with one item marked kept all three (`p18-sort-back-keeps-all-m.png`). **F9 AC1:** Brass, best condition first (`p18-godown-brass-by-condition-m.png`), and the three orders. **AC2, AC3:** the two empty states, word for word; Clear filter brings the list back. **AC4:** Inspect, on and off display (the save's slot 0 → none → 0) and scrap (₹3,550 → ₹3,750), each from the godown.
  - **Found by the proof, and fixed:** scrolling 60 items drew all 60 on every frame. `core.ui.ListMiddle` tells the list what's in view (`ListMiddleTest`, 2). One slow drag through 60 items, the CPU's part at p95: 222 ms before, 60 ms after, about what the stall costs on this emulator today (64 ms). The numbers are inflated by a debug build and a PC short of memory: only the comparison counts, and Phase 29 measures a phone. Two smaller ones: on 316 dp at XL a row's condition wrapped beside its price, so the price now moves under it; and a full godown scrolled to its end came back from Inspect one line higher, so `ScreenFrame.keepScroll` holds its place through the rebuild (identical to the pixel after).
- **The code review (2026-12-22), one finding, fixed** on `phase-18-review-fix`: on the Reveal, the save's error banner scrolled out of sight. `RevealScreen.laidOut` scrolled to the last item on every layout, so with a lot taller than the screen it undid the jump to the top that shows "Couldn't save". Reproduced by hand, because `core`'s tests don't build screens: XL text on 316 dp, the storage kept full, then **Open the sack** (`shots/p18-review-banner-before.png`: the third item pushes the banner off). Now the middle stays at its top while a save is failing (`p18-review-banner-after.png`), and still follows the items when saves work (`p18-review-follow.png`, on a 1,700 px screen). The cost: with the storage full, the last items can land below the fold, and Sort lists them all next. No other screen scrolls on a layout. `./gradlew check`: 826 tests, 0 failures.

## Phase 19 — The kanakku, the goal and the tier-up

STATUS: DONE (2026-12-22)

GOAL: The day ends on the kanakku, a single screen: best deal first, tomorrow's teaser last. The goal bar fills only from haggled profit, starting at 20% (Periyappa's gift). Upgrading turns the stall into a shop, free, once.

BUILD:
- **`day.Kanakku`:**
  - the order: the best deal, the day's profit, reputation, today's deals, the best deal ever, the teaser (DR29)
  - "No deals today"; "Your first deal will show here."; a loss shown with a Lesson
- **`player.Goal`:**
  - profit since the last tier, only rising, only from haggled sales; a 20% head start; capped at 100% (DC-2)
- **The goal bar on the stall:** "₹18,400 of ₹25,000". *Phase 12a (2026-12-14)* built a first goal bar, fed by haggled profit, and Phase 14 moved it onto the stall; this phase ties it to the tier-up (*doc check 6: it said this phase moves it*).
- **Upgrade on the kanakku** opens the tier-up card, once per tier, owed across a restart (LC-3).
- After the shop: the showroom reads "Coming in an update", and the next goal is "Find all 40 items" (Q7's recommendation).
- **The teaser** comes true the next day (DR27).
- **Q5, an unknowing sale** (*decided by the owner 2026-12-15*; moved here from Phase 15): when a buyer finds out a fake you didn't know was fake, reputation drops by a third of bad faith's, shown on the kanakku as a Lesson ("A buyer found out the lamp was fake").

OUT OF SCOPE: The shop link on the tier-up card (Phase 37); the showroom's content (after G3).

EDGE CASES: DC-2, LC-3 (the tier-up), HE-2 (scrap never fills the bar).

TESTS: CODE: DR27, DR29; F7 AC1–AC4; DC-2. INTEGRATION: a kill during the tier-up card shows it again, once. USER: every state.

READS: PRD F7, F10, DR27, DR29, Q6, Q7; APP-FLOW §1.8 row 8, §2.2; DESIGN §4 (the tier-up is plain), §7; EDGE-CASES DC-2.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. INTEGRATION — `am kill` while the tier-up card shows, then relaunch: it shows again, and not a third time → screenshots.
3. USER — the kanakku with deals, with none, with a loss and its Lesson, and with the first deal ever; the goal bar at 20%; the tier-up card; the shop's next goal → screenshots; all 16 answers yes.
4. PRODUCT — F7 AC1–AC4; F10 AC1–AC5 → each checked.

ASK FIRST IF: Q7 (what comes after the shop) is still open. Its recommendation is in PRD §10.

DEPENDS ON: Phase 14.

PLAN MODE: No.

PROGRESS:

- **Branch:** `phase-19-kanakku-goal-tier-up`, cut from `phase-18-review-fix` (Phase 18's one review fix, not in `main` yet), so that merges first.
- **Q7, decided by the owner (2026-12-22), as recommended:** after the shop, the showroom reads "Coming in an update", with no bar; the goal is "Find all 40 items", then "Beat your best deal (₹X)" with a line saying more of the bazaar arrives in updates.
- **The docs, checked before building:**
  - TRD clears the day's deals as the day ends, but a restart must come back to the kanakku (APP-FLOW §1.3). So the save's day gains a `kanakku`, only in the evening: a copy of the day's deals, what found-out fakes cost, and whether it's still open. The next morning clears it.
  - PRD §6 row 8 names the kanakku's way out "Close for the day", and DR40 has since given that button to the trading stall. Here it's **Continue**.
  - TRD's `TierDef`: v1 has two tiers and one step between them, so the numbers stay in `tuning.json`, as the auction's did for `MarketDef`. The shop's display slots join them: 6, against the stall's 4 [A, Q9].
  - Phase 20's title says teasers, but its BUILD has none, and DR27 is in this phase's tests: they're built here.
- **The plan:**
  1. **The goal and the tier-up in the rules and the save.** `player.Tier`; `Goal`: when the upgrade is there, the upgrade, and the goals after the shop; `game.DayCommands`: upgrade, and its owed result; the shop's slots.
  2. **The kanakku in the rules and the save.** `day.Kanakku`; found-out fakes (Q5); `day.Teasers` with `content/teasers.json`, chosen only when it can come true, and kept as the stall opens (DR27).
  3. **The screens:** the kanakku, the tier-up card, the goal bar after the shop, and where the launch and back lead.
  4. **The proof,** the docs, CURRENT STATE.
- **Items 1 and 2, DONE (2026-12-22):** the goal, the tier-up, the kanakku, found-out fakes and the teasers, in the rules and the save.
  - `:logic:test` 444 passed, `:tools:test` 197, `:core:test` 209; the validator: 416 lines, 0 errors; `sim:run`: DR11, DR11a and HE-2 hold, both reports unchanged.
  - On the emulator: closing day 11 saved an open kanakku and the teaser "a busy shopper wants an old toy"; day 12's first customer was a busy shopper, asking for the tin car.
  - **A bug its own test caught:** `StallCommands` still gave the shop the stall's 4 display slots, so the shop's two new ones couldn't be filled (`DayCommandsTest.theShopsSixthSlot_holdsAnItem_acrossARestart`).
  - **The golden replays were recorded again:** each day's end now draws a teaser and the save has the evening's kanakku, so every hash changed, and every customer from day 2. Day 1's moves are as they were.
  - No existing test's assertion changed. Existing tests that build a save, a deal or the content sources by hand got the new arguments.
- **Item 3, DONE (2026-12-22):** the screens. `core.kanakku`: `KanakkuScreen`, `KanakkuFlow`, `KanakkuMiddle`; the goal bar's words after the shop and with Periyappa's gift; "Your shop, day N".
  - `:logic:test` 444 passed, `:core:test` 218, `:tools:test` 197; the validator: 419 lines, 0 errors.
  - On the emulator: the last customer's deal → Continue → the kanakku → Upgrade → the card → the shop's evening → day 12. Every state at M; XL text at 411 and 316 dp.
  - **The teaser sits in the panel,** above the buttons, not at the end of the scroll: on a long day it was below the fold, and it's the line that brings a player back (DR29: "ends on").
  - **Storage full while upgrading:** the card shows, the banner sits on top of the kanakku, and the shop is saved as soon as there's room.
  - The stall hides "Found X of 40 items" while the goal bar says the same.
  - `Screens` is now 321 lines, past LLD's 300: for the doc check.
- **Item 4, the proof (2026-12-22),** on `Medium_Phone_API_36.1` only, a debug build. Screenshots are `shots/p19-…`, at M (`-m`), XL (`-xl`) and XL on 316 dp (`-xl-narrow`).
  - **DONE WHEN 1: PASS.** `./gradlew check` → `BUILD SUCCESSFUL`, 868 tests, 0 failures; the validator: 419 lines, 0 errors, 0 warnings. `sim:run`: DR11, DR11a and HE-2 hold, both reports unchanged.
  - **DONE WHEN 2: PASS.** A double tap on Upgrade upgraded once (cash ₹3,915 before and after). Home, then `am kill` with the card up: the relaunch showed it again. Continue, then killed again: no card (`p19-kill-1.png` to `-5.png`).
  - **DONE WHEN 3: PASS.** The kanakku with deals (`p19-kanakku-m.png`), with none, with a loss and its Lesson (`-lessons-m`), with only a loss, with only purchases, the first deal ever, 8 deals, a full bar, the shop's goal and all 40 found; the bar at 20% on a new game (`p19-new-game-gift-m.png`); the tier-up card; the shop's evening and morning; storage full (`p19-kanakku-error-m.png`, `-xl-narrow`). DESIGN §10: all 16 yes. The day's best deal and the teaser stay readable at XL on 316 dp.
  - **DONE WHEN 4: PASS.** **F7 AC1:** a new game's bar reads "Shop: ₹5,000 of ₹25,000, Periyappa's gift". **AC2:** paying ₹705 for the lamp, and a ₹56 loss at ₹24,990, left the bar where it was; a ₹19 profit filled it. **AC3:** Upgrade took no cash, and its card showed once. **AC4:** "Find all 40 items: 8 found", "Showroom: coming in an update" (Q7). **F10 AC1:** the best deal is first, "Bought for ₹1,100. Sold for ₹1,450." **AC2:** the ₹120 loss has its Lesson, and the teaser is still last. **AC3:** "a busy shopper wants an old toy" came true with the next day's first customer, asking for the tin car. **AC4:** Upgrade is on the kanakku. **AC5:** it's one screen.
  - **Found by the proof, and fixed:** the save's error banner could end up out of sight on any screen. A fling still going when the screen jumped to its top carried it down again. At XL with storage full, a fling then Upgrade hid the banner completely (`p19-fling-banner-before.png`, `-after.png`). `ScreenFrame.toTop` stops the fling first; `ScreenFrameTest` failed at 531 instead of 0 before it.
  - The first two "after" checks of that fix were wrong and weren't counted: the test failed for lack of an app, and the emulator still had the old build.
  - `Medium_Phone_API_36.1`'s Android crashed once near the end, with another emulator running on the PC. It was restarted, and the last checks were run again.
- **On the owner's phone too** (vivo V2307, Android 15, 2026-12-22), the debug build beside the G1 build, whose save wasn't touched: a cold launch in 1.6–1.7 s; the "Welcome back" card, right for a new install; a haggle and its deal card; the kanakku with a full bar; a double tap on Upgrade upgraded once, cash ₹3,915 before and after; killed with the tier-up card up, the relaunch showed it again (`shots/p19-phone-…`). **Not checked there:** Continue on the card, then a second kill (the phone was unplugged, then in use). The emulator shows it working (DONE WHEN 2).
- **The code review (2026-12-22), four findings, all real, all fixed** on `phase-19-review-fix`, each with a test that failed first; 872 tests, 0 failures. Before and after on `Medium_Phone_API_36.1`: `shots/p19-review-side.png`, `shots/p19-review-after.png`.
  1. **A save naming a teaser, or a best deal's item, this build doesn't have** crashed the kanakku as the game loaded, twice; then SV-6's marker gave up on the save, and a new game started. So did an evening with no teaser. The review called it a crash at every launch; the lost save is worse. It's rare: a newer content version is already caught, so it takes an ID dropped from the content. Now the first gets the newer-save block, and the second shows no teaser.
  2. **Inspecting could break the teaser's promise:** if the only item that fits turned out to be fake that evening, the customer came as on any day. Now they still come for it (DR27).
  3. **"Put on display" offered an item the teased customer already held,** and tapping it did nothing. It's left out now (HE-7).
  4. **"What you bought can sell tomorrow."** also showed when it had been resold at a loss. Now only when nothing was sold.
  - **Why this class of bug happened:** Phase 19 gave the save two new things to look up by ID, and gave a customer a hold on an item off display, and the code that already relied on the old rules wasn't gone through. Checked elsewhere: every other content ID in the save is covered by `SaveLoader.unknownContent`, but for `discovered`, which is only counted; the godown's card, scrapping and taking off display already refuse a held item.

## Phase 19a — Refactor: doc check 8's findings

STATUS: DONE (2026-12-22)

GOAL: Before low cash, the loan and the specials add to them, split the two classes that every new screen and command grows, and fix the button that stays drawn pressed. Nothing else a player sees changes (*added by doc check 8, accepted by the owner, 2026-12-22*).

BUILD:
- **What opens what, out of `core.app.Screens`:** 321 lines, from 209 when Phase 17a made it; its `connect` is 64 lines, past LLD §9's 50. What each flow opens and closes moves to its own class in `core.app`; `Screens` keeps making the screens, the stack, its rebuild and back's table. `Launch.load`, 54 lines, is split too.
- **What screens are shown, out of `logic.game.Game`:** 389 lines, from 341 at doc check 7. Building the `HaggleStep` and the `StallStep` (`step`, `stallStep` and their helpers, about 130 lines) moves to a package-private class in `logic.game`; `Game` keeps the turn, the commit, the save's health and the way to each command.
- **K24:** a tapped button asks for one more frame when its pressed look ends, in `GameButton`, the failing test first.
- **JUnit 5.14.4 → 5.14.5,** a patch, used by tests only (a small download from Maven Central; *the owner's yes, 2026-12-22*).

OUT OF SCOPE: anything else a player sees; the other classes between 300 and 412 lines (`Tuning`, `Strings`, `HaggleView`, `HaggleLab`, `ContentPackReader`, `StateWriter`, `HaggleFlow`, `HaggleScreen`, `Replay`), each still doing one job.

EDGE CASES: LC-3, LC-6, IN-1.

TESTS: CODE: K24's test, failing before its fix; every existing test passes with its assertions unchanged.

READS: LLD §1.2, §2.3, §2.4, §5, §9; APP-FLOW §1.3, §1.7; KNOWN ISSUES K24.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, with K24's test failing before the fix and passing after.
2. CODE — `Screens` and `Game` are each under 300 lines, and no method in them or in `Launch` is past 50 → `wc -l` and the method count.
3. USER — on the emulator, at M: each screen opens from where it did and goes back to where it did, and matches Phase 17a's, 18's and 19's screenshots → screenshots; DESIGN §10's 16 answers stand.

ASK FIRST IF: `Game`'s split needs anything outside `logic.game` to see `GameState`.

DEPENDS ON: Phase 19.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-22** on `phase-19a-refactor`, cut from `main` at `580662e` (PRs #36 to #39 merged).
- **The plan** (no plan mode):
  1. **JUnit 5.14.5:** the four `build.gradle` files; TRD §1.2's row and its source, T31.
  2. **K24, the failing test first.** Found while reading libGDX 1.14.2's `Button.draw`: it does ask for another frame while the look outlives the finger, but at the end of its draw, after it has chosen its look. A look that ends in between stays drawn, which is why K24 came and went. The test presses a real `GameButton` and lets the look end in the middle of its draw, on a small fake of GL (`core.testing`). The fix: `GameButton` takes its look from `core.ui.TapListener`, as tiles, rows and slots have since Phase 18, which asks each time it's read.
  3. **`core.app.Screens` and `Launch`:** `core.app.Flows` makes and holds every screen's flow, so neither class grows a field and a getter with each one; `core.app.ScreenLinks` holds what each flow opens and closes, in methods by the part of the day. `Launch.load` keeps the order of the launch, and starting the game from the load's outcome moves to a method of its own.
  4. **`logic.game.Steps`,** package-private: `HaggleStep`, `StallStep`, the goal and the item a visit is about. `Game` keeps the turn, the commit, the save's health and the commands.
  5. **The proof:** `check`, `wc -l` and the methods' lengths; then the same scripted walk on `main`'s build and this one, at M, compared pixel by pixel; the docs (LLD §1.1, §1.2, §2.4, §9, TRD §1.2, K24).
- **Item 1 done (2026-12-22), JUnit 5.14.5,** from Maven Central (released 2026-11-27), in the four modules with tests. All 872 tests pass on it: logic 448, core 219, tools 197, sim 8.
- **Item 2 done (2026-12-22), K24:** `GameButtonTest` failed first on its own assertion ("it was drawn pressed, so it needs one more frame"), while the look that outlives its draw passed, as the plan's reading of libGDX said; with the fix all four cases pass, and nothing's asked for once the button is drawn as it is. `core.testing.FakeGl` is new, for tests only: GL calls that do nothing.
- **Item 3 done (2026-12-22):** `core.app.Screens` is 226 lines, from 321: it makes the screens and keeps the stack, its rebuild and back's table. `core.app.ScreenLinks` (107 lines) holds what each flow opens and closes: the morning, trading, the godown and the day's end, the longest 26 lines, where `connect` was 64. `core.app.Flows` (43 lines) makes every flow, in the order they were made and told before, so `Launch` lost eight fields and eight getters: 166 lines, from 222, and its `load` is 25, from 54. A new screen's flow is now a line in `Flows`, its way in and out a line in `ScreenLinks`.
- **Item 4 done (2026-12-22):** `logic.game.Steps`, package-private, 166 lines, makes the `HaggleStep` and the `StallStep`, with the goal, the hint and the item a visit is about; its methods moved whole. `Game` is 252 lines, from 389. Nothing outside `logic.game` sees `GameState`, so the phase's ASK FIRST didn't come up. No existing test was edited.
- **Item 5, the proof (2026-12-22),** on `Medium_Phone_API_36.1` only, at M:
  - **DONE WHEN 1: PASS.** `./gradlew check sim:run` → `BUILD SUCCESSFUL`, 876 tests, 0 failures (logic 448, core 223, tools 197, sim 8); DR11, DR11a and HE-2 hold. K24's test failed before the fix and passes after it (item 2).
  - **DONE WHEN 2: PASS.** `wc -l`: `Screens` 226, `Game` 252. The longest methods: `Screens.build` 30, `Game.resume` 16, `Launch.load` 25; the same count gives `connect` 64 and `load` 54 on `main`.
  - **DONE WHEN 3: PASS.** The same scripted walk on `main`'s build and this one, 51 shots: the stall and "Leave the game?"; Settings from the stall, from Pause over the haggle, over Inspect and in the auction; the godown, an item's card and Inspect of it; the haggle, a look, an offer, the Lesson and back; the day's end, the upgrade, its card and the evening; a won lot, the Reveal, Sort and Inspect from it; the auction and leaving it; the newer-save block, where back leaves the app; a font-size change with Settings over Inspect over the haggle, and over the godown; the dev menu. **49 are identical to the pixel** below the status bar. The other two hold something that moves: the peek's countdown and a face fading in, and the dev menu's timings. Beside Phase 17a's, 18's and 19's shots: `shots/p19a-side-m.png`; the stall differs only by what Phases 18 and 19 added to it. DESIGN §10's 16 answers stand, since nothing drawn changed.
  - **K24 on the emulator:** "−" on the haggle, tapped over and over, its background read about half a second after each tap. On `main`, 7 of 250 taps left it drawn pressed, and 3 of another 150, each still pressed a second later. On this build, 0 of 250.
  - The crash buffer stayed empty.

## Phase 20 — The floor: low cash, the loan and the simulator

STATUS: DONE (2026-12-22)

GOAL: A player who goes broke always has a way out, and the simulator proves it.

*Split in two by doc check 8, accepted by the owner (2026-12-22):* this phase and Phase 20a were one, too big for a sitting. Nothing was added or cut, and each DONE WHEN check went to its half word for word. Teasers left the title: Phase 19 built them (DR27).

BUILD:
- **`player.Floor`:** what counts as broke (Q9's placeholder); the low-cash card with its three ways out; "Periyappa can help" on the stall while broke (F11).
- **`player.Loan`:** the terms shown first; no interest; one at a time; every sale repays at least ₹1 (HE-9).
- **A cheap-seller day.**
- **The simulator:** no dead end, including broke with a loan open (F11 AC4). It plays the morning's auction too, which it has never met: a command that touches the economy is one the simulator learns (LLD §9). With that, a first pass at the auction's numbers (K26) (*doc check 7, accepted by the owner, 2026-12-22*).
- **A fully repaid loan in a save is repaired to null** (SV-3; `persist.Repairs`), not refused (*moved here by Phase 13, 2026-12-14: the save has no loan before this phase*).

OUT OF SCOPE: Today's special, welcome back and regulars (Phase 20a); notifications (after G3); restoration (after G3).

EDGE CASES: HE-9.

TESTS:
- **CODE:** DR3 (with ₹4 sales), DR4 in the simulator.
- **USER:** every card.

READS: PRD F11, DR3, DR4, Q9; APP-FLOW §2.2; EDGE-CASES HE-9; KNOWN ISSUES K10, K26.

DONE WHEN:
1. CODE — `./gradlew check` passes; the simulator reports no dead end in its thousands of days → the output and the report.
2. USER — the low-cash card; "Periyappa can help"; the loan's terms; a cheap-seller day → screenshots; all 16 answers yes.
3. PRODUCT — F11 AC1–AC5 → each checked.

ASK FIRST IF: Q9's "broke" threshold needs a decision beyond its recommendation.

DEPENDS ON: Phases 19, 19a, 17 and 18.

PLAN MODE: No.

PROGRESS:

- **Branch:** `phase-20-floor`, cut from `main` once Phase 19a merged (PR #40).
- **The docs, checked before building.** One gap: DR3 allows one open loan, DR4 promises there's always a way forward, and K10 is where they meet: no stock, a loan open, and less cash than any seller could take. Settled below, in the narrowest way (decision 5).
- **What the docs leave to tuning, set here** (all [A], Q9; in `tuning.json` and TRD's tuning table):
  1. **Broke:** the cash and what the stock is worth, as the player knows it, come to under ₹500 together. Both numbers are on the player's own screens, so neither the card nor its button can give away a walk-away price (DR7).
  2. **The loan:** ₹1,000, and ₹1 in every ₹5 of a sale repays it, at least ₹1 (HE-9). Scrap isn't a sale, so it repays nothing.
  3. **A cheap-seller day** is the next day to open: today while it's still morning, tomorrow otherwise. Every seller that day asks a price the player can pay. They may ask less than usual, never less than scrap and its margin (DR9), so buying to scrap still never pays (HE-2).
  4. **Every other day,** if no seller so far has asked a price the player can pay, the next one does (DR4).
  5. **K10:** with a loan open, no stock, and less cash than the cheapest seller could ever take (₹12 with today's items), Periyappa adds ₹1,000 to the same loan. It stays one loan.
  6. **The promised customer keeps their promise:** if last night's kanakku teased a seller (DR27), they come on a cheap-seller day at their own price. The others all ask what the player can pay.
- **The low-cash card** opens by itself once each time the player goes broke, on the stall, after any result or kanakku; then "Periyappa can help" stays on the stall. Nothing is saved for that, so a restart while broke shows it once more.
- **The plan:**
  1. **The floor in the rules and the save:** `player.Loan`, `player.Floor`, the wallet's lending and repaying, `haggle.AffordableSeller`, `game.PlayerCommands`; the loan and the cheap-seller day in the save; a repaid loan repaired (SV-3).
  2. **The simulator plays whole days** through the game's own commands, the auction included: every habit, a careful and a wasteful player. It stops on a dead end. Then K26's first pass, with its numbers.
  3. **The screens:** the low-cash card, the loan's terms, "Periyappa can help", what's still owed, and the deal card's repayment line.
  4. **The proof,** the docs, CURRENT STATE.
- **Item 1 — done:** the floor in the rules and the save.
  - `player.Loan` and `player.Floor`; `Wallet.receiveLoan` and `repayFromSale`; `haggle.AffordableSeller`; `game.PlayerCommands` (`takeLoan`, `cheapSellerDay`), with `StallStep.lowCash()` for the card to come. Each deal keeps what it repaid.
  - The save's v1 gains `player.loan`, each deal's `loanRepaid`, and the day's `cheapSellersToday` and `cheapSellersNext`. A fully repaid loan is repaired to null (SV-3).
  - Tests: `Dr03PeriyappasLoanTest`, `Dr04AlwaysAWayForwardTest`, `PlayerCommandsTest`.
  - **Both golden replays were recorded again.** The save's new fields change every hash. Seed 12's customers and moves are as they were. On seed 11's day 2 a seller the player couldn't pay now brings something they can (DR4), so its days 2 and 3 were played afresh.
  - **Three existing tests changed.** `SaveCodecTest` used the loan as its feature this build can't read yet; it now uses regulars, and also refuses a malformed loan. `InspectTest`'s "Found X of 40" was wrong: it left out the haggle opened as its loop ends, and passed by luck of the seed; it now counts it. `v1.json` has the new fields.
  - Seen on the emulator: a ₹290 sale with the loan open put ₹232 in the cash and ₹58 towards the loan, and the save came back byte for byte after a restart; on a broke morning with ₹320, the three sellers asked ₹320, ₹320 and ₹200.
- **Item 2 — done:** the simulator plays whole days, and K26's first pass.
  - `sim.SimulatedPlayer` plays through `Game`'s own commands: the auction, the customers, the evening, the upgrade and the ways out. Four ways with money (careful, stall only, wasteful, stubborn) times eight ways to haggle: DR11's seven habits, and a reader who plays each kind of customer's best habit. The habit's move comes from `Habits.nextIn`.
  - **No dead end:** 32 players, 12,800 market days, broke 879 times, 249 loans, 179 additions to an open loan (K10), 2,537 cheap-seller days. `F11Ac4NoDeadEndTest` runs it in `check`, and the report is `sim/reports/market-days.csv`.
  - **K26:** `sim.LotPrices` measured the rivals alone. Small lots went for 82% of their worth, big ones for 31%, and 38% of the big ones didn't sell. The opening bid is now capped at the lower rival's least budget, and the rivals pay about half of what they think a lot is worth: 53%, 45% and 27%, with none unsold.
  - **The plan was wrong about the direction.** It meant to make lots dearer, about 60–65% of their worth. Every dearer set of rivals slowed the shop down, and it's already too slow, so they went the other way. The pace itself is K31, for Phase 29.
  - **One existing test changed:** `Dr19EstimatesAfterTheHammerTest`'s player bid once, and won only when a lot had opened above both rivals. A rival always answers now, so that player bids until the lot is theirs. No assertion changed.
- **Item 3 — done:** the screens.
  - `core.stall.LowCashCards`: the three ways out, then the loan's terms. A way that can't be taken rests and says why. `StallFlow` keeps which card is up, so a screen made again shows the same one.
  - On the stall: "Periyappa can help" while broke, "Periyappa's loan: ₹556 left" while one is open, and a notice once a cheap-seller day is set. On the deal card: what the sale paid back, and what's left.
  - A won lot still in its sack isn't stock yet, so nobody is called broke before it's sorted.
  - Tests: `LowCashFlowTest` (7), and one more in `CardsTest`. No existing assertion changed.
  - Seen on the emulator: with storage full, a double tap on "Take the loan" gave one ₹1,000 loan and the banner; the next save, with space again, had it, byte for byte the same after a restart.
- **Item 4 — done:** the proof, on my own emulator only (`Medium_Phone_API_36.1`).
  - **DONE WHEN 1: PASS.** `./gradlew check` → `BUILD SUCCESSFUL`, 914 tests, 0 failures; the validator: 446 lines, 0 errors, 0 warnings. `sim:run`: "F11 AC4 holds: no dead end in 12800 market days by 32 players. Broke 879 times, 249 loans, added to 179 times, 2537 cheap-seller days asked for; at most 40 days running without a deal." (`sim/reports/market-days.csv`); DR11, DR11a and HE-2 hold.
  - **DONE WHEN 2: PASS,** after one fix.
    - The low-cash card in the morning, while trading and in the evening (`p20-low-cash-m`, `-trading-m`, `-evening-m`); with a loan open (`-owing-m`); with nothing else left (`-stuck-m`); with a cheap-seller day already set (`-cheap-set-m`); at XL on 316 dp (`-xl`, `-stuck-xl`).
    - "Periyappa can help" (`p20-help-m`, `-xl`). The terms (`p20-loan-terms-m`, `-more-m`, `-xl`). What's left, and what a sale paid back (`p20-loan-left-xl`, `p20-deal-repaid-m`, `-xl`, `p20-deal-cleared-m`).
    - A cheap-seller day: its notice, the stall and a seller asking ₹320 of ₹320 (`p20-cheap-day-set-m`, `-stall-m`, `-seller-m`). Storage full (`p20-loan-storage-full-m`, `-xl`).
    - DESIGN §10: all 16 yes, with the zoom test (`p20-low-cash-zoom.png`).
    - **Found and fixed:** at XL on 316 dp the deal card, a line longer now, ran off the screen both ways, Continue under the navigation bar (`p20-deal-repaid-xl-before.png`). Every card's lines now scroll between its title and its actions (`ModalCardTest`, failing first). The same scripted walk on the builds before and after: 31 of 32 shots, 14 kinds of card among them, the same to the pixel; the other is the auction's countdown.
  - **DONE WHEN 3: PASS,** F11:
    - **AC1:** with ₹340 and an item worth ₹240 there's no card; selling it for ₹70 made the player broke, and after the deal card and the kanakku the card came with its three ways out (`p20-went-broke-deal-m`, `-kanakku-m`, `p20-low-cash-evening-m`).
    - **AC2:** the terms first; ₹320 became ₹1,320 at once; a ₹290 sale repaid ₹58, and the last ₹30 closed the loan; one at a time (`Dr03PeriyappasLoanTest`, `LowCashFlowTest`).
    - **AC3:** with ₹320, the day's three sellers asked ₹320, ₹320 and ₹200.
    - **AC4:** the simulator, above.
    - **AC5:** closed while broke, the button stays and opens it again.
  - **K10 is resolved.** K31, the shop coming too late, is new, for Phase 29.

## Phase 20a — Reasons to come back: Today's special, welcome back and regulars

STATUS: DONE (2026-12-23)

GOAL: Nothing punishes being away; each calendar day brings one Today's special; regulars remember your last deal.

*Split from Phase 20 by doc check 8, accepted by the owner (2026-12-22).*

BUILD:
- **`day.Specials`** (DR26):
  - the date going back 1–2 days means "back tomorrow"; more than 2 days is treated as a correction
  - a special lot runs through the auction; leaving it asks "Leave? Today's special lot goes to the rivals." (HE-13)
- **`WelcomeBack`** after a gap of 3 or more calendar days (DR28). `NewGame` sets its dates (TC-2). The checks also run on resume (LC-7).
- **Regulars' memory** (F3 AC2).

OUT OF SCOPE: Notifications (after G3); restoration (after G3).

EDGE CASES: HE-13, TC-2, TC-3, LC-7.

TESTS:
- **CODE:**
  - DR26 (back 1, 2 and 3 days, and forward), DR27, DR28
  - TC-2; F3 AC2
- **INTEGRATION:** clock changes through `FakeClock`.
- **USER:** every card; clock changes through `cmd alarm set-time`.

READS: PRD F6 AC4, AC6, F8, F3, DR25–DR28, Q9; APP-FLOW §2.3; EDGE-CASES HE-13, TC-2, TC-3, LC-7, §7 (the clock); KNOWN ISSUES K20.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. INTEGRATION — on the emulator, set the clock 3 days ahead while the game is in the background, then bring it back: the welcome-back lot is offered. Set the date back a day: the special reads "back tomorrow" → screenshots, and the commands' output.
3. USER — Today's special as a visitor and as a lot, with its leave wording; the teased customer; the welcome-back lot → screenshots; all 16 answers yes.
4. PRODUCT — F6 AC4, AC6; F3 AC2; F8 AC3, AC4 → each checked.

ASK FIRST IF: The welcome-back gap needs a decision beyond its recommendation.

DEPENDS ON: Phases 20, 19, 17 and 18.

PLAN MODE: No.

PROGRESS:

Started 2026-12-23 on `phase-20a-reasons-to-come-back`, cut from `phase-20-pace-fix` (K31's fix, pushed, not merged yet: it merges first).

**The plan:**
1. **Content and the save.** `content/specials.json` (`SpecialDef`: a themed lot, or a visitor who brings a named item), the regulars in `customers.json` (`RegularDef`), the numbers in `tuning.json`'s `comeBack`. The save gains the regulars' memories, the auction's `special`, the morning's `auctionDone` and a pending starter lot, and loses two fields nothing would read: the day's `specialId` and `lastWelcomeBackEpochDay`.
2. **Today's special** (DR26, F6 AC4): `day.Specials` picks it from the date and says whether it can be claimed; `game.SpecialCommands` notes the date and claims it. A visitor comes in the morning or while the stall trades; a lot has its own auction in the morning, beside the day's usual one. Leaving that says what it costs (HE-13).
3. **Welcome back** (DR28, F6 AC6, TC-2, LC-7): after 3 calendar days, a cheap starter lot, offered once by itself, then waiting on the stall until it's taken. The date is checked at launch and on resume.
4. **Regulars** (F3 AC2): three, each every second day, whose first line is about your last deal; a face that lasts, with a per-game salt (K20).
5. **The screens, the simulator, the docs and the proof.**

- **Items 1–4 done (2026-12-23),** with their screens and the simulator; item 5's docs and proof are left. `./gradlew check` passes: 960 tests, 0 failures; 479 content lines, 0 errors.
  - **Two changes to the plan's names:** `game.ComeBackCommands` holds the specials' commands and the starter lot's, in one class, not `SpecialCommands`. A regular's face lasts because its seed is their ID's; everyone else's mixes in the game's own number (K20).
  - **An existing test changed on purpose:** `CustomerChainTest` said a customer's look is their visit's ID, so every game dealt the same faces (K20). It now says a new face each visit, the same after a restart, another in another game, and a regular's kept.
  - **`SaveCodecTest`'s "a feature this build doesn't have"** used the regulars as its example, the last feature that had none. It now checks that a regular or a starter lot written without its values is refused, not dropped.
  - **The simulated player** claims each calendar day's special and takes the starter lot after a break, a new date every 8 market days [A]. No dead end in 12,800 days.
  - **K31's number was from a lucky sample.** 10 games a player said 36 minutes to the shop; 300 say 41, with or without this phase's specials. Still inside F7's 30–45.
  - **The visitor's line changed after seeing it on the emulator:** "cheap today" stood over a first price of ₹1,740 for a ₹1,120 item. It's "Genuine, and they’ll go lower than usual."
- **Item 5 — done:** the docs, and the proof, on my own emulator only (`Medium_Phone_API_36.1`). The owner's phone was connected and wasn't needed.
  - **DONE WHEN 1: PASS.** `./gradlew check` → `BUILD SUCCESSFUL`, 960 tests, 0 failures; the validator: 479 lines, 0 errors, 0 warnings. `sim:run`: "F11 AC4 holds: no dead end in 12800 market days by 32 players. Broke 952 times, 261 loans, added to 203 times, 2577 cheap-seller days asked for; at most 35 days running without a deal."; "F7 AC5 holds: the shop after about 41 minutes of play"; DR11, DR11a and HE-2 hold.
  - **DONE WHEN 2: PASS** (`p20a-grid-leave-and-clock-m`, its last four). With the game in the background, `cmd alarm set-time` three days ahead (`Sat Dec 26`), then back: the "Welcome back" card opened by itself. Taken: ₹1,595 became ₹1,045, and the godown went from 2 items to 6. Then a day back (`Fri Dec 25`): "Today's special: back tomorrow."
  - **DONE WHEN 3: PASS.**
    - The special as a lot (`p20a-special-lot-m`), its auction and "Leave? Today's special lot goes to the rivals." (`p20a-grid-leave-and-clock-m`, `-grid-xl-leave`); as a visitor, bought for ₹545, then "back tomorrow" (`p20a-grid-visitor`, M and XL).
    - Resting, with its reason, while trading and with a full godown (`p20a-special-resting-m`, `-no-room-m`).
    - The teased customer: the evening said "a collector brings a ship's compass to sell", and next morning that collector was first in the line (`p20a-grid-teaser`).
    - The welcome-back lot, waiting, without the cash, without the room (`p20a-starter-m`, `-waits-m`, `-poor-m`, `-full-m`), and with the storage full: the banner first, and the next save went through once there was room (`p20a-grid-storage-full`, M and XL).
    - Every state at XL on 316 dp (`p20a-grid-xl`, `-xl-scrolled`). DESIGN §10: all 16 yes, with the zoom test.
  - **DONE WHEN 4: PASS.**
    - **F6 AC4, AC6:** above, with `Dr26TodaysSpecialTest` and `Dr28ReturningIsWelcomedTest`.
    - **F3 AC2:** the regulars' three first lines (`p20a-regular-bought-m`, `-sold-m`, `-found_out-m`), and `F03RegularsRememberTest`.
    - **F8 AC3:** a found-out fake sold for ₹300 said "−3 reputation: sold a fake as genuine." **AC4:** at reputation 0 customers still came, and a fair deal added 1 (`p20a-grid-reputation`; `Dr23ReputationFromTheNextCustomerTest`, `ReputationTest`).
  - **TC-3, checked too:** a time zone east brought the next day's special; back west it read "back tomorrow" (`p20a-grid-time-zones`).
  - **For the owner's review:** K20 asked for a product decision first, and this phase took the recommended one: another game shows other faces. A special visitor's price still starts above the market sometimes, since they open high like anyone of their type; it's their lowest price that's lower.
  - **For the next doc check:** `StallFlow` is 335 lines and `StallScreen` 307, past LLD's 300.

## Phase 20b — Refactor: doc check 9's findings

STATUS: DONE (2026-12-23)

GOAL: Before Phases 21, 22 and 25 add their words and cards, make room in the classes nearest the 500 lines that fail the build, and put two repeated checks in one place each. Nothing a player sees changes (*added by doc check 9, accepted by the owner, 2026-12-23*).

BUILD:
- **`logic.content.Tuning`,** 470 lines, from 412 at doc check 8: its five groups (`Goal`, `Stall`, `Auction`, `Reputation`, `Floor`) become classes of their own, as `ComeBackTuning` already is.
- **`core.text.Strings`,** 422 lines, from 382: its 258 word IDs move apart from the loading, the voices and the filling of a line.
- **The stall's cards, out of `core.stall.StallFlow`** (335 lines, from 173) **and `StallScreen`** (307, from 253): which card is up, and the low-cash, loan and starter-lot cards' taps, move to a class of their own. The flow keeps the turn, the commands and what's shown.
- **The methods past LLD §9's 50 lines, in what ships or runs on the phone:** `ContentPack`'s constructor (63), `Invariants.check` (63), `SaveLoader.unknownContent` (61), `ContentPackReader.read` (55), `HaggleLab.week` (55) and `StallMiddle`'s constructor (51).
- **"The turn is current, and we're at the stall"** is written out six times: `StallCommands.refuse`, `PlayerCommands.refuse`, `ComeBackCommands.refuseSpecial` and `refuseStarterLot`, `StockCommands.scrap` and `AuctionCommands.open`. It moves to one method in `logic.game` (LLD §5: the third copy is extracted).
- **DR9's floor in one place:** scrap value and its margin are worked out in `haggle.VisitFactory.sellerFloor`, and again, rounded a little differently, in `day.WelcomeBack.lot`.
- **`.gitattributes`:** `/sim/reports/*.csv text eol=lf`, so three of the reports stop showing as modified when only their line endings differ.

OUT OF SCOPE: anything a player sees; the build-time tools' two long methods (`Csv.parse`, `GlyphBaker.bake`); the other classes past 300 lines, each still doing one job and far from 500 (`SimulatedPlayer`, `ContentPackReader`, `StateWriter`, `HaggleView`, `HaggleLab`, `DayState`, `StallStep`, `HaggleFlow`, `StateReader`, `ContentPack`, `HaggleScreen`, `Replay`).

EDGE CASES: LC-3, IN-1, HE-2.

TESTS: CODE: every existing test passes with its assertions unchanged, the golden replays among them; the simulator's four reports come out the same.

READS: LLD §1.2, §2.4, §5, §9; PRD DR9; the sizes in this phase's BUILD.

DONE WHEN:
1. CODE — `./gradlew check sim:run` passes, and `git diff --stat sim/reports` is empty → the output.
2. CODE — `Tuning`, `Strings`, `StallFlow` and `StallScreen` are each under 300 lines, or, for a class that only lists IDs, under 400; none of the six methods is past 50 → `wc -l` and the method count.
3. USER — on the emulator, at M: the stall with each of its cards (low cash, the loan's terms, the starter lot, "Leave the game?"), Today's special both ways, and a day played to its kanakku look as they did on `main` → the same scripted walk on both builds, compared pixel by pixel; DESIGN §10's 16 answers stand.

ASK FIRST IF: putting DR9's floor in one place changes any price, or a golden replay's hash moves.

DEPENDS ON: Phase 20a.

PLAN MODE: No.

PROGRESS:

Started 2026-12-23 on `phase-20b-refactor`, cut from `main` after doc check 9 merged (PR #43). In `main` since the same day (PR #44).

- **`Tuning`:** 470 lines → 157. `GoalTuning` (38), `StallTuning` (61), `AuctionTuning` (115), `ReputationTuning` (71) and `FloorTuning` (45) are classes of their own. `tuning.json` is unchanged.
- **`Strings`:** 422 → 135, the loading, the voices and the filling of a line. The 258 word IDs are `core.text.UiLine` (299), which is only a list.
- **The stall's cards:** `StallCardFlow` (137) keeps which card is up and the cards' taps; `StallCards` (72) makes the card for each. `StallFlow` 335 → 235, `StallScreen` 307 → 274.
- **The six long methods** are split: 44 lines at most now, `SaveLoader.unknownToday` and `StallMiddle`'s constructor.
- **"The turn is current, and we're at the stall"** is `Game.refuseAtStall`, and the six places ask it.
- **DR9's floor:** scrap and its margin are `stock.ScrapRules.withMargin`, which a seller's lowest price and the starter lot both start from. **The lot keeps its extra ₹1 on top.** Dropping it would have made 476 of the 2,380 possible starter lots ₹5 cheaper, so ASK FIRST never came up: no price changed.
- **`.gitattributes`** pins the reports' line endings: `git status` no longer lists them.
- **Tests:** no assertion's expected value changed; some tests name the classes things moved to. `StringsTest` reads its list of IDs from `UiLine`: it failed until it did, since `Strings` no longer holds them.

**The proof:**
- **DONE WHEN 1: PASS.** `./gradlew --offline --parallel check sim:run` → `BUILD SUCCESSFUL`; 960 tests, 0 failures, the golden replays among them. DR11, DR11a, HE-2, F11 AC4 (broke 952 times in 12,800 days) and F7 AC5 (about 41 minutes) hold with the same numbers. `git diff --stat sim/reports` prints nothing.
- **DONE WHEN 2: PASS.** `wc -l`: `Tuning` 157, `Strings` 135, `StallFlow` 235, `StallScreen` 274; `UiLine`, only IDs, 299. The method count finds two past 50 in the whole project, `Csv.parse` (69) and `GlyphBaker.bake` (54), the build tools this phase leaves out.
- **DONE WHEN 3: PASS.** On `Medium_Phone_API_36.1` at M, `main`'s build and this one, each APK checked by its hash on the device, walked with the same taps from the same saves on the same dates: 41 screenshots each. **40 are identical to the pixel** below the status bar: low cash, the loan's terms and the loan taken, the cheap-seller day, "Leave the game?", the starter lot put off and taken, the special as a lot and as a visitor, a day's five customers to its kanakku, and "Put on display". The 41st is the auction's peek, whose time bar moves in real time: 198 pixels at the bar's end differ, and two walks of `main` differ there too (137). So DESIGN §10's 16 answers stand.
- **Not walked:** XL text and the owner's phone. The contract asks for M, and the views only moved.

## Phase 21 — Sharing: the deal card and Share my stats

STATUS: DONE (2026-12-23)

GOAL: Share on a deal result opens Android's chooser with a card that says "Game money. No real money." Share my stats shows its exact text first, then opens the chooser.

BUILD:
- **The deal card:** a 1080 × 1080 PNG of the item, "bought ₹200 → sold ₹1,800", the coin icon, the name, and "Game money. No real money." No IDs, no banknotes (AB-1).
- **Saved to `cache/share/`** under a new name each time; files older than an hour are deleted at launch (HO-4).
- **The FileProvider** exposes `cache/share/` only, with read granted through `ClipData`.
- **`records.StatsText`**, exactly TRD §5.3's lines:
  - `Locale.ROOT` and ISO dates (CL-3); an impossible date reads "unknown" (TC-1)
  - play time counts only within 60 s of a tap (MS-4). **The counting itself is this phase's too** (*doc check 9*): `playTimeMs` and `playTimeToShopMs` are in the save, but nothing adds to them yet, so today they stay 0 and empty. The time to the shop is fixed at the upgrade. Phase 29 (K31) and Check 3 rely on both
  - ~~the date this game began, so a restart shows (MS-3)~~: dropped by the owner, 2026-12-23 (PROGRESS)
- **The Share my stats preview** in Settings: two taps away, and zeros on a fresh install.
- **"Couldn't share"** when nothing takes the share.

OUT OF SCOPE: Rewards for sharing (never, F12); referral codes (never).

EDGE CASES: AB-1, HO-4, TC-1, CL-3, MS-3, MS-4.

TESTS: CODE: `StatsText`'s exact lines, under the five locales; the share text holds no IDs (`RecordingPlatform`). INTEGRATION: the FileProvider paths test; the cache clean-up. USER: the chooser, cancel, and the card itself.

READS: PRD F12, F18, CR1, §8.5; TRD §5.3, §4.7 (flag 1); DESIGN §8 (assets), §7; EDGE-CASES AB-1, HO-4, TC-1, MS-3, MS-4.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, listing the `StatsText` and no-ID tests.
2. INTEGRATION — two shares make two files in `cache/share/`, and the next launch deletes those older than an hour → `run-as ls -l cache/share` before and after.
3. USER — Share opens the chooser, and cancelling sends nothing; the card's PNG; the stats preview, with zeros on a fresh install → screenshots and the PNG; all 16 answers yes.
4. PRODUCT — F12 AC1–AC3; F18 AC1–AC3; IDEA H4-16 → each checked.

ASK FIRST IF: The card needs anything beyond F12's list: no IDs, no links.

DEPENDS ON: Phases 14, 19 and 20b (*20b: doc check 9*).

PLAN MODE: Yes: data leaves the phone through the share sheet.

PROGRESS:

Started 2026-12-23 on `phase-21-sharing`, cut from `main` after Phase 20b merged (PR #44). The plan, approved by the owner the same day:

1. **Play time** (`logic.records`): time counts only within 60 s of a tap; the time to the shop is fixed at the upgrade.
2. **The stats' text** (`records.StatsText`): fixed lines, ISO dates, "unknown" for an impossible date, zeros on a new install. Its preview in Settings.
3. **The deal card's picture:** 1080 × 1080, with the item, both prices, the coin, the name and "Game money. No real money."
4. **Sharing:** a new file each time in `cache/share/`; files older than an hour go at launch; a FileProvider that can read only that folder; "Couldn't share" when it fails.
5. **The proof:** tests for the exact text and for no IDs, then every state on the emulator.

**Decided by the owner before the build (2026-12-23), all as recommended:**
- **"₹200 → ₹1,800":** no font of ours has "→". The card draws the arrow as a shape; text says "bought for ₹200, sold for ₹1,800" (PRD F12, TRD §5.3).
- **Only a sale at a profit can be shared:** a purchase has no "sold" price (PRD F12).
- **MS-3's restart line is left out.** Start over (Phase 25) wipes the stats with the rest, so it would always equal "First played". A restart still shows, as a later "First played" (EDGE-CASES MS-3).
- **AndroidX Core 1.17.0 is named in `android/build.gradle`,** for its FileProvider. The app already ships it, through libGDX's backend, so nothing is downloaded and the app doesn't grow.

- **Play time and the text, in `logic`:** `records.PlayClock` counts it, and `app.BazaarBossGame` passes it every tap and each trip to the background. `DayCommands.upgrade` fixes the time to the shop. `records.StatsText` is the eleven lines, asked for through `RecordsCommands.statsText`; it counts today's deals, which the records learn of only as the day ends. **The versions' line has a comma, not TRD's "·"**, which our fonts lack too.
- **Only a sale at a profit is `shareable`** (`DealResult`).

- **The port and the file provider:** `PlatformServices.shareImage`, `shareText` and `cacheDir`; `share_paths.xml` names `cache/share/` and nothing else (`tools`' `FileProviderGuardTest`). The read is granted on both intents, with the picture as the clip (HO-4).
- **The picture** (`core.share.DealCardPicture`) is built from the screens' own components, off screen, always at M text and 3 pixels a dp, so every phone draws the same card. **The awning's hairlines, fixed in passing:** each scallop's soft top edge drew a faint arc over its stripe, on the stall too, seen once the card was zoomed. The scallop is now drawn first (`Scenery.Awning`).
- **Sharing** (`core.share.Sharing`): the art worker draws the item and writes the PNG; the card itself is the render thread's. Tap to sheet was 0.4 s on the emulator. One share at a time; a second tap within a second opens no second sheet.
- **A card's file is named after the moment it's shared,** not 1, 2, 3 as first built: after the clean-up those began again at 1, and an app that remembers a picture by its address could have shown the old card.
- **The result's card** moved out of `HaggleScreen` into `ResultCard`, with Share deal beside Continue. "Couldn't share" comes over the result, and closing it brings the result back.

- **The game's name on the card is in `title`, not Rozha One** as first drawn: DESIGN keeps that face for speech and screen titles (§10, 7), and the checklist caught it.
- **BR-5's FileProvider half** (left by Phase 6): the authority is `${applicationId}.share`, as TRD §5.3 has it, so the debug and the Play build install side by side.

**The proof** (on `Medium_Phone_API_36.1`, Android 16, only; screenshots are `shots/p21-*`):
- **DONE WHEN 1: PASS.** `./gradlew check :android:assembleRelease :android:bundleRelease` → `BUILD SUCCESSFUL`; 1,024 tests, 0 failures (`logic` 540, `core` 263, `tools` 208, `sim` 13); the validator: 490 lines, 0 errors, 0 warnings. Among them `StatsTextTest.theExactLines_inEveryPhoneLanguage` under `mr-IN`, `bn-IN`, `ur-IN`, `ar-EG` and `tr-TR`; `ShareStatsTest.itHoldsNoIds`; `SharingTest.noDealsWords_holdAnId` (all 40 items), `theStats_holdNoId_andGoExactlyAsTheyAre` and `theCardsFile_holdsOnlyThePicture`; `FileProviderGuardTest`'s three; `ShareFilesTest`'s six.
- **DONE WHEN 2: PASS.** Two shares made `deal-card-1.png` and `deal-card-2.png`, 91,066 bytes each, and a third made another. With the first dated 08:55, the second 09:10 and the clock at 10:01, the next launch deleted the first and kept the others (`run-as ls -l cache/share`, before and after). The names were then changed to the moment of the share; `ShareFilesTest` covers the clean-up with those.
- **DONE WHEN 3: PASS.**
  - **Share opens the chooser** with the card and its words, 0.4 s after the tap (`p21-share-sheet`). Cancelled, the result is as it was and the save is byte-identical (`p21-result-after-cancel`). Three taps at once opened one sheet.
  - **The card's PNG,** from the phone's cache (`p21-card-from-device`): 1080 × 1080, opaque, no metadata, and byte for byte the same at M on 411 dp and at XL on 316 dp. All 40 items' cards were painted on the desktop and looked at.
  - **Another app read it** through the grant: Android's Print preview (`p21-print`). Nothing was sent anywhere.
  - **The stats preview:** a fresh install (`p21-stats-fresh`), a long-played save (`p21-stats-rich`), its share sheet with the same words (`p21-stats-chooser`), and back to the preview after a cancel (`p21-stats-back`).
  - **The error states:** the card that can't be written (`p21-share-failed`) and closed, back to the result (`-closed`); no chooser for the stats (`p21-stats-failed`).
  - **No Share deal** on a loss (`p21-loss`) or a purchase. The tallest result, with the loan's line and a hint (`p21-tall`).
  - **XL on 316 dp:** the result, Settings and the preview, each also scrolled (`p21-xl-*`).
  - **DESIGN §10: all 16 yes,** for the result, Settings, the preview, "Couldn't share" and the card, with the zoom test (`p21-zoom`).
- **DONE WHEN 4: PASS.** F12 AC1–AC3, F18 AC1 and AC2, IDEA H4-16 and F13 AC5 (no banknotes): above. **F18 AC3:** no error, and zeros where nothing has happened; Haggles and Days played read 1, because a new install opens on the first seller (F1).
- **The release build** (R8, signed; no new permission; 1.8 MB): played by hand from a fresh install to a ₹5 profit on a brass lamp, shared, and read by Print. That was the build before the name's face changed; nothing else differs.
- **Not verified:** any real phone, and Android 7 to 15. Another emulator (Android 9) was in use by something else on this PC, so it was left alone. To check: K34.

## Phase 22 — First launch and Settings

STATUS: DONE (2026-12-24)

GOAL: A fresh install opens on the voice picker, and one tap starts the first haggle, with the first offer inside 30 seconds. Settings has everything F16 lists.

BUILD:
- **The voice picker:** three voices, each with a sample line; mute. One tap goes straight into the first haggle with a patient seller, and the first hint says "All ₹ here is game money."
- **If two sellers leave without a deal,** the stall opens anyway (EF-1).
- **The first seller's price** always fits within the starting cash (a test).
- **Settings, in full:**
  - voice (the next line changes)
  - sound and mute; vibration
  - text size S, M, L or XL, which rebuilds every open screen (DV-7)
  - privacy policy and terms (from Phase 7)
  - credits and licences, with the OFL and Apache texts
  - the app and save versions
- **A way to Settings from the screens that have none** (F16 AC1; *found by doc check 8, 2026-12-22*): the Reveal, Sort, the godown, the player's own item and the kanakku. **Decided by the owner, 2026-12-22:** the gear on Sort, the godown and the kanakku. The Reveal goes without, since it moves on to Sort by itself within seconds; so does an own item, one tap from the screen it was opened from. F16 AC1 says so.
- **Hints:** one line each, the first time; seen only when dismissed. *Phase 12a (2026-12-14)* builds the haggle's first hints; this phase adds the rest.

OUT OF SCOPE: Report, Start over and the crash note (Phase 25); sound effects (Phase 23).

EDGE CASES: EF-1, SV-9 (the voice preselected when settings exist without a save), DV-7.

TESTS: CODE: launch routing; EF-1; the first seller's price. USER: `uninstall`, then reinstall: a stopwatch to the first offer; every Settings state.

READS: PRD F1, F13, F16, §6 (voice picker, settings); APP-FLOW §1.3, §2.1; DESIGN §2.2 (text-size steps), §6, §7, §8; EDGE-CASES EF-1, SV-9, DV-7.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. USER — `"$ADB" uninstall $PKG`, reinstall, launch: the voice picker, then the first offer within 30 s and the first deal within 60 s → screenshots at 0 s, at the first offer and at the first deal, with times from `am start -W` and a stopwatch.
3. USER — Settings with each row, and each text size (M, then XL on 316 dp) → screenshots; all 16 answers yes.
4. PRODUCT — F1 AC1–AC5; F13 AC3; F16 AC1–AC4 → each checked.

ASK FIRST IF: The first offer can't be reached within 30 s on LowEnd_A9.

DEPENDS ON: Phases 14, 8 and 7.

PLAN MODE: No.

PROGRESS:

Started 2026-12-23 on `phase-22-first-launch-and-settings`, cut from `main` after Phase 21 merged (PR #45). The plan:

1. **The settings store** (`core.persist`, where LLD §2.1 has it; `core.settings.PlayerSettings` holds the live ones): `bb-settings`, TRD §4.6's five values, behind the `SettingsStore` port. The voice and the text size apply from the first frame. **Done.**
2. **Launch routing and the voice picker** (`core.firstrun`): no save file means the picker, whatever the settings say (SV-9). The new game is made, and saved, only when a voice is tapped, so a game killed on the picker opens on it again. **Done:** on `Medium_Phone_API_36.1`, mute is kept through back and a relaunch, no save exists until the tap, and a double tap on a voice changes nothing on the haggle under it.
3. **EF-1:** if the first seller leaves without a deal, Continue brings the second one at once; after a second haggle without a deal the stall opens anyway, with one hint. **Done**, seen on `Medium_Phone_API_36.1`. The second is a walk-in seller too, with the pack's second item, genuine. They take a spare customer's place in Day 1's plan, or come as one more on a day of five, so DR40's 5–8 and "every type comes" both hold.
   - **What it turned up: the pace gate was passing by luck.** After this change `sim:run` said F7 AC5 fails, at 46 minutes. Over 300 games a player it's 42 with EF-1 and 41 without; samples of 10, which the gate played, swing from 32 to 51. The limit (30–45) hasn't changed: the gate now plays 300 games a player, each stopped at the shop, so it holds within about a minute.
4. **Settings in full:** the voice, sound, vibration and text size rows, over the ones there are. A new text size, or another voice, rebuilds every open screen, with Settings back on top (DV-7). **Done:** seen over the stall, a paused haggle, Sort (its marks kept), the godown and the kanakku.
5. **Credits and licences:** a page under Settings, with the full OFL and Apache texts. **Done:** the content is `content/licences/`, which the build checks and writes; `checkCredits`, in `check`, fails if the release ships a library that isn't credited (28 today).
6. **The gear** on Sort, the godown and the kanakku. **Done.** With the gear, at XL text on 316 dp, the godown's title pushed its cash into the margin, and a kanakku with ₹12,34,567 had its title on the coin. So neither title is in its bar now: "Godown" is under the awning, as the stall's is, and the kanakku's first caption says "Kanakku, day 4".
7. **The rest of the hints.** *The rules and the stall's banner came with item 3:* the stall, the first morning's auction, and Inspect, once there's been a deal. **Done:** each seen on `Medium_Phone_API_36.1`. Seeing the stall's found a fault: it says "Tap a customer", and today's special had pushed every customer under the panel. On Day 1 the customers now come first.
8. **The proof:** the stopwatch on a fresh install, on both emulators, and every state's screenshot at M and at XL on 316 dp. **Done**, below.

**Kept out, by the contract:** what plays a sound or a pulse, and the stall's mute button (Phase 23). The rows here save the choice.

**The proof** (on `Medium_Phone_API_36.1`, Android 16, and `LowEnd_A9`, Android 9; screenshots are `shots/p22-*`):
- **DONE WHEN 1: PASS.** `./gradlew check :android:assembleDebug sim:run` → `BUILD SUCCESSFUL`; 1,060 tests, 0 failures (`logic` 550, `core` 283, `tools` 214, `sim` 13), the golden replays among them; "all 28 libraries the release ships are credited". DR11, DR11a, HE-2 and F11 AC4 hold; "F7 AC5 holds: the shop after about 42 minutes". The phase's CODE tests: `LaunchTest` (the routing), `TheStallOpensAnywayTest` (EF-1) and the first seller's price against the starting cash.
- **DONE WHEN 2: PASS.** `uninstall`, `install`, launch, then a script that taps about a second after each screen appears; the time is counted from the launch command:

  | | `Medium_Phone_API_36.1` | `LowEnd_A9` |
  |---|---|---|
  | `am start -W`, `TotalTime` | 4,156 ms | 2,173 ms |
  | The voice picker is on screen | 5.2 s | 2.7 s |
  | The first haggle, after tapping a voice | 7.5 s | 4.8 s |
  | **The first offer (−25%)** | **9.2 s** | **6.3 s** |
  | **The first deal's result** | **13.3 s** | **10.6 s** |

  Three taps, as APP-FLOW §2.1 counts them (`p22-sw-*`, `p22-a9-*`). A person reads as well as taps: they have about 20 s of reading before the 30 s are up. No person has been timed yet.
- **DONE WHEN 3: PASS.** Settings with all ten rows at S, M, L and XL, and XL on 316 dp (`p22-set1`, `p22-s-small`, `p22-v-god-large`, `p22-xl-set*`); both cards; sound and vibration off; Credits, top and further down; no browser, at M and at XL on 316 dp (`p22-nb-*`). **DESIGN §10: all 16 yes** for the picker, Settings, its cards and Credits, with the zoom test (`p22-zoom`).
- **DONE WHEN 4: PASS.**
  - **F1:** AC1 (`p22-picker`; mute on it; nothing asked), AC2 (`p22-sw-1-haggle`, then `p22-h-stall`), AC3 and AC4 (the stopwatch; the verdict line is on the first deal's card), AC5 (relaunched on both emulators: straight to the game).
  - **F13 AC3:** at XL every line of the haggle scrolls into view, and none is cut at the sides, on 360 × 640 dp (`p22-a9-x*`).
  - **F16:** AC1 (the stall, the haggle, Sort, the godown and the kanakku opened it here; Inspect's and the auction's Pause card is unchanged), AC2 (Chrome opened, and back returned to Settings), AC3 (Credits, and `checkCredits`), AC4 (both versions).
- **SV-9:** the save deleted, the settings kept: the picker, with the voice marked (`p22-sv9`). **DV-7:** the text size changed with a haggle paused and ₹535 on the slider: the same round, still ₹535 (`p22-dv-draft*`).
- **The release build** (R8, signed, no new permission, 1.8 MB): a fresh install, a voice, Credits, another voice.
- **Not verified:** any real phone, and a person's own time to the first offer. Android 7: Phase 29.

## Phase 22a — Refactor: doc check 10's findings

STATUS: DONE (2026-12-25)

GOAL: Before Phase 23 changes every screen (back, resume, sound, small sizes), give four things that repeat across them one home each. Nothing a player sees changes (*added by doc check 10, 2026-12-24*).

BUILD:
- **"The turn is current, and a haggle is open"** is written out five times in `game.HaggleCommands` (`quick`, `accept`, `askLastPrice`, `walkAway`, `inspect`). It becomes one method there, as `Game.refuseAtStall` is the stall's.
- **A card's own button, busy with the rest:** five screens find it by its name and set it busy the same way (`AuctionScreen`, `SortScreen`, `GodownScreen`, `KanakkuScreen`, `StallScreen`). It moves to `core.ui`.
- **The top bar with the gear, the coin and the cash** is laid out the same way in `SortScreen`, `KanakkuScreen` and `StallScreen`. It moves to `core.ui.ScreenFrame`.
- **The save banner's row** at the top of the middle is made the same way in `RevealScreen`, `SortScreen`, `ItemScreen` and `KanakkuScreen`. It moves to `ScreenFrame`, beside `showSaveBanner`.
- **Two comments that name the wrong phase:** `tools.guards.ManifestGuard` (the FileProvider came in Phase 21, not 25) and `logic.content.CustomerTypeDef` (faces came in Phase 11).

OUT OF SCOPE: anything a player sees; the views' repeated fields and getters (LLD §5 says why); `SettingsScreen` and `NewerSaveScreen`, whose layouts differ from the frame's on purpose; the twelve classes past 300 lines, each still doing one job and far from 500; the build tools' two long methods.

EDGE CASES: IN-1, SV-5.

TESTS: CODE: every existing test passes with its expected values unchanged, the golden replays among them; the simulator's four reports come out the same.

READS: LLD §1.2, §5, §9; DESIGN §6; the classes in this phase's BUILD.

DONE WHEN:
1. CODE — `./gradlew check sim:run` passes, and `git diff --stat sim/reports` is empty → the output.
2. CODE — each of the four repeats is written once → a search for each.
3. USER — on the emulator, at M and at XL on 316 dp, the haggle and every screen named above, with their cards, look as they did on `main` → the same scripted walk on both builds, compared pixel by pixel; DESIGN §10's 16 answers stand.

ASK FIRST IF: a golden replay's hash moves, or a screen can't keep its look.

DEPENDS ON: Phase 22.

PLAN MODE: No.

PROGRESS:

Started 2026-12-24 on `phase-22a-refactor`, cut from `doc-check-10`, which holds this contract and isn't in `main` yet. So `doc-check-10` merges first.

- **"The turn is current, and a haggle is open"** is `HaggleCommands.refuseInHaggle`. Six commands ask it: the five above, and `offer`, which had its own version of the same two checks.
- **A card's own button** is `ModalCard.ACTION`, `actionOf` and `setBusy`. Five copies of the name and four of the lookup are gone.
- **The top bar with the cash** is `ScreenFrame.cashBar`. The haggle and the auction use it too: theirs has Pause in the gear's place, and was laid out the same way.
- **The save banner's row** is `ScreenFrame.column`, a middle whose first row waits for the banner, and `saveHealth`, which shows it. The godown and Inspect use it too. **A new screen that shows the save's health either calls `column` or writes its own `saveHealth`:** without one of them it would crash when a save first fails (LLD §5).
- **The two comments** are right.
- **Tests:** no expected value changed. Two are new: a card's button is busy with its screen, and nothing happens with no card up (`ModalCardTest`); a column's first row holds the banner only while saving fails (`ScreenFrameTest`). `ResultCardTest` names the button's constant where it lives now.

**The proof** (2026-12-25):
- **DONE WHEN 1: PASS.** `./gradlew --offline --parallel --continue check sim:run` → `BUILD SUCCESSFUL in 1m 5s`; 1,062 tests, 0 failures, the golden replays among them. DR11, DR11a, HE-2, F11 AC4 (broke 954 times in 12,800 days) and F7 AC5 (about 42 minutes) hold. `git diff --stat sim/reports` prints nothing.
- **DONE WHEN 2: PASS.** A search of `HaggleCommands` finds the pair of checks only in `refuseInHaggle` (`continueToNext` checks the turn too, but asks for a result that's owed, not an open haggle). `findActor(ACTION)` is only in `ModalCard`. The bar with a button and the cash is only in `cashBar`; the Reveal's bar has no button and the godown's has two, so each keeps its own. The banner's row is made only in `column`.
- **DONE WHEN 3: PASS.** On `Medium_Phone_API_36.1`, `main`'s build and this one, each APK checked by its hash on the device, walked with the same taps from the same saves on the same dates: 69 screenshots each, 48 at M and 21 at XL on 316 dp. **All 69 are identical to the pixel** below the status bar (`shots/p22a-old-*`, `p22a-new-*`). They hold the haggle with Pause, Inspect and a deal; Sort, an own item, the scrap card; the kanakku and its tier-up; the stall, low cash, the loan, the starter lot; the godown, its item card and its filter; the auction paused and left; the won lot, the Reveal; and, with the storage full, the banner on eight screens: Sort, the Reveal, an own item, the kanakku, the godown, the stall, Inspect and the haggle, whose Pause card says the last move isn't saved. So DESIGN §10's 16 answers stand.
- **Also seen by hand on this build:** a lot won by bidding; a sack emptying by itself; an offer tapped twice at once counted once; a look costing one point of patience; and a haggle killed and reopened on the same round.
- **Some captures had to be taken again,** and each kept one was looked at. One walk of `main` showed no banner because the storage fill had failed; the later fills log `Available: 0`. Two of the Reveal were taken as it passed on to Sort. And Android's own "System UI isn't responding" covered both builds' Inspect just after the emulator started, which compared as identical: a match only counts once the captures have been seen.
- **The emulator froze once and crashed once.** Too little memory is the likely cause, not a proven one: the PC had 1.3 GB free just after the crash. Without its window it ran to the end (CLAUDE.md). The game's log has no crash.
- **Not walked:** the bidding itself, compared between the builds (its bar moves in real time), and the owner's phone.

## Phase 23 — Sound, haptics, back and resume everywhere

STATUS: DONE (2026-12-30)

GOAL: Back does the safe thing on every screen, in both navigation modes. After Android kills the game, it comes back exactly where it was, on every screen. Sounds and haptics follow the mute and vibration settings.

*Split in two by the owner (2026-12-25), as recommended: its list had grown by about ten items. The small screens, XL text and "animations off" are Phase 23a.*

BUILD:
- **`BackDispatcher`'s policy table**, row for row with APP-FLOW §1.7.
- **Resume on every screen;** owed results come first (LC-3). Decide here what a result card shows behind it after a relaunch (K21; *doc check 9*).
- **Sound effects:** from Kenney's CC0 packs (*the owner, 2026-12-25*), as OGG, listed in Credits. There are no casino sounds (F14).
- **Mute** works on the voice picker, the stall and in Settings, takes effect at once, and survives a relaunch.
- **Haptics:** a 20–30 ms pulse only for a deal, an auction won and a tier-up, and only when vibration is on.
- **TalkBack** gets one spoken announcement (DV-9).

OUT OF SCOPE: Phase 23a's list; music (not in v1); notifications (after G3).

EDGE CASES: LC-3, DV-9.

TESTS: CODE: the policy table against APP-FLOW §1.7; the mute and vibration rules, with recording fakes. USER: back and process death on every screen, in both navigation modes.

READS: APP-FLOW §1.5, §1.7; PRD F14, F15 AC1, AC6, §7.7; DESIGN §4, §6; EDGE-CASES LC-3, DV-9, §7.

DONE WHEN (*the split divided 4, and changed nothing else: the split-screen card is Phase 23a's 2*):
1. CODE — `./gradlew check` passes, with the back-policy test matching APP-FLOW §1.7 row for row → the output.
2. USER — back on every screen, in gesture and in 3-button navigation → a screenshot after each press.
3. USER — Home, then `am kill`, on every screen; each relaunch lands where it was, with owed results first → screenshots.
4. USER — TalkBack's announcement → a screenshot.
5. PRODUCT — F14 AC1–AC4; F15 AC1 and AC6, in both navigation modes → each checked.

ASK FIRST IF: Any CC0 pack needs a credit the Credits screen can't show.

DEPENDS ON: Phases 17 to 22: every screen exists; Phase 22a (*doc check 10*); Phase 2's answer on the sounds: **yes, CC0 packs or jsfxr** (the owner, Phase 2, item 7). Each file is still named, with its source and size, before it's downloaded.

PLAN MODE: No.

PROGRESS:

Started 2026-12-25 on `phase-23-sound-back-resume`, cut from `main` at `1c99070` (PRs #47 and #48 in it). Items 1 to 5 are in `main` since the same day (PR #49). The rest is on `phase-23-sounds`, cut from `main` at `1e09122`.

**The owner's answers (2026-12-25), both as recommended:** the sounds come from Kenney's CC0 packs, and the phase is split, 23 and 23a.

**The plan** (plan mode not needed):
1. **Back.** A test reads APP-FLOW §1.7's own table and holds `BackDispatcher` to it: every row has its screen, and every screen its row.
2. **Resume.** A test for each row of APP-FLOW §1.3: killed there, the next launch opens there, owed results first. K21: a result owed at launch shows over the stall, where its Continue leads, instead of over an empty haggle.
3. **Cues.** One list of the moments that make a sound or a pulse (`core.audio.Cue`), told by the flows once their step is saved, and one class that decides from the settings whether anything is heard or felt (`core.audio.Cues`), with the `Sfx` and `Haptics` ports of LLD §3.1 behind it. Tests with recording fakes.
4. **Haptics on Android:** the `VIBRATE` permission (already on the allowlist: PRD §8.5, `ManifestGuard`), and one pulse of 25 ms.
5. **TalkBack:** the game's view says, once, that a screen reader can't read the game yet.
6. **The sounds:** the files, pinned by SHA-256 as the fonts are, checked and copied by `tools`, credited, and played through libGDX. **Needs the pack.**
7. **Mute on the stall:** Material Symbols' `volume_up` and `volume_off` (DESIGN §2.5). **Needs the owner's yes to download the two glyphs.**
8. **The proof:** back and a kill on every screen, in both navigation modes; TalkBack; the settings.

**What check 3 means on four screens** (APP-FLOW §1.3; `HaggleFlow` since Phase 15, `GodownFlow` since Phase 18): which screen is open is the UI's and isn't saved, so a restart from Inspect comes back to its haggle, from an own item to Sort or the stall, and from the godown, Settings or Credits to the screen the save says. Nothing decided is lost.

1. **Back: done (2026-12-25).** `BackTableTest` reads APP-FLOW §1.7's rows from the document itself and presses back on the real screens, on the JVM (`WholeApp`: the real launch, flows, screens and save files, nothing drawn). A row with no check fails it, and so does a screen with no row. Tried both ways: the Reveal's row pointed at the wrong action, and a made-up row in the document, each failed it.
2. **Resume: done (2026-12-25).** `RelaunchTest` kills the game at each place APP-FLOW §1.3 names and launches again: a haggle, a deal, a Lesson, the peek, the bidding, a lot won and lost, a half-empty bag, Sort, the kanakku, the tier-up, a newer save. **K21 is fixed:** a result owed at launch shows over the stall, where its Continue leads (`OwedResultCard`), and the save's format didn't change. Seen on `Medium_Phone_API_36.1`: `shots/p23-relaunch-deal.png` and `p23-relaunch-lesson.png`; the card stays through a font size change, Continue goes on to the second seller, and back works as Continue.
3. **Cues: done (2026-12-25).** Ten moments (`core.audio.Cue`), nine sounds, each told by its flow in the same frame its saved step shows; what a launch or a new text size brings back is silent. `Cues` asks the two settings and nothing else. `CuesInPlayTest` plays the whole app and writes down what's heard and felt; `CuesTest` holds the settings (F14 AC2, AC3).
4. **Haptics: done (2026-12-25).** `VIBRATE` in the manifest, and one 25 ms pulse through libGDX (`Gdx.input.vibrate`), which already handles every Android from 7 up, so `android` needed no code. On `Medium_Phone_API_36.1`, `dumpsys vibrator_manager` shows `Step=25ms` once, at the deal; with Vibration off in Settings, the next deal adds none. Android counts it as touch feedback, so a phone with that turned off stays still too.
5. **TalkBack: done (2026-12-25).** The game's view carries one line, "This game can’t be read by a screen reader yet." (`ui_screen_reader`), and TalkBack says it once, after the game's name: `shots/p23-talkback.png`, with TalkBack 16 showing its words. **Found on the way:** at a cold start TalkBack can reach the view before the line is set, and then said only the name; the view is a live region now, and three launches out of three said it. **DV-9:** a tap at the exact centre of 13 places (each save of `RelaunchTest`) decided nothing: the save was the same after each.
6. **The sounds: built.** The owner said yes on 2026-12-25 to the pack and the two icons, free to use and free of copyright.
   - **The pack:** Kenney's "RPG Audio", from [OpenGameArt](https://opengameart.org/content/50-rpg-sound-effects), where Kenney uploaded it: `RPGsounds_Kenney.zip`, 690,952 bytes, SHA-256 `3ae398ad63e293f9c450bda22d5d81c3af69c74df66fc1400f33c012c0bbc231`. The page and the pack's own licence file both say CC0. Its download is deleted; nine of its 50 files are kept in `content/sounds/`, renamed for their moment (DESIGN §4), with that licence and their pins: 125,722 bytes.
   - **How they were chosen:** by name, length, loudness and brightness, not by ear, which the agent hasn't got. No coin, bell or bright ring was taken. **The owner's ear decides;** a file is swapped by replacing it and its pin.
   - **Built by `:tools:copySounds`** before every build that packs the assets: it refuses a file that doesn't match its pin, isn't OGG Vorbis, or takes all nine past 400 KB (`SoundFilesTest`). `core`'s own test holds one file to each `SoundId` and no other.
   - **Credited** in Credits & licences: "RPG Audio, the sounds", "CC0 1.0, public domain", "Kenney (www.kenney.nl)".
7. **Mute on the stall: built.** An icon button beside the gear, `volume_up` with the sound on and `volume_off`, filled, while muted, from Google Fonts' own API as before (4,696 and 2,408 bytes, pinned; the eight icons already in use have the same outlines). It changes the one setting the voice picker and Settings change, and stops a sound that's playing. `CuesInPlayTest`: it holds after a relaunch, and shows what Settings did.

**K36, fixed** (*the owner's yes, 2026-12-25, as recommended*)**:** the save is given up only after two launches in a row die loading it. The marker now says whether it's the second try (`SaveFiles.LoadingMarker`). **Only the save gets one, not the backups:** `bak1` is often a copy of the save that failed, so a second try there would only add crashes. The worst case, a save and a `bak1` that both crash, reaches `bak2` on the fourth launch (`LoadOrderTest`).

**8. The proof (2026-12-25 and 12-30, `Medium_Phone_API_36.1`):**
- **DONE WHEN 2, back:** 21 places, in both navigation modes, with a real tap on the back button and a real swipe from the edge: `shots/p23-back-button-*` and `p23-back-gesture-*`, one after each press. Every one did what APP-FLOW §1.7 says. Its row for the hammer said only "Stall"; a lot won goes on to its Reveal, so the row says so now and `BackTableTest` holds it.
- **DONE WHEN 3, a kill:** the same 21 places, each left with Home and killed with `am kill`, checked to be really dead: `shots/p23-kill-*-before` and `-after`. Each came back where it was, owed results first; Inspect, the godown, Settings and Credits came back to the screen under them.
- **DONE WHEN 4:** `shots/p23-talkback.png` (item 5).
- **DONE WHEN 5:** F15 AC1, a haggle with an offer made, force-stopped, in both modes: the same customer, item, offers, mood and patience, and the save byte for byte (`shots/p23-ac1-*`). F15 AC6: the stall's Leave card in the back shots. F14 AC1: the voice picker's Mute sounds. F14 AC3: item 4. F14 AC2 and AC4: below.
- **The sounds (2026-12-30):** each played at its own moment, one launch after another, and read back from Android's mixer (`dumpsys media.audio_flinger`), where a file is known by its length: an offer 13,282 frames, a walk-away 13,559, the hammer 11,532, an item out 34,681, scrap 43,536, the day's end 11,069, the tier-up 44,110. A deal and a bid are both 12,544, so the moment tells them apart. No file failed to load. **Nobody has listened to them yet:** the emulator runs without sound, so that's the owner's, on the phone.
- **F14 AC2, mute:** muted on the stall, a whole auction played twice, one lost and one won, and nothing reached the mixer. It's still muted after a relaunch, and Settings says "Off. Tap to turn on.": `shots/p23-stall-sound-on.png`, `-muted`, `-muted-relaunched`, `p23-settings-muted.png`. A sound cut off in the middle is tested (`CuesTest`, `CuesInPlayTest`), not seen here.
- **F14 AC4:** all nine are CC0, and listed: `shots/p23-credits.png`.
- **F5 AC9, its sound half:** the bag's sound is cloth. No reel, bell or coin in any of the nine.
- **Haptics, the rest of item 4:** the vibration log has one pulse for the lot won and one for the tier-up, and none for a lot lost, a walk-away, scrap or the day's end.
- **K36:** the game killed with `am force-stop` while it loaded the save. Once: the same haggle, no card (`shots/p23-k36-one-kill.png`). Twice in a row: "Backup restored", with the save kept in `broken/` (`p23-k36-two-kills.png`).
- **The release build,** shrunk and signed, on the emulator: 1,950,655 bytes, and an offer sounds. Uninstalled after.
- **DESIGN §10,** for the one screen whose look changed, the stall's top bar, at M and at XL on 316 dp with ₹99,99,999 (`p23-stall-sound-on-xl.png`, `-muted-xl`): 16 yes, after one fix. **Question 9 was a no:** the gear's and mute's targets touched. They're 8 dp apart now. Question 16: both icons are sharp at 4×.
- **`sim:run`:** DR11, DR11a, HE-2, F11 AC4 and F7 AC5 all hold (the shop after about 42 minutes), and the reports are unchanged.
- **DONE WHEN 1:** `./gradlew check` passes on 2026-12-30: 1,099 tests, 0 failures, `SoundFiles: 9 sounds, 125722 bytes`, `Content: 518 lines, 0 errors, 0 warnings (release rules).`, `CreditsGuard: all 28 libraries the release ships are credited`. `BackTableTest` reads APP-FLOW §1.7's rows from the document.
- **Seen on the way, as designed:** just after a cold launch the faces come a moment later than the screen, because they're drawn off the frame (Phase 11). On this emulator it's 1–2 s.

**A test that hung a push, fixed (2026-12-25):** the test phone (`RecordingPlatform`) kept what's posted in a queue that two threads mustn't share, and the save writer and the art worker both post. Now and then an answer from the writer was lost, and `CuesInPlayTest` waited for it for ever. Two threads posting at once lost one in 15 of 20,000 rounds before the fix, and in none after it. The game was never affected: it posts through libGDX, which locks. The test's loops now give up and fail.

## Phase 23a — Small screens, XL text, animations off

STATUS: DONE (2026-12-30)

GOAL: Every screen can be used at XL text on a 316 dp phone, in a split screen and with animations off (*split from Phase 23 by the owner, 2026-12-25*).

BUILD:
- **Split screen:** below the minimum size, a "Make the window bigger to play" card (DV-6).
- **Animations off:** fades only (DESIGN §4).
- **The haggle screen at XL text on 316 dp** (DV-2's rest, K14; *added by doc check 3, accepted by the owner 2026-12-13*): the panel leaves the middle room for the face and the speech line, and below 300 dp the whole layout scales down evenly. Phase 11 did the history's part. **With it, the other XL issues:** the auction's middle (K25) and a launch card's date wrapping inside itself (K22) (*doc check 7*); the "Sold to you" card on a very short screen (K30), and the stall's special and a regular's line, which need scrolling (K32) (*doc check 9*); the tallest deal result's hint (K33), and the haggle's short middle on a 360 × 640 dp phone (K35) (*doc check 10*).

OUT OF SCOPE: Anything about sound, back or resume (Phase 23).

EDGE CASES: DV-2, DV-6, DV-8.

TESTS: CODE: the motion rules with animations off; the minimum size. USER: every screen at XL text on 316 dp, and with animations off.

READS: DESIGN §2.2, §4, §6, §10; EDGE-CASES DV-2, DV-6, DV-8, §7; KNOWN ISSUES K14, K22, K25, K30, K32, K33, K35.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output.
2. USER — the split-screen card → a screenshot (*Phase 23's 4, its other half*).
3. USER — K14, K22, K25, K30, K32, K33 and K35: each fixed, or kept with the owner's yes → a screenshot of each at XL text on 316 dp, or at the size its row names.
4. USER — with animations off, each card and screen change only fades → screenshots mid-fade.

*Checks 1, 3 and 4 were proposed with the split, since Phase 23's checks named only the card. The owner confirmed them as written (2026-12-30).*

ASK FIRST IF: A fix takes something off a screen, or changes a size in DESIGN's scales.

DEPENDS ON: Phase 23.

PLAN MODE: No.

PROGRESS:

**Started 2026-12-30.** Branch: `phase-23a-small-screens`, cut from `main` after PR #50.

**Found before starting:** DESIGN §4 has always described a fade between screens ("fades in and grows from 0.95 to 1.0 in 220 ms; the outgoing one fades out in 150 ms"), and the traceability table counted it as built in Phases 6 and 14. It never was: screens swapped at once, and no doc said it was dropped. DONE WHEN 4 looks at each screen change mid-fade, so it's built here, as DESIGN has it.

**In `main`** (PRs #51 and #52). **After it, a code review of Phases 23 and 23a** found one bug, from Phase 23's fix of K21, and it's fixed: KNOWN ISSUES K39.

**The plan** (each item: its tests, its docs, a commit):
1. **Animations off, and the fade between screens** (DV-8): one place that says how long a fade takes and whether things move; the cards, banners, buttons, faces, the Reveal and the screens ask it.
2. **The minimum size** (DV-6): the card, with the haggle and the auction paused under it; below 300 dp wide, everything scales down evenly.
3. **The launch card's date** (K22): it never breaks inside itself.
4. **The haggle's panel and middle** (K14, K35).
5. **The auction's middle** (K25), and **the cards** (K30, K33).
6. **The stall** (K32).
7. **The proof:** every screen at XL text on 316 dp, in a split screen, and mid-fade with animations off; DESIGN §10; the docs.

**Progress:**
- **Item 1 done (2026-12-30): the motion.** `Motion` is one object in `Styles` that reads Android's setting as it is then: with "Remove animations" on every fade takes 100 ms and nothing moves or grows, a pressed button's 0.97 and the Reveal's scroll included. `core.ui.ScreenLayer` fades one screen into the next as DESIGN §4 says. The screen on its way out takes no taps and its clocks stop; a screen passed through within a frame, as the stall is between the bag and Sort, is never seen; a launch's first screen doesn't move. Tests: `MotionTest`, `ScreenLayerTest`; `core`'s 327 pass.
- **Item 2 done (2026-12-30): the minimum size** (EDGE-CASES DV-6 has the numbers and why). In half of a split screen one card says "Make the window bigger to play", the haggle or the auction paused under it; two thirds of the screen plays (`shots/p23a-split-half.png`, `p23a-split-two-thirds.png`). Under 300 dp wide everything scales down evenly. **The manifest declares no minimum:** Android would crop the game to the window instead of telling it. The 480 dp column for wide windows, in DESIGN §2.6 since the start, was never built either; it's built. **Found by the tests:** after the window grew back, the game was put over the card as it faded out. **Found on the emulator:** a card with no button is lower than its shadow's corners, which overlapped as a dark band beside it; a low card's shadow is squashed to fit now. Tests: `WindowSizeTest`, `SmallWindowTest`, `BackTableTest`'s new row, `ScreenFrameTest`.
- **Item 3 done (2026-12-30): the launch card's date** (K22). A no-break space, baked with the fonts, holds a date together. A content file still can't have one: the validator refuses it as invisible (IN-2).
- **Item 4 done (2026-12-30): the haggle's panel and middle** (K14, K35). A short screen gets a tighter layout: DESIGN §6 has what changes, and `ScreenFrame` tells each screen (`ScreenFit`). Nothing is taken off a screen and no scale changes: `ShortScreenTest` checks that the haggle, the auction and the stall say the same words on 360 × 640 dp as on 411 × 914 dp. The face goes from 96 to 56 dp there, and the item's drawing from 72. The panel's controls moved out of `HaggleScreen`, past 300 lines, into `HagglePanel`.
- **Item 5 done (2026-12-30): the auction's middle and the cards** (K25, K30, K33). The auction's lot, price and time come before the rivals on a short screen. K30's button was inside its card already, since Phase 20 made a tall card's text scroll; what was left was K33's fault too, that nothing said there was more. Every card that scrolls now has a bar saying so (`CardList`, which the six hand-made lists became).
- **Item 6 done (2026-12-30): the stall** (K32, and K35's last part). On a short screen the special and the customers come before the counter. `DisplaySlots` and `SoundButton` moved out of the stall's two classes, both past 300 lines.
- **Item 7 done (2026-12-30): the proof**, on the emulator only. Its finds, fixed on the way:
  - **One card after another flashed the screen behind.** The first card and the dimming went in one frame, and the next faded in. They cross-fade now, and the dimming stays (`ModalLayer`, `ModalLayerTest`; DESIGN §4).
  - **The godown's button** had fallen below the fold on a short screen, with the counter it stood over. It's on the day's line there.
  - **A game reopened on the auction's result** showed an empty price tag for a moment as the screen faded out (`RelaunchTest`).
  - **New, not fixed:** K37 and K38.

**DONE WHEN, with the evidence (2026-12-30):**
1. **PASS.** `./gradlew check`: `BUILD SUCCESSFUL`; 1,132 tests, 0 failures. `./gradlew sim:run` says the same as before, and its reports are unchanged.
2. **PASS.** `shots/p23a-split-half.png`: "Make the window bigger to play" in half of a split screen. After item 7's change to the cards it was seen again on a 1080 × 1150 px window: back does nothing under it, and the haggle comes back paused.
3. **PASS,** with the owner's yes of 2026-12-30 to keep what's left of K35. K14, K22, K25, K30, K32 and K33 are fixed, each with its screenshot in its KNOWN ISSUES row. K35 is fixed at 360 × 640 dp; what's left of it, at XL text on 316 × 561 dp, is kept.
4. **PASS.** 18 frames caught mid-fade with "Remove animations" on (`shots/p23a-fade-*.png`): eight cards, one card giving way to another, and nine screen changes. In each, everything is where it starts or ends, only fainter. The same measurement with animations on finds the movement. The small-window card wasn't caught mid-fade; it's the same `ModalLayer`, and `ModalLayerTest` covers that.

**An ordinary phone (411 × 914 dp, M text) sees nothing new:** ten screens are the same, pixel for pixel, before and after items 4 to 7.

**DESIGN §10,** on every screen at XL text on 316 dp and on the short 360 × 640 dp ones: yes to all but question 15 on one screen. The haggle at XL on 316 dp shows no price tag until a scroll (K14); it did before this phase too. Question 12's width is 320 dp; these are narrower.

**For the owner's eye:** ASK FIRST IF names "a size in DESIGN's scales". The face (96 dp to 56) and the item's drawing (72 to 56) are smaller on a short screen. They're components' sizes, not the type, spacing or radius scales, so it was built and written in DESIGN §6. *Told on 2026-12-30, the owner raised no objection.*

## Phase 24 — Spike: hand-offs and backups

STATUS: DONE (2026-12-30)

GOAL: Know whether the backup rules work as written, in the cloud and phone-to-phone, and how `restoreAnyVersion` behaves by default. Know which email apps keep the report's subject and body (LLD U13, U14).

BUILD (on branch `spike/handoffs`, thrown away):
- Draft rules in both files, with `<cloud-backup>` and `<device-transfer>`.
- Back up and restore with `bmgr` on two emulators, cloud and device-to-device.
- Restore a backup from a newer version.
- Send the same `ACTION_SEND` with a `mailto:` selector to Gmail and to one other email app.
- Write the answers into LLD §10 and TRD §4.11 and §6.3.

OUT OF SCOPE: The real rules and reports (Phase 25).

EDGE CASES: BR-2, HO-1.

TESTS: None kept.

READS: TRD §4.6, §4.7 (flag 2), §4.11, §6.3; EDGE-CASES BR-2, HO-1; Android's Auto Backup page (EDGE-CASES §8).

DONE WHEN:
1. LLD §10's U13 and U14 rows carry dated answers with their evidence: the `bmgr` output for each kind of restore, what each restore left in the app's files (`run-as ls`), and screenshots of the email app's compose screen in each app tested.

ASK FIRST IF: Testing a second email app means installing one. That's a download.

DEPENDS ON: Phase 12.

PLAN MODE: No.

PROGRESS:
- **Branch** `phase-24-handoffs-spike`, for the answers, cut from `main` after PR #54, 2026-12-30. The throwaway code goes on `spike/handoffs`, which stays local, as the other spikes' did.
- **Found before starting** (Android's Auto Backup page, read 2026-12-30): since Android 16's second quarterly update (API 36.1), `dataExtractionRules` has a third section, `<cross-platform-transfer platform="ios">`. The page says a mode with no rules "is fully enabled for all content", as `<device-transfer>` is. TRD, EDGE-CASES BR-2 and Phase 25 name only two sections. The spike looks at the third too.
- **The plan** (PLAN MODE No):
  1. **The draft rules** in both files (`spike/handoffs`): only `save/game.json`, `save/bak1.json`, `save/bak2.json` and `shared_prefs/bb-settings.xml`, in `<cloud-backup>` and `<device-transfer>`, and in `fullBackupContent` for Android 11 and older. Five debug builds: today's (no rules), `<cloud-backup>` only (BR-2's trap), both sections, both as version 2, and both with `restoreAnyVersion`.
  2. **A full set of files** put in the app before each backup: the save, its backups, a half-written `.tmp`, the loading marker, a broken save, a crash note, the settings, M4's compliance record, a shared card and the `seen-save` marker. After each restore, `run-as ls` says which came back.
  3. **Restores,** each a real uninstall and install, as a new phone's is: cloud and phone-to-phone on `Medium_Phone_API_36.1` (Android 16), cloud on `LowEnd_A9` (Android 9), through Android's local test transport, which needs no Google account; and phone-to-phone through Google's own transport too, if it runs without one.
  4. **A newer version's backup** restored into an older build, with and without `restoreAnyVersion`.
  5. **The report email,** three ways (today's `ACTION_SENDTO`; `ACTION_SEND` with a `mailto:` selector; and that with the subject and versions in the link too), into Gmail and Thunderbird 26.1 (*the owner's yes, 2026-12-30:* 11.8 MB from the project's GitHub releases; checksum and signature checked). Both need a mailbox before they'll compose, so a throwaway mail server on this PC stands in, with no real account.
  6. **The answers:** LLD §10's U13 and U14, TRD §4.11 and §6.3, EDGE-CASES BR-2 and HO-1, and Phase 25's list where they change it.
- **Done:** all six, 2026-12-30. The one part not run is item 3's Google transport: the local one had answered the question.
- **What the spike found:**
  - **Backups:** the draft rules work as written, on Android 16 and Android 9. A `<cloud-backup>` section alone lets a phone-to-phone copy take everything. A newer version's backup isn't restored into an older build. The third section isn't needed.
  - **Email:** the game's way (`ACTION_SENDTO` and the extras) keeps the whole report in Gmail and Thunderbird. EDGE-CASES HO-1's planned way would have hidden Thunderbird, or made it drop the report; HO-1 is corrected.
- **A first round of backup results was thrown away.** Android had frozen the test transport, so some trials may have run in the wrong mode, and an install restores by the cloud rules even from a phone-to-phone backup. Every result kept comes from a rerun that restarts the transport and also restores by hand.
- **DONE WHEN 1: PASS.** LLD §10's U13 and U14 are answered and dated. The evidence, not in git: `shots/p24-bmgr/` (14 outputs: `bmgr`, and what came back) and `shots/p24-*.png` (each email app's compose screen).
- **On emulators only.** No real cloud backup, no two real phones, no Outlook or Samsung Email.
- **Nothing in the game changed.** The throwaway code is on `spike/handoffs`, local. The made-up mailbox and Thunderbird are off the emulator, and its settings are back.

## Phase 25 — Safety basics: reports, crash notes, Start over, backups, guards

STATUS: DONE (2026-12-30; check 6's F17 AC2 figure accepted by the owner)

GOAL: The player can report a problem or a line by email, after reading every word of it. Crashes leave notes with no IDs. Start over wipes everything. Backups carry only what they should.

BUILD:
- **Report a problem:**
  - reasons listed only if they apply to this version
  - the whole message shown first, carrying the versions and no IDs
  - the crash note offered only when one exists
  - the email hand-off as Phase 24 found (LLD U14): `composeEmail` as built, with nothing but the address in the link; with no email app, the address shown (F19)
  - *for this phase's plan, both recommended by Phase 24:* the address always shown with the message, because Gmail with no account loses the report and the game isn't told (F19 AC5); and the player's own line put last, after the crash note, because Gmail opens at the end of the message
  - the "Couldn't read your save or its backups" card gains its Report button, prefilled with "lost progress": Phase 13 keeps the broken files and the reason (*added by Phase 13's plan, 2026-12-14*)
- **Report this line:** a long-press on any line.
- **Crash notes:** at most 3, each at most 16 KB, no IDs; the crash is then passed on to Android's own handler. A crash while loading leaves one too: the loading marker already gives the save one more try, then starts from the next backup (SV-6; *since Phase 23, doc check 11*), so a save that really crashes the game leaves two notes.
- **Start over:**
  - asks twice
  - locks input, drains the writer, deletes everything, and raises a generation number (LC-4)
  - leaves AndroidX's `profileInstalled` behind
- **The backup rules** in both files and both sections (BR-2), with their test. Phase 24's draft works as written (LLD U13).
- **The merged-manifest guard** in full (TRD §4.11): Phase 6 built permissions and exports; this adds `allowBackup`, `dataExtractionRules` and `fullBackupContent`, the back callback, `appCategory`, the launcher's `singleTask`, and release builds not debuggable.
- **The restore card** for a save that came through Android's backup, checked on two emulators.

OUT OF SCOPE: "A bad ad" and "a purchase" as report reasons (they arrive with ads and purchases).

EDGE CASES: LC-4, BR-2, HO-1, SV-6 (the crash note), DC-3.

TESTS:
- **CODE:** the report body (reasons, versions, no IDs); the crash note; the backup-rule parse test; the guards.
- **INTEGRATION:**
  - Start over against a slow writer
  - a forced crash leaves a note, and Android's crash dialog still appears
- **USER:** every card; restore on a second emulator.

READS: PRD F15 AC5, F17, F19, CR13, CR16; TRD §4.6–§4.8, §4.11, §5.3; IDEA H4-11 to H4-13; EDGE-CASES LC-4, BR-2, HO-1.

DONE WHEN:
1. CODE — `./gradlew check` passes, listing the report, crash-note, backup-rule and manifest guards → the output.
2. INTEGRATION — Start over with the slow-commit switch on: the next launch is a first launch, and `"$ADB" shell "run-as $PKG ls -R files"` shows only `profileInstalled` → the output (IDEA H4-12).
3. INTEGRATION — a forced crash from the dev menu leaves a note, and the next Report a problem offers it → screenshots.
4. USER — Report a problem from reason to email app, plus its no-email-app fallback; Report this line; Start over's two confirmations → screenshots; all 16 answers yes.
5. PRODUCT — back up, then restore on a second emulator: the save and settings return, and the "Your progress from … is here" card shows → screenshots (F15 AC5, H4-13).
6. PRODUCT — F17 AC1–AC2; F19 AC1–AC5 → each checked.

ASK FIRST IF: The email hand-off can't carry the subject and body in Gmail.

DEPENDS ON: Phases 24, 22 and 13.

PLAN MODE: Yes: reports, crash notes, Start over and backups all touch the player's data.

PROGRESS:
- **Branch** `phase-25-safety-basics`, cut from `main` after PR #55, 2026-12-30.
- **The plan** (PLAN MODE: Yes; approved by the owner, 2026-12-30, with Phase 24's two additions):
  0. **Docs first:** the PRD's data table had no row for crash notes; TRD §5.3 gets the report's new order.
  1. **The backup rules** in both files and both sections, from Phase 24's drafts, with their test; the manifest guard gains the three backup attributes. It already checks the rest of its list (Phase 8a), and the FileProvider has its own test (Phase 21).
  2. **Crash notes:** `core.report.CrashNotes` (the text and the files) and `android.CrashHandler`, installed before the game starts; "Crash the game" in the dev menu.
  3. **Report a problem:** the reasons, then every word of the message with our address beside it, then the email app. The card stays open, because the game can't tell that Gmail lost the report. From Settings, and from the "Couldn't read your save or its backups" card.
  4. **Report this line:** a long press on any line that has all three voices, through one listener over every screen.
  5. **Start over:** two cards; the wipe runs on the save writer's own thread behind a generation number, `game.json` last, and the voice picker comes straight after, with no restart. The empty `seen-save` marker stays: it says nothing about the player. A debug-only launch option slows each save, for check 2: EDGE-CASES §6's switch was never built.
  6. **Finish:** `Screens` is split before it grows; the docs; the checks.
- **Check 5's second emulator** (the owner agreed with the plan): two fresh copies of `LowEnd_A9`, one after the other, the backup copied from the first to the second. Android 16's emulator has no root, so there it's an uninstall and an install, as in Phase 24.
- **Left out, for known issues:** a "copy address" button; the address beside the newer-save block's "Write to us", which has the same gap with Gmail.
- **Done:** item 0.
- **Item 1 done (2026-12-30), the backup rules:** `res/xml/data_extraction_rules.xml` and `backup_rules.xml` name the save, its two backups and the settings, and nothing else. `BackupRulesTest` (3) fails if a file is added or missing in any section; `ManifestGuard` now checks `allowBackup` and both rule files too, in the debug and the release manifest.
  - **On `Medium_Phone_API_36.1`,** with every kind of file planted (a crash note, a broken save, a deal card, the markers): the cloud backup and the phone-to-phone transfer each brought back only those four, and the save's and the settings' checksums were unchanged. The commands are Phase 24's (EDGE-CASES §7).
- **Item 2 done (2026-12-30), crash notes:** `core.report.CrashNotes` and `CrashHandler`, installed by `AndroidLauncher` before the game is made; `AppVersions` also says the Android version. `CrashNotesTest` (9).
  - **Changed from the plan:** the handler is in `core.report`, not `android`, so the JVM tests can check that a crash is passed on even when its note can't be written.
  - **On `Medium_Phone_API_36.1`:** "Crash the game" in the dev menu left `crash-1.txt`, and Android recorded the crash itself (`data_app_crash`). With K40's bad settings file, a crash at start-up left its note too.
- **Items 3 and 4 done (2026-12-30), Report a problem and Report this line,** in one commit because they share the cards. `core.report`: `Report` (its words, field by field), `ReportCards`, `Reporting` (the flow) and `LineReports` (the long press). Settings and what it opens moved out of `Screens` first, into `SettingsLinks`; `AddressCard` replaces two copies of the same card. 13 new lines in `strings.csv` (533 now).
  - **The long press** is 0.5 s. A label knows which line it shows (`DfLabel.voiced`), and one listener over every screen and card finds it. `ReportThisLineTest` walks 15 saves in Tanglish and fails if any voiced line on screen can't be reported (tried: unmarking the verdict fails it).
  - **Tests:** `ReportTest` (4, the exact words), `ReportingTest` (6) and `ReportThisLineTest` (5) in the whole app.
  - **On `Medium_Phone_API_36.1`,** at M text and at XL on a 316 dp screen: the reasons, the message, the crash note ticked, a line and a hint held, and no email app (`shots/p25-*.png`). One long press in six did nothing, just after a display-size change on a slow emulator; five after it worked.
- **Item 5 done (2026-12-30), Start over:** `core.app.StartOver` and `core.settings.StartOverCards`; `SaveWriter.wipe` and its generation number; `SaveDisk.wipe`; `SettingsStore.clear`; `BazaarBossGame.open()`, which makes the settings, the launch and the screens, and runs again after the wipe. 10 new lines in `strings.csv` (543 now).
  - **A double tap deletes nothing** (DESIGN §7): on the second card Cancel is the marigold button, and Delete my game rests, greyed, for its first second (`GameButton.restsFor`). *Found on the emulator:* Cancel's place alone wasn't enough. At XL text on a 316 dp screen the buttons stack, Delete my game stood where Start over had been, and a double tap there began the delete. `StartOverTest` covers it.
  - **If the phone won't delete a file,** the "Couldn't delete everything" card shows over the game as it was (tried with a read-only folder, at M and at XL).
  - **`--ei slowCommit <ms>`** (debug builds) holds every save just before its rename; it counts only on the launch that starts the process. EDGE-CASES §6.
  - **Tests:** `StartOverWipeTest` (4), `StartOverTest` (6, in the whole app) and `SettingsRowsTest`. Tried: without the generation check, three of them fail; with `game.json` deleted before its backups, the kill test fails.
  - **Check 2, on `Medium_Phone_API_36.1`:** an offer with its save held for 25 s, Home and back (Pause), Settings, both cards, Delete my game. The held save never landed; the voice picker came by itself; `ls -R files` shows only `profileInstalled`; the settings file is an empty map; the next launch opens the voice picker again.
- **Item 6 done (2026-12-30), the docs:** LLD (§1.2, §3's interfaces, §4, §7.2), APP-FLOW (§1.2, §1.3, §1.7, §1.8), DESIGN §7, EDGE-CASES (§6: the slow-commit switch now exists; LC-4, HO-1, BR-2), PRD §6, TRD §4.8, §4.10 and §5.3, CLAUDE.md. K41 and K42 hold what was left out. `BackTableTest` caught APP-FLOW's new back row, which had no check behind it: it has one now, back mid-delete included.
- **DONE WHEN, with the evidence** (2026-12-30; emulators only, never the owner's phone; captures in `shots/p25-*.png`, not in git):
  1. **PASS.** `./gradlew check`: `BUILD SUCCESSFUL`, 1,173 tests, 0 failures, with `ReportTest` (4), `ReportingTest` (6), `ReportThisLineTest` (5), `CrashNotesTest` (9), `BackupRulesTest` (3), `StartOverWipeTest` (4), `StartOverTest` (6), `ManifestGuardTest` (8), and `ManifestGuard` on the debug and the release manifest. The simulator's reports are unchanged.
  2. **PASS.** Item 5's record above: an offer's save held for 25 s, Start over before it landed, and `ls -R files` shows only `profileInstalled`; the relaunch is a first launch. The same on Android 9.
  3. **PASS.** The dev menu's crash left `crash-1.txt`, Android counted the crash itself, and the next report offered the note (`p25-m-message`, `p25-m-note`). A crash at start-up leaves one too (item 2).
  4. **PASS.** Report a problem from the reason to Gmail, sent, and compared at a throwaway mailbox on this PC: the subject, the versions and the whole note arrived, "What happened:" last, with Gmail's cursor right after it (`p25-m-gmail`). The card, with the address, is still up on coming back (`p25-m-aftersend`). No email app (`p25-m-noemail`), Report this line (`p25-m-line`), Start over's cards (`p25-m-startover1`, `-2`, `p25-m-deleting`, `p25-m-notdeleted`), and each at XL on a 316 dp screen with a full 16 KB note (`p25-xl-*`). DESIGN §10's 16 answers are yes; on the second card the one marigold button is Cancel, the safe choice (§7). The 4× zoom is `p25-zoom`.
  5. **PASS.** Two fresh copies of `LowEnd_A9`: phone A's backup, copied to phone B, came back when the game was installed there. The save's and the settings' checksums are phone A's, and "Your progress from 30 Dec 2026 is here" shows (`p25-a9-phoneA`, `p25-a9-phoneB`). On Android 16, the same by an uninstall and an install (`p25-m-restored`).
  6. **PASS; the owner accepted one figure (2026-12-30).** F19 AC1–AC5 and F17 AC1 pass. **F17 AC2:** nothing of the old game remains, but App info's "User data" reads 86 kB after Start over, against 66 kB on a fresh install (152 kB before it; `p25-m-size-fresh`, `-over`). The 20 kB is two files with nothing in them, counted in disk blocks: the settings file with no values, and the `seen-save` marker that the plan keeps. A new game makes both again as soon as it starts. *Accepted by the owner:* deleting the settings file could race a setting still being saved, and bring old settings back.

## Phase 26 — Dialogue, part 1: the haggle in three voices

STATUS: DONE (2027-01-01)

GOAL: Every haggle line is written in English, Tanglish and Hinglish, with both genders, fits its box at XL, and passes the validator. The owner has read the Tanglish, and the Hinglish has gone to the native reader.

BUILD:
- **Lines** for the 5 personalities across every moment: opening, counters by mood, accept, walk, call-back, "Last price?", lessons, verdicts.
- **Each line** has gender variants and stays inside its length at the longest fill.
- **The owner** reads the Tanglish. **The Hinglish** goes to the reader (Q2): about 2 hours of their time.

OUT OF SCOPE: Lines for the other moments (Phase 27).

EDGE CASES: CL-1, CL-2, CL-4, IN-2.

TESTS: CODE: the validator over every haggle line. USER: the haggle in each voice at XL on 316 dp.

READS: PRD F13, DR24, CR4, Q2; DESIGN §7; IDEA §5.2 (writing short); TRD §4.4; EDGE-CASES CL-1, CL-2, CL-4.

DONE WHEN:
1. CODE — the validator passes over every haggle line, in all three voices → the output.
2. USER — the haggle in each voice, at XL on 316 dp, with nothing clipped → screenshots; all 16 answers yes.
3. PRODUCT — F3 AC4: no personality is tied to a region, religion, caste or community, by the owner's read; the Tanglish read is done; the Hinglish has been sent → the owner confirms.

ASK FIRST IF: A line needs a word the banned list blocks; the Hinglish reader asks for changes to the game's words (Q2).

DEPENDS ON: Phases 9 and 8; Phase 2 (the reader).

PLAN MODE: No.

PROGRESS:
- **Found before starting** (2026-12-30): every moment already had its lines in three voices, but all five personalities shared one set, and nobody said anything as a deal closed or as they left. TRD §4.4 planned `lineSets` (a situation and its lines) on the customer type; it was never built.
- **Measured** (400,000 random haggles over every reputation, a throwaway): which moods each personality counters in. The tough bargainer is firm or annoyed and never pleased, the con artist is hopeful nine times in ten, and the rushed buyer never calls back. So counters come in three tones: **warm** (Pleased, Hopeful), **firm** (Firm) and **sore** (Annoyed, Hurt), with the most wordings where players hear the most.
- **The plan:**
  1. **The docs first:** TRD §4.4 (`lineSets` on the personality, since a regular shares their type's), DESIGN §7 (a short style guide for the voices, IDEA §5.2) and §2.7 (the parting words on the two result cards).
  2. **The lookup:** `content.PersonalityDef.lineSets`, and `haggle.Dialogue`, which picks a personality's line when it's shown. The rules, the save and the replays keep the general reason, so nothing saved changes. The pick comes from the visit and how often that moment has come up in the haggle, so a reopened haggle reads the same and a line isn't said twice in a row where there are two.
  3. **The guard:** the validator refuses a personality with no lines for a moment it can reach, or with lines for one it can't.
  4. **The lines:** opening, bohni, counters by tone, a price they won't move from, "Last price?", the call-back, a deal, leaving, letting the player go, the Lessons and the verdicts, each `.m` and `.f`, in three voices. The rows that say what the player's own offer did, and the Lessons about the player walking away or inspecting, stay shared: they're about the player.
  5. **On screen:** the parting words, first on the deal result and on the Lesson.
  6. **The reading sheets:** one for the owner (Tanglish), one for the Hinglish reader with Q2's two questions.
- **Items 1 to 3 done (2026-12-30), the lookup and its guard:** `haggle.Dialogue`; `lineSets` in `customers.json`, read by `ContentPackReader`; a new line family, `farewell`, in the validator. `Dialogue.problems` stops the build on a moment a personality can reach with no lines, or lines for one it can't. The rules, the save, the replays and the simulator's reports are as they were. `DialogueTest`, `DialogueLinesTest`, and two more in `CustomerRulesTest`.
- **Item 4 done (2026-12-30), the lines:** 122 new lines, each `.m` and `.f`, in three voices: 244 new rows in `strings.csv`, 787 in all.
  - **A max_len wasn't enough.** It counts characters, and in the speech line's typeface at XL on a 316 dp phone, 74 texts under their limit still ran to a fourth line, and six words were wider than the screen and broke in half ("sodhikkaadheen", "ga"). All were reworded. The screenshots then found one more that the measurement had passed: `DfLabel` wraps a line before it tightens the letters, so a line is up to 2% wider to the wrap than on screen. Measured that way, six lines needed new words, that one among them. `SpeechFitsTest` now measures every line a customer says, in every voice, in Rozha One itself, at ₹99,999: two lines at M, three at XL on 316 dp, and no word wider than a line.
- **Item 5 done (2026-12-30), on screen:** the customer's last words come first on the deal result and on the Lesson, and a long press reports them.
  - **Found on the emulator, and fixed:** at XL on 316 dp, a round whose reason takes two lines pushed the end of a three-line reply under the panel. The middle now starts just past who they are, once the reply needs the room (DESIGN §6). A new customer still starts at the top, and a first-time hint is read first. `ShortScreenTest` (2 new; both fail without it).
- **Item 6 done (2026-12-30), the reading sheets:** `shots/reading/Tanglish lines to read.xlsx` (172 lines) for the owner, and `Hinglish lines to read.xlsx` (185 lines, with Q2's two questions and the banned words) for the reader. Not in git, like everything in `shots/`.
- **DONE WHEN, with the evidence** (2026-12-30; an emulator only, never the owner's phone; captures in `shots/p26-*.png`, not in git):
  1. **PASS.** `./gradlew :tools:validateContent`: `Content: 787 lines, 0 errors, 0 warnings (release rules).` The whole `./gradlew check` passes too: 1,195 tests, 0 failures, with `DialogueTest`, `DialogueLinesTest`, `SpeechFitsTest` and the simulator's reports unchanged.
  2. **PASS.** On `Medium_Phone_API_36.1` at XL text on a 316 dp screen: 25 moments, five for each personality (an opening, counters, a last price or a call-back, a deal, a Lesson), in each voice: 75 captures (`p26-xl-<voice>-*`), all looked at, nothing a customer says cut or broken. Four more Tanglish moments after the last rewording. A haggle played by hand (`p26-xl-hand-*`): each reply comes into sight whole, and a swipe brings back who they are. A kill in the middle of it reopened with the same words. A fresh game, its hint up through the first offer: the reply is whole after "Got it" (`p26-xl-after-hints`). Seven at M text (`p26-m-*`). DESIGN §10's 16 answers are yes; the zoom test is `p26-zoom`. The hints were marked seen for the 75, since K38 is accepted.
  3. **Waits for the owner:** F3 AC4, and the Hinglish sent to the reader. The Tanglish was read on 2027-01-01 and failed: see the next line.
- **The owner's Tanglish read (2027-01-01): "that's not tanglish itself".** They were right: the lines were written Tamil in English letters ("Nyaayamaana vilai"), not the mix people speak. **Every Tanglish line is rewritten, this phase's and Phase 27's** (221 lines, 377 rows), on `tanglish-rewrite`; the rule is in DESIGN §7 and PRD F13. English and Hinglish are unchanged. `./gradlew check` passes: 1,211 tests, 0 failures. `SpeechFitsTest` and `HintsFitTest` sent 26 of the new lines back for fewer words. Eight captures at M text and four at XL on 316 dp (`shots/tang-*.png`, emulator only): nothing cut. **The owner, the same day: it "sounds right".** F3 AC4 is still to be confirmed in so many words.
- **The Hinglish, rewritten the same way (2027-01-01), on the owner's yes** (K47): 184 lines, this phase's and Phase 27's, on `hinglish-rewrite`. Lines already spoken Hinglish stay ("Meri chai thandi ho rahi hai"). Both reading sheets carry the new lines. `./gradlew check` passes: 1,211 tests, 0 failures. Nine captures on `LowEnd_A9`, six of them at XL text on 316 dp (`shots/h-*.png`, `shots/hxl-*.png`): no word broken. That screen is only about 561 dp tall, shorter than the 631 dp `HintsFitTest` uses: there the auction's hint runs under the panel until you scroll.
- **DONE WHEN 3: PASS, by the owner's word (2027-01-01).** Asked to play both voices on the phone, to say if any character seems tied to a region, religion, caste or community (F3 AC4), and to send the two Hinglish sheets to a Hindi speaker, the owner answered: "all 3 good to go". What the Hindi speaker says back is Phase 27's check 3, not this one.
- **Found, for Phase 27:** at XL on 316 dp a long Tanglish word in the patience hint breaks in half (K43).

## Phase 27 — Dialogue, part 2: everything else in three voices

STATUS: DONE (2027-01-01)

GOAL: Every line in the game exists in all three voices, and the Hinglish has had its native read (CR18, a release blocker).

BUILD: Lines for sellers, regulars, rivals and the auction; the kanakku and teasers; Today's special; welcome back; hints; every card a character speaks on. Menus stay in plain English (F13).

OUT OF SCOPE: Native-script menus (Q10: no).

EDGE CASES: CL-1, CL-2, CL-3.

TESTS: CODE: the validator over all content, plus a test that no release-build line ever falls back to English. USER: every screen with a character line, in each voice.

READS: PRD F13, CR18; DESIGN §7; EDGE-CASES CL-1, CL-2.

DONE WHEN:
1. CODE — the validator passes over all content, and the fallback test finds no English line standing in for a missing one → the output.
2. USER — every screen with a character line, in each voice, at XL → screenshots; all 16 answers yes.
3. PRODUCT — the Hinglish native read is done (CR18; F13 AC4) → the owner confirms, with no name in git.

ASK FIRST IF: The native read changes the game's words (Q2: kanakku, Periyappa).

DEPENDS ON: Phases 26, 20 and 20a.

PLAN MODE: No.

PROGRESS:
- **Started on the owner's go (2026-12-31)** with Phase 26 merged (PR #57) and its check 3 still open: the owner hasn't said yet that the Tanglish is read, that F3 AC4 holds, or that the Hinglish has gone out. Phase 26 stays IN PROGRESS until they do.
- **Found before starting:** the hints, the teasers, Today's specials, the reputation lines and the kanakku's Lessons already have three voices, each written in its own phase. What's missing: the rivals never speak; every regular shares one set of three greetings; Periyappa has two moments of his own and says nothing; and the welcome-back lot's line is English in every voice.
- **The plan:**
  1. **The rivals** (`rivals.json`, a new line family, `dealer`): Murugan and Selvi each have their own words for a bid, for stopping, for winning the lot and for losing it to the player. The last to act speaks, under the time bar, so nothing above it moves; the winner, or a loser, speaks on the result. **They never say anything about the lot, their budget or what they'll do next** (PRD F5: no bluffing; DR19: estimates come after the hammer).
  2. **The regulars:** their greetings join their personality's `lineSets`, two for a good buy and one each for the rest. The validator asks for them where a regular can reach them.
  3. **Periyappa and the welcome back:** the low-cash card's line and "It's all paid back." become his; the starter lot's line is voiced. The loan's terms stay plain English: they're the game's rules, not talk.
  4. **The older lines, read again** against Phase 26's style guide (one spelling for a word, "vikka" not "virkka"), and the hints reworded so no word breaks in half (K43).
  5. **The guards:** no voiced line on any screen or in any built table is English standing in for a missing one; no word of a voiced line is wider than its box at XL on 316 dp.
  6. **The proof and the reading sheets:** every screen with a character line, in each voice, at XL; then a sheet each for the owner and the Hinglish reader with the lines Phase 26's sheets didn't have.
- **Items 1 to 3 done (2026-12-31):** 18 lines for the two rivals, 11 greetings for the three regulars (a row for a man and a woman each), two for Periyappa, and the starter lot's in three voices.
  - Which rival speaks, and which line, comes from the auction as it stands (`auction.RivalWords`), so the save holds nothing new. One who stops says so once, not at each of the player's later bids.
  - All 11 greetings come up in ordinary play: 400 seeded games reached every one.
  - **A bug the new walk over every screen found:** the kanakku's line about a fake found out couldn't be reported with a long press (F19 AC4). It can now.
  - Seen on the emulator, in Tanglish at M text: a live auction with both rivals bidding and Murugan stopping, both results, the low-cash card, the loan's last repayment, the welcome-back card and a regular's greeting.
- **Items 4 and 5 done (2026-12-31):** the older lines read again, and the guards.
  - One spelling for a word across every family ("vikka", "kammiyaa", "vaanginavar", "medhuva"), and four hints reworded. K43 is resolved.
  - `EveryVoiceHasEveryLineTest`: no voiced line is missing from a voice, in the content or in the tables the game ships.
  - `VoicedWordsFitTest`: the real screens in the real typefaces, at XL on 316 dp; no voiced word is wider than its place. With K43's old word put back it fails, 160 dp in 150.
  - **Found by the captures:** at XL on 316 dp the Tanglish hints ran to nine or ten lines, so their last words, "game money" among them, were under the haggle's panel until a scroll. Four Tanglish hints and two Hinglish ones are shorter now, and `HintsFitTest` lays out the real screens and holds every hint to the room above the panel; an old wording put back fails it.
- **Item 6 done (2026-12-31), the proof and the sheets.** `shots/reading/Tanglish lines to read, part 2.xlsx` (68 lines) and `Hinglish lines to read, part 2.xlsx` (70 lines, with two questions for the reader) hold every voiced line that Phase 26's two sheets didn't. Those two are unchanged.
- **DONE WHEN, on the emulator only:**
  1. **PASS.** `./gradlew :tools:validateContent`: `Content: 828 lines, 0 errors, 0 warnings (release rules).` `EveryVoiceHasEveryLineTest` finds no voiced line, in the content or in the three built tables, that is English standing in for a missing one, and `EveryVoiceTest` finds none drawn on any screen. The whole `./gradlew check` passes: 1,209 tests, 0 failures, the simulator's reports unchanged.
  2. **PASS.** 95 captures at XL text on a 316 dp phone, Android 16: 26 screens and cards in each of the three voices, five moments of a live auction in each, the voice picker, whose list shows all three samples, and Settings (`shots/p27xl-<voice>-<screen>.png`, `p27xl-bid-<voice>-<n>.png`, `p27xl-picker.png`, `p27xl-settings.png`). All 16 of DESIGN §10's answers are yes: two captures zoomed 4× are sharp (16), and nothing is clipped or overlapping (12): a middle longer than the screen scrolls, as before. Phase 26's 75 captures cover the rest of the haggle.
     - **Changed after the first captures:** six hints, shortened, and captured again.
     - **Seen, and left:** on a short screen the rivals' faces sit under what they say, so they move by one line when a two-line bid follows a one-line one. The price, the clock and the bid buttons don't move.
  3. **PASS, on the owner's word (2027-01-01):** "hinglish is okay with real speaking hinglish". Asked whether a Hindi speaker had read it, and again in Phase 30a's plan, which says what that answer was taken to mean, the owner approved. No line changes. CR18's blocker is lifted.
- **2027-01-01:** the Tanglish here was rewritten with Phase 26's, after the owner's read (Phase 26's PROGRESS).

## Phase 28 — Spike: the oldest Android

STATUS: DONE (2026-12-31)

GOAL: Know whether the game installs and plays on Android 7.0 (API 24), the oldest version F20 promises (LLD U17).

BUILD (owner's yes to the download first):
- An API 24 emulator image.
- Install the current debug build and play the core loop.
- Record any crash, and give its fix a phase.
- Write the answer into LLD §10, and TRD TD-23.

OUT OF SCOPE: Fixes larger than the spike, which go into Phase 29 or a new phase.

EDGE CASES: SV-2 (APIs from Android 8 and later).

TESTS: None kept.

READS: PRD F20 AC6; TRD TD-23; LLD §10 U17; EDGE-CASES SV-2.

DONE WHEN:
1. LLD §10's U17 row carries a dated answer with its evidence: screenshots of the core loop on API 24, and every crash's stack trace with the phase that fixes it.

ASK FIRST IF: The image download isn't approved yet (Phase 2).

DEPENDS ON: Phase 12; Phase 2 (the download).

PLAN MODE: No.

PROGRESS:
- **Started on the owner's go (2026-12-31)**, with Phase 27 merged (PR #58). The check 3 of Phases 26 and 27, the reads, is still open.
- **The download:** `system-images;android-24;default;x86_64`, revision 8, 400 MB, from Google through `sdkmanager`, with the owner's yes. The plain image: no Google apps, so nothing on it can hide a missing piece.
- **The plan:** a new virtual device, `Android7_API24`, small and low on memory (720 × 1280 at 320 dpi, 1 GB), as an old phone is. Then, on it: install the debug build and play the core loop by hand from a first launch; the release build too, since R8 can break what debug doesn't (BR); then the parts that lean on Android itself: the save across a kill, the crash note, sharing's hand-off, the report's email, Settings' links, sound, vibration and the back button. Every crash gets its stack trace and a phase.
- **Done (2026-12-31): the game installs and plays on Android 7.0, and nothing crashed.** The debug build through a whole day; the release build through a first deal and a kill, as a 64-bit and a 32-bit app. No code changed.
- **Two small findings, neither a crash:** K44, the split-screen card can stay faint; K45, the privacy and terms pages don't open in a browser that uses Android 7.0's own certificate list.
- **The image can't show:** vibration (no vibrator), a report in a real email app (it has none), an ARM phone, or true speed (it runs on this PC's processor).
- **DONE WHEN:**
  1. **PASS.** LLD §10's U17 row has the dated answer. Screenshots of the core loop: `shots/p28-01-first.png` to `p28-29-sale.png`, and the release build's `p28-r1.png` to `p28-r5-32bit.png`. No crash but the one the dev menu makes on purpose, so there's no trace to give a phase.

---

## Phase 29 — Tuning

STATUS: DONE (2026-12-31)

*Split in two by the owner (2026-12-31): the numbers here, the cheap phone in Phase 29a. This half needs neither the borrowed phone nor Phase 27's reads, because a changed line moves no number.*

GOAL: Stall to shop takes 30–45 minutes in the simulator, with no dead end and no winning habit, and Check 3's prediction is written down before any tester plays.

BUILD:
- **Q9's numbers:** starting cash, prices, patience, the broke threshold, the loan's size and share, display slots. *The shop's target had its first pass on 2026-12-23 (K31); time a person's play against `sim.PlayTime`'s guesses.*
- **Tune with the simulator,** and record each number in TRD's tuning table.
- **Commit the simulator's dated report** before the closed test (MS-5).

OUT OF SCOPE: New features; content beyond v1; speed, memory and battery (Phase 29a).

EDGE CASES: MS-5, HE-2, HE-3.

TESTS: CODE: the simulator's pacing, dead-end and tournament reports.

READS: PRD §12.2 (Check 3), F7 AC5, F11 AC4, Q9; TRD's tuning table; EDGE-CASES MS-5, HE-2, HE-3.

DONE WHEN:
1. CODE — the simulator predicts a median of 30–45 minutes from stall to shop, finds no dead end, and every bot loses somewhere; the tuning table is filled → the committed report, and the TRD change.
2. PRODUCT — Check 3's prediction is committed before the closed test (MS-5); F7 AC5's prediction is written down → the commit.

ASK FIRST IF: The pacing target can't be reached without changing a DR.

DEPENDS ON: Phases 20, 20a, 23, 23a and 28.

PLAN MODE: No.

PROGRESS:
- **Started 2026-12-31,** on `phase-29-tuning`, cut from `main` at `5380043`.
- **The plan:**
  1. A throwaway sweep, outside the repo, plays the simulator's own code with one number changed at a time: the pace, the lots' prices, the floor and the bots. Then the few changes worth making together.
  2. A number moves only if a target needs it or the evidence is clear. Otherwise it keeps its value and gets its evidence.
  3. Fill TRD's tuning table: every row with a value, a date and what it was judged by.
  4. The simulator's reports say what they predict and when they were made (MS-5); PRD §12.2 names the prediction.
  5. Prove both checks.
- **Items 1 and 2, the trials (2026-12-31):** about 60, one number changed at a time, each playing the simulator's own code; the program stays outside the repo. TRD's tuning table has the results.
  - **One number moved: the starting cash, ₹2,500 → ₹3,000.** The shop comes after about 37 minutes, not 42. Over four separate sets of 900 games: 41–42, against 36–37.
  - **Why:** 42 sat near the top of 30–45, and people make mistakes the three simulated players don't. Check 3 also asks for ±25% of the prediction: from 42 that's 32–53, which would fail testers at 30 or 31 minutes although F7 allows it; from 37 it's 28–46.
  - **The strongest levers stay:** the rarity weights (28 to 44 minutes), bohni (32 to 42), the items' prices (32 to 40). Each changes how the game feels as much as how long it takes, and nothing asked for that.
  - **The rushed buyer keeps 1 patience:** at 2, careless play can't lose any more (DR11a).
  - **K26 is finished:** richer rivals don't make big lots dear enough to be worth the minutes they cost.
- **Item 3:** every row of the tuning table has a value, a date and what it was judged by. The last row, "starting cash · prices · patience · rounding", was one empty line; it's five rows now.
- **Item 4, the prediction:** it was only printed, never saved. `sim.Pace`, moved out of `MarketDays`, writes `sim/reports/pace.csv`; PRD §12.2 names it, and `F7Ac5PaceTest` (3) fails if the game moves away from it.
- **Changed with the cash:** both golden replays are recorded again. Day 1's moves and customers are as they were; a richer player meets others after it, so days 2 and 3 were played afresh. Four tests had the cash typed in and read it from the content now.
- **Not done here: timing a person** (BUILD, the first item). It needs a person, so it's K46: the owner plays to the shop, and Share my stats says how long it took.
- **DONE WHEN 1: PASS.** `./gradlew --offline --parallel --continue check :android:assembleDebug` → `BUILD SUCCESSFUL in 48s`, 1,211 tests, 0 failures. `./gradlew sim:run` → "DR11 holds: every bot loses to at least one personality, and none is best against all.", "DR11a holds", "HE-2 holds", 0 lots unsold, "F11 AC4 holds: no dead end in 12800 market days by 32 players. Broke 906 times", "F7 AC5 holds: the shop after about 37 minutes of play, against 30 to 45 … (900 of 900 games got there)". The reports and the TRD change are in `0a81651`.
- **DONE WHEN 2: PASS.** Check 3's prediction and F7 AC5's are the same number, 37 minutes: `sim/reports/pace.csv` and PRD §12.2, in `0a81651` (2026-12-31). No tester has played. With 38 written in the report instead, `ms5_theCommittedPredictionIsTodays` failed; put back, it passed.
- **On the emulator** (`Medium_Phone_API_36.1`, debug): a new game shows ₹3,000, at M and at XL on 316 dp (`shots/p29-haggle.png`, `p29-xl-haggle.png`); the lamp for ₹725 leaves ₹2,275 (`p29-deal.png`); the replays' 49 hashes on the device are the files' own. Not tried on a phone.

---

## Phase 29a — The cheap phone

STATUS: DONE (2027-01-01)

*Split from Phase 29 by the owner (2026-12-31).*

*Changed by the owner (2027-01-01): `LowEnd_A9`, the 2 GB emulator, and the owner's own phone stand in for the borrowed phone, here and in check 1. What they can't show, a slow chip, is asked of the closed test's players (Phase 31).*

GOAL: The game meets its speed targets on a 2–3 GB phone.

BUILD:
- **Measure on LowEnd_A9 and the borrowed phone:** cold start p95, frame time p95 in the haggle, the auction and the Reveal, memory, and 10 minutes of battery (DV-4, DV-5). Memory includes the item drawings (`ItemTextures`: about 4 MB at density 2 for 40 kinds at two sizes), whose drawing time on `LowEnd_A9` Phase 15 didn't measure (*doc check 6*).
- **Fix** whatever misses.

OUT OF SCOPE: New features; content beyond v1; the economy's numbers (Phase 29).

EDGE CASES: DV-4, DV-5.

TESTS: USER: speed and battery on both phones.

READS: PRD F20 AC3; TRD §0.4; LLD §6; EDGE-CASES DV-4, DV-5.

DONE WHEN:
1. USER — on LowEnd_A9 and the borrowed phone: cold start p95 ≤ 4 s; frame time p95 ≤ 33 ms in the haggle, the auction and the Reveal → `am start -W` times and the dev overlay's screenshots.
2. PRODUCT — F20 AC3 → the measurements.

ASK FIRST IF: The phone misses its targets after fixes.

DEPENDS ON: Phase 29; Phase 2 (the borrowed phone).

PLAN MODE: No.

PROGRESS:
- **Begun on 2027-01-01,** when the owner asked for a 2–3 GB emulator in place of the borrowed phone, and a run on their own phone. `LowEnd_A9` already is one: Android 9, 2 GB. Check 1 still names the borrowed phone: **only the owner can change it.**
- **Measured on the owner's phone** (vivo V2307, Android 15, 7.6 GB, 60 Hz; the debug build, which is slower than a release): nine cold starts of 1.49–1.67 s (`am start -W`; a tenth gave no figure); the haggle with its slider moving, 689 frames, p95 17.1 ms, slowest 66.9 ms; 123 MB in all, 72 MB of it graphics; no CPU time at all in 15 s at rest (DV-5). The auction and the Reveal weren't run there: that would have replaced the owner's game.
- **Measured on `LowEnd_A9`** (the signed release): 12 cold starts of 1.11–1.94 s. The time between shown frames (`dumpsys SurfaceFlinger --latency`, so the whole frame, unlike the dev menu's figure, K18), with the PC's graphics chip and the app compiled: p95 33.3 ms in the haggle (429 frames), the auction (797) and the Reveal (341). That is two refreshes at 60 Hz: right on the 33 ms target, with no room. With no graphics chip at all (`-no-window` alone draws in software) two runs gave p95s of 33.3 and then 34–50 ms.
- **What it can't show:** the emulator has a cheap phone's memory but this PC's processor and graphics, and the PC had 1–2 GB free. So 2 GB of memory is enough, with no crash; how a slow chip copes is still unknown.
- **The owner, 2027-01-01:** "accept the emulator plus my phone for phase 29a". The rest was measured the same day on the owner's phone, in a temporary copy of the debug build under its own name (`.perf`, built outside the project, since removed), so neither of the owner's games was touched.
- **Frames on the owner's phone:** the auction, 385 frames, p95 17.1 ms, 3 over 33.4 ms, the slowest 166 ms; the Reveal, 792 frames, p95 16.9 ms, the slowest 50 ms; the sack opened from the won lot's card, 476 frames, p95 17.1 ms.
- **Ten minutes of battery there** (DV-5): three rounds of a haggle, its slider moved every few seconds, and an auction; 10 min 14 s in front. Android's estimate: the game's CPU 3.1 mAh, the screen 32.5 mAh, about 0.7% of the battery; 113 s of CPU time, 18% of one core. The estimate has no line for the graphics chip. The phone was on USB, counted as unplugged by `cmd battery unplug`.
- **Saving there** (LLD U6): 200 commits of a 2.9 KB save: p50 1.1 ms, p95 3.5 ms, max 9.1 ms.
- **Drawing times there** (doc check 6's question, on this phone and not on `LowEnd_A9`): an item 5–91 ms at 110 px. The full sack takes 73–82 ms after an auction, and 0.8–1.1 s when the game is opened straight onto the Reveal, which waits for it (`Motion.REVEAL_ART_WAIT`). The peek's last picture is in 0.7–0.8 s after the tap (K29).
- **DONE WHEN 1: PASS, as the owner changed it.** Cold starts are far inside 4 s on both. Frames: p95 17 ms on the phone; 33.3 ms on `LowEnd_A9`, which is 30 frames a second exactly, TRD §0.4's floor, and 0.3 ms over the 33 as written. That run shared a busy PC; Phase 16's auction scene gave 19–22 ms on the same emulator. The times come from `dumpsys SurfaceFlinger --latency`, not the dev menu, whose figure is the CPU's only (K18).
- **DONE WHEN 2: PASS on the same terms:** no visible stutter was measured in the haggle, the auction or the Reveal. Evidence: these figures, and `shots/p29a-auction-sort.png`, `shots/p29a-haggle-stall-peek.png`. **Nothing had to be fixed,** and no code changed. New: K48.

---

# M3 — Ready for strangers

## Phase 30 — Safe releases, the app icon and the privacy text

STATUS: DONE (2027-01-01)

*Split in two by the owner (2027-01-01), with its plan: this half needs nobody's read, so it starts now. The listing, the full sweep, Play's forms and the upload are Phase 30a, after the Hinglish read (CR18). No check is dropped: this phase keeps checks 1–3, and 30a has the old 4–8.*

GOAL: An update can't lose a player's saved game, the app has its own icon, and the privacy policy that names crash notes is written and read by the owner.

BUILD:
- **Release rules:**
  - the build refuses a versionCode, `formatVersion` or `contentVersion` lower than the last release tag's (OP-1)
  - a save fixture that shipped never changes (TRD §6.3)
  - the `ids-ever-shipped.txt` baseline, which `bundleRelease` keeps up to date (BR-4)
  - tags: `v<versionName>-<versionCode>`; none is made in this phase
  - the format's fixture, `saves/v1.json`, written by a real release build
- **The two-release save test:** release N saves a day; release N+1, one unrelated change later, must load it (SV-1).
- **The app icon,** drawn as shapes in code. It clears the `MissingApplicationIcon` warning. With it, the launch screen's background becomes `surface`.
- **The privacy policy's v2,** which names crash notes: written from PRD §8.5 and nothing else, and read by the owner. Published in 30a. The waitlist page's sample lines, rewritten to F13's rule, go live with it.

OUT OF SCOPE: Uploading, publishing or tagging anything; the store listing; the closed-test build's version number (Phase 30a).

EDGE CASES: SV-1, BR-4, OP-1, ST-4.

TESTS: CODE: the version guard; `ids-ever-shipped`; the icon's colours. INTEGRATION: the two-release save test; the release APK's permissions. USER: the icon and the launch screen on Android 7, 9 and 16.

READS: TRD §1.3 (Ship), §6; PRD CR11, CR13–CR16, F13, F19, §8.5; DESIGN §2.3, §8; EDGE-CASES SV-1, BR-4, OP-1.

DONE WHEN:
1. CODE — `./gradlew check :android:bundleRelease` passes, and lowering `formatVersion` makes the build fail → both outputs.
2. INTEGRATION — release N saves a day; release N+1 loads it on the same emulator → screenshots before and after.
3. INTEGRATION — `aapt2 dump permissions` on the release APK lists `VIBRATE` and AndroidX's own permission, nothing else → the output.
4. USER — *new with the split:* the icon and the launch screen show correctly on Android 7, 9 and 16, and the owner is happy with the picture → screenshots, and the owner's word.
5. PRODUCT — *new with the split:* every sentence of the policy's v2 comes from a row of PRD §8.5, and the owner has read it → the trace in PROGRESS, and the owner's word.

ASK FIRST IF: A check from an earlier phase fails on the release build; the data table and what the build does disagree.

DEPENDS ON: Phases 25, 29 and 29a; Phase 7.

PLAN MODE: Yes: the save format and the signing key.

PROGRESS:
- **The plan, approved by the owner (2027-01-01).** In order: the release guard; the permanent names; the icon; the two-release test; the policy's text and the waitlist page's lines; the docs. Nothing is uploaded, published or tagged. Two extras came with it: the launch screen's dark blue background, and the waitlist page's sample lines.
- **Item 1, the release guard** (OP-1; `tools.release`): `:android:checkRelease` compares this build with the release tag that has the highest versionCode, in `check` and before every release build. It stops a lower versionCode, save format or content version, and a shipped save fixture that changed or went. `:android:checkReleaseBundle`, before `bundleRelease`, also wants a versionCode no other release has used. A tag that looks like a version but isn't `v<versionName>-<versionCode>` stops the build too: passed over, it would leave the build compared with an older release. With no tag yet, it says so and passes.
- **Item 2, the permanent names** (BR-4; `content.ShippedIds`): `content/ids-ever-shipped.txt` holds 123 IDs, every one a save from this build could name: 40 items, 26 clues, 5 customer types, 3 regulars, 2 rivals, 11 teasers and 36 of the code's own lines. `:tools:recordShippedIds` runs before `bundleRelease`, only ever adds, and stops until the file is committed.
  - **An entry is a kind and an ID** ("item wall_clock"): five of Today's specials share an item's ID, so Phase 8's bare IDs would have hidden a removed item.
  - **Narrower than the plan said:** specials aren't listed, because no save names one; nor are categories and personalities. Dialogue isn't either: an offer saves its moment (`reason_opening`), not the words, so lines can still be added, changed or dropped.
  - A test reads every save fixture and fails on any word it can't place, so a new kind of ID in the save can't be forgotten.
- **Shown on the real build,** in a throwaway clone with its own tags: each stop, and each let through once put right. `formatVersion` 1 after a release with 2 stopped `bundleRelease`: "formatVersion is 1, below v0.2.0-3's 2 … Fix forward: never ship a lower number (OP-1)."
- **Item 3, the icon and the launch screen** (PRD F20; `docs/design/app_icon.py`): a paper price tag with a dark ₹ under the stall's striped awning, on the dark blue. The script draws it once, from `palette.json` and our own Roboto's ₹, and writes Android's files and the 512 px store icon; they're committed, so a build needs no Python. `IconColoursTest` fails on a colour the palette doesn't have. The launch window is the same dark blue (`Theme.BazaarBoss`), where it was Android's grey.
  - **Seen on the release build, emulators only:** Android 7.0, 9 and 16, the icon and the launch on each, and the circle, the square and the themed shape on 16 (`shots/p30-icon-android*.png`, `shots/p30-launch-android*.png`).
  - Lint says "No issues found": K1 is resolved.
- **Item 4, the two-release test** (SV-1), in the throwaway clone with real signed release builds: N (versionCode 2) and N+1 (versionCode 3, one line of text changed), on a 2 GB Android 9 emulator of my own.
  - **Played on N:** all of day 1 (five customers, a Lesson, a fake bought on purpose), then day 2's auction, its bag and three customers, stopping in the middle of a haggle. Then N+1 was installed over it: the same haggle, day 2, ₹480, reputation 55, six items in the godown (`shots/p30-update-1-before.png`, `-2-after.png`; `-3-settings.png` shows 0.1.1 (3)).
  - **The save is byte-identical** (SHA-256 `42935542…88bf`) on N, after the update, and with N+1 open before its first move. The next move was written by versionCode 3.
  - **That save is now `saves/v1.json`,** checked value by value, and loaded and played on by "release 3" in `SaveCodecTest`. The save it replaces had been edited by hand, and three other tests change one thing in it, so it moved to `states/result-showing.json`, outside the folder the guard freezes.
  - **The guard, on the real command:** in the clone, with `formatVersion` lowered, `check :android:bundleRelease` stops: "ReleaseGuard: formatVersion is 0, below v0.1.0-2's 1 … Fix forward: never ship a lower number (OP-1)." On this branch the same command passes.
- **Item 5, the policy's v2 and the waitlist page's lines.** `site/bazaar-boss/privacy/v2/index.html` is a draft: it says "Draft, not in effect yet" where 30a puts the date, and `privacy/` is still v1. Nothing is published (`shots/p30-policy-v2.png`).
  - **Each part, and the row of PRD §8.5 it comes from:**

    | The policy's part | §8.5 |
    |---|---|
    | The short summary | "SDKs in the app": v1's 28 libraries send nothing. CR15 |
    | What the game keeps | Game progress; Settings; Launch markers; Crash notes |
    | Crash notes | Crash notes |
    | How to delete it | "How long" of those rows and of the deal card's. What stays after Start over: TRD §4.7's row |
    | Android's backup | Game progress and Settings, "Who else receives it" |
    | When you share | Deal card image; Share my stats text |
    | When you email us | Report or support email |
    | Crash reports from Google | Crash and freeze reports |
    | Testers | Closed testers' email addresses |
    | The waitlist on our website | Email address; Preferred voice; the 18-or-older tick; Visitors' IP address |
    | Your requests | Requests log, and the 7 days of the Email address row |
    | Children; Changes; Contact; who the developer is | CR15 and CR12: not data |
  - **New in v2 beyond crash notes:** what a report holds, Start over, the picture waiting to be shared, and the log of requests, which v1 left out.
  - **The table was made exact first** (change log, 2027-01-01): a backup already made outlives Start over and an uninstall, one launch marker goes with Start over, and so does the picture waiting to be shared. The game itself is unchanged.
  - **The waitlist page:** its Tanglish and Hinglish lines are the spoken mix, in the game's own spellings, and all three voices say "boss", not "sir" (`shots/p30-waitlist-lines.png`, 15 moments at 360 px).
- **Item 6, the docs:** LLD §8's release steps in the order the guard needs, TRD §4.11 and §6, EDGE-CASES SV-1, BR-4 and OP-1, DESIGN §8, APP-FLOW's launch row, and CLAUDE.md's commands.
- **DONE WHEN 1 — PASS.** `./gradlew --offline --parallel check :android:bundleRelease`: `BUILD SUCCESSFUL in 51s`, 1,234 tests, 0 failures, the simulator's reports unchanged. With `formatVersion` lowered, in the clone: `:android:checkRelease FAILED`, `BUILD FAILED` (item 4).
- **DONE WHEN 2 — PASS.** Item 4: the same day on the same emulator, and the same checksum.
- **DONE WHEN 3 — PASS.** `aapt2 dump permissions` on the release APK: `android.permission.VIBRATE` and AndroidX's own `…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, nothing else.
- **DONE WHEN 4 — PASS.** The screenshots are item 3's: right on Android 7.0, 9 and 16, emulators only. The owner is happy with the picture (2027-01-01).
- **DONE WHEN 5 — PASS.** The trace is item 5's. The owner has read the draft and is happy with it (2027-01-01).

## Phase 30a — The store listing and the closed-track release

STATUS: IN PROGRESS (2027-01-01)

*Split from Phase 30 by the owner (2027-01-01). Its checks 1–5 were Phase 30's 4–8, so an older mention of "Phase 30's DONE WHEN 8" means check 5 here.*

GOAL: A release build that passes every v1 acceptance criterion, with a listing that tells the truth, has gone to Play's closed track for review.

BUILD:
- **The closed-test build:** versionCode 2 or more, because Play already holds 1, Phase 7's upload; the G1 build is 1 too (Phase 11; written down by doc check 3). Its tag is the first one Phase 30's guard compares with.
- **The store listing:**
  - the title (≤ 30 characters), the short and full descriptions (CR7: no "no ads", "earn", "win cash", "approved", "registered" or "#1")
  - screenshots from the release build, taken with `adb`; the feature graphic; the 512 px icon from Phase 30
- **Keep each upload's `android/build/outputs/mapping/release/mapping.txt`** with its version number (*added by Phase 25, 2026-12-30*): a crash note a player sends from a release build has R8's short names, and only that build's file turns them back.
- **The release checklist** (IDEA H4-17): the merged manifest's permissions, Data safety and PRD §8.5 agree; the privacy policy is current. *Added by Phase 25's plan (the owner, 2026-12-30):* publish the policy that names crash notes, `/privacy/v2/`, **before the next upload to Play**, with that day's date. The waitlist page's new lines and K4's colours go live at the same publish.
- The closed-track release is submitted.

OUT OF SCOPE: Paid promotion; extra countries (CR10); a review prompt (later).

EDGE CASES: ST-2, ST-4, ST-5.

TESTS: USER: every screen and state on the **release** build.

READS: TRD §1.3 (Ship), §6, §10 (shipping safely); PRD CR7, CR9, CR13–CR18, F20; RESEARCH §3; DESIGN §8 (store assets), §10; IDEA H4-17; EDGE-CASES ST-2, ST-4, ST-5.

DONE WHEN:
1. USER — every v1 screen and state, on the release build, at M and XL, in both navigation modes → `shots/p30-*`; all 16 answers yes.
2. PRODUCT — every v1 criterion, F1–F20, re-checked on the release build → a table in PROGRESS.
3. PRODUCT — the listing's draft and the release checklist → screenshots of both.
4. PRODUCT — the closed-track release is submitted → a screenshot of Play Console's status.
5. PRODUCT — *Moved here from Phase 7 by the owner (2026-12-10):* Play Console shows the privacy URL, Data safety "No data collected or shared", the ad ID set to "No", the content rating (with the questionnaire answered again now the auction exists, Q16) and target audience 18+, a screenshot of each. A build installed from Play on the owner's phone, and its Settings → Privacy policy opening the live page there, screenshots from the phone.
6. CODE — Phase 30's checks 1 and 3 again, on the exact build that is uploaded → both outputs.

ASK FIRST IF: The rating questionnaire, Data safety or target audience don't fit (Q16); Play rejects anything; a check from earlier phases fails on the release build.

DEPENDS ON: Phase 30; Phase 27 (the Hinglish read, CR18); Phase 7.

PLAN MODE: Yes: the data forms and the signing key.

PROGRESS:
- **Started 2027-01-01** on branch `phase-30a-store-release`, cut from Phase 30's last commit (`6d56d37`), because its pull request (#66) was still open on GitHub.
- **The plan, approved by the owner (2027-01-01), with every recommendation:**
  - **Part A, now:** item 0, the docs; item 1, versionCode 2 and versionName 0.1.0; item 2, every v1 screen and state on the release build, at M and XL, in both navigation modes (DONE WHEN 1); item 3, a row for each of the 108 criteria (DONE WHEN 2); item 4, the listing's text and pictures; item 5, the release checklist (DONE WHEN 3). Then push and stop.
  - **Part B, release day, after the merge:** publish policy v2 and the waitlist page with that day's date; build the bundle from `main` (DONE WHEN 6); the update from versionCode 1's format; the tag `v0.1.0-2`; the bundle and its `mapping.txt` in `releases/0.1.0-2/`, out of git.
  - **Part C, the owner, in Play Console:** internal testing first, and the install from Play on the owner's phone; the forms again; the listing; the closed track, India only (DONE WHEN 4, 5).
  - **Decided:** the version is 0.1.0, and 1.0.0 is kept for the public launch. The rating's gambling question is answered No again, with the auction built, after reading Play's wording (PRD Q16). The G1 build leaves the owner's phone before the install from Play, because Play signs with Google's key.
  - **A fault found here:** a small visual or wording one is fixed on this branch, with a test. Anything in the rules, prices, saves or player data stops the phase and is asked.
- **Read for the plan (Google's help pages, 2027-01-01):** a game needs at least three 9:16 screenshots of 1080 × 1920 or more to be recommended in formats that use screenshots; the feature graphic is 1024 × 500 with no alpha; a new personal account needs 12 testers opted in for 14 days in a row.
- **Item 0, the docs, and item 1, the version:** done. Settings says 0.1.0 (2), and so does the APK.
- **Item 2, every screen and state on the release build, done (2027-01-01):** 84 states, each at M and at XL on a 316 dp screen, with the 3-button bar and with gestures (`shots/p30a-<state>-m3`, `-mg`, `-x3`, `-xg`), on the Android 16 emulator. Every capture was looked at.
  - **How a save got in:** a debuggable build with the same name, version and key put the save in place, then the real release build was installed over it. Cards that need the phone changed were made for real: a full disk, no email app, no browser, no Play, a small window.
  - **Not captured:** "Couldn't delete everything" (Start over), which a healthy phone can't show. Its tests and Phase 25's captures stand.
  - **Found and fixed here, K49:** at XL text, taking an item off display made the stall's page jump, so a second tap in the same place opened a customer's haggle. `ShortScreenTest` failed before the fix. The display, Reveal and Inspect screens, and everything captured after them, are from the build with the fix; the rest are from the build before it, which differs only in the stall's scroll position.
  - **New, K50:** with the phone full, at XL text, the banner leaves the customer's words a scroll away.
  - **DESIGN §10's 16 answers: all yes.**
    - 1, 2, 10, 11 (spacing, text sizes, corners, shadows): every screen uses the shared scales and components.
    - 3 (one marigold): yes. A card that opens over a haggle leaves the haggle's Offer dimmed under the scrim, as accepted in Phases 12 and 13.
    - 4 to 9 (alignment, mood words, prices, Rozha One, the bars, tap targets): yes, with both kinds of navigation.
    - 12 (XL on a 316 dp screen): nothing is cut; what doesn't fit scrolls.
    - 13, 14 (words, banned patterns): yes. `StringsTest` and the validator hold the words.
    - 15 (still this game with the name covered): yes, by the awning, the counter or the price tag.
    - 16 (sharp text): yes, at 4× on the smallest and the largest text (`shots/p30a-zoom.png`).
  - No crash and no "not responding" in Android's own log after all of it.
- **Item 3, every v1 criterion, re-checked, done (2027-01-01):** 108 rows. 104 hold. **Three wait** for Play or for real players: F7 AC5, F20 AC2 and F20 AC4. One holds as far as it can be tested here: F15 AC5, without a real Google account. The times in F1 AC3 and AC4 are a script's, not a person's. "Seen" is the release build on the emulator; "test" ran in this phase's `check`; "earlier" was proved in the phase it names.

  | Criterion | How | Evidence |
  |---|---|---|
  | F1 AC1 | seen, test | Three voices, each with a sample, and mute; nothing else asked (`p30a-picker-*`); `LaunchRouterTest` |
  | F1 AC2 | seen, test | A voice, then the first seller with the one-line hint, then the stall after the first deal (`p30a-play-1` to `-6`); `LaunchTest` |
  | F1 AC3 | seen | 18 seconds from the start of the app to the first offer (`p30a-play-3`). A script tapped, with 5 s left to read the voices and 7 s for the seller, so a person's own time is still to be seen (K46) |
  | F1 AC4 | seen | The deal card with its verdict after 31 seconds, by the same script; no ad, sign-in or permission asked (`p30a-play-5`) |
  | F1 AC5 | seen, test | The next launch opened on the game, not the picker (`p30a-play-7`); `LaunchRouterTest`, `StartOverTest` |
  | F2 AC1 | seen, test | A counter, and a line for the mood, after each offer (`p30a-play-3`); `Dr10EveryRoundExplainsItselfTest` |
  | F2 AC2 | seen, test | Face, mood word, patience, item, condition, market price, the price asked, the offers so far (`p30a-haggle-*`, `p30a-haggle-selling-*`); the last two rounds at XL: `OfferHistoryTest`; no walk-away price: `Dr07HiddenUntilTheDealTest` |
  | F2 AC3 | test | `Dr02CashNeverBelowZeroTest` (the slider and the chips stop at the cash), `OfferLabelTest` |
  | F2 AC4 | test | `Dr12PatienceCountsRoundsTest`, `Dr08NoDealPastTheLineTest` |
  | F2 AC5 | seen, test | Profit or loss, reputation with its reason, the verdict, against the market, who's next (`p30a-deal-*`, `p30a-deal-tall-*`); `CardsTest` |
  | F2 AC6 | seen, test | A firm price, and the chip greyed (`p30a-play-4`); `Dr13LastPriceOnceTest` |
  | F2 AC7 | test | `Dr14OneCallBackTest`; seen on the emulator in Phase 10 |
  | F2 AC8 | seen, test | `p30a-lesson-*`, `p30a-no-deal-hint-*`; `PersonalitiesTest`, `Dr08NoDealPastTheLineTest` |
  | F2 AC9 | test | `PersonalitiesTest`, `HaggleLabTest`. The lab is in the debug build only |
  | F2 AC10 | seen, test | −25% and −10% each sent an offer with one tap (`p30a-play-3`, `p30a-play-kill-1`); `QuickButtonsTest` |
  | F2 AC11 | seen, test | "Shrewd trader, selling to you" (`p30a-haggle-*`); `HaggleWordsTest` |
  | F2 AC12 | test | `Dr11aCarelessPlayCanLoseTest` (the simulator) |
  | F2 AC13 | seen, test | `p30a-hint-*`, `p30a-goal-hint-*`; `FirstTimeHintsTest` |
  | F3 AC1 | test | `Dr11NoHabitWinsTest` (the simulator, 7 bots) |
  | F3 AC2 | seen, test | A regular greets by the last deal (`p30a-haggle-regular-*`); `F03RegularsRememberTest` |
  | F3 AC3 | test | `PersonalitiesTest` (five types, women and men), `CustomerChainTest` |
  | F3 AC4 | test, owner | The validator's words (`PlaceholderAndWordRulesTest`), and the owner's own read (2027-01-01) |
  | F4 AC1 | seen, test | `p30a-inspect-*`, `p30a-inspect-own-*`; `InspectFlowTest` |
  | F4 AC2 | test | `Dr21CluesNeverLieTest` |
  | F4 AC3 | test | `ItemRulesTest` and the validator, on the 40 items |
  | F4 AC4 | seen, test | "Found N of 40 items" on the stall (`p30a-stall-*`); `InspectTest` |
  | F5 AC1 | seen, test | The peek, then bidding; Open the stall skips it (`p30a-peek-live-*`, `p30a-morning-*`); `AuctionFlowTest` |
  | F5 AC2 | seen, test | Who bid, the new price, the countdown (`p30a-bidding-live-*`); `Dr17BidsAreFinalTest`, `He06TheHammersFrameTest` |
  | F5 AC3 | test | `Dr17BidsAreFinalTest` (never past the cash), `Dr16RivalsSeeWhatThePlayerSeesTest` |
  | F5 AC4 | seen, test | The winner, the price, both estimates (`p30a-lost-lot-*`, `p30a-won-lot-*`); "No sale": `Dr19EstimatesAfterTheHammerTest` |
  | F5 AC5 | seen, test | One payment, and one item at a time (`p30a-reveal-live-*`); `RevealCommandsTest`, `AuctionCommandsTest` |
  | F5 AC6 | seen, test | `p30a-sort-*`, `p30a-sort-marked-*`, `p30a-sort-scrap-*`; `SortTest`, `SortFlowTest` |
  | F5 AC7 | test | `AuctionCommandsTest`, `Dr18LeavingPaysNothingTest` |
  | F5 AC8 | seen, test | Reopened at the auction: paused, nobody had bid (`p30a-bidding-*`); `AuctionFlowTest`, `RelaunchTest` |
  | F5 AC9 | seen, test | The sack and its items, no reels and no flashing (`p30a-reveal-live-*`); `RevealFlowTest` |
  | F5 AC10 | test | `RevealFlowTest`, `SortFlowTest`, `BackTableTest` |
  | F6 AC1 | seen, test | `p30a-stall-*`, all seven; mute: `CuesInPlayTest` |
  | F6 AC2 | seen, test | `p30a-put-on-display-*`; `DisplayTest`, `StallFlowTest` |
  | F6 AC3 | seen, test | Three waiting, and Close for the day (`p30a-stall-*`); `Dr40TheDaysCustomersTest` |
  | F6 AC4 | seen, test | Today's special on the stall (`p30a-morning-*`); `Dr26TodaysSpecialTest` |
  | F6 AC5 | test | `Dr28ReturningIsWelcomedTest` |
  | F6 AC6 | seen, test | `p30a-starter-lot-*`; `ComeBackFlowTest`, `Dr28ReturningIsWelcomedTest` |
  | F6 AC7 | test | `StallFlowTest` (the day's last customer brings the evening), `DayCommandsTest` |
  | F6 AC8 | test | `DisplayTest`, `StallFlowTest` |
  | F7 AC1 | seen, test | "Shop: ₹1,600 of ₹8,000, Periyappa's gift" (`p30a-stall-*`); `GoalWordsTest` |
  | F7 AC2 | test | `GoalTest` (only a sale's profit fills the bar) |
  | F7 AC3 | seen, test | `p30a-tier-up-*`; `GoalTest` (for no cash, once), `KanakkuFlowTest` |
  | F7 AC4 | seen, test | The goal after the shop is **every item found**, then the best deal; the showroom comes after v1. `GoalTest`, `GoalWordsTest` |
  | F7 AC5 | **waits** | The closed test. The simulator's prediction is 37 minutes (`F7Ac5PaceTest`, `sim/reports/pace.csv`) |
  | F8 AC1 | seen, test | "+1 reputation: a fair deal." (`p30a-deal-*`); `Dr22BadFaithCostsReputationTest` |
  | F8 AC2 | test | `Dr22BadFaithCostsReputationTest` |
  | F8 AC3 | test | `InspectRulesTest` (a known fake sold above its scrap value is bad faith), `Dr22BadFaithCostsReputationTest` |
  | F8 AC4 | test | `Dr23ReputationFromTheNextCustomerTest`, `ReputationTest` |
  | F8 AC5 | test | `Dr23ReputationFromTheNextCustomerTest` |
  | F9 AC1 | seen, test | `p30a-godown-*`, `p30a-godown-filter-*`, `p30a-godown-sort-*`; `GodownViewTest` |
  | F9 AC2 | seen | `p30a-godown-empty-*` |
  | F9 AC3 | seen, test | `p30a-godown-nomatch-*`; `GodownFlowTest` |
  | F9 AC4 | seen, test | `p30a-godown-item-*`, `p30a-inspect-own-*`, `p30a-scrap-card-*`; `ItemFlowTest` |
  | F10 AC1 | seen, test | `p30a-kanakku-*`; `Dr29TheDayEndsOnAHighTest` |
  | F10 AC2 | seen, test | `p30a-kanakku-lesson-*`; `Dr29TheDayEndsOnAHighTest` |
  | F10 AC3 | test | `Dr27TheTeaserIsAPromiseTest` |
  | F10 AC4 | seen, test | Upgrade (`p30a-kanakku-goal-*`); `DayCommandsTest` |
  | F10 AC5 | seen, test | One screen (`p30a-kanakku-*`); `Dr29TheDayEndsOnAHighTest` |
  | F11 AC1 | seen, test | `p30a-low-cash-*`; `LowCashFlowTest` |
  | F11 AC2 | seen, test | `p30a-loan-terms-*`, `p30a-loan-taken-*`, `p30a-deal-loan-*`; `Dr03PeriyappasLoanTest` |
  | F11 AC3 | test | `Dr04AlwaysAWayForwardTest`, `LowCashFlowTest` |
  | F11 AC4 | test | `F11Ac4NoDeadEndTest`: no dead end in 12,800 market days |
  | F11 AC5 | seen, test | `p30a-periyappa-*`; `LowCashFlowTest` |
  | F12 AC1 | seen, test | Android's chooser with the card (`p30a-share-deal-*`); `SharingTest` |
  | F12 AC2 | seen | Back from the chooser: the result again, and nothing sent (`p30a-share-cancelled-*`) |
  | F12 AC3 | seen, test | The card in the chooser; `SharingTest` (only the picture, and no ID) |
  | F13 AC1 | test | The validator on this build's content, 828 lines: 0 errors, 0 warnings; `EveryVoiceHasEveryLineTest` |
  | F13 AC2 | test | `IndianNumberFormatTest` |
  | F13 AC3 | seen, test | The haggle at XL on a 316 dp screen (`p30a-haggle*-x*`); `HintsFitTest`, `SpeechFitsTest` |
  | F13 AC4 | owner | A native speaker has read the Hinglish and wants no changes (the owner's word, 2027-01-01) |
  | F13 AC5 | seen | No banknote in any capture: money is the coin icon and figures |
  | F14 AC1 | seen | `p30a-picker-*` |
  | F14 AC2 | seen, test | Muted, closed, reopened: still muted (`p30a-play-muted-1`, `-2`); `CuesInPlayTest`, `PlayerSettingsTest` |
  | F14 AC3 | test | `CuesTest`, `PlayerSettingsTest`; felt on the emulator's vibrator log in Phase 23 |
  | F14 AC4 | seen, test | All nine are CC0, and listed (`p30a-credits-*`); `SoundFilesTest`, `LicencesTest` |
  | F15 AC1 | seen, test | Force-stopped mid-haggle and reopened: the same round (`p30a-play-kill-1`, `-2`); `RelaunchTest` |
  | F15 AC2 | test | `SaveWriterKillPointTest` (a kill at each step of a save), `GameTest` |
  | F15 AC3 | seen, test | `p30a-restored-*`; `LoadFromDiskTest` |
  | F15 AC4 | seen, test | `p30a-storage-full-*`; `SaveWriterTest`, `BannerColumnTest` |
  | F15 AC5 | earlier | Backed up on one emulator and restored on another, files identical (Phase 25). A real Google account and two phones aren't tested (LLD U13); `BackupRulesTest` holds the rules |
  | F15 AC6 | seen, test | Leave, pause, one step back, with both navigations (`p30a-leave-*`, `p30a-pause-*`); `BackTableTest` |
  | F15 AC7 | seen, test | `p30a-newer-save-*`; `LoadFromDiskTest` (every file hashes the same after) |
  | F15 AC8 | seen, test | Reopened at each: `p30a-deal-*`, `p30a-won-lot-*`, `p30a-lesson-*`, `p30a-tier-up-*`; `RelaunchTest` |
  | F16 AC1 | seen, test | The gear on the stall, and Settings on the pause card (`p30a-pause-*`, `p30a-settings-*`); `BackTableTest` |
  | F16 AC2 | seen, test | The live page opened in Chrome (`p30a-play-privacy-2`): version 1 until release day; `SettingsRowsTest` |
  | F16 AC3 | seen, test | `p30a-credits-*`; `CreditsTest`, and `checkCredits` counts 28 libraries |
  | F16 AC4 | seen, test | "0.1.0 (2)" and save version 1 (`p30a-settings-end-*`); `SettingsRowsTest` |
  | F17 AC1 | seen, test | `p30a-startover-1-*`, `p30a-startover-2-*`; `StartOverTest` |
  | F17 AC2 | seen, test | Done on the release build: the picker, with no save, crash note or setting left (`p30a-play-startover`); `StartOverWipeTest`. The size is Phase 25's, accepted by the owner |
  | F18 AC1 | seen, test | `p30a-stats-*`, then the chooser (`p30a-play-stats-sheet`); `SharingTest` |
  | F18 AC2 | seen, test | The text in `p30a-stats-*`; `ShareStatsTest` (no IDs) |
  | F18 AC3 | test | `ShareStatsTest` (a new install shows zeros), `StatsTextTest` |
  | F19 AC1 | seen, test | Three reasons (`p30a-report-reasons-*`); `ReportingTest` |
  | F19 AC2 | seen, test | The whole message first (`p30a-report-message-*`); `ReportingTest` |
  | F19 AC3 | seen, test | `p30a-report-note-*`, left out until ticked; `ReportTest` |
  | F19 AC4 | seen, test | `p30a-report-line-*`; `ReportThisLineTest` |
  | F19 AC5 | seen, test | `p30a-no-email-*`; `ReportingTest` |
  | F20 AC1 | seen | Installed, opened and played with airplane mode on (`p30a-play-*`), and the APK has no internet permission |
  | F20 AC2 | **waits** | Play's App bundle explorer, at the upload. The APK itself lists only those two (`docs/store/release-checklist.md`) |
  | F20 AC3 | earlier | Phase 29a: the haggle, the auction and the Reveal at 17 ms a frame on the owner's phone and 33.3 ms on a 2 GB emulator. A slow chip: K48, the closed test asks |
  | F20 AC4 | **waits** | Play's own figure, after the upload. The bundle is 2.1 MB and the APK 1.9 MB |
  | F20 AC5 | seen | Turned sideways with auto-rotate on: still portrait, while Android's own Settings turned (`p30a-play-sideways`, `p30a-play-other-sideways`) |
  | F20 AC6 | earlier | Phase 28, on Android 7.0: a whole day, the release build, 64-bit and 32-bit; `Android7ApiGuardTest` |

- **Item 4, the listing, done (2027-01-01):** `docs/store/` has the text as the owner approved it, the 512 px icon, the feature graphic, and six 1080 × 1920 screenshots from the release build: the haggle, a deal, Inspect, the auction, the stall and the day's accounts. `docs/design/store_assets.py` makes them and replaces `store_interim.py`. `StoreListingTest` holds the lengths, the sizes, CR7's words and the numbers the text claims. Photographed: `shots/p30a-listing.png`.
- **Item 5, the release checklist, done (2027-01-01):** `docs/store/release-checklist.md`. Part 1 is read from the build; Part 2 is the owner's list for Play Console. Photographed: `shots/p30a-checklist.png`.
- **DONE WHEN, so far:**
  - 1: **PASS.** Item 2. The captures are `shots/p30a-*`, not `p30-*`, which were Phase 30's.
  - 2: **PASS, but for the three rows that wait.** Item 3.
  - 3: **PASS.** `shots/p30a-listing.png` and `shots/p30a-checklist.png`.
  - 6: **PASS** (2027-01-01), for the file in `releases/0.1.1-3/`: below, after Part B. It holds as long as that file is the one uploaded.
  - 4 and 5: **NOT YET.** They're the owner's, in Play Console (Part C; `docs/store/release-checklist.md`, Part 2).
- **Part B, release day (2027-01-01),** on the owner's word: "merged and publish and release". Both pull requests are in `main` (#66 and #67).
  - **Published:** the privacy policy's version 2, effective 1 January 2027, at `/privacy/v2/` and `/privacy/`; version 1 stays at `/privacy/v1/`. With it, the waitlist page's new lines and K4's colours. Commit `764af3a` in `rameshkumark24.github.io` touches only `bazaar-boss/`. All five live pages were fetched back and match ours.
  - **The upload file:** built from `main` at `53b5ab7` with `./gradlew --offline --parallel check :android:bundleRelease :android:assembleRelease`: `BUILD SUCCESSFUL`, 1,240 tests, signed with the upload key. `android-release.aab`, 2,173,913 bytes, SHA-256 `302b1d99…`. It's in `releases/0.1.0-2/` with its `mapping.txt`, the same file as the one inside the bundle.
  - **Phase 30's check 1 again:** the guard passes at the tag. With `formatVersion` lowered, in a clone: "formatVersion is 0, below v0.1.0-2's 1", `BUILD FAILED`.
  - **Phase 30's check 3 again:** `aapt2 dump permissions` lists `android.permission.VIBRATE` and AndroidX's own `…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, nothing else. Every `libgdx.so` passes the 16 KB check.
  - **The update** (SV-1), on the Android 16 emulator: the last versionCode 1 release build (`6d56d37`) was stopped mid-haggle, 0.1.0 was installed over it, and the same haggle came back, every pixel the same below the status bar (`shots/p30a-update-before.png`, `-after.png`).
  - **The tag `v0.1.0-2`** is on `53b5ab7` and on GitHub. **From here, save format 1 is frozen:** a change to it needs a migration.
  - **The release notes gained one line,** that the privacy policy is now version 2: the policy promises that the update notes say so.
- **0.1.1 (versionCode 3) replaces 0.1.0 as the file to upload (2027-01-01),** on the owner's word: "merged, build with fixes". The security audit (docs/SECURITY.md) found three faults in 0.1.0; its fixes are in `main` (PR #69).
  - **The upload file** (DONE WHEN 6): built from `9256a4c`, which is `main` plus the version number, with `./gradlew --offline --parallel check :android:bundleRelease :android:assembleRelease`: `BUILD SUCCESSFUL`, 1,243 tests, signed with the upload key. `android-release.aab`, 2,174,090 bytes, SHA-256 `77cc7969…`, in `releases/0.1.1-3/` with its `mapping.txt`. The bundle names the same commit inside.
  - **Permissions and pages:** the same two permissions, and every `libgdx.so` passes the 16 KB check.
  - **The update** (SV-1), on the Android 9 emulator: 0.1.0 was stopped mid-haggle and 0.1.1 installed over it. The save and the settings were byte-identical, and the haggle's screen was the same, pixel for pixel, below the status bar (`shots/rel3-update-before.png`, `-after.png`). The deal then closed as usual.
  - **Not run again:** the sweep of every screen (DONE WHEN 1), which was on 0.1.0. No screen's code has changed since.
  - **The tag `v0.1.1-3`** is on `9256a4c`. `v0.1.0-2` stays where it is.

---

## Phase 30b — A first offer that isn't a loss; then the next release

STATUS: IN PROGRESS

GOAL: A first-time player can see whether an offer makes a profit, and the offer the game suggests never loses against what the item is worth, buying or selling (*added by the final check, 2027-01-02: K54*).

BUILD:
- **The PRD first, with the owner's yes** (F2, and DESIGN's haggle screen): while you sell, the haggle shows what you paid for the item, beside its market price. Only the player sees it: no customer ever learns it (F3).
- **The slider's first price when selling** is the higher of two: 25% above the customer's price, as now, and the item's market price. It stays inside the slider's range. With one patience left it still starts at the customer's own price, as now.
- **The slider's first price when buying** is the lower of two: 25% below the seller's price, as now, and the market price. The same exception holds for one patience.
- **Deepu on the shared deal card** (*asked for by the owner, 2027-01-02*): he cheers in its corner, unless he's off in Settings (F12, F22 AC6).
- **The owner's own list,** from playing 0.1.1 as a first-time player. Each request joins this contract, with the owner's yes, before it's built.
- **Release 0.1.2 (versionCode 4),** in place of 0.1.1 as the file to upload: LLD §8's steps and `docs/store/release-checklist.md`.
- **The privacy policy's next version,** because it names each setting and Phase 30d added one: whether the genie shows. Written from PRD §8.5, and published with the owner's yes before that release (CR15).

OUT OF SCOPE: customers' limits, patience and prices; the quick buttons; anything from the owner's list that changes the save.

EDGE CASES: HE-1, DV-2, DV-6.

TESTS: CODE: where the slider starts, buying and selling, for each personality and with one patience left; what you paid shows only when selling; the golden replays and the simulator's reports unchanged. USER: the selling haggle at M, and at XL on 316 dp.

READS: PRD F2, F3; DESIGN §6; APP-FLOW screen 3; `core.haggle.HaggleFlow.startingOffer`, `HaggleMiddle`; `logic.haggle.HaggleView`.

DONE WHEN:
1. CODE — `./gradlew check sim:run` passes, and `git diff --stat sim/reports` is empty → the output.
2. CODE — over whole simulated games, the slider never starts below the market price while selling, nor above it while buying, unless one patience is left → the test.
3. USER — buying and selling on the emulator at M, and at XL on 316 dp: what you paid (selling), the market price and the suggested price are all readable → screenshots, with DESIGN §10's 16 answers.
4. PRODUCT — the owner buys and sells something on their phone and can say, before tapping Offer, whether it's a good price → the owner's words.
5. CODE — LLD §8's release steps pass for 0.1.2 → the output, and the update test over 0.1.1.

ASK FIRST IF: a request changes a rule, a price, the save or the player's data; or the tag, which is a new release.

DEPENDS ON: Phase 30a's Parts A and B (done). Not its Play Console steps, which upload this phase's build.

PLAN MODE: No: it's small, but the PRD changes first.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30b-first-offer`, cut from Phase 30d's `71bac38`. The owner's yes to K54's change to F2 the same day: "go with phase 30b, add Deepu to the deal card".
- **Built:**
  - **The first suggestion** (`haggle.FirstOffer`): the better for the player of the ±25% chip and the market price, inside what they may offer; with one patience left, next to the customer's price
  - **What you paid** (`haggle.Goods`, `HaggleView.paid()`): "You paid ₹525" under the market price while selling, and nowhere while buying
  - **Deepu** cheers on the shared card, and warns before a lowball on something a collector loves: "They love this. Too low hurts our name." (one new line, in three voices)
- **Measured before building** (about 53,000 first offers by careful simulated players): the old suggestion lost against the market in 79% of buys from a smooth talker and in 90% of sales to a shrewd trader; the new one never does. Every deal still closes. Started at the market, a sale to the shrewd trader ends at 0.70–0.84 of the market price instead of 0.66–0.73, and a buy from the smooth talker at 1.23–1.58 of it instead of 2.06–2.19. What it costs: the shrewd trader takes it as an insult in 57% of sales, so the haggle starts a mood lower.
- **One exception more than the contract's** (*for the owner's yes*): for what a collector loves, mostly brass, they open so high that the market price itself is a lowball that costs 3 points of reputation (DR22). There the game suggests the lowest price that doesn't, about 10% above market. It's under 1% of haggles. **Recommended instead:** a rule that an offer at the market price or better is never a lowball. That changes DR22, so it waits for the owner.
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check sim:run` | **PASS** | `BUILD SUCCESSFUL`: 1,299 tests, 0 failed, 0 skipped (`logic` 602, `core` 416, `tools` 265, `sim` 16); content 887 lines, 0 errors, 0 warnings; `git diff --stat sim/reports` is empty, and both golden replays are unchanged |
| 2. Never a loss, over whole games | **PASS, but for the exception above** | `F2Ac14FirstOfferTest`: 16 games of 40 days, every item, customer and regular |
| 3. Buying and selling, at M and at XL on 316 dp | **PASS** | `p30b-buy-con`, `p30b-sell-collector`, `p30b-sell-tough`, `p30b-sell-rushed`, `p30b-xl-sell`, `p30b-xl-buy`; at XL on 316 dp the item's row takes one swipe (`…-scrolled`), as before. The shared card: `p30b-card` |
| 4. The owner can say whether it's a good price | **OPEN** | The owner's words |
| 5. Release 0.1.2 | **OPEN** | Waits for the owner's yes: a tag is a new release, and the privacy policy's next version goes out with it |

- **DESIGN §10's 16 answers** for the haggle and the card: yes to all. 7: the new line is Roboto. 12: at XL nothing is cut or covered.
- **Tested on the Android 16 emulator only.**

---

## Phase 30c — Refactor: the final check's findings

STATUS: NOT STARTED

GOAL: Nothing in the code that nobody uses, and a clone that builds on macOS and Linux as it does on Windows. Nothing a player sees changes (*added by the final check, 2027-01-02*).

BUILD:
- **Delete 15 methods nothing calls,** not even a test: `ItemFlow.shown`, `AuctionView.status`, `ContentPack.category`, `LongestFills.rival`, `HabitTable.firstMove`, `HaggleLab.Run.typeId` and `habitId`, `HaggleStep.goal`, `itemDefId` on `StallStep.Item`, `StallStep.Waiting`, `DealResult`, `InspectView` and `OwnedItemView`, `Wallet.maxAffordable`, `Display.slotCount`. And then any field only they read.
- **Mark `gradlew` executable in git** (`git update-index --chmod=+x gradlew`), and take `chmod +x gradlew` out of the README. Today a clone on macOS or Linux can't run `./gradlew`.

OUT OF SCOPE: the 43 methods only tests call, most of them how a test sees what a screen shows; the four build-tool methods a little over 50 lines; the views' repeated getters (LLD §5 says why).

EDGE CASES: None.

TESTS: CODE: every existing test passes with its expected values unchanged, the golden replays among them.

READS: LLD §1, §5; the classes in this phase's BUILD.

DONE WHEN:
1. CODE — `./gradlew check sim:run` passes, and `git diff --stat sim/reports` is empty → the output.
2. CODE — a search finds none of the 15, and `git ls-files -s gradlew` shows mode 100755 → the output.

ASK FIRST IF: a golden replay's hash moves.

DEPENDS ON: None. It's safest after Phase 30b, whose screen uses the same classes.

PLAN MODE: No.

PROGRESS:

---


## Phase 30d — Deepu, the genie: a guide the first time, and live reactions

STATUS: IN PROGRESS

GOAL: An animated genie teaches a new player where each thing is needed, and reacts to the play as it happens (*the owner, 2027-01-02, after playing: "an animated character like genie as assistant and gave first time tutorial over the game will help; and that attractive genie gives live reactions on our play will create good engageing; build this now"*).

BUILD:
- **The PRD first:** F22, and what it changes in F1, F16 and §8.5. DESIGN's component 15, its two colours and the one exception to "nothing else moves".
- **The drawing,** in code: six poses and his smoke (`core.art.GenieArt`).
- **What he says,** from the views alone: `logic.game.GenieWords`. Every line in three voices.
- **Where he shows:** the voice picker, every hint, the haggle, the results, the auction, the stall, the kanakku and the tier-up. One at a time.
- **Three new hints:** making an offer, "Last price?", and the day done.
- **His tips,** at a tap; his switch in Settings.

OUT OF SCOPE: any rule, price or saved game field; K54's change to the slider, which is Phase 30b's; a voice or sound of his own; the store's pictures; a release.

EDGE CASES: DV-2, DV-5, DV-6, DV-7, DV-8, LC-5.

TESTS: CODE: what he says at each moment, and never about a fake nobody has found; one genie at a time in every place with words; his switch kept, and nothing of him when it's off; he stops asking for frames; every line in every voice, and each fits at XL on 316 dp; the golden replays. USER: every place he shows, at M and at XL on 316 dp, and with animations off.

READS: PRD F1, F2, F13, F22, CR2, CR4, DR7, DR19; DESIGN §2.3, §2.7, §4, §10; APP-FLOW §1.8, §2.1.

DONE WHEN (*proposed with the build, for the owner to confirm or change*):
1. CODE — `./gradlew check` passes, with the new tests, and `git diff --stat sim/reports` is empty → the output.
2. CODE — what he says uses only what's on the screen: over a hundred games, a fake nobody has found is never mentioned → the test.
3. USER — every place he shows, on the emulator at M, and at XL on 316 dp, with no control covered and no word cut → screenshots, with DESIGN §10's 16 answers.
4. USER — with "Remove animations" on he doesn't move, and with him turned off he's nowhere → screenshots.
5. PRODUCT — the owner plays a first day on their phone with him and says whether he helps, and whether they like him → the owner's words.
6. PRODUCT — the new Tanglish read by the owner, and the new Hinglish by a Hindi speaker (CR18) → their words.

ASK FIRST IF: he'd need a saved field, a new permission or library, or a change to a rule.

DEPENDS ON: None. Phase 30b's release takes him to the testers.

PLAN MODE: No: the owner asked for it to be built at once.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30d-genie`, cut from `main` at `fa14705`. **Built the same day.** Open: checks 5 and 6, which are the owner's.
- **Built:**
  - **The figure** (`core.art.GenieArt`, `core.ui.Genie`): six poses over eight steps of smoke, all drawn in code. His body and smoke fade in as one; he stirs for 2.4 s when he has something new to say, then asks for no more frames
  - **His words** (`logic.game.GenieWords`): one line and one mood for each moment, from the views the screens already had, so he can't know more than the player. 54 new rows in `content/strings.csv`, each in three voices
  - **His places:** the voice picker, where he comes out of his lamp; every hint; a corner in the haggle, the auction and the stall; a row on the deal, no-deal and lot cards, the kanakku and the tier-up
  - **Three new hints:** how to make an offer, "Last price?" (only while it can be tapped), and the day done
  - **Deepu's tips,** at a tap in the haggle and at the stall; **Settings → Deepu the genie** turns him off, and the hints go back to plain notes
  - **The drawing order** (`ArtWorker`): faces, items and deal cards first, the genie last, so he never delays a customer's face on a slow phone
- **No new** permission, library, download, rule, price or saved game field. His switch is one more setting, in PRD §8.5's table.
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check` | **PASS** | `BUILD SUCCESSFUL`: 1,282 tests, 0 failed, 0 skipped (`logic` 587, `core` 415, `tools` 265, `sim` 15); content 886 lines, 0 errors, 0 warnings; `git diff --stat sim/reports` is empty. Both golden replays were recorded again, because the new hints are steps in a game; their 49 hashes are the same on the Android 16 emulator |
| 2. Only what's on the screen | **PASS** | `GenieWordsTest > aFakeNobodyHasFound_isNeverSpokenOf`, over a hundred games |
| 3. Every place, at M and at XL on 316 dp | **PASS** | 31 captures at M, five of them on smaller screens, and 12 at XL (`shots/p30d-*`), the 16 answers below. What the smallest phone leaves out is K55 |
| 4. Animations off, and turned off | **PASS** | With "Remove animations" on, his corner is the same pixel for pixel in three captures (`p30d-still-1`, `-2`); with it off, 2,600–3,000 pixels change (`p30d-moving-1`, `-2`). Turned off, he's nowhere (`p30d-settings-off`, `p30d-off-stall`, `p30d-off-deal`) |
| 5. The owner plays a first day with him | **OPEN** | The owner's words |
| 6. The Tanglish and the Hinglish are read | **OPEN** | The sheets are `shots/reading/… part 3.xlsx`, 54 lines each |

- **Speed:** the same slider drags on `LowEnd_A9` (Android 9, 2 GB): a p95 of 15.7 ms with him off and 12.9 ms with him on, over 300 frames each (CPU only, K18). So he costs nothing that can be measured there. At rest the app uses no CPU. Not measured on a real phone.
- **DESIGN §10's 16 answers,** for the screens he was added to: **yes to all.** What needed a look:
  - 3: he's never marigold; the one marigold element is still the primary action
  - 7: his words are in Roboto. Rozha One stays with the customers
  - 9: the corner he's tapped in is at least 48 dp
  - 12: at XL on 316 dp his figure stands without words in a haggle, and the cards scroll; nothing is cut or covered
  - 13: his exclamation marks are dialogue
  - 16: `p30d-zoom`, his words and his outline are sharp
- **Found and fixed on the way:** on a short screen, which a 360 × 800 dp phone with a notch and three navigation buttons can be, 47 of his 60 haggle lines had no room, the warning about a losing price among them. There "Your offer" now gives him its room while he's in the panel, and a test measures every line in every voice (`GenieCornerFitsTest`, `p30d-short-haggle`, `p30d-short-warning`); he was drawn before the customer's face on a slow phone; his smoke showed with no body, then showed solid while his body was still fading in; the "Last price?" hint showed after it was used; at XL on a small phone his greeting pushed the voices off the first screen.
- **Tested on emulators only** (Android 16 and 9), not on the owner's phone. After the last changes, his fade and his room on a short screen, a first haggle was played again from the voice picker to the deal, with no crash.
- **For the next release** (Phase 30b): the privacy policy names each setting, so its next version names this one.

---

## Phase 30e — Game feel, 1 of 4: every choice gets an answer

STATUS: IN PROGRESS

GOAL: A player sees at once, and truthfully, what each choice did: before the offer, as the customer answers, when the deal closes and at the day's end (*asked for by the owner, 2027-01-02:* "make sure sfx, vfx, and animations make the game; more attractive and engaging; game should make psychologically to attractive to play … take one by one and build it"; PRD F23).

BUILD:
- **The PRD and DESIGN first:** F23, and DESIGN §2.3, §2.7 (components 3 to 7, 16, 17) and §4.
- **The slider:** gain and loss in two colours that meet at the market price (buying) or at what the player paid (selling), with the amount in words under the price.
- **The customer's answer:** the tag swings and its change lifts off it; the face swells or shakes; a lost round of patience is seen to go; the speech fades in.
- **Marigolds,** 0 to 3 on every deal, worked out from the result (`logic.haggle.Marigolds`), with words that say what they mean; **petals** behind the card for two or three that lost nothing, and for the tier-up.
- **Money that counts:** the cash, a deal's profit or gain, and the goal's bar.
- **The day's accounts** arrive a part at a time, with the day's marigolds; the stall's customers arrive one after another; a breeze runs along the awning.

OUT OF SCOPE: the sounds (30f), the lettering (30g) and the colour (30h); any rule, price or customer; the save. Streaks, daily gifts, reminders, near misses, coin showers: F23's "Does not".

EDGE CASES: DV-2, DV-5, DV-8, IN-1, IN-5, CL-1.

TESTS: CODE: each of F23's nine criteria that a test can check; the reward is measured in the simulator against a player who reads people and ones who don't. USER: every changed screen at M, at XL on 316 dp, and with "Remove animations" on.

READS: PRD F23, F2, F7, F10; DESIGN §2.3, §2.7, §4, §10; LLD §6; EDGE-CASES DV-5, DV-8.

DONE WHEN (*proposed; the owner's message set the goal, not the checks*):
1. CODE — `./gradlew check sim:run` passes, `git diff --stat sim/reports` is empty and the golden replays are unchanged → the output.
2. CODE — F23's criteria 1 to 8 → the tests, by name.
3. CODE — in the simulator, every number of marigolds comes up, and the player who reads people earns the most → the test and its table.
4. USER — every changed screen at M and at XL on 316 dp, mid-effect and at rest, and with "Remove animations" on → screenshots, with DESIGN §10's 16 answers.
5. USER — the haggle and a deal's card stay at 30 frames a second or better on the owner's phone → the measurement.
6. PRODUCT — the owner plays a day on their phone and says what feels good and what doesn't → the owner's words.

ASK FIRST IF: an effect would need a new saved field, a permission or a library, or would celebrate anything F23 says it doesn't.

DEPENDS ON: Phases 30b and 30d (built).

PLAN MODE: No: the owner asked for it to be built now, one part at a time. The PRD and DESIGN change first.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30e-game-feel`, cut from Phase 30b's `984c26a`.
- **Built:** everything in BUILD. New: `core.ui.fx` (`Beat`, `CountUp`, `Arriving`, `Petals`, `MarigoldRow`), `core.ui.style.Seen`, `core.art.MarigoldArt`, `logic.haggle.Marigolds`. 13 new lines of interface text, English only as all menus are. No new saved field, permission, library or download.
- **Marigolds, measured** (`F23Ac2MarigoldsTest`: 4 games of 40 days for each player, careful with money; deals with 0, 1, 2 and 3 marigolds):

| Player | 0 | 1 | 2 | 3 | Average |
|---|---|---|---|---|---|
| reads each customer | 2 | 122 | 96 | 101 | **1.92** |
| asks "Last price?" first | 43 | 285 | 107 | 123 | 1.56 |
| impatient | 85 | 249 | 66 | 87 | 1.32 |
| lowballs everyone | 4 | 92 | 1 | 20 | 1.32 (a third of the deals) |
| offers what it's worth | 50 | 376 | 77 | 0 | 1.05 |
| creeps up | 66 | 204 | 37 | 5 | 0.94 |
| splits the difference | 90 | 209 | 55 | 5 | 0.93 |
| walks away first | 30 | 85 | 9 | 1 | 0.85 |

- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check sim:run` | **PASS** | `BUILD SUCCESSFUL`: 1,349 tests, 0 failed, 0 skipped (`logic` 609, `core` 458, `tools` 265, `sim` 17); `sim/reports` and the golden replays unchanged |
| 2. F23's criteria 1 to 8 | **PASS** | 1: `OfferSliderTest`. 2: `MarigoldsTest`, `CardsTest`, `MarigoldRowTest`. 3: `PetalsTest`, `ModalLayerTest`, `GameFeelTest`. 4: `GameFeelTest.aTapDuringTheEffects_isNeverLate`, `PetalsTest.aFingerNeverMeetsThem`. 5 and 6: `GameFeelTest`, in every place a game can be opened but the auction. 7: `CountUpTest`. 8: `Dr29TheDayEndsOnAHighTest` |
| 3. Reading people earns the most | **PASS** | The table above |
| 4. Every changed screen | **PASS** | `p30e-slider-*`, `p30e-insult-*` (the change lifting off the tag, and two rounds of patience going), `p30e-petals`, `p30e-deal-0` to `-3`, `p30e-stall`, `p30e-kanakku`, `p30e-tier-up`, `p30e-bid`; XL on 316 dp `p30e-xl-*`; 360 × 640 dp `p30e-360-*`; "Remove animations" on, `p30e-off-*`: the deal card is the same, pixel for pixel, from its first capture |
| 5. 30 frames a second on the owner's phone | **PASS** | About 60, measured 2027-01-02 (Phase 30j) |
| 6. The owner's words | **Not yet** | "game also flat" (2027-01-02): Phases 30k to 30q answer it |

- **DESIGN §10's 16 answers:** yes to all. 3: the flowers are drawings. 5: the slider's and the card's amounts carry "profit", "loss", "below market" or "above market". 12: at XL nothing is cut or covered.
- **With "Remove animations" on** the change doesn't lift off the tag: the new price and the list of offers say it.
- **Found on the way:** the new tests measured "nothing moves now" while a face was still being drawn on the art thread, so on a busy computer one failed once. They now wait for the drawings (`ArtDone`).
- **Tested on the Android 16 emulator only.**

---

## Phase 30f — Game feel, 2 of 4: the sounds

STATUS: IN PROGRESS. Built and checked; the owner's ears are left (DONE WHEN 4)

GOAL: Each thing that happens has its own sound, and a better bargain sounds better, so the game feels good with the sound on and loses nothing with it off (F23, F14; the owner's "sfx").

BUILD:
- **Our own sounds, made by a script** (`docs/design/sounds.py`), in one musical scale so any two fit together: a plucked string, struck china bowls, wood and drum taps (*this said a small brass bell; CR2 allows none*). No download and no licence to credit. The recorded ones from Phase 23 stay for the physical things they're recordings of: cloth, wood, paper.
- **New moments:** the slider's stops, and where it turns from a gain to a loss; how an offer landed; a clue found; a rival's bid, apart from the player's; the marigolds as they open, each higher than the last; the goal filling; a day opening and closing; Deepu's puff. The tier-up gets a short phrase of its own.
- **Planned and left out:** *a rare find in Sort*, because what's in a bag is luck, and only skill is celebrated (F23); *a round of patience lost*, because it goes at nearly every offer, and the offer already has a sound.
- Each is short, soft and never on a loop; no music, and nothing from a casino (CR2). Mute, and the rule for a phone playing its own music, stay as they are.

OUT OF SCOPE: music, voices, and any sound that carries meaning alone (F23 AC9).

EDGE CASES: MS-1, MS-2, MS-4, DV-5.

TESTS: CODE: each moment's cue, and none while muted; the files' pins; the sound's length, loudness, pitch and ends by measurement. USER: each cue seen in Android's mixer.

READS: PRD F14, F23; DESIGN §5 if it speaks of sound; `core.audio`; `content/sounds`.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check sim:run` passes → the output.
2. CODE — every new moment plays its own sound once, none while muted, and no slider drag can stack more than the phone can play → the tests.
3. CODE — each file's length, loudness, pitch and silence at its ends are in range → the script's table.
4. PRODUCT — the owner listens on their phone and says which ones stay → the owner's words. *I can't hear them: measurement can't say whether they're pleasant.*

ASK FIRST IF: anything has to be downloaded.

DEPENDS ON: Phase 30e.

PLAN MODE: No.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30e-game-feel`, after Phase 30e's commit `6ddc056`.
- **Built:** everything in BUILD. New: `docs/design/sounds.py`, 15 files in `content/sounds`, `core.audio.Moments`, `HaggleView.landed()`. DESIGN §4 has every moment, what's heard, and the words on screen that say the same. No new saved field, permission, library or download; the app grows by 0.14 MB.
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check sim:run` | **PASS** | `BUILD SUCCESSFUL`: 1,363 tests, 0 failed, 0 skipped (`logic` 611, `core` 470, `tools` 265, `sim` 17); `sim/reports` and the golden replays unchanged |
| 2. Every moment once, none while muted, no drag stacks up | **PASS** | `CuesInPlayTest`, `CuesTest`, `GameSoundsTest`; and each one read from Android's own mixer on the Android 16 emulator, known by its file's length (below). The slider ticks at most once in 45 ms, and libGDX plays 16 at a time |
| 3. Each file in range | **PASS** | `python -I docs/design/sounds.py . --check`: `15 sounds, 0 wrong`; every note within 2 cents of its pitch, every end silent |
| 4. The owner listens | **Not yet** | "i didnt hear any music; just tap sound" (2027-01-02): Phase 30n |

- **Heard from the mixer, one moment at a time:**

| Moment | Files that played |
|---|---|
| The slider, from a good price to a bad one | `step`, falling in pitch; `loss` once, at the turn |
| A first offer; "Last price?" | `offer` |
| A fair second offer | `offer`, `pleased` |
| A very low offer | `offer`, `sore` |
| Walking away; the customer calling back | `left`; `pleased`, `offer` |
| A sale worth three marigolds; back at the stall | `deal`, `marigolds-3`; `goal` |
| Inspect opening; a look that finds a clue | nothing; `clue` |
| A rival's bid; the player's; the hammer | `rival-bid`; `bid`; `hammer` |
| The morning; closing the day; the tier-up | `morning`; `day-end`, `evening`; `tier-up`, `shop` |
| Deepu's tips | `puff` |
| Pause; closing the accounts; the next day | nothing |
| All of them, muted, and after a relaunch | nothing |

- **The face follows the offer now, not the mood's word.** The word changes at few offers, so a fair move seldom had an answer. `HaggleView.landed()` reads the reason the rules gave the offer, which is the line already on screen, and both the face and the sound follow it.
- **The sounds load after the first screen's drawings.** Loading 24 at once held the first face up by about 2.5 s on the slow emulator (debug build); now it's as fast as with none.
- **Found on the way, a fault of Phase 30e's:** the face's circle was cut flat above and on its left as it swelled, because it stands in the corner of what scrolls. It now swells to the right and down; `MoodFaceTest` holds it.
- **Nobody has heard a sound yet.** The emulator has none, and measuring can't say whether they're pleasant.

---

## Phase 30g — Game feel, 3 of 4: the lettering

STATUS: IN PROGRESS. Built and checked; the owner's words are left (DONE WHEN 4)

GOAL: The words that matter most, prices, amounts and titles, look hand-painted for a bazaar, and stay as easy to read (F23; the owner's "i felt fontography need more attraction").

BUILD:
- **DESIGN §2.2 first:** Rozha One, the face of the characters' speech and already in the game, for the prices, the amounts and the titles of cards and screens. Body text and buttons stay in Roboto.
- **A painted shade** under the big letters, as on a shop's signboard, drawn by the font shader the game already has.
- **Figures that don't jump** as a price slides or counts: each digit in a cell of its own width.
- **"Bazaar Boss" as a painted sign** on the first screen and on the shared deal card.

OUT OF SCOPE: a new typeface. One made for it (Baloo 2, free, SIL OFL) is a download, so it waits for the owner's yes.

EDGE CASES: DV-1, DV-2, CL-1, CL-3.

TESTS: CODE: every word still fits (the fit tests of Phases 26 to 30d), figures keep their place, contrast pairs pass. USER: every screen at M, and at XL on 316 dp.

READS: DESIGN §2.2, §2.3, §10; TRD TD-36; `core.text.Fonts`, `core.ui.DfLabel`.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` passes, with every fit test → the output.
2. CODE — a price of any digits keeps its figures in place as it slides → the test.
3. USER — before and after, side by side, at M and at XL on 316 dp → screenshots, with the zoom test, and DESIGN §10's 16 answers.
4. PRODUCT — the owner's words.

ASK FIRST IF: a new font is wanted.

DEPENDS ON: Phase 30e.

PLAN MODE: No.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30e-game-feel`, after Phase 30f's commit `15be766`.
- **Built:** everything in BUILD. New: `core.ui.Signboard` (DESIGN component 18), `core.ui.style.Shade`, the styles `amount` and `sign`, and a smaller `price` for short screens. Rozha One has a second set of figures, each in a cell of one width, baked with the rest (TRD TD-41). Two new colours, `sign-shade` and `sign-board`, both in `palette.py` with their pairs. No new typeface, saved field, permission, library or download.
- **What's painted:** prices, amounts, titles, the mood word and the shop's sign. What a character says isn't: it's the one thing in that face that's read as a sentence.
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check sim:run` | **PASS** | `BUILD SUCCESSFUL`: 1,380 tests, 0 failed, 0 skipped (`logic` 611, `core` 485, `tools` 267, `sim` 17); `sim/reports` and the golden replays unchanged; `palette.py` passes every pair |
| 2. Figures keep their place | **PASS** | `DfLabelTest`: every figure is one width and stands where the last one did, from either end; `FontBakerTest`: each is centred in its cell |
| 3. Before and after | **PASS** | `p30g-before-after-m`, `p30g-before-after-xl` (the largest text on a 316 dp screen), and 35 captures more, `p30g-*`: every changed screen at M and XL, a 360 dp phone and one at 280 dpi. 4× zooms in `p30g-zoom` |
| 4. The owner's words | **No** | "that font need an change … that font style doesnt suits here" (2027-01-02): Phase 30k |

- **DESIGN §10's 16 answers:** yes to all. 2, 6 and 7 are new wording for this phase. 9: at XL on 316 dp the deal card's two buttons are 8 dp apart and over 48 dp each (`ActionRowTest`). 12: seven-figure cash fits beside the stall's two buttons (`PurseTest`). 16: the smallest (13 dp at 280 dpi) and the largest (the sign) are crisp.
- **Found on the way, and fixed here:**
  - **On a short screen the wider price left Deepu's words no room** (`GenieCornerFitsTest`), so there it's 36 dp, not 42.
  - **The sign was wider than a 360 dp phone's column.** It now shrinks to what it's given (`SignboardTest`).
  - **At XL on 316 dp "Share deal" and "Continue" fell onto two lines.** They had fitted by under 1 dp, and a font baked at another size took it. A row a few dp too wide now keeps its line, each button with 12 dp beside its words, not 16 (DESIGN §2.7; `ActionRowTest`).
- **The sign isn't on the first screen of a phone too short for it:** the three voices and Deepu's words come first there.
- **Tested on the Android 16 emulator only.**

---

## Phase 30h — Game feel, 4 of 4: the colour

STATUS: IN PROGRESS

GOAL: The bazaar has light in it: the screens go from morning gold to lamps at dusk as the day goes on, and every word is as readable as before (F23; the owner's "color grading").

BUILD:
- **DESIGN §1, §2.3 and §2.4 first:** the rule against gradients changes from "none" to "only the light behind the scene", with the owner's words beside it.
- **A backdrop** behind every screen: a soft grade by the time of the market day, a pool of light behind the customer and the goods, and darker edges. It's drawn once per screen size and never moves.
- **What stands on it:** the customer's words on a paper speech bubble, and buttons with a lower lip, inside the sizes they have now.
- Every colour from `docs/design/palette.py`, and every text pair checked against the lightest place it can stand on.

OUT OF SCOPE: a light theme; photographs or textures from elsewhere; colour that carries meaning.

EDGE CASES: DV-1, DV-2, DV-5, LC-5.

TESTS: CODE: the palette's pairs, the backdrop's texture redrawn after a lost context, one backdrop a screen. USER: every screen at each time of day.

READS: DESIGN §1, §2.3, §2.4, §6, §10; `docs/design/palette.py`; EDGE-CASES LC-5.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` and `python -I docs/design/palette.py` pass → the output.
2. CODE — every text pair holds at the backdrop's lightest point, at every time of day → the script's table.
3. USER — before and after, side by side, at each time of day, at M and at XL on 316 dp → screenshots, with DESIGN §10's 16 answers.
4. USER — no slower on the owner's phone than Phase 30e → the measurement.
5. PRODUCT — the owner's words.

ASK FIRST IF: readable text would have to give way to a look.

DEPENDS ON: Phase 30g.

PLAN MODE: No.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30e-game-feel`, after Phase 30g's commit `b28ae5b`. The docs first: DESIGN §0, §1, §2.3, §2.4, §2.7 and §4, PRD F23 (AC10), and the palette's eleven new roles with 40 new pairs.
- **The plan:**
  1. The time of day, from the day's customers (`logic.game.TimeOfDay`): no clock, and nothing saved.
  2. The light: a small picture drawn off the frame (`core.art.LightArt`), put behind every screen by one actor (`core.ui.Backdrop`) with a grain so no step shows.
  3. What stands on it: the customer's words on paper, and the lip under a button and a tile. No size changes.
  4. The tests, then every screen at each time of day, before and after.
- **Built:** everything in BUILD. New: `logic.game.TimeOfDay`, `core.art.LightArt`, `core.ui.Backdrop`, `core.ui.TapTile`, `core.ui.style.Lip`; eleven colours. No new saved field, permission, library, download or word.
- **The hour comes from the customers:** the first quarter of the day's customers is morning, then day, afternoon and dusk; the auction is morning, and the day's accounts are dusk. It never goes back within a day (`TimeOfDayTest`: 96 whole days by every habit, tap by tap, each also closed and opened again).
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check`, `palette.py` | **PASS** | `BUILD SUCCESSFUL`: 1,405 tests, 0 failed, 0 skipped (`logic` 613, `core` 508, `tools` 267, `sim` 17); `sim/reports` and the golden replays unchanged; `palette.py` exits 0 |
| 2. Every text pair at the light's lightest point | **PASS** | `palette.py`'s table, each text role on each hour's `-light`: `text` 10.7:1 or more, `text-muted` 6.4, `profit` 6.8, `loss` 4.51, all over 4.5. `LightArtTest`: no point of any hour's picture is lighter than its `-light` |
| 3. Before and after, at each time of day | **PASS** | `p30h-before-after-m` and `p30h-before-after-xl` (the largest text on a 316 dp screen): the stall and the haggle as they were, then in the four lights. 38 files more, `p30h-*`: every other screen at M and XL, the owner's phone's size (393 dp), 360 dp at two heights, and a cheap phone's 280 dpi |
| 4. As fast as Phase 30e on the owner's phone | **PASS** | Phase 30j's table, 2027-01-02 |
| 5. The owner's words | **No** | "color family need an update along with font" (2027-01-02): Phase 30k |

- **DESIGN §10's 16 answers:** yes to all. 11 is this phase's own wording. 9: a button's lip is inside its 48 or 52 dp, so no target moved or shrank (`GameButtonTest`). 12: seen at XL on 316 dp at each hour. 16: the words on paper and on each light are crisp.
- **Seen on the emulator as well:**
  - **The day closing** (`p30h-day-closes`, a recording's frames): the red afternoon turns to lamplight while the accounts arrive.
  - **A button held down** (`p30h-pressed`): its face goes down onto its lip; with "Remove animations" it stays up in the pressed colour.
  - **A lost GL context** (LC-5, `p30h-lc5`) and **Android's font size changed mid-game:** the light is there again at once.
  - **No bands:** between two rows of 4 pixels the wall changes by 0.15 of one step of 255 at the most.
- **Changed on the way: the customer's words now come right under their face,** before the goods (DESIGN §2.7). The paper's tail points at who speaks, and the goods lay between, so at M it pointed at the Inspect button. The goods had come first because of the goal bar, which has been on the stall since Phase 14. They still do while a hint about them is up: the market price, selling, or Inspect (`ShortScreenTest`).
- **Found on the way:** the paper was cut off at the words' own edge, because what scrolls was clipped there. It's now clipped at the screen's sides (`ScreenFrameTest`).
- **Tested on the Android 16 emulator only,** until check 4.

---

## Phase 30i — Game feel, one more: Accept says what it does

STATUS: IN PROGRESS

GOAL: No tap in a haggle can lose money without saying so first (F23 AC11; the owner's "psychologically attractive to play").

BUILD:
- **Under "Accept ₹945", what taking that price gains or loses:** "₹245 too much" or "₹30 saved" while buying, "+₹125 profit" or "−₹145 loss" while selling, in the colours the slider and the result use.
- The words fit in the button as it is at ordinary text sizes, and no row of buttons breaks because of them.

OUT OF SCOPE: any price, rule or customer; stopping the player from taking a bad price.

EDGE CASES: DV-1, DV-2.

TESTS: CODE: what Accept says against what the result says, over whole games; the button with two lines at each text size. USER: buying and selling, at a gain and at a loss, at M and at XL on a small phone.

READS: PRD F23; DESIGN §2.3, §2.7 (1), §10.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` and `python -I docs/design/palette.py` pass → the output.
2. CODE — over whole simulated days, what Accept says before the tap is what the result says after it → the test.
3. USER — buying and selling, at a gain, at a loss and of a found-out fake, at M and at XL on 316 dp; the three buttons on one line wherever they were before → screenshots, with DESIGN §10's 16 answers.
4. PRODUCT — the owner's words.

ASK FIRST IF: the words don't fit without a smaller type size.

DEPENDS ON: Phase 30h.

PLAN MODE: No.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30e-game-feel`, after Phase 30h's commit `63524e9`.
- **Why it was added:** the first real game we could look at (21 minutes, 11 customers, the build before Phase 30b) had bought for ₹900 something worth ₹450, sold at a loss once, never at a profit, and made no deal after day 3. Phase 30b had fixed the price the game suggests. A simulation of beginners then showed one way left to lose without being told, Accept:

| A beginner, 400 games or more of 8 days, from ₹3,000 | Cash and stock after them, median | Their first sale at a profit |
|---|---|---|
| Only ever taps Offer, before Phase 30b | ₹1,120 | The 5th customer |
| Only ever taps Offer, now | ₹4,680 | The 3rd |
| Takes whatever price they're answered with | ₹1,160 | The 13th |
| The same, but follows these words | ₹4,085 | The 6th |

  The beginners were throwaway code, not in the repository; the figures are for comparing ways to play, not for predicting a person.
- **Built:** everything in BUILD. `GameButton.note`, the words in `HagglePanel.acceptWords`, four new lines in English. `loss` is a little lighter, so it reads on a button (DESIGN §2.3). No rule, price, saved field, permission or library changed.
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check`, `palette.py` | **PASS** | `BUILD SUCCESSFUL`: 1,411 tests, 0 failed, 0 skipped (`logic` 614, `core` 513, `tools` 267, `sim` 17); `sim/reports` and the golden replays unchanged; `palette.py` exits 0, with two new pairs |
| 2. What it says is what it does | **PASS** | `F23Ac11AcceptSaysWhatItDoesTest`: 840 days by every habit, each deal's result against what was said before the tap. `AcceptWordsTest`: every kind of words, against the market price and what was paid. `GameFeelTest`: on the real screens, a dear seller, a cheap one and a sale |
| 3. The screens | **PASS** | `p30i-*`: buying above and below the market, selling at a loss, the con artist, held down, 360 dp wide, 393 dp at large text, and XL on 316 dp; then the three result cards, each with the same amount; and a first haggle played from a fresh start (`p30i-a-haggle-1` to `-4`): "₹280 too much", "₹160", "₹95", and the card's "₹95 above market". `GameButtonTest`: no wider with the second line than without, at any text size |
| 4. The owner's words | **Not said** | Their list of 2027-01-02 doesn't mention it |

- **DESIGN §10's 16 answers:** yes to all. 5: every amount carries its word. 9: the button is 48 dp high at M as before, and 60 at XL. 12: seen at XL on 316 dp. 16: both lines are crisp at 4×.
- **Found on the way:** a found-out fake can only ever be "too much" here, since no seller goes down to its scrap value (HE-2), so a fifth line was written and taken out again.

---

## Phase 30j — The owner's list, 1 of 9: a fairer rule, an auction anyone can join, and smoothness measured

STATUS: IN PROGRESS

GOAL: The first three of the owner's inputs of 2027-01-02 are answered: the reputation rule, "why can't i buy; options are disabled", and "measure smoothness".

**The owner's list, and where each item is built.** Their words, after eight market days on their phone:

| The owner's words | Phase |
|---|---|
| "change the rule" (an offer at the market price never costs reputation) | 30j |
| "measure smoothness" | 30j |
| "for day 2 auction; why can't i buy; options are disabled in some place" | 30j |
| the speech font "was my grandmothers … doesnt suits here"; "color family need an update along with font; to make game elegant and attractive" | 30k |
| "work on icons more realistic" | 30l |
| "this game is full text; rather than visualise and experience"; "need more animations for each stage"; "enhance ui/ux more engaging"; "game also flat" | 30m |
| "i didnt hear any music; just tap sound" | 30n |
| "animated narrative … level by level"; "gta like animations storyline for introduction of the game and each characters"; "doesnt know where it starting and where it ending"; "why total amount 8k"; "every instructions … come with strong line; engaging moves; with phychological time duration" | 30o |
| "runs on same pattern; auction > stall > close > open next day"; "unexpected situations to harden the game"; "create some family character … and have events" | 30p |
| "at day end kanakku; make is some emotions on screen where is genie" | 30q |
| "let me know the estimated memory size … day 1 vs day 100 … any options to make it more effective" | 30r |
| "diganoise each inputs; and spend more research"; "work on one by one; make sure every inputs; got it's best output" | all of them |

BUILD:
- **DR22:** an offer at the market price or better never costs reputation (PRD DR22, F2).
- **The auction** (PRD F5, DR15, DR17): "Start bidding" ends the peek; a small sack when the lot would open above 60% of the cash; no grey bid buttons, but a line that says why.
- **Smoothness:** Phases 30d to 30i against the build before them, on the owner's phone.

OUT OF SCOPE: the auction as a scene (30m).

EDGE CASES: HE-4, HE-6, HE-8, IN-1.

TESTS: CODE: DR22 at, above and below the market price over 200 customers; every morning's first bid within ₹500, ₹700, ₹1,000 and ₹2,000; the early start; a second tap in the same place isn't a bid.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` passes, the simulator's reports written again → the output.
2. CODE — with ₹500 or more, the first bid can be made on every one of 1,000 mornings → the test.
3. USER — the peek, winning, past the player's cash, and the godown full, at M and at XL on 316 dp → screenshots.
4. USER — the slider, an offer, the deal card and the auction on the owner's phone: 95% of frames in 33 ms or less → the figures.

ASK FIRST IF: the pace to the shop leaves 30–45 minutes.

DEPENDS ON: Phase 30i. PLAN MODE: No.

PROGRESS:

- **Started 2027-01-02** on branch `phase-30j-living-bazaar`, cut from `main` (`cd121f4`).
- **Smoothness: PASS, about 60 frames a second everywhere.** The owner's phone (vivo V2307, Android 15), release-like copies under another name, removed afterwards; neither of the owner's games was touched. This also answers 30e's check 5 and 30h's check 4.

| Ten seconds of | Phase 30e's build: p95, slowest, frames over 33.4 ms | Phase 30i's build |
|---|---|---|
| Dragging the slider | 17.0 ms, 33.3, 0 | 17.1 ms, 17.4, 0 |
| Dragging it back | 17.1 ms, 33.4, 0 | 17.1 ms, 33.7, 1 |
| An offer and its answer | 17.1 ms, 33.4, 0 | 17.1 ms, 33.5, 1 |
| The deal card, with petals | 17.0 ms, 33.6, 1 | 17.1 ms, 33.3, 0 |
| The auction | 17.1 ms, 99.9, 3 | 17.0 ms, 116.7, 1 |

- **Why the auction's buttons were grey,** over 400 simulated games a style: how often the first bid was more than the player had.

| A player who | Day 2 | Day 5 | Day 9 | Now, every day |
|---|---|---|---|---|
| takes the price they're answered with | 35% | 61% | 74% | 0% from ₹500 up |
| pushes once | 32% | 53% | 64% | 0% from ₹500 up |
| plays carefully | 4–12% | 4–12% | 4–12% | 0% |

- **Built:** everything in BUILD. `AuctionRules.startBidding`, `LotFactory.make` with the cash, `SmallSackTuning`, `BadFaith` with the market price; five English lines. The save's format is unchanged.
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check` | **PASS** | `BUILD SUCCESSFUL`: 1,417 tests, 0 failed, 0 skipped. Every gate of the simulator holds; the shop comes after about 40 minutes of careful play, not 37 |
| 2. The first bid, with ₹500 or more | **PASS** | `F05ASackForEveryPurseTest`: 1,000 mornings each with ₹500, ₹700, ₹1,000 and ₹2,000, and with ₹700 the player wins most of them |
| 3. The screens | **PASS** | `p30j-0` to `p30j-3`: the peek, opened early with a double tap that wasn't a bid, winning, past the cash; `p30j-xl-0` to `-3` at XL on 316 dp. The full godown by its test only |
| 4. Smoothness | **PASS** | The table above |

- **A test that had to change:** the one that accounts for every rupee relied on a careless player going broke. With small sacks they no longer do, so it now empties the purse on purpose every third day, and the loan is tried as before.
- **The small sack's numbers** were chosen from a sweep of 16 sets over seven purses: three items from the eight cheapest kinds; a lot worth under ₹1,300 at the peek interests the rivals 35% less. With ₹700 a player who bids up to what the peek is worth wins most mornings.

---

## Phase 30k — The owner's list, 2 of 9: lettering and colours

STATUS: IN PROGRESS (built; check 3 is the owner's)

GOAL: The game looks elegant and is easy to read: one friendly face for everything people say, pay and tap, and a colour family of its own (F24).

BUILD:
- **Rubik** (SIL OFL 1.1, already on this PC; nothing to download) for speech, prices, buttons and text, with its own ₹, drawn to match since the font has none. Rozha One stays only on the game's name and the chapters' titles. Roboto goes.
- **The colours:** deep plum surfaces, lamp gold for the one main action, rani pink and peacock teal as company, ivory for speech. Every pair measured by `palette.py`.
- The bubble, tags, buttons, cards and the app's icon in the new family.

OUT OF SCOPE: pictures (30l), layout (30m).

EDGE CASES: DV-1, DV-2, CL-1.

TESTS: CODE: every line in every voice fits in the new face; the palette's contrast pairs; the fonts' pins and licences. USER: every screen once at M, and the tightest at XL on 316 dp.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` and `palette.py` pass → the output.
2. USER — ten screens in the new look, at M and XL → screenshots, with DESIGN §10's 16 answers.
3. PRODUCT — the owner says the lettering and the colours suit the game.

DEPENDS ON: Phase 30j. PLAN MODE: No.

PROGRESS:

- **Started and built 2027-01-02** on `phase-30j-living-bazaar`.
- **Built:** everything in BUILD. `docs/design/rupee.py` cuts Rubik down and draws its ₹; the baker, `Face`, `Type` and `DfLabel` follow DESIGN §2.2's new scale; the palette is "Festival evening" (§2.3). The bubble, tags, buttons and cards take their colours from it by role, so no screen names one.
- **Chosen by measuring:** Rubik is 5% wider than Roboto was and its bold 13%. At the old sizes, 7 tests of "every line fits" failed; at the new ones all pass, in every voice, at XL on 316 dp.
- **A test fixed on the way:** `OfferSliderTest` passed only when another test had loaded the game's words first. Every fake screen loads them now, so any order works.
- **The checks:**

| Check | Result | Evidence |
|---|---|---|
| 1. `./gradlew check` and `palette.py` | **PASS** | `BUILD SUCCESSFUL`: 1,416 tests, 0 failed, 0 skipped (one that checked Roboto's figures is gone with Roboto). All of `palette.py`'s pairs reach their minimum |
| 2. Ten screens, M and XL | **PASS** | `p30k-hello`, `-haggle`, `-haggle-dusk`, `-stall`, `-godown`, `-auction`, `-deal`, `-lesson`, `-kanakku`, `-tier` at M; `p30k-xl-haggle`, `-stall`, `-deal`, `-kanakku` at XL on 316 dp |
| 3. The owner's word | open | |

- **DESIGN §10's 16 answers:** yes to all. 2: the seven sizes of Rubik. 3: one gold button a screen. 7: Rozha One is only on the sign. 12: nothing is cut at XL. 16: looked at in a 2 to 4 times zoom, sharp.

---

## Phase 30l — The owner's list, 3 of 9: the studio; items, people and Deepu as pictures

STATUS: NOT STARTED

GOAL: Every item, face and Deepu is a picture with real light on it (F24 AC1 to AC3, AC6, AC7).

BUILD:
- **The studio,** `docs/design/studio/`: our own renderer (a path tracer in a shader, run on this PC's graphics card), its scenes as text, and a script that makes every picture again. Like `sounds.py`, the app's build doesn't need it: the pictures are in git with their pins, and a build step checks and copies them.
- **40 items,** one picture each; **the customers,** men and women of several ages, each in five moods, blinking and talking; **the named people:** three regulars, Murugan, Selvi, Periyappa, Thatha, Amma and Kavya; **Deepu** in six moods.
- The pictures take the places the drawn kits had, loaded off the frame.

OUT OF SCOPE: new layouts (30m).

EDGE CASES: LC-5, DV-4, DV-5.

TESTS: CODE: every item, mood and person has its picture, each matches its pin, and a missing one leaves the words. The size of the release. USER: the item sheet and the face sheet; a lost graphics context.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` passes → the output.
2. USER — the 40 items side by side, and every person in every mood → the two sheets.
3. CODE — the release build's size → the figure, against 30 MB.
4. USER — memory in a haggle on the 2 GB emulator, before and after → the figures.
5. PRODUCT — the owner says the items look real enough.

DEPENDS ON: Phase 30k. PLAN MODE: No.

---

## Phase 30m — The owner's list, 4 of 9: the haggle, the stall and the auction as scenes

STATUS: NOT STARTED

GOAL: The player looks at a bazaar, not at a form (F24).

BUILD:
- **The haggle:** the customer behind the counter, the item on it, a speech bubble, patience as beads, offers that slide across, a customer who walks in and walks off.
- **The stall:** shelves with the real items, the queue's faces, the chapter and its goal as one line.
- **The auction:** the yard, the sack, Murugan and Selvi raising a hand.
- **Places** lit for the hour: morning, day, afternoon, dusk.
- Every number and button in the panel below; no word kept that the picture says.

OUT OF SCOPE: new rules; the evening (30q).

EDGE CASES: DV-1, DV-2, DV-5, DV-8, LC-5, IN-1.

TESTS: CODE: the short screens; XL text; nothing moves at rest; "Remove animations". USER: each scene at M, at XL on 316 dp, in a split screen; smoothness on the owner's phone.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` passes → the output.
2. USER — each scene, in each state of APP-FLOW §1.8, at M and XL → screenshots, with DESIGN §10's 16 answers.
3. USER — 95% of frames in 33 ms or less on the owner's phone → the figures.
4. PRODUCT — the owner says it no longer feels like text.

DEPENDS ON: Phase 30l. PLAN MODE: No.

---

## Phase 30n — The owner's list, 5 of 9: music and the bazaar's own sound

STATUS: NOT STARTED

GOAL: The bazaar can be heard (F27).

BUILD: `docs/design/music.py`, which writes the tunes and plays them on instruments made in code; five tunes, two or three backgrounds, a voice of syllables for each character; music that fades between the parts of the day; Settings → Music and Sound apart; focus, calls and silent mode.

OUT OF SCOPE: spoken lines; anyone else's music.

EDGE CASES: LC-6, AU-1 and the audio cases of EDGE-CASES.

TESTS: CODE: each file's length, loudness and loop; the pins; which tune plays where; the two settings. USER: the sound heard in Android's mixer at each part of the day; a call.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` and `music.py --check` pass → the output.
2. USER — each tune read back from Android's mixer in its place, and none with Music off → the log.
3. PRODUCT — the owner has heard it, and says it fits.

DEPENDS ON: Phase 30m. PLAN MODE: No.

---

## Phase 30o — The owner's list, 6 of 9: the story of Thatha's shop

STATUS: NOT STARTED

GOAL: The player knows where the game starts, why ₹8,000, and where it ends (F25).

BUILD: save format 2 with its migration; the scene player (pictures in layers, slow camera moves, people who blink and talk, captions in the three voices, music in time); the prologue; chapters 1 to 5 and the ending; an entrance for every character; the first day's hints inside the story; Settings → The story so far.

OUT OF SCOPE: film files; voice actors.

EDGE CASES: SV-1, SV-2, LC-1 to LC-3, DV-8, OP-1.

TESTS: CODE: the migration from format 1's fixture; each scene plays once, in order, never over a result owed; a kill in every scene. USER: the prologue and each chapter's scene, in the three voices, with "Remove animations" on, and at XL on 316 dp.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` passes, and format 1's save opens in format 2 → the output.
2. USER — the prologue from a fresh install to the first haggle → a strip of its pictures, and its time.
3. USER — the ending, and the game going on after it → screenshots.
4. PRODUCT — the owner has watched it, and a Hindi speaker has read its Hinglish.

DEPENDS ON: Phase 30n. PLAN MODE: No: the owner's brief is the plan, and every detail is listed for their review.

---

## Phase 30p — The owner's list, 7 of 9: the family, and days that surprise

STATUS: NOT STARTED

GOAL: No two days feel the same, and some are hard (F26).

BUILD: `content/events.json` and its rules; the surprises and the family's part in them; the orders that run for days; each with its scene, its choices and its result; the simulator playing them.

OUT OF SCOPE: real dates, notifications.

EDGE CASES: F11's floor (DR4), DR1, LC-3, IN-1.

TESTS: CODE: every surprise by every choice, each rupee against what the screen said; no dead end over whole simulated games; never the same twice running; a kill on every screen. USER: each scene at M, three at XL on 316 dp.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` passes, and the simulator's gates hold with the surprises on → the output.
2. CODE — over 1,000 games of 20 days: how many days had one, and that none repeated the next day → the figures.
3. USER — every surprise's scene → screenshots.
4. PRODUCT — the owner says the days no longer feel alike.

DEPENDS ON: Phase 30o. PLAN MODE: No.

---

## Phase 30q — The owner's list, 8 of 9: the evening at home

STATUS: NOT STARTED

GOAL: A day ends with a feeling, not a table (F10).

BUILD: the kanakku as a scene at home: the family reacts to the day, the coins go into the pot that is the goal, Deepu is among them; three numbers, and the rest on a tap; a good day, a bad day, a broken-even day, a day with nothing sold, each with its own picture of it.

OUT OF SCOPE: new numbers.

EDGE CASES: DV-1, DV-2, DV-8, CL-2.

TESTS: CODE: every kind of day has its scene; the numbers are the same as before. USER: the four kinds of day, in the three voices, at M and XL.

DONE WHEN (*proposed*):
1. CODE — `./gradlew check` passes → the output.
2. USER — the four evenings → screenshots, with DESIGN §10's 16 answers.
3. PRODUCT — the owner says it has emotion.

DEPENDS ON: Phase 30p. PLAN MODE: No.

---

## Phase 30r — The owner's list, 9 of 9: memory and size, day 1 against day 100

STATUS: NOT STARTED

GOAL: The owner knows what all this costs on a phone, and it costs no more than it must.

BUILD: the download, the installed size, the memory while playing and the saved game: before these phases and after them, on day 1 and on day 100 of a simulated game; then what makes them smaller, done where it costs nothing the player would notice.

DONE WHEN (*proposed*):
1. USER — the four figures, before and after, day 1 and day 100 → the table, and how each was measured.
2. CODE — a save after 100 days stays under a limit that a test holds → the test.
3. PRODUCT — the owner has the answer, and the options that remain.

DEPENDS ON: Phase 30q. PLAN MODE: No.

---

## Phase 31 — The closed test: 14 days, then G2

STATUS: NOT STARTED

GOAL: At least 12 testers stay opted in for 14 days in a row, the bugs they find are fixed with tests, and G2 is decided on Checks 1 and 2.

BUILD:
- **Owner:**
  - invite the testers and check the opted-in count daily (ST-1)
  - send exactly three messages (Q3): on day 0, welcome, how to report, and please don't review (AB-2) or start over (MS-3); on day 8, "please send Share my stats"; on day 14, thanks
  - log feedback by tester number
  - *Added with the owner's yes (2027-01-01, Phase 29a):* the day-0 message also asks anyone with an older or cheap phone to say if the game feels slow or jerky, and where, with the phone's model. No cheap phone was ever measured, so these players are the first to try one (PRD F20 AC3, K48)
- **Agent:** fix each reported bug in its own release, each with a regression test; compute Checks 1–3 from the stats received, with MS-2's rule for missing stats.
- The Hinglish read is already done (Phase 27).

OUT OF SCOPE: New features during the test; asking anyone to play.

EDGE CASES: ST-1, MS-2, MS-3, AB-2.

TESTS: CODE: a regression test for every bug fixed.

READS: PRD §12.2, §12.3 (G2), CR17, Q3; EDGE-CASES ST-1, MS-2, MS-3, AB-2.

DONE WHEN:
1. PRODUCT — at least 12 testers opted in for 14 days in a row → Play Console's tester count on days 1, 7 and 14.
2. PRODUCT — stats came from at least 10 testers, or MS-2's rule was applied; Checks 1–3 computed → the numbers in PRD §12.2.
3. CODE — every bug found has a regression test, and its fix was released → the test names and the release notes.
4. PRODUCT — G2 is decided → PRD §12.3.

ASK FIRST IF: Opted-in testers drop below 12; G2 fails. Its rule: fix the top reason testers stopped, retest once, or stop.

DEPENDS ON: Phase 30a; Phase 2 (the testers).

PLAN MODE: No: fixes are small, each with a test. Plan mode applies again if a fix touches the save or data.

PROGRESS:

## Phase 32 — Production access and the public release

STATUS: NOT STARTED

GOAL: The game is public on Google Play in India, rolled out in stages, with the inbox and the launch email handled.

BUILD:
- **Owner:**
  - apply for production access, answering with specifics (RESEARCH §3 #1)
  - after the review (up to about 7 days), roll out to 20%, then 50%, then 100%, watching Android vitals at each step
  - turn on Play Console's email alerts
- **Agent:**
  - stock replies for the top 5 report reasons (TRD §12)
  - the line "The only official version is on Google Play", on the waitlist page and in the policy (AB-4)
- **The launch email:** sent once, not from the support address, in batches of at most 450, and the list deleted within 30 days (OP-2, H4-18).
- A calendar note for Play's yearly target-API rule (ST-3).

OUT OF SCOPE: Purchases and ads (after G3).

EDGE CASES: OP-2, AB-4, ST-3, AB-6.

TESTS: None new: the release passed Phase 30.

READS: PRD §12.3, CR10, CR12; TRD §10, §12; RESEARCH §3; EDGE-CASES OP-2, AB-4.

DONE WHEN:
1. PRODUCT — production access is granted → a Play Console screenshot.
2. PRODUCT — each stage (20%, 50%, 100%) keeps crashes below 1.09% and ANRs below 0.47% → Android vitals screenshots at each stage.
3. PRODUCT — the launch email went out in batches from a non-support account, and the list's deletion date is set → the owner confirms.
4. PRODUCT — the stock replies exist, and the official-version line is live → the doc and the page.

ASK FIRST IF: Production access is refused; vitals cross Play's bad-behaviour thresholds at any stage. Halt the rollout and forward-fix (OP-1).

DEPENDS ON: Phase 31 (G2 passed).

PLAN MODE: No.

PROGRESS:

---

# After M3 — money, behind gates

## Phase 33 — G3: the first 30 days

STATUS: NOT STARTED

GOAL: Know whether free channels bring players: at least 1,000 installs in the first 30 days, and D7 retention of 10% or more (PRD §12.3). That decides whether purchases follow.

BUILD: Owner: read Play Console's installs and day-7 retention at day 30. Agent: record them, and the decision, in PRD §12.3.

OUT OF SCOPE: New content (a new plan after G3).

EDGE CASES: None.

TESTS: None.

READS: PRD §12.3, §12.4; MONETISATION (the decision).

DONE WHEN:
1. PRODUCT — 30-day installs, D7 retention and the decision are in PRD §12.3 → a Play Console screenshot and the PRD change.

ASK FIRST IF: — (the decision is the owner's).

DEPENDS ON: Phase 32.

PLAN MODE: No.

PROGRESS:

## Phase 34 — Advisers and the merchant account for the first sale

STATUS: NOT STARTED

GOAL: The CA's GST answer (ADV-2) and the lawyer's on seller status (ADV-3) are in hand, and Play Console's merchant account is verified, before any purchase code ships (Q19).

BUILD:
- **Owner:**
  - book both advisers (about ₹1,000–₹7,000 together [A], paid once; Q19 approved it)
  - set up and verify the payments profile; the home address on Play is accepted (H5-12)
  - register for GST if the CA says so, and choose to file returns yourself or pay a service (MONETISATION §3)
- **Agent:** record the answers in MONETISATION and the PRD (CR28).
- **It starts at the public release (Phase 32),** so the answers arrive while G3 runs.

OUT OF SCOPE: Any purchase code.

EDGE CASES: GT-2 (account setup notes).

TESTS: None.

READS: MONETISATION §3, §8; PRD CR28–CR32, Q15, Q19; RESEARCH L-8 to L-10.

DONE WHEN:
1. PRODUCT — ADV-2's and ADV-3's answers are recorded in MONETISATION and PRD CR28 → the doc change.
2. PRODUCT — the merchant account is verified → a Play Console screenshot.
3. PRODUCT — the GST position is settled: registered or not, and how returns are filed → the owner confirms.

ASK FIRST IF: G3 looks like failing by day 15, before paying the advisers; a monthly filing fee would be more than the likely purchase income (MONETISATION §3).

DEPENDS ON: Phase 32.

PLAN MODE: No: no code. It's money and legal, so the owner decides.

PROGRESS:

## Phase 35 — Spike: Play Billing 9

STATUS: NOT STARTED

GOAL: Know how Play Billing 9 behaves on API 24 and 36 with license testers: pending purchases, acknowledgement, restore, and re-locking after a refund (LLD U15).

BUILD (on branch `spike/billing`, thrown away): one test product in Play Console; license testers; the test cards that always approve, always decline, and approve slowly; a refund from order management. Answers go into LLD §10 and TRD §3.3.

OUT OF SCOPE: The real shop (Phases 36–38).

EDGE CASES: MN-2, MN-5.

TESTS: None kept.

READS: MONETISATION §7; TRD §3.3, §5.5; LLD §10 U15.

DONE WHEN:
1. LLD §10's U15 row carries a dated answer with its evidence: screenshots of each test card's flow on API 24 and API 36, and a refunded order's re-lock.

ASK FIRST IF: Play Billing 9 needs a change to the permission allowlist beyond `BILLING` (CR33).

DEPENDS ON: Phases 34 and 33 (G3 passed).

PLAN MODE: No: a spike.

PROGRESS:

## Phase 36 — Purchases 1: billing

STATUS: NOT STARTED

GOAL: A purchase is granted once only when it's paid, acknowledged, restored at every launch, and re-locked after a refund.

BUILD:
- `shop.Entitlements` and `shop.Catalogue`: products are cosmetic only, and granting touches nothing but the owned set (DR36).
- The `BillingPort` and its Play Billing 9 implementation.
- Pending purchases grant nothing until paid (DR38).
- A purchase delivered twice is granted once.
- `BILLING` joins the permission allowlist (CR33).
- PRD §8.5's purchases row and the Data safety plan are updated first (Q18).

OUT OF SCOPE: The shop screen (Phase 37); the pages (Phase 38).

EDGE CASES: MN-2, MN-5, MN-6, GT-2.

TESTS: CODE: `Entitlements`; `Catalogue` grants nothing but looks (H4-8). INTEGRATION: `FakeBilling` scripts: approve, decline, pending then approve, refund, delivered twice. USER: license testers, MONETISATION §7 checks 1–7.

READS: MONETISATION §7; PRD F21, DR36–DR38, CR29–CR33, §8.5; TRD §3.3, §5.5; IDEA H4-8, H4-10.

DONE WHEN:
1. CODE — `./gradlew check` passes → the output, listing the H4-8 test.
2. INTEGRATION — every `FakeBilling` script ends with the right owned set → the test report.
3. USER — MONETISATION §7 checks 1–7 run with license testers on a device → a screenshot of each outcome.
4. PRODUCT — F21 AC4–AC8 → each checked.

ASK FIRST IF: Anything here needs a server; Play's Data safety needs more than §8.5's purchases row (Q18).

DEPENDS ON: Phase 35.

PLAN MODE: Yes: payments.

PROGRESS:

## Phase 37 — Purchases 2: the shop

STATUS: NOT STARTED

GOAL: The shop sells the Dealer Pack and themes at Play's own prices, and a bought theme shows on the stall and on the deal card. The game suggests the shop exactly once, on the first Tier-up card.

BUILD:
- **The shop screen:** a skeleton while products load; the products, with Play's prices; owned items; "Payment pending"; "Can't reach Google Play".
- **Themes** on the stall and the deal card.
- **The "See the shop" link** on the first Tier-up card, once.
- **Buy** is locked until the purchase flow returns (MN-4).
- **The price-literal guard** (H4-9).
- Journey 4 (APP-FLOW §2.4).

OUT OF SCOPE: Paid randomness, discounts, timers or "best value" badges (never; CR5).

EDGE CASES: MN-4, GT-2, MN-6.

TESTS: CODE: the price-literal guard. USER: every shop state; journey 4.

READS: PRD F21; MONETISATION §4, §7; APP-FLOW §1.8 row 24, §2.4; DESIGN §2.7 (Skeleton), §5.

DONE WHEN:
1. CODE — `./gradlew check` passes, with the price-literal guard → the output.
2. USER — the shop loading, with products, with an item owned, with a payment pending, and unable to reach Play; the tier-up link; a theme on the stall and on the deal card → screenshots; all 16 answers yes.
3. USER — journey 4 takes 3 taps → screenshots.
4. PRODUCT — F21 AC1–AC3, AC9, AC10; MONETISATION §7 checks 8–11 → each checked.

ASK FIRST IF: Play's product setup conflicts with DR37 (prices only from Play).

DEPENDS ON: Phase 36.

PLAN MODE: Yes: payments.

PROGRESS:

## Phase 38 — Purchases 3: the refund, terms and grievance pages, and the release

STATUS: NOT STARTED

GOAL: The refund policy (Q20), terms covering purchases, the grievance page and the in-game Help entry are live, and the release with purchases has rolled out.

BUILD:
- **Pages:**
  - terms v2
  - the refund policy, with Q20's terms: Google within 48 hours; ours within 30 days for any reason; at any time if an item doesn't work; money back only through Play
  - the grievance page: a name, a designation and contact details; complaints acknowledged within 48 hours and resolved within a month (CR32)
  - privacy policy v2, with the purchases row (*doc check 12:* v2 is now Phase 30's, which names crash notes, so this one takes the next free number; DONE WHEN 1's "v2" means this one)
- **The game:** a Help entry in Settings that links to them.
- **Play Console:** the product list equals `Catalogue` (H4-8); Data safety updated as Q18 found.
- **Release:** staged, as in Phase 32.

OUT OF SCOPE: Ads.

EDGE CASES: MN-6 (refund wording), ST-2.

TESTS: USER: the Help entry and its pages.

READS: MONETISATION §8; PRD CR28, CR32, Q18, Q20, §8.5; RESEARCH L-7, L-9, L-14.

DONE WHEN:
1. PRODUCT — the terms, refund policy, grievance page and privacy policy v2 are live → the URLs and 360-px screenshots.
2. USER — Settings → Help opens them → screenshots; all 16 answers yes.
3. PRODUCT — Play Console's products equal `Catalogue`, and Data safety matches the build → screenshots (H4-8, H4-17).
4. PRODUCT — MONETISATION §7 check 12; the staged release reaches 100% with vitals under Play's thresholds → screenshots.

ASK FIRST IF: ADV-3 says the grievance page must show a phone number (Q15).

DEPENDS ON: Phase 37; Phase 34 (the advisers' answers).

PLAN MODE: Yes: payments and data statements.

PROGRESS:

## Phase 39 — Spike: the ads SDK before consent

STATUS: NOT STARTED

GOAL: Know whether Google's ads SDK starts anything, or sends anything, before `initialize()` is called (LLD U16). Only if ads are ever built.

BUILD (on branch `spike/ads`, thrown away):
- Add the SDK to a test build; list the providers it merges into the manifest; set its delayed-start flags.
- On a fresh install, launch without tapping an ad, and read `dumpsys netstats` for the app.
- Write the answers into LLD §10 and TRD TD-16.

OUT OF SCOPE: Any shipped ad code.

EDGE CASES: HO-6.

TESTS: None kept.

READS: PRD DR30, CR19–CR27, §8.5 (the ads rows); TRD TD-16, §3.4; EDGE-CASES HO-6.

DONE WHEN:
1. LLD §10's U16 row carries a dated answer with its evidence: the merged manifest's providers, and the network bytes for the app before consent.

ASK FIRST IF: Before starting: the ads SDK is a download, and ads ship only past about 3,000 installs a month (Q19).

DEPENDS ON: Phase 33; installs past about 3,000 a month for two months in a row (Q19).

PLAN MODE: No: a spike.

PROGRESS:

## Phase 40 — Ads 1: the age screen and consent

STATUS: NOT STARTED

GOAL: The first tap on an ad offer asks the year of birth neutrally. Adults then see the consent notice: Allow & watch, or Not now. Anyone under 18, or who doesn't answer, never starts the SDK, and gets Periyappa's tip instead.

BUILD:
- **`ads.AdGate`:** adult, plus consent, plus the current notice version (DR30).
- **`ads.Consent`:**
  - kept on the phone, never backed up (DR35)
  - withdrawn from Settings → Ads & privacy, taking effect at once (DR34)
- **The age screen,** opening with "Ads need an age check first." (CR19). It keeps only adult or minor, and the date.
- **The yearly "minor" re-check.**
- **The gate is read at the tap** (GT-1).

OUT OF SCOPE: The placements (Phase 41); Your data, the policy and notices (Phase 42). Phases 40–42 ship in **one** release (CR25).

EDGE CASES: GT-1, HO-6.

TESTS: CODE: every combination of the gate (IDEA H4-2); consent states (H4-3). INTEGRATION: `FakeAds` records no start for a minor. USER: the age and consent screens.

READS: PRD §6 (later screens: the age screen and consent), DR30, DR34, DR35, CR19, CR20; IDEA H2-2, H2-3, H4-2, H4-3; APP-FLOW §1.4; EDGE-CASES GT-1.

DONE WHEN:
1. CODE — `./gradlew check` passes, covering every combination of the gate → the output.
2. INTEGRATION — a 2010 birth year: `FakeAds` records no start, and the offer becomes Periyappa's tip. Allow, then withdraw: no loads → the test report.
3. USER — the age screen, the consent notice, Ads & privacy, and the tip → screenshots; all 16 answers yes.

ASK FIRST IF: ADV-1 (a privacy lawyer, a paid adviser) hasn't checked the wording by 13 May 2027 (CR26).

DEPENDS ON: Phase 39.

PLAN MODE: Yes: user data, consent, and minors.

PROGRESS:

## Phase 41 — Ads 2: rewarded placements, the cap and AdMob's console

STATUS: NOT STARTED

GOAL: Ads appear only as offers the player taps: an extra peek, or reopening a haggle. There are at most 12 a day, a reward comes only for a completed ad, and the game saves before every ad. AdMob's console blocks what it must.

BUILD:
- **`ads.AdCap`:** 12 a day, kept across clock changes (DR33, MN-3).
- **`ads.RewardNonce`:** a reward once, only for a completed ad; a reward that arrives after its moment has passed is dropped (DR32, HO-5).
- **Save before every ad.**
- **"No ad right now"** after 10 s.
- **The owner, in the AdMob console:** blocks gambling, real-money-game and loan ads; sets the maximum rating to "T"; tries frequency capping (Q17, CR23).
- **Testers' phones are AdMob test devices** (TD-32, MN-1).
- **`checkAdIds`:** non-release builds hold only test IDs (H4-4).

OUT OF SCOPE: Interstitials (never); mediation (never).

EDGE CASES: MN-1, MN-3, HO-5, AB-3.

TESTS: CODE: the 12th ad plays and the 13th is refused, across a clock change (H4-6); rewards (H4-5). INTEGRATION: `FakeAds`: no fill, closed early, killed mid-ad. USER: the offers in each state.

READS: PRD DR31–DR33, CR22–CR24; IDEA H1-6, H1-7, H4-4 to H4-7; MONETISATION §2 (model 2); EDGE-CASES MN-1, MN-3, HO-5, AB-3.

DONE WHEN:
1. CODE — `./gradlew check` passes, with the cap and reward tests and `checkAdIds` → the output.
2. INTEGRATION — killed mid-ad, nothing is granted and nothing is lost; closed early, no reward → the test report, and screenshots from the device.
3. USER — each offer: available, "No ad right now", and capped for the day → screenshots; all 16 answers yes.
4. PRODUCT — the AdMob console's blocked categories and "T" rating (H4-7); testers' phones registered as test devices → screenshots.

ASK FIRST IF: AdMob's console can't block the categories the law requires (X4).

DEPENDS ON: Phase 40.

PLAN MODE: Yes: user data and money.

PROGRESS:

## Phase 42 — Ads 3: Your data, privacy policy v2, the notices, Data safety, and the release

STATUS: NOT STARTED

GOAL: The release with ads ships everything the law and Play require, in the same release as the SDK.

BUILD:
- **Settings → Your data:** everything kept on the phone, with Share and Start over (H2-5).
- **Privacy policy v2** (CR25). *Doc check 12:* v2 is now Phase 30's, which names crash notes, so this one takes the next free number; the title's and DONE WHEN 1's "v2" mean this one.
- **The ads notice** as Tamil and Hindi pages (CR21).
- **`app-ads.txt`** at the site's root.
- **Data safety** declares Google Mobile Ads, and the ad ID becomes "Yes".
- **The permission allowlist** gains `INTERNET`, `ACCESS_NETWORK_STATE` and `AD_ID`.
- **The release:** one release, staged.

OUT OF SCOPE: More ad formats; more countries (CR27).

EDGE CASES: ST-2, HO-6.

TESTS: CODE: the extended allowlist. USER: Your data. PRODUCT: the release checklist.

READS: PRD CR21, CR25–CR27, §8.5; IDEA H2-1, H2-5, H4-17; RESEARCH L-14.

DONE WHEN:
1. PRODUCT — privacy policy v2, the Tamil and Hindi notices and `app-ads.txt` are live → the URLs and screenshots.
2. USER — Your data → screenshots; all 16 answers yes.
3. PRODUCT — the merged manifest, Data safety and PRD §8.5 agree (H4-17), and the staged release reaches 100% with vitals under Play's thresholds → screenshots.

ASK FIRST IF: Anything in the data table must change beyond the ads rows.

DEPENDS ON: Phase 41.

PLAN MODE: Yes: data statements.

PROGRESS:

---

## CURRENT STATE

### Now (2027-01-02, working through the owner's list)

- **Built:** all of v1, F1 to F20, and it works on emulators with Android 7, 9 and 16. Purchases and ads aren't built: they wait for G3.
- **The release:** 0.1.1 (versionCode 3) is built, tagged `v0.1.1-3` and waiting in `releases/0.1.1-3/`. **Nothing newer than the first internal test is on Google Play.** The owner wants to play it first, as a new player, and then ask for improvements.
- **Open phases:**
  - **Phases 30j to 30r,** the owner's list of 2027-01-02, after eight market days on their phone: nine phases, one at a time, on branch `phase-30j-living-bazaar`. The table at the top of Phase 30j says which of their words each phase answers. 30j and 30k are built.
  - **Phases 30e to 30i,** in `main` and on the owner's phone: the effects, the sounds, the lettering, the colour and what Accept does. Measured at about 60 frames a second there. The owner's verdict: still flat, no music, the wrong font for speech, and colours that need an update. Phases 30k to 30q answer it.
  - **Phase 30d,** IN PROGRESS: Deepu, the genie, the owner's first improvement, is built. Left: the owner plays a day with him, and the new Tanglish and Hinglish are read.
  - **Phase 30b,** IN PROGRESS: a first offer that isn't a loss (K54), what you paid while you sell, and Deepu on the shared card are built, with the owner's yes. Left: the owner's words, and release 0.1.2.
  - **Phase 30c,** NOT STARTED: 15 unused methods, and `gradlew` on macOS and Linux.
  - **Phase 30a,** IN PROGRESS: only the owner's Play Console steps are left (`docs/store/release-checklist.md`, Part 2), with 30b's build.
  - **Phase 2,** IN PROGRESS: only the closed testers' Android versions and Google accounts are left.
  - **Phase 31,** the 14-day closed test, follows.
- **For the owner:** the rest of SECURITY §2.4, and Q21 (the repository's licence).

**The final check's verdict (2027-01-02;** the evidence is in FINAL CHECK, below**):**

- **Could someone who has never seen this build, run, test and change it from README.md and docs/ alone? YES, on Windows.** The README was followed word for word in a clean copy. On macOS and Linux it's not verified.
- **Ready for the quality check? NO.** What stands in the way, in order:
  1. Phase 30b: the offer the game suggests can be a loss, and a new player can't tell (K54), and the owner's own improvements aren't known yet. *Since Phase 30d the genie warns about such a price, and since Phase 30b the game no longer suggests it. Release 0.1.2 is left.*
  2. Phase 30c: the unused methods and `gradlew`.
  3. Then this check runs again, this time with the owner's phone connected.

### The record until 2027-01-01

What follows is the history, as it was written at the time. Each phase's PROGRESS has the detail.

**As of 2027-01-01 (Phase 30a begun): G1 is played, and didn't pass: 0 of 5 kept playing (PRD §12.3). The owner chose one rework of the haggle, Phase 12a, then M2 without a second G1. Phases 12 and 12a are DONE and in `main` (PRs #21 and #23). The owner played the rework fresh on the phone: "feels clear now, not random". M2 has begun: Phase 13, saves that survive anything, is DONE and in `main` (PR #24). Doc check 5 is done, accepted by the owner and in `main` (PR #25). Phase 13a, its small refactor, is DONE and in `main` (PR #26). Phase 14, the stall and the day, is DONE and in `main` (PR #27). Phase 15, items, clues and Inspect, is DONE and in `main` (PR #28). Doc check 6 is done, accepted by the owner and in `main` (PR #29): it added Phase 15a, a small refactor before the auction. Phases 15a and 16 are DONE and in `main` (PRs #30, #31). Phase 17, the auction, is DONE and in `main` (PR #32). Doc check 7 is done, accepted by the owner and in `main` (PR #33). Phase 17a, its small refactor with one bug fix, is DONE and in `main` (PR #34). Phase 18, the Reveal, Sort and the godown, is DONE and in `main` (PR #35); its code review's one finding is fixed (PR #36). Phase 19, the kanakku, the goal and the tier-up, is DONE and in `main` (PR #37), and so are its code review's four fixes (PR #39). Doc check 8 is done, accepted by the owner and in `main` (PR #38). Phase 19a, its small refactor with one fix, is DONE and in `main` (PR #40). Phase 20, low cash, the loan and the simulator, is DONE and in `main` (PR #41). The pace to the shop is fixed (K31), and Phase 20a, Today's special, welcome back and regulars, is DONE; both are in `main` (PR #42). Doc check 9 is done, accepted by the owner and in `main` (PR #43). Phase 20b, its small refactor, is DONE and in `main` (PR #44). Phase 21, sharing, and Phase 22, first launch and Settings, are DONE and in `main` (PRs #45 and #46). Doc check 10 is done and in `main` (PR #47). Phase 22a, its small refactor, is DONE and in `main` (PR #48). Phase 23, sound, vibration, back and resume, is DONE: its first half is in `main` (PR #49), and the sounds, the stall's mute and K36's fix came after, in PR #50. Phase 23a, small screens, XL text and animations off, is DONE and in `main` (PRs #51 and #52). Its code review's one finding is fixed (K39), and doc check 11 is done; both are in `main` (PRs #53 and #54). Phase 24, the spike on hand-offs and backups, is DONE and in `main` (PR #55). Phase 25, reports, crash notes, Start over and the backup rules, is DONE and in `main` (PR #56). Phase 26, the haggle's lines in three voices, is DONE (PRs #57, #62 and #63). Phase 27, everyone else's lines, is built and in `main` (PR #58); its last check, the Hinglish native read, waits for the owner. Phase 28, the spike on Android 7.0, is DONE and in `main` (PR #59): the game installs and plays there. Doc check 12 is done. Phase 29, the tuning, and Phase 29a, the speed checks, are DONE and in `main` (PRs #61 and #64). Doc check 13 is done and in `main` (PR #65). Phase 30 is split by the owner, and its first half, safe releases, is in progress. The waitlist test is skipped, by the owner's decision.**

- **Phase 13, saves that survive anything** (its PROGRESS has the detail): a save that can be repaired is repaired (SV-3); the load tries the save, then `bak1`, then `bak2`, behind a loading marker, so a crash while loading starts from the next copy (SV-6); all three damaged go to `broken/` and a new game starts; a newer save blocks, untouched (SV-7); the backups rotate at load when the save changed (SV-8; at each day end from Phase 14); four launch cards (Backup restored, New game started, Welcome back after a restore, and the newer-save block with Update on Play and Write to us); a full phone keeps the last good save and says so. Proved on the emulator only. Two fixes from the XL screenshots: a card's title wraps, and the error banner scrolls with the middle.
- **Phase 12a, the haggle rework** (its PROGRESS has the detail): what an item is worth, in words and rupees, before the player offers; who's here and who's next; a deal against the market price; the goal bar; first-time hints, once each; walk-away prices with a spread, and customers who can walk when played carelessly (DR11a); a one-patience customer's slider next to their price; five plain items beside the lamp.

- **Phase 11, the G1 build** (items 1–9 in its PROGRESS):
  - every customer has their own face, from the visit and their gender, in each mood, drawn off the frame and faded in
  - every texture drawn in code redraws itself after a lost GL context (K15 resolved, LC-5)
  - the offer history keeps the last two rounds under "Earlier offers" when the haggle's middle is full (DV-2's history part)
  - the simulator's habits moved into `logic.game`; the haggle lab, the face sheet, the golden replays' hashes on the phone and the frame time in the dev menu
  - DONE WHEN 1–5 pass: the phone's replay hashes are the JVM's; ten minutes of mixed haggles on the release build with no dead end; F20 AC3 is a p95 of 11.0 ms on `LowEnd_A9`
  - **found:** a week of customers misses the rushed buyer 12% of the time (K16, for Phase 14)
- **Phase 11a, the refactor:** one fixed clock for `core`'s tests (`core.testing.Clocks.SLICE_DAY`), and the guard keeps `HabitMatch`, `HabitTable` and `Habits` in `sim` and tests (DR7). Nothing the player sees changed, so the G1 build stands.
- **Phase 11's code review is fixed and in `main`** (PR #15): replays stop at their first difference instead of crashing the dev menu; a frame that leaves the layout unsettled asks for another; "Earlier offers" survives a rebuilt screen; the dev menu says it shows CPU render time. K18–K20 hold what we live with.
- **Phase 7 is DONE and in `main`** (PR #12). Its three Play checks moved to Phase 30, by the owner's decision.
- **Doc check 3 is done and in `main`** (PR #14). The owner accepted its three proposals (2026-12-13): PRD F2 AC2's wording for "Earlier offers", DV-2's rest in Phase 23, and K16 in Phase 14.

**Built so far:**
- **The planning docs:** PRD, TRD, APP-FLOW, DESIGN, EDGE-CASES, MONETISATION, LLD, and this plan.
- **The empty project:**
  - `logic`, `core`, `android` and `lwjgl3`
  - `./gradlew check` passes; it runs on the Android 16 emulator, and screenshots work (CLAUDE.md)
  - the javac lint is JDK-aware (BR-3), verified on JDK 17 and JDK 21
- **The waitlist page and form stay live** as the launch waitlist: https://rameshkumark24.github.io/bazaar-boss/. The test itself was skipped by the owner (2026-12-14): nothing was posted and no count is taken. A request to be removed goes in the requests log, in the owner's Drive.
- **Phase 4's answers:**
  - back on Android 13+ goes through the launcher's own callback, because libGDX's route stalls when drawing on demand (TD-35)
  - the insets come from Android's `WindowInsets`, not libGDX's
  - drawing on demand works
  - the desktop window works
- **Phase 3's answers:**
  - text is drawn from distance-field atlases baked at build time, one per face (TD-36), because bitmaps baked at build time are either soft or tied to one density
  - all three faces have ₹ and the punctuation the game needs, and Roboto's digits are already tabular
  - Android writes non-Latin digits under Marathi and other locales, as the JDK does, so the locale guard stands (U9)
- **Phase 6, the vertical slice** (branch `phase-6-vertical-slice`):
  - one haggle with the walk-in seller: quick chips, the slider, Offer, Accept, Walk away; the deal result with its verdict, the Lesson, Pause
  - every round saved through one writer per process; resume after a kill or a force-stop lands on the same round; an owed result returns once
  - fonts and icons baked at build time; shapes, shadows and the placeholder face drawn in code; every component in DESIGN's states; XL text on a 316 dp phone reflows
  - the guards: the dependency matrix, catches, class size, Android 7 APIs, the palette, and the merged manifest
- **Phase 8, the words** (branch `phase-8-content-pipeline`, cut from `phase-6-vertical-slice`):
  - every line comes from `content/strings.csv`, in English, Tanglish and Hinglish; the menus are English in every voice (F13)
  - `tools:validateContent` stops a build on a malformed, duplicated or unresolved ID, a missing voice line (release builds), a broken or differing placeholder, a line too long once filled in, a banned word, a line about a customer without its .m/.f pair, a file that isn't UTF-8, an invisible character, or a character the font lacks (TRD TD-39)
  - the dev menu (a long press on the cash, debug builds only) switches the voice and opens the text test
- **Phase 8a, the refactor** (branch `phase-8a-refactor`, cut from `main` at `91f0833`): nothing the player sees changed.
  - the validator and the text test fill lines from one class, `logic.content.LongestFills`
  - the emotional seller's mood-word steps and concession bounds are content; Phase 9's personalities and G1's tuning change content, not code
  - the manifest guard holds `singleTask`, the back callback, `appCategory="game"` and a release that isn't debuggable
  - release builds set libGDX's log level to none (K9: libGDX's GL view still writes two lines)
- **Phase 9, the full haggle** (branch `phase-9-full-haggle`, cut from `main` at `a141079`):
  - five personalities, each its own class, every number in content; buying from sellers and selling to buyers, every price rule mirrored (`haggle.Side`)
  - "Last price?" (firm, once a haggle, its chip greyed) and one call-back (a better price, and the haggle goes on); the rushed buyer never calls back
  - the godown, the customer chain (a buyer half the time when there's stock), bohni on the day's first sale, reputation (+1 a fair deal, −3 lowballing a collector), read only as a customer arrives
  - the screen both ways: "She offers", +10% and +25%, the cards' profit or loss and reputation lines; K8 resolved
  - `sim`: the bot tournament, 7 bots, DR11 holds (the owner's rule: a bot loses where another makes 5% of worth more); golden replays, through real files too; properties over 1,000 seeds
- **Phase 11, faces and the haggle lab** (branch `phase-11-faces-and-lab`, cut from `main` at `0549df6`):
  - `core.art.FaceKit`: a look from the visit's id and gender, five moods; `FaceTextures` draws a customer's faces on a worker and uploads them; `MoodFace` fades and crossfades (100 ms with animations off)
  - `core.art.CanvasTextureData`: every drawn texture is managed and redraws itself after a lost context
  - "Earlier offers" when the haggle's middle is full; a new customer starts at the top of the middle
  - `logic.game`'s `Habit`, `Habits`, `HabitTable`, `HabitMatch` (moved from `sim`, the tournament's report unchanged), `HaggleLab` (only `devtools` may use it, by the guard) and `Replay`
  - `devtools`: the haggle lab, the face sheet, the golden replays' hashes, and the frame time, in a dev menu that scrolls at XL
- **Phase 10's answers** (LLD U12, U18):
  - faces drawn in code are cheap enough on `LowEnd_A9` (8–33 ms each compiled; 1.13 MB for 8), if each customer's faces are drawn when they arrive, on a worker, never mid-haggle
  - the cold start, in a build that isn't debuggable, is 1.0–1.55 s there, inside the 4 s budget
  - **a lost GL context blanks every texture drawn in code** (K15): Phase 11 makes them redraw themselves
  - no headless backend: the screens hold no logic of their own
- **Phase 5's answers:**
  - the save's JSON is fast enough when warm (50 KB encodes at p95 20 ms on `LowEnd_A9`), and longs are exact
  - a commit takes p95 8–20 ms on the emulators
  - **libGDX calls no `dispose()` on a rebuild,** so the writer drains in `pause()`, at most 2 s (TD-38)
  - fixtures install through `run-as` (CLAUDE.md)

**Phase status:**
- **Phases 3, 4, 5, 6, 8, 8a, 9 and 10 are DONE.** Phases 6, 8, 8a and 9 and doc check 2 are in `main` (PRs #7, #8, #9 and #10).
  - Phase 4, and Phase 3 apart from its handoff note, are in `main`.
  - The rest merges on 2026-11-26, at the owner's word: Phase 3's handoff note, the first doc check with its code review, and Phase 5.
- **Phase 1 is CLOSED** (2026-12-14): the owner skipped the waitlist test. **Phase 2 (owner) is IN PROGRESS:** the testers' Android versions, the Hinglish reader and the borrowed phone are left.
- **Phase 6 is DONE** (2026-12-01): every DONE WHEN passes. In `main`.
- **Phase 8 is DONE** (2026-12-01): every DONE WHEN passes. In `main`.
- **Phase 8a is DONE** (2026-12-06): every DONE WHEN passes. In `main` (PR #9).
- **Phase 9 is DONE** (2026-12-06): every DONE WHEN passes. In `main` (PR #10).
- **Phase 10 is DONE** (2026-12-06): its DONE WHEN passes. In `main` (PR #11). Its throwaway code, on `spike/faces`, was deleted on 2026-12-22.
- **Phase 7 is DONE** (2026-12-10). In `main` (PR #12). DONE WHEN 1, 2, 3 and 5 pass, and so does most of 4. The owner moved 4's live page on the phone, 6 and 7 to Phase 30's DONE WHEN 8.
- **Phase 11 is DONE** (2026-12-10) and in `main` (PR #13), with its review fixes (PR #15). DONE WHEN 1–5 pass; the owner moved 6 to Phase 12 (the build on the phone) and Phase 30 (the internal track).
- **Phase 11a is DONE** (2026-12-13) and in `main` (PRs #16 and #18: #16 took only its first commit, and Phase 12's #18 carried the other four). Every DONE WHEN passes.
- **Doc check 4 is done** (2026-12-13, at the owner's request, after Phase 11a) and in `main` (PR #19). The next doc check is due after three more DONE phases, counting from Phase 12.
  - **Its code review is fixed (2026-12-13), on `phase-12-g1`:** thirteen findings. Twelve were stale or missing lines in the docs, now corrected: CURRENT STATE's merge status, the doc-check count, the session count, where the phone's start-up time sits (K6, DV-4, LLD U12), DV-5's idle measurement and its source, and the G1 sheet telling players what's noted and letting them decline. Finding 3 isn't a bug: a dev overlay sits on the stage root, a plain `Group`, where libGDX settles it within its own frame; `RenderOnDemandTest` now proves it. DONE WHEN 1 now reads "a quote, or *declined* if the player prefers", reworded by the owner (2026-12-13).
- **Doc check 3 is done** (2026-12-10) and in `main` (PR #14).
- **Doc check 2 is done,** and in `main` with Phases 6 and 8 (PRs #7 and #8).
  - **Its code review is fixed there (2026-12-06):** ten findings. Eight are fixed, each with a test that failed first. Finding 7 was resolved by rewording DESIGN §2.7, on the owner's word (2026-12-05). Finding 5 isn't a bug today and is K8. A save whose links don't hold is now rejected instead of crashing every launch (K7 until Phase 13's repairs). The validator now asks the haggle rules about each personality, and refuses a pack where nobody sells. Proven on the emulator: the storage-full banner leaving no gap, the pause card's unsaved line (also at XL), "Offer" with nothing in reach, and an unreadable save.
- Every other phase is NOT STARTED.

**Next:**
- **The build started before day 7,** by the owner's decision on 2026-11-25 (PRD Q1). The waitlist test was later skipped (2026-12-14), so its thresholds don't apply.
- **Decided for Phase 6 (the owner, 2026-12-01), all as recommended:** the modal card's actions sit 16 dp from its edges (concentric corners); `info` and `error` joined the icon subset; offers only rise.
- **On the phone, for Phase 6:** haggle, accept, walk away, pause; swipe the game away mid-haggle and reopen it; try XL text.
- **Phase 12 is DONE** (2026-12-14), and in `main` (PR #21). G1, round 1: P1–P5 each stopped before 10 minutes and none asked to continue (0 of 5; it needs 3). They found the haggle random, too easy and unclear on first play. The owner's decision: one rework (Phase 12a), then M2 without a re-test. DONE WHEN 2 passed; DONE WHEN 1 is met short of its detail (no exact minutes or quotes), closed by the owner.
- **Phase 12a is DONE** (2026-12-14) and in `main` (PR #23). **Phase 13 is DONE** (2026-12-14) and in `main` (PR #24); every DONE WHEN passes, on the emulator.
- **Doc check 5 is done** (2026-12-14, after Phases 12, 12a and 13), in `main` (PR #25). The owner accepted all its proposals the same day: Phase 13a (lift the launch out of `BazaarBossGame`); Phase 14 depends on 13a, shows the goal bar and the save's error banner on the stall, accepts the stall between customers as a legal save (K7) and repairs a display slot past the count; K23 keeps `BannerColumn` and the info banner. The next doc check was due after three more DONE phases, counting from Phase 13a: doc check 6, after 13a, 14 and 15.
- **Phase 13a is DONE** (2026-12-14) and in `main` (PR #26): the launch lives in `core.app.Launch`, and `BazaarBossGame` is 265 lines. Nothing on screen changed.
- **Phase 14 is DONE** and in `main` (PR #27). **Phase 15, items, clues and Inspect, is DONE** (2026-12-19) and in `main` (PR #28): 40 items with their clues, fakes fixed at creation, the Inspect screen over the haggle (a clue a look, for a point of patience; HE-12), a found-out fake's scrap value on the haggle and the deal card, DR22's fake half, "Found X of 40" and the items drawn. Proved on the emulator only. The owner decided Q4, Q5, the condition before an Inspect, a fake's price and DR22's fake half on 2026-12-15, all as recommended.
- **On the phone, for Phase 15:** in a haggle, tap Inspect, then Look closer until every clue is found; buy from the smooth talker (the con artist) and look until a clue gives his item away; sell a found-out fake for more than ₹150 and read the reputation line; inspect a one-patience customer's item until he leaves; check "Found X of 40 items" on the stall; try XL text.
- **Doc check 6 is done** (2026-12-19, after Phases 13a, 14 and 15), and in `main` (PR #29). **The owner accepted all of it the same day:** Phase 15a before Phase 16, Gradle 8.14.9's download inside it, the two Phase 15 decisions, buying a found-out fake above its scrap value staying a fair deal (+1; PRD DR22), and no re-plan of M2 yet. The docs now match the code: LLD's folder tree, component count and §3.1 (the stall's commands, built in Phase 14 as `StallCommands` and `StallStep`), TRD §5.2's note on them, PRD F3 and DR11's seven bots, F3's con artist, F8's Q5, APP-FLOW's save-error banner and Q4, EDGE-CASES HE-12's screen half, CLAUDE.md's 289 lines, and K11, K12, K17 and K23. Two decisions made while building Phase 15 are now written down, for the owner's review: finding a fake out doesn't move the customer's walk-away price (PRD F4), and the bot tournament never inspects (LLD DR11). **Accepted:** Phase 15a, a refactor of about one session before Phase 16 (one screen frame for the haggle, Inspect and the stall; the save banner and Pause in one place; HE-12's warning from the view; a known fake in one rule; the writer's answer reaching `Game` once; DR20, DR21 and DR40's tests by name; Gradle 8.14.9, a 137 MB download); Phase 17 depends on it. The next doc check is due after three more DONE phases, counting from 15a.
- **Phase 15a is DONE** (2026-12-22) and in `main` (PR #30). Nothing a player sees changed: the haggle, Inspect and the stall lay out through one frame (`core.ui.ScreenFrame`), with the save's banner in it and the Pause card in `core.haggle.PauseCard`; the view says whether a look ends the haggle (HE-12); one class holds a known fake's rule (`stock.ItemClues`); the writer's answers reach the game once (`core.app.SaveResults`; *the owner, 2026-12-22: the flow tests' stand-in for the writer becomes it, every assertion unchanged*); DR20, DR21 and DR40 have tests named for them; Gradle is 8.14.9. Every DONE WHEN passes, on the emulator. K17 is resolved.
- **Phase 16 is DONE** (2026-12-22) and in `main` (PR #31). LLD U11: on `LowEnd_A9`, the auction holds 30 fps with room in a build that isn't debuggable (between frames p95 19–22 ms, never past 33 ms; the CPU's part 1.6–2.8 ms), the debug build runs near 30 fps (29–38 ms) as an empty screen does there, and a 2 s stall moves the clamped countdown 0.10 s, never to the hammer (HE-5). The borrowed phone was skipped, by the owner. The throwaway scene stays on local `spike/auction`.
- **Phase 17, the auction, is DONE** (2026-12-22) and in `main` (PR #32): rivals in content; `logic.auction` (a lot fixed before the peek, rivals from the peek alone, final bids, a 100 ms tick, leaving free, the estimates after); the auction in the game and the save, paused when it comes back; the auction screen, its cards, and the stall's morning ("Go to the auction" beside "Open the stall"). Every DONE WHEN passes on the emulator; DONE WHEN 2's lot had no bids (a bid kept across a restart is a logic test). The proof found and fixed three things: the restart's Pause card, the countdown below the fold at XL, and the screen with no price tag. K25 (XL) and K26 (the auction's economy) are new.
- **On the phone, for Phase 17:** a morning: Go to the auction; watch the 10-second peek; bid when it opens and see "You lead"; let a rival outbid you; pull the shade down mid-bid and come back to Pause; press back for "Leave the auction?" and Stay; win or lose, read each rival's estimate; Continue to "Next auction: tomorrow morning." Try XL text.
- **Doc check 7 is done** (2026-12-22, after Phases 15a, 16 and 17), and in `main` (PR #33). The code was right wherever it and the docs differed, but for one bug (K27). Corrected: LLD (`kernel.Limits` and `Ids`, never built; what the auction depends on; its classes, commands and commits; 14 components), TRD (the owed auction result, the save's `auction`), PRD F5 and the data table (the saved auction), APP-FLOW ("Leave", not "Skip"), and EDGE-CASES' auction cases, each marked done with its test. Written down for the first time, all from Phase 17: "No sale", a won item's price paid, and a fake looking genuine in the peek. **The owner accepted all four (2026-12-22):**
  - **Phase 17a** comes before Phase 18.
  - **M2's pace:** re-estimated at about 38 sessions, with its scope kept (Milestones; Sessions, below).
  - **The simulator learns the auction in Phase 20,** with a first pass at K26.
  - **The two local spike branches,** `spike/faces` and `spike/auction`, whose phases have merged, are deleted, as "How to use this file" says. Their answers are in LLD U11 and U12.
- **Phase 17a is DONE** (2026-12-22) and in `main` (PR #34). K27 is fixed: a result outranks Pause in the auction, and an auction that opens without focus comes up paused. Every flow extends `core.app.ScreenFlow`, and `core.app.Screens` holds the screens' wiring. Nothing else a player sees changed. New, both low: K28 (the haggle's result over Settings) and K29 (the peek's pictures come a second late).
- **Phase 18, the Reveal, Sort and the godown, is DONE** (2026-12-22) and in `main` (PR #35): a won lot comes out of its gunny bag an item at a time, each saved as it lands; Sort keeps or scraps behind one card; the godown lists everything, with a filter, three orders, both empty states, and Inspect, display and scrap from each item; at 60 items bids and purchases say "Godown full". The buy-to-scrap bot loses on every item, and `check` holds it. K28 is fixed. Every DONE WHEN passes, on the emulator only. The proof found one thing worth knowing: a long list must say what's in view, or every row is drawn on every frame (`core.ui.ListMiddle`).
- **On the phone, for Phase 18:** win a lot and tap **Open the sack**; watch one lot come out by itself, and tap through the next; press back during one. On Sort, inspect an item, mark one, and read the card before scrapping. Open **Godown** from the stall: try a filter and each order, scroll a long list, put something on display and take it off, scrap one. Try XL text, and the phone's "Remove animations".
- **Phase 19, the kanakku, the goal and the tier-up, is DONE** (2026-12-22) and in `main` (PR #37, its review's fixes in PR #39): the day ends on one screen, the best deal first and tomorrow's teaser last, in view over the buttons; a full goal bar turns the stall into a shop, once and free, with 6 display slots; then the goal is finding all 40 items (Q7); a teaser comes true with the next day's first customer; a buyer who finds out a fake costs 1 reputation, with its Lesson (Q5). Every DONE WHEN passes, on the emulator only. The proof found and fixed one bug on every screen: a fling could carry the save's error banner out of sight.
- **On the phone, for Phase 19:** play a day to its last customer and read the kanakku; tap Continue, start the next day, and see whether the teaser came true; sell something at a loss and read its Lesson; sell a smooth talker's item without inspecting it, and look for "a buyer found out"; fill the bar over a few days, tap **Upgrade to a shop**, and swipe the game away while the card shows. Try XL text.
- **Doc check 8 is done** (2026-12-22, after Phases 17a, 18 and 19), and in `main` (PR #38). One real gap: five new screens have no way to Settings (F16 AC1), which Phase 22 now lists. Corrected: APP-FLOW (the haggle's branches hung under "Close for the day"; Inspect opens from Sort too; Q7 is no longer open), PRD §6 (Inspect's and Sort's words), DESIGN (the Reveal stays at its top under an error banner) and CLAUDE.md (a capture on the owner's phone can hold a call's banner). Written down for the first time: a fake whose buyer found out can be the best deal. The data table and the assets table still hold. **The owner accepted all four (2026-12-22):**
  - **Phase 19a** comes before Phase 20, with JUnit 5.14.5's download.
  - **Phase 20 is split in two:** 20, the floor and the simulator; 20a, Today's special, welcome back and regulars.
  - **The gear goes on Sort, the godown and the kanakku,** in Phase 22. The Reveal and an own item go without (PRD F16 AC1).
  - **Phase 19's own choices stay:** 6 slots in the shop, −1 for a found-out fake, the teaser's one exception, and a found-out fake as the best deal.
- **Phase 19a is DONE** (2026-12-22) and in `main` (PR #40). K24 is fixed: a tapped button never stays drawn pressed. What opens what is in `core.app.ScreenLinks`, every flow is made in `core.app.Flows`, and `logic.game.Steps` makes the haggle's and the stall's steps, so `Screens`, `Launch` and `Game` no longer grow with each screen. JUnit is 5.14.5. Nothing else a player sees changed. Every DONE WHEN passes, on the emulator only.
- **Phase 20, the floor, is DONE** (2026-12-22), and in `main` (PR #41): going broke opens three ways out, Periyappa's loan (its terms read first, a fifth of each sale until it's repaid), scrap, or a day of sellers the player can pay; "Periyappa can help" stays while they're broke. The simulator now plays whole market days, auctions included, and finds no dead end in 12,800. The auction's numbers had a first pass (K26). Every DONE WHEN passes, on the emulator only. The proof fixed one thing on every card: too tall for the screen, its lines scroll and its buttons stay. New: K31, the shop comes too late.
- **K31, the pace to the shop, is fixed** (2026-12-23), and in `main` (PR #42), at the owner's request: the shop's target is ₹8,000, not ₹25,000, so a careful player who closes deals has it after about 41 minutes, not 71–95 (*first given as 36, from a small sample*). The simulator now counts minutes of play (`sim.PlayTime`), and `check` fails if that leaves F7's 30–45. The minutes rest on guesses for how long a person takes; Phase 29 checks them.
- **On the phone, for Phase 20:** going broke takes a while in play: buy dear and sell cheap until the cash and the stock are under ₹500 together. Read the card, open the loan's terms and cancel, then take it; sell something and read what went to Periyappa; go broke again and choose **Cheap-seller day**. Win a small lot at the auction and see whether it leaves you a profit. Try XL text.
- **Phase 20a, reasons to come back, is DONE** (2026-12-23), and in `main` (PR #42): each calendar day has one special, a visitor or a themed lot, claimed once; after three days away a cheap starter lot waits, once a return; three regulars open with their last deal, and keep their faces. The phone's date is looked at whenever the game comes back on screen. K20 is resolved: another game shows other faces. Every DONE WHEN passes, on the emulator only.
- **On the phone, for Phase 20a:** in the morning, tap **Today's special** and buy from the visitor, or bid on the lot and press back to read what leaving costs; see it say "back tomorrow". Sell something to a shopper, a trader or a collector, and look for them two days later, by name, with a line about it. Leave the game for three days, or set the phone's date three days ahead, and come back to the starter lot; set the date right again afterwards. Try XL text.
- **Doc check 9 is done** (2026-12-23, after Phases 19a, 20 and 20a), and in `main` (PR #43). In every disagreement the code was right and the document was old:
  - **Corrected:** a special lot is a second auction that day and a special visitor a ninth customer (PRD F5, §7.6; TRD §4.9; LLD §2.4, §6); the PRD and the TRD opened by saying no game existed; planned names that were never built (`TierDef`, `MarketDef`, `MorningView`, `ContentIndex`, `tiers.json`, `fixtures/screens/`); the starter-lot card and the item sheet were in no screen list.
  - **Written down for the first time:** every face comes from the save's `createdAtUtcMs`, so nothing may rewrite it (LLD §5); a special visitor is never a regular (F3); moving the phone's date can bring more than one starter lot, which is accepted (DR28, H5-1).
  - **The data table** gains a name for one field it covered only loosely, when this game began. No new SDK, permission or web view. **The assets table** holds.
  - **Found for later phases:** nothing counts play time yet (Phase 21); K21 had lost its phase (now 23); K32 is new.
  - **The numbers:** M2 has 22 phases, not 20, so it's on its estimate, not ahead of it (the sessions table).
  - **Accepted by the owner (2026-12-23), all as recommended:** Phase 20b comes before Phase 21; and Phase 20a's own choices stay: opening the special uses it up, and each new game shows other faces.
- **Phase 20b is DONE** (2026-12-23), and in `main` (PR #44): `Tuning`, `Strings` and the stall's two classes have room for Phases 21, 22 and 25, and two repeated checks have one home each. Nothing a player sees changed: the same walk on `main` and on this build gives the same screens, pixel for pixel. Every DONE WHEN passes, on the emulator only.
- **On the phone, for Phase 20b:** nothing new to see. Play a day as usual; anything that looks or behaves differently is a bug.
- **Phase 21 is DONE** (2026-12-23), and in `main` (PR #45): Share deal on a sale at a profit, Share my stats in Settings, and play time counted near a tap. Every DONE WHEN passes, on the emulator only (K34).
- **On the phone, for Phase 21:** sell something at a profit, tap **Share deal**, and send it to yourself in WhatsApp: the picture and its words should both arrive. Then the gear, **Share my stats**: read it, share it, and cancel once.
- **Phase 22, first launch and Settings, is DONE** (2026-12-24), and in `main` (PR #46): a new game opens on the voice picker, and one tap starts the first haggle; two sellers without a deal still lead to the stall; Settings has the voice, sound, vibration, the text size and Credits & licences, and a gear leads to it from Sort, the godown and the kanakku; the stall, the first auction and Inspect have their hints. Every DONE WHEN passes, on the emulators only. **The simulator's pace gate had been passing by luck,** on 10 games a player; it plays 300 now, and says 42 minutes (F7 AC5 allows 30–45). New: K35.
- **On the phone, for Phase 22:** uninstall "Bazaar Boss (dev)" and install it again, with a stopwatch: how long until your first offer? Better, hand it to someone who hasn't seen it. Then walk away from the first two sellers and see the stall open anyway. In Settings, change the voice and the text size with a haggle paused, and go back to it. Read Credits & licences once.
- **Doc check 10 is done** (2026-12-24, after Phases 20b, 21 and 22), on `doc-check-10`. In every disagreement the code was right and the document was old:
  - **Corrected:** another voice changes every line at once, not only the next (PRD §7.7); the share cache is cleaned by the art worker (TRD §3.5); planned names that were never built (`MorningView` in TRD §5.2's table, `HandOff` in LLD §4 and its errors table); the first hint's words, and no Share on a purchase (APP-FLOW §2.1); the waitlist test, skipped since 2026-12-14, still decided things in MONETISATION and EDGE-CASES MS-1.
  - **Written down for the first time:** EDGE-CASES §6's five dev switches were never built, and what stands in for each; views' repeated getters aren't copies to extract (LLD §5); the release APK is 1.8 MB, against an estimate of 5–10.
  - **The data table** lists every field the save and the settings keep. No new permission or web view. Its SDK line now counts the 28 libraries that ship; none sends anything. **The assets table** holds.
  - **Code health:** nothing in the wrong layer; no class over 500 lines; every rule built so far has its test; libGDX, AGP, Gradle and JUnit are the newest of their lines, and OSV lists no known vulnerability for any shipped library. Four small repeats become Phase 22a.
  - **Found for later phases:** Phase 23's list didn't name K33 and K35.
- **Phase 22a is DONE** (2026-12-25), on `phase-22a-refactor`: four things that repeated across the screens and the haggle's commands have one home each, before Phase 23 changes every screen. Nothing a player sees changed: 69 screenshots of `main` and of this build, at M and XL, are the same, pixel for pixel. Every DONE WHEN passes, on the emulator only.
- **On the phone, for Phase 22a:** nothing new to see. Play a day as usual; anything that looks or behaves differently is a bug.
- **Doc check 10 and Phase 22a are in `main`** (PRs #47 and #48, 2026-12-25).
- **Decided for Phase 23 (the owner, 2026-12-25), both as recommended:** the sounds come from Kenney's CC0 packs, and the phase is split: 23 for sound, vibration, back, resume and TalkBack; 23a for small screens, XL text and animations off.
- **Phase 23, sound, vibration, back and resume, is DONE** (2026-12-30). Items 1 to 5 are in `main` (PR #49); the sounds, the stall's mute and K36's fix came after, in PR #50. Back does what APP-FLOW §1.7 says in 21 places, and a kill in each comes back to where it was; nine sounds and one short pulse follow their settings; TalkBack says once that it can't read the game yet. K21 and K36 are resolved. Every DONE WHEN passes, on the emulator only, and nobody has listened to the sounds yet.
- **On the phone, for Phase 23:** turn the volume up and play a day: an offer, a deal, a walk-away, an auction, the bag, scrap, closing. Does any sound annoy, or remind you of a casino? Name it, and it's swapped. Then tap mute on the stall, and open the game again: still silent. Feel for one short buzz at a deal, a lot won and the shop, and none with Vibration off. Swipe the game away in the middle of a haggle, and open it.
- **Phase 23a, small screens, XL text and animations off, is DONE** (2026-12-30), and in `main` (PRs #51 and #52): a short screen gets a tighter layout, a window too small to play in says so, one screen and one card fade into the next, and with "Remove animations" on nothing moves. K14, K22, K25, K30, K32 and K33 are resolved. New: K37, K38. The owner keeps what's left of K35, and K38, as they are. On the emulator only.
- **On the phone, for Phase 23a:** play a day, and watch how one screen gives way to the next: too slow, too fast? Then in Android's settings set "Font size" and "Display size" to their largest, and play a haggle, an auction and the stall. Turn on "Remove animations" and see that nothing slides. Put the game in half of a split screen, in the middle of a haggle, and drag the divider back.
- **The code review of Phases 23 and 23a** (2026-12-30) found one bug, fixed on `fix-owed-result-haggle`: after a relaunch at a result, the next customer's haggle ended on a dead screen (K39). **On the phone:** swipe the game away while a deal's result shows, open it, Continue, serve the next customer and finish: you land on the stall.
- **Doc check 11 is done** (2026-12-30, after Phases 22a, 23 and 23a), on `doc-check-11`. In every disagreement the code was right and the document was old:
  - **Corrected:** a save gets a second try before its backup opens (LLD §4, Phase 25's crash notes); what the tests run without a phone, now whole screens (LLD §7.6); the icon list and the release's permissions (TRD §1.2, §1.3); PRD Q15 still made the CA wait for an ad payout, which Q19 ended.
  - **Written down for the first time:** the small-window card has its row in PRD §6, APP-FLOW §1.8 and the coverage check; a flow keeps the last display that attached to it, and what follows from that (LLD §5).
  - **The data table** lists every field the save and the settings keep. No new library or web view; vibration, on the allowlist from the start, is now in the build. **The assets table** lists the nine sounds and every icon.
  - **Code health:** no refactor phase this time. Nothing in the wrong layer, no rule copied out of its class, no new repeats, no method past 50 lines but the build tools' two; 14 classes are past 300 lines (12 at doc check 10; `Screens` and `AuctionMiddle` are new, at 309 and 303) and none past 500. libGDX, AGP, Gradle and JUnit are the newest of their lines, and OSV lists no known vulnerability for any of the 28 shipped libraries.
  - **For later phases:** PRD Q13's phone, with 2–3 GB of memory, was to be borrowed before M2 and wasn't; Phase 29a can't be done without it (*the owner decided otherwise on 2027-01-01*). If Phase 25's cards take `Screens` much further past 300 lines, split it there first.
- **Phase 24, the spike on hand-offs and backups, is DONE** (2026-12-30), on `phase-24-handoffs-spike` (docs only; its code stays on `spike/handoffs`, local). The backup rules work as drafted, in the cloud and phone-to-phone, and a newer version's backup isn't restored into an older build. The report email works as `composeEmail` is built, in Gmail and Thunderbird; the way EDGE-CASES HO-1 had planned would have lost reports (LLD U13, U14). **On the phone:** nothing new to test.
- **Phase 25, reports, crash notes, Start over and the backup rules, is DONE** (2026-12-30) and in `main` (PR #56); its evidence is in its PROGRESS. Its checks pass, on the emulators only. The owner accepted one figure: after Start over nothing of the old game remains, but App info shows 86 kB of user data against a fresh install's 66 kB, which is two empty files. New: K41, K42.
  - **Found and fixed on the way:** at XL text on a narrow phone, a double tap on Start over began the delete. Delete my game now rests for its first second.
- **On the phone, for Phase 25:** Settings → Report a problem → A bug → Send report: does your email app open with everything in it, and the cursor after "What happened:"? Hold a customer's line for half a second. Then Start over, on the dev build only, unless you want to lose the G1 build's game: Cancel once, then delete, and see the voice picker.
- **Phase 26, the haggle's lines in three voices, is DONE** (2026-12-30) and in `main` (PR #57). Checks 1 and 2 pass. The owner's read (2027-01-01) found the Tanglish too bookish; it was rewritten (PR #62, in `main`), and now "sounds right". The Hinglish is rewritten the same way (PR #63, in `main`). Check 3 passed by the owner's word on 2027-01-01: "all 3 good to go".
- **Phase 27, everyone else's lines in three voices, is built** (2026-12-31) and in `main` (PR #58). Checks 1 and 2 pass, on the emulator only. **Check 3 is the owner's:** say when a Hindi speaker has read both Hinglish sheets in `shots/reading/`, and what they'd change (CR18, a release blocker). The sheets are good to go, by the owner's word (2027-01-01). A changed line goes into `content/strings.csv`; `VoicedWordsFitTest`, `HintsFitTest` and `SpeechFitsTest` say if it's too long.
- **On the phone, for Phase 27:** bid at a morning auction and read what Murugan and Selvi say; play until a regular comes back; in Tanglish, read the first hints after Start over.
- **Phase 28, the spike on the oldest Android, is DONE** (2026-12-31) and in `main` (PR #59): the game installs and plays on Android 7.0, debug and release, with no crash (LLD U17). It left K44 and K45, both small; the owner keeps both as they are.
- **Doc check 12 is done** (2026-12-31, after Phases 24 to 28), and in `main` (PR #60). In every disagreement the code was right and the document was old:
  - **Corrected:** Start over also deletes the crash notes and any shared card still waiting, and opens the voice picker at once (PRD F17); which guards are built, and what each checks (TRD §4.11); sharing has been seen on Android 7.0 too (K34).
  - **One number, three policies:** the privacy policy that names crash notes (Phase 30), the purchases' and the ads' were all called "v2", and the number is a permanent web address. v2 is Phase 30's, since it comes first; the others take the next free number.
  - **Written down for the first time:** the report's cards, and holding a line to report it (DESIGN §2.7); the 86 kB after Start over, accepted on 2026-12-30, beside the criterion it answers (PRD F17 AC2).
  - **The data table:** the report email's row now names everything a report can hold. No new field in the save or the settings, and no new library, permission or web view. **The assets table** needs nothing: no new icon, font or sound.
  - **Code health:** no refactor phase this time. Nothing in the wrong layer, no rule copied out of its class, no new repeats. 15 classes are past 300 lines (14 at doc check 11; `SaveWriter` is new, at 329) and none past 500 (the longest is 414). No shipped method is past 50 lines; three in the build tools are, the third being `IdRules.wanted`, at 52 since Phases 26 and 27 added to it: split it when it next grows. libGDX, AGP, Gradle and JUnit are the newest of their lines, and OSV lists no known vulnerability for any of the 28 shipped libraries.
  - **Decided by the owner (2026-12-31), as proposed:** Phase 29 is split. The tuning and Check 3's prediction (its checks 1 and 3, but for F20 AC3) need neither the reads nor a phone, so they start now; the speed checks (check 2 and F20 AC3) are Phase 29a, with the borrowed phone. The dependency on Phase 27 isn't needed for either: a changed line moves no number. Phase 30 still waits for all of them.
- **Phase 29, the tuning, is DONE** (2026-12-31) and in `main` (PR #61): a new game starts with ₹3,000, not ₹2,500, so the simulator's careful player has the shop after about 37 minutes, not 42. Every other number was tried and stays. Check 3's prediction, 37 minutes, is written down (`sim/reports/pace.csv`; PRD §12.2). K26 is resolved. New: K46, nobody's play has been timed.
- **On the phone, for Phase 29:** Settings → Start over, on the dev build only, and see ₹3,000. Then play that game to the shop over a few sittings, and look at Settings → Share my stats: how long did the shop take? (K46)
- **Phase 29a, the speed checks, is DONE** (2027-01-01) and in `main` (PR #64), on the 2 GB emulator and the owner's phone, which the owner accepted in place of a borrowed one. Nothing had to be fixed. A slow chip is still unmeasured (K48): the closed test asks (Phase 31).
- **Doc check 13 is done** (2027-01-01, after Phases 26, 29 and 29a). In every disagreement the code was right and the document was old:
  - **Corrected:** the places that still waited for a borrowed phone (Phase 2's check 6; LLD U5, U6, U11; PRD F20 AC3), and two Hinglish examples the game no longer says (PRD F2 AC7, DESIGN §7).
  - **Written down for the first time:** how to time whole frames, and how to try a save on the owner's phone without touching their game (EDGE-CASES §7). Both lived only in a session's own files; K48 will need the first.
  - **The data table and the assets table** need nothing. Since doc check 12 no shipped Java changed: only words, one tuning number, the simulator and tests.
  - **Code health:** no refactor phase. No new repeats and no method newly past 50 lines; OSV lists no known vulnerability for any of the 28 shipped libraries.
  - **Proposed, for the owner to decide:** split Phase 30. What needs nobody's read could start now: the release rules, the two-release save test, the app icon, and the text of the privacy policy's v2. Everything after it waits for the Hinglish read (CR18) and would be Phase 30a: the listing, every screen and every criterion on the release build, Play's forms, and the closed track. **Decided by the owner (2027-01-01), as proposed.**
- **Phase 27, the rest of the dialogue, is DONE** (2027-01-01), on the owner's word about the Hinglish. **Phase 30, safe releases, the app icon and the privacy text, is DONE** (2027-01-01): the owner is happy with the icon and with the policy's draft. Nothing is uploaded, published or tagged yet.
- **On 2027-01-01:** Phase 30a, the store listing and the closed-test release, is IN PROGRESS. Parts A and B are done (2027-01-01) and in `main` (PRs #66 and #67): the release 0.1.0 (versionCode 2) is built, tagged `v0.1.0-2` and waiting in `releases/0.1.0-2/`; the privacy policy's version 2 and the waitlist page are live. New: K49, fixed, and K50. **The first security audit is done** (docs/SECURITY.md; PR #69), and the file to upload is now 0.1.1 (versionCode 3), tagged `v0.1.1-3`, in `releases/0.1.1-3/`. New: K51 to K53, accepted by the owner. **Waiting for the owner:** the account checks in SECURITY §2.4, and Part C, in Play Console (`docs/store/release-checklist.md`, Part 2), with a screenshot of each form and of the closed track's status (DONE WHEN 4 and 5). Then Phase 31, the closed test.
- **M2's first re-plan, accepted by the owner (2026-12-14; the second is above, under doc check 7):** M1 ran at about 1.4 times its estimate (about 22 sessions against 16, before 12a), so M2 is about 24 sessions, not 17 (Milestones). Its scope stays, except what Phase 12a pulls forward: 4–5 plain items from Phase 15, the first hints from Phase 22 and a goal bar from Phase 19.
- **The owner:** Google's review of the first internal release. Installing from Play and the forms' screenshots wait for Phase 30a.
- **Phase 9's decisions, for the owner's review** (in PRD DR13, DR14, DR22, DR23): "Last price?" is firm, costs no patience and is never better than your own last offer; a call-back's chance falls with the patience used; bad faith is the lowball only; reputation changes when a haggle ends and is read only as a customer arrives.
- **Decided for Phase 9 (the owner, 2026-12-06), all as recommended:** the con artist's stand-in habit until Inspect; the collector buys and sells; bohni is the stall's own first sale; new lines in all three voices. **After the tournament:** a bot loses to a personality when another makes at least 5% of the item's worth more there (PRD DR11); the tough bargainer not punishing creeping in money goes to the haggle lab (K13).
- **On the phone, for Phase 9:** buy a lamp, then sell it to the next buyer (the first sale of the day says "Bohni, boss!"); tap "Last price?" buying and selling, and see it grey out; walk away until someone calls you back, then walk away again; lowball the antique collector (drag the slider to ₹1) and read the Lesson's reputation line; sell with +25% and +10%; try XL text with "Display size" at its largest (K14).
- **Decided after doc check 2 (the owner, 2026-12-02), all as recommended:**
  - Phase 8a, the refactor, as written: it's next, about one session
  - when selling, your price only comes down, the mirror of "offers only rise" (PRD F2); Phase 9 builds it
  - Phase 10's DONE WHEN 1 also names the styles' time and the cold start, in a build that isn't debuggable (K6, TRD TD-40)
  - M1 is re-estimated at about 16 sessions and keeps its scope; M2 is re-planned after G1 (Milestones)
- **Decided for Phase 8 (the owner, 2026-12-01), all as recommended:**
  - the seller calls every player "boss", not "sir", in all three voices (DR24)
  - the sample Tanglish and Hinglish lines get CR4's human read, and the Hinglish ones Q2's native read, before the closed test
  - the Hinglish reader also reviews the Hinglish words in `content/banned/never.txt` (PRD Q2)
  - the `max_len` budgets stay
  - Q8: bohni in v1, as one engine rule and a few lines (PRD F2); throw-ins after G1
- **On the phone, for Phase 8:** long-press the cash (top right) for the dev menu; switch to Tanglish, then Hinglish, and make an offer: the seller's next line and the mood word change voice, the menus stay English. Open the text test and scroll it at XL text.
- **Phase 2 (owner):** the rest of the checklist in Phase 2's PROGRESS.
- **The waitlist page** went live again on 2027-01-01, with K4's colours, and "boss", not "sir", in all three voices.
- **Decided before Phase 6 (the owner, 2026-11-26), all as recommended:**
  - Phase 3's DONE WHEN 1 is reworded. The method is in TD-36, which corrects TD-26, so Phase 3 is DONE.
  - Material Symbols: download it
  - DESIGN §2.2's font sentence stays, matching TD-36
  - the waitlist page's coins: the favicon is `scene-brass`, and the demo's top-bar coin is `text-muted` (K4)
  - DESIGN §10 gains question 16, on text sharpness. Every check that counted 15 answers now counts 16.
  - the merge order: Phase 3's handoff note, the doc check, then Phase 5
- **Decided after Phase 4 (the owner, 2026-11-25):**
  - the offer slider's target stays 32 dp from the screen edges, and is excluded from the back gesture (DESIGN §2.7)
  - Phase 3's downloads are a yes
  - Phases 1 and 4 merge into `main`

**Sessions, used against the estimate:**

| Group | Estimate | Used | Status |
|---|---|---|---|
| Before M1 | 0 build sessions; 7 days | 1: the agent made the form and published the page, at the owner's request | Phase 1 closed: the owner skipped the count (2026-12-14) |
| M1 (Phases 3–12a, with 8a and 11a) | 16, re-estimated 2026-12-02 (was 9) | About 22: Phases 4, 3 and 5, about 5 for Phase 6, 1 for Phase 8, 1 for Phase 8a, about 3 for Phase 9, 1 for Phase 10, about 3 for Phase 7, about 2 for Phase 11, 1 for Phase 11a, and about 2 for Phase 12 | Phases 3–12, 8a and 11a done; G1 didn't pass (0 of 5), and the rework, Phase 12a, is left. About 22 against 16, about 40% over before 12a. M2 is re-estimated to match (Milestones) |
| M2 (Phases 13–29a, with 13a, 15a, 17a, 19a, 20a, 20b, 22a and 23a) | About 38, re-estimated 2026-12-22 (was 24, and 17 before 2026-12-14) | Phase 13: about 3, a rough count (it ran on 2026-12-14 across several usage-limit pauses); Phase 13a: under half a session; Phase 14: about 2, a rough count from its commits (2026-12-14 evening into 12-15; *not recorded at the time, added by doc check 6*); Phase 15: about 4, a rough count (2026-12-15 to 2026-12-19, across several usage-limit pauses); Phase 15a: about 1.5, a rough count (2026-12-19 to 2026-12-22, across usage-limit pauses and the owner's decision on item 5); Phase 16: about 0.5 (2026-12-22); Phase 17: about 2.5, a rough count (2026-12-22, one long session); Phase 17a: about 0.5, a rough count (2026-12-22); Phase 18: about 2, a rough count (2026-12-22, across several usage-limit pauses); Phase 19: about 1.5, a rough count, with Phase 18's review fix (2026-12-22); Phase 19a: about 0.5, a rough count (2026-12-22); Phase 20: about 2, a rough count (2026-12-22, across a usage-limit pause); Phase 20a: about 1.5, a rough count, with K31's fix (2026-12-23); Phase 20b: about 0.5, a rough count (2026-12-23) | About 22.5 for 14 of M2's 22 phases, with 20b: an even share of 38 is about 24, so M2 is on its estimate. With 20a: about 22 for 13, against about 22.5 (*counted again by doc check 9: it said 20 phases, from before 19a and 20a*). With 20: about 20.5 for 12. With 19a: about 18.5 for 11. At doc check 8: about 18 for 10 of the 20. At doc check 7: about 14 for 7 of M2's 19 phases (with 15a), whose even share of 24 is about 8.8: about 1.6 times the estimate. At that pace M2 lands near 38, past the 36 at which a milestone has slipped by half, the plan's signal to re-plan (doc check 6 counted 1.8 times, near 40). The counts are rough, and Phases 13 and 15 were among M2's largest. *The owner, 2026-12-19:* no re-plan yet; re-check at the next doc check, after 15a, 16 and 17. **Re-checked by doc check 7 (2026-12-22):** still about 1.6 times. Counting what's left phase by phase, at what each kind has cost so far, gives about 24 more, so about 38 again. The calendar hasn't slipped the same way: these 14 sessions took nine days (2026-12-14 to 12-22), against the plan's 2.5 sessions a week. *The owner, 2026-12-22:* M2 is about 38 sessions, 17a's one included, and keeps its scope; v1 is then about 70, not 56. **Re-checked by doc check 8 (2026-12-22):** on the estimate, about 18 for half of M2's phases, so no re-plan. Phase 19a adds about one session, kept inside the 38 as 17a's was; Phase 20a adds none, since it's half of Phase 20. **Re-checked by doc check 9 (2026-12-23):** on the estimate, so no re-plan. Phase 20b adds about one, kept inside the 38 as the others were. Phase 21: about one. Phase 22: about 1.5, a rough count, so about 25 for 16 of the 22, against an even share of about 27.5. **Re-checked by doc check 10 (2026-12-24):** on the estimate, so no re-plan. Phase 22a makes 23 phases, and adds about half a session, kept inside the 38. Phase 22a: about half a session, a rough count (2026-12-24 into 12-25, across a usage-limit pause), so about 25.5 for 17 of the 23, against an even share of about 28. Phase 23a, split from 23, makes 24. Phase 23: about 2, a rough count (2026-12-25 to 12-30, across usage-limit pauses), so about 27.5 for 18 of the 24, against an even share of about 28.5. Phase 23a: about 1.5, a rough count (2026-12-30, across a usage-limit pause), so about 29 for 19 of the 24, against an even share of about 30. **Re-checked by doc check 11 (2026-12-30):** on the estimate, so no re-plan. M2 has 25 phases, not 24 (17, and eight with a letter), so an even share of 38 for 19 is about 29. Phase 24: about 1, a rough count (2026-12-30), so about 30 for 20 of the 25, against an even share of about 30. Phases 25 to 27: about 1.5, 1 and 1, rough counts (2026-12-30 and 12-31; *the first two not recorded at the time*), so about 33.5 for 23 of the 25 built, against an even share of about 35. Phase 28: about half a session (2026-12-31), so about 34 for 24 of the 25, against an even share of about 36.5. **Re-checked by doc check 12 (2026-12-31):** on the estimate, so no re-plan. The owner then split Phase 29, so M2 has 26 phases. Phase 29: about 1, a rough count (2026-12-31, across a usage-limit pause), so about 35 for 25 of the 26, against an even share of about 36.5. Both voices' rewrite and Phase 29a: about 1 together, a rough count (2027-01-01), so about 36 for all 26, against 38. **Re-checked by doc check 13 (2027-01-01):** M2 ends on its estimate, with only Phase 27's read left |
| M3 (Phases 30–32, with 30a) | 5 | Phase 30: about 1; Phase 30a's Part A: about 2. Rough counts (2027-01-01) | Phase 30 is done; 30a waits for release day |
| After M3 (33–42) | 4 purchases + 4 ads | 0 | Behind G3 and Q19 |

**Open questions that stop a phase until they're decided:**
- Q16 (Phase 30a): answered No again; the owner reads Play's wording at the upload
- Q3 (Phase 31)
- Q18 (Phase 36)
- Q17 (Phase 41)

---

## FINAL CHECK — 2027-01-02

The finished app read and run as one system, on branch `final-check`. Each claim says how it's known: **RAN** (a command or the app, its result seen), **READ** (in the code), or **NOT VERIFIED**. The verdict is in CURRENT STATE.

### What was checked

| Check | Result | How it's known |
|---|---|---|
| A clone from GitHub builds with nothing of the owner's but the Android SDK's path | **PASS** | RAN, in an empty folder with an empty Gradle home. Without the SDK's path it stops with Gradle's own clear message |
| Compile with warnings as errors, Android Lint, the content and release guards | **PASS** | RAN: `./gradlew check` → `BUILD SUCCESSFUL` in 3 m 22 s, downloads included |
| Every test, three times over | **PASS, none flaky** | RAN: 1,243 tests each time, 0 failed, 0 skipped. With this check's eight new ones: 1,251 (`logic` 575, `core` 396, `tools` 265, `sim` 15) |
| A release build | **PASS** | RAN: unsigned in the clean copy, as it should be there. The signed one is Phase 30a's |
| The core loop on the release app 0.1.1 (3), from a first launch | **PASS** | RAN on the Android 16 emulator: a buy, a sale with the game killed in the middle, a day closed, an auction won, the sack sorted, the stall open again. Every rupee added up and nothing crashed (`shots/fc-01` to `fc-25`) |
| Modules and dependencies point the right way; no rule outside `logic` | **PASS** | RAN: `DependencyRulesTest`. READ |
| No TODO, commented-out code, test account, key or placeholder text | **PASS** | RAN: searches. The only web addresses are Play's listing and our two pages |
| Every line of text and every sound is used | **PASS** | RAN: all 656 IDs and 9 sounds |
| Every feature in PRD §3 and §4 has code a player can reach | **PASS** | READ, and each was seen on the release build in Phase 30a. The table below |
| No code without a feature | **FAIL, small** | RAN: 15 methods nothing calls; deleted in a throwaway copy, everything still compiled. Phase 30c |
| Shipped libraries: 28, credited, no known vulnerability | **PASS** | RAN: `CreditsGuard`; OSV on 2027-01-01. Build-only libraries: K53 |
| The README, followed word for word in a second clean copy | **PASS** on the second try. The first found a fault in the README: the line that names the Android SDK was refused by Android Lint. Fixed, then followed again from a new clone with nothing downloaded: set-up, first build (6 m 48 s), every test, the offline push check, the simulator, the desktop window, and the release build all worked first time. The developer build was installed with `adb`, not `installDebug`, because that command installs on every connected device and one wasn't ours. `assembleRelease` came out signed: the owner's key is found in their home folder, outside the clone | RAN |
| On the owner's phone, as a first-time player | **NOT VERIFIED** | The phone wasn't connected. To do it: plug it in, allow USB debugging, and install `releases/0.1.1-3/android-release.apk` |
| Installed from Google Play | **NOT VERIFIED** | Nothing is uploaded yet: Phase 30a, Part C |
| macOS and Linux | **NOT VERIFIED** | No such computer here. `gradlew` isn't marked executable in git, so a clone there needs `chmod +x gradlew`: Phase 30c |
| Real players | **NOT VERIFIED** | Phase 31 |

### Where each feature lives

| Feature | Rules (`logic`) | Screen (`core`) | How a player gets there |
|---|---|---|---|
| F1 First launch | `NewGame` | `VoicePickerScreen`, `LaunchRouter` | The first launch |
| F2 The haggle | `HaggleRules`, `HaggleCommands` | `HaggleScreen`, `HagglePanel` | Tap a customer on the stall |
| F3 Customers | `Personality`, `Regulars` | `FaceKit` | Every haggle |
| F4 Items, Inspect, fakes | `StockCommands`, `InspectView` | `InspectScreen`, `ItemKit` | Haggle → Inspect |
| F5 Auction, Reveal | `AuctionCommands`, `RevealCommands` | `AuctionScreen`, `RevealScreen`, `SortScreen` | The morning stall → the auction |
| F6 The day, the stall | `StallCommands`, `DayPlanner` | `StallScreen` | The hub of the game |
| F7 Growth | `GoalView`, `DayCommands` | `KanakkuScreen` | The goal bar; the day's end |
| F8 Reputation | `Reputation` | `HaggleScreen`, `KanakkuScreen` | The results; the stall |
| F9 The godown | `Godown`, `StockCommands` | `GodownScreen`, `ItemScreen` | The stall → the godown |
| F10 The kanakku | `KanakkuView`, `DayCommands` | `KanakkuScreen` | Close the stall |
| F11 The floor | `PlayerCommands` | `LowCashCards` | Going broke |
| F12 The deal card | `RecordsCommands` | `Sharing`, `DealCardPicture` | A sale at a profit → Share deal |
| F13 Voices, text, numbers | `IndianNumberFormat` | `Strings`, `SettingsCards` | Settings → Voice, Text size |
| F14 Sound, vibration | — | `GameSounds`, `Cues` | The stall's sound button; Settings |
| F15 Saves, resume, back | `SaveCodec`, `SaveLoader` | `SaveWriter`, `Launch`, `BackDispatcher` | Always on |
| F16 Settings | — | `SettingsScreen` | The gear; Pause |
| F17 Start over | `NewGame` | `StartOver`, `StartOverCards` | Settings |
| F18 Share my stats | `Stats`, `StatsText` | `ShareCards` | Settings |
| F19 Reports, crash notes | — | `Reporting`, `LineReports`, `CrashNotes` | Settings; hold a spoken line |
| F20 Offline, small, light | — | `ManifestGuard` (in `tools`), `RenderOnDemand` | Always on |

The code no player meets is all meant: the dev menu and the haggle lab (debug builds only), the desktop window, the simulator and the build tools.

### What no automated test proves

- **Acceptance criteria:** all 108 have a row in Phase 30a's PROGRESS. Most name the test. These rest on something else:
  - on captures and a person's eye: F1 AC3 and AC4, F9 AC2, F12 AC2, F13 AC5, F14 AC1, F20 AC5
  - on a native reader: F13 AC4
  - on a measurement, in Phase 29a: F20 AC3
  - on Google Play, once it's uploaded: F20 AC2 and AC4
  - on the closed test's players: F7 AC5
- **Rules (PRD §7):** every rule that's built has a test that names it. DR24's tests hold its words (the banned ones, and "boss", never "sir"): that no personality is tied to a community rests on the owner's and the native reader's read. DR30–DR35 and DR37–DR39 are ads, purchases and notifications, which aren't built (Phases 34–42).
- **The three gaps that would have hurt most now have tests:** money, lost work and other people's data (LLD §7.5). None found a bug in the game. Each was first shown to fail: one extra rupee planted in a scrap sale, and one extra roll of the dice planted in resuming, were both caught.

---

## KNOWN ISSUES

Bugs we choose to live with, and security findings left unfixed, go here, so nothing lives only in a chat:

| # | Issue | Severity | Found in | Why we live with it | Revisit when |
|---|---|---|---|---|---|
| K1 | ~~Android Lint warns `MissingApplicationIcon`~~ **Resolved in Phase 30 (2027-01-01):** the game has its icon, and lint finds no issues | — | The empty project (2026-11-24) | — | — |
| K2 | `android/build.gradle`'s natives task copies only the **first** natives jar for each ABI. A second native library would be dropped silently and crash at runtime | Low, latent | Phase 3 (2026-11-25) | libGDX is the only native library, since FreeType stays at build time (TD-36) | A second native library is added: collect every natives jar for the ABI with `findAll`, then copy them in **one** `fs.sync` (`jars.each { from archives.zipTree(it) }`). One `fs.sync` per jar deletes the earlier jars' `.so` files (shown in the code review, 2026-11-25) |
| K3 | libGDX 1.14.2's own back callback (Android 13+) asks for no frame, so back stalls when drawing on demand | Medium, worked around | Phase 4 (2026-11-25) | The launcher's own callback routes back instead (TD-35) | A libGDX release asks for a frame in its callback; then the workaround can go |
| K4 | ~~The waitlist page fills two coins with marigold (`accent`)~~ **Fixed in the source 2026-11-26, on the owner's word:** the favicon is `scene-brass` (#cda448, a coin drawn as illustration) and the demo's top-bar coin is `text-muted` (#b6becb, an icon, DESIGN §2.5). Only the Join button is marigold now | Low | The code review (2026-11-25) | Live since 2027-01-01 | The page's next publish, which needs the owner's word |
| K5 | ~~TRD TD-28 still says the writer is "drained on dispose"~~ **Resolved 2026-11-25:** TRD TD-38 corrects it. Phase 5 found no `dispose()` on a rebuild, and the drain is in `pause()` | — | The code review (2026-11-25) | — | — |
| K6 | A cold start takes about 4 s from the tap to the first screen in the **debug** build on the emulator (window ~2 s, then fonts ~0.2 s, the save ~0.1 s, the styles ~0.4 s, the screen with the face ~1 s, the first frame ~0.3 s). The art drawn in code is the biggest part. TRD §0.4's budget is p95 ≤ 4 s on the test phone. **Measured in Phase 10 (2026-12-06) on `LowEnd_A9`:** 1.0–1.55 s in a build that isn't debuggable, as first installed, and 0.96–1.10 s once compiled, against 1.4–3.1 s for the debug build; the art is now 0.1–0.25 s of it, and the fonts the biggest part (LLD U12). **Measured in Phase 12 (2026-12-13) on the owner's phone** (a vivo V2307, Android 15, 8 GB): the signed release's first launch took 1.03 s (`TotalTime: 1028`); that isn't the cheap phone | Low | Phase 6's close (2026-12-01): the first launch after install, on a freshly booted emulator, took ~14 s before the fixes in Phase 6's closing note | A debug build runs this code interpreted. On `LowEnd_A9` a build that isn't debuggable is well inside the budget, but the emulator runs on the PC's CPU | Phase 29a measures the release build on the phone. If it's over budget: keep the drawn textures in the cache folder between launches, or draw the face after the first frame |
| K7 | ~~A save whose links don't hold is rejected~~ **Resolved in Phase 14, item 4 (2026-12-14):** at the stall, nothing owed and no haggle open is the normal state, and `Invariants` accepts it there; a customer marked haggling with no haggle open, a dangling owed result, and a trading stall with nobody waiting and nothing to show stay refused, and the backups cover them. **Partly resolved in Phase 13 (2026-12-14):** a refused save now falls back to `bak1` and `bak2` before a new game, and `persist.Repairs` raises `nextId` past the highest id. Still refused: a dangling owed result, and a day with nothing owed and no haggle open. Was: A save whose links don't hold is rejected (`persist.Invariants`: ids unique, `nextId` above them, each owed result resolves, a haggle open when nothing is owed), and the slice has no backups yet, so the player gets a new game with "Couldn't read your save". Three of those faults could be repaired instead (SV-3): `nextId` raised past the highest id, a dangling owed result dropped, the next seller served when no haggle is open | Low | The code review's finding 1 (2026-12-05): before the check, such a save crashed at every launch | Only a damaged file with a valid CRC, or a hand-made fixture, gets there. Rejecting it is the safe interim, and it no longer crashes | Phase 14: at the stall, nothing owed and no haggle open is the normal state, so `Invariants` accepts it there. A dangling owed result stays refused, and a backup covers it |
| K8 | ~~An offer off the bazaar grid crashes `HaggleRules.respond`, and `HaggleFlow.startingOffer` can produce one~~ **Resolved in Phase 9 (2026-12-06):** item 2 made `refuseOffer` refuse an off-grid price (`Rejected.OFF_GRID`); item 5 floored `HaggleView`'s buying range to the grid at its source, so the slider and its starting price are always on it (`HaggleFlowTest.theSliderAlwaysStartsOnTheGrid`, DR2's off-grid cash) | — | The code review's finding 5 (2026-12-05) | — | — |
| K9 | A release build still writes two lines to Android’s log, "creating OpenGL ES 2.0 context" and "Returning a GLES 2 context", from libGDX’s `GL2JNIView`, which calls Android’s log directly, past libGDX’s log level. TRD §10 says release builds log nothing | Low | Phase 8a’s proof (2026-12-06), on a build that isn’t debuggable | They carry no data, personal or otherwise, and everything else of libGDX’s and ours is silent | The release build (Phase 30): if code shrinking is turned on, R8 can strip Android’s log calls from release builds (`-assumenosideeffects class android.util.Log`) |
| K10 | ~~No deal is possible with no stock and too little cash~~ **Resolved in Phase 20 (2026-12-22):** when that happens, Periyappa's loan is there, or he adds to the one that's open (PRD DR3), and the simulator includes the state. Was: With no stock and less cash than any seller would take, no deal is possible: every customer is a seller the player can't pay | Low | Phase 9, item 4 (2026-12-06) | Cash only falls by buying, which adds stock, and stock brings buyers half the time; reaching it takes selling at a loss again and again. Walking away always works, and nothing is lost | Phase 20's low cash (DR4's floor: `player.Floor`, Periyappa's loan, a cheap-seller day). Its simulator check, no dead end, must include this state |
| K11 | ~~Buyers ask for items in the godown, since the stall's display doesn't exist yet~~ **Resolved in Phase 14, item 3 (2026-12-14):** buyers ask for an item on display that nobody holds (`stock.Display.forBuyers`, drawn from by `game.Customers`; DR40). *Marked by doc check 6.* | Low, by design until Phase 14 | Phase 9, item 4 (2026-12-06) | `displaySlot` is always null, and the reader refuses anything else | Phase 14's stall: buyers want what's on display (PRD F4), and `VisitFactory.buyer`'s callers pick from the display |
| K12 | ~~Bohni and today's deals reset only at a day's end, and there's no day loop yet~~ **Resolved in Phase 14, item 4 (2026-12-14):** the day ends (`StallCommands.endDay`) and clears its deals after they feed the best deal ever, and each morning resets bohni. *Marked by doc check 6.* Was: Bohni and today's deals reset only at a day's end, and there's no day loop yet, so bohni comes once a game and `day.deals` grows with the session (about 230 bytes a deal in the save) | Low | Phase 9, item 4 (2026-12-06) | About 200 deals in one session would pass TRD §0's 50 KB ceiling for the save; at ~30 s a haggle that's hours of play, longer than any test session so far | Phase 14's day loop clears both at the day's end, after the kanakku |
| K13 | ~~The tough bargainer doesn't punish creeping in money, though F3 pairs them~~ **Resolved in Phase 12a (2026-12-14):** item 3 lowered his asking price to about 25% above his limit, so a −25% opening falls short of it and creeping wears out his patience: `creeper` now closes half its deals with him (`sim/reports/bot-tournament.csv`), with DR8 unchanged. Was: a creeper opens at −25%, already above his walk-away price, then creeps a step a round; when that uses up his patience, DR8 makes him accept the creeper's price, so the creeper does second-best against him in the tournament (−760 bp of worth, against the median −1,611). He still reacts visibly to it (mood and patience: F2 AC9 holds) | Medium, design | Phase 9's bot tournament (2026-12-06) | DR11 still holds: the creeper loses to the con artist by 9,077 bp. The owner chose to leave DR8 as it is for now (2026-12-06) | The haggle lab and G1 (Phases 11–12), where the haggle's feel is tuned with players: for example a lower opening share for him, so −25% is below his line, or creeping costing him more mood than patience. A change to DR8 is a PRD decision |
| K14 | ~~At XL text on a 316 dp screen, the haggle's panel leaves its middle about two lines~~ **Resolved in Phase 23a (2026-12-30):** a short screen gets a tighter layout (DESIGN §6): the three chips on one row, the price beside its caption, Walk away beside Accept. The customer, their mood, patience and whole opening line show above it (`shots/p23a-regular-xl.png`); the price tag is a scroll away, but its price is in the opening line and on Accept. Was: At XL text on a 316 dp screen, Phase 9's third chip ("Last price?") wraps onto a second row, and with a four-digit Accept the three buttons stack, so the panel takes about two thirds of the screen and the haggle's middle (face, speech, tag, offers) shows about two lines and scrolls (`shots/p09-xl-316dp-eight-marks.png`) | Medium | Phase 9's proof (2026-12-06) | Nothing is clipped or overlapping, the slider and Offer stay on screen, and the middle scrolls (DESIGN §6). Only that size and text together | EDGE-CASES DV-2's fix, in **Phase 23a** (it said Phase 12, which is G1's playtest and builds nothing: corrected by doc check 3, accepted by the owner 2026-12-13). For example the chips in one row of smaller targets at that width, or the panel's caption dropped when space is short. *Phase 11 did the history's part: "Earlier offers", and a new customer starts at the top of the middle* |
| K15 | ~~**A lost GL context blanks every texture drawn in code**~~ **Resolved in Phase 11 (2026-12-10):** every drawn texture is a managed `CanvasTextureData` that redraws itself from its recipe when libGDX reloads textures (TRD §4.10). Proven with `--ez dropGlContext true`, Home and back, on `Medium_Phone_API_36.1` and `LowEnd_A9`: libGDX logged `Managed textures/app: { 22 }`, and the face, marks, panels, cards, buttons, tag and slider all came back drawn (`shots/p11-face-after-context-loss.png`, `p11-lowend-after-context-loss*.png`). *As found* (EDGE-CASES LC-5): the face, the patience marks, the panels and cards, the buttons' fills, the tag and the slider come back black or empty and stay so; only the text survives. libGDX reloads only textures it loaded from files, and the art's (TRD TD-40) come from Pixmaps | High when it happens | Phase 10's spike (2026-12-06), forcing the loss on `LowEnd_A9` | It needs a phone that drops the context while the game is paused; the emulators keep it unless told not to. No crash, and the save is untouched: a restart draws everything again | Phase 11, with the face kit (TRD §4.10's performance rules): each drawn texture keeps its inputs (the kit, the mood, the size, the density) and redraws itself when libGDX reloads textures, for example as a managed `TextureData` that redraws its canvas. Tested by forcing the loss as Phase 10 did |
| K16 | ~~A week doesn't always bring all five personalities~~ **Resolved in Phase 14, item 4 (2026-12-14):** `day.DayPlanner` brings every customer type each day (DR40), and `HaggleLabTest` checks 100 seeded weeks through the game: every personality, women and men, every week. Was: **A week doesn't always bring all five personalities** (PRD F3 AC3 [A]). Over 1,000 seeded weeks in the haggle lab (56 customers each, the player taking each price the cash covers), the rushed buyer was missing from 119 (12%). *Phase 12a, item 5:* with six items, 11 of the first 200 weeks miss them, against 22 of 200 with the lamp alone. Women and men came in every week, about half each. The busy shopper is the only rushed buyer and only buys, and a buyer comes only when there's stock, half the time, as one of three buyer types | Medium | Phase 11's haggle lab (2026-12-10) | The customer chain is Phase 9's stand-in for the stall's queue; F3 AC3 is an assumption to check, and the lab now checks it | Phase 14's stall queue, which decides who comes: for example a day that brings each personality at least once a week, or a buyer that sells too. Check it again in the lab (`HaggleLab.week`) |
| K17 | ~~`HaggleScreen` is near the size guard's cap~~ **Resolved in Phase 15a (2026-12-22):** it's 316 lines, once the screen frame (`core.ui.ScreenFrame`) and the Pause card (`core.haggle.PauseCard`) took out its layout and its Pause. Was: `HaggleScreen` is 394 lines (*counted by doc check 6, 2026-12-19*; 449 until Phase 12a moved the middle into `HaggleMiddle`; 416 until Phase 13 moved its banner there too; 402 after Phase 13, 390 after Phase 14 moved the goal bar to the stall) against the size guard's 500 (LLD §4.11). Phase 14's stall and Phase 15's Inspect became screens of their own, so neither grew it much | Low | Doc check 3 (2026-12-10) | The guard fails the build before it grows past the cap, and splitting it now would change the G1 build mid-playtest | Phase 15a's shared screen frame takes its layout out; if the auction or a later phase still needs the room, move the panel (chips, slider, actions) into its own class |
| K18 | ~~The dev menu's render time is the CPU's act and draw only. F20 AC3's whole frame adds the GPU's work and the buffer swap, so Phase 11's p95 of 11.0 ms on `LowEnd_A9` is a lower bound, not the check itself~~ **Resolved (2027-01-01):** Phase 29a measured whole frames, on `LowEnd_A9` and the owner's phone | Medium | Phase 11's code review (2026-12-10), finding 5 | The emulator's GPU is the PC's, so a whole-frame number there wouldn't speak for a cheap phone either. The CPU side was what Phase 10's face costs threatened, and it's well inside | Phase 29a, on the cheap phone: measure whole frames (Perfetto's frame timeline, or the interval between frames while an animation runs) and check F20 AC3 against that |
| K19 | The last customer's five faces stay in memory until the next customer's arrive, about 1 MB, and a lost GL context redraws them too: about 75–150 ms more on `LowEnd_A9`'s resume | Low | Phase 11's code review (2026-12-10), finding 4 | Kept on purpose, so the leaving face can fade out (TRD §4.10). A lost context is rare, and resume redraws everything anyway | Phase 29a, if resume is too slow on the cheap phone: release them once the fade ends (`MoodFace` tells `FaceTextures`) |
| K20 | ~~Every new game shows the same faces in the same order~~ **Resolved in Phase 20a (2026-12-23):** the look mixes in the game's own number, kept in the save, and a regular's comes from who they are, so it lasts (`game.Regulars`; `CustomerChainTest`). Was: Every new game shows the same faces in the same order: a look comes from the visit's id, and every new game counts visits from the same start. The first customer is the walk-in seller in every game (PRD F1), so the first face matching is by design; later visits differ in type, but visit N's face is the same | Low, design | Phase 11's code review (2026-12-10), finding 6 | Within a game every visit has its own face, which is what F3 AC4 and DESIGN §2.7 ask; seeing the repeat takes starting over | Phase 20a, when regulars get lasting looks: mix a per-game salt, kept in the save, into the look seed. A product decision first |
| K21 | ~~A result owed at launch shows over an empty haggle~~ **Resolved in Phase 23 (2026-12-25):** it shows over the stall, with the customers waiting behind it (`haggle.OwedResultCard`; `RelaunchTest`; `shots/p23-relaunch-deal.png`). Was: After a relaunch at a result, the deal or Lesson card shows over an empty stall: the customer, the item and the panel behind it are gone | Low | Phase 12a, item 4 (2026-12-14), on the emulator (`shots/p12a-m-relaunch-at-result.png`) | The card now says what was traded, the price against the market and who's next, so nothing the player needs is hidden; only the scene behind the scrim is bare. Drawing the last customer there would need the finished haggle kept in the save. Phase 13's launch cards ("Backup restored", "Welcome back") show over the same bare stall when the save owes a result card; over a save mid-haggle the stall shows behind them (`shots/p13-card-restored-m.png`, `shots/p13-card-welcome-back-m.png`) | ~~Phase 14~~ The stall has its own screen since Phase 14, but a result owed at launch still opens the haggle over it, so the card shows over the haggle's empty middle. ~~Phase 19~~ It's done, and the card still shows over the haggle's empty middle. **Phase 23,** resume on every screen (*doc check 9*) |
| K22 | ~~At XL text a launch card's date can wrap inside itself~~ **Resolved in Phase 23a (2026-12-30):** a no-break space, baked with the fonts, joins a date and a time to its am or pm (`Dates`; `DatesTest`; `shots/p23a-welcome-back-xl.png`, `p23a-restored-xl.png`). Was: "26 / Nov 2026", "6:59 / pm." The baked atlas has no non-breaking space to hold it together | Low | Phase 13, item 6 (2026-12-14), at XL on 316 dp (`shots/p13-card-welcome-back-xl-316.png`, `shots/p13-card-restored-xl-316.png`) | Wrapped, not clipped: every word still shows, so DESIGN §10 Q12 holds. Needs the non-breaking space in FontBaker's set and in `Dates` | Phase 23a's XL pass |
| K23 | ~~`BannerColumn` and `Banner.Kind.INFO` have no user~~ **Resolved in Phase 14 (2026-12-15):** `StallMiddle` shows the save's error banner in `BannerColumn`, and HE-7's notice is an info banner (*checked by doc check 6*). **Decided by doc check 5 and accepted by the owner (2026-12-14):** keep both. Phase 14's stall shows the save's error banner under its top bar, in `BannerColumn`; the info kind is four lines of DESIGN's Banner (row 10), for the in-game "Restoration done" banner (APP-FLOW §1.6). Was: `BannerColumn` and `Banner.Kind.INFO` have no user in the game since Phase 13: the haggle's banners moved into its scrolling middle, and the launch cards replaced the info banner | Low | Phase 13, item 6 (2026-12-14) | Both are DESIGN's components, tested, and small; a later screen with a pinned banner or a passing note uses them | The next doc check: keep them if a planned screen uses them, otherwise a refactor phase removes them |
| K24 | ~~A button can stay drawn pressed after its tap~~ **Resolved in Phase 19a (2026-12-22):** `GameButton` takes its look from `core.ui.TapListener`, which asks for another frame each time the look is read. *The cause was finer than first written:* libGDX's `Button.draw` does ask, but only after it has drawn, so a look that ended in between stayed. Was: with frames drawn on demand, a button can stay drawn pressed after its tap until something draws again: libGDX keeps a button "visually pressed" for 0.1 s after a click and asks for no frame when that ends (`ClickListener.isVisualPressed`, libGDX 1.14.2). Seen on "Walk away" after a call-back, where nothing else moved, and again in Phase 15 on Inspect's "Back to the haggle" at XL | Low | Phase 14, item 6 (2026-12-15), on the emulator (`shots/p14-k-stale-pressed-before.png`, `-after.png`) | Only the look: the tap was taken and the step shown. The next touch draws it right. The fix is one frame asked for while a button is visually pressed, in `GameButton`, with a test in `RenderOnDemandTest`'s style | Resolved in Phase 19a |
| K25 | ~~At XL text on a 316 dp phone, the auction's middle doesn't hold everything~~ **Resolved in Phase 23a (2026-12-30):** the lot, the price, who leads and the time come first there, the rivals after them with smaller faces (`shots/p23a-auction-peek-xl.png`, `p23a-auction-bidding-xl.png`). Was: At XL text on a 316 dp phone, the auction's middle doesn't hold everything: the peek's items, and in bidding the leader line and the time bar, sit below the fold; the middle scrolls. The price tag and the countdown stay in view, and who leads shows under the rivals' faces and on the bid buttons | Low | Phase 17 (2026-12-22), its XL screenshots | Nothing is clipped (DESIGN §10, 12), and the numbers that decide a bid are in view | Phase 23a, with DV-2's haggle at XL: a smaller face at XL, or the peek's items beside the faces |
| K26 | ~~The auction's economy is untuned~~ **Resolved in Phase 29 (2026-12-31).** Was: lots come cheap (a throwaway run of 1,000 lots: about ₹1,850 with only the rivals bidding, against ₹4,210 of worth), because the rivals' budgets bind before their estimates; and a costly lot can open above both rivals' budgets and a new player's cash, so it goes unsold ("No sale", 12% of lots). Seen on the emulator twice in nine mornings | Medium, tuning | Phase 17 (2026-12-22), item 2's run and the proof | Every number is [A] in TRD's tuning table, and Q9 tunes the economy with the simulator against the 30–45 min pacing | The economy's tuning (Q9): the rivals' budgets against the lots' worth, and an opening bid capped below the lower budget. *A first pass in Phase 20, when the simulator learns the auction; Phase 29 finishes it (doc check 7)* **First pass done (Phase 20, 2026-12-22):** the opening bid is capped and the rivals' numbers set (TRD's tuning table), so every lot sells and small lots leave a new player a profit. Big lots are still the cheapest for their worth (27%), for whoever can pay. **Finished (Phase 29):** richer rivals were tried six ways; the most they lift a big lot is from 27% to 32% of its worth, for about 7 more minutes to the shop. They stay as they are: a big lot is the bargain for whoever saved the cash |
| K27 | ~~A pause while the hammer's save is being written hides the auction's result~~ **Resolved in Phase 17a (2026-12-22):** a result closes Pause, and an auction that opens without focus comes up paused. Was: if the game loses focus or goes to the background while the hammer's own save is being written, Pause stays open over the result: the result card never shows, and after Resume every button on the auction is disabled. Back still goes to the stall, and a restart shows the result, since it's owed (LC-3). Nothing is lost: a won lot is paid for once and in stock. Also, by reading the code and not reproduced: focus lost while the auction is opening isn't kept, so the peek runs under the shade | Medium, rare | Doc check 7 (2026-12-22): a throwaway test on `AuctionFlow` left Pause open over the result | The window is one save, 8–20 ms at p95 on the emulators (LLD §6 row 1), and longer on a slow phone | Phase 17a |
| K28 | ~~A haggle's result can open over Settings~~ **Resolved in Phase 18 (2026-12-22):** `HaggleScreen` holds the card while it's covered, and shows it on the way back. Was: if a haggle's result lands while Settings covers the haggle, its card opens over Settings, and Continue takes Settings away instead of the haggle, which is left with nothing to do until a restart. It needs the game paused while an offer is saving, then Settings tapped before that save lands | Low, very rare | Phase 17a (2026-12-22), by reading the code; reproduced in Phase 18 with a 4 s save | The window is one save, 8–20 ms at p95 on the emulators, and a focus change comes first. A restart shows the result, since it's owed (LC-3) | The next phase that touches `HaggleScreen`: hold its cards back while it's covered, as `AuctionScreen.onTop` does |
| K29 | On the auction's first opening after a launch, the second rival's face and the peek's items are drawn about a second after the screen shows, so the 10-second peek starts with names and no pictures | Low | Phase 17a's proof (2026-12-22): 6 cold starts each on `main`'s build and this one, the same; missing about 0.8 s after the tap, there by about 1.6 s. The debug build on the emulator only | They're drawn on the art worker (TRD §4.10), so no frame waits for them, and each item's name and condition show at once | Phase 29a (2027-01-01): 0.7–0.8 s on the owner's phone too, of a 10 s peek. If a closed-test player on a cheap phone sees names with no pictures for long, hold the peek's clock until they're in |
| K30 | ~~On a very short screen at XL text, "Sold to you" is taller than the screen's space~~ **Resolved in Phase 23a (2026-12-30):** the button is inside the card, and what's between it and the title scrolls, with a bar that says so (`CardList`; `shots/p23a-sold-to-you-xl-498.png`). Was: On a very short screen at XL text, the auction's "Sold to you" card is taller than the screen's space: **Open the sack** hangs a few dp below the card's edge. It can still be tapped | Low | The Phase 18 review fix (2026-12-22), on the emulator made 316 × 498 dp (`shots/p18-review-follow.png`, the first frame) | That size was made up to force a scroll, and none of the test devices is that short. Everything on the card can be read and tapped | Phase 23a, with the other XL layouts (DV-2) |
| K31 | ~~The shop comes too late~~ **Resolved 2026-12-23 (PR #42):** the shop's target is ₹8,000, not ₹25,000, and the simulator counts minutes of play, not only days. Careful players who close deals (`honest`, `last-price-first`, `reader`) have the shop after about 41 minutes, against F7's 30–45 (*first given as 36, from 10 games a player; 300 say 41: Phase 20a*), and `F11Ac4NoDeadEndTest` fails if that changes. Still true: a player who only ever creeps, splits or loses patience takes 60–115 minutes or never gets there, and every minute rests on `sim.PlayTime`'s guesses [A]. Was: In the simulator the players who do best reach it on day 23–31, after 150–205 customers. At 3–5 minutes a day that's about 70–150 minutes, against PRD F7's 30–45. No change to the auction's numbers brought it before day 24: about three buyers a day and the ₹25,000 goal set the pace | Medium, tuning | Phase 20 (2026-12-22), item 2's simulator: `sim/reports/market-days.csv` | Simulated players only play fixed habits, so a person may be faster; no real play time to the shop has been measured yet | ₹3,000 to start makes it about 37 minutes (Phase 29, 2026-12-31). K46 times a person against `sim.PlayTime`; Check 3 compares the testers' play time with the prediction |
| K32 | ~~At XL text on a 316 dp phone, the stall's special and a regular's line need a scroll~~ **Resolved in Phase 23a (2026-12-30):** on a short screen the special and the customers come before the counter, and who the customer is goes over the face, so the longest greeting fits (`shots/p23a-stall-xl.png`, `p23a-regular-xl.png`). Was: At XL text on a 316 dp phone, the stall's Today's special and a regular's opening line sit below the fold, so they need a scroll | Low | Phase 20a's proof (2026-12-23); it was only in the session's report until doc check 9 | Nothing is clipped (DESIGN §10, 12), and both can be reached. Only that size and text together | Phase 23a, with the other XL layouts (DV-2, K14, K22, K25, K30) |
| K33 | ~~At XL text on a 316 dp phone, nothing says the tallest deal result has more below~~ **Resolved in Phase 23a (2026-12-30):** a card that scrolls has a bar down its side (`CardList`, `ModalCardTest`; `shots/p23a-deal-xl.png`). Was: At XL text on a 316 dp phone, the tallest deal result (the loan's line, a hint and Share deal) starts with its hint below the fold, and only an empty gap suggests there's more | Low | Phase 21's proof (2026-12-23; `shots/p21-xl-result.png`) | It scrolls, Continue is always in reach, and the hint is a first-time one | Phase 23a, with K32 |
| K34 | Sharing has been seen only on emulators, on Android 16 and 7.0. The code is the same on every version, but each phone's share sheet is its maker's own | Low | Phase 21 (2026-12-23) | The grant is given both ways an older chooser might need (HO-4) | The owner's phone, now: share a deal to yourself in WhatsApp and look at the picture. Android 7.0: done in Phase 28, where another app opened the picture (LLD U17). Android 9: Phase 29a |
| K35 | ~~On a short screen the haggle's panel leaves little room above it~~ **Fixed in Phase 23a (2026-12-30), but for one size:** on 360 × 640 dp at M text the first hint, the customer, the item and its price tag show together, and the stall's special and first customer need no scroll (`shots/p23a-first-haggle-640.png`, `p23a-stall-640.png`). **Kept, with the owner's yes (2026-12-30):** at XL text on the made-up 316 × 561 dp the middle is about 137 dp, not 28: the customer, mood and patience show, but their opening line and the item need a scroll (`p23a-haggle-xl-561.png`). Was: On a short screen the haggle's panel leaves little room above it. At M text on 360 × 640 dp, the first hint pushes the item and its price tag under the panel until "Got it" or a scroll, and the stall's customers need a scroll too. At XL text on a made-up 316 × 561 dp, the middle is a strip about 28 dp high | Medium: the first is a cheap phone's first screen | Phase 22's proof (2026-12-24), on `LowEnd_A9` (`shots/p22-a9-1-haggle.png`, `p22-a9-xl1.png`). The layout is from Phase 12a; nobody had looked at a new game on that screen | Nothing is clipped, and the first offer needs none of it: −25% is in view | Phase 23a, with the other XL layouts (K30, K32, K33). **Recommended:** on a short screen, show the first hint after the first offer, or let the panel's price row shrink |
| K36 | ~~A kill while the game is loading loses progress~~ **Resolved in Phase 23 (2026-12-25, the owner's yes):** the save is given up only after two launches in a row die loading it (EDGE-CASES SV-6; `SaveFiles.LoadingMarker`, `LoadOrderTest`) | — | Phase 23's TalkBack test, whose quick restarts did it | A save that really does crash the game crashes it once more before the backup opens | — |
| K37 | The slider's area, kept from Android's back gesture during a haggle, stays set after the haggle is gone | Low | Phase 23a's proof (2026-12-30), read from Android in gesture navigation | It does nothing today: the area starts 72 dp in from the edge, and a back swipe starts at the edge | A phase that changes the slider, or gives another screen something to drag |
| K38 | At XL text on a 316 dp phone, a first-time hint fills the haggle's middle until "Got it": the customer is under the panel, or a scroll away | Low | Phase 23a's proof (2026-12-30; `shots/p23a-first-haggle-xl.png`) | Nothing is clipped, the hint is read first and once only, and the panel with the first offer is in view. The words are 7 lines at that size, and moving "Got it" under them saves no height | **Kept, with the owner's yes (2026-12-30).** If a tester trips on it: show the first hint after the first offer at that size (K35's older idea) |
| K39 | ~~After a relaunch at a deal's or a Lesson's result, the next customer's haggle ended on a dead screen~~ **Resolved (2026-12-30), after the code review of Phases 23 and 23a:** the app lets go of the card once the haggle is over (`HaggleFlow.detach`, `ScreenLinks`; `RelaunchTest.afterAnOwedResult_theNextCustomersHaggle_endsAtTheStall`, failing first; `shots/cr23-dead-haggle-before.png`, `-after.png`) | — | The review; it came in with K21's fix in Phase 23 (PR #49), and never reached a tester | Was: no button and no back worked there until the app was killed. Nothing was lost: every deal was saved | — |
| K40 | ~~A setting saved as the wrong type stops the game at every launch (`PreferencesSettings.load`: a `ClassCastException`)~~ **Resolved by the security audit (2027-01-01; SECURITY S-3):** such a value counts as none, and the rest are kept | Low | Phase 24 (2026-12-30): a test file planted `voiceChosen` as text | Nothing writes one: the game saves each setting in one type, and Android doesn't restore a newer version's backup into an older build | A phase that changes a setting's type, or adds one |
| K41 | The report shows our address but has no button to copy it | Low | Phase 25's plan (2026-12-30), left out by the owner's agreement | The address is short, and on screen with the message and again when there's no email app | If a tester can't reach us |
| K42 | The newer-save block's "Write to us" doesn't show the address first, so with Gmail and no account the mail is lost with nothing said, as Phase 24 found for reports | Low | Phase 25's plan (2026-12-30), left out by the owner's agreement | Only a sideloaded old build reaches that card with no update to take. With no email app at all, the address does show | A phase that changes the launch cards |
| K43 | ~~At XL text on a 316 dp phone, a long word in a first-time hint breaks in half~~ **Resolved in Phase 27 (2026-12-31):** the hint says "mosamaana" now, and `VoicedWordsFitTest` measures every voiced word against the narrowest place its kind of line shows in; the old word fails it. Was: At XL text on a 316 dp phone, a long word in a first-time hint breaks in half: "avamaanamaan", "a" in the Tanglish patience hint, whose text shares its row with "Got it" | Low | Phase 26's proof (2026-12-30) | It shows once, and can still be read | Phase 27 writes the hints: measure them there as `SpeechFitsTest` does the haggle's lines |
| K44 | On Android 7.0, in split screen, the "Make the window bigger to play" card can stay faint until the game's half is tapped: Android pauses the half without focus, which stops the card partway through its fade in | Low | Phase 28 (2026-12-31; `shots/p28-49-split.png`, `p28-50-focus.png`). Probably Android 8 and 9 too: from Android 10 both halves stay awake | It can still be read, the game is safely paused, and one tap clears it | **Kept, with the owner's yes (2026-12-31).** A phase that changes the small window: show the card with no fade |
| K45 | On Android 7.0, the privacy and terms pages don't open in a browser that uses the phone's own certificate list: GitHub's certificate comes from Let's Encrypt, whose root Android trusts only from 7.1.1 | Low | Phase 28 (2026-12-31): the image's browser stayed blank, and its log says "Trust anchor for certification path not found" ([Let's Encrypt](https://letsencrypt.org/docs/certificate-compatibility)) | Only Android 7.0 and 7.1, before 7.1.1. Firefox brings its own list; an updated Chrome probably does too, but that isn't checked. Nothing in the game can fix it | **Kept, with the owner's yes (2026-12-31).** If a tester has Android 7.0: open the page in their Chrome. If it fails there, host the pages somewhere else |
| K46 | The 37 minutes rest on guesses for how long a person takes over each step (`sim.PlayTime`): nobody has been timed all the way to the shop. If people take a third longer, the shop comes after about 50 minutes, outside F7's 30–45. *The first real game so far (2027-01-02, an older build, a new player's first 8 days): 11 customers in 21 minutes of play, or 1.9 minutes a customer with everything between them. The prediction has 0.45. One short game with every first-time hint in it, so it changes nothing yet, but it points the slow way.* | Medium | Phase 29 (2026-12-31), split from K31 | Only a person can answer it; the game already counts the minutes, near a tap only (MS-4) | Before the closed test: the owner plays a new game to the shop on the phone, then Settings → Share my stats → the play time to the shop. Far from 27–49 minutes, the middle half of the simulated games: change `PlayTime`, and predict again. Otherwise Check 3 |
| K47 | ~~Some Hinglish lines are bookish, as the Tanglish was: "keemat", "imaandaar sauda", "rasoi", "daraaz", "dheeraj ka phal". Spoken Hinglish keeps more English words~~ **Resolved (2027-01-01):** rewritten to PRD F13's rule | Medium | The Tanglish rewrite (2027-01-01) | The owner spoke of the Tanglish only; the Hinglish hasn't gone to its reader yet | Before the Hindi speaker reads it: rewrite it to PRD F13's rule, if the owner says yes |
| K48 | No phone with a slow chip has run the game. 2 GB of memory is enough (`LowEnd_A9`), but that emulator borrows the PC's processor, so how smooth the haggle, the auction and the Reveal are on a cheap phone is unknown | Medium | Phase 29a (2027-01-01), which the owner closed without a borrowed phone | The game draws only when something moves, and the owner's phone has room to spare: p95 17 ms against 33 | The closed test (Phase 31): the day-0 message asks for it. If a player says it's slow, measure on that model before changing anything |
| K49 | ~~With the stall scrolled down (XL text on a small phone), taking an item off display pulled the page up 250 dp, so a second tap in the same place opened a haggle~~ **Resolved in Phase 30a (2027-01-01):** the stall keeps its place when it's redrawn, as the kanakku and the godown already did (`ScreenFrame.keepScroll`); `ShortScreenTest` holds it | Low | Phase 30a's screens at XL (2027-01-01), on the release build. There since Phase 14 | Fixed | – |
| K50 | With the phone's storage full, at XL text on a 316 dp screen, the "Couldn't save" banner takes the room above the haggle's panel: the customer, their mood and the prices on the buttons show, but their words and the item need a scroll | Low | Phase 30a's screens (2027-01-01; `shots/p30a-storage-full-x3.png`) | It needs a full phone and the largest text together, and the banner goes once a save works | If a tester meets it |
| K51 | An edited save with a correct checksum can crash the game (SECURITY S-4) | Low | The security audit (2027-01-01) | Only the player, or someone holding their unlocked phone, can place one, and a good backup opens after at most three failed launches. Accepted by the owner (2027-01-01) | A save that the game itself wrote does this |
| K52 | On older Androids, an app allowed to draw over others can hide the game while taps reach it (SECURITY S-5) | Low | The security audit (2027-01-01), on Android 7.0; Android 16 drops those taps | Refusing such taps would break the game for players who use a screen dimmer, and there's nothing of value to tap. Accepted by the owner (2027-01-01) | Purchases: a tap could then cost money |
| K53 | Libraries used only to build the game have published vulnerabilities, 12 of the 143 looked up, and Gradle doesn't check downloads against pinned checksums (SECURITY S-6) | Low | The security audit (2027-01-01) | None ships in the app. Accepted by the owner (2027-01-01) | The next update of the Android build tools |
| K54 | The offer the slider starts on can be a loss, and while you sell nothing in the haggle shows what you paid. Selling, over 5,166 simulated sales, it was below what the player paid in 45%, and below the market price in 34%. Buying, over 10,632, it was above the market price in 20%, and in 27% of a new game's first buys. A new player who just taps Offer can lose money, though the hints say to buy below the market price and sell above it | Medium | The final check (2027-01-02), playing the release build as a first-time player; then measured | We don't: fixed in Phase 30b, with the owner's yes. One exception stays, for what a collector loves (its PROGRESS) | Resolved (Phase 30b) |
| K55 | With the largest text on a small phone, Deepu has little room. At XL on a screen 360 dp wide or less, he shows in a haggle with no words, so his warning about a losing price is only his worried look until he's tapped; at L on a short screen about a third of his lines are left out, and beside a price of four digits the warning too; and at XL on 316 dp the stall doesn't show him at all | Low | Phase 30d's screens at XL (2027-01-02), and `GenieCornerFitsTest` | It needs large text and a small screen together. The market price is still on the screen in words, and the hints all show | If a tester with such a phone loses money without knowing why; Phase 30b may fix the cause (K54) |
| K56 | Accept said nothing of what it cost. A beginner who takes whatever price they're answered with ends eight simulated days with ₹1,160 of the ₹3,000 they began with, and nothing at the button said a price was over the market price, or under what they paid | Medium | Phase 30h (2027-01-02), from the first real game and a simulation of beginners | We don't: fixed in Phase 30i, which says it under the price | Resolved (Phase 30i) |

---

## COVERAGE CHECK

### PRD features and their acceptance criteria

| Feature | Criteria → phase |
|---|---|
| F1 First launch, voice picker | AC1–AC5 → 22 |
| F2 The haggle | AC1–AC5, AC10 (buying) → 6 · AC6–AC10 (both directions), AC8 → 9 · AC2 (face) → 11 · AC11–AC13 → 12a |
| F3 Customers | AC1 → 9 (simulator) · AC2 → 20a · AC3 → 11 · AC4 → 26 |
| F4 Items, inspection, fakes | AC1–AC4 → 15 |
| F5 Auction, reveal | AC1–AC5, AC7, AC8 → 17 · AC6, AC9, AC10 → 18 |
| F6 The market day, the stall | AC1–AC3, AC5, AC7, AC8 → 14 · AC4, AC6 → 20a |
| F7 Growth | AC1–AC4 → 19 · AC5 → 29 (prediction) and 31 (measured, Check 3) |
| F8 Reputation | AC1, AC2, AC5 → 9 · AC3, AC4 → 20a |
| F9 The godown | AC1–AC4 → 18 |
| F10 The kanakku | AC1–AC5 → 19 |
| F11 The floor | AC1–AC5 → 20 |
| F12 The deal card | AC1–AC3 → 21 |
| F13 Voices, text, numbers | AC1 → 8 · AC2 → 6 · AC3 → 22, 26 · AC4 → 27 · AC5 (no banknotes) → 21 |
| F14 Sound and haptics | AC1–AC4 → 23 |
| F15 Saves, resume, back | AC1 → 6, 23 · AC2–AC4, AC7 → 13 · AC5 → 25 · AC6 → 14, 23 · AC8 (owed results) → 6, 17, 19, 23 |
| F16 Settings | AC2, AC4 → 7 · AC1–AC4 → 22 |
| F17 Start over | AC1–AC2 → 25 |
| F18 Share my stats | AC1–AC3 → 21 |
| F19 Reports, crash notes | AC1–AC5 → 25 |
| F20 Offline, small, light | AC1 (airplane mode), AC2, AC4, AC5 → 30 (the release build) · AC3 → 11, 29 · AC6 → 28, 29 |
| F21 The shop | AC4–AC8 → 36 · AC1–AC3, AC9, AC10 → 37 |

### APP-FLOW screens

| Screen | Phase |
|---|---|
| 1 Voice picker | 22 |
| 2 Stall: morning, trading, evening, broke | 14; 19, 20 |
| 3 Haggle | 6, 9, 11 |
| 4 Inspect | 15 |
| 5 Auction | 17 |
| 6a Reveal · 6b Sort · 7 Godown | 18 |
| 8 Kanakku | 19 |
| 9 Settings · Credits & licences | 7 (minimal); 22 |
| Deal result · Pause | 6 |
| Tier-up | 19 |
| Low cash | 20 |
| Leave the game? | 14 |
| Leave the auction? | 17 |
| Hints | 22 |
| Share my stats preview | 21 |
| Report a problem · Report this line · Start over | 25 |
| Backup restored · New game started · Newer save · Welcome back | 13; 25 (the restore check) |
| Today's special, on the stall · Welcome back: the starter lot | 20a |
| Window too small | 23a |
| Dev: text test | 8 |
| Dev: haggle lab · face sheet · golden replays | 11 |
| Dev: item sheet | 15 |
| 24 Shop | 37 |
| 25 Ad offers | 41 |
| 26 Age + consent | 40 |
| 35 Ads & privacy · Your data | 40, 42 |
| 11–14, 16, 17, 19, 21, 22, 27, 31 (after-G3 screens) | **Not in this plan:** a new plan after G3 |

### MONETISATION

- **The paywall moment:** one "See the shop" link on the first Tier-up card → Phase 37.
- **Its payment tests** (MONETISATION §7): 1–7 → Phase 36; 8–11 → Phase 37; 12 → Phase 38.
- **The refund terms** (Q20) → Phase 38.
- **The advisers and the merchant account** → Phase 34.
- **The ads model,** only past ~3,000 installs a month → Phases 39–42.

### DESIGN

| Rule | Phase |
|---|---|
| Components 1–4, 6–10 (Button, chip, slider, price tag, speech line, meter, panel, modal card, banner) | 6 |
| Component 5, the face | 11 |
| Components 11–12 (list row, empty state) | 18 |
| Component 13, the skeleton | 37 |
| Scales and palette | 6, with the palette guard |
| Motion: transitions | 6, 23a |
| Motion: the Reveal | 18 |
| Motion: reduced | 11, 18, 23a |
| The five states | Every phase's USER check |
| Accessibility: XL on 316 dp | Every USER check |
| Accessibility: TalkBack's announcement | 23 |
| Words | 8 (validator), 26–27 |
| Assets: fonts | 3, 6 |
| Assets: icons | 6 |
| Assets: sounds | 23 |
| Assets: app icon, store images | 30 |
| §10, the visual checklist | Every USER check |

### The top ten edge cases (EDGE-CASES' ranking)

| Rank | Case | Phase |
|---|---|---|
| 1 | SV-1 | 6, 30 |
| 2 | DV-1 | 3, 6 |
| 3 | LC-3 | 6, 9, 17, 19, 23 |
| 4 | LC-2 | 5, 6 |
| 5 | IN-1 | 6 |
| 6 | HE-1 | 6, 9 |
| 7 | DV-2 | 11, 23a |
| 8 | MS-2 | 21, 31 |
| 9 | ST-1 | 2, 31 |
| 10 | MN-1 | 41 |

### The unknowns in LLD §10

| Unknown | Phase |
|---|---|
| U3, U9 | 3 |
| U1, U2, U4, U19 | 4 |
| U5–U8 | 5 |
| U12, U18 | 10 |
| U10 | 12 (G1) |
| U11 | 16 |
| U13, U14 | 24 |
| U17 | 28 |
| U15 | 35 |
| U16 | 39 |

### Gaps: what this plan doesn't build

- **After-G3 content:**
  - restoration and its timers (H4-14); assistants; offline income
  - more cities and seasons; collections and the Dealer's Guide; upgrades
  - rival bluffing; godown auctions; notifications (DR39)

  PRD §5 puts them after G3. They need their own plan then.
- **Cloud save and achievements:** blocked until the data table is redone (PRD §5).
- **Scripted journeys with Maestro:** they wait for your yes. Until then, USER checks run on `adb` and taps by hand.
- **Q10** (native-script menus) and **Q11** (the old engine's code) need no phase: the answers are "no" and "write it fresh".

Every PRD feature, every v1 screen, the paywall and its tests, the DESIGN rules, the top ten edge cases and every LLD unknown land in a named phase.
