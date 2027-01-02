# Bazaar Boss: Haggle Tycoon — Design rules

> **What every build phase follows.** These are rules a developer can apply, not a mood board.
> - The rules cover every game screen, the store listing, the website (the waitlist page) and any email.
> - They sit under [PRD.md](PRD.md) (what the product is) and [TRD.md](TRD.md) (how it's built). They decide how it looks, moves and speaks.
>
> **Decided 2026-11-24:**
> - **Direction A, "Dusk stall".**
> - **One fixed palette.** There's no light/dark switch, and the game ignores the system theme: in a game, the colours are the scene.
> - The sketch it came from is [design-preview.html](design-preview.html). Where this file and the sketch differ, this file wins.
>
> **The real test is a screenshot**, not this file. Every phase screenshots its screens (CLAUDE.md → Commands) and checks them against §10. A "no" is a bug.

---

## 0. The direction

**The bar we must clear** — two real games in this category:

| Game | What it gets right | What we match |
|---|---|---|
| **Dealer's Life 2** (Abyte; 4.6★ on Play India, COMPETITORS §1) | Each customer negotiates "according to their unique psychological traits" ([Steam](https://store.steampowered.com/app/1343670/Dealers_Life_2)), and the haggling "balances revealed info and hunches" ([Softpedia](https://www.softpedia.com/reviews/games/pc/dealer-039-s-life-2-review-534955.shtml)) | **One face, one price, one decision per round**, with personalities you can read from the face |
| **Moonlighter** (Android, through Netflix Games since May 2022; [Wikipedia](https://en.wikipedia.com/wiki/Moonlighter_(video_game))) | Shopkeeping where each customer reacts to the price you set, so you learn value from reactions. The port "could easily be mistaken as a mobile-first game" ([TouchArcade](https://toucharcade.com/2020/12/01/moonlighter-review-iphone-ipad-android/)). Its reaction icons are from memory | **A reaction readable in under a second**, and a shop that's a place you stand in, not a menu |

**Three adjectives, and what each changes:**

| Adjective | Defended by | Density | Colour | Type | Motion |
|---|---|---|---|---|---|
| **Talkative** | The bazaar talks in Tanglish and Hinglish (PRD §1); every round explains itself (DR10) | The face and its line get the top half of the haggle screen | Warm scene colours around a cool night. What the customer says is the brightest thing on the haggle screen, on paper (*Phase 30h*) | What a character says is set in the display face | The face changes expression with each reply |
| **Fair** | "Fair, readable and never a gamble" (PRD §1); the verdict (DR7); mood never by colour alone | Every number is labelled; nothing unlabelled is on screen | One accent, on the primary action only. Profit and loss always come with a word | Prices are the biggest things on screen, painted (§2.2, *Phase 30g*), and no figure moves as they change | The price the player is choosing changes instantly. A number that shows what a choice did (the cash, a deal's profit) counts to its new amount once, in at most 0.6 s (*Phase 30e*) |
| **Unhurried** | No forced ads (USP); no clock in a haggle (DR12); no fake urgency (CR5) | Generous spacing, and one decision per area | A calm, dark stall, lit by the hour of the market day (§2.4, *Phase 30h, the owner, 2027-01-02: "color grading"*; it was the same night all day), with no flashing reds | Sentence case; nothing shouts | **Every motion answers something the player did, then stops** (*Phase 30e, the owner, 2027-01-02: "make sure sfx, vfx, and animations make the game; more attractive and engaging"*; it was "almost none"). Nothing moves at rest: nothing pulses, blinks or counts down, except the auction's own countdown |

**The visual idea, in one sentence:** *your stall through a market day, from the first gold light to a lamp at dusk — the customer's face across a teak counter, under a striped awning, with the price hand-lettered on a paper tag tied to the item.* (*It was "your stall after sunset" until Phase 30h: dusk is still where every day ends.*)

With the name covered, a screenshot is still this game because of **the awning's scalloped stripes, the teak counter and the paper price tag.** Every game screen shows at least one of the three.

---

## 1. The tells — and what we do instead

These are the look of a generated app: anonymous, "nobody decided anything". **None of them appears on any game screen, in the store listing, on the website or in an email.** Each has a replacement, because a ban without one just swaps one default for another.

**This list grows.** When a screenshot looks like a template in a new way, add the pattern here, with its replacement.

| Tell | What we do instead |
|---|---|
| **Colour and surfaces** | |
| Purple and black | Ink blue-black (hue 258) with marigold and teak (§2.3). Never a violet hue (290–330) |
| Purple-to-blue or rainbow gradients; gradient text | **One gradient in the whole game: the light behind the scene** (§2.4; *Phase 30h, on the owner's "color grading"; it was "no gradients at all"*). It runs from one shade of a brown, a teal, a terracotta or an ink to a darker one, as light on a wall does, never across the rainbow. Everything that stands on it is a flat role colour: no gradient in a letter, a button, a panel or a bar |
| Six shades of one brand colour | One neutral ramp, **one accent used once per screen**, two status colours, and scene colours that never appear in UI chrome |
| Glass: frosted, blurred or see-through panels | Solid panels (`surface-raised`). A modal's scrim is a flat colour at 60%, with no blur |
| Glowing radial orbs, dot grids or grid lines behind content | The scene itself — awning, back wall, counter — is the background, and since *Phase 30h* daylight or a lamp falls on its back wall (§2.4): **one** soft light, coming from somewhere, dark enough to read on everywhere, and still. No orb floating behind a card, no second one, no pulse. *(It was "no light pools")* |
| **Layout** | |
| Three feature cards in a row | Content is one task per screen. The website lists its promises as a plain list with dividers |
| Bento grids | Not used anywhere |
| **Cards with a coloured stripe down one side** | Hierarchy comes from type and spacing. Lists use 1 dp dividers *(the waitlist page had these; replaced 2026-11-24)* |
| Everything centred in one column | **Text is left-aligned.** Only labels inside buttons are centred |
| **Type and icons** | |
| Inter, Geist or Space Grotesk, or the next default | **Rubik** with a ₹ drawn for it, for everything people say, pay, read and tap; **Rozha One**, painted, only for the game's name and the chapters' titles (§2.2, *Phase 30k*) |
| Lucide icons; sparkle icons for "AI"; emoji as icons or decoration | **Material Symbols** (Android's own). No emoji anywhere — the font has no emoji glyphs, and the validator blocks them |
| Bold everywhere instead of hierarchy | **Two weights only** (400, 700). Hierarchy comes from size and colour *(the waitlist page used 700–800 everywhere; replaced)* |
| **Motion** | |
| Hover effects that move, grow or glow; arrows that slide | Touch-down feedback only (§4): a button's face changes colour and goes down onto its lip |
| Animation on every element, or motion with no reason | **Motion is an answer** (§4): it happens because the player did something, says what that did, and stops within 3 s. The reveal is still the one place that slows down on purpose |
| A 3D blob, globe or particle field; typing headlines; numbers counting up | None as decoration. The scene is flat 2D, built from shapes. Marigold petals fall for a good bargain and for the tier-up, and for nothing else; the cash and a deal's profit count once (§4, *Phase 30e*). *(The waitlist page's pulsing, glowing button is replaced by a plain accent fill)* |
| **Words** | |
| Em dashes in anything a user reads | A full stop, colon or comma. En dashes only in ranges (9–5). **The PRD's on-screen text was swept 2026-11-24** |
| "It's not X, it's Y" · "not just X" · "X, reimagined" | Say the thing: "Free. No forced ads. Win by bargaining." |
| "Empower", "seamless", "unlock", "supercharge", "elevate" | Plain verbs that name the action: offer, accept, inspect, scrap, start the day |
| **Proof** | |
| A drawn phone, fake terminal, stock mockup or generated video where the app should be | Before the build: an interactive sketch, **labelled as a sketch**, with no device bezel. After the build: screen recordings and screenshots of the **release build** with realistic data *(the waitlist page drew a phone bezel; replaced)* |
| Invented people, logos, numbers or reviews | No testimonials and no download counts until they're real. Characters are game characters, plainly |
| **Newer defaults** — what a model reaches for when told "don't look generic" | |
| A cream or off-white background under a serif headline | A deep plum background. Rozha One is the bazaar's own signboard lettering, in the game: the shop's sign and the chapters' titles (§2.2). It's never a headline on the website *(the waitlist page was cream, `#fbf4e6`; replaced)* |
| One italic or highlighted accent word in a headline | Headlines are plain, one colour, no italics |
| Numbered "01 / 02 / 03" section labels | Sections are named, never numbered, on anything a player sees |
| Small monospace caps labels above every heading | **No caps labels, no letterspaced eyebrows.** A plain caption in sentence case, when one is needed at all *(the waitlist page had them; replaced)* |
| Pill-shaped buttons and badges everywhere | **Radius 8** for buttons and chips. No pill shapes anywhere *(the waitlist page's voice selector was pills; replaced)* |

---

## 2. The foundation

### 2.1 Spacing — one scale, nothing outside it

**Scale (dp): `4 · 8 · 12 · 16 · 24 · 32 · 48`.** No other value appears as a margin, padding or gap.

| Rule | Value |
|---|---|
| Screen side margin | 16 |
| Inside a group (between a label and its value; stacked buttons) | 8 or 12 |
| **Between groups** — at least twice the gap inside one | 24 (or 32 between major sections) |
| Panel padding | 16 |
| Modal card padding | 24 around its text; 16 from its sides and bottom to its actions, so a corner button is concentric (§2.4) |
| List row vertical padding | 12 |
| Icon to its label | 8 |
| Tap targets apart | at least 8 |

**Why this scale fits a game:** the haggle screen is dense — a face, a price, a slider and five controls on a 360 dp phone. A 4-based scale gives the small steps that density needs, while the double-gap rule keeps groups readable.

### 2.2 Type

**Faces** (*changed in Phase 30k*; the owner, 2027-01-02, of a customer's line in Rozha One: "same font in this was my grandmothers … that font style doesnt suits here"):
- **Rubik**, weights 400 and 700, for everything people say, pay, read and tap. A rounded, open face that's warm without being a toy, and as easy to read in a bubble as on a button. Licence: SIL OFL 1.1, Hubert & Fischer, no reserved font name.
  - **It has no ₹, so the game draws its own** (`docs/design/rupee.py`): one for each weight, as thick as that weight's strokes and as round at the corners. The script also cuts each file down to the characters the game uses (27 KB each).
- **Rozha One** only for the game's own name on its shop sign, and the titles of the story's chapters (Phase 30o): painted letters, as on a signboard. Nothing else. Licence: SIL OFL 1.1.
- **Both are baked at build time into distance-field atlases**, one per weight, so text stays sharp at every size, text-size step and screen density, with no font engine at runtime (TRD TD-36).

**The scale** — these sizes, and nothing else. Rubik is about 5% wider than Roboto was and its bold 13%, so the sizes were set from measured lines: every one in every voice still fits where it did.

| Token | Face | Size / line height | Used for |
|---|---|---|---|
| `caption` | Rubik 400 | 12.5 / 18 | Secondary facts: "3 left", "Day 3", rival names; Deepu's words in a haggle |
| `body` | Rubik 400 | 14 / 20 | Reasons, mood lines, list captions, dialog text |
| `label` | Rubik 700 | 14 / 20 | Buttons, list titles and the prices in a list; on a short screen the mood word |
| `amount` | Rubik 700, **figures in cells** | 18 / 24 | An amount or a time beside other things: the cash, the day's profit, the auction's clock |
| `title` | Rubik 700 | 22 / 28 | Screen and dialog titles; the mood word |
| `display` | Rubik 400 | 22 / 28 | **What a character says**, in curly quotes, on the paper bubble |
| `tag` | Rubik 700, **figures in cells** | 26 / 30 | Prices on paper tags; amounts on the deal result |
| `price` | Rubik 700, **figures in cells** | 34 / 40; on a short screen 29 / 40 | The price on the table; your offer. Short of height, Deepu's words stand beside it and need the width |
| `sign` | **Rozha One**, painted | 46 / 46 | "Bazaar Boss" on the shop's sign (component 18), and nothing else. It doesn't follow the text size; it shrinks to fit its board |

**Painted:** the sign's letters stand on a shade, down and to the right by 4.5% of their size, as a sign painter does it: the same letter in the darker partner of its colour, solid, with no blur and no outline. It's `core.ui.style.Shade`. *From Phase 30g to 30k prices and titles were painted too; in a face this clear they don't need it.*

**Rules:**
- Body text sits near 1.45 line height; what a character says near 1.3.
- **Every price, count and timer keeps its figures in place** as it changes. Rubik Bold's figures differ in width (a 1 is 0.50 of the size, a 4 is 0.70), so the baker puts its ten figures in the atlas a second time, each in the middle of a cell 0.67 of the size wide, and amounts use those (TRD TD-42).
- Money is "₹" plus Indian grouping (₹1,25,000), from our own formatter — never the phone's locale (TRD §4.2).
- Short forms (₹2.5L, ₹1.2Cr) only where space is short: the top bar, from 1 crore up.
- **Sentence case everywhere.** No all-caps, and no letterspaced labels.
- **Text size** (F13) has four steps, multiplying every size above: **S 0.9 · M 1.0 · L 1.2 · XL 1.4**.
  - The default follows Android's font scale: below 0.95 → S, below 1.1 → M, below 1.3 → L, otherwise XL. The in-game setting overrides it.
  - Layouts reflow; they never clip (§6).
- **Line length** is capped at 70 characters. On wide screens the content column stops at 480 dp (§2.6).

### 2.3 Colour — by role, from a tool

**Every colour comes from [`docs/design/palette.py`](design/palette.py):** OKLCH in, gamut-mapped hex out, every text pair contrast-checked. Change a colour there, run it (`python -I docs/design/palette.py`), and it fails if any pair drops below its minimum.

**UI roles — the only colours UI chrome may use:**

| Role | OKLCH | Hex | Use | Contrast |
|---|---|---|---|---|
| `surface` | 0.205 0.055 312 | `#1f0e29` | Screen background: silk plum, at night | — |
| `surface-raised` | 0.275 0.072 314 | `#341b40` | Panels, modal cards | — |
| `surface-tonal` | 0.36 0.085 315 | `#4e2e5b` | Secondary buttons, quick-offer chips, selected fills | text 10.2:1 |
| `surface-tonal-pressed` | 0.42 0.09 315 | `#5f3d6f` | Pressed tonal controls | text 8.0:1 |
| `divider` | 0.40 0.06 315 | `#543e5e` | Dividers, the slider track, input borders | text-muted 5.4:1 |
| `text` | 0.965 0.018 85 | `#f9f3e6` | All primary text: ivory | 16.4:1 on surface |
| `text-muted` | 0.82 0.032 320 | `#cebed1` | Secondary text, icons | 10.3:1 on surface |
| `text-disabled` | 0.64 0.032 318 | `#958699` | Disabled labels | 3.0:1 and more on raised |
| `accent` | 0.83 0.155 82 | `#f9bc38` | **Lamp gold. The one filled primary button on a screen. Nothing else** | on-accent 9.5:1 and more |
| `accent-pressed` | 0.75 0.145 76 | `#e29f2b` | The pressed primary button | on-accent 4.5:1 and more |
| `on-accent` | 0.24 0.07 312 | `#2a1337` | The label on the primary button | — |
| `profit` | 0.83 0.135 165 | `#63e3b1` | Profit amounts, **always with the word** "profit" | 9.5:1 on raised |
| `loss` | 0.77 0.14 8 | `#ff8ca3` | Loss amounts, **always with the word** "loss" | 6.9:1 on raised · 5.1:1 on tonal |

**"Festival evening"** (*Phase 30k*; the owner: "color family need an update along with font; to make game elegant and attractive"): silk plum for the night, lamp gold for the one thing to do, ivory for paper and words. Two colours keep the gold company, in drawings and on ribbons with a title, never on a button: **`rani`** `#da3577`, the pink of a festival saree, and **`peacock`** `#009298`, for water, glass and night. `text` reads on both at 3:1, so only in `title` or larger. *Before Phase 30k the game was dark blue and marigold ("Dusk stall").*

**Scene roles — illustration only, never UI chrome:**

| Role | Hex | Role | Hex |
|---|---|---|---|
| `scene-awning` | `#dd6d45` | `scene-brass` | `#cda448` |
| `scene-paper` (awning stripes, tags) | `#f8eed7` | `skin-1 … skin-5` (face kit) | `#e1bc9d` `#c99976` `#b77d56` `#996341` `#754932` |
| `scene-ink` (text on tags; 13.0:1) | `#2c1738` | `hair` | `#291f18` |
| `scene-counter` · `scene-counter-edge` | `#70482b` · `#885e41` | | |

**Item materials** (*Phase 15*, the item kit, component 14; scene roles, illustration only): `scene-copper` `#c67f4d` · `scene-steel` `#bcc6cd` (steel, tin and stone) · `scene-wood` `#a8855d` · `scene-dark` `#1b150f` · `scene-glass` `#acdcdb` · `scene-indigo` `#7284cc` (indigo and blue cloth) · `scene-green` `#5dad70`. Brass, paper and red cloth use `scene-brass`, `scene-paper` and `scene-awning`. An item stands on a `surface-tonal` disc, as a face does: every material but dark reaches 3:1 against it, and `scene-ink` details reach 3:1 against every material. A dark item is a near-black body (1.7:1, like the faces' hair) whose `scene-steel` and `scene-brass` parts carry its shape (7.8:1 and more). `palette.py` checks each pair.

**The genie** (*Phase 30d*, component 15; scene roles, illustration only): `genie` `#6adcc4` · `genie-shade` `#35ada2`, lamp smoke in a green teal. He stands on no disc, so both reach 3:1 on `surface`, `surface-raised` and `surface-tonal`, and his `scene-ink` features reach 4.5:1 on `genie`. His lamp is `scene-brass`. **Not blue:** he mustn't look like anyone else's genie (§8).

**The marigolds** (*Phase 30e*, component 16; scene roles, illustration only): `marigold-deep` `#e25500`, `marigold` `#fb8900` and `marigold-light` `#faca4b`, a real marigold's rings from the outside in, and the petals' three colours; its leaves are `scene-green`. Each reaches 3:1 on `surface` and `surface-raised`. They're redder than `accent`, and only ever a drawing, so the one marigold-coloured button still stands alone.

**The offer slider's track** (*Phase 30e*, component 3): `profit-track` `#2f5136` and `loss-track` `#6c352f`, `profit` and `loss` turned down. The bar over them reaches 3:1 on each. Only the slider uses them.

**The painted sign** (*Phase 30g*, §2.2): `sign-board` `#003e54`, the peacock blue of the shop sign's board (component 18), where the name in `marigold-light` reads at 4.5:1 and more, on a shade of `marigold-deep`. `sign-shade` `#852d36` is the shade of a painted title in `text`. A shade is never a letter's own colour, a fill or a border.

**The light behind the scene** (*Phase 30h*, §2.4; scene roles, illustration only). Each time of the market day has the wall where its light falls and the wall beside it; `surface` is the floor of all four, and `scene-edge` `#100519` the dark round them:

| Time | `-light` | `-wall` | `text` · `text-muted` · `profit` · `loss` at its lightest point |
|---|---|---|---|
| `morning` | `#5c2900` | `#421529` | 10.7 · 6.7 · 7.4 · 5.4 |
| `day` | `#003f4b` | `#26224a` | 10.3 · 6.5 · 7.1 · 5.2 |
| `afternoon` | `#641f0b` | `#44112d` | 10.9 · 6.8 · 7.6 · 5.5 |
| `dusk` | `#532c00` | `#221241` | 10.9 · 6.9 · 7.6 · 5.5 |

Every point of the light is a mix of its time's four colours, and a mix is never lighter than the lightest of them, so what reads on the `-light` colour reads anywhere on it. `palette.py` checks the four text colours there at 4.5:1, and `text-disabled`, the marigolds and the genie at 3:1. Nothing else is ever in these colours.

**The lips** (*Phase 30h*, §2.4): `accent-lip` `#ae6717` under the gold button, `surface-lip` `#180920` under a tonal one. No words stand on them.

**Ramps** (9 steps each, from the tool):
- Neutral, hue 314: `#fcf6ff #f2daff #d9c0e6 #b29abf #8d769a #6a5476 #4e3859 #331f3d #200c29`.
- Accent, hue 82: `#ffeccb #ffd077 #efb229 #cb9400 #a57700 #805c00 #644700 #4a3400 #312100`.
- New roles come from these ramps.

**Rules:**
1. **One accent, on the primary action only.** At most one filled gold button per screen. Gold never colours text, icons, borders or backgrounds.
2. **Status colour never stands alone.** "+₹80 profit", "−₹50 loss". Mood is a face plus a word (F2).
3. **One fixed palette** (decided 2026-11-24). The game ignores Android's dark/light setting, and the status-bar icons are always light.

### 2.4 Surfaces

- **Solid only.** No blur, no transparency except the modal scrim (`surface` at 60%), and no gradients **but one: the light behind the scene**, next.
- **The light behind the scene** (*Phase 30h*; PRD F23; `core.ui.Backdrop`, `core.art.LightArt`). The stall's back wall, behind every screen, lit by the hour of the market day. *The owner, 2027-01-02: "i felt fontography need more attraction; and color grading".*
  - **Four hours, and nothing between them.** They follow the day's customers, not a clock (DR12): **morning** until the stall is open and a quarter of the day's customers have gone, gold coming in low from the left; **day** until half have, a cool noon from above through the awning; **afternoon** until three quarters have, terracotta from the right; then **dusk**, a lamp over an indigo evening, for the last of them, the kanakku and the tier-up. Before there's a game it's morning.
  - **One light each,** wide and soft, with its source off the screen, or the lamp, above the customer. Daylight has faint shafts in it, as through cloth; the lamp has none. The floor is `surface` at every hour, and the edges are darker.
  - **It says nothing the words don't.** No price, mood or chance shows in it.
  - **It never moves.** When the hour changes it fades over in 0.6 s, under whatever is on screen; with "Remove animations", in 100 ms. Screens come and go over it. Then nothing more is drawn for it (DV-5).
  - **No steps show in it:** it's drawn small and stretched, with a grain finer than the eye sees (TRD TD-42).
  - Where it isn't: the shared deal card, which stays on `surface`, and the dev menu's sheets.
- **The lip** (*Phase 30h*): a button's or a tile's face stands 4 dp higher than its foot, which shows under it as a lip of `accent-lip` or `surface-lip`. **Only what a tap presses has one,** so the eye can tell it from a banner or a label. The button is no taller for it. Pressed, the face goes down onto the foot (§4); disabled, it has no lip. Text and icon buttons have no face, so no lip; nor has a list's row.
- **One shadow, `shadow-raised`:** 0 8 dp 24 dp, black at 35%. **Only the bottom panel, modal cards and the paper price tag cast it.** Nothing else has a shadow. *(What a painted letter stands on is a second letter, solid and in a colour of its own, not a shadow: §2.2.)* *Its black is `palette.py`'s `shadow` role, which is never a fill, a border or text (Phase 6).*
- **Borders:** 1 dp, and only for dividers (`divider`), inputs, and the selected state (`text`, over a tonal fill). Buttons have no borders.
- **Radius scale: `4 · 8 · 24`.**
  - **4:** tags, patience marks, meter ends.
  - **8:** buttons, chips, inputs, list-row press fills, and the paper a customer's words are on.
  - **24:** panels, modal cards, sheets.
- **Corners that nest stay concentric:** outer = inner + the padding between. A panel (24) with 16 padding holds buttons of 8.

### 2.5 Icons

- **Material Symbols Outlined** (Apache-2.0): weight 400, optical size 24, grade 0 — matched to the text's 400 weight.
- **Filled** (FILL 1) only for an active or selected state, e.g. `volume_off` while muted.
- **Size:** 24 dp, centred in a 48 dp target.
- **Colour:** `text` or `text-muted`. Never accent.
- **Baked:** only the glyphs we use go into an atlas at build time (TRD TD-26), through the fonts' distance-field baker if LLD U20 confirms it (TD-36). No other icon set.
- **The subset holds:** `pause`, `add`, `remove`, `currency_rupee_circle` (the coin), `info`, `error`, and from Phase 7 `arrow_back`, Settings' way back, top left (*the owner's yes, 2026-12-07*), and from Phase 14 `settings`, the stall's gear (*the owner's yes, 2026-12-14*; from Phase 23 `volume_up` and `volume_off`, the stall's mute, *the owner's yes, 2026-12-25*). `volume_off` is the one filled glyph, so it has its own file.

### 2.6 Large screens and landscape

- **The game stays portrait** (PRD F20; `appCategory="game"` keeps the lock on tablets, TRD [T11]).
- On screens wider than 480 dp, **the scene stretches the full width** — the awning, wall and counter — while **panels and text stay in a 480 dp column**. Text lines stay under 70 characters.
- Text inside the column stays left-aligned.
- **As built** (*Phase 23a*): the panel's fill runs the full width; everything else, the awning and the counter too, is in the column, in the middle. Stretching the scene waits until a tablet matters.
- **Under 300 dp wide,** everything scales down evenly; under 240 dp wide or 480 dp high, one card asks for a bigger window (EDGE-CASES DV-6).

### 2.7 The component set

These are the only building blocks. Each is one scene2d widget style, built in code (TRD TD-19). Every interactive component has the states listed.

| # | Component | Spec | States |
|---|---|---|---|
| 1 | **Button** | **Primary:** `accent` fill, 52 dp high, radius 8, `label` in `on-accent` — at most one per screen. **Secondary:** `surface-tonal`, 48 dp. **Text:** no fill, `text-muted`, 48 dp. **Icon:** 48×48 dp, a 24 dp glyph | **The lip** (*Phase 30h*, §2.4): a primary or secondary button's face is its height less 4 dp, and stands on a foot that shows under it: 48 dp on `accent-lip`, 44 on `surface-lip`. The label sits in the middle of the face. **Pressed:** on touch-down, within 100 ms — the pressed colour, and the face and its label go down 4 dp onto the foot; a text or icon button, which has no face, takes a tonal fill and a 0.97 scale. **Disabled:** primary and secondary buttons take a tonal fill and lose their lip, the face staying where it was; text and icon buttons keep no fill; all use `text-disabled`, ignore taps and stay 48 dp. *Decided 2026-12-05 by the owner, to match the build; it read as if every button took the fill (code review, finding 7)*. **Busy:** while a commit runs, taps are ignored; past 400 ms the label becomes "Saving…", and the button keeps its width. **A line under the label** (*Phase 30i; Accept only*): what the tap gains or loses, in `caption`, in `profit`, `loss` or, for neither, `text`, 4 dp closer than two lines stand: "₹245 too much", "₹30 saved", "+₹125 profit", "−₹145 loss", or "Market price" and "No profit" when it's neither. Both lines are inside the 48 dp at M; at XL the button grows to hold them. It may run 4 dp into the room at each side of the label, so it never makes the button wider, and no row breaks because of it. Pressed it's in `text`, and disabled in `text-disabled`, like the label. **A row that doesn't fit** (XL text on a 320 dp phone) stacks its buttons full width, the primary at the bottom (§6; Phase 6). One that's only a few dp too wide keeps its line: each button then has 12 dp beside its words, not 16 (*Phase 30g*) |
| 2 | **Quick-offer chip** | Secondary-button style, 48 dp high: "−10%" and "−25%" when buying (a true minus sign, U+2212), "+10%" and "+25%" when selling, and "Last price?". One tap makes the offer (F2 AC10); a chip that can't move the price by a bazaar step is disabled | As Button. After "Last price?" is used, it's disabled for that haggle |
| 3 | **Offer slider** | *Since Phase 30e* an 8 dp track, radius 4, in two colours that meet at the price where the deal turns (the market price when buying, what you paid when selling): `profit-track` where an offer gains, `loss-track` where it loses. From there to the thumb runs a bar in `profit` or `loss`, so its length is how much. A 24 dp `text` thumb (28 dp while dragging) inside a 48 dp target. The value shows above it in `price`, and under that the same in words, in `label`: "₹140 below market", "+₹125 profit"; for a fake you've found out, against its scrap value: "₹20 above scrap". **On a short screen those words stand inside the track's own 48 dp target, over the track,** so they cost the screen no height; at XL there they're in `caption`. (*It was a 4 dp `divider` line, `text-muted` up to the thumb.*) It moves in bazaar steps (TRD §4.2). When buying, its lowest stop is your last offer, since offers only rise (PRD F2), and it starts there; before your first offer, it starts at a price that doesn't lose against the market, within what you can pay: the lower of the −25% chip's price and the market price, or the higher of +25% and the market price when selling (PRD F2; *Phase 30b*). *Phase 12a:* a customer with patience for one offer (the rushed buyer) starts it one bazaar step from their price, so Offer straight away never loses them; dragging further is the player's risk. When selling (Phase 9), the mirror: its highest stop is your last price, since your price only comes down. **Its whole 48 dp target stays at least 32 dp from both screen edges**, clear of the back gesture's 30 dp zone (EDGE-CASES IN-4). On Android 10+ its area is also excluded from the back gesture. *Decided 2026-11-25 from Phase 4's measurement; it was 24 dp* | Disabled when you can't afford any offer. Dragging |
| 4 | **Price tag** | `scene-paper` with a notch and a hole, `scene-ink` text, a `caption` line over a `tag` amount, radius 4, rotated at most 4° at rest, with `shadow-raised`. The caption names whose price it is: "He asks" from a seller, "She offers" from a buyer (Phase 9) | At rest. **When its price moves** (*Phase 30e*) it swings on its string, up to 9° and dying away in 0.9 s, and in a haggle the change lifts off it in `profit`, in words: "₹35 down". Nothing there is ever under it but the gap above the row |
| 5 | **Face** | The face kit (IDEA D2) in `skin-*` and `hair`. **The mood word always sits beside or below it.** *The kit, as built in Phase 11:* on a `surface-tonal` disc, a face shape (round, oval or long) in one of `skin-1` to `skin-5`, with ears and a neck a shade darker; hair in `hair` (short, side-parted or receding for men; a bun, a plait or open for women); eyes and brows in `hair`, the brows and mouth carrying the mood. A man may have a moustache, a cap; a woman a bindi, earrings in `scene-brass`, a saree border. Anyone may wear glasses. Clothes in `scene-awning`, `scene-counter-edge` or `scene-paper`, trims in `scene-brass`. **The look comes from the visit, never the personality** (F3 AC4): the same customer keeps their face through a haggle and a restart | Expression changes are a 150 ms crossfade, 100 ms with animations off (§4). *Phase 30e:* as the mood lifts the face swells once, by a tenth; as it drops it shakes, 4° each way; both in under half a second. A new customer's face fades in once it's drawn, and does neither |
| 6 | **Speech line** | `display`, in curly quotes. **In a haggle it's on paper** (*Phase 30h*): `scene-ink` on `scene-paper`, radius 8, 13.0:1, with a tail pointing up under the middle of the face, so it's plain who speaks; while a hint about the goods puts them in between, there's no tail, since it would point at the goods. The paper reaches 12 dp past the words into the side margins, and 8 dp above and below them into the gaps (4 on a short screen), so the words, their lines and everything round them stay where they were. No shadow: it lies flat on the wall. On the voice picker the sample is in `text` on its tile. Two lines at M; may wrap to three at XL, on a 316 dp phone too; never truncated. `SpeechFitsTest` measures every haggle line at a five-digit price (*Phase 26*); new words fade in, in 150 ms (*Phase 30e*); a regular's first line, which names an item, may take up to five at XL there, whichever item it is (*K32; measured since Phase 27*). Long-press reports the line (F19) | — |
| 7 | **Meter** | **Patience:** a 10 dp mark for each round of patience the customer starts with (five in the sketch; four for the slice's seller; up to eight for a patient personality and a good reputation, Phase 9), radius 4 — filled in `text`, empty as a 1.5 dp `text-muted` outline — plus the words "3 left". When the word, the marks and "3 left" don't fit on one row (XL text on a 316 dp phone), they wrap onto a second; they never widen the screen (*Phase 9: six marks at XL pushed the haggle's middle sideways and clipped the speech line*). **Goal bar:** an 8 dp `divider` track with a `text` fill, plus "₹5,900 of ₹8,000". Its words by the goal (*Phase 19*): "Shop: ₹1,600 of ₹8,000, Periyappa's gift" until the first profit; after the shop, "Find all 40 items: 8 found" with "Showroom: coming in an update" under the track; with all 40 found, "Beat your best deal: ₹1,100 profit" and "More of the bazaar arrives in updates.", with no track, since nothing fills. It sits on the stall, under the top bar, and on the kanakku, under the day's profit (*Phase 14*; Phase 12a had put it on the haggle screen until the stall existed, and the haggle no longer shows it) | Static. *Phase 30e:* a round of patience just lost is seen to go: its mark swells and fades, in 0.35 s; "1 left" is in `loss`. The goal's fill slides to its new length in 0.6 s, and on the kanakku the part today brought is in `profit` |
| 8 | **Panel** | `surface-raised`, radius 24 on its exposed corners, 16 padding, `shadow-raised`. It holds a screen's controls at the bottom | — |
| 9 | **Modal card** | `surface-raised`, radius 24, 24 padding around its text and 16 from its sides and bottom to its actions, so a button in a corner is concentric (24 = 8 + 16; *the owner, 2026-12-01*), at most 400 dp wide, over the scrim. `title`, then `body`, then actions at the bottom right: [secondary or text] [primary]. The title wraps like the body: unwrapped, "Can't open Google Play" at XL text widened the card past a 316 dp screen (*Phase 13*). On a screen too short for the card, the title and the actions stay and what's between them scrolls; a card with a list scrolls the list (*Phase 20*). While there's more than fits, a 4 dp `text-muted` bar in the card's margin beside it says so and shows where you are; it's never dragged (`CardList`, *Phase 23a*) | Enters in 250 ms; leaves in 150 ms (§4) |
| 10 | **Banner** | `surface-tonal`, radius 8, 12 padding, under the top bar: an icon, a `body` message, and one text-button action. The icon is Material Symbols' `error` or `info`, in `text` (*added to the subset with the owner's yes, 2026-12-01*) | **Error** banners stay until the problem is fixed. **Info** banners leave after 4 s. **Hints** (*Phase 12a*): the `info` icon, the hint, and "Got it"; a hint stays until "Got it", then never shows again (PRD F1). *Since Phase 30d* Deepu (component 15) stands at a hint's right, over its "Got it", in place of the `info` icon; with him turned off the icon is back. *On a result card* (the goal's hint, on the first deal), the hint is a `body` line with the `info` icon, above the card's button, and Continue dismisses it with the card: a card keeps one action (*Phase 12a, item 4*) |
| 11 | **List row** | At least 56 dp high (72 with a caption). A 40 dp item drawing, a `label` title with a `caption`, and the price on the right in tabular `label`, which moves under the words when it would squeeze them (*Phase 18*). A 1 dp divider, inset 16 | Pressed: a tonal fill. Selected: a 1 dp `text` border |
| 12 | **Empty state** | A `title` saying what goes here, a `body` line saying how to get it, and **one** secondary button. Left-aligned. Optionally one small scene object, such as an empty gunny bag | — |
| 13 | **Skeleton** | Only where something really loads (the shop's product list later; a launch slower than 300 ms): static `surface-tonal` blocks shaped like the rows they replace. **No shimmer animation** | — |
| 14 | **Item drawing** (*Phase 15*) | The item kit: an item's art kit in content, `shape:material`, drawn in a 120-unit grid on a `surface-tonal` disc, as a face is. 14 silhouettes (lamp, tiffin, box, vessel, disc, lock, scale, lantern, board, cloth, figure, car, horn, pen), the body in its material's colour (§2.3's item materials), lines in `scene-ink` (`scene-steel` on a dark body), fittings in `scene-brass` (`scene-steel` on brass). 72 dp on the haggle and Inspect, 40 dp in a list row. **The item's name always sits beside it:** items of one shape and material look alike, by design. A drawing not yet made fades in when it is, as a face does (150 ms; 100 ms with animations off) | Static |
| 15 | **Deepu, the genie** (*Phase 30d*; PRD F22) | Drawn in code (`core.art.GenieArt`, the 120-unit grid): a flame of hair, a big round face with pointed ears, one brass earring, a waistcoat in the awning's colours, and a tail of smoke in place of legs. Six poses, one for each mood: calm, hello, cheer, worry, ouch, wow. 56 dp; 96 dp on the voice picker, where he comes out of his lamp; on a short screen 56 dp there too, with his words in `caption` in place of the line under the title, so the voices stay in view. **His words always sit beside him,** in `surface-tonal`, radius 8: `caption` in a corner, `body` on a card. Where:<br>• **The haggle, the stall and the auction:** in a corner at the right, over space the screen already has, so nothing moves to make room for him. Where his words don't fit, he stands alone<br>• **A result card, the kanakku and the tier-up:** a row with his words<br>• **A hint:** in its banner<br>• **The shared deal card** (*Phase 30b*): cheering, without a word<br>**Only ever one on a screen:** while a hint or a card is up, the corner is empty | His pose crossfades in 150 ms. When he has something new to say he stirs, then rests (§4). In a haggle and at the stall he's a button, "Deepu the genie", with a 48 dp target, and opens his tips. At an auction he takes no tap. Off in Settings: nowhere |
| 16 | **Marigolds** (*Phase 30e*; PRD F23) | Three in a row under a deal's title, 32 dp each, 4 dp apart: the ones earned in `marigold-deep`, `marigold` and `marigold-light` with two leaves, the rest as a 1.5 dp `text-muted` outline. **Their words always sit beside them,** in `label`: "A brilliant bargain", "A strong bargain", "A fair deal", "A profit, under the market price", "Over the market price", "Sold at a loss", "No profit, no loss". On the kanakku they're a count in words, "Marigolds today: 7 of 12", with one 20 dp flower | The earned ones open one after another as the card comes, 0.18 s apart, each in 0.35 s, past its size by an eighth and back: the one thing in the game that overshoots. Six petals, 6 dp, fly from each, no further than 21 dp from its middle |
| 17 | **Petals** (*Phase 30e*) | Marigold petals, 10 dp, in the three marigold colours, falling behind the card and over the scrim: 18 for a deal with two marigolds, 36 for three and for the tier-up | All gone within 2.8 s. Once for each card: coming back to it from Share deal brings none. Never over a card, a word or a button. With "Remove animations", none |

| 18 | **The shop's sign** (*Phase 30g*) | "Bazaar Boss" in `sign`, `marigold-light` on `marigold-deep`, on a `sign-board` board (radius 4) in a 4 dp teak frame (`scene-counter-edge`, radius 8), with a 32 dp marigold at each end. 64 dp high and as wide as its place; narrower than its letters need, all of it is that much smaller. Two places: over the awning on the first screen, left out on a short one, where the voices need the room; and at the foot of the shared deal card, 208 dp wide, beside Deepu. Never on a game screen: the player's there already | Static. It takes no tap |

**The haggle screen after G1** (*Phase 12a, 2026-12-14*; PRD F2). Built from the components above; nothing new:
- **Who's here:** the `caption` over the mood names the customer and which way the deal goes: "Shrewd trader, selling to you"; "Antique collector, buying from you". The item's name is the item's own line.
- **What it's worth:** under the item's name, a `caption` line in `text-muted`, with tabular figures: its condition and market price, "Good condition, market price ₹560" (a comma: the font has no middle dot, and §7 uses none). The five conditions, worst to best: "Poor condition", "Fair condition", "Good condition", "Very good condition", "Like new". *While you sell (Phase 30b),* a second `caption` line under it, in `text`, says "You paid ₹420"; while you buy there's no line and no gap.
- **The words, then the goods** (*Phase 30h; `ShortScreenTest`*): what they say comes right under the face that says it, then the item's name, what it's worth and its price tag. **While a hint about the goods is up (the market price, selling, or Inspect), they come first:** a hint takes the room of one of the two, and on a 360 × 800 dp phone the words would push the price it speaks of under the panel. Any other hint leaves what they say under their face, so an answer is read first. *Until Phase 30h the goods always came first. That was for the goal bar over the haggle (Phase 12a, item 4; seen on `Medium_Phone_API_36.1`, 2026-12-14), which moved to the stall in Phase 14.*
- **The goal bar** (Meter), under the top bar, full width: "Shop: ₹1,600 of ₹8,000". *Moved to the stall in Phase 14*, which gives the haggle's middle its room back.
- **Hints** (Banner), one at a time, at the top of the haggle's middle, under the goal bar, so they scroll with it: at XL text on a 316 dp phone a hint is taller than the room above the panel, which covered its "Got it" when it sat above the middle (*Phase 12a, item 4; seen on the emulator, 2026-12-14*). On a result, a line on its card, dismissed by Continue. **A hint's words end above the panel, even there, in every voice** (*Phase 27*; `HintsFitTest`): about eight lines beside "Got it" over a haggle, and seven over the morning's panel. One that's longer is reworded, never cut.
- **The error banner** ("Couldn't save…") sits there too, above any hint, and the middle scrolls back to the top when it appears, stopping a fling still going (*Phase 19*): at XL text on a 316 dp phone the panel covered its last line when it sat above the middle (*Phase 13, item 6; seen on the emulator, 2026-12-14*). At M text it looks as before, under the goal bar.
- **The result:** under the profit or cost, a `body` line against the market price, "₹140 below market" when buying and "₹90 above market" when selling, in the profit colour when it's in the player's favour and the loss colour when not, "At the market price" in `text` when equal; the words carry it, never colour alone. Last, on the deal card and the Lesson alike, a `caption` line says who comes next: "Next: Busy shopper, buying". *From Phase 14* the player chooses whom to serve, so it names the first customer waiting at the stall; after the day's last customer it says "That was the day’s last customer", and Continue brings the evening.
- **Their last words** (*Phase 26*): the first line of the Lesson, and of the deal result after its marigolds (*Phase 30e*), is what the customer says as they go, in curly quotes, `body` in `text`: “Take care of it, boss.” after a deal, “I have other stalls to see.” when they leave, “Okay, boss. It comes home with me.” when the player does. A long press reports it, as any spoken line.
- **Share deal** (*Phase 21*; PRD F12): on the result of a sale at a profit only, a secondary button before **Continue**, which stays the one marigold button. Both rest while the card is drawn, under half a second, and Android's share sheet opens over the result. If it can't: "Couldn’t share", "Nothing was sent. Your phone may be out of space or have no app to share with." and **Close**, which brings the result back.

**The deal card, as it's sent** (*Phase 21, 2026-12-23*; PRD F12; EDGE-CASES AB-1): a picture 1080 pixels square, laid out as a 360 dp screen at three pixels a dp and always at M text, so it's the same from every phone.
- **Top to bottom,** on `surface`, 24 dp in from the sides: the awning, edge to edge; the item's drawing at 96 dp with its name in `title`; "Bought" in `caption` over the price in `tag`, an arrow, and the price tag captioned "Sold"; then, at the foot, the coin with "Game money. No real money." in `label`, and the shop's sign (component 18, *Phase 30g*; it was the name in `title`). *Since Phase 30b* Deepu cheers in the bottom right corner at 104 dp, 12 dp from the edges, unless he's off in Settings.
- **The arrow** is the `arrow_back` icon turned round: no font of ours has "→".
- **Nothing else:** no date, no name, no link, no ID, no banknote, and nothing that looks like a receipt.

**Share my stats** (*Phase 21*; PRD F18): a row in Settings after the versions, "Your game numbers, as text". It opens a card with every line that would be sent, in `body`, scrolling at XL text; **Close** (text; back's choice) and **Share** (marigold). When nothing takes it: "Couldn’t share", "Nothing was sent. Your phone may have no app to share with."

**Report a problem** (*Phase 25; written here by doc check 12*; PRD F19): a row in Settings, "Write to us by email". Two cards, in the game's plain English in every voice:
- **Why:** "What is it about?" in `text-muted` over the reasons as list rows ("A bug", "Lost progress", "A line that offends"), with **Close**.
- **The message:** "Your email app opens next. Nothing is sent until you send it there. If it can’t, write to us at this address:" in `body`, and our address in `label`. Then, only if the game has crashed before, a selectable row, "Include the crash note", left out at first; its caption says what a tap does. Then "The whole message" in `label` over every word that would be sent, in `caption`, `text-muted`; it all scrolls. **Close** (text; back's choice) and **Send report** (marigold). The card stays up after Send report, so the player comes back to the message and the address.
- **Report this line:** hold a spoken line for half a second, on any screen or card, and the message card opens under that title. Nothing on the screen says so: it's in no hint.

**The stall** (*Phase 14, 2026-12-15*; PRD F6; APP-FLOW row 2). Built from the components above and the scene; one new piece, the slot tile, is a secondary button's fill with two lines:
- **Top bar:** the gear (an icon button, Settings) at the start, then **mute** 8 dp after it (*Phase 23*; PRD F14: `volume_up` with the sound on, a filled `volume_off` while muted, §2.5), the coin and the cash at the end, as the haggle has Pause and the cash. **The goal bar** under it.
- **The middle scrolls**, so nothing clips at XL text, and a tap never moves the page (*Phase 30a*): the banners first (the save's error banner, then HE-7's info notice, "The customer left: what they wanted has gone.", which leaves after 4 s); then **the awning**, stripes of `scene-awning` and `scene-paper` at least 16 dp wide, a 24 dp band with a scalloped end under each stripe (a radius-8 fill); then "Day 4" in `title` and "Reputation 52 of 100" in `caption`; then "On display" in `label`, with the godown's button at the end of its line (*Phase 18*), over **the counter**: `scene-counter` under an 8 dp `scene-counter-edge` lip, radius 24, holding the 4 display slots in two columns 16 dp inside its body, so their radius-8 corners are concentric (24 = 8 + 16, §2.4; *it was radius 4, found by §10 Q10 in Phase 14's proof*).
- **A slot tile:** `surface-tonal`, radius 8, 12 padding, at least 48 dp high, and since *Phase 30h* its face on a lip when a tap does something (§2.4); a `label` (the item's name, or "Empty") over a `caption` in `text-muted` that says what a tap does: "Tap to put an item here", "Tap to take it off display", or "A customer waiting wants it" (no taps then). Pressed: `surface-tonal-pressed` (`text-muted` on it is 4.53:1, added to `palette.py`'s pairs). An item comes off display at once, with no question: it can be put back (§7).
- **The empty state** (§5): when every slot is empty and nothing is off display, a `body` line under the counter, "Nothing to put out. What you buy from sellers goes on display by itself."
- **While trading,** "Waiting for you" in `label`, then one list row per customer (up to 3, DR40): "Busy shopper, buying from you" over the item's name; a tap serves them, and their haggle opens over the stall.
- **The bottom panel, by the day's phase:** the morning, a `body` line and the one marigold button, **Open the stall**; trading, the text button **Close for the day** at the start; the evening, "Day 4 done" in `title`, a `body` line and **Start Day 5**. The evening is in the panel, not a card, so back still asks "Leave the game?" and never starts a day; the kanakku comes before it (*Phase 19*). As a shop, the title is "Your shop, day 4", the counter has 6 slots, and "Found X of 40 items" goes, since the goal bar says it.
- **Cards:** "Put on display" lists the items off display as list rows (name over condition), scrolling when they're more than fit, with Close; "Leave the game?" says whether the stall is saved, as Pause does, with Stay (text; back's choice) and **Leave game**.
- *Phase 15:* **"Found 3 of 40 items"** in `caption`, `text-muted`, under the reputation line (PRD F4 AC4). The list rows, the customers waiting and the "Put on display" card's, lead with the item's 40 dp drawing (component 11).
- *Phase 20* (PRD F11; APP-FLOW's Low cash): **while broke,** the secondary button **Periyappa can help** under "Found 3 of 40 items", 12 dp below. **While a loan is open,** "Periyappa's loan: ₹556 left" in `caption`, `text`, above it.
- **The low-cash card:** "Low on cash" over what Periyappa says, in the chosen voice (*Phase 27*): Periyappa: “Don’t worry, it happens. Pick any of these, and keep trading.” Then three list rows: Periyappa's loan with its amount, Scrap something, and Cheap-seller day, each with a `caption` saying what it does. One that can't be taken now is drawn resting, with the reason as its caption. **Close**, a text button; no marigold, since no way out is the "right" one.
- **The loan's terms card:** the amount in the title, "The cash is yours at once. From each ₹100 you sell for, ₹20 goes to pay it back.", "No interest, and no deadline.", and "One loan at a time." in `caption`. **Cancel** (text; back's choice, to the low-cash card) and **Take the loan** (marigold). The deal card then says what each sale paid back, under its profit: "₹58 went to Periyappa's loan. ₹498 still to pay back.", or "It's all paid back."
- *Phase 20a* (PRD F6, DR26): **Today's special,** "Today's special" in `label`, then one list row: the gunny bag at 40 dp for a lot, or the item's drawing for a visitor, the line in `body` ("A toy shop is closing. Its lot is all toys.") over a `caption` in `text-muted` ("Everything in it is genuine.", or "Genuine, and they'll go lower than usual."). It sits under the counter while it can be claimed (from Day 2; *Phase 22*), and after the customers when it can't: then it's drawn resting, with the reason as its caption. Once claimed, only "Today's special: back tomorrow." is left, in `caption` under "Found 3 of 40 items". At XL text on a 316 dp phone it's below the fold in the morning, as the counter itself partly is, and scrolls into view.
- **The welcome-back card:** "Welcome back" over "Here's a cheap starter lot.", which is in the chosen voice (*Phase 27*), the four items as list rows (name over condition), then "All genuine. ₹550 for the lot." **Not now** (text; back's choice) and **Take it for ₹550** (marigold), which says "Not enough cash" or "Godown full" when it can't. While the lot waits, the secondary button **Starter lot: ₹550** stands under "Found 3 of 40 items", as "Periyappa can help" does. Never a word about having been away (DR28).

**Items and Inspect** (*Phase 15, 2026-12-15*; PRD F4; APP-FLOW row 4). Built from the components above; nothing new.
- **On the haggle,** the goods row leads with the item's drawing at 72 dp, its name, condition and market price beside it, and the price tag at the end. Under the worth line, the secondary button **Inspect**, which opens the Inspect screen. Opening it is free, so it stays enabled while the haggle lasts, even with every clue found: the player can read them again. **When the name's column can't hold the name on one line, or any word of the line under it** (XL text on a 316 dp phone: the drawing and a ₹2,170 tag left "table radio" 35 dp; a ₹655 tag left "Brass lamp" one word a line; both found on the emulator), the tag moves under the drawing and the name, left-aligned, with Inspect under it, as the action row stacks (§6: layouts reflow and never break a word).
- **A found-out fake** (PRD F4, the owner 2026-12-15): the worth line becomes "Fair condition, but fake: worth ₹150 as scrap", in `loss` (6.5:1 on `surface`, a pair in `palette.py`), so the words say it and the colour backs them. Inspect's own line drops the condition, which sits above it there: "Fake: worth ₹150 as scrap". Until its giveaway is found, nothing on screen differs from a genuine one.
- **The deal card,** for a found-out fake, compares with its scrap value, not the market: "₹640 above its scrap value: it's a fake", "₹60 below its scrap value: it's a fake", or "At its scrap value: it's a fake", in the profit or loss colour as the market line is.
- **The Inspect screen.** **Top bar:** the back arrow (an icon button, back to the haggle) and "Inspect" in `title`, as Settings has. **The middle scrolls:** the save's error banner first, as on the haggle; then the item, its 72 dp drawing with its name in `label` over its condition in `caption` ("Good condition", F4 AC1), and a found-out fake's line under them, as on the haggle; and **the price tag** at the end, the price on the table, which moves under them as the haggle's does. *It was left out at first, and §10 Q15 found Inspect with none of the awning, the counter or a tag (Phase 15's proof).* Then "Clues" in `label`, and one row a clue in the item's order, which is the order "Look closer" finds them: its kind in `caption` ("Weight", "Marks" or "Wear"), over what it showed in `body` and `text` ("Heavy for its size: solid brass."), or "Not checked yet" in `text-muted` until it's found. A clue that gives a fake away says so under its line, after the `error` icon, in `loss`: "This gives it away: it's a fake." Rows sit 16 apart.
- **Inspect's panel:** the customer's patience meter, as on the haggle, since patience is what a look costs; a `body` line saying what a look costs, "Each look costs him a point of patience."; and the one marigold button, **Look closer**. When a look would take the last point, the line warns instead: "He'll leave if you look again: it's his last point of patience." (HE-12). With every clue found, the line says "Every clue is checked." and the button becomes **Back to the haggle**.
- **Inspect's states:** busy as every button is (taps ignored; "Saving…" past 400 ms). Losing focus shows the Pause card over Inspect, as over the haggle. **HE-12:** the look that takes the last point ends the haggle, so Inspect closes and the haggle shows its Lesson.


**The auction** (*Phase 17, 2026-12-22*; PRD F5; APP-FLOW row 5). Built from the components above; one new piece, the time bar, is a Meter's track and fill.
- **The stall's morning, while the auction is still to come:** a `body` line, "The kabadi auction is on this morning. Bid on a lot, or open the stall and skip it.", then **Open the stall** (secondary) and **Go to the auction**, the one marigold button, side by side: skipping is one tap, as going is (APP-FLOW §2.2). Once it's over: "Next auction: tomorrow morning." and **Open the stall**.
- **Top bar:** Pause (an icon button) at the start, the coin and the cash at the end, as the haggle has.
- **The middle scrolls:** the save's error banner first, as on every screen; "Kabadi auction" in `title`; **the two rivals** side by side, each a Face (component 5, 96 dp, their own look from their id and gender, the same every morning), their name in `label` and a word in `caption`, `text-muted`: "Bidding" (firm), "Leads" (pleased) or "Out" (annoyed), so the face is never the only signal (§6); **the lot:** during the peek, "The peek: 7 s left" in `label`, the peeked items as rows (the 40 dp drawing, the name in `body`, the condition in `caption`), then "2 more in the sack, unseen"; after it, "4 items in the sack"; **the price** on the Price tag (component 4), captioned "Price now", with **the countdown**, "4.6 s" in `title`, at the end of its row, so at XL text on a 316 dp phone the clock stays in view with the price (*Phase 17's proof: on its own row it fell below the fold, and a plain price left the screen with no awning, counter or tag, DESIGN §10, 15*); under it "Murugan leads", "You lead" or "Nobody has bid. Bidding opens at ₹1,350." in `body`, `text-muted`, and **the time bar**: an 8 dp `surface-tonal` track, radius 4, its `text-muted` fill shrinking with the peek's time and then the countdown's. **Under the bar, what a rival says** (*Phase 27*), in `body`, `text`, after their name: Murugan: “₹800. Slow and steady.” It's whoever acted last: the leader names their bid, or one who has just stopped says so; while the player leads and nobody has just stopped, nothing. It's last in the middle, so the longest line moves nothing above it.
- **The panel:** during the peek, "Bidding opens by itself, or start it now." in `body`, and **Start bidding**, the one marigold button; then **Leave** (a text button) at the start, and the bid buttons, "Bid ₹1,450" (secondary) and "Bid ₹1,400", the least bid, the one marigold button. **No grey buttons** (*Phase 30j*): while the player can't bid, the buttons go, their room stays so nothing moves, and the line says why: "You're winning. If nobody bids, it's yours." in `profit`, "Past your cash now. Sell at the stall, and bid again tomorrow.", or "Your godown is full. Sell or scrap something first." (DR17, HE-4, HE-8).
- **Cards:** Pause, "The auction waits. Nobody bids while you're away.", with Settings and **Resume**; under it **the lot is covered**, "Paused: the lot is covered.", so the peek can't be studied (HE-11). "Leave the auction?", "You won't win the lot, and nothing is paid.", **Leave auction** · Stay (§7; the auction pauses under it). The result: "Sold to you", "Sold to Murugan" or "No sale", then what the winner says, or one of those the player beat (*Phase 27*; nobody when nobody bid), what was paid, "3 items are in the sack." when won, then each rival's estimate in `text-muted`, "Murugan thought it worth ₹3,900." (DR19), "Game money. No real money." in `caption`, and **Continue**, or, with a lot won, **Open the sack** (*Phase 18*).
- **Motion:** the clock and the bar move every frame while the auction runs, the only moving clock in the game (APP-FLOW §2.2); a rival's face crossfades as their standing changes, as a customer's mood does.

**The Reveal and Sort** (*Phase 18, 2026-12-22*; PRD F5 AC6, AC9, AC10; APP-FLOW rows 6a, 6b). Both have the coin and the cash at the top, the save's error banner first in the middle, and the lot's items as tiles on the stall's counter.
- **The lot tile:** `surface-raised` on the counter, radius 8, 12 padding, and on Sort, where a tap marks it, on a lip (*Phase 30h*, §2.4): the 40 dp drawing, the name in `label`, the condition in `caption`; for a fake the player has found out, "Fake: worth ₹150 as scrap" in `body`, in `text` (`loss` on the pressed fill is 4.09:1, under §2.3's 4.5).
- **The Reveal:** the gunny bag, 96 dp, beside "Your lot" in `title` and "3 left in the sack", then "The sack is empty."; under them the counter, with a place kept for every item, so nothing moves but what falls. The panel says "Tap to bring the next one out now.", then "Tap to sort them now."; a tap anywhere does it. No button: there's nothing to decide. The motion is §4's. When the lot is taller than the screen, the middle follows each item as it lands, except while the save's error banner is up: then it stays at the top, so the banner is seen (*Phase 18's review fix*).
- **Sort:** "Sort your lot" in `title`, "Tap an item to mark it for scrap. You keep the rest." in `body`. Each tile adds "Keep. Scrap value ₹40" in `text-muted` and **Inspect** (secondary); a tap marks it: "Scrap for ₹40" in `text`, and the 1 dp `text` border. Inspect goes under the words when they would wrap beside it, so marking a tile never changes its height.
- **Sort's panel:** **Keep all**, the marigold button, while nothing is marked; then **Keep all** as a text button and **Scrap 3 items** in marigold, or **Scrap all for ₹120** with every item marked.
- **The scrap card,** Sort's and the godown's: "Scrap 3 items for ₹120?", each item with what it pays, "The scrap dealer pays at once. You can't get it back.", **Cancel** · **Scrap items**.
- **Inspect, for the player's own item:** the haggle's Inspect (component 4's tag, the clues) with "You paid ₹320" under the condition and "Looking is free: the item is yours." over **Look closer**. The tag shows the market price, or the scrap value once it's a known fake. With every clue found the button is **Back to the lot**, or **Back to the godown** from there.

**The godown** (*Phase 18, 2026-12-22*; PRD F9; APP-FLOW row 7). Top bar: the back arrow, then the gear beside the coin and the cash (*Phase 22*). "Godown" in `title` is under the awning, over the counts, as the stall's heading is: in the bar it pushed the cash into the margin at XL text on 316 dp.
- **The way in** is on the stall, at the end of the "On display" line: "Godown: 12 of 60", a secondary button. Under the waiting customers it fell below the fold with three of them.
- **The middle scrolls:** the save's error banner, the awning, then "12 of 60 items" in `label` and "Found 8 of 40 items" in `caption`. At the limit: "60 of 60 items: full", and in `body` "You can't bid or buy until you make room: sell something, or scrap it."
- **One List row (component 11) an item:** its drawing, name and condition, with "Paid ₹320" at the end. Under them, in `caption` and `text`, what sets it apart: "Fake: worth ₹150 as scrap", then "On display" or "A customer waiting wants it".
- **The panel:** two secondary buttons that say what's chosen, "All items" (or the category) and "Newest first". Each opens a card of rows, the chosen one with the selected border. No marigold: nothing here is the one thing to do. An empty godown has no panel.
- **An item's card:** its name, its condition, a known fake's line in `loss`, then rows for **Inspect**, **Put on display** or **Take off display**, and **Scrap for ₹200**, each with a line saying what it does. With the display full, "Put on display" is in the disabled text colour over "The display is full. Take something off it first." An item a waiting customer wants says so, and offers only Inspect (HE-7).
- **Empty:** the bag, "Your godown is empty", "Buy at the morning auction or from walk-in sellers.", **Back to the stall**. **Filtered to nothing:** "Nothing matches this filter", "12 items are in other categories.", **Clear filter**. Empty wins over filtered (EF-2).

**First launch and Settings** (*Phase 22, 2026-12-23*; PRD F1, F13, F16; APP-FLOW rows 1 and 9). Built from the components above; nothing new.
- **The voice picker:** the awning, "Choose a voice" in `title`, "It’s how your customers talk." in `body`, then the counter with three tiles, one a voice, each on a lip (*Phase 30h*): its name in `label` over its sample in `display`, in quotes, as a customer would say it. **Three equal choices, so nothing is marigold.** A voice chosen before has the selected border (SV-9); on a first launch none has. The panel: "You can change it any time in Settings." and **Mute sounds**, a secondary button that becomes **Turn sounds on**.
- **Settings:** list rows, each with its value now and what a tap does in its caption: "English. Tap to change.", "On. Tap to mute.", "Off. Tap to turn on.". In order: Voice, Sound, Vibration, Text size, Privacy policy, Terms, Credits & licences, App version, Save version, Share my stats. **Voice** and **Text size** open a card of rows, the one in use with the selected border, as the godown's filter does; **Sound** and **Vibration** change in place.
- **Credits & licences:** the back arrow and the title, then each entry's name in `label`, its licence in `caption` and `text`, and whose it is in `caption` and `text-muted`; then each licence's title in `title` and every paragraph of it in `caption`. No panel, and nothing to tap but back. The licences are shown as written, straight quotes and all (§7's copy rules are for our own words).
- **Hints:** the stall's own hint is a Banner at the top of its middle, as the haggle's is. **On Day 1 the customers come before today's special,** since that hint says to tap one: with the special first they were under the panel on a medium phone at M text. From Day 2 the special is back under the counter.

**The kanakku** (*Phase 19, 2026-12-22*; PRD F10, F7; APP-FLOW row 8). Built from the components above; nothing new.
- **Top bar:** the gear, the coin and the cash (*the gear since Phase 22; until then "Kanakku" was there in `title`, and beside the gear it had no room at XL text on 316 dp*). No back arrow: Continue is the way on, and back does the same. The screen's name is with the day, in the middle's first caption: "Kanakku, day 4".
- **The middle scrolls,** in the order of PRD F10: the save's error banner first; the awning; "Day 11" in `caption` over "Best deal today" in `title`; **the best deal** as the goods row (the 72 dp drawing, the name, "Bought for ₹400." and "Sold for ₹640.") with its profit on **the price tag**, captioned "Profit"; "Profit today" in `label` with the day's figure at the end, in `profit`, or "Loss today" in `loss`, so the word says it and the colour backs it; the goal bar, with "Your stall can become a shop. You've earned it: no cash is taken." under a full one; the reputation, with "−1 reputation: a buyer found out a fake." when one did; **today's deals** as list rows, each sale's "+₹240 profit" or "−₹120 loss" at the row's end, under the row's lines when it doesn't fit; the Lessons in `body`, one each; and the best deal ever, or "Best deal ever: today's".
- **The panel holds tomorrow's teaser,** in `label`, over the buttons, not the end of the scroll: on a day of 8 deals it was below the fold, and it's the line the day should end on (DR29).
- **Its buttons:** **Continue**, the marigold one. With a full bar, **Upgrade to a shop** takes the marigold and Continue is a text button beside it, stacked over it at XL text on a 316 dp phone.
- **Its empty states:** "No deals today" with "Tomorrow brings new customers."; "No sale at a profit today", with "What you bought can sell tomorrow." when nothing sold; "Your first deal will show here." for the best deal ever.
- **The tier-up card:** plain, as §4 has it: "Your stall is a shop now", "It shows 6 items to buyers, up from 4.", "Next goal: find all 40 items." and **Continue**. The controls under it rest, so one marigold button shows. F21's shop link joins it in Phase 37.

---

## 3. The eight that need no taste

1. **Whitespace:** double what feels right. Between groups, 24 or more (§2.1).
2. **Alignment:** everything snaps to the 16 dp side margins and the spacing scale. Text is left-aligned.
3. **Contrast:** every pair is checked by `palette.py`. Nothing below 4.5:1 for text, or 3:1 for controls.
4. **One accent:** one marigold primary button per screen, at most.
5. **Line length:** 70 characters at most.
6. **Consistent radius:** 4, 8 or 24, with nested corners concentric.
7. **A visible pressed state** on every interactive element, on touch-down. A control with no pressed state feels broken on a phone even when it works.
8. **Disabled and busy states** on everything interactive (§2.7).

---

## 4. Mobile feel and motion

**Feel:**
- **Scrolling** (godown, kanakku, settings): use scene2d's ScrollPane with fling on, an overscroll of at most 32 dp that settles back in 200 ms, and no bounce glow — close to Android's own feel.
- **Transitions are Android-style**, never iOS's sideways push. The incoming screen fades in and grows from 0.95 to 1.0 in 220 ms (ease-out); the outgoing one fades out in 150 ms. *Built in Phase 23a* (`core.ui.ScreenLayer`): the new screen takes taps from its first frame, the old one takes none, and a launch's first screen is simply there.
- **Feedback on touch-down, not release:** the pressed state appears within 100 ms. *Since Phase 30h* a button's face goes down onto its lip, as a key does (§2.4). **No animation ever blocks the next tap.** Every animation can be interrupted.
- **Haptics on meaningful moments only:** a deal closes, an auction is won, a tier-up. A 20–30 ms pulse, only with the Vibration setting on. Never on ordinary taps.
- **Sounds on moments, never on taps** (*Phase 23*; PRD F14, F23; `core.audio.Cue` is the list). A shop's till, not a casino's: no coin shower, bell or reel (CR2), and no music. Pausing, serving, opening Inspect, the godown and Settings are silent.
  - **What happened is a thing:** wood, cloth, metal and paper, from Kenney's "RPG Audio" (CC0), nine files renamed for their moment: an offer answered (`bookPlace1`), a deal (`metalLatch`), a customer leaving (`footstep01`), your bid (`bookPlace3`), the hammer (`chop`), an item out of the bag (`clothBelt`), scrap (`metalPot3`), the day's end (`bookClose`), the tier-up (`doorOpen_1`).
  - **What it means to you is a note** (*Phase 30f*), made for this game by `docs/design/sounds.py`. Four instruments: a plucked string for what goes well, struck china bowls (the jal tarang) for the marigolds, wood and a small drum for prices and for a customer who's put out, and a puff of air for Deepu. All are in one five-note scale, D Mohanam, so any two that overlap sound well together.
  - **Every sound says what the words say, and never more** (F23 AC9):

    | Moment | Heard | The words that say it |
    |---|---|---|
    | The slider moves | A tick, at most 22 a second, higher the better the price is for the player | The price and the line under it |
    | It crosses between a gain and a loss | A high string, or a low drum | "₹5 below market" turns to "₹5 above market" |
    | They answer a first offer, or name their last price | Paper | "Weighing your first offer." |
    | They take an offer well, or call the player back | Paper, and a string that lifts | "A fair move. She's listening." |
    | They take it badly | Paper, and a drum that drops | "…felt like an insult.", "You barely moved." |
    | A look finds a clue | Two bowls, the same whatever the clue says | The clue |
    | A deal with 0, 1, 2 or 3 marigolds | The latch, then 0, 1, 2 or 3 bowls going up, and a string under the third | "A brilliant bargain" |
    | A rival bids | A wooden knock; yours is the book | Who leads |
    | A sale fills the goal's bar | A string that slides up | "Shop: ₹2,140 of ₹8,000" |
    | The stall opens; the day ends | A rising phrase; the book, and a falling one | The stall; the kanakku |
    | The stall becomes a shop | The door, and the longest phrase, 2.3 s | "Your stall is a shop now" |
    | Deepu is asked for his tips | A puff | His card |
  - **Luck has no sound of its own:** every item out of a bag sounds the same, rare or not, and a won lot is the hammer, as a lost one is (F23).
  - **Their loudness** is evened out in `SoundId`: the files differ by about 20 dB, so each has its own volume. The tick plays at about −29 dB, the everyday ones at −25 to −17, and the deal, the hammer, three marigolds and the tier-up at about −15.
  - **The four heard all day** (paper, both bids, cloth) vary by a few hundredths in pitch from one time to the next. A note never does.
  - **To change one of ours,** change the script and run it again: it measures each file's length, loudness, pitch and ends, and pins it. To swap a recorded one, replace the file and its pin.
- **No keyboard anywhere:** nothing is typed (PRD §5).
- **Optimistic, but honest:** the pressed state shows instantly. A result appears only after its commit (TRD §3.2), hidden under the customer's reaction, which takes 150–300 ms.

**Motion, by how often it happens:**

| How often | What | Motion |
|---|---|---|
| Many times a day | Offers, counters, mood changes, price changes, patience | **The new state is there at once, or within 150 ms; what moves after that only points at it** (*Phase 30e*): the tag swings, the change lifts off it, the face swells or shakes, a lost mark of patience goes. All of it within 1.1 s, and the next tap never waits. The player's own price, as they choose it, changes instantly |
| A few times a day | Modal cards (deal result, confirmations), banners, screen changes | **200–300 ms.** In with ease-out; out faster, in 150 ms, with ease-in-out. Starting at 0.95 scale and transparent — never from nothing |
| A few times a day, and earned | A deal's result; the cash; the day's accounts | The same card, then what the player did with it: the marigolds open, the profit counts up, petals fall behind for two or three of them (§2.7, 16 and 17). The cash counts in the top bar. The accounts arrive a part at a time, 60 ms apart, the first time a day's are shown |
| Each time the stall opens | The awning; customers who have just come | The awning sways once as if in a breeze, 3 dp, dying away in 1.2 s. Each customer waiting arrives 70 ms after the last |
| Rare | First launch, the tier-up, an empty state | The same 250 ms card. The tier-up has petals. Nothing glows |
| **Once a day — the one motion moment** | **The reveal** (screen 6a) | See below |

**The one motion moment: the gunny bag emptying.**
- **What happens:** each item drops out of the bag onto the counter — 280 ms, ease-out, falling at most 24 dp and fading in from 0.95 scale — with a 120 ms pause before the next. A tap shows the next item at once; back shows them all at once (PRD F5 AC10).
- **The pace, in full** (*Phase 18*): the full bag for 0.4 s; an item every 0.4 s; 0.8 s to look at the last one, then Sort opens by itself. The bag is full, then half empty with half the lot or less inside, then empty. Each item shows only once it's saved. While the bag or the item that just fell is still being drawn, as after a restart, the clock waits, 2 s at the most; a launch card over it stops the clock too. A tap never waits.
- **Why it's this moment:** it's the day's peak, "the thrill of a lot that turns out better than it looked" (PRD §1 core feeling; the peak–end rule, IDEA §3.2). It's the one place we slow down on purpose.
- **Everything else answers the player** (the table above, *Phase 30e*). What's in a bag is luck, so the reveal itself has no petals, no glow on a rare item and no rating: skill is celebrated, luck isn't (PRD F23, CR2).
- **Deepu** has his own motion (*the owner, 2027-01-02, Phase 30d: "that attractive genie gives live reactions on our play"*). When he has something new to say he bobs 3 dp and his smoke sways, for 2.4 s, and the last half second settles him; cheering, he hops 6 dp. Then he's still, and the screen draws nothing more for him (DV-5). He never covers a control, and nothing waits for him. With "Remove animations" on he only crossfades.

**Rules for every animation:**
- Animate only position, scale, rotation and opacity (*rotation since Phase 30e: the tag's swing, the face's shake, a petal's fall*).
- Springs never bounce, but for a marigold as it opens (§2.7, 16).
- **Nothing waits for an effect, and no effect covers a control or a word.** The words are there from the first frame, in their final form, so a screen read at any moment is right.
- **Every effect ends by itself within 3 s,** and the screen then draws no more frames (DV-5).
- **Animation runs in libGDX's render loop.** The game never waits on a file or a network call to draw a frame (TRD §4.10).
- **When Android's "Remove animations" is on** (animator duration scale 0): fades stay, but shortened to 100 ms; all movement and scaling go, the pressed button's 0.97 and its face's step down too (its colour still changes). *Since Phase 23a* `Motion` says so for everything that moves: cards, banners, buttons, faces, items and screens. The reveal's items simply appear, each in its place with the 100 ms fade, at the same pace (*Phase 18*).
- **A card after a card** (a deal, then "Welcome back"): the first fades out as the next fades in over it, and the scrim stays, so the screen behind never flashes up between them (*Phase 23a*).
- **3D:** none. The subject is a flat stall.
- **Video** (the store, reels, later): only **screen recordings of the release build** (`adb shell screenrecord`) with realistic data. Titles and captions are made in code. Captions for any speech come from Whisper, run on this PC. Nothing plays sound until tapped.

---

## 5. The five states, on every screen

Every screen designs all five states, and every phase screenshots them. Per-screen detail is in [APP-FLOW.md §1.8](APP-FLOW.md#18--the-table--one-row-per-screen). The rules:

| State | Rule in this game |
|---|---|
| **Loading** | Almost nothing loads: the save is local and loads in ≤ 100 ms (TRD §0.4). Android's splash covers the launch. A **skeleton shaped like the rows** appears only where loading is real: the shop's products later, or a launch slower than 300 ms |
| **Error** | Says what happened and what to do, beside what failed, with a retry where one exists. **Nothing the player did is lost.** Example: "Couldn't save. Phone storage is full. Free up some space and the game will save again." as a lasting error banner, while play goes on |
| **Empty** | **Two different states** wherever a list can be empty: *never had any* (what goes here, and how to get it) vs *filtered to nothing* ("Nothing matches this filter", "Clear filter") |
| **Offline** | v1 is offline by design, so this state doesn't exist in v1. Later, ad offers say "No ad right now" and the shop says "Can't reach Google Play" — and the game around them keeps working |
| **Success** | Every action shows its result; silence reads as failure. A deal shows the deal result card; put-on-display moves the item into its slot; Share opens the share sheet; Start over shows the voice picker. **Autosaves stay silent** — the result on screen is the confirmation |

---

## 6. Accessibility

- **Tap targets:** at least 48 × 48 dp, and at least 8 dp apart.
- **Text scales with Android's font setting without clipping** (§2.2). Every v1 screen is screenshotted at **XL text on a 320 dp-wide screen** (EDGE-CASES has the commands). Clipping is a bug.
- **The offer history, when space runs short:** once the haggle's middle can't hold every round (XL text on a 316 dp phone, or a long haggle), it keeps the last two rounds under an "Earlier offers" text button, its words in line with the rows. A round is one of your offers and the answer to it; the opening price is a round of its own, and a call-back or a last price stays in the round it answers. A tap shows every round for the rest of that haggle. The next customer's history starts whole, and the middle starts back at the top, with their face. If even that doesn't fit, the middle scrolls, as it always may (EDGE-CASES DV-2; *Phase 11*).
- **A reply the panel would cover** (*Phase 26*): with the text stacked (XL on a 316 dp phone), a round's reason can push the end of what they say under the panel. The middle then starts just past who they are ("Shrewd trader, selling to you"), so the whole reply is in sight, and one swipe brings the rest back. A new customer always starts at the top, a first-time hint is read first, and a middle the player has scrolled further down stays where they put it.
- **A short screen gets a tighter layout** (*Phase 23a*; EDGE-CASES DV-2). It's chosen from the screen's height and the text size alone (`ScreenFit`: under 500 dp plus 220 dp × the text size, between the phone's own bars), so nothing jumps in the middle of a haggle: at M text on 360 × 640 dp, at XL on 316 × 703 dp or 360 × 800 dp, never on 411 × 914 dp. **It says everything the ordinary one says,** in the same type, with every target still 48 dp:
  - **The haggle:** the face and the item's drawing at 56 dp; "Your offer" beside its price, not over it, and while Deepu is in the panel it goes, except at XL: his words need its room, and the Offer button names the same price (*Phase 30d*); 8 dp beside a button's label and between the panel's rows; 16 dp between the middle's groups. At XL on a narrow phone, where the tag moves under the item's name, who the customer is takes a line of its own over the face, what they say comes straight after, before the goods, and Inspect sits at the end of the tag's row.
  - **The auction:** the lot, its price, who leads and the time come first, then what a rival says, and the rivals after them, their faces at 56 dp.
  - **The stall:** today's special and the customers come before the counter, which at XL is taller than the room left under it. The godown's button is on the day's line, so it's in view however many wait.
- **Contrast** is measured by `palette.py`: 4.5:1 for text, 3:1 for large text and controls. Nothing is judged by eye.
- **Colour is never the only signal:** mood is a face plus a word, money comes with "profit" or "loss", patience is marks plus "3 left".
- **Reduce motion:** with "Remove animations" on, the fades stay and the movement goes (§4).
- **Screen readers:** libGDX draws its own screens, so TalkBack can't read them — a known limit (PRD §5). Two mitigations:
  - When TalkBack is on, the game makes **one spoken announcement** that it can't be read by a screen reader yet (EDGE-CASES DV-9): "This game can’t be read by a screen reader yet." It's the game view's own description, so a reader turned on mid-game says it too (*Phase 23*).
  - Every icon button still gets a text label in code, ready for future support.
- **Forms:** none in v1. Later, the age screen uses a number picker, not the keyboard.
- **Captions:** every video with speech has them (§4).

---

## 7. The words on screen

**Rules:**
- **Buttons start with a verb that names the action:** "Offer ₹340", "Accept ₹400", "Walk away", "Inspect", "Scrap 3 items", "Keep all", "Start Day 5", "Close for the day", "Upgrade to a shop", "Share deal", "Send report", "Delete my game". Never "OK", "Submit" or "Learn more" on their own.
- **Errors say what to do next.** No "Oops", no "Something went wrong", no exclamation marks.
- **No "Successfully".** Autosaves say nothing at all. No "Please" in routine steps. Sentence case.
- **Empty states** say what goes here, and offer one action.
- **Confirmations name the action and the thing:**
  - "Scrap 3 items for ₹120?" → **Scrap items** · Cancel
  - "Start over? This deletes your game, its backups and your settings on this phone." → **Start over** · Cancel; then "This can’t be undone. Your cash, your items and every record go for good." → **Delete my game** · Cancel (*Phase 25: it was one card, but PRD F17 asks twice*). On the second card **Cancel is the marigold button**, and **Delete my game rests, greyed, for its first second**, so a double tap on Start over deletes nothing: at XL text on a narrow phone the buttons stack, and Delete my game stands where Start over did
  - "Leave the auction? You won't win the lot, and nothing is paid." → **Leave auction** · Stay
  - **Where an action can be undone, there's no question** (e.g. taking an item off display).
- **Punctuation:**
  - curly quotes (“ ” ‘ ’) and a real ellipsis (…)
  - an en dash only in ranges (9–5)
  - **no em dashes**
  - negative money with a true minus sign (−₹50) **and** the word "loss"
- **A name inside a line of speech takes single quotes** when a sentence runs on after it, since speech has the double ones: “You again! ‘Coffee filter’ was a fake!” (*Phase 20a*). It's the one way a name may sit inside a sentence.
- **Dialogue is the exception, partly.** What characters say may exclaim ("Okay okay, vaanga!") — that's their voice. It still never uses a word from PRD §9's Never lists.
- **How the characters talk** (*Phase 26*; IDEA §5.2):
  - **One thought and the price.** At most 60 characters with the longest price in it; one short sentence beats two. Long words wrap early, so a line under 60 can still be too long: `SpeechFitsTest` has the last word.
  - **Each personality has one way of talking.** The tough bargainer is clipped and counts every rupee. The emotional seller talks about memories and home. The rushed buyer is always leaving. The collector respects the piece. The con artist flatters and jokes. Never a region, religion, caste or community (F3 AC4), and nothing that gives a fake away: only Inspect does (F4).
  - **A customer who both buys and sells** says lines that work both ways: "Don't test me, boss.", not "You ask too much."
  - **The player is "boss", and nobody knows who's playing** (DR24). Hinglish verbs agree with whoever they're about, so a line about the player uses an order or a noun: "Ruko!", "Aapka offer hila hi nahi", never "aap hile nahi".
  - **Where no face shows whose words they are** (*Phase 27*), the name comes first, outside the quotes: Selvi: “₹850! Who’s next?” The rivals and Periyappa are drawn so. A long press reports the line without the name.
  - **The rivals and Periyappa** (*Phase 27*): Murugan is slow and careful; Selvi is quick and cheerful; Periyappa is kind and brief, and never makes the player feel small. A rival never says what a lot is worth, what they have or what they'll do next (F5, DR19).
  - **Tanglish is how people talk, not written Tamil in English letters** (*rewritten on 2027-01-01: the owner read the first version and said "that's not tanglish itself"*). The grammar is Tamil; the words people say in English stay English: price, last price, rate, deal, offer, patience, mood, piece, item, profit, loss, sale, fair, worth, time, late, bargain, cheap, safe, trust. So "{price}. Idhu dhan last price, boss.", never "Idhu dhaan kadaisi vilai". A bookish word is a bug: vilai, porul, nyaayam, adhigam, avamaanam, nidhaanam, arumai. A line that's all English is one too.
    - It uses the respectful "neenga" and "-nga", and these spellings: dhan, romba, kammi, jaasthi, konjam, innum, okay, illa, iruku, enaku, ungaluku, avaruku, avangaluku, pannunga, panren, sollunga, vaanga, mudinjiduchu, naalaiku, innaiku. An English word takes its Tamil ending after a hyphen: "offer-a", "price-ku", "fast-a".
  - **Hinglish follows the same rule** (*rewritten on 2027-01-01*): Hindi grammar, with the English words people say in a shop: price, last price, rate, deal, piece, profit, loss, value, trust, done. So "{price}. Yeh last price hai, boss.", never "Yeh mera aakhri daam hai". A bookish word is a bug: keemat, munafa, imaandaar sauda, rasoi, daraaz, waqt. It uses "aap" with "karo" and "bolo", and these spellings: hai, hoon, nahi, mein, achha, kam, zyada, bahut, jaldi, badhiya, rupaya.
- **The game's own words are fixed** in PRD §9 (Vocabulary). Use those exact words.
- **A line never builds an item's name into a sentence** (*Phase 12a*). English would need "a" or "an" before it, and the names are content's, not the line's. The name stands on its own line, or leads with a colon: "Brass lamp: you paid ₹540." 

**Swept on 2026-11-24** (PRD, APP-FLOW, TRD and the website now use the right column):

| Was | Now |
|---|---|
| "Annoyed — you barely moved" | "Annoyed. You barely moved." |
| "Couldn't save — phone storage full" | "Couldn't save. Phone storage is full." |
| "This save is from a newer version — update the game" | "This save is from a newer version. Update the game to keep playing." |
| "Couldn't read your save — starting fresh. Sorry." | "Couldn't read your save or its backups, so a new game has started." |
| "Welcome back — here's a cheap starter lot" | "Welcome back. Here's a cheap starter lot." |
| "Welcome back — your progress from <date> is here" | "Welcome back. Your progress from <date> is here." |
| "Day N done — Start Day N+1" | "Day N done", with the button **Start Day N+1** |
| "Game money — no real money" (the deal card's line) | **"Game money. No real money."** |

---

## 8. Where every asset comes from

**Rules:**
- Nothing comes from an image search.
- No other brand's logo, name or icon appears in the game, its store icon, its screenshots or **its store keywords**. The positioning line that names Bid Wars and Bid Master (PRD §1) is internal: **it never appears in the listing.**
- "Free" often means personal use only, so the licence is always checked.
- **AI-generated art, music or voices:** none are planned. If that ever changes, the generator's terms must allow commercial use first. **Never a cloned voice of a real person.**

| Asset | Source | Licence | Credit |
|---|---|---|---|
| Rubik (the game's face, *Phase 30k*) | Google Fonts' Rubik 1.100 by Hubert & Fischer, 400 and 700, cut down to the game's characters, with a ₹ of our own drawn in (`docs/design/rupee.py`) | SIL OFL 1.1, no reserved font name | The OFL text in Credits & licences |
| Rozha One (the painted sign) | Google Fonts (Indian Type Foundry) | SIL OFL 1.1 | The OFL text in Credits & licences |
| Material Symbols (icons) | Google Fonts' own API, as a subset of only the glyphs the game uses, pinned in `content/fonts/` (Phase 6) | Apache-2.0 | The Apache notice in Credits & licences |
| Faces, items, the stall scene, the app icon | **Made by the owner, as shapes in code** (IDEA D2). The face kit (Phase 11; the rivals' faces too, Phase 17) and the item kit (Phase 15: 14 silhouettes, `core.art.ItemKit`), and the gunny bag, full, half and empty (Phase 18: `core.art.SackArt`, in `scene-wood`, `scene-counter` and `scene-paper`) | Owner's own | — |
| Deepu, the genie (*Phase 30d*) | Shapes in code: `core.art.GenieArt`, with the colours from `palette.json`. An original design. A genie of a lamp is an old folk tale's; no film's, game's or brand's genie was copied, and he wears no mark of a religion or community (CR4) | Owner's own | — |
| The deal card's picture (*Phase 21*) | Drawn by the game when the player shares, from the item kit, the awning, the price tag and the icons above (`core.share.DealCardPicture`) | Owner's own; the fonts and icons as above | — |
| Sound effects | Nine files from Kenney's "RPG Audio", from [OpenGameArt](https://opengameart.org/content/50-rpg-sound-effects), pinned in `content/sounds/` with the pack's own licence (Phase 23; *the owner, 2026-12-25*) | CC0 | Not needed for CC0; listed in Credits & licences anyway |
| Music | None in v1. If added: CC0 only (RESEARCH L-11) | CC0 | Listed |
| Voices | None | — | — |
| The store's text and pictures (*Phase 30a*) | `docs/store/`: the title, the two descriptions and the release notes as the owner pastes them, and `pictures/`. The phone screenshots are the **release build's** own screens, captured with `adb` and cropped to 1080 × 1920 with nothing else changed. The feature graphic (1024 × 500) is shapes in code, in the icon's style: `docs/design/store_assets.py` writes them all. `StoreListingTest` holds the text to Play's lengths and PRD CR7's words, and the pictures to Play's sizes | Owner's own; the fonts are SIL OFL 1.1 | — |
| The app icon (*Phase 30*): a paper price tag with a dark ₹, under the stall's striped awning, on `surface`. No marigold: that's for actions (§2.3). The launch screen's background is `surface` too | Shapes in code: `docs/design/app_icon.py` draws it once, from `palette.json`, and writes the adaptive icon, its one-colour layer for themed icons, the PNGs for Android 7 and the 512 px store icon (`docs/design/app-icon-512.png`). Change the drawing there, never the files | Owner's own; the ₹ is Roboto's, SIL OFL 1.1 | — |
| Website share image (`og.png`) | Rendered from `site/og-card.html`, made by the owner | Owner's own | — |
| Website fonts | The phone's own UI font (no external loads, to keep the page's "loads nothing from other sites" promise) | — | — |
| Website favicon | A brass coin (`scene-brass`) drawn as an inline SVG in `site/bazaar-boss/index.html`. Fixed in the source on 2026-11-26 (it was marigold, against §2.3 rule 1), and live since 2027-01-01 (KNOWN ISSUES K4) | Owner's own | — |

---

## 9. Applied to existing work (2026-11-24)

| Where | What changed |
|---|---|
| **Waitlist page** (`site/bazaar-boss/index.html`) | Moved to the dusk palette: no cream background. Replaced: the striped cards, letterspaced caps labels, pills, the pulsing glow, the drawn phone, bold-everywhere, centred sections, seven radii and the em dashes. The haggle demo is labelled as a sketch |
| **Share image** (`site/og-card.html` → `og.png`) | Re-rendered in the dusk palette |
| **Waitlist form text** (`site/README.md`) | Em dashes and the exclamation mark removed from the form's title, description and confirmation |
| **The design preview** | Kept as the sketch it is. Its outlined buttons became **tonal buttons** here (§2.4: borders only for dividers, inputs and the selected state) |
| **The empty project** | Its placeholder background (`#23305e`) becomes `surface` in M0, when the placeholder is replaced |

---

## 10. ⭐ The visual checklist

**Every build phase, and the final quality check:**
1. Screenshot each screen, including its empty and error states and its XL-text version.
2. Answer these yes/no questions. **Every answer must be yes.**

1. Is every gap and padding one of 4, 8, 12, 16, 24, 32 or 48 dp?
2. Is every text size one of §2.2's: 12.5, 14, 18, 22, 26, 29 or 34 in Rubik (times the text-size step), or the shop's sign?
3. Is there **at most one gold control**, and is it the primary action? (*The flowers of component 16 are drawings, not controls: Phase 30e.*)
4. Is all text left-aligned, except labels inside buttons?
5. Is mood shown as a face **plus a word**, and does every profit or loss figure carry its word?
6. Do prices use ₹, Indian grouping and figures that keep their place?
7. Is Rozha One used **only** for the game's name and the chapters' titles?
8. Is nothing drawn under the status bar, a display cutout or the navigation bar?
9. Is every tap target at least 48 dp, and 8 dp from the next?
10. Are all corners 4, 8 or 24, with nested corners concentric?
11. Do **only** the panel, modal cards and the price tag cast a shadow, with borders only on dividers, inputs and the selected item, a lip only on what a tap presses, and no gradient but the light behind the scene?
12. At XL text on a 320 dp-wide screen, is nothing clipped or overlapping?
13. Is the visible text free of em dashes, "Oops", "Please", "Successfully", and exclamation marks outside dialogue?
14. Is the screen free of every pattern in §1?
15. **With the name covered, is it still this game?** On game screens, is the awning, the counter or a price tag visible?
16. **Is the text free of blur, notched edges and bleeding** in a 4× zoom (CLAUDE.md's zoom test) of the smallest and the largest text on the screen? *Added 2026-11-26 on the owner's word, after Phase 3 and its code review (TD-36, TD-37).*
