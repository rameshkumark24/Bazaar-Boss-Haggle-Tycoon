# Security

The threat model, then each audit under its date and scope. `/audit` adds to this file. Findings are marked, never deleted.

This repository is public, so findings say what was wrong and how it's closed, not how to repeat the attack.

**Statuses:** OPEN · FIXED (the attack was run again after the fix, and failed) · ACCEPTED (by the owner, with the reason; also in BUILD-PLAN's KNOWN ISSUES).

## 1. Threat model

The game is offline and single-player. It has no server, no account, no internet permission and no real money (PRD §8.5). Most of what an attacker usually wants isn't there.

**What is at stake**

| What | Why it matters |
|---|---|
| The player's trust in the name and icon | Another app could pass itself off as the game to ask for a password |
| The player's progress | The only copy is on their phone, and in their own Google backup |
| What a player sends us: a report, a shared card, their stats | It must hold only what they saw and chose to send |
| The owner's accounts (Google Play, GitHub, the contact mailbox) and the upload key | Whoever holds them can publish an update to every player |
| The waitlist's and testers' email addresses | The only personal data we hold; none of it is in the app |

**Who would attack, and what they'd want**

| Attacker | Wants | How likely |
|---|---|---|
| Someone after the owner's accounts | To publish as us. The contact address is public, so phishing is the realistic way in | The most serious |
| Another app on the player's phone | To borrow the game's look, or to disturb it | Real on older Androids |
| A copycat | The game under another name | Likely if it does well; the signing key stops an update, not a copy |
| The player, editing their own save | More game money | Certain, and harmless: it's their own game (PRD H5-1) |

**Categories that don't apply in v1, and why**

- **Authorization between users:** there are no users, IDs or endpoints.
- **Transport:** the app can't open a connection. It has no internet permission, and the running process was refused a socket.
- **Uploads:** the game accepts no file from anyone.
- **Server cost:** there's no server to run up a bill on.

**Categories added for this app:** other apps on the phone, damaged or edited saves, the release and its keys, the public repository, and the owner's accounts.

When purchases or ads arrive (docs/MONETISATION.md), this model has to be written again first.

## 2. Audit of 2027-01-01 — FULL

Everything built so far, attacked on the signed release build, 0.1.0 (2), and then on the fixed build. It ran on the project's own emulators: Android 7.0, 9 and 16. Nothing was run against Google Play, GitHub Pages, the waitlist form or the owner's phone.

### 2.1 Findings, by how exploitable they really are

| # | Finding | Severity | Status |
|---|---|---|---|
| S-1 | **Another app could show its own page where the player expects the game.** The launcher had Android's default task affinity, which any app can name as its own. Confirmed on Android 7.0 and 9. Android 16 already blocks it | Medium | FIXED |
| S-2 | **Another app could crash the game by opening it in unusual ways.** Two causes: `BazaarBossGame.resume()` ran before the game was made, and Android tripped over data attached to the request that opened the game. Confirmed on Android 7.0, 9 and 16. No save was harmed | Low | FIXED |
| S-3 | **A settings file with a value of the wrong type stopped every launch** (K40). Nothing in the game writes one | Low | FIXED |
| S-4 | **An edited save with a correct checksum can crash the game** (K51). Only the player, or someone holding their unlocked phone, can place one. With a good backup, the game recovered after at most three failed launches | Low | ACCEPTED (the owner, 2027-01-01): it's the player's own game, and the backup brings it back |
| S-5 | **On older Androids, an app allowed to draw over others can hide the game while taps reach it** (K52). Confirmed on Android 7.0. Android 16 drops those taps | Low | ACCEPTED (the owner, 2027-01-01): refusing those taps would break the game for players who use a screen dimmer, and nothing of value can be tapped. Look again before purchases |
| S-6 | **Libraries used only to build the game have published vulnerabilities** (K53): 12 of the 143 looked up. None ships in the app. Gradle doesn't check downloaded libraries against pinned checksums either | Low | ACCEPTED (the owner, 2027-01-01): none reaches a player. Look again at the next update of the build tools |
| S-7 | **The owner's accounts are the most valuable target,** and the contact address, also used for commits, is public | High if it happened; not testable here | OPEN, in part: the owner says 2-step verification is on (2027-01-02, and 2026-12-07 in Phase 2). The rest of §2.4 isn't reported yet |

### 2.2 The fixes, and the attacks run again

| # | Fix | The attack again |
|---|---|---|
| S-1 | `android:taskAffinity=""` on the launcher. `ManifestGuard` fails the build without it | Two variants on Android 7.0, 9 and 16: the game itself was in front each time. The icon, a second copy, the browser and the share sheet still return to the one running game |
| S-2 | `resume()` and `dispose()` wait until the game exists. The launcher drops whatever is attached to the request that opened it; the debug build keeps only its two dev switches | Five random sequences of 60 requests on Android 7.0 and on Android 9, and two sequences in four runs on Android 16: no crash. The save was byte-identical where it could be read (7.0 and 9) |
| S-3 | `PreferencesSettings.load` counts a value of the wrong type as none, and keeps the rest | The same file on Android 7.0: the released build crashed on three launches out of three, the fixed one on none, and it kept the good setting |

The first fix for S-2 stopped only the first cause. Running the attack again showed the second.

**These fixes are in 0.1.1 (versionCode 3),** tagged `v0.1.1-3` the same day. 0.1.0 (2) lacks them, and isn't to be uploaded.

### 2.3 Checked

| Category | Result |
|---|---|
| Secrets in the repository and its whole history | Nothing found: 3,000 file versions, and 358 commits and tags |
| Secrets in the release app | Nothing found. Its web addresses are only Play, our two pages and licences |
| Permissions | Vibration, and AndroidX's own private one. No internet |
| Files on the phone | Private to the app. Another app was refused every file, by every path tried |
| The app-switcher picture | Nothing sensitive is ever on screen, so nothing is hidden |
| Backup | Held the save and its backup. A planted crash note and a broken save stayed out |
| Sharing | The chosen app could read that one picture, which has no metadata, and its caption. Nothing else |
| A problem report | A test app received exactly the lines the player had been shown. The crash note is left out unless they add it |
| Deep links | None. The only way in is the icon |
| Oversized and deeply nested saves | Refused, and the backup opened at the first launch |
| Shipped libraries | 28, with no known vulnerability (OSV, 2027-01-01) |
| The build tool itself | Gradle's wrapper and distribution match the published checksums |
| The website | HTTPS only, no cookies, no third-party scripts. GitHub Pages can't send a content security policy header |
| The upload key's folder | Only the owner's account and Windows itself can open it. The key and its passwords were never opened |

**Not covered:** edited saves with more than one change at a time, Androids other than these three, real phones, and the Play-signed build, which doesn't exist yet.

### 2.4 For the owner to look up

1. ~~Google and GitHub accounts: 2-step verification on~~ (the owner, 2027-01-02), with a passkey if possible. The same for the recovery email's account.
2. Play Console → Users and permissions: nobody else listed.
3. The waitlist form: "View results summary" off, and its sheet shared with nobody.
4. GitHub: a rule on `main` that blocks force pushes and deletion.
5. To decide: a separate mailbox for the game's public contact address.
