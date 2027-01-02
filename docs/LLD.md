# Bazaar Boss: Haggle Tycoon — Low-Level Design

How the code is split, which way dependencies point, where each rule lives, how errors travel, what's shared, the paths that must be fast, and how each level is tested. Written 2026-11-25 from [PRD.md](PRD.md) §7, [TRD.md](TRD.md), [APP-FLOW.md](APP-FLOW.md), [DESIGN.md](DESIGN.md), [EDGE-CASES.md](EDGE-CASES.md), [MONETISATION.md](MONETISATION.md) and IDEA.md's Hardening decisions (H1–H5).

- **Java 8 API** (`--release 8`, TRD §1.2): no records, sealed types or switch expressions. Plain final classes, static factories, enums.
- **Names** are the ones the code will use. A finding marked **→ TRD** is a change this file proposes to the TRD (§11).

---

## 0. The shape in one page

**One player, one phone, one process, no server.** The "API" is an in-process façade, the "database" is one JSON document, and Google's servers are configured, not coded (TRD §2).

**What this design keeps, because it pays here:**
- **The dependency rule.** `logic` is pure Java and never sees libGDX's renderer, Android or a screen. The simulator, the haggle lab and every unit test run the real rules because of it (DR11, Check 3).
- **One door into the rules:** the `Game` façade. Screens send commands and get back views. They never touch `GameState`.
- **Every PRD §7 rule in one class** (§2.4), with a test named after it.
- **Typed outcomes for everything expected**, crashes for bugs (§4).
- **Ports for every outside service:** files, the clock, Android's intents, haptics, sound; later, billing and ads.

**What it leaves out, and why:**

| Pattern | Why not here |
|---|---|
| A dependency-injection framework | About 20 objects, wired by hand in one place (`BazaarBossGame.create`, with the save's in `core.app.Launch` since Phase 13a, the screens' in `core.app.Screens` since Phase 17a and the flows' in `core.app.Flows` since Phase 19a). Annotation processing slows the build, and reflection breaks under R8 (SV-1) |
| A repository per entity | There's one document (TD-04). One `SaveFiles` port covers it |
| An event bus | It hides control flow. The only asynchronous edge is the save writer's callback, posted to the render thread |
| A presenter or view-model per screen | The views `logic` returns already *are* the view-models. A second layer would copy them |
| A use-case class per command | Commands are grouped per feature (`HaggleCommands` and so on): about 35 commands, 9 classes (*counted by doc check 9; planned as ~25 and 6*) |
| Mappers between layers | Views are built once, in the feature that owns the rule. The codec is the only other mapping |
| Server layers, an ORM, reactive streams | No server, no database, one thread owns the state (TRD §8) |
| Interfaces for domain classes | Only outside services and test seams get interfaces. `Rng` is a concrete class with a seed: the seed is the seam |

---

## 1. ⭐ The modules, split by feature

**Two kinds of split:**
- **Gradle modules** carry the layers and the platforms. That's what makes the dependency rule a compile error, not a convention.
- **Packages inside them** carry the features. A feature is a vertical slice: its rules and entities in `logic`, its screens in `core`, under the same name.

| Gradle module | Ships? | Holds | May depend on |
|---|---|---|---|
| `logic` | Yes | `kernel`, `content`, the domain features, `game` (use cases), `persist` (the codec) | libGDX's pure-Java JSON utilities, in `persist` only (§2.3) |
| `core` | Yes | The libGDX game: the app shell, the DESIGN components, art, text, sound, screens per feature, the save writer, and the platform ports | `logic`, libGDX |
| `android` | Yes | `AndroidLauncher`, the port implementations, FileProvider, the crash handler, the manifest and backup rules | `core`, AndroidX Core |
| `lwjgl3` | No | The desktop window, with stub ports that log | `core`, `devtools` |
| `devtools` → TRD | No | The dev menu, the haggle lab, the face sheet, the item sheet (Phase 15), the golden replays, the text test, the fixture loader (not built yet). **New:** a module, so release builds can't contain them (PRD §6) | `core` |
| `sim` | No | The simulator: the bot tournament (DR11), playing `logic.game`'s habits since Phase 11; the buy-to-scrap bot (Phase 18); whole market days through `Game`'s commands, for F11 AC4, and the lots' prices (`MarketDays`, `LotPrices`; Phase 20); the minutes of play to the shop, for F7 AC5 (`Pace` and its report `pace.csv`, by `PlayTime`'s guesses; K31, Phase 29), which Check 3 compares with the testers' | `logic` |
| `tools` | No | The content validator and builder, the font baker, and the repo-wide guard tests (§7) | `logic` (to parse content exactly as the game will), gdx-freetype |

### 1.1 The features

"Endpoints" here are the commands of TRD §5.2: the only way anything changes.

| Feature | Owns: entities · screens · commands | Exposes to other modules | Must never reach into |
|---|---|---|---|
| **kernel** (shared) | `Money`, `Bp`, `BazaarSteps`, `IndianNumberFormat`, `Dates`, `Clock`, `Rng`, `Outcome`, `Rejected`, `Check` · — · — (*doc check 7: `Ids` and `Limits` were planned and never needed; `GameState.takeId` gives ids, and each fixed limit lives with its rule, §2.4*) | Everything in it | Any other package |
| **content** | The read-only pack: `ContentPack`, `ItemDef`, `ClueDef`, `PersonalityDef`, `CustomerTypeDef`, `RegularDef`, `RivalDef`, `TeaserDef`, `SpecialDef`, `Tuning` and its groups (`GoalTuning`, `StallTuning`, `AuctionTuning`, `ReputationTuning`, `FloorTuning`, `ComeBackTuning`; each a class of its own since Phase 20b), `LineId`, `Voice` · — · — (*doc check 9: `TierDef` and `MarketDef` were planned and never needed; the tiers are `player.Tier`, and `market.json` holds only the bazaar's price steps*) | Lookups by permanent ID; `LineId`s | Game state; text (the words live in `core.text`) |
| **stock** | `OwnedItem`, `OfferedItem`, `Godown`, `Display`, clues and inspection, scrap · Inspect, Godown · `Inspect`, `PutOnDisplay`, `TakeOffDisplay`, `Scrap` | `ItemFactory`, `Godown`'s add, remove and reserve, `ScrapRules` (`priceOf`, `canScrap`, `scrap`), `InspectView`, `GodownView`, `OwnedItemView` | Cash (asks `player`); visits and haggles |
| **player** | `PlayerState`: cash, the loan, reputation, the tier, goal progress · Low cash, Tier-up · `TakeLoan`, `CheapSellerDay`, `Upgrade` | `Wallet`, `Loan`, `Floor`, `LowCashView`, `Goal` and its `GoalView`, `Reputation`, `Tier`, `TierUpView` | Items, visits, auctions |
| **haggle** | `Visit`, `Haggle`, `Offer`, verdicts, lessons, personalities · Haggle, Deal result, Pause · `ServeVisit`, `Offer`, `Quick`, `AskLastPrice`, `Accept`, `WalkAway` | `VisitFactory`, `HaggleView`, `Goods` (what a haggle is over, as the player knows it, what they paid too; *Phase 30b*), `NextCustomerView` (*Phase 12a*), `Meeting` (who a haggle is with: the name, the face's seed, the item a regular brings up; *Phase 20a*), `DealResult`, `WalkedAway`, `BadFaith`, `Dialogue` (which of a personality's lines is said; *Phase 26*) | The auction; the calendar; the clock (DR12) |
| **auction** | `Lot`, `Auction`, `RivalState`, `Reveal`, sort decisions · Auction, Reveal, Sort · `OpenAuction`, `PlaceBid`, `AuctionTick`, pause and resume, `LeaveAuction` (Phase 17, as `game.AuctionCommands`; skipping it is the stall's `openStall`), `RevealNext`, `RevealAll`, `DecideSort` (Phase 18, as `game.RevealCommands`) | `LotFactory`, `AuctionView` (the peek too; `AuctionView.Said`, what a rival says, *Phase 27*), `AuctionResult`, `RevealRules.costs` (*Phase 18; the Reveal and Sort show `stock.OwnedItemView`s, in `game.RevealStep`, so there's no `RevealView`*) | Visits; the calendar |
| **day** | `DayState`, the day plan, Today's special, teasers, welcome back, the kanakku · Stall (its states), Kanakku · `StartDay`, `EndDay`, `ClaimSpecial` | `KanakkuView`, `StallView` (composed from the others' views; built in Phase 14 as `game.StallStep`, with the stall's commands in `game.StallCommands`, §3.1; it shows the morning too, so there's no `MorningView`: *doc check 9*), `SpecialView`, `StarterLotView` (*Phase 20a*; `ClaimSpecial` is `game.ComeBackCommands`) | Another feature's state, except through its exposed API |
| **records** | `Stats`, `Records`, regulars' memory, hints seen · — · `DismissHint`, `ShareStats` (no commit) | `Records.noteDeal`, `discover`, `RegularMemory` (each regular's last deal; *Phase 20a*), `StatsText` (Share my stats, word for word) and `PlayClock` (what counts as play; *both Phase 21*) | Everything else: it's a sink |
| **game** (use cases) | `GameState` (the root), `TurnRef`, owed results, save health · — · Dispatches every command | The `Game` façade, views, `Outcome`, `SaveSink` (a port it declares) | libGDX; files; Android |
| **persist** (data access) | The file format, `SaveCodec`, `SaveMigrator`, `Invariants`, `Repairs`, `SaveLoader`, `ContentPackReader` · — · — | `SaveLoader.load`, `SaveCodec.encode`, `LoadOutcome`, the `SaveFiles` port | Screens; the rules (it stores state, never decides) |
| **shop** *(purchases, after G3)* | Owned product IDs, the cosmetic catalogue · Shop · `Buy`, `Restore` | `Catalogue`, `Entitlements`, `ShopView`, the `BillingPort` | **Cash, stock, reputation, progress (DR36)** |
| **ads** *(M4, only past ~3,000 installs a month)* | The age and consent record, the daily count, the reward nonce · Ad offers, Age, Consent, Ads & privacy · `RequestAd`, `RecordAge`, `SetConsent` | `AdGate`, `AdView`, the `AdPort` | Lots, prices, customers, outcomes (DR5) |

**In `core`, each feature has a package of the same name** (`core.haggle`, `core.auction` and so on) for its screens and cards. The shared parts are:
- `core.app`: the shell, router and back
- `core.ui`: the DESIGN components; `core.ui.fx`, the effects that answer the player (*Phase 30e*)
- `core.text`, `core.art`, `core.audio`
- `core.share`: the deal card and what leaves through the share sheet (*Phase 21*)
- `core.report`: the crash notes, and the reports that leave through the email app (*Phase 25*)
- `core.persist`: the writer, files and settings
- `core.platform`: the ports

### 1.2 The folder tree

The package root is `io.github.rameshkumark24.bazaarboss`, written `…` below. Phase 6 made L-2's two moves: `core`'s code is under `….core.*`, and `assets/` is generated by `tools` and wired into `android` and `lwjgl3`.

```
c:\Bazaar Boss Haggle Tycoon\
├─ README.md · CHANGELOG.md · .env.example (names only; the build needs none) · CLAUDE.md · build.gradle · settings.gradle · gradle.properties · gradlew · .githooks/pre-push (§8)
├─ docs/                 PRD · TRD · APP-FLOW · DESIGN · EDGE-CASES · MONETISATION · LLD · BUILD-PLAN · SECURITY · G1-SHEET · IDEA · RESEARCH · COMPETITORS
│  ├─ design/            palette.py · palette.json (generated by palette.py; read by a test, §9) · app_icon.py (Phase 30) · store_assets.py (Phase 30a)
│  └─ store/ (Phase 30a) the Play listing's text and pictures (held by `StoreListingTest`) · release-checklist.md
├─ content/              sources: strings.csv · items.json · customers.json · rivals.json · market.json
│                        tuning.json · teasers.json · specials.json · banned/*.txt · ids-ever-shipped.txt (*Phase 30*)
│                        fonts/: the TTFs, their licences, SHA256SUMS (the baker's pins, TRD §1.2) · sounds/ (Phase 23): the OGGs, nine from a CC0 pack and, since Phase 30f, fifteen made by docs/design/sounds.py, the pack's licence, SHA256SUMS
│                        licences/ (Phase 22): credits.json (what the app is made with) and libGDX's own notices
├─ assets/               built by tools from content/ and the fonts; never edited by hand
│                        content/pack.json · strings/{en,tanglish,hinglish}.json · licences/credits.json · fonts/<face>.{fnt,png} (one atlas per face, TD-36) · sfx/*.ogg
├─ logic/src/main/java/…/logic/
│  ├─ kernel/  content/  stock/  player/  haggle/  auction/  day/  records/
│  ├─ game/              Game · GameState · TurnRef · HaggleCommands · HaggleStep · RecordsCommands · OwedResult · SaveSink · SaveHealth · SaveProblem · NewGame · GenieWords, GenieMoment and GenieSays (Phase 30d: what the genie says, from the views) · TimeOfDay (Phase 30h: the hour of the light behind the screens) · Steps (Phase 19a: what the haggle's screen and the stall show now, out of `Game`; every other screen's step is made by its own commands)
│  │                     the stall (Phase 14): StallCommands · StallStep · Customers (the line: arrivals, serving, HE-7)
│  │                     the auction (Phase 17): AuctionCommands · AuctionStep · RevealCommands · RevealStep (Phase 18: the Reveal and Sort)
│  │                     the stock (Phase 15, 18): StockCommands · GodownStep · ItemStep · the day's end (Phase 19): DayCommands · DayStep · low cash (Phase 20): PlayerCommands (*these four named by doc check 9*)
│  │                     coming back (Phase 20a): ComeBackCommands (the phone's day, Today's special, the welcome-back lot) · Regulars (who comes back, their first line, every customer's face)
│  │                     the habits and the lab (Phase 11): Habit · Habits · HabitTable · HabitMatch · HaggleLab · Replay
│  ├─ persist/           SaveFormat · SaveCodec, over StateWriter and StateReader (the save's keys, written and read) · SaveLoader · SaveFiles · LoadOutcome · Invariants · Repairs · ContentPackReader · JsonFields
│  │  └─ migrate/        V1ToV2 … one class per step; released steps are never edited (*none yet: format 1, frozen since `v0.1.0-2`*)
│  ├─ shop/              (purchases) Catalogue · Entitlements · BillingPort
│  └─ ads/               (M4) AdGate · AdCap · RewardNonce · Consent · AdPort
├─ logic/src/test/       mirrors main · rules/Dr08…Test.java
│  └─ resources/         saves/v<N>.json · replays/*.txt (*fixtures/screens/ was planned and isn't built: §7.3; doc check 9*)
├─ core/src/main/java/…/core/
│  ├─ app/               BazaarBossGame (the shell: lifecycle, stage, styles, the frame, dev hook) · Screens (Phase 17a: each screen made, the stack's rebuild, back's table) · ScreenLinks (Phase 19a: what each flow opens and closes, by the part of the day) · SettingsLinks (Phase 25, out of Screens: Settings and what opens from it) · StartOver (Phase 25: the wipe, then the game opened again) · Flows (Phase 19a: every screen's flow, made once for the game) · Launch (Phase 13a: the load, the launch cards, the loading marker) · SaveResults (Phase 15a: the writer's answers, to the game once, then each flow) · ScreenFlow (Phase 17a: every flow's base, what it does with a save) · TapGuard · RenderOnDemand · NewerSaveScreen · DevTools and DevContext (the hook) · FrameTimes · WindowSize and SmallWindow (Phase 23a: how the game fits its window, and the card when it can't, DV-6)
│  │                     from Phase 7, the first routed screen: ScreenRouter (the stack of screens) · ModalQueue (one card at a time) · BackDispatcher (APP-FLOW §1.7's one table); LaunchRouter (Phase 13: the launch cards from the load's outcome; Phase 22: which screen is first, the voice picker, the newer-save block or the game) · LaunchCards (the cards themselves) · Contact (the game's address and Play listing, CR12)
│  ├─ ui/                the 15 DESIGN components (the 14th, ItemPicture, from Phase 15; the 15th, Genie, from Phase 30d, with GenieCorner, GenieRow and GenieTips, the three ways it's shown) · ScreenFrame, every screen's frame (Phase 15a; the bar with the cash and the save banner's row since Phase 22a) · ScreenFit (Phase 23a: which screens get the tight layout) · CardList (Phase 23a: what scrolls on a card, with its bar) · what more than one feature draws (Phase 18): GoodsRow (the item, its worth and the tag) · ClueList · Purse (the coin and the cash) · Scenery (the awning and the counter) · ScrapCard · ListMiddle (a middle with one long list, only its rows in view drawn) · RowsCard (Phase 22: a card of rows to choose from, the godown's and Settings') · SackPicture · DropIn (the reveal's falling item) · TapListener (a row's tap) · AddressCard (Phase 25: a card with an address to write to or open, once written twice) · ScreenLayer (Phase 23a: the top screen's layer, and the fade from one to the next) · Backdrop (Phase 30h: the light behind every screen) · TapTile (Phase 30h: what the slot, lot and voice tiles share) · style/ (Palette · Space · Type · Shade · Radius · Motion · Surfaces · Drawables · Lip (Phase 30h) · Seen · ArtWorker · FaceTextures · ItemTextures · GenieTextures · Styles)
│  ├─ text/ (Strings: the loading, the voices and the filling of a line · UiLine: the screens' line IDs, only a list, apart since Phase 20b)  art/ (Canvas · Shapes · CanvasTextureData · FaceKit · ItemKit · ItemShapes · SackArt · TagArt · GenieArt · MarigoldArt · LightArt)  audio/ (Phase 23: Cue, the moments heard and felt, each with its one or two sounds · Moments (Phase 30f), what the flows tell them to, through ScreenFlow · Cues, what the two settings let through, and how often the slider may tick · GameSounds, the files through libGDX, loaded after the first screen's drawings)  persist/ (the SaveWriter, its disk and files; Phase 22: Settings, its SettingsStore port and PreferencesSettings)  platform/
│  ├─ share/ (Phase 21)  Sharing (one share at a time, and which thread does what) · DealCardPicture (the card, drawn off screen) · ShareFiles (cache/share/: a new name each time, an hour's worth kept) · ShareCards (the stats' preview and "Couldn't share")
│  ├─ report/ (Phase 25)  CrashNotes (the text, and `files/crash/`: 3 notes, 16 KB each) · CrashHandler (writes one, then passes the crash on; here, not in `android`, so the JVM tests it) · Report (a report's words) · ReportCards · Reporting (from the first tap to the email app) · LineReports (one long press over every screen; it finds the label that `DfLabel.voiced` marked)
│  └─ firstrun/  stall/  haggle/  auction/  godown/  kanakku/  settings/  shop/  ads/
│                        firstrun/ (Phase 22): VoicePickerScreen · VoiceTile
│                        settings/: SettingsScreen · SettingsRows (its rows as text, tested with no GL) · PlayerSettings (Phase 22: the live settings, kept as they change; another voice or text size makes every open screen again) · SettingsCards (the voices and the text sizes) · StartOverCards (Phase 25) · Credits and CreditsScreen
│                        auction/ (Phase 17): AuctionScreen · AuctionMiddle (the rivals, the lot, the price and the time bar) · AuctionCards · AuctionDisplay · AuctionFlow, the frame's clock and each tap, its step shown once saved (TapGuard); the won lot (Phase 18): RevealScreen · RevealDisplay · RevealFlow, the bag's pace · SortScreen · SortDisplay · SortFlow, the marks until they're confirmed · LotTile
│                        godown/ (Phase 18): GodownScreen (the list) · GodownCards (its filter, order and item cards) · GodownDisplay · GodownFlow, the filter, the order and each command · ItemScreen · ItemDisplay · ItemFlow, Inspect for the player's own item, from Sort and the godown
│                        haggle/: HaggleScreen · HaggleMiddle · HagglePanel (Phase 23a, out of HaggleScreen: the chips, the slider and the buttons) · OfferHistory · Cards · HaggleFlow · HaggleDisplay · InspectScreen (Phase 15: a second HaggleDisplay over the haggle) · PauseCard (Phase 15a) and ResultCard (Phase 21: the deal's or Lesson's card and its two buttons), both out of HaggleScreen · OwedResultCard (Phase 23: a result owed at launch, over the stall; the third HaggleDisplay)
│                        kanakku/ (Phase 19): KanakkuScreen (the teaser and the buttons in its panel, and the tier-up card) · KanakkuMiddle (the day, in `KanakkuView.PARTS`' order) · KanakkuDisplay · KanakkuFlow, the upgrade, its card and Continue
│                        stall/ (Phase 14): StallScreen (the hub; under the haggle and the kanakku in the router) · StallDisplay · StallMiddle · DisplaySlots and SoundButton (Phase 23a, out of the middle and the screen) · SlotTile · LowCashCards (Phase 20: the ways out and the loan's terms) · SpecialRow and StarterLotCard (Phase 20a) · StallCardFlow (Phase 20b, out of StallFlow: which card is up, and the cards' taps) · StallCards (Phase 20b, out of StallScreen: the card for each) · StallFlow, the haggle's twin: each tap with its turn, its step shown once saved (TapGuard), serving opens the haggle, the haggle's Continue brings the stall back, a day's end rotates the backups
├─ android/src/main/     AndroidLauncher (installs `core.report`'s CrashHandler before the game is made) · AndroidPlatformServices · res/xml/ (share_paths; data_extraction_rules and backup_rules since Phase 25: `BackupRulesTest`)
├─ android/src/debug/    DevToolsHook: plugs devtools into debug builds only
├─ lwjgl3/  devtools/  sim/  tools/
├─ site/                 the waitlist page (not the app)
├─ releases/             each upload to Play, with its mapping.txt (not in git; §8)
└─ shots/                screenshots (not in git)
```

