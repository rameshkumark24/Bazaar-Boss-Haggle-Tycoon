# The release checklist

For every upload to Google Play (IDEA H4-17; TRD §10). Part 1 is read from the build, never from memory. Part 2 needs the owner's login.

**This release:** 0.1.1 (versionCode 3), the first closed test. Part 1 was run on 2027-01-01 on the exact file to upload: `releases/0.1.1-3/android-release.aab`, on the owner's PC, tagged `v0.1.1-3`.

**Don't upload 0.1.0 (versionCode 2).** It was built and tagged but lacks the security fixes (SECURITY S-1 to S-3). Its folder stays on the PC as a record.

## 1. The build, the forms and the data table agree

| What | The build says | Play's form must say | PRD |
|---|---|---|---|
| Internet | No `INTERNET` permission, so nothing can leave the phone by itself | Data safety: **No data collected or shared** | §8.5, CR13, CR14 |
| Permissions | `android.permission.VIBRATE`, and AndroidX's own `…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which gives access to nothing | The App bundle explorer lists the same two | F20 AC2 |
| Advertising ID | No `AD_ID` permission and no ads library | Advertising ID: **No** | CR14 |
| Ads | None | Contains ads: **No** | CR7 |
| Libraries | 28, none of which sends anything; `checkCredits` counts them | — | §8.5 |
| Accounts | None | App access: **everything is available without signing in** | F1 |
| Crash notes | On the phone only; one leaves only inside an email the player sends | Nothing to declare: the player sends it | §8.5, F19 |
| Backup | The save, its two backups and the settings, to the player's own Google Drive | Nothing to declare: it isn't ours | CR16 |
| Target API | 36 (Android 16) | What Play asks for today | CR9 |
| 16 KB pages | `zipalign -c -P 16` passes every `libgdx.so` | No warning in the App bundle explorer | CR9, ST-4 |
| Oldest Android | 7.0 (API 24) | — | F20 AC6 |
| Privacy policy | Settings opens `rameshkumark24.github.io/bazaar-boss/privacy/` | The same address | CR15 |
| The policy's text | Version 2 names crash notes. Live since 2027-01-01, before the upload | — | CR15 |

**Release blockers (PRD CR18):**

- [x] A native speaker has read the Hinglish (the owner's word, 2027-01-01)
- [ ] The Data safety form matches the table above (Part 2)
- [x] No build for testers has a real ad: there is no ads library

## 2. In Play Console

Play moves its menus now and then. If a name isn't there, search for it at the top of the page.

**First, the install from Play**

1. On your phone, uninstall the old **Bazaar Boss** (not "Bazaar Boss (dev)"). Play signs the game with Google's key, so it can't replace that one. Its saved game goes with it.
2. **Test and release → Testing → Internal testing → Create new release.** Upload `releases/0.1.1-3/android-release.aab`. The release notes are `release-notes.txt`.
3. Install it on your phone from the internal test's link. Open Settings → Privacy policy: the page should say "Version 2".
4. **App bundle explorer** → this version: the permissions are the two above, and there's no 16 KB warning.

> **Only you go on the internal list.** Google doesn't give the closed test to anyone who has joined the internal one. To be one of the 12 yourself, leave the internal test first.

**Then the forms** (Policy → App content). Take a screenshot of each:

| Form | Answer |
|---|---|
| Privacy policy | `https://rameshkumark24.github.io/bazaar-boss/privacy/` |
| Data safety | No data collected, no data shared |
| Advertising ID | No |
| Ads | No |
| App access | All of it is available without special access |
| Target audience | 18 and over only. "Restrict minor access" stays off (CR3) |
| Content rating | Take the questionnaire again, because the auction is new. Category: Game. Violence, sexual content, language, drugs, crude humour: No. **Gambling: read the wording, then No** (below) |

**The gambling question (PRD Q16).** In December Play asked: "Does the game contain gambling, simulations of casino gambling/bingo or gambling themes?" The answer stays No:

- A bid is the price of goods, paid only by the winner. What's in the sack is partly a surprise, as at a real scrap auction, and the winner always gets goods.
- Game money can't be bought, won as a prize or cashed out.
- There are no casino games, reels or jackpots, and the build refuses gambling words in all three voices.

If Play's wording names auctions, mystery items or random rewards, stop and send a screenshot before answering.

**Then the store listing** (Grow users → Store presence → Main store listing)

| Field | File in this folder |
|---|---|
| App name | `title.txt` |
| Short description | `short-description.txt` |
| Full description | `full-description.txt` |
| App icon | `pictures/icon-512.png` |
| Feature graphic | `pictures/feature-1024x500.png` |
| Phone screenshots | `pictures/screenshot-1` to `-6`, in that order |

**Then the closed test** (Test and release → Testing → Closed testing)

1. Countries: **India** only (CR10).
2. Testers: an email list with each tester's Google account. Feedback address: the game's email.
3. Create a release from the same bundle, with the same release notes. Send it for review.
4. Screenshot the track's status.

The opt-in link appears once Google has published the test. Phase 31 starts there: 12 testers, opted in for 14 days in a row.

**After the upload**

- Read the pre-launch report. It sees the game as one blank view, so its accessibility warnings are expected (EDGE-CASES ST-5). A crash isn't.
- Keep `releases/<version>/`: a crash note can't be read without that build's `mapping.txt`.