---

## 2. ⭐ The layers and the dependency rule

### 2.1 Four layers, on the phone only

There is no server. Google's servers (Play Console, Play Billing, AdMob) are set up by hand and checked by the release checklist (IDEA H4), not coded.

| Layer | Here | What it does | What it may not do |
|---|---|---|---|
| **Screen** | `core.<feature>`, `core.app`, `core.ui` | Draws views, sends commands, keeps UI-only state: scroll, the slider before Offer, open cards, filters (TRD §8) | Decide anything a rule decides; hold an entity; touch a file |
| **Use case** | `logic.game` | Checks the turn (IN-1); calls the rules; settles effects across features (a deal moves cash, stock, reputation, goal, loan and records); makes **one commit per command**; records owed results (LC-3) | Draw; know about files or threads |
| **Domain rules** | `logic.kernel`, `logic.content`, the feature packages | Every rule in PRD §7, as plain Java on plain objects | Import libGDX, Android, files, threads or the wall clock; see `game` or `persist` |
| **Data access** | `logic.persist` (codec, loader); `core.persist` (writer thread, files, settings); `android` (intents, FileProvider) | Bytes in and out, through ports | Decide anything a rule decides |

### 2.2 Which way the arrows point

```mermaid
flowchart TB
  subgraph OUTER["Outer: platforms"]
    AND["android<br/>launcher, intents, crash handler"]
    DESK["lwjgl3 and devtools<br/>development only"]
  end
  subgraph COREM["core: libGDX"]
    SCR["Screens per feature<br/>core.haggle, core.auction and more"]
    UIK["core.ui<br/>the 15 DESIGN components"]
    CPER["core.persist<br/>SaveWriter thread, files, settings"]
    PORTS["core.platform<br/>PlatformServices, Haptics, Sfx"]
  end
  subgraph LOGICM["logic: pure Java 8"]
    GAME["game: use cases<br/>Game facade, TurnRef, owed results"]
    PERS["persist: data access<br/>codec, migrations, repairs, loader"]
    DOM["domain features<br/>stock, player, haggle, auction, day, records"]
    CK["content and kernel<br/>pack model, Money, Rng, Clock, formats"]
  end
  AND --> PORTS
  AND --> SCR
  DESK --> SCR
  SCR --> UIK
  SCR --> GAME
  SCR --> PORTS
  CPER --> GAME
  CPER --> PERS
  GAME --> PERS
  GAME --> DOM
  PERS --> DOM
  DOM --> CK
```

**How to read it:**
- An arrow means "depends on".
- `core.persist → game` because the writer *implements* `SaveSink`, a port `game` declares: the use-case layer never depends on files.
- `game → persist` is only for the pure codec (`SaveCodec.encode`). Bytes leave `logic` through the port.

**Inside the domain, features form a line, and each may use only those to its left:**

`kernel ← content ← stock ← player ← haggle ← auction ← day ← records`

- **haggle** uses `stock` (the item on the table) and `player` (affordability; reputation for new visits).
- **auction** uses `stock` (lots) and `haggle` (`VisitFactory.worth`, the one formula for an item's worth). The player's cash and the godown's count come in as numbers, from `game` (*Phase 17; it said `player`*).
- **day** uses `haggle` and `auction` to plan who comes and what's sold.
- **records** only listens.
- **shop** and **ads** use `kernel` and `content` only. That makes DR5 and DR36 imports the compiler and the guard can see, not promises.

### 2.3 The guard that holds it

| What | Allowed | Checked by |
|---|---|---|
| `logic` → libGDX | Only `com.badlogic.gdx.utils.Json*` and the `SerializationException` they throw, each named, and only inside `persist` | `tools` guard: `DependencyRulesTest` reads every import, static import and fully qualified name, with comments and strings blanked. It refines TRD §4.11's logic-imports test |
| A domain feature → another | Only features to its left (§2.2); never `game`, `persist`, `shop` or `ads`. `game` and `persist` may use anything in `logic` | `DependencyRulesTest`, from the matrix in `tools`' `DependencyRules`. A package missing from the matrix fails until it's added here and there |
| `shop`, `ads` → anything | `kernel`, `content` | Same (DR5, DR36) |
| `core` → `logic`, and so `android`, `lwjgl3` and `devtools` | `game.*`; all of `kernel` (§1.1), which carries `Outcome`, `Rejected`, `Clock` and the formats; classes named `*View`, `*Result` or `*Step`; from `content`, `LineId`, `Voice`, `ContentPack` and `LongestFills` (the text test's fills, the validator's too; Phase 8a); from `persist`, the ports `LoadOutcome`, `SaveFiles`, `SaveLoader` and `ContentPackReader` (§3.1). Each class named: no wildcard imports | Same. **Never** an entity (`Visit`, `OwnedItem`, `GameState`) or a `*Rules` or `*Factory` class |
| Who may use `game.HaggleLab` and the habit classes | `HaggleLab`: `devtools`, `sim` and tests. `HabitMatch`, `HabitTable` and `Habits`: only `sim` and tests, since `HabitMatch.customer()` hands out a `Visit`, walk-away price and all. `Habit`, whose move kinds the lab's rounds carry, stays open. No screen a player sees may know the walk-away price (DR7) | Same: `core`, `android` and `lwjgl3` naming any of them fails, and `devtools` naming a habit class *(Phase 11; the habit classes since Phase 11a)* |
| Who uses the clock | `day`, `records` and `ads` take a `Clock`, and `game` hands it to them. `haggle` and `auction` never do: patience counts rounds (DR12), and the auction counts elapsed time it's given | Same |
| `logic` → the JDK | Never the wall clock (`System.currentTimeMillis`, `nanoTime`, `Date`, `Calendar`, `TimeZone`), threads or timers, or files (§2.1; DR25's "no timers in `logic`") | Same |

The guard is a plain JUnit test reading source files, with fixtures that prove each row bites. ArchUnit would do it with more polish, but it's a new download for what a few hundred lines of test hold.

**Phase 6 made two rows precise, to match §3.1** (2026-11-26):
- Row 1 adds the exception libGDX's JSON reader throws, which the codec turns into a `SaveFormatException`.
- Row 4 was "`kernel` formats; `content.LineId` and `Voice`; `persist.LoadOutcome`". But §3.1 has `core` implement `SaveFiles` and `Clock`, call `SaveLoader.load` and `Game.newGame(…, ContentPack, …)`, and receive `Outcome` and `Rejected`. The row now allows exactly those.

### 2.4 Every PRD §7 rule, in exactly one place

A screen never repeats a rule. It renders what the view says, such as `HaggleView.quick[i].enabled` (F2 AC10), and never works it out again. Tests are named for the rule, so `rules/Dr08…Test` finds DR8.

| Rule | Lives in | Notes |
|---|---|---|
| DR1 one currency, earned only by playing | `player.Wallet`: the only class that changes cash; its credit methods are named for game events | `shop` and `ads` can't import it (§2.3) |
| DR2 cash never below ₹0 | `player.Wallet`: every payment refuses more than the cash (`payForPurchase` in Phase 6), and `maxAffordable` | Views carry `maxAffordable`; sliders read it |
| DR3 the loan | `player.Loan`: take, repay on each sale (at least ₹1), one open, and Periyappa's addition to it when nothing else is left (*Phase 20*); `game.PlayerCommands` takes it, `player.Wallet` receives and repays | — |
| DR4 a way forward | `player.Floor`: what's broke, when the loan is refused, and a repaid loan dropped; `haggle.AffordableSeller`: the least any seller could take, and it brings a seller down to a price the player can pay, never below DR9's floor; `game.Customers` asks for one on a cheap-seller day, or when none so far that day was affordable (*Phase 20*) | No dead end: `sim` proves it (F11 AC4) |
| DR5 nothing depends on spend or ads | Structural: `haggle`, `auction` and `day` can't import `shop` or `ads` | `DependencyRulesTest` |
| DR6, DR9 the walk-away price: fixed at creation, from the item, condition and personality, never below scrap; up to 10% of the worth either side of the usual share, drawn from the game's randomness (*Phase 12a*) | `haggle.VisitFactory`; `Visit.walkAway` is final. The least a seller takes, scrap and its margin, is `stock.ScrapRules.withMargin`, the one place for it; the starter lot (DR28) starts from it too (*Phase 20b*) | — |
| DR7 hidden until the deal | `HaggleView` has no walk-away field; `DealResult.verdictPrice`; `WalkedAway` carries only a lesson and the customer's goodbye (*Phase 26*) | The type *is* the rule |
| DR8, DR10, DR12 respond, explain, count rounds | `haggle.HaggleRules.respond`, both ways through `haggle.Side`: which price is better for the player, which side of the line is the customer's, which way to round (Phase 9) | Each personality is its own class over `BasePersonality` (§9), its numbers in content |
| F3 each personality's own words (*Phase 26*) | `haggle.Dialogue`: the rules hand out a general reason (`reason_counter`), and the view, the deal result and the Lesson turn it into one of the personality's own lines as they're made. The pick comes from the visit's id and how often that moment has come up in the haggle, so it's the same after a restart | The save, the replays and the simulator never hold a personality's line, so rewording one changes none of them. `Dialogue.problems`, through `HaggleRules.contentProblems`, stops the build on a moment a personality reaches with no lines, or lines it never reaches. *Phase 27:* a regular's greeting is one of those moments |
| F5 what the rivals say (*Phase 27*) | `auction.RivalWords`: who speaks and which of their lines, worked out from the auction as it stands each time it's shown. `AuctionView.said()` and `AuctionResult.said()` hand it to the screen | Nothing about it is saved, and it reads only what the screen already shows, so it can't hint at an estimate (DR19) |
| DR11 no single habit wins | `sim.BotTournament`, over `haggle.Personalities`, playing `game.Habits` through `game.HabitMatch`, which calls `HaggleRules` as `game.HaggleCommands` does (*Phase 11*); `sim.TournamentResult` scores and judges | A gate, not runtime code: `sim.Dr11NoHabitWinsTest` in `check`, and `./gradlew sim:run` writes `sim/reports/bot-tournament.csv`. Seven bots (HE-3). A bot loses to a personality when another makes at least 500 bp of the item's worth more per customer there (PRD DR11, the owner, 2026-12-06). The bots never inspect, and a deal scores against a genuine one's worth, fake or not (*decided while building Phase 15; written here by doc check 6; accepted by the owner 2026-12-19*). **Beside it (Phase 18):** `sim.BuyToScrap`, HE-2's gate, with its own report, `sim/reports/buy-to-scrap.csv` |
| DR11a careless play can lose the deal (*Phase 12a*) | The same tournament: no bot but `honest` and `last-price-first` closes every deal with every personality | A gate, not runtime code: `sim.Dr11aCarelessPlayCanLoseTest`, beside `sim.Dr11NoHabitWinsTest`, in `check`; `sim:run` prints it and exits 1 if it fails |
| DR13 "Last price?" | `haggle.HaggleRules.lastPrice` and `refuseLastPrice`: once, on the customer's side of the line (HE-10); the counters after it hold there (`respond`) | Once is the save's `Haggle.lastPriceUsed` |
| DR14 one call-back | `haggle.HaggleRules.playerWalksAway`: once a visit (`Visit.calledBack`), its chance from `callBackChanceBp` (HE-3), drawn from the game's `Rng` | — |
| F2's quick buttons | `haggle.QuickButtons`: direction, one bazaar step at least, enabled flags (HE-1) | — |
| F2's first suggestion is never a loss (AC14) | `haggle.FirstOffer`, read from `HaggleView.startingOffer()`. What the player paid reaches the view through `Goods` and no customer's rule (§7.8) | *Phase 30b*, K54. `BadFaith.fairFrom` keeps it off a lowball that costs reputation (DR22), and since Phase 30j is never above the market price, and `HaggleView.lowball(price)` is the genie's warning |
| F23 how well a deal was bargained (*Phase 30e*) | `haggle.Marigolds.of`, from a finished `DealResult` alone: how much of what lay between the market price and the walk-away price the player won. `DealResult.marigolds()` and `KanakkuView.marigolds()` carry it to the screens, which never work it out again | Worked out each time it's shown, never saved. The same share decides when the genie says "their very best price" (`GenieWords`) |
| F23 what an offer would gain or lose (*Phase 30e*) | `HaggleView.evenPrice()` and `gain(offer)`: against the market price while buying, against what was paid while selling, against its scrap value for a fake found out | The slider asks it at every stop, so it allocates nothing. *Since Phase 30i* Accept says it of the customer's price too (AC11): it's the amount the result shows, `DealResult.marketGain()` after a buy and `profit()` after a sale |
| F23 the hour of the light (*Phase 30h*) | `game.TimeOfDay.of`, from the day's phase and `DayState.quartersGone()`: how many of the day's customers have gone, out of those gone and those still to serve | Worked out each time: no clock (DR25), and nothing in the save. Whoever is haggling counts once they've gone, so it never goes back. It tells the player nothing the stall doesn't |
| F23 how an offer landed (*Phase 30f*) | `HaggleView.landed()`: well, badly or neither, from the reason the rules gave the offer (DR10), which is the line beside the customer's mood | The face and the sound both follow it, so neither tells more than the words do. Until Phase 30f the face followed the mood's word, which changes far less often |
| F2's offers only move toward the deal | `haggle.HaggleRules.refuseOffer`: when buying, an offer below your last one is `TOO_LOW`, and `HaggleView.offerMin` starts there. When selling, the mirror: a price above your last one is `TOO_HIGH`, and `offerMax` starts there. A price off the bazaar grid is `OFF_GRID` either way (K8) | Decided 2026-12-01 (buying) and 2026-12-02 (selling); selling built in Phase 9 |
| F2's "what it's worth" and the deal against it (*Phase 12a*) | `haggle.VisitFactory.worth`, the one formula for an item's worth in its condition: the haggle view's `marketPrice`, and each `DealRecord.marketPrice` as the deal is made; `DealResult.marketGain` says which side of it the price fell | Never the walk-away price (DR7) |
| F2's who's next (*Phase 12a*; the stall's line since Phase 14) | `game.Customers.arrive` fills the line as a haggle ends (in `game.HaggleCommands.settle`) and at Continue; `HaggleStep.next` names the first waiting, or null after the day's last | — |
| DR40 the day's customers (*Phase 14*) | `day.DayPlanner` plans 5–8, every type each day; `game.Customers` brings them (a buyer holds an item on display from arrival) and serves one, checking the item again (HE-7); `game.StallCommands`: open, serve, Close for the day, Start Day N+1, display; the day ends at Continue after its last result (`StallCommands.endIfOver`) | `persist.Invariants`: no more wait than the line holds; outside trading, no visits, deals, plan or result; while trading at the stall, someone waits; a customer haggles exactly when their haggle is open; at most one result is owed |
| F7's goal bar (*Phase 12a*; on the stall since Phase 14) | `player.Goal`: Periyappa's head start once, at a new game; only a sale's profit fills it (`addSaleProfit`, from `settle`); `GoalView` caps it at the target | — |
| F7's tier-up and what comes after (*Phase 19*) | `Goal.canUpgrade` and `Goal.upgrade` (once, no cash, the bar from ₹0); `Goal.next` picks the one goal: the shop, then every item, then the best deal (Q7); `Tier.displaySlots`, read through `GameState.displaySlots`, never from the tuning alone; `game.DayCommands.upgrade` | `persist.Invariants`: a tier-up is owed only at an open kanakku, by a shop |
| F1's floor: two sellers without a deal, and the stall opens (*Phase 22*, EF-1) | `records.Stats.anyDeal` and `firstHaggleLost` say where the new game stands; `game.Customers.serveTheSecondSeller` brings the second, `DayState.dropASpareToCome` making room in Day 1's plan without losing a type (DR40); `game.HaggleCommands.continueToNext` opens their haggle | — |
| F1's and F2's first-time hints (*Phase 12a*; the stall's, the auction's and Inspect's in *Phase 22*; the offer's, "Last price?"'s and the day done's in *Phase 30d*) | `records.Hints.next`: which hint shows at each moment, in order; `game.RecordsCommands.dismissHint` and `dismissStallHint` save it as seen, and so does `game.HaggleCommands.continueToNext` for a result's hint, in Continue's one commit | The words are content's: `LineId.HINT_*`, voiced |
| DR15 the lot, fixed before the peek | `auction.LotFactory.make(pack, cash, rng)` draws a lot's size, its items as a seller's are, and the peek. Of the player's it reads only the cash, once, before the peek: a lot that would open above 60% of it gives way to a small sack (`content.SmallSackTuning`; *Phase 30j*). `Lot` is immutable (*Phase 17*) | The save's invariants (Phase 17, item 4) |
| DR16–DR19 rivals, final bids, leaving, estimates | `auction.AuctionRules` (*Phase 17*): `open` fixes each rival's budget and estimate from the peek alone; `placeBid` refuses a bid while leading (HE-4), at the godown's limit (HE-8), past the cash, below the next bid or off the step; `tick` moves at most 100 ms (HE-5), a rival answering after its wait, else the countdown, to the hammer; `pause`, `resume` (the countdown again in full, HE-6), `leave` (DR18). `AuctionView` holds no estimate or budget; `AuctionResult`, after the hammer, every rival's estimate (DR19). Tests `rules/Dr15…Dr19`, `He04…He06`, `He08` | — |
| DR20 fake or genuine, fixed at creation | `stock.ItemFactory.make` draws it, and with it the fake's giveaway clue; `giveawayClueId` is final (null: genuine; *Phase 15*). It lives with the clues seen and `knownFake()` in `stock.ItemClues`, one for the seller's item and one for the player's own: `OfferedItem` and `OwnedItem` each hold one, and `Clues.inspect` adds to it (*Phase 15a*: the rule was written on both) | — |
| DR21 clues never lie | `stock.Clues.lineFor`: a clue's line is its fake line only when it is the item's giveaway. `stock.ItemFactory` gives every fake a giveaway from its own item's clues, and the content checks the `tools` validator runs give every item 2–3 clues, each with its fake line (*Phase 15*). `stock.InspectView` holds only what was found, so nothing before the giveaway says fake | — |
| DR22 bad faith | `haggle.BadFaith.in(visit, haggle, marketPrice, steps)` says *when*: while buying from a collector, an offer below the market price that the collector called an insult on something they love (`reason_insult_loved`; *the market price since Phase 30j*). Asking a collector too much for a loved item annoys them but isn't bad faith, since DR22 names the lowball (decided in Phase 9). The amounts are tuning, in content; `game.HaggleCommands.settle` applies them when the haggle ends. **The fake half (*Phase 15*):** `BadFaith.soldKnownFake(knownFake, scrapValue, price)`, a fake the player had found out, sold for more than its scrap value; at or below is fair. `settle` applies it with its own line, `reputation_sold_known_fake`. **The unknowing half (*Phase 19*, Q5):** `BadFaith.soldUnknownFake` marks the deal, and `game.StallCommands.endDay` applies `ReputationTuning.foundOut()`, a third of bad faith's and at least 1, for each | — |
| DR23 reputation from the next customer | `player.Reputation` changes the meter when a haggle ends (`game.HaggleCommands.settle`); `haggle.VisitFactory` reads it only as a customer arrives, into `Visit.patienceMax`, `patience` and `openingPrice`. Nothing in `HaggleRules` takes reputation, so the haggle in progress can't change (decided in Phase 9: simpler than a pending change, with the same effect) | — |
| DR24 content rules | `tools.ContentValidator`, plus the human read | Build time only |
| DR25 time moves only when the player acts | Structural: no timers in `logic`; only `day`, `records` and `ads` read the `Clock` | `DependencyRulesTest` |
| DR26 Today's special (*Phase 20a*) | `day.Specials`: `of` picks it from the date, `open` says whether it can still be claimed, `corrected` spots a clock put right; `game.ComeBackCommands`: `noteDay`, then `meetVisitor` or `openLot`, each the one claim; `auction.LotFactory.themed` and `VisitFactory` make them genuine | `DayState`: a special lot's auction doesn't count as the morning's own. `persist.Invariants`: a morning may hold its visitor's haggle, never beside a running auction or an unsorted lot |
| DR27 the teaser is a promise | `day.Teasers.pick` draws one that can come true, from what `game.Customers.sellableCategories` says the player could sell; `game.StallCommands.openStall` keeps it: `DayPlanner` plans that type first, and `Customers.arriveTeased` brings them with what the teaser named (*Phase 19*), a fake found out since only when there's nothing else (*its review fix*) | `content.ContentPack`: each teaser's customer trades the way it says, what it names is in the pack, and one at least brings something |
| DR28 welcome back (*Phase 20a*) | `day.WelcomeBack`: `due` after the gap, and `lot`, common and genuine, always at least ₹1 dearer than scrap and its margin (HE-2; `ScrapRules.withMargin`, DR9's); `game.ComeBackCommands.noteDay` offers it, at launch, on coming back on screen (LC-7) and as a day starts; `NewGame` sets the date (TC-2) | `noteDay` commits nothing: the lot is drawn from the save's own randomness, so a kill finds the same one |
| F3 AC2 a regular remembers (*Phase 20a*) | `game.Regulars`: the first of their type to arrive on their day is them, with no draw; `openingLine` from `records.RegularMemory`; `lookSeed`, a regular's from their id and everyone else's from the visit, both mixed with the game's own number (K20) | `content.ContentPack`: no two regulars share a customer type |
| DR29 the day ends on a high | `day.Kanakku.best`: a profit or nothing; `day.KanakkuView.PARTS`, the order the screen loops over: best deal first, teaser last (*Phase 19*) | `DayState`: the evening has its kanakku, and only the evening |
| DR30–DR34 ads | `ads.AdGate` (adult + consent + notice), `ads.AdCap` (12 a day, clock-proof), `ads.RewardNonce` (once, on completion), `ads.Consent` | M4, only if ads ship |
| DR35 age and consent never backed up | `android` backup rules, both sections (BR-2) | The backup-rules test |
| DR36 cosmetic only | `shop.Catalogue.grant`: touches nothing but the owned set | And `shop` can't import `player` (§2.3) |
| DR37 prices from Play | `core.shop` shows `BillingPort`'s price text | The price-literal guard (TRD §4.11) |
| DR38 grant only what's paid | `shop.Entitlements`: pending, acknowledge, restore, re-lock | — |
| DR39 notifications | `notify` (after G3) | Not designed yet |

The rest of PRD §7 is placed the same way:
- **§7.6, the maximums:** each fixed limit lives with its rule: one "Last price?" and one call-back a visit in the save (`Haggle.lastPriceUsed`, `Visit.calledBack`), two rivals in `content.ContentPack.RIVALS_PER_AUCTION`, one auction a morning in `game.AuctionCommands.open`, and a special lot's beside it, once a calendar day, in `game.ComeBackCommands.openLot` (*Phase 20a; doc check 9*). Tunable numbers are in content (`tuning.json`). *Doc check 7: it named a `kernel.Limits` that was never built, and nothing repeats a limit.*
- **§7.7, conflicts:** back goes to `core.app.BackDispatcher`'s one policy table (APP-FLOW §1.7), from Phase 7; until then, `core.haggle.HaggleFlow.back()` holds the slice's rows. The rest go to the rules above.
- **The router, from Phase 7:** `core.app.ScreenRouter` holds the stack of screens (the haggle at the bottom, Settings pushed over it, the newer-save block as a root of its own; from Phase 14 the stall at the bottom, from Phase 15 Inspect over the haggle, and from Phase 17 the auction over the stall) and owns the stage's root; `core.app.ModalQueue` shows one card at a time over the top screen and queues the next; `core.app.BackDispatcher` asks the top screen, or the card over it, for its row of APP-FLOW §1.7 and runs that safe choice. Screens and cards render and report taps; none decides what back does. `core.app.LaunchRouter` chooses the launch cards since Phase 13, and since Phase 22 the first screen; `core.app.Screens` makes it, as it makes every other. On the voice picker there is no `Game` yet, and so no flows: `Launch.startNewGame` makes it when a voice is tapped, and `Screens` connects the flows then. *Since Phase 23a* the screens' layer is `core.ui.ScreenLayer`, which fades one into the next (DESIGN §4): for up to 150 ms the screen just covered or closed is still on it, taking no taps and with its clocks stopped, so a screen asks `ScreenLayer.onTop` whether it may show a card, never whether it has a parent.
- **Inspect shares the haggle's flow (Phase 15):** `core.haggle.InspectScreen` is a second `HaggleDisplay` over the haggle. `HaggleFlow` keeps whether it's open (UI state, so a rebuilt stack opens it again and a restart doesn't), sends each "Look closer" through the same TapGuard, and closes it when a look takes the customer's last point, so the haggle under it shows the Lesson (HE-12). Back on it closes it, unless a look is saving.
- **§7.10, never twice:** `game` (one commit per command, the turn check, owed results), plus the named rule for each item: the special in `Specials`, the found counter in `Records.discover`, hints in `records.Hints`, saved as seen by `RecordsCommands.dismissHint` (*Phase 12a*).

---

## 3. The interfaces

### 3.1 The key types

Java 8. Every command returns an `Outcome`. Every mutating command takes the `TurnRef` the screen last saw.

```java
// logic.kernel ───────────────────────────────────────────────────────────────
public interface Clock {
    long nowUtcMs();              // calendar days only: DR26, DR28, the stats dates
    long monotonicMs();           // durations: the peek, the countdown, play time (TRD §4.2)
    int  zoneOffsetMs(long utcMs);
}
public final class Rng {          // xoroshiro128**; its two longs live in the save (TRD §4.3)
    public static Rng seeded(long seed);
    public static Rng restore(long s0, long s1);
    public int nextInt(int bound);
}
public final class Outcome<V> {   // expected results only; bugs are never an Outcome (§4)
    public static <V> Outcome<V> ok(V view);
    public static <V> Outcome<V> rejected(Rejected reason);
    public boolean isOk();  public V view();  public Rejected reason();
}
public enum Rejected { STALE_TURN, OVER_CASH, TOO_LOW, TOO_HIGH, OFF_GRID, WORSE_THAN_TABLE, LEADING,
                       GODOWN_FULL, NOT_AVAILABLE, ALREADY_USED, NOT_BROKE, LOAN_OPEN }   // TOO_HIGH, OFF_GRID: Phase 9

// logic.game: the only door from core into the rules ─────────────────────────
public final class Game {
    public static Game newGame(ContentPack pack, Clock clock, SaveSink sink, long seed, int versionCode);  // commits at once
    public static Game resume(LoadOutcome loaded, ContentPack pack, SaveSink sink, int versionCode);
    public TurnRef turn();                          // changes with every applied command (IN-1); in memory only
    public HaggleCommands  haggle();   public AuctionCommands auction();  public StockCommands stock();
    public DayCommands     day();      public PlayerCommands  player();   public RecordsCommands records();
    public StallCommands   stall();                 // Phase 14: the stall's commands, and current(), its StallStep (a query)
    public boolean    atStall();                    // neither haggling() nor inAuction(): the router shows the stall
    public boolean    haggling();                   // a haggle open, or its result owed: the haggle screen (Phase 17)
    public boolean    inAuction();                  // the morning's auction running, or its result owed (Phase 17)
    // LC-3: an owed result comes back first, until it's dismissed: a haggle's through haggle().current()
    // (Phase 12a–14), the auction's through auction().current() (Phase 17). They never meet: one is the
    // morning's, the other trading's
    public void committed(long seqUpTo);            // from the writer, on the render thread
    public void commitFailed(long seq, SaveProblem problem);   // STORAGE_FULL or IO
    public SaveHealth saveHealth();                 // OK, or UNSAVED with its reason (SV-5)
}
public interface SaveSink { void commit(long seq, byte[] document); }   // core.persist.SaveWriter.sinkFor(listener, poster) gives each game one; results come back through that game's own poster (LC-1)

public final class StallCommands {                                   // Phase 14 (doc check 6 wrote it here)
    public StallStep current();                                      // a query: the stall as it stands
    public Outcome<StallStep> openStall(TurnRef t);                  // morning → trading
    public Outcome<StallStep> serve(TurnRef t, long visitId);        // opens that customer's haggle (ServeVisit; HE-7)
    public Outcome<StallStep> putOnDisplay(TurnRef t, long itemId, int slot);
    public Outcome<StallStep> takeOffDisplay(TurnRef t, long itemId);
    public Outcome<StallStep> closeForTheDay(TurnRef t);             // trading → evening; anyone waiting leaves quietly (DR40)
    public Outcome<StallStep> startNextDay(TurnRef t);               // evening → the next morning
}
public final class HaggleCommands {
    public HaggleStep current();                                     // a query: what the screen shows now
    public Outcome<HaggleStep> offer(TurnRef t, long rupees);
    public Outcome<HaggleStep> quick(TurnRef t, HaggleView.Quick chip);   // HE-1: always in the player's favour
    public Outcome<HaggleView> askLastPrice(TurnRef t);
    public Outcome<HaggleStep> accept(TurnRef t);
    public Outcome<HaggleStep> walkAway(TurnRef t);
    public Outcome<HaggleStep> inspect(TurnRef t);                   // Phase 15: one clue more on the item on the table, for a point of patience (Q4; HE-12)
    public Outcome<StallStep> continueToNext(TurnRef t);             // dismiss the result; back to the stall, whose day may end here (Phase 14)
}
// HaggleStep (in game) holds exactly one of HaggleView, DealResult or WalkedAway, plus the TurnRef it answers
// and the player's cash. haggle can't see game, so the turn travels on the step, not on the view.
// AuctionCommands (Phase 17): current() · open(t) · bid(t, rupees) · tick(t, elapsedMs ≤ 100) · pause(t) · resume(t) · leave(t) → StallStep · continueToStall(t) → StallStep; each but current() and continueToStall gives an AuctionStep (the AuctionView or the owed AuctionResult)
// RevealCommands (Phase 18): current() · next(t) · all(t) → RevealStep (the items out so far) · sort(t, scrapIds) → StallStep: the marked items go for scrap, the rest are kept and displayed, in one commit
// StockCommands (Phase 18): current(categoryId, order) → GodownStep (the GodownView) · item(itemId) → ItemStep, or null once it's gone · inspect(t, itemId) → ItemStep, free, from the godown or the Sort list · scrap(t, itemIds) → StallStep   (display is the stall's since Phase 14)
// DayCommands (Phase 19): current() · upgrade(t) · dismissTierUp(t) → DayStep (the KanakkuView, the goal, the owed TierUpView) · close(t) → StallStep. The day itself ends in StallCommands.endDay, in the commit of its last Continue or "Close for the day"; the next morning is the stall's startNextDay
// PlayerCommands (Phase 20): takeLoan(t) · cheapSellerDay(t) → StallStep. Whether the player is broke is on every StallStep: lowCash() is the LowCashView, or null; not before a won lot is sorted
// ComeBackCommands (Phase 20a), as game.comeBack(): noteDay(clock), which commits nothing · meetVisitor(t) → StallStep, the haggle open · openLot(t) → AuctionStep · takeStarterLot(t) · putOffStarterLot(t) → StallStep. What the stall shows of them is on every StallStep: a SpecialView, and a StarterLotView or null
// RecordsCommands: dismiss(t, owedId) · dismissHint(t, hintId) · statsText(words, app) · noteTap(clock) · noteLeft(clock)   (the last three commit nothing; as built, Phase 21)

// logic.persist ───────────────────────────────────────────────────────────────
public final class SaveCodec {
    public byte[] encode(GameState state);          // header + JSON, literal keys (TD-27)
    public GameState decode(byte[] doc) throws SaveFormatException;
}
public interface SaveFiles {                        // core.persist.FileSaveFiles implements it
    byte[]  read(Slot slot) throws IOException;     // Slot: GAME, BAK1, BAK2, in the order a launch tries them
    boolean exists(Slot slot);
    long    writtenAtMs(Slot slot);                 // the file's last write: the restored card's time (Phase 13)
    void    moveToBroken(Slot slot) throws IOException;
    LoadingMarker interruptedLoad();                // what the `loading` marker says: a slot, and whether it was the save's second try; null with none (SV-6; Phase 13, the second try since Phase 23)
    void    beginLoad(LoadingMarker marker) throws IOException;   // writes the marker before a slot is tried; FileSaveFiles.endLoad() clears it after the first frame
}
// core.persist: the backups move through the writer's one queue, after the commits before them (Phase 13)
//   SaveDisk.rotateBackups(boolean onlyIfChanged)  bak2 <- bak1 <- game, each through a temp file and a rename;
//                                                 onlyIfChanged skips it when game equals bak1 (SV-8); never deletes to make room
//   SaveWriter.rotateBackups(onlyIfChanged, RotationListener, Poster)   RotationListener: rotated(changed), rotationFailed(problem)
// core.persist: Start over goes through the same queue (Phase 25; LC-4)
//   SaveDisk.wipe(List<File> folders)             those folders, then everything in save/, game.json last; throws if the phone keeps a file
//   SaveWriter.wipe(folders, last, WipeListener, Poster)   raises the generation, so a sink made before it drops its commits; `last` clears the
//                                                 settings once every file has gone. WipeListener: wiped(), wipeFailed(why)
public final class SaveLoader {
    public LoadOutcome load(SaveFiles files, ContentPack pack, int thisVersionCode);
}   // LoadOutcome.Kind: FIRST_LAUNCH, LOADED, REPAIRED, RESTORED_FROM_BACKUP, UNREADABLE, NEWER_SAVE

// core.platform: everything another app does for us ──────────────────────────
public interface PlatformServices {                 // android and lwjgl3 implement it
    float   fontScale();                            // Android's font scale: the default text size step (DESIGN §2.2)
    float   density();                              // screen pixels per dp: the stage's units (TD-37)
    void    shareImage(File png, String text, Runnable failed);   // a chooser (TRD §5.3); as built (Phase 21): failed runs on the render thread when nothing takes it, as composeEmail's noApp does
    void    shareText(String text, Runnable failed);
    File    cacheDir();                             // the app's cache: the deal cards in share/, the one folder the FileProvider exposes (Phase 21)
    void    composeEmail(String to, String subject, String body, Runnable noApp);   // HO-1; as built (Phase 13): ACTION_SENDTO, and noApp runs on the render thread when no email app takes it, so the game shows the address
    void    openUrl(String url, Runnable noBrowser);   // the policy, the terms and the Play listing (market://, then https); noBrowser runs on the render thread when nothing takes it
    AppVersions versions();
    Insets  safeInsets();                           // the system bars and the cutout, from the view's WindowInsets; never libGDX's (DV-3, U2)
    void    catchBack(boolean on, Runnable onBack); // Android 13+: android's own OnBackInvokedCallback, posted with postRunnable; below 13, setCatchKey (U1, TD-35)
    boolean backComesAsKey();                       // below Android 13, and Escape on the desktop: only then does core act on a BACK key (TD-35)
    void    excludeFromBackGesture(Rectangle... areas); // Android 10+: setSystemGestureExclusionRects, in screen pixels; the offer slider (IN-4)
    void    onFocusChange(FocusListener listener);  // pause the auction on focus loss (LC-6)
    void    onConfigChange(Runnable onChange);      // font or display size changed with no rebuild (LC-2): libGDX calls no resize(), so core re-reads fontScale() and density()
    File    filesDir();                             // the app's private files: the save lives in save/ (TRD §4.7)
    File    noBackupDir();                          // Android's no-backup folder, which Auto Backup never copies: the seen-save marker (TRD §4.10 step 5; Phase 13)
    FileSaveDisk.Replace replace();                 // how the temp file replaces the save: a rename on Android, a replacing move on the desktop (SV-4)
    void    post(Runnable task);                    // runs on this game's render thread through its own activity, never Gdx.app, which a duplicate launcher repoints (LC-1)
    void    tellScreenReader(String words);         // the game view's content description, and a live region (Phase 23; it was talkBackOn(): Android says the words by itself, so the game never asks)
    float   animatorScale();                        // "Remove animations" (DV-8)
}   // A hand-off nothing takes runs its Runnable, and the caller shows the address or URL instead (F16, F19 AC5). The planned HandOff result was never built (doc check 10).

public interface Haptics  { void pulse(int ms); }   // the caller, core.audio.Cues, checks the Vibration setting; libGDX's vibrate behind it (Phase 23)
public interface Sfx      { void play(SoundId sound, float pitch); void stopAll(); }   // as built (Phase 23): it was setMuted(boolean), but the Sound setting is PlayerSettings', kept once; core.audio.GameSounds implements it with libGDX's Sound. The pitch is Phase 30f's: 1 is the file's own
public interface SettingsStore { Settings load(); void save(Settings settings); void clear(); }   // clear: Start over, on the writer's thread
// The planned CrashNotes port was never needed: core.report.CrashNotes is a plain class over filesDir()/crash (Phase 25).

// later ───────────────────────────────────────────────────────────────────────
public interface BillingPort {                      // purchases, after G3: Play Billing 9 behind it
    void queryProducts(Set<String> ids, Callback<List<ProductOffer>> done);   // Play's names and prices (DR37)
    void launchPurchase(String productId);
    void queryOwned(Callback<List<OwnedPurchase>> done);   // at every launch (DR38)
    void acknowledge(String purchaseToken, Callback<BillingStatus> done);
    void setListener(PurchaseListener listener);
}
public interface AdPort {                           // M4, only if ads ship: Google Mobile Ads behind it
    void initialize(Runnable done);                 // called only after AdGate says yes (DR30)
    void load(String unitId, Callback<AdLoadResult> done);
    void show(AdShowListener listener);             // earned · dismissed · failed
}
```

**As built in Phase 6:** `newGame` takes this build's `versionCode` (the save's `writtenBy`) and no voice, which lives in the settings; `resume` needs no clock yet. A quick chip is passed back as the view's own `HaggleView.Quick`, since `core` may not name a `QuickButton` type in `haggle` (§2.3). `serve`, `askLastPrice` and the other command groups arrive with their phases. `Game.warmUp()` runs the codec once, unsaved, while the game loads (U5). There's no `nextOwed()` yet: `haggle().current()` shows a result still owed first (LC-3), which covers the slice's deal and Lesson.

**The turn.** `TurnRef` is the sequence number of the last command applied. A command carrying an older one returns `STALE_TURN` and changes nothing. That one rule absorbs double taps, two-finger taps and late callbacks (IN-1, HO-2). Every view carries the current `TurnRef`. A command that only the stall can give asks `Game.refuseAtStall(seen)` first, the one place that checks the turn and that the stall is what's showing (*Phase 20b*; it was written out six times). A haggle's commands ask `HaggleCommands.refuseInHaggle(turn)` the same way: the turn, and that a haggle is open (*Phase 22a*).

**Threads** (TRD §8):
- The render thread owns `GameState`.
- The writer thread only ever sees bytes.
- The art worker (*Phase 11*; `core.ui.style.ArtWorker`, named for the faces until Phase 15 drew items on it too) only draws canvases from a look, a mood and a size, or an art kit and a size, and hands Pixmaps back through `post`. It never sees `GameState` or GL. *Since Phase 21* it also writes a deal card's PNG and deletes the old ones, and *since Phase 30h* it draws the light behind the screens, a few times a market day.
- Android's main thread (intents, billing and ad callbacks) and the save writer hand work over with `PlatformServices.post`, never `Gdx.app.postRunnable`: a duplicate launcher repoints `Gdx.app` at itself, and its queue never runs (LC-1).
- Nothing is shared and mutable across threads.

### 3.2 Every outside service has a fake

| Port | Fake, in tests | What it can script |
|---|---|---|
| `Clock` | `FakeClock` | Wall time forward and back, time zones, monotonic time (TC-1, TC-2, MS-4) |
| `Rng` | `Rng.seeded(n)` | Exact replays (§7.1) |
| `SaveFiles`, `SaveSink` | `MemorySaveFiles`, `FaultySaveFiles` | A kill at each write step, a full disk, a failed rename, damaged bytes (SV-1 to SV-9) |
| `PlatformServices` | `RecordingPlatform` (`core`'s tests; *built in Phase 21*) | Nothing takes the hand-off (`noApp`); the exact text and picture handed to a share, to check they hold no IDs; the exact email a report hands over (*Phase 25*) |
| `Haptics`, `Sfx` | Recording fakes, in `CuesTest` and `WholeApp` (*Phase 23*) | Mute and vibration rules (F14); which moments are heard and felt |
| `BillingPort` | `FakeBilling` | Approve, decline, pending then approve, refund, the same purchase delivered twice |
| `AdPort` | `FakeAds` | No fill, earned, closed early, killed mid-ad |

### 3.3 One command, end to end

```mermaid
sequenceDiagram
  autonumber
  actor P as Player
  participant S as HaggleScreen in core
  participant G as Game.haggle in logic.game
  participant R as HaggleRules and Wallet in logic
  participant C as SaveCodec in logic.persist
  participant W as SaveWriter thread in core.persist
  P->>S: tap +10 percent
  S->>S: TapGuard locks input
  S->>G: quick(turn 41, PLUS_10)
  alt turn is stale, as after a double tap
    G-->>S: Rejected STALE_TURN, nothing changes
  else turn matches
    G->>R: respond(visit, offer)
    R-->>G: counter, accept or walk, with the reason
    G->>R: settle cash, stock, reputation, goal and loan if it's a deal
    G->>C: encode(state)
    C-->>G: bytes, header and CRC
    G->>W: commit(seq 42, bytes)
    G-->>S: HaggleStep, held until committed
    W-->>S: committed up to 42, posted to the render thread
    S-->>P: the customer reacts, the reason line shows
  end
  S->>S: TapGuard unlocks
  opt the write fails, for example a full disk
    W-->>G: commitFailed(42, STORAGE_FULL)
    G-->>S: SaveHealth UNSAVED, a lasting banner, play goes on
  end
```

The writer keeps at most one pending document. A newer one replaces an older one that hasn't started, and "committed up to 42" covers both. Every commit is the whole state (TD-04), so nothing is lost by skipping.

---

## 4. Errors: one strategy

**Two kinds, and nothing in between:**
- **Expected.** The world did something normal: a rule said no, the disk is full, a file is damaged, no app can take a share. These are **typed values**, shown to the player in DESIGN §7's words, and never exceptions past the layer that met them.
- **Bugs.** A broken invariant at runtime, a null the types promised away, an index out of range. **Not caught.** The process dies, the crash note is written, and Android vitals sees it.

### 4.1 The expected ones

| What happened | Typed as | Met in | What the player sees | Where |
|---|---|---|---|---|
| A rule refuses: over cash, too low, leading, godown full | `Rejected` | The domain, through `game` | Usually nothing: the view had already greyed the control out. `Rejected` is the backstop | — |
| A stale turn: double tap, late callback | `Rejected.STALE_TURN` | `game` | Nothing. The second tap simply does nothing | — |
| A write fails | `SaveProblem` STORAGE_FULL or IO, via `Game.commitFailed` | `core.persist.SaveWriter` | A lasting banner: "Couldn't save. Phone storage is full. Free up some space and the game will save again." | Every screen, until a commit succeeds (SV-5) |
| The save is damaged, a backup is fine | `LoadOutcome` RESTORED_FROM_BACKUP | `persist.SaveLoader` | "Couldn't read your save; restored your backup from <time>." | Launch |
| The save was repairable | `LoadOutcome` REPAIRED | `SaveLoader` | Nothing; noted for a report (SV-3) | — |
| Nothing is readable | `LoadOutcome` UNREADABLE | `SaveLoader` | "Couldn't read your save or its backups, so a new game has started." **Report a problem** on the card opens with "lost progress" and what the loader found | Launch |
| The save is from a newer build | `LoadOutcome` NEWER_SAVE | `SaveLoader` | The block card: Update on Play, or Write to us (SV-7) | Launch |
| Two launches in a row died loading the save, or one died loading a backup (*one was enough until Phase 23, BUILD-PLAN K36*) | The loading marker (SV-6) | `SaveLoader`, reading it through `SaveFiles.interruptedLoad` (`core.persist.FileSaveFiles` writes and clears it) | The restored-backup card | Launch |
| The save came through Android's restore | No `seen-save` marker in the no-backup folder (TRD §4.10 step 5) | `core.persist.SeenSaveMarker`, routed by `core.app.LaunchRouter` | "Welcome back. Your progress from <date> is here.", once | Launch |
| No app takes a hand-off | The hand-off's own `Runnable` (`noBrowser`, `noApp`, `failed`) | `PlatformServices` | "Couldn't share", or the address or URL to use instead | The card that asked |
| A line is missing in a voice (debug builds; release builds can't) | The English line | `core.text.Strings` | The English line | In place |
| *Purchases:* Play unreachable, cancelled, pending, refunded | `BillingStatus` | `BillingPort` | "Can't reach Google Play" · nothing · "Payment pending" · re-locked at launch | Shop |
| *Ads:* no ad | `AdLoadResult` NO_FILL | `AdPort` | "No ad right now" | The offer |

### 4.2 Bugs

- **`Check.state(condition, "what broke")`** throws `IllegalStateException` for anything that can't happen. No error codes or nulls for impossible states.
- **A bug can't corrupt the save.** A command commits only after it has finished (§3.3). If it dies halfway, the disk still holds the state from before the command, and the relaunch resumes there.
- **The crash handler** writes a crash note (the stack trace, at most 16 KB, no IDs), then hands the crash to Android's own handler, so vitals still counts it (TRD §4.7, flag 7). A crash while loading can't loop: the loading marker (SV-6) gives the save one more try, since the first death may be only a kill, then starts from the next backup. At worst, with the save and `bak1` both crashing, the fourth launch opens `bak2` (*Phase 23*).

### 4.3 How an error travels, from the disk to the screen

1. On the writer thread, `FileOutputStream.write` throws `IOException` (ENOSPC).
2. `SaveWriter` catches it and maps it: `SaveProblem.from(e)` is STORAGE_FULL for ENOSPC, IO for anything else. The partial temp file is never renamed (SV-4).
3. It posts the failure to the render thread, where `core.app.SaveResults` tells the game once, `game.commitFailed(42, STORAGE_FULL)`, then each screen's flow: its tap guard lets go, and its screen reads the save health (*Phase 15a*; before it, each flow told the game itself).
4. `Game.saveHealth()` becomes UNSAVED(STORAGE_FULL). State in memory is kept; play goes on (F15 AC4).
5. `core.app` shows the lasting error banner on every screen.
6. The next commit that succeeds posts `committed(n)`. Save health is OK again, and the banner goes.

**Loading works the same way.** A `SaveFormatException` (header, CRC, JSON, an unknown name, a migration) is caught inside `SaveLoader` and becomes a `LoadOutcome`. Its message goes into the "lost progress" report, which the player can read before sending.

### 4.4 The rules

- **No empty catch blocks.** Every `catch` does one of three things:
  - turns the error into a typed value, keeping the cause for a report
  - rethrows it
  - in the crash handler only: records it, then passes it on
- **Broad catches** (`catch (Exception` or `catch (Throwable`) are allowed in four places only: `SaveWriter`, `SaveLoader`, the crash handler, and the hand-off adapters in `android`.
- **The guard:** a `tools` test fails the build on an empty catch block, or a broad catch anywhere else. A comment inside the block doesn't count as handling.
- **Logging:** debug builds only, through one facade (TRD §10); release builds log nothing. The age and consent record, purchase tokens and ad IDs are never logged.

---

## 5. Reuse

| Shared | Where | What it holds | Used by |
|---|---|---|---|
| Money and numbers | `logic.kernel`: `Money`, `Bp`, `BazaarSteps`, `IndianNumberFormat` | Exact arithmetic; basis points rounded half-up; bazaar steps; ₹1,25,000, ₹2.5L, ₹1.2Cr; the minus sign; ASCII digits whatever the phone's language (DV-1) | Every feature, `core`, `sim`'s reports, Share my stats |
| Dates and time | `logic.kernel.Dates` | Calendar days (`floorDiv`, TRD §4.2); ISO dates for the stats; "24 Nov 2026" on screen; `Locale.ROOT` throughout (CL-3) | `day`, `records`, `core` |
| The 15 components | `core.ui` | DESIGN §2.7's set, each with its states: Button, Quick-offer chip, Offer slider, Price tag, Face, Speech line, Meter, Panel, Modal card, Banner, List row, Empty state, Skeleton, Item drawing (Phase 15), the genie (Phase 30d) | Every screen |
| What the genie says | `logic.game.GenieWords` (*Phase 30d*; PRD F22): from the same views the screens draw, one `GenieMoment` (a mood and its line IDs), returned as `GenieSays`. **It takes views, never `GameState`, so no hidden number can reach it** (DR7, DR19). Nothing is rolled or kept: the same view always gives the same words, so the save holds nothing new and the replays don't change | The haggle, the results, the auction, the stall, the kanakku, the tier-up, the tips card |
| The genie's drawing | `core.art.GenieArt`: the art kits `genie:<pose>`, drawn by the art worker like an item and kept by `ItemTextures`. `core.ui.style.GenieTextures`, held by `Styles`, is null when he's turned off, and that's how every screen knows. `ArtWorker` draws him only while no face, item or deal card is waiting: a customer's face carries their mood, so on a slow phone it comes first | `core.ui.Genie` |
| A card's own button | `core.ui.ModalCard`: `ACTION`, `actionOf` and `setBusy` (*Phase 22a*, from five screens' copies) | The button a card is there for, found by its name, and busy with the rest of its screen while a command saves | Every card with an action, and the screens that show one |
| The screen frame | `core.ui.ScreenFrame` (Phase 15a; the haggle, the stall and Inspect each laid it out until Inspect made the third copy) | The top bar; a bar under it, if any (the stall's goal); the middle, which scrolls up and down only (DV-2); the bottom panel, its fill to the screen's edges; all inside the safe insets (DESIGN §6). It keeps the save's error banner, which each screen puts at the top of its middle, scrolled to (SV-5), stopping any fling first, or the leftover fling carries the banner back out of sight (*Phase 19*), and says whether the last save worked. A screen fills the bars and gives the middle; `cashBar` is the top bar most screens have (a button, the coin and the cash), and `column` starts a middle whose first row waits for the banner, which `saveHealth` then shows by itself. A screen laid out another way (the haggle, the stall, the auction) shows the banner in its own `saveHealth` (*Phase 22a*). At each layout `fit(tight, narrow)` tells a screen whether it's short for its text size, by `ScreenFit`, and the haggle, the auction and the stall lay themselves out tighter (*Phase 23a*). A hook after the layout runs the haggle's "Earlier offers" and its slider's gesture exclusion. The Pause card over the haggle and Inspect is one class too, `core.haggle.PauseCard` | The haggle, the stall, Inspect, and every screen after them |
| Effects (*Phase 30e*; PRD F23) | `core.ui.fx`: `Beat` (the time since something happened; asks for frames only while it runs, DV-5), `CountUp` (a number that counts once), `Arriving` (one of several that come in turn), `Petals`, `MarigoldRow`; the marigold itself is `core.art.MarigoldArt`. `core.ui.style.Seen`, one in `Styles`, remembers what the player has been shown, so a thing is new once. **A label always holds its final words, and an effect draws over its own place and is never a child of the screen:** so whatever reads the screen is right at any moment | The haggle, the results, the auction, the stall, the kanakku, the tier-up |
| The light (*Phase 30h*; PRD F23) | `core.ui.Backdrop`, one actor at the back of the stage, which the shell makes once and puts back at each rebuild; `core.art.LightArt` draws the picture (TRD TD-42) | It's told the hour before each frame (`Launch.timeOfDay`). Another hour, or another screen size, is one picture drawn on the art worker, faded in over the last; then it asks for no frame (DV-5). **Every screen's own background is clear, so the light is seen through it:** a screen that paints one over its whole area hides it | Every screen |
| What a finger presses (*Phase 30h*; DESIGN §2.4, "The lip") | `core.ui.style.Lip`, a drawable: a face on a 4 dp foot, the face alone, or the face gone down onto its foot, all inside the size it's given. `core.ui.GameButton` and `core.ui.TapTile` use it | Going down is only drawn: neither the button's place nor where a tap lands changes | The buttons; the slot, lot and voice tiles |
| Styles | `core.ui.style` | `Palette` (read from `palette.json`, §9), `Space` (4–48), `Type` (DESIGN §2.2's styles × the text-size step: the face, the size, and since *Phase 30g* whether it's painted and whether its figures stand in cells), `Shade` (what a painted letter stands on, by its colour; *Phase 30g*), `Radius` (4, 8, 24), `Motion` (durations and easing; one instance in `Styles` answers how long a fade takes and whether things move, from "Remove animations" as it is then: *Phase 23a*), `Surfaces` (the one shadow and the scrim), `Drawables` (the rounded fills, shadows, thumb and marks, drawn in code at the screen's density by `core.art`), and `Styles`, which holds them all for one density and text size | Every component |
| Behaviours | `core.app` | `TapGuard` (input locked until "committed"), `ScreenFlow` (every screen's flow extends it: the held step, busy, and each of the writer's answers shown on the screen; *Phase 17a*, once the auction's made the third copy). **A flow keeps the last display that attached to it, on the stack or not.** A flow that can open a screen when it renders must be told when its display goes for good, or it opens one twice: only the haggle's can, so `ScreenLinks` calls `HaggleFlow.detach` as a haggle ends (*Phase 23's code review, BUILD-PLAN K39*). Press feedback (0.97 within 100 ms), `RenderOnDemand` (the stage acts on the real frame time, so animations run on time below 30 fps too (DV-5); a frame longer than 100 ms, such as the first after an idle spell, acts as 1/60 s, so nothing jumps: U4; and a frame that leaves the layout unsettled, as a wrapped line finding its next line does, asks for another, since libGDX leaves the retry to a parent that has already laid out: Phase 11's code review), the safe area, reduced motion | Every screen |
| Words | `core.text.Strings` | Lines by `LineId` in the chosen voice, with the English fallback, from `assets/strings`; placeholders filled with `kernel` formats. A line about the customer comes through the view (`aboutCustomer`), never by a screen handling a gender (TRD TD-39) | Every screen |
| Validation | `persist.Invariants` and `Repairs` for the save; `tools.ContentValidator` for content | **One parser for content:** `persist.ContentPackReader` is what the game loads *and* what the validator checks | The game, the build |
| The API client | `logic.game.Game` | The only door to the rules | Screens, `sim`, `devtools` |
| Hand-offs | `core.platform.PlatformServices` | Share, email, browser, Play listing | Settings, Deal result, the launch cards |
| Sharing | `core.share.Sharing` (*Phase 21*) | A deal's card with its words, or the stats: one share at a time, a second tap within a second ignored, the slow parts on the art worker, and "it failed" back on the render thread | Deal result, Settings |
| Test helpers | `logic/src/test`: `FakeClock`, `MemorySaveFiles` (files in memory, with the marker and what was moved), `FixtureBuilder` (valid saves, CRC and all), `Replays` (lists `replays/*.txt` and plays them through `game.Replay`). `core/src/test`: `Content` (the real pack and strings), `Clocks.SLICE_DAY`, the one fixed clock (*Phase 11a*), and `FaultySaveFiles`, real files that fail a marker write or a move on cue: it lives in `core` because it wraps `FileSaveFiles` (*Phase 13*); `RecordingPlatform` and `PlainSharing`, sharing with a blank card and no second thread (*Phase 21*); `core.app.WholeApp`, the app as a launch makes it, over real save files, with nothing drawn (*Phase 23*; §7.6) | — | Every test level |
| Golden replays | `logic.game.Replay` (Phase 11; it was test code, and the phone made the third copy): parses a replay, applies its commands through `Game`, and reads a save's hash, its header CRC (Phase 9). It stops at the first check that fails, a hash that differs or a command the rules refuse, and reports where, rather than playing on against the wrong state (Phase 11's code review) | — | `logic`'s and `core`'s replay tests; the dev menu, which prints the hashes on the phone (LLD §7.5, slice 6). The files stay `logic`'s test fixtures; `devtools` carries a copy as resources (its `copyReplays` task), so only debug builds and the desktop window have them. A replay's game runs on the replays' own day (the slice day) and versionCode 1, so its hashes don't depend on the build that plays it |
| Habits | `logic.game.Habit`, `Habits`, `HabitTable` and `HabitMatch` (Phase 11; they were `sim`'s): a habit plays the same way against everyone, from what the screen shows, through the real rules. Moved, not copied, though the rule above says copy on the second use: the lab must play the tournament's exact habits, or tuning in it would mislead | — | `sim`'s tournament (DR11); the haggle lab |
| The haggle lab | `logic.game.HaggleLab` (Phase 11): one habit against a customer type, an item, a way and a seed, round by round, **with the walk-away price**; and a week of customers by personality and gender (F3 AC3) | — | `devtools` only, by the guard (§2.3): its `LabScreen`, and the `FaceSheetScreen` for each type's look. A week is 56 customers, 8 a day [A] (the kanakku's most, TRD §4.9) for 7 days, through the real `Game`, the player taking each price the cash covers |
| Faces | `core.art.FaceKit` (Phase 11): a `Look` from a face's seed and the customer's gender (*Phase 20a:* the seed, from `game.Regulars`, mixes the visit's ID, or a regular's, with `GameState.createdAtUtcMs`. **So nothing may ever rewrite that field, a migration included:** every face in that game would change; *written down by doc check 9*), and the face for a look and a mood, in the kit's parts (DESIGN §2.7, component 5). `core.ui.style.FaceTextures`, held by `Styles`, draws a customer's five on a worker and uploads them on the render thread (TRD §4.10). The dev screens draw their own (`devtools.DevFaces`), never the styles', which hold the haggle screen's customer | — | `MoodFace`; the lab's face sheet |
| Items' drawings | `core.art.ItemKit` and `ItemShapes` (Phase 15): an art kit, `shape:material`, drawn as one of 14 silhouettes in its material's colour (DESIGN §2.7, component 14). `core.ui.style.ItemTextures`, held by `Styles`, draws each kind and size once on the art worker, uploads it on the render thread, and keeps it for the styles' life: at most 40 kinds at the screens' sizes, about 4 MB at density 2. The dev tools' item sheet draws its own | — | `core.ui.ItemPicture`; the item sheet |
| Drawn textures | `core.art.CanvasTextureData` (Phase 11): a managed `TextureData` that keeps the recipe of its canvas and draws it again whenever libGDX reloads textures, after a lost GL context (K15, LC-5) | — | `Drawables`, the tag, the faces, the items, the light |

**The rule: look in shared code first, and extract on the third copy, not the first.**
- The first two copies stay where they are, each with a comment naming the other. The third copy gets extracted.
- **What doesn't count as a copy** (*doc check 10*): the views' and steps' fields and getters (`itemDefId`, `artKit`, `cash`…). Java 8 has no records, and each view says for itself what its screen may show.
- **The exception:** the components and the styles exist from slice 1, because DESIGN defines them before any screen does (13 then; the 14th, the item drawing, came with the item kit in Phase 15).
- **No `utils` or `helpers` package.** A shared thing is named for what it holds.

---

## 6. ⭐ The hot paths

Every number comes from TRD §0:
- the save is ~15 KB, at most 50 KB
- the godown holds at most 60, plus one lot (≤ 5)
- 5–8 customers a day, and a special visitor at most (*Phase 20a*), at most ~8 rounds each, 2 rivals
- 40 items (150+ later); ~1,500 lines per voice
- targets: tap to reaction ≤ 100 ms at p95; a frame ≤ 33 ms; the save loads in ≤ 100 ms

| # | Path | Data structure | Algorithm | Cost at TRD §0 | Backed by |
|---|---|---|---|---|---|
| 1 | **Every command:** a rule step, then encode, CRC and write | The `GameState` graph; one reused output buffer | Encode with `JsonWriter` in key order; CRC32; hand the bytes to the writer | O(save size): ~15 KB. Measured in Phase 5 (U5, U6): the encode takes p50 3–6 ms, p95 12–22 ms on the render thread when warm, and 30 ms on the first tap after a cold start. The write, fsync and rename take p95 8–20 ms on the writer thread. Both fit under the 150–300 ms reaction. ~30–50 commits per game day | One commit per command; a pending document coalesces (§3.3). Measured by the dev overlay's commit time (U6) |
| 2 | **Launch:** the save, then the content and words | Three files of ≤ 50 KB each; the pack (~0.5 MB of JSON); two voices' strings | Header and CRC before parsing; migrate step by step; repair; build the indexes once | Save ≤ 100 ms: a 50 KB save is checked and decoded at p95 16 ms on `LowEnd_A9` (Phase 5). The 0.5 MB pack takes p95 26–50 ms on the emulators; no cheap phone was measured (BUILD-PLAN K48). The strings are small. **Measured in Phase 6** (debug build, emulator): about 4 s from the tap, of which the window ~2 s, the styles ~0.4 s and the screen with its face ~1 s (the art drawn in code, row 13), the fonts 0.2 s and the save 0.1 s (BUILD-PLAN K6) | `ContentPack`'s hash maps by permanent ID, built once and iterated in pack order (TRD §4.3). Only the chosen voice and English load (TRD §12) |
| 3 | **The auction tick**, every frame while bidding | `Auction` with 2 `RivalState`s | Each rival decides from its fixed estimate, budget and risk; the step is at most 100 ms (HE-5) | O(rivals) = 2, well under 0.1 ms a frame. A commit at each bid (DR17), the peek's end, the hammer, a pause and a resume; never for the clock alone. The frame's tick makes no view (`AuctionCommands.advance`), and the screen's figures are cached text (*Phase 17*) | — |
| 4 | **A haggle round** | `Visit`, `Haggle`, the personality's numbers | Respond, move mood and patience, pick the reason line | O(1), plus choosing among ≤ ~20 lines | Lines by `LineId` (hash map) |
| 5 | **Planning a day; making a lot** | The market's lists of customer types and items | Weighted choice; drawing a lot is sampling without replacement | 5–8 visits × (≤ 8 types + 40 items) ≈ 400 steps; a lot is 3–5 draws from 40. Once a day, twice with a special lot | `ContentPack`'s lists and its maps by ID (*doc check 9: `ContentIndex` was planned and never needed*) |
| 6 | **The godown list** | ≤ ~70 `OwnedItem`s | Filter by category, then sort by key, then `id` | O(n log n) ≈ 450 comparisons, **only when the screen opens or the filter changes**, never per frame. Rows are built once, and only those in view are drawn: `core.ui.ListMiddle` passes on what the scroll pane says is in view (*Phase 18:* without it every frame drew all 60, at nearly four times the CPU time) | The soft limit keeps n small (F9). At 600 (TRD §12), a recycled list that draws only visible rows |
| 7 | **Item lookups all day** | `Godown`'s hash map by `id`; display slots as an array | Direct lookup | O(1) | Rebuilt at load, kept in step by every add and remove |
| 8 | **Records:** best deal, found counter, hints, regulars | Best deal: one record. `discovered` and hints: sorted ID lists. Regulars: a sorted map | Compare once per deal; binary search, then insert | O(1) per deal; O(log n) for n ≤ 40 (150 later) or ≤ ~30 | These *are* the deduplication: once per item, once per hint (§7.10) |
| 9 | **Drawing a frame**, the real per-frame cost | Each face is drawn once, into a texture, when the customer arrives (TRD §4.10); text sits in cached glyph layouts | Draw textures and the scene2d stage; redraw only while something moves or after input (DV-5) | Frame ≤ 33 ms at p95 on LowEnd_A9; the auction's was 19–22 ms there, compiled (U11, Phase 16). **Nothing allocated per frame:** no string building, no `String.format`, no `new` in `act` or `draw` | The drawn textures, kept until a density or font change (TRD TD-40); `RenderOnDemand` |
| 10 | **Filling a line** | Template plus arguments | Replace the placeholders | O(length), once per line shown, cached for the screen | — |
| 11 | **The content validator** (build time) | A hash set of banned words; a bit set of baked code points; the longest value of each placeholder | Split each line into words once and look each up; worst-case fill per line (CL-2) | O(total characters): milliseconds for 3 × 1,500 lines, under a second at 10× | — |
| 12 | **The simulator** (off the phone) | The real `logic` | Bots × days × customers × rounds | 7 bots × 10,000 days × 8 × 8 ≈ 4.5 million steps: seconds [A] | Objects reused between rounds |
| 13 | **Drawing the art in code** (TRD TD-40), at launch and on a font or display-size change | `core.art`'s canvas of premultiplied floats | A signed-distance ramp per edge; one bulk copy into a Pixmap; the shadow's opacity blurred at half a pixel per dp | Measured in Phase 6 (debug build, emulator): the styles ~0.4 s, the face ~0.5 s. Phase 10 on `LowEnd_A9`, not debuggable: the styles 84–171 ms as first installed and 14–27 ms compiled; a 192 px face 8–33 ms compiled (U12). A face is drawn on a worker when its customer arrives, never mid-haggle (TRD §4.10) | BUILD-PLAN K6, K15 |

**Not in this app:**
- **Search, ranking, feeds, matching:** none. The godown filter is a pass over ≤ 70 items. "Best deal" is a maximum, by profit, then the lowest `seq`.
- **Scheduling:** none in v1. There are no timers (DR25). After G3, at most one local notification a day.
- **Offline sync and conflict resolution:** none. One phone, one writer. Android's Auto Backup copies whole files, and a restore takes one phone's copy, with no merging (DC-3).
- **Deduplication:** the sorted sets in row 8, and purchases by product ID (DR38). The waitlist is deduplicated in the owner's spreadsheet (MS-1).

**Nothing in the save grows without limit** (TRD §4.1: data per player stays flat):

| List | Its limit |
|---|---|
| The godown | 60, plus one lot |
| Today's deals | 9, with a special visitor's; copied into the kanakku at day end, cleared the next morning |
| Items found | 40 (150+ later) |
| Hints seen | ~30 |
| Regulars | 3 |
| Owed results | 4: one of each kind |
| Crash notes | 3 (not in the save) |

**The rules that keep it this way:**
- No sorting, filtering or `new` inside `render` or `act`.
- No `contains` or `indexOf` inside a loop over another list: build a set first.
- No scanning a list when an index exists (`ContentPack`'s maps, `Godown`'s map).

---

## 7. ⭐ The test strategy

**Each slice ships with its tests (§7.5). A slice isn't done until its tests pass in `./gradlew check` and its screenshots pass DESIGN §10.** There is no "tests later".

### 7.1 CODE: unit tests

JUnit 5, in `logic`, `tools` and `core`. `core`'s tests run on the JVM with no GL (Phase 6): the writer with real files (§7.2), the screens' flows (`HaggleFlow`; `StallFlow` from Phase 14), the art canvas, and since Phase 23 the whole app with nothing drawn (§7.6). No network, no device. The whole suite runs in seconds.

| What | How |
|---|---|
| **Every rule in PRD §7** | A test class per rule, named for it (`rules/Dr08…Test`), with the cases from the PRD and EDGE-CASES. Example: `dr08_patienceOut_offerMeetsLine_accepts` |
| **Money** | Table-driven: ₹0, ₹1, −₹350, 99,99,999 → "₹1Cr", `Long.MIN_VALUE`; basis points rounded half-up, negatives included; bazaar steps; every quick button moves at least one step (DC-1) |
| **Time** | Calendar days across time zones; dates on screen and in the stats, run with the default locale set to `mr-IN`, `bn-IN`, `ur-IN`, `ar-EG` and `tr-TR` (DV-1, CL-3); play time counts only near a tap (MS-4) |
| **Validation** | Content validator fixtures: encodings and invisible characters (IN-2), gender variants (CL-1), worst-case fill (CL-2), whole-word banned words (CL-4), a giveaway clue for every fake (DR21). Save invariants and repairs, with a fixture for each boundary state (SV-3) |
| **The codec** | A round trip. Every `saves/v<N>.json` migrates, and its values are compared (SV-1, TRD §6.3). Renaming a field must make a test fail |
| **Determinism** | `replays/*.txt`: a seed plus a script of commands, ending in an expected hash of the state. The same replay, run from the dev menu on the phone, must print the same hash, which proves the phone's runtime matches the JVM's (TRD §4.3) |
| **Properties** | Over 1,000 seeds × every personality: walk-away ≥ scrap value plus the margin (HE-2); "Last price?" and call-back prices on the customer's side of the line (HE-10); cash never below ₹0 (DR2) |
| **Guards** (in `tools`) | Dependencies (§2.3); empty or broad catches (§4.4); Android 7 APIs (SV-2); file size and the palette (§9); price literals (DR37); FileProvider paths; both backup-rule sections (BR-2); `ids-ever-shipped` |

### 7.2 INTEGRATION: the real parts, together

Here an "endpoint" is a command, and the "real test database" is real files. Each test runs the real `Game` with the real `SaveWriter` thread, writing to a temporary folder. `FaultySaveFiles` breaks things on cue.

| What | The test |
|---|---|
| **A kill at every step of a commit** | Before the temp write; after it but before fsync; after fsync but before the rename; after the rename but before the callback. Then reload. The state is from before the command or after it, never between (IDEA H4-11; PRD §7.10) |
| **A full disk** | ENOSPC → UNSAVED; the next commit succeeds → healthy again (SV-5) |
| **Coalescing** | Three commits queued; "committed up to n" covers all three |
| **Backups** | They rotate at day end. Loading twice leaves `bak2` on the older day (SV-8) |
| **Launch routing** | Every `LoadOutcome`, from fixtures: a damaged `game.json`; all three damaged; a newer `writtenBy`; the loading marker present (SV-6, SV-7) |
| **Start over against a queued write** | With a slow writer (LC-4), and a kill after each delete: the old game whole, or gone (`StartOverWipeTest`, `StartOverTest`) |
| **One writer per process** | A second writer on the same folder refuses to start (LC-1) |

**"User A can't read or change user B's data."** There are no users and no server. The boundary that matters is between this game and every other app on the phone, and it's **tested, not assumed:**
- **Exports:** only the launcher, plus AndroidX's `ProfileInstallReceiver` behind `DUMP`, is exported. The merged-manifest guard checks it (BR-1).
- **Sharing:** the FileProvider exposes `cache/share/` and nothing else (the paths test).
- **The sandbox:** on the device, `"$ADB" shell cat /data/data/$PKG/files/save/game.json` is refused without `run-as` (from memory; confirm in slice 3).
- **No internet:** v1 has no `INTERNET` permission (`aapt2 dump permissions`, IDEA H4-1).
- **Backups** carry only the save, its two backups and the settings, in both rule sections (H4-13, BR-2).
- **No IDs leave:** the share text, the report email and the crash notes hold no IDs. `RecordingPlatform` checks the exact text.

**Every Hardening rule gets the test IDEA H4 names: the way around it, tried, and refused.**

| H4 | Rule | The way around it, tried | Level · slice |
|---|---|---|---|
| 1 | v1 sends nothing | A library that merges in `INTERNET`: `checkMergedManifest` fails. On the release bundle, `aapt2 dump permissions` lists only `VIBRATE` and AndroidX's own | Build · 15, 16 |
| 2 | No ads SDK for under-18s | A 2010 birth year: `FakeAds` records no start, and offers become Periyappa's tip. Every gate combination in unit tests | Code + integration · A1 |
| 3 | No ad without consent | Allow, then withdraw: no loads. Relaunch: no start. Notice version +1: asked again | Code + integration · A1 |
| 4 | Testers never see real ads | A real unit ID in a non-release build: `checkAdIds` fails. Testers' phones are AdMob test devices (TD-32) | Build · A2 |
| 5 | A reward only for a completed ad, once | Close early: nothing. Kill mid-ad: nothing granted, nothing lost. Earned twice: once, by the nonce | Code + user · A2 |
| 6 | At most 12 ads a day | The 13th is refused. The clock set back: the count stays. The next day: reset (`cmd alarm set-time`, §7.3) | Code + user · A2 |
| 7 | No gambling, money-game, loan or adult ads | A screenshot of AdMob's blocked categories and the "T" rating; the code also sets "T" | Release check · A2 |
| 8 | Nothing sold becomes cash; no paid randomness | Grant every product: cash, stock, reputation and progress don't change. Play Console's product list equals `Catalogue` | Code + release check · P1 |
| 9 | Prices shown are prices charged | A ₹ literal in shop code: the guard fails | Code · P2 |
| 10 | Grant only what's paid; acknowledge; restore; re-lock | License testers: approve, decline, the slow card (pending, nothing until paid); refund a test order → re-locked at the next launch; nothing auto-refunded after 3 days | User, on Play · P1 |
| 11 | Saves are never lost or damaged | A kill at every commit step; a damaged file; a full disk; every `saves/v<N>.json` | Integration · 3, 16 |
| 12 | Start over leaves nothing behind | After Start over, `"$ADB" shell "run-as $PKG ls -R files"` shows only AndroidX's `profileInstalled`; the next launch is a first launch | User · 15 |
| 13 | Age and consent are never backed up | Parse both rule files, both sections. On two emulators: back up, restore → the save returns; age and consent are asked again | Code + user · 15 (consent: A3) |
| 14 | Offline timers can't be skipped (after G3) | Clock forward: capped. Clock back: ignored | Code · after G3 |
| 15 | No line breaks the content rules | A banned word in each voice: the build fails | Code · 2, 13 |
| 16 | Sharing sends nothing by itself | Share opens the chooser; cancel sends nothing | Integration + user · 11 |
| 17 | The listing and Data safety match the build | The release checklist: merged-manifest permissions, Data safety and PRD §8.5 agree | Product · 16 |
| 18 | Waitlist emails used once, then deleted | The owner's dated reminder and the requests log | Owner · — |
| 19 | Anything between players gets a server first | A design review, before such a feature is planned | — |

### 7.3 USER: the real thing, on a device

**Where it runs:**
- the `Medium_Phone_API_36.1` emulator, every slice
- `LowEnd_A9` (Android 9) for speed and older insets: slices 1 and 14
- your phone at every milestone
- an API 24 image before the closed test (*done in Phase 28: U17*)

**How the agent runs it, with CLAUDE.md's verified commands:**
1. Start the emulator in the background, and wait for boot with the loop in CLAUDE.md.
2. `./gradlew :android:installDebug`.
3. **Put the screen's fixture in place.** Fixtures are save files with a valid header and CRC. *As practised (doc check 9):* each phase has made its own for its proof and not kept them; the committed `fixtures/screens/` folder and its `FixtureBuilder` were planned and aren't built. Every state is reachable without a single tap, through the real load path:

   ```bash
   "$ADB" push <fixture> /data/local/tmp/f.json
   "$ADB" shell "run-as $PKG sh -c 'mkdir -p files/save && cp /data/local/tmp/f.json files/save/game.json'"
   ```

   Writing through `run-as` is verified (EDGE-CASES §7). The copy from `/data/local/tmp` is verified too (Phase 5, U8). This works on debug builds only.
4. Launch: `"$ADB" shell am start -W -n $PKG/io.github.rameshkumark24.bazaarboss.android.AndroidLauncher` (the class is written in full since `.dev`, BR-5).
5. Screenshot: `"$ADB" exec-out screencap -p > shots/<screen>-<state>.png`. Open the PNG and answer DESIGN §10's 16 questions. A "no" is a bug.
6. **Repeat in the hard settings:**
   - XL text on a 316 dp screen: `settings put system font_scale 1.3`, XL in Settings, then `wm density 546`
   - both navigation modes: `cmd overlay enable-exclusive …`
   - after process death: Home, then `am kill $PKG`, then relaunch

   Every one of these commands is verified (EDGE-CASES §7).

**The journeys:** APP-FLOW Part 2's four journeys (first open, a market day, coming back, the first purchase), end to end:
- Taps go through `"$ADB" shell input tap X Y`, with the coordinates read off the screenshot, or by hand.
- A screenshot at every step.
- The taps are counted against APP-FLOW's targets: 3, 3, 4 and 3.

Maestro would script these taps; it waits for your yes (TRD §1.3).

### 7.4 PRODUCT: does it do the job?

- **Each feature's acceptance criteria** (PRD F1–F21) are checked at the milestone that finishes the feature: by the agent on the emulator where that's possible, and on your phone where it isn't. F20 AC3 was measured on a 2 GB emulator and your phone, as you decided (Phase 29a).
- The results go into the milestone report, with what to test on the phone and the known issues (CLAUDE.md).
- **G1, G2 and G3** are measured exactly as PRD §12 says.

### 7.5 What each slice owes

| Slice | CODE | INTEGRATION | USER | PRODUCT |
|---|---|---|---|---|
| 1 Project, fonts, ₹ | `kernel`: money, dates, locales; the guards | Build guards: allowlist, exports | The font test screen at S, M, L and XL, at 316 dp, in both navigation modes | — |
| 2 Content, validator | Validator rules | CSV → pack → loaded by the game | The text test screen in 3 voices | — |
| 3 Saves | Codec, migrations, invariants and repairs; the locale round trip | Kill points, full disk, coalescing, backups, launch routing, the loading marker | Launch cards from fixtures: restored, unreadable, newer | F15 |
| 4 Haggle engine | DR6–DR14, F2, properties | Golden replays | — | — |
| 5 Personalities, simulator | DR11 tournament with 7 bots (HE-3); no dead end | The simulator's report, committed | — | — |
| 6 Haggle screen, haggle lab | View builders | The replay hash on the phone | The haggle screen in every state; journey 1 | **G1** (5 people) |
| 7 Items, inspection | DR20, DR21, Q4's cost | — | Inspect's states | F4 |
| 8 Auction | DR15–DR19; HE-4 to HE-6 | The tick clamp under a stalled frame | The auction's states | F5 |
| 9 Reveal, Sort, godown | The soft limit; Sort's decisions | A reveal resumed after a kill | Reveal, Sort; the godown's two empty states | F5, F9 |
| 10 Day loop, stall, goal, floor | DR3, DR4; F7; F11 | No dead end in the simulator | The stall's three states; broke | F6, F7, F11 |
| 11 Kanakku, hooks, deal card | DR26–DR29; play time | Clock changes with `FakeClock` | Kanakku; the deal card image; H4-16 | F10, F12 |
| 12 Voice picker, settings, back, resume | The back policy table, against APP-FLOW §1.7's own rows (`BackTableTest`; *Phase 23*) | A kill on every screen (`RelaunchTest`; *Phase 23*) | Journeys 1–3; Settings; XL | F1, F13, F14, F15, F16 |
| 13 Dialogue in 3 voices | The validator on all content; which line each personality picks (`DialogueTest`); every line a customer says, measured in the speech line's own typeface (`SpeechFitsTest`: two lines at M, three at XL on 316 dp; *Phase 26*). *Phase 27:* no voiced line is missing from any voice (`EveryVoiceHasEveryLineTest`); every voiced line drawn on a screen is the chosen voice's own (`EveryVoiceTest`); no word in one is wider than its place at XL on 316 dp (`VoicedWordsFitTest`), and every hint ends above the panel there (`HintsFitTest`); when the rivals speak (`F05RivalsSpeakTest`) | — | The haggle in every voice, at XL on 316 dp | The Hinglish read (CR18) |
| 14 Tuning, cheap phone | Pacing in the simulator | — | Frame time and cold start on LowEnd_A9 and the owner's phone | Check 3's prediction, committed (MS-5) |
| 15 Reports, Start over, guards | The stats text; the report body has no IDs | The Start over race; backup rules, both sections; the exports allowlist | Report and Start over cards; H4-12, H4-13 | F17, F18, F19 |
| 16 Release build | The two-release save test (SV-1) | `aapt2 dump permissions` on the release bundle | The full screen sweep on the **release** build (R8) | Every v1 criterion; H4-17 |
| 17 Fixes during the closed test | A regression test for each bug | — | — | **G2** |
| P1–P3 Purchases | `Catalogue`, `Entitlements`; H4-8, H4-9 | `FakeBilling` scripts | License testers (H4-10); the shop's states; journey 4 | F21 |
| A1–A3 Ads, only if they ship | `AdGate`, `AdCap`, `RewardNonce` | `FakeAds`; network checks | Offers, age, consent; H4-5, H4-6 | DR30–DR34 |

**Three tests over the whole game** (*the final check, 2027-01-02*), for the gaps that would hurt most:

| Test | What it holds |
|---|---|
| `Dr01EveryRupeeIsAccountedForTest` | Money. Whole games are played a tap at a time, by every habit, and after each tap the saved cash is what the screens said it would be |
| `AKillAnywhereTest` | Lost work. A game closed and opened again after every tap has the same save, byte for byte, as one that never was |
| `NothingIsSentGuardTest` | Other people's data. The shipped source names no network or identity API, and only `AndroidPlatformServices` hands anything to another app |

The first two play through `logic.testing.WholeDays`.

### 7.6 What we deliberately don't test

| Not tested | Why |
|---|---|
| Pixel-exact screenshots | Fonts and GPUs render slightly differently on the emulator and on phones, so pixel diffs would fail at random. For one person, a diff harness costs more than it catches. Screens are judged against the checklist instead. Revisit if a visual regression gets through twice |
| How libGDX, Android, Play and AdMob themselves behave | We test how we use them, through the ports and fakes, not them |
| What a screen looks like, in JVM unit tests | It needs a GL context, and libGDX's headless backend is a download (U18). Screens are kept thin, and the USER level covers their look. **What they do is tested** (*from Phase 19a; whole screens since Phase 23; rewritten by doc check 11*): `core.testing.FakeGl` stands in for GL with calls that do nothing, so a component can be made and laid out (`GameButtonTest`, `ModalCardTest`, `ScreenLayerTest`). `core.app.WholeApp` runs the real launch, flows, screens, router and cards on it: back on every screen (`BackTableTest`), a kill at every place (`RelaunchTest`), the sounds' moments (`CuesInPlayTest`), and the same words on a short screen (`ShortScreenTest`). **After a relaunch, play on through the next screen too:** K39 was one step past where `RelaunchTest` stopped |
| Load and scale | No server. Ten times the players changes nothing on a phone (TRD §12) |
| One user seeing another's data | No users, no server. §7.2's boundary tests take its place |
| TalkBack reading the game | A known limit (PRD §5). Only the one announcement is tested |
| Network conditions in v1 | There's no internet permission |
| Every phone model | The emulator, LowEnd_A9, API 24 and your phone; Play's pre-launch report adds a few real phones, free |
| iOS | Not planned |

### 7.7 How each level uses CLAUDE.md's commands

| Level | Commands | Proof |
|---|---|---|
| CODE | `./gradlew :logic:test`; `./gradlew check` runs everything | `BUILD SUCCESSFUL`; every rule's test named in the output |
| INTEGRATION | `./gradlew check`; `aapt2 dump permissions` on the built APK; on the device, `adb shell cat` on the save, which must be refused | The same, plus the permission list |
| USER | Start the emulator · wait for boot · `installDebug` · fixture through `run-as` · `am start -W` · `exec-out screencap` · EDGE-CASES §7's settings commands | A PNG per screen and state in `shots/`, each with the 16 answers |
| PRODUCT | The USER commands, then your phone, over USB (verified 2026-12-13; CLAUDE.md) | The milestone report: what to test, the known issues, then wait for "go" |

---

## 8. Delivery

| Environment | What it is | Who uses it |
|---|---|---|
| **dev** | The desktop window (`:lwjgl3:run`, verified in Phase 4) and the debug build on the emulator. Debug builds carry `devtools` and the `.dev` suffix (TD-30) | The agent, every slice |
| **preview** | Play's internal testing track, then the closed track: release builds signed with the upload key | You, then the testers (CR17) |
| **production** | Google Play, India only, as a staged rollout: 20%, then 50%, then 100% [A] (TRD §10) | Players |

**The checks on every push.**
- There's no hosted CI in v1: GitHub's free allowance for private repos is now counted in money (TRD §1.2).
- Instead, a **versioned git hook**, `.githooks/pre-push`, runs `./gradlew check :android:assembleDebug`:
  - **typecheck:** javac, warnings as errors
  - **lint:** Android Lint, which fails on any error
  - **tests:** every JUnit test and guard
  - **build:** the debug APK
- It's switched on once per clone with `git config core.hooksPath .githooks`; nothing is installed. **Never push with `--no-verify`.** → TRD

**The "database migrations": the save format** (TRD §6.3):
- **Versioned:** `formatVersion`; each change is a new class, `migrate/V<n>ToV<n+1>`.
- **Reviewed:** each version leaves a fixture, `saves/v<n>.json`, a save a release build wrote, and a test that compares its values. `saves/` holds nothing else: once a tag has a fixture, the build refuses a change to it (TRD §4.11). A save that tests may edit goes in `states/` (*Phase 30*).
- **Never edited:** a released step stays as it is; a fix is a new version.
- **Never by hand:** nobody edits a player's save. There's no way to, and no need.
- **Also permanent:** content IDs (`ids-ever-shipped`) and preference keys.

**Rolling back:**
- **The API:** there is none.
- **A bad release:** Play can't roll one back (TRD §0.5). Halt the staged rollout in Play Console, then ship a **forward** fix with a higher `versionCode` that still reads and writes the newest save format and content. The build refuses a lower `formatVersion` or `contentVersion` than the last release tag (TD-27, OP-1).
- **A bad over-the-air update:** there are none (TD-10). Content ships only inside Play releases, and Play reviews each one.

**Each release, from slice 16 on:**
1. Raise `versionCode`. If the save format changed, capture `saves/v<n>.json` from a release build: the build fails without it.
2. `./gradlew check :android:bundleRelease`. It needs the upload key, which is yours. It first adds any new ID to `content/ids-ever-shipped.txt`, and stops until you've committed that (*Phase 30*).
3. Update from the last release on the emulator: play a day on it, install this build over it, and see the same day (SV-1).
4. Tag the commit `v<versionName>-<versionCode>`, exactly: a tag that looks like a version but isn't in that form stops every later build. The next build is compared with it. Keep the bundle and its `mapping.txt` in `releases/<versionName>-<versionCode>/`, which isn't in git: a crash note from that build can't be read without that file (*Phase 30a*).
5. Install the **release** build on the emulator and run the screen sweep: R8 only acts on release builds (SV-1).
6. Upload: internal, then closed, then production, staged.
7. The release checklist (IDEA H4-17): `docs/store/release-checklist.md` (*Phase 30a*).

---

## 9. Conventions

**Naming:**

| What | Pattern | Example |
|---|---|---|
| Packages | By feature, the same name in `logic` and `core` | `….logic.haggle`, `….core.haggle` |
| Entities | Nouns | `Visit`, `OwnedItem` |
| Rules | `<Feature>Rules` (pure, static) or `*Factory` | `HaggleRules`, `LotFactory` |
| Use cases | `<Feature>Commands`, reached through `Game` | `game.haggle().offer(…)` |
| What screens get | `*View`, `*Result`, `*Step` | `HaggleView`, `DealResult` |
| Ports and their fakes | Plain nouns; `Fake*`, `Recording*`, `Faulty*` | `SaveFiles`, `FaultySaveFiles` |
| Screens and cards | `*Screen`, `*Card` | `SortScreen`, `ScrapCard` |
| Tests | `<Class>Test`; rule tests `Dr<NN><Topic>Test`, with methods named for the case | `dr08_patienceOut_offerMeetsLine_accepts` |
| Save keys | Literal lowerCamel strings. Renaming one is a migration | `"walkAway"` |
| Content IDs | `^[a-z][a-z0-9_]{1,39}$`, permanent (TRD §4.2) | `brass_lamp` |

**File size:**
- A class past 300 lines is split by responsibility. Past 500, the build fails (a `tools` guard).
- A method past 50 lines is split.
- Each personality is its own class, not a branch in a switch.
- Why: you review each slice in one sitting, at 5 hours a week.

**Where constants and configuration live:**

| Kind | Lives in | Example |
|---|---|---|
| Tuning numbers (Q9) | `content/tuning.json`, `content/market.json`; recorded in TRD's tuning table | Starting cash, patience, the 60-item godown |
| Fixed rules (PRD §7.6) | With the rule that holds them (§2.4), never repeated | `ContentPack.RIVALS_PER_AUCTION` |
| UI scales | `core.ui.style`, from DESIGN §2 | `Space.S16`, `Type.PRICE` |
| Colours | `core.ui.style.Palette`. A test compares it with `docs/design/palette.json`, which `palette.py --json` writes (→ TRD) | `Palette.ACCENT` |
| Words | `content/strings.csv` only, never a literal in a screen | `haggle_hint_first_1` |
| Versions | `versionCode` and `versionName` in `android/build.gradle`; `persist.SaveFormat.CURRENT`; the pack's `contentVersion` | — |
| Secrets | None in the repo: the upload key (CR11) and, later, the real ad-unit IDs (CR24) live outside git | — |
| Debug-only features | Only through `devtools`, which release builds don't include | The dev menu |

**Adding a screen:**
1. It has a row in APP-FLOW §1.8 and a reason in the PRD.
2. A class in `core.<feature>`. It uses only views from `Game`, and only components from `core.ui`.
3. All five states are designed (DESIGN §5), and back follows APP-FLOW §1.7. Its flow extends `core.app.ScreenFlow` and is made in `core.app.Flows`; its open method and its row of back's table go in `core.app.Screens`, and what opens and closes it in `core.app.ScreenLinks` (*split in Phase 19a*).
4. Its words are in `strings.csv`, in all three voices for anything a character says.
5. A fixture for each state, and screenshots at M and XL, in both navigation modes. DESIGN §10 answered yes, all 16.

**Adding a command:**
1. Its rule is in PRD §7, or in a feature's acceptance criteria.
2. The rule goes in **one** domain class, with a row in §2.4.
3. A `Game` method that takes a `TurnRef`, checks, changes, makes one commit, and returns a view or a `Rejected`.
4. A rule test, plus a kill-point integration test.
5. Its view shows only what the player may see (DR7).
6. If it touches the economy, the simulator learns it.

**Adding a save field:** `formatVersion` + 1; a migration and a fixture; the invariants and repairs updated; a literal key.

**Adding an outside service:**
1. The PRD's data table (§8.5) changes first, and the permission allowlist if it needs one.
2. Then a port interface and its fake.
3. Then the implementation in `android`.

---

## 10. The unknowns

What this design leans on that nobody has proven yet. The build plan turns each into a spike, time-boxed. If one fails, the slice changes before its code is written.

| # | The question | What rides on it | Time-box | Slice |
|---|---|---|---|---|
| U1 | Does libGDX 1.14.2's back key work with `enableOnBackInvokedCallback` on Android 16, in both navigation modes?<br>**Answered 2026-11-25 (Phase 4): not as TD-20 planned.**<br>• With `setCatchKey(BACK)`, libGDX registers its own `OnBackInvokedCallback` on Android 13+. That callback queues a key-down but never asks for a frame, so with drawing on demand a back waits for the next touch: 9 s with the 3-button bar, 3 s with a gesture, in the tests.<br>• An injected `KEYCODE_BACK` arrives twice: as a key, and through the callback.<br>• **What works in both modes:** `android` registers its own callback only while `core` catches back, and hands the back over with `postRunnable`, which asks for a frame. Back reached the game within 1 ms. `core` ignores BACK key events on Android 13+. Below 13, libGDX's key path works: one key-down per press on Android 9.<br>• No new dependency. TRD TD-35; evidence in BUILD-PLAN Phase 4 | F15 AC6, CR9 | 2 h | 1 |
| U2 | With the system bars visible, do libGDX's safe insets include them, or must `android` read `WindowInsets` itself (DV-3)?<br>**Answered 2026-11-25 (Phase 4): `android` must read them.**<br>• libGDX's safe insets come only from the display cutout, read when the surface starts: 0 for the bars in both modes. Android reported the status bar as 63 px, and the bottom as 126 px (3 buttons) or 63 px (gestures).<br>• `android` reads the view's `WindowInsets` (system bars plus cutout) in an `OnApplyWindowInsetsListener`, passes them to `core` and asks for a frame. They arrive after `create()` and change with the navigation mode, so `core` re-lays out when they change.<br>• On Android 9 the surface sits between the bars, and the view gets no insets: 0 is correct there, with no double padding.<br>• TRD TD-35 | Buttons under the bars | 2 h | 1 |
| U3 | Are baked bitmap fonts crisp at XL on a 420-dpi screen, or do we need distance-field fonts (TD-26)? Does Rozha One include ₹?<br>**Answered 2026-11-25 (Phase 3): distance-field fonts, baked at build time (TRD TD-36).**<br>• **Glyphs:** Rozha One, Roboto 400 and Roboto 500 all have ₹, curly quotes, the en dash, the minus sign and the ellipsis. Roboto's digits are already tabular (equal advances at every size).<br>• **Bitmaps baked for the exact pixel size** are crisp at every step, but only a build that knows the phone's density, or FreeType at runtime (ruled out by L-11), can make them.<br>• **Bitmaps baked once at density 4.0 and scaled down** are soft, bleed thin lines from neighbouring glyphs, and need 16–20 MB of atlases per step.<br>• **Distance fields** were close to exact-size bitmaps at S–XL, at 420 dpi, 316 dp and 280 dpi, from one 1024 px atlas per face (about 75 KB each as PNG).<br>• **At 2.7× magnification** a 64 px base shows notched edges; a 128 px base is smooth. So the baker sizes each face's base for its largest use.<br>• **Making a field takes 0.4 s on the PC and 3.3 s on the emulator**, so it runs at build time only.<br>• **Checked again in the code review (2026-11-25), with TD-36's atlases:** drawn with TD-37's smoothing, the bases hold from 0.19× (`label` at S on 280 dpi) to 1.77× (`price` at XL on density 4.5), with no notches. A stock scene2d `Label` doesn't: stair-stepped when small, soft when magnified (TRD TD-37).<br>• Evidence: `shots/p03-text-*`, `shots/p03-review-*`; BUILD-PLAN Phase 3 | Every screen's text | 4 h | 1 |
| U4 | Does drawing only on demand work with scene2d's actions and input (DV-5)?<br>**Answered 2026-11-25 (Phase 4): yes, apart from libGDX's back callback (U1).**<br>• With `setContinuousRendering(false)`, the stage's actions keep frames coming: 180 frames in a 3 s animation (60 a second), 15–18 for the 250 ms card, and 0 a second when idle.<br>• Touches, ordinary key events, `postRunnable` and `requestRendering()` from another thread all wake the loop.<br>• libGDX's first frame after an idle spell carries the whole idle time (its delta is the time since the last frame), so it mustn't reach the stage as it is: a frame over 100 ms acts as 1/60 s. *Corrected in the code review, 2026-11-25: the 33 ms clamp on every frame first written here would slow every animation below 30 fps (DV-5).* | Battery | 2 h | 1 |
| U9 | Does Android's `String.format` give non-Latin digits under `mr-IN`, as the JDK does (DV-1)?<br>**Answered 2026-11-25 (Phase 3): yes, the locale guard stands.**<br>• On Android 16, `String.format(mr-IN, "%,d", 125000)` gives `१२५,०००`. Bengali and Assamese give Bengali digits, Urdu and Arabic give Arabic-Indic ones; Hindi, Tamil and English (India) stay Latin, as on JDK 17.<br>• With the app's language set to Marathi, a plain `String.format("%,d")` gives `१२५,०००`, and the Latin font draws only its comma.<br>• **One difference from the JDK:** Android's `NumberFormat` groups the Indian way (`1,25,000`; `१,२५,०००`), where JDK 17 gives `125,000`. So JDK unit tests can't stand in for the phone's locale formatting; `Locale.ROOT` and our own ₹ formatter can.<br>• `"TRADING".toLowerCase(tr-TR)` gives `tradıng` on Android too | Confirms the locale guard | 1 h | 1 |
| U19 | Does `./gradlew :lwjgl3:run` work on this PC? CLAUDE.md lists it as not verified<br>**Answered 2026-11-25 (Phase 4): yes.** With only cached libraries (`--offline`), it built and opened the 405 × 720 window in 8 s. The spike drew the Haggle and the pause card there (`shots/p04-shell-desktop.png`). Now in CLAUDE.md's verified table | The fastest loop; the haggle lab | 1 h | 1 |
| U20 | Do Material Symbols icons work through the same distance-field baker as the fonts (TD-36)? Material Symbols is a font, and a baked 24 dp icon meets the same density problem bitmap fonts did (Phase 3).<br>**Answered 2026-11-29 (Phase 6): yes, one icon atlas from the baker.**<br>• The subset came from Google Fonts at DESIGN §2.5's settings (weight 400, optical size 24, grade 0, FILL 0), with only the slice's icons: pause, add, remove and `currency_rupee_circle` for the coin, which are U+E034, U+E145, U+E15B and U+F460. It's 3,188 bytes, pinned by SHA-256.<br>• Baked at a 96 px base with a 12 px spread: a 256 × 256 atlas of 6 KB.<br>• Drawn at 24 dp with TD-37's smoothing rule, they're clean in the zoom test at 280, 420 and 546 dpi (`shots/p06-zoom-icons-*`) | Every icon: mute, settings, the coin | 1 h | 1 (Phase 6, which owns "Assets: icons") |
| U5 | How fast are libGDX's `JsonReader` and `JsonWriter` with literal keys, on 50 KB and on the 0.5 MB pack? Do longs stay exact (TRD [T28])?<br>**Answered 2026-11-25 (Phase 5): fast enough when warm, and exact.**<br>• **On `LowEnd_A9`** (debug build, warm), timing the encode with its CRC header, and the check plus decode:<br>&nbsp;&nbsp;– a 14 KB save: encode p50 2.9 ms (p95 12–22 ms); decode p50 2.3 ms (p95 8–12 ms)<br>&nbsp;&nbsp;– a 50 KB save: encode p50 5.8 ms (p95 20 ms); decode p50 5.6 ms (p95 16 ms)<br>&nbsp;&nbsp;– the 0.5 MB pack, parsed and walked: p50 11–31 ms (p95 26–41 ms)<br>• **Longs are exact:** ±2⁶³, ±(2⁵³ + 1) and a 64-bit RNG state all round-trip (8 of 8).<br>• **Cold code is the risk.** On Android 16, just after install and boot, a 50 KB encode reached p95 177 ms. The first tap's 14 KB encode took 30 ms, then 12, 9, 8 and 7 ms as the JIT warmed.<br>• **A debug build can't be compiled ahead of time** (`status=verify`), so release speed is measured on a release build (Phase 29a did, on `LowEnd_A9`). Phase 6 warms the codec while loading.<br>• Evidence in BUILD-PLAN Phase 5 | Every commit; cold start | 2 h | 3 |
| U6 | What does a commit (write, fsync, rename) take at p95 on LowEnd_A9, and on a real cheap phone?<br>**Answered 2026-11-25 (Phase 5) on the emulators, and 2027-01-01 (Phase 29a) on the owner's phone.**<br>• **The test:** 200 commits each of `write`, `getFD().sync()`, `close` and a checked `renameTo`.<br>• **On `LowEnd_A9`:** a 14 KB save p50 3.4–7.5 ms, p95 7.4–11.6 ms, max 21 ms. A 50 KB save p50 8.0 ms, p95 11.2 ms, max 19 ms.<br>• **On Android 16:** p95 8–20 ms, max 65 ms.<br>• The fsync is nearly all of it. That's far under the 100 ms budget, so ASK FIRST didn't trigger.<br>• An emulator writes to the PC's SSD.<br>• **On a real phone** (Phase 29a, 2027-01-01; the owner's, not a cheap one): a 2.9 KB save p50 1.1 ms, p95 3.5 ms, max 9.1 ms. A cheap phone's flash is slower, and isn't measured | Tap to reaction ≤ 100 ms | 2 h | 3 |
| U7 | When the activity is recreated: the order of dispose, draining the writer, a new GL context (LC-2, LC-5)<br>**Answered 2026-11-25 (Phase 5): there's no `dispose()` on a rebuild, so the writer drains in `pause()` (TRD TD-38).**<br>• **The test:** a font-size change on Android 9 and a navigation-mode switch on Android 16, each with a write pending.<br>• **The order:** the old activity's `onPause`, then the game's `pause()`, `onStop` and `onDestroy` (with `changingConfigurations=true`). **`dispose()` never ran.** Then came a new activity, a new game and a **new EGL context**.<br>• **`dispose()` runs only when the activity finishes**, as with back on the root screen. It runs inside `onPause`, right after `pause()`.<br>• **For a rebuild, waiting before loading is enough:** with one writer per process and no drain at all, the new game waited 974 ms for the writer and loaded the pending write.<br>• **Process death needs the drain:** going home with a 4 s write pending, then `am kill`, lost the write. With the drain in `pause()`, a 1.5 s write finished before `onPause` returned, and it was kept.<br>• **The cap:** libGDX's `AndroidGraphics.pause` waits 4,000 ms, then kills the process ("assuming deadlock and killing"). So the drain waits at most 2 s.<br>• A plain pause and resume kept the same EGL context on both emulators. LC-5's lost context wasn't reproduced | A lost last move; blank faces | 3 h | 3 |
| U8 | Can `run-as` copy a fixture from `/data/local/tmp` into the save folder?<br>**Answered 2026-11-25 (Phase 5): yes, on Android 16 and Android 9.**<br>• `adb push` puts the file in `/data/local/tmp`, then `run-as <pkg> sh -c 'mkdir -p files/save && cp …'` copies it in. It lands owned by the app, mode 0600.<br>• The game loaded it with its header and CRC checked, and rejected a damaged file ("CRC mismatch") before parsing it.<br>• The commands are in CLAUDE.md | The whole USER level (§7.3) | 1 h | 3 |
| U10 | Can five personalities make every habit lose (DR11), and is the haggle fun?<br>**DR11: yes** (Phase 9, the bot tournament).<br>**Fun: not yet. G1, round 1 (2026-12-14), didn't pass:** 0 of 5 played past 10 minutes or asked to keep playing. They found the haggle random, too easy, and unclear on first play (PRD §12.3). The tournament agrees on "too easy": 5 of 7 bots close every deal with every personality, even `honest`, which takes the first price. The owner chose one rework, BUILD-PLAN Phase 12a, then M2 without a re-test.<br>**The rework (2026-12-14):** the owner played it fresh on the phone: "feels clear now, not random". G2 is the next measure | The product's central bet (R6) | Slices 4–6; G1 decides | 4–6 |
| U12 | What do faces drawn into textures cost, in memory and time, on a 2 GB phone?<br>*A lead from Phase 6 (2026-12-01), not an answer:* drawn on the CPU (TRD TD-40), the placeholder face took 1.3 s, then about 0.5 s after Phase 6's fixes, and the styles about 0.4 s, in the debug build on the emulator (BUILD-PLAN K6)<br>**Answered 2026-12-06 (Phase 10), on `LowEnd_A9`: cheap enough, drawn once and off the frame; but a lost GL context loses every drawn texture.** `LowEnd_A9` is Android 9 with 2 GB, 720 × 1280 at density 2, so a 96 dp face is 192 px. It's an x86_64 emulator running on the PC's CPU, so a real cheap phone will be slower; none was ever measured (BUILD-PLAN K48).<br>• **A face,** in a build that isn't debuggable and is compiled ahead of time: 7.5–33 ms, a mean of 14.5–18.5 ms over 3 runs of 8, and 116–148 ms for all 8. As first installed, before ART compiles it: 40–78 ms for the screen's one face. The debug build: a mean of 17–32 ms. The shapes (the signed-distance canvas) are most of it; the copy into a Pixmap takes 1–3 ms and the upload 0.6–2.3 ms. The 3 faces carrying a kit's extra shapes (a cap, a bindi, earrings, a saree border) took 12–33 ms, against 7.5–22 ms for the plain ones: about a third more.<br>• **Memory:** 144 KiB of texture per face at density 2, so 1.13 MB for 8 (about 1.9 MB at density 2.625, where the face is 252 px). While it's drawn, a face also holds a 576 KiB float canvas and a 144 KiB Pixmap, both freed at once. The process stayed at 40–42 MB PSS with or without the 8 faces (`dumpsys meminfo`; the emulator's GPU is software, so its Graphics line reads 0). The 8 faces: `shots/p10-eight-faces.png`.<br>• **The styles** (`new Styles`, which draws `Drawables`): at launch 84–171 ms as first installed and 14–27 ms compiled (109–306 ms in the debug build). On a font-size change: 21–72 ms as first installed and 9–58 ms compiled; the whole screen, its face included, rebuilt in under 200 ms.<br>• **The cold start,** from the launch intent to the first frame, 5 runs each: 1.0–1.55 s as first installed (median 1.16 s) and 0.96–1.10 s compiled, against 1.4–3.1 s for the debug build and TRD §0.4's 4 s. The fonts are now the biggest part (98–223 ms), then the screen with its face. Nothing has to change before Phase 11 builds the face kit (K6).<br>• **A lost GL context (EDGE-CASES LC-5) loses every texture drawn in code, not just the face.** With the GL view told not to keep its context on pause, as some phones do, then Home and back: the face, the patience marks, the panels and cards, the buttons' fills, the tag and the slider came back black or empty, and stayed that way after Resume. Only the text survived, because libGDX reloads the font atlases from their files; the art's textures come from Pixmaps, which it doesn't manage. Nothing crashed (`shots/p10-context-after.png`, `p10-context-after-resume.png`). K15.<br>• **What Phase 11 does with it** (TRD §4.10): a customer's faces, every mood, are drawn when they arrive, on a worker thread (the canvas is plain Java), and uploaded on the render thread at 1–2 ms each. Before it, each new mood was drawn on the render thread mid-haggle, a 13–120 ms frame. And every drawn texture can redraw itself after a lost context. **Done in Phase 11 (2026-12-10):** the frame time's p95 on `LowEnd_A9` is 11.0 ms over 300 frames of haggling, the slowest 23.4 ms, in the debug build; a lost context redraws everything (K15 resolved).<br>*Phase 12 (2026-12-13), on the owner's phone* (a vivo V2307, Android 15): the signed release's first cold launch took 1.03 s in all. That isn't the cheap phone (K6) | Frame time; running out of memory; the cold start | 2 h | 6 |
| U11 | Does the auction hold 30 fps on LowEnd_A9 with the tick clamp?<br>**Answered 2026-12-22 (Phase 16), on `LowEnd_A9`: yes, with room, and the clamp holds through a 2 s stall.** A throwaway scene (`spike/auction`, local): two rival faces from the face kit (192 px at density 2), crossfading as they bid; the price and who leads; a 5 s countdown that starts again at every bid, in figures and as a bar; two rivals bidding each step; the game under it not drawn, as the router leaves the screen under a pushed one. Each step is the frame's real time clamped at 100 ms. 3 runs of 60 s in each build, and a control in each with only the background drawn.<br>• **Between frames** (the whole frame, the GPU and the buffer swap included), the p95 of the last 300 frames, each second: in a build that isn't debuggable, compiled ahead of time, 19.2–22.1 ms (a median of 19.7–20.2), the longest 25–29 ms, never past 33 ms. In the debug build, 29.0–37.8 ms (a median of 30.8–32.9), the longest 39–86 ms.<br>• **The control sets the pace:** with nothing but the background, 19.5–21.4 ms compiled and 20.7–36.0 ms in the debug build (a median of 31.2). The emulator's frame pipeline, and the debug build's interpreter, cap the rate, not the auction.<br>• **The auction's own CPU time** (`FrameTimes`: act and draw): p95 1.6–2.8 ms compiled, against 0.4–0.9 ms for the control; 3.4–7.5 ms in the debug build, against 0.8–2.1 ms.<br>• **The forced stall,** twice a run, 16 times: the frame took 2,003–2,020 ms, the step was 100 ms, and the countdown fell 0.10 s every time, from 0.42 s to 0.32 s at the closest. No bid landed in a stalled step. A stall slows the auction; it never skips to the hammer (HE-5).<br>• `LowEnd_A9` runs on the PC (x86_64, the PC's GPU), so a real cheap phone will be slower; none was ever measured (BUILD-PLAN K48). On the owner's phone the real auction's frames are p95 17.1 ms (Phase 29a). | Fairness on cheap phones | 2 h | 8 |
| U13 | Do both backup rule files work as written, for cloud and phone-to-phone (BR-2)? Is `restoreAnyVersion` off by default, as TRD §6.3 assumes?<br>**Answered 2026-12-30 (Phase 24): yes to both.**<br>• **The test:** one of every file the app keeps, or will keep, was planted; `bmgr backupnow` through Android's local test transport; then a real uninstall and install, and `run-as` to list what came back. Every backup said `Package …bazaarboss.dev with result: Success`. Android 16 (`Medium_Phone_API_36.1`) for all of it, Android 9 (`LowEnd_A9`) for the cloud. The outputs are in `shots/p24-bmgr/`.<br>• **No rules (today's build),** cloud on both and phone-to-phone: everything came back but `cache/` and `no_backup/`. So a crash note, a broken save, the loading marker, the `.tmp` and M4's compliance record would all move.<br>• **The draft rules,** cloud on both and phone-to-phone with both sections: only `files/save/game.json`, `bak1.json`, `bak2.json` and `shared_prefs/bb-settings.xml`, the save and the settings with the same MD5. The game then opened on "Welcome back. Your progress from 25 Dec 2026 is here." (`shots/p24-restored.png`).<br>• **`<cloud-backup>` alone, phone-to-phone:** as with no rules. BR-2 is real, so `<device-transfer>` stays.<br>• **A newer version's backup into an older build:** nothing came back, on both, cloud and phone-to-phone: `Source version 2 > installed version 1`. With `restoreAnyVersion`, Android 16 restored it and Android 9 still didn't. An older version's backup into a newer build came back whole.<br>• **The third section,** `<cross-platform-transfer>` (API 36.1, for moving to an iPhone), isn't needed: Android's source skips an app whose rules name no iPhone app. Read, not run.<br>• **Not tried:** Google's own transports, a real cloud backup and two real phones | H4-13 | 3 h | 15 |
| U14 | Do Gmail and one other email app keep the report's subject and body (HO-1)?<br>**Answered 2026-12-30 (Phase 24), with Gmail 2026.08.17 and Thunderbird 26.1 on Android 16: yes, sent as `composeEmail` already sends it.** The report was 16,036 characters, with a crash note about as long as they get. A throwaway mail server on this PC received the mail.<br>• **`ACTION_SENDTO`, a bare `mailto:` address, and the extras (as built):** both apps keep the address, the subject and every word. Thunderbird's mail is the same, character for character. Gmail's compose screen drops the tabs that indent a stack trace, and nothing else (`shots/p24-gmail-sendto.png`, `p24-tb-sendto.png`). With both installed, Android asks which to use (`p24-two-apps.png`).<br>• **`ACTION_SEND` with a `mailto:` selector (HO-1's plan):** Gmail keeps everything (`p24-gmail-send.png`), but **Android never offers Thunderbird**: with Gmail turned off, the game was told there's no email app. With a type set (`text/plain`), it finds no app at all, Gmail included.<br>• **The subject and body in the link too (HO-1's plan):** Gmail uses the extras, but **Thunderbird uses the link's and drops the report**.<br>• **Gmail with no account** opens its welcome tour, and the report is lost; the game isn't told (`p24-gmail-no-account.png`).<br>• **Gmail opens at the end of the body,** with the cursor there; Thunderbird opens at the top<br>*Not tried:* Outlook and Samsung Email | Reports arriving empty | 1 h | 15 |
| U15 | Play Billing 9 on API 24 and 36: pending, acknowledge, restore, and re-lock after a refund, with license testers | H4-10 | 4 h | P1 |
| U16 | Does the ads SDK start anything before `initialize()` (HO-6)? | Consent | 2 h | A1, only if ads ship |
| U17 | Does the game install and play on Android 7.0 (API 24), the oldest version F20 promises?<br>**Answered 2026-12-31 (Phase 28): yes, with no crash.** On `Android7_API24`: Google's plain x86_64 image, 1 GB of memory, 720 × 1280 at density 2, drawn in software.<br>• **The core loop, by hand, in the debug build:** first launch, the voice, a haggle with offers, Inspect, "Last price?", a call-back, a deal and a Lesson, the stall, the kanakku, the next morning, an auction lost, a won lot's sack, Sort, scrapping up to its confirm card, the godown and a sale (`shots/p28-01-first.png` to `p28-29-sale.png`). The won lot, Sort and the sale were loaded as saves.<br>• **The rules are the same:** all 50 golden hashes match.<br>• **The release build** (R8, signed): first launch, a deal, a kill and the same game back; then as a 32-bit app too (`p28-r1.png` to `p28-r5-32bit.png`). A cold start took 1.6–1.7 s, 2.3 s in 32-bit.<br>• **What leans on Android:** a killed process resumes the same haggle; a lost GL context brings back all 27 textures; the deal's picture opens in another app; a crash leaves its note, and Android's dialog shows; with no email app, the address shows; Start over leaves only the settings file; Android 7's backup holds just the save, its backup copy and the settings, and restores them unchanged; the sounds decode and a deal's plays; XL text fits.<br>• **Crashes:** none but the one asked for in the dev menu, so there's no trace to list.<br>• **Two small findings:** K44 (split screen) and K45 (the web pages' certificate).<br>• **Not tested:** a real Android 7 phone and an ARM one; vibration (this device has none; libGDX takes the pre-Android 8 call there, read in its class file); a report in a real email app; TalkBack; the speed targets, which are Phase 29a's | F20 AC6 | 1 h | Before the closed test |
| U18 | Is libGDX's headless backend worth adding for screen tests? Also a download<br>*A lead from Phase 6:* the haggle screen's logic sits in `HaggleFlow`, tested on the JVM with no GL, so far without the backend<br>**Answered 2026-12-06 (Phase 10): no, not now, and nothing is downloaded.** The screens still hold no logic of their own. `HaggleScreen` (421 lines) renders what `HaggleFlow` (216) hands it, and everything that decides is tested on the JVM with no GL, 65 tests in `core`: the flow, the offer range, the history's rows, the cards' lines, the action row's stacking, the banners, the art's canvas. What Phase 9's proof caught (the patience row at XL text on 316 dp; K14) were layouts at a real density and font scale, which DESIGN §10's screenshots catch and a mock GL wouldn't draw, and a mock GL can't lose a context either (LC-5). Ask again when a screen holds logic that can't move into a flow class: the auction's countdown (Phase 17) is the likeliest | §7.6 | 1 h | 6, only if screens grow logic |

---

## 11. Findings for the TRD

Changes this design needs in the TRD (and in CLAUDE.md once proven). **All applied on 2026-11-25, as recommended**, as TRD TD-34. L-6's commands join CLAUDE.md once spike U8 passes.

| # | Change | Where | Recommended |
|---|---|---|---|
| L-1 | A `devtools` module for the dev menu, the haggle lab, the text test and the fixture loader. It's plugged in only by `android/src/debug` and `lwjgl3`, so release builds can't contain it (PRD §6) | TRD §2.3; `settings.gradle` | Yes, slice 1 |
| L-2 | `core`'s code moves under `….core.*`, and an `assets/` folder is added and wired | TRD §2.3; the builds | Yes, slice 1 |
| L-3 | Only `persist` may import libGDX's JSON utilities. The dependency matrix (§2.3), the catch rules (§4.4) and the file-size limit (§9) become `tools` guards | TRD §4.11 | Yes, slice 1 |
| L-4 | `SaveSink` takes bytes; the writer coalesces and reports "committed up to n" (§3.3); `TurnRef` is the last applied command's number | TRD §4.10, §5.2; refines TD-31 | Yes, slice 3 |
| L-5 | Owed results (LC-3) become a field of the save, `owed` | TRD §4.5 | Yes, slice 3 |
| L-6 | Screen fixtures are save files, installed through `run-as` for the USER level (§7.3). The commands join CLAUDE.md once U8 passes | TRD §1.3; CLAUDE.md | Yes, slice 3 |
| L-7 | A versioned pre-push hook runs `./gradlew check :android:assembleDebug` (§8) | TRD §1.2's CI row | Yes, slice 1 |
| L-8 | `palette.py --json` writes `docs/design/palette.json`, and a test checks `Palette.java` against it (§9). Today `palette.py` only prints text | TRD §1.2; `docs/design/` | Yes, slice 1 |
