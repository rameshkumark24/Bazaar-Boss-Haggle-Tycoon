# Bazaar Boss: Haggle Tycoon — Product Requirements

> **The source of truth since 2026-11-24.** Read this file before touching code.
> - [IDEA.md](IDEA.md), [RESEARCH.md](RESEARCH.md) and [COMPETITORS.md](COMPETITORS.md) are the background it was built from. Where they disagree with this file, this file wins.
> - To change the product, change this file first and add a line to the [change log](#change-log). Then change the code.
> - How the game is built (engine, file formats, code) belongs in the TRD, not here.
>
> **Where things stand (2026-12-30):**
> - The game is being built, phase by phase. [BUILD-PLAN.md](BUILD-PLAN.md) → CURRENT STATE says what's done and what's next.
> - The waitlist test was skipped by the owner; its page and form stay live as the launch waitlist (§12.1).
> - G1 was played on 2026-12-14 and didn't pass. The owner chose one rework of the haggle, then the rest of v1. G2 and G3 are the next measures (§12.3).
>
> **Labels:**
> - Unmarked means decided — the plan of record.
> - **[A]** means an assumption: it stands until a test or the owner changes it. Every tuning number carries one.
> - **[Qn]** means open; see §10.
>
> **Names and IDs:**
> - "The owner" is the solo developer who makes the decisions.
> - F, DR and CR numbers belong to this file.
> - H-numbers (H1-1 … H5-13) point to IDEA.md → Hardening decisions. L-numbers point to RESEARCH.md.

---

## 1. What this is

Bazaar Boss: Haggle Tycoon is a free, single-player, offline Android game set in an Indian bazaar. You buy stock at kabadi auctions and from walk-in sellers, spot the fakes, and sell by haggling one-on-one with customers who hide their walk-away price but show their mood, growing a footpath stall into a shop. It's for Indian phone gamers aged 18 and over who love a good bargain, with characters who talk the way bazaars talk — in English, Tanglish or Hinglish — on Google Play in India first. **"It's a free haggling game that never makes you watch an ad to keep playing. You win by bargaining, not by paying or waiting."**

> **Positioning:** for Indian phone gamers who love a good bargain but are tired of auction games that stop every few minutes for an ad, Bazaar Boss is the bazaar haggling game that never makes you watch an ad to keep playing, unlike Bid Wars and Bid Master.

**Core feeling:** the thrill of a lot that turns out better than it looked, and the satisfaction of a hard bargain won.

---

## 2. The user

**Who they are**
- Indian Android phone gamers, 18 and over (the declared audience).
- They already play casual auction, pawn-shop or tycoon games in short sessions.
- They're at home in code-mixed Tamil–English or Hindi–English.
- Many play on 2–3 GB RAM phones with little free storage.
- [A] The genre is proven worldwide, with tens of millions of installs. Demand in India specifically is not proven (COMPETITORS §2, §8).

**The moment of need**
- A spare few minutes — a commute, a queue, a tea break — when they want a small win that feels earned.
- In the games they play now, that moment gets interrupted:
  - an ad after every bid
  - a robber who takes your cash unless you watch one
  - a repair that fails unless you pay gold

**What they do today instead**
- **Play Bid Wars 1 or 2, or Bid Master** (10M+ downloads each) and sit through forced ads and pay-or-watch gates. A sample of 99 people's 3-star reviews across four genre games names:

  | Complaint | People |
  |---|---|
  | Ads | 36 |
  | Repetitive play | 27 |
  | Bugs and lost progress | 26 |
  | Pay-or-watch gates | 15 |
  | Odds that feel rigged | 13 |

- **Pay ₹249–₹499 up front for Dealer's Life.** It has no ads and deep haggling, but it's English-only and nothing about it is Indian.
- **Watch TV auction and pawn shows, or play IPL auction games.** In India, the auction thrill lives in cricket.
- **Fill the same five minutes with something else** — Ludo King, or scrolling.
- **Bargain for real**, in real markets.

**What would make them try it** [A — unverified until G2 and G3]
- They won't quit their current game. The aim is to be the second game they keep.
- That means:
  - a small download
  - offline play
  - no account
  - a first haggle within 30 seconds
  - no ad toll

---

## 3. The core loop

**The repeated action is the haggle:** name a price, read the face, adjust, then close or walk away.

One in-game **day** is the session. It takes about 3–5 minutes [A]:

1. **Morning — get stock.**
   - Go to today's kabadi auction: a 10-second peek, then bid against 2 rivals, then watch the gunny bag empty item by item. On the Sort list that follows, keep or scrap each item.
   - Or skip the auction and deal with walk-in sellers.
2. **Look closer.** Inspect anything doubtful. Clues (weight, marks, wear) show its condition and give fakes away.
3. **Serve 5–8 customers** [A], one at a time; you choose whom to serve next. Each one is a haggle:
   1. They bring an item to sell, or want one from your display.
   2. They name a price. You see their face, their mood word and their patience.
   3. You answer: slide to a price, tap a quick button (−10% or −25% when buying, +10% or +25% when selling) or "Last price?", or walk away.
   4. They counter. Their mood and patience move, and one line says why.
   5. Repeat until there's a deal or someone walks away.
   6. After a deal you see your profit, any reputation change and the verdict ("He'd have gone to ₹380"). Share the deal if it's a good one.
4. **Evening — kanakku.** The best deal comes first, then the day's profit, your reputation and tomorrow's teaser. Upgrade if the goal is reached.
5. **Profit → next goal → next day.** The v1 arc is stall → shop in 30–45 minutes of play [A]; the showroom shows as the next goal.

```
customer arrives → offer ⇄ counter (mood, patience move) → deal or walk → verdict line → next customer
      ↑                                                                                   │
stock: auction (peek → bid → reveal) · walk-in sellers  ←──────  profit → next goal → upgrade
```

**What stops the loop from being solved:** each personality punishes a different habit (F3). The simulator's bots must show that no single habit wins (§7.2).

**Why players come back** (v1):
- the next-goal bar, which starts at 20%
- tomorrow's teaser
- Today's special
- 2–3 regulars who remember you
- the found counter
- the deal card
- a fresh start for anyone returning

None of these punishes absence.

---

## 4. Features — v1

**What v1 is:** IDEA §8, "The first version", as written. The Business verdict kept that scope and sized it at 17 build slices — about 16 weeks to the first public player at ~5 hours a week [A].

**Its goal:** one real player completes buy → haggle → profit → grow, and the owner learns whether people want more haggles.

**Where it goes:** to the 14-tester closed test, then — if G2 passes — to production in India.

**What it lacks:** v1 has no ads, no purchases and no internet access.

Each feature lists four things:
- **Does** — what it does.
- **Acceptance** — criteria you can check by hand on a phone.
- **When it fails** — what the player sees.
- **Does not** — what it explicitly doesn't do.

### F1 · First launch and the voice picker
**Does:**
- The first screen offers three voices — English, Tanglish, Hinglish — each with a sample line.
- One tap and **the first haggle opens at once**: a walk-in seller is already at the stall, with an item to sell. The stall itself is introduced right after that first deal (APP-FLOW.md §2.1).
- The first customer of a new game is always a patient walk-in seller with a genuine item, who won't walk away before round 3 [A].
- If two walk-in sellers leave without a deal, the stall opens anyway, with one hint. The first seller's price always fits within the starting cash. *As built (Phase 22):* the second seller comes the moment the first one's Lesson is dismissed: a walk-in seller too, with a different item, also genuine.
- Hints are one line each. There's no tutorial to sit through. *Phase 12a* built the haggle's first hints (F2). *Phase 22* added the stall's, the first morning's auction's, and Inspect's, which waits until there's been a deal: the first haggle teaches haggling, not fakes.
- The first hint also says **"All ₹ here is game money."** [A] *Why:* in India, a new player may otherwise read prices as real money (CR1; APP-FLOW.md §4).
- **Deepu, a genie, is the guide** (F22; *the owner, 2027-01-02, Phase 30d*). He says hello on the voice picker and speaks every hint. Three hints are new: making an offer, "Last price?", and what to do once the day is done. It's still not a tutorial to sit through: one line at a time, where it's needed, and every button works while it shows.

**Acceptance**
1. Given a fresh install, when I open the game, then the first screen is the voice picker: three voices, each with a sample line, and a mute control. Nothing asks for a name, sign-in, email, age or permission, and no ad appears.
2. Given I tap a voice, then the first haggle opens at once — a walk-in seller at my stall with an item — with a one-line hint. After that first deal, the stall appears for the first time.
3. Given a fresh install and a stopwatch started at the icon tap, when I play normally, then I make my first offer within 30 seconds.
4. Given my first 60 seconds of play, then I have closed a first deal and seen its verdict line, and no ad, sign-in or permission prompt has appeared.
5. Given I chose a voice, when I relaunch, then the voice picker doesn't appear again; it returns only after Start over. I change voice in Settings.

**When it fails:** a line missing in the chosen voice shows the English line — never a blank or a code. Release builds can't contain a missing line (F13), so this is a last resort.

**Does not:**
- ask anything about the player
- play an intro video
- lock the player in a tutorial
- show the age screen, which arrives with ads at the first ad tap

### F2 · The haggle
**Does:**
- One negotiation with one customer over one item, in both directions: customers who buy from you, and walk-in sellers who sell to you.
- The quick buttons make an offer in **one tap** [A], always in the player's favour: when buying, −10% and −25% below the seller's price; when selling, +10% and +25% above the customer's. No offer can be worse for the player than the other side's current price; that's what Accept is for. The slider sets any other price, followed by Offer. "Last price?" asks for a firm price. Or the player walks away.
- **Your offers only move toward the deal.** When buying, an offer below your own last one isn't allowed, so the slider starts at your last offer, and a quick button that would go below it is greyed out (decided by the owner 2026-12-01, Phase 6). When selling, the mirror: your price only comes down, so the slider starts at your last price, and a quick button that would ask more is greyed out (decided 2026-12-02). *Why:* without it, after two rounds "−10%" offered less than you already had, and annoyed the seller: a one-tap trap.
- **The offer the game suggests is never a loss against the market** (*Phase 30b; the owner's yes, 2027-01-02; BUILD-PLAN K54*). Before your first offer the slider starts, when buying, at the lower of two prices: 25% under the seller's, and the market price. When selling, at the higher of two: 25% over the customer's, and the market price. One exception: with patience for one offer left, it starts next to the customer's own price, so Offer straight away never loses them (*Phase 12a*). For an item a collector loves it starts no lower than the lowest price that doesn't cost reputation, which is never above the market price (DR22; *the owner, 2027-01-02; Phase 30j*).
- The customer:
  - hides a walk-away price
  - shows their mood as a face plus a word
  - loses patience each round
- Every round says what changed and why.
- After a deal, a verdict line gives the exact price they'd have gone to.
- **What it's worth** (*Phase 12a, after G1*): the haggle shows the item's condition, in words, and its **market price**, what it's worth in that condition. Buying below the market price, or selling above it, is a profit. **While you sell, it also shows what you paid** ("You paid ₹420", ₹0 for a gift; *Phase 30b*): only you see it, and no customer ever learns it (F3, §7.8). Until Inspect arrives (F4, Phase 15), the condition shows without one. *Why:* at G1 (2026-12-14), five players found the haggle random, too easy and unclear on first play (§12.3); the same brass lamp was worth ₹490 one time and ₹700 the next, and nothing on screen said so.
- **Who's here, and who's next** (*Phase 12a*): each customer arrives with a line saying who they are and which way the deal goes ("Shrewd trader, selling to you"; "Antique collector, buying from you"), and each result says who comes next ("Next: Busy shopper, buying"). The item's name stands on its own line, above its condition and market price (DESIGN §7). *Why:* G1's players didn't know who was buying and who was selling; the next customer is drawn as the haggle ends, so the result can name them.
- **First-time hints** (F1, *Phase 12a*): a few one-line hints on the first customers, each shown until it's dismissed and never again. The first ends "All ₹ here is game money." During a haggle a hint has its own "Got it"; on a deal result it's a line on the card, and Continue dismisses it with the card, so the card keeps one action (*Phase 12a, item 4*).
- **Bohni:** the stall's first sale of the day is its bohni, and it comes a little cheaper, "for luck". Until that sale happens, a buyer arrives asking a little off for luck: their walk-away price is that much lower, fixed when they arrive (DR6). After the first sale, no more that day. A few lines say so (Q8, decided 2026-12-01; whose sale it is, decided by the owner 2026-12-06). How much cheaper is a tuning number [A].

**Acceptance**
1. Given a haggle, when I make an offer, then the customer counters, accepts or walks away, and one line explains their mood ("Annoyed. You barely moved.").
2. Given any round, then I see:
   - the face, the mood word and patience
   - the item, its condition and its market price (*Phase 12a*), what I paid when I'm selling it (*Phase 30b*), and the price on the table
   - the offers so far, each with its reason. When the screen can't hold them all (XL text on a small phone, or a long haggle), the last two rounds show and the rest are one tap away, under "Earlier offers" (EDGE-CASES DV-2; *Phase 11*)

   I never see the walk-away price, and mood is never shown by colour alone.
3. Given I'm buying, when I move the slider, then it can't go above my cash.
4. Given patience runs out, when my offer still misses their walk-away price, then they walk away. When my offer already meets it, they accept.
5. Given a deal, then the result shows:
   - my profit or cost
   - any reputation change, with its reason
   - the verdict line — "He'd have gone to ₹380" when selling, "She'd have taken ₹220" when buying
   - how the price compares with the market price: "₹140 below market" when buying, "₹90 above market" when selling (*Phase 12a*)
   - who comes next (*Phase 12a*)
6. Given I tap "Last price?", then the customer names a firm price I can accept with one tap, and the button greys out for the rest of this haggle [A].
7. Given I tap Walk away, then the haggle ends. The customer may call me back once with a better price ("Okay okay, vaanga!" / "Okay okay, aao!"). If they don't, they're gone for the day.
8. Given a haggle ends in a walk-away (mine or theirs), then a "Lesson: …" line says what went wrong, without the walk-away price [A]. *Phase 12a:* when their patience runs out on my first offer or an insult, it says to start nearer their price; when it runs out while I creep or keep moving, it says bigger moves close a deal sooner.
9. Given each of the five personalities in the haggle lab, then each reacts visibly to the habit it punishes (F3).
10. Given I tap a quick button (−10% or −25% when buying, +10% or +25% when selling), then that offer is made at once, with no second tap [A]. It's better for me than the price on the table by at least one bazaar step; a button that can't manage that is greyed out.
11. Given a customer arrives, then one line says who they are and what they want (*Phase 12a*).
12. Given I play carelessly — tiny moves, or insults — then customers can walk away: only taking their own price is sure to close a deal (DR11a; *Phase 12a*).
13. Given my first customers, then each first-time hint shows once, until I dismiss it, and never again (F1; *Phase 12a*).
14. Given I haven't made an offer yet, then the price the slider starts at doesn't lose against the market price, buying or selling, but for the two exceptions above (*Phase 30b*).

**When it fails:** if a call comes in, or Android kills the game mid-haggle, reopening shows the same customer, item, offers, mood and patience. A deal is never lost and never applied twice.

**Does not:**
- reveal the walk-away price before a deal is done
- make the market price the walk-away price: each customer's differs from it (DR6)
- move a customer's walk-away price in reaction to your offers
- let anyone close a deal past their walk-away price
- use a real-time clock — patience counts rounds, not seconds [A]
- let the player type a price

### F3 · Customers: personalities, types and regulars
**Does:**
- 8 customer types are built on 5 personalities, and each personality punishes a different bad habit:

  | Personality | Punishes |
  |---|---|
  | Tough bargainer | creeping up in small steps |
  | Emotional seller | insulting lowballs |
  | Rushed buyer | slow haggles: he opens near his limit and takes one counter-offer, so pushing him far loses him (*Phase 12a*) |
  | Collector | lowballing them on things they love — costs reputation |
  | Con artist | skipping inspection — you buy a fake |

- **The collector buys and sells,** and loves certain categories of items (decided by the owner 2026-12-06). Buying from a collector, an insulting lowball on an item they love costs reputation (DR22), shown on the deal result or the Lesson. Selling to a collector, they pay more for what they love.
- **The con artist** sells only fakes, each with a giveaway clue (decided by the owner 2026-12-06; built in Phase 15). He opens high and comes down fast, but never below about a genuine one's worth, so a quick deal that looks like a bargain still buys a fake: only an Inspect saves you. *Until Phase 15 his items were genuine, and the same haggle punished accepting without knowing the worth.*
- 2–3 regulars come back and remember your last deal. *Phase 20a, as built:* three, a trader, a shopper and a collector, each coming every second in-game day [A]. A regular is one of the day's customers, not one more, and a special visitor is never a regular (*doc check 9*). Once you've dealt with them, they have their own name ("Regular trader"), keep one face for the whole game, and open with your last deal: what they bought, what they sold you, or the fake you sold them. They say what they got or gave, never what you paid (§7.2). Everyone else gets a new face each visit, and two games never deal the same faces in the same order.
- Women and men appear as both traders and customers.
- **Each personality talks its own way** (*Phase 26*): its own opening, counters by mood, firm price, call-back, Lesson and verdict, and its last words on the deal result or the Lesson ("Take care of it, boss."). The lines that say how the player's own offer landed are the same for everyone. A regular's first line, about the last deal, is in their personality's words too (*Phase 27*).

**Acceptance**
1. Given the haggle simulator runs its seven bots (lowballer, creeper, splitter, impatient, honest, and since Phase 9 walker and last-price-first: EDGE-CASES HE-3) over many days, then no bot earns the most against all five personalities: every habit loses somewhere.
2. Given a regular I've dealt with before, when they come back, then their opening line refers to our last deal ("You again! That 'brass' lamp was painted tin!").
3. Given one in-game week of play, then I've met all five personalities, and women as well as men [A].
4. Given every customer's look and lines, then nothing ties a personality to a region, religion, caste or community. The validator checks words; a human read checks the rest.

**When it fails:** a line that reads wrong or offends → long-press it → Report this line (F19).

**Does not:**
- use real people or celebrities
- let any customer know what you paid (§7.2)
- have more than 2–3 regulars in v1
- punish the player for being away

### F4 · Items, inspection and fakes
**Does:**
- 40 items in about 6 categories [A — category count].
- Each item has:
  - a category
  - a base value
  - a condition
  - a rarity
  - a fake chance
  - 2–3 clues (weight, marks, wear)
- Inspect shows the clues and the condition, so the player can judge value and spot fakes.
- A "Found X of 40" counter tracks the items seen.

**Acceptance**
1. Given any item I hold or am offered, when I inspect it, then I see its condition and its clues, in words.
2. Given an item that is a fake, then at least one of its clues gives it away to a player who inspects.
3. Given the 40 items, then each has all six properties and 2–3 clues. None is a real brand or design, coin, stamp, banknote, idol, temple artefact or film poster.
4. Given I see a kind of item for the first time, then "Found X of 40" goes up by one — once.

**When it fails:** an item described wrongly → Report this line.

**Does not:**
- tell the player "this is fake" without an inspection
- turn a fake genuine (or the reverse) after the item exists
- use a percentage chance for any appraisal or repair
- describe real antiques or real prices

**Inspecting** (Q4, *decided by the owner 2026-12-15*): each Inspect tap shows one clue. Mid-haggle, each tap costs the customer one point of patience; in your own godown it's free. Clues are certain: a wrong clue proves a fake. A fake has at least one wrong clue among its 2–3, not always the first.

**What the haggle shows of a fake** (*decided by the owner 2026-12-15*): until you find a clue that gives it away, the haggle's market price and the deal card are a genuine one's, so nothing tells you without an Inspect. Once you've found it, the haggle marks the item a fake and shows its real worth, its scrap value, and the deal card compares with that. **The condition stays shown** before an Inspect, as Phase 12a made it (*decided by the owner 2026-12-15*): Inspect is about whether it's genuine, and repeats the condition (AC1). **Finding a fake out changes what you know, not what the customer will take** (*decided while building Phase 15, 2026-12-15; written here by doc check 6; accepted by the owner 2026-12-19*): their walk-away price was fixed when they arrived (DR6), from a genuine one's worth, so the con artist won't come down to a fake's scrap value. Walking away is the answer.

*Phase 12a (2026-12-14), after G1:* the first items arrive early: the brass lamp and 4–5 plain everyday items, with no clues and no fakes. *Item 5:* a steel tiffin box (₹400), a wooden spice box (₹500), a copper water pot (₹900), a wind-up wall clock (₹1,100) and an old table radio (₹1,200), in two new categories, kitchen and home; the collector still loves only brass. Each is worth at most ₹1,200, so the first seller's price fits the starting cash (F1), whatever he brings. The seller's opening line no longer says "Pure brass": it's "Good piece, boss." in English, and the same in the other two voices. Until Inspect (Phase 15), the haggle shows each item's condition without one (F2). Phase 15 gives these items their clues, and decides whether the condition stays shown before an Inspect. *Done in Phase 15: they have their clues, and the condition stays shown (below).*

### F5 · The kabadi auction (lite) and the lot reveal
**Does:**
- One auction each in-game morning. On a calendar day whose special is a lot, that lot has its own auction beside it (F6 AC4, §7.6; *doc check 9*).
- A 10-second peek at part of the lot, then live bidding against 2 rival dealers. **"Start bidding" ends the peek as soon as the player has seen enough** (*Phase 30j*). Each rival has a budget, a risk appetite and favourite categories. The peek is a look, not an Inspect: it shows each item and its condition, and a fake looks genuine, to the player and the rivals alike (*Phase 17; written here by doc check 7*).
- **There's a lot for every purse** (*Phase 30j; the owner's "why can't I buy; options are disabled"; the numbers are for the owner's review*). If the morning's lot would open above 60% of the player's cash, a **small sack** comes instead: three everyday things, which the rivals want less. It's decided before the peek, from the cash in the game alone, and only ever in the player's favour. *Why:* measured over 400 simulated games a style, a new player who takes the prices offered couldn't make the first bid on 35% of mornings on day 2, and 74% on day 9.
- **No button is greyed out without a reason** (*Phase 30j*). While the player leads, or can't bid, the bid buttons go and a line says why: they're winning, the price is past their cash, or the godown is full.
- The winner pays. The gunny bag empties itself item by item — tap to speed it up. That's the **Reveal**.
- Then comes the **Sort** list: every item starts as Keep, and the player picks any junk to scrap. *Why two screens:* a fast tap through the show must never land on Scrap (APP-FLOW.md §4).
- After every auction, each rival's estimate of the lot is shown.
- **The rivals talk** (*Phase 27*): Murugan, slow and careful, and Selvi, quick and cheerful, each say a short line in the chosen voice when they bid, when they stop, and when the hammer falls. It's never about the lot, their money or what they'll do next, so it gives nothing away before the estimates do (DR19).

**Acceptance**
1. Given the morning, when I open the auction, then I see part of the lot for 10 seconds, then bidding opens. I may skip the auction instead [A].
2. Given live bidding, when anyone bids, then I see the new price and who bid, and the countdown starts again [A].
3. Given my cash, then I can't bid above it, and a rival never bids above its budget.
4. Given the hammer falls, then the result names the winner and the price, and shows every rival's estimate of the lot. When nobody bid, it says so ("No sale"), and the lot goes to no one (*built in Phase 17; written here by doc check 7*).
5. Given I won, then my cash goes down by the price once, and the bag empties one item at a time. Each item's price paid is its share of the lot's price, by its worth, so a later sale's profit is fair (*Phase 17; written here by doc check 7*).
6. Given the Sort list, then every item starts as Keep and shows its scrap value. When I mark items to scrap and confirm, one confirmation lists them with the total ("Scrap 3 items for ₹120?"), and they're sold at once. What's marked isn't saved: a restart finds every item on Keep (*Phase 18*). With every item marked the button says "Scrap all for ₹X": the game never calls a lot junk itself, since that would tell the player about a fake nobody has inspected (*Phase 18*).
7. Given I lost or skipped, then my cash is unchanged and walk-in sellers come instead: the day's customers, as on any day (DR40; *Phase 17*).
8. Given the game goes to the background during bidding, when I come back, then the auction is paused where it was: nobody bid while I was away.
9. Given the reveal's look and sound, then nothing resembles a slot machine — no reels, spins, flashing jackpots or coin showers.
10. Given the Reveal, when I press back, then every remaining item is revealed at once. Given the Sort list, when I press back, then everything is kept. Back never scraps anything.

**When it fails:**
- If the game dies during the reveal, the items already shown are in the godown and the rest are revealed on return.
- With too little cash to bid, the peek still plays, and the panel says the price is past the player's cash and what to do: sell at the stall, and bid again tomorrow.

**Does not:**
- let rivals see more than the peek
- change a lot after it's made
- tie a lot to any real money spent, or to anything watched
- hold more than one auction a day (a special lot's aside, F6 AC4), or have more than 2 rivals, in v1
- have rivals bluff
- run godown-clearance auctions

### F6 · The market day and the stall
**Does:**
- One in-game market day is the session: morning stock (auction or walk-in sellers) → 5–8 customers → evening kanakku [A for the numbers].
- The stall is home. It shows:
  - cash
  - reputation
  - the day number
  - display slots: 4 at the stall [A — a tuning number] (*Phase 14*)
  - the next-goal bar
  - Today's special
  - a mute button

  Everything else is one tap away.
- New stock fills empty display slots automatically; the player can rearrange [A].
- In-game time moves only when the player acts.

**Acceptance**
1. Given the stall, then it shows cash (Indian grouping, coin icon), reputation, the day number, display slots, the next-goal bar, Today's special and mute.
2. Given an item in the godown, when I put it on display, then buyers can ask for it, and I can take it back off [A — buyers ask for what's on display]. *Until the godown screen (Phase 18), this happens on the stall: tap an "Empty" slot to choose an item, tap a displayed item to take it off (the owner, 2026-12-14, Phase 14).*
3. Given more than one customer is waiting, then I choose whom to serve. Anyone not served by the end of the day leaves quietly, with no reputation change [A]. The day can end early with "Close for the day" (DR40).
4. Given a calendar day, then the stall has one Today's special — a special lot or visitor — whether or not I played yesterday. It can't be claimed twice that day. *Phase 20a, as built:* ten specials take turns by the date, a themed lot one day and a visitor the next, and everything in them is genuine. A lot is auctioned in the morning, on top of the day's own auction. A visitor can be met in the morning or while the stall trades, and settles for less than usual. Claiming is opening it: leaving afterwards still uses it up, and the lot's question says so (DR18).
5. Given I close the game mid-day and come back days later, then nothing has changed: no timers, no decay, no lost stock and no guilt message.
6. Given I come back after a gap [A — the gap's length is a tuning number, Q9], then a "Welcome back. Here's a cheap starter lot." offer appears, once. *Phase 20a, as built:* the gap is 3 calendar days [A], counted on the phone's date and checked when the game comes back on screen too, not only at launch. The lot is four common, genuine items of different kinds at about 30% of their worth [A]. The card opens by itself once; after "Not now" the lot waits on the stall, with no deadline, until it's taken.
7. Given the day's last customer has gone, then the day ends with the kanakku (F10).
8. Given new stock arrives (bought, kept from a lot, or brought by a seller) and a display slot is empty, then it goes on display automatically. I can rearrange or take anything off [A]. *Why:* an empty display means no buyers, which reads as "broken" (APP-FLOW.md §4).

**When it fails:** if the phone's date has gone back by 1–2 days, no new Today's special appears until the date passes the last one seen. A jump back of more than 2 days is treated as a clock correction, and the special resets to today (DR26).

**Does not:** streaks, daily-login rewards, penalties for missed days, energy, real-time timers, or notifications in v1.

### F7 · Growth: the next goal, stall → shop, and the tier-up
**Does:**
- One next goal is always visible, with a bar ("Shop: ₹5,900 / ₹8,000").
- **The bar counts profit earned since the last tier,** so it only ever rises. Buying stock never moves it backwards, and only haggled sales count: scrapping never fills it. *(Q6, decided 2026-11-24; scrap, 2026-11-25.)*
- The first bar starts at 20%: Periyappa's gift is a head start on the bar, on top of the starting cash.
- The v1 arc is stall → shop in 30–45 minutes of play [A], with the showroom shown as the next goal.
- When the bar is full, the upgrade is offered at day end. It **costs no cash** — it's earned, not bought — and it's celebrated once.

**Acceptance**
1. Given a new game, then the stall shows the bar for the shop, already 20% full and labelled as Periyappa's gift.
2. Given I spend cash on stock, then the bar doesn't move. It rises only when a sale makes a profit.
3. Given the bar is full at day end, when I tap Upgrade, then the stall becomes a shop — no cash is taken — and the tier-up moment plays once.
4. Given I have the shop, then the next goal shows the showroom.
5. Given the closed test, then the median play time to the shop is 30–45 minutes, within ±25% of the simulator's prediction (Check 3, §12.2).

**When it fails:** if the game dies during an upgrade, the upgrade is either done (shop shown) or not done — never applied twice.

**Does not:** sell progress; move the player down a tier; put a deadline on a goal; let spending lower the bar.

*Phase 12a (2026-12-14), after G1:* the bar is built early. Until the stall exists (Phase 14), it shows on the haggle screen; if it fills before day end exists, it stays full, and the upgrade is offered at the first day end (Phase 19).

**After the shop** (*Q7, decided by the owner 2026-12-22*): v1 has no showroom to reach, so the showroom shows as "Coming in an update", never as a bar that fills to nothing. The next goal is "Find all 40 items", the found counter. Once all 40 are found, it's "Beat your best deal (₹X)", with a line saying more of the bazaar arrives in updates. AC4's "the next goal shows the showroom" means that line.

*Phase 19, as built:* the shop shows 6 items to buyers at once, the stall 4 [A, Q9]. Until the first sale at a profit, the bar's words are "Shop: ₹1,600 of ₹8,000, Periyappa's gift" (AC1). An upgrade not taken isn't lost: the bar stays full, and every day end offers it again.

### F8 · Reputation
**Does:**
- One reputation meter.
- Bad faith lowers it: lowballing a collector on something they love, or selling a known fake at a genuine price. Fair dealing raises it [A].
- Reputation changes how future customers treat you — how patient they start, and how far from their walk-away price they open [A — tuned in the haggle lab].

**Acceptance**
1. Given a deal that changes reputation, then the result says by how much and why, in one line ("−3 reputation: lowballed a collector").
2. Given I lowball a collector on an item they love, then reputation drops.
3. Given I sell an item my inspection showed to be fake, at a genuine price, then reputation drops.
4. Given my reputation is at its lowest, then customers still come, and fair deals raise it again.
5. Given a reputation change, then it applies from the next customer, never to the haggle in progress.

**When it fails:** nothing to fail.

**Does not:** block play; punish absence; get bought or sold.

Selling a fake you didn't know was fake (Q5) costs a third of a knowing sale's drop, −1 a fake, shown at day end: decided by the owner 2026-12-15, built in Phase 19 (DR22).

### F9 · The godown
**Does:**
- Lists everything the player holds, with filter and sort.
- Holds 60 items [A] as a soft limit (§7.6). At or over it, bidding and buying from sellers say "Godown full". A won lot may push it over, and nothing is ever scrapped for the player.
- Shows the "Found X of 40" counter.
- Has two different empty states.

**Acceptance**
1. Given items, then I can filter by category and sort by what I paid, by condition, or newest first [A].
2. Given I've never had an item, then it says "Your godown is empty. Buy at the morning auction or from walk-in sellers."
3. Given a filter that hides everything, then it says "Nothing matches this filter" with a Clear button.
4. Given any item, then I can inspect it, put it on display, or scrap it from here. *An item a waiting customer wants can only be inspected until they've gone (HE-7; Phase 18).*

**When it fails:** nothing to fail.

**Does not:** sell anything by itself; hide items; offer a paid storage upgrade.

### F10 · Day end — the kanakku
**Does:**
- The evening screen. In order, it shows:
  - the day's best deal
  - the day's profit
  - reputation
  - today's deals
  - the best deal ever
  - tomorrow's teaser
- It offers the upgrade when the goal is reached.
- It is one screen.

**Acceptance**
1. Given a day with deals, then the first thing shown is the day's best deal ("bought ₹X → sold ₹Y").
2. Given a day with a loss, then the loss is shown with a "Lesson: …" line, and the screen still ends on tomorrow's teaser.
3. Given a teaser ("A collector wants a brass lamp tomorrow"), then what it names happens the next in-game day.
4. Given the goal is reached, then the Upgrade button is here.
5. Given any day, then the day end is a single screen [A] — not a chain of end-of-day screens, which is a Dealer's Life 2 complaint.

**With no data:**
- No deals today: "No deals today", still followed by tomorrow's teaser.
- No best deal ever yet: "Your first deal will show here."

*Phase 19, as built:*
- **The best deal is always a sale at a profit,** the day's and ever: a day with only losses, or only purchases, opens with "No sale at a profit today" instead (DR29).
- **The teaser stays in view,** above the buttons, while the day above it scrolls: on a day of 8 deals it would have been below the fold.
- **The way out is Continue,** to the stall's evening. "Close for the day" is the trading stall's button (DR40).
- **A fake a buyer found out** (Q5) is marked on its deal, "Its buyer found out it was fake", with the reputation it cost and its Lesson. **It can still be the best deal of the day:** the money is real, and the same screen shows what it cost (*written down by doc check 8, accepted by the owner, 2026-12-22*).

**When it fails:** the storage is full: the day, the upgrade and its card show as usual under the save's error banner, and the next save that fits keeps them (F15 AC4).

**Does not:** show an ad, ever — including after ads arrive; blame the player.

### F11 · The floor — the game never ends
**Does:**
- A bad bid hurts but never ends the game.
- Scrap always sells, and cheap walk-in sellers always come.
- When the player is broke, the low-cash overlay offers three ways out:
  - Periyappa's small, interest-free loan, repaid automatically from sales
  - scrapping items
  - a cheap-seller day
- While the player is broke, a **"Periyappa can help"** button stays on the stall, so closing the overlay never strands them (APP-FLOW.md §4).
- *Phase 20, as built:*
  - **When it shows:** by itself, once each time the player goes broke, on the stall, after any deal card, kanakku or Sort. After that only the button opens it. A restart while broke shows it once more.
  - **Broke** is judged on what the player can see: the cash, and what the stock is worth as they know it, are under a line together (TRD's tuning table), so the card never hints at a walk-away price (DR7).
  - **A cheap-seller day** is the next day to open: today while it's still morning, tomorrow otherwise. Every seller that day asks a price the player can pay, except one promised by last night's teaser, who keeps their own (DR27).
  - A way out that can't be taken now stays on the card, resting, and says why.
- **Periyappa speaks twice** (*Phase 27*), in the chosen voice: a kind word over the three ways out, and one when the loan is paid back. The loan's terms stay in plain English, as the game's own words.

**Acceptance**
1. Given I can't afford anything on offer and have nothing worth selling [A — "broke" is defined in tuning, Q9], then the low-cash overlay appears with the three ways out.
2. Given I take the loan, then:
   - the cash arrives at once
   - a share of each later sale repays it [A — the share is a tuning number]
   - there's no interest, no deadline and no penalty
   - only one loan can be open at a time [A]
3. Given a cheap-seller day, then walk-in sellers bring items I can afford.
4. Given the simulator plays thousands of days with every bot, then no game reaches a dead end — no cash, no sellable stock, no loan and no affordable seller all at once.
5. Given I close the low-cash overlay while still broke, then a "Periyappa can help" button on the stall opens it again.

**When it fails:** nothing to fail.

**Does not:**
- end the game
- charge interest
- nag
- offer an ad or a purchase as a way out

### F12 · Deal card — share a win
**Does:**
- On the result of a sale at a profit, Share makes an image card showing:
  - the item
  - bought ₹200 → sold ₹1,800
  - the coin icon
  - the game's name, on the shop's sign (*Phase 30g*)
  - "Game money. No real money."
  - Deepu, cheering, unless he's turned off in Settings (F22; *Phase 30b, asked for by the owner*)
- Android's share sheet sends it wherever the player chooses.
- **Only a sale at a profit has Share** (*Phase 21*): a purchase has no "sold" price yet, and a loss isn't a win.
- **This is the first feature to cut if v1 runs late.**

**Acceptance**
1. Given the result of a sale at a profit, when I tap Share, then Android's share chooser opens with the card.
2. Given I cancel the chooser, then nothing is sent.
3. Given the card, then it shows "Game money. No real money." and the coin icon. It carries no personal data, no IDs, no tracking link and no banknote image.

**When it fails:** if sharing fails, the game says "Couldn't share" and nothing else changes [A].

**Does not:** post anything by itself; reward sharing [A]; include a referral code.

### F13 · Voices, text and numbers
**Does:**
- Characters speak in the chosen voice — English, Tanglish or Hinglish — all in Latin script. So does the game when it talks to the player rather than labelling something: hints, Lessons, reputation, teasers, Today's special and the welcome back (*Phase 27*).
- **Tanglish and Hinglish are spoken, mixed speech:** the English words people use in a shop (price, last price, profit, loss) stay English. Written Tamil or Hindi in English letters isn't either one (*2027-01-01, the owner's read of the Tanglish; the Hinglish was rewritten to the same rule, and still gets its native read, Q2*).
- Menus and Settings are plain English in every voice.
- Bazaar words (kanakku, godown) are the same in all voices [A — the Hinglish reader may ask for changes, Q2].
- Numbers use Indian grouping and lakh/crore short forms, and ₹ appears with a stylised coin icon.
- Text size is adjustable: small, medium, large or extra large. Until the player chooses one, it follows the phone's own font size (*Phase 22*).

**Acceptance**
1. Given each voice, then every character line exists in it. A build fails if any voice has a missing line, a broken placeholder, an over-length line or a banned word (the validator).
2. Given cash of 125000, then it reads ₹1,25,000. Where space is short, 250000 reads ₹2.5L and 12000000 reads ₹1.2Cr.
3. Given the largest text size, then no line on the haggle screen is cut off [A].
4. Given the Hinglish voice, then a native Hindi speaker has read every line before the closed test. This is a release blocker (Q2).
5. Given any amount of money on screen, then no banknote image appears.

**When it fails:** a missing line falls back to English (F1).

**Does not:**
- use Tamil or Devanagari script in v1
- machine-translate
- take typed input
- use voice audio

### F14 · Sound and haptics
**Does:**
- Basic sound effects.
- A mute button from the very first screen: on the voice picker [A], on the stall, and in Settings.
- Vibration on/off [A].

**Acceptance**
1. Given the first screen, then a mute control is there.
2. Given I mute, then all sound stops at once and stays off after a relaunch.
3. Given vibration is off, then the phone never vibrates for the game.
4. Given every sound, then it is CC0, or made for this game by a script in the repository (*Phase 30f; it said "made by the owner (jsfxr)"*), and is listed in Credits wherever a licence asks.

**When it fails:** nothing to fail.

**Does not:** use casino-style sounds — coin showers, jackpot bells, slot reels.

### F15 · Saves, resume and the back button
**Does:**
- The game saves after every round and resumes exactly where the player left off — mid-haggle after a call, or after Android kills it.
- Two rotating backups are kept on the phone.
- Android's Auto Backup copies saves and settings, and nothing else, to the player's own Google Drive.
- A damaged save is recovered from a backup, and a full phone is reported.
- Back never quits by accident.
- A result the player hasn't dismissed (a deal result, an auction result, a walk-away Lesson, the tier-up) survives a restart and shows once. A first-time hint counts as seen only when it's dismissed.

**Acceptance**
1. Given a haggle in progress, when I force-stop the game and reopen it, then the same customer, item, offers, mood and patience are on screen.
2. Given a deal, bid, payment, scrap, loan or upgrade was happening when the game died, when I reopen, then it is either done (and counted once) or not done — never both, never twice.
3. Given a damaged save, then the newest good backup loads and the game says "Couldn't read your save; restored your backup from <time>."
4. Given a full phone, when the game saves, then:
   - it says "Couldn't save. Phone storage is full."
   - the last good save stays intact
   - it tries again at the next save
5. Given a new phone on the same Google account with Android backup on, when I install the game, then my progress and settings come back.
6. Given Android 16 with gesture navigation, and again with 3-button navigation, when I press back, then:
   - it steps back one screen
   - at the stall, it asks before leaving the game
   - mid-haggle, it pauses — it never walks away from a customer or quits by accident
7. Given a save written by a newer version of the game, when an older version opens it, then it leaves the save untouched and says the game needs an update [A].
8. Given a deal result, an auction result, a Lesson or the tier-up was on screen when the game died, when I reopen, then I see it first, once.

**When it fails:** the messages above. Never a silent, blank new game.

**Does not:**
- offer cloud save through Play Games in v1
- offer manual save slots — saving is automatic
- send saves anywhere

### F16 · Settings
**Does:** One screen, reachable from anywhere in the game. It holds:
- voice: another one changes every line on the open screens at once, the current one too (*Phase 22*)
- sound and mute
- vibration
- Deepu the genie, on or off (F22; *Phase 30d*)
- text size
- the privacy policy (opens in the browser)
- credits & licences
- the app version and save-format version
- Share my stats (F18)
- Report a problem (F19)
- Start over (F17)

**Acceptance**
1. Given any screen, then I can open Settings. Opening it mid-haggle or mid-auction pauses that haggle or auction. *Two exceptions, decided by the owner 2026-12-22:* the Reveal, which moves on to Sort by itself within seconds, and Inspect of the player's own item, one tap from the screen it was opened from.
2. Given I tap Privacy policy, then it opens in the phone's browser at its public URL.
3. Given Credits & licences, then it lists every font, sound, icon and library, with its licence and any notice that licence requires.
4. Given Settings, then the app version and the save-format version are shown.

**When it fails:** with no browser on the phone, the game shows the policy's address to type in elsewhere [A].

**Does not:** have accounts, sign-in, or anything to type.

### F17 · Start over
**Does:** Deletes everything the game keeps on this phone:
- the save
- both backups
- the crash notes, and any shared deal card still waiting in the cache (*Phase 25*)
- settings
- the age and consent records, once ads exist

The voice picker opens at once, with no restart, as on a first launch (*Phase 25*).

**Acceptance**
1. Given I tap Start over, then the game asks twice, and says it can't be undone [A — two steps].
2. Given I confirm, then the next launch shows the voice picker and nothing of the old game remains. Android's App info shows the game's data back at its fresh-install size.
   - *Accepted by the owner (2026-12-30, Phase 25):* 86 kB of user data against a fresh install's 66 kB. The difference is two empty files, with nothing of the player's in them.

**When it fails:** if the player reinstalls before Android's next backup runs, the old progress can come back from Google Drive. That timing is Android's schedule, not the game's.

**Does not:** reach the copy in the player's Google Drive directly; touch waitlist or support emails, which are deleted on request by email (H2-11).

### F18 · Share my stats
**Does:**
- The player's own numbers as plain text, sent only through Android's share sheet.
- The text holds [A — the list]:
  - first and last date played
  - days played
  - in-game days started and finished
  - haggles in total, and per day played
  - deals and the best deal
  - current tier
  - play time to reach the shop
  - app and save versions
- **A date that can't be right reads "unknown"** (*Phase 21*): a new phone's clock can start in 1970 (EDGE-CASES TC-1).
- **Start over begins the numbers again** (*Phase 21*): a restart shows as a later "First played".
- **Play time** counts only time within 60 seconds of the last tap [A], so a game left open but untouched doesn't inflate it.
- Testers use it to report. It's also how the success checks are measured (§12.2).

**Acceptance**
1. Given I tap Share my stats, then I see the full text first, and then Android's share chooser opens.
2. Given the text, then it holds only game numbers and versions — no device, account or advertising IDs, and no name.
3. Given I've just installed, then it shows zeros, not an error.

**When it fails:** the game says "Couldn't share" and nothing else changes.

**Does not:** send anything by itself; run in the background.

### F19 · Report a problem, Report this line, and the crash note
**Does:**
- **Report a problem** (Settings):
  1. Pick a reason.
  2. Read the whole message.
  3. The phone's email app opens, addressed to the game's email.
- The message carries the app, save and Android versions — never IDs — and the last crash note only if the player ticks it. The player's own line comes last (*Phase 25*).
- The game's email address always shows beside the message: Gmail with no account signed in loses the report, and the game isn't told (*Phase 24, 25*).
- **Report this line:** long-press any line to open a report with that line filled in.
- **Crash notes:** after a crash, the phone keeps the last three crash notes, with no IDs. They leave the phone only inside a report the player sends.
- Closed testers use this for feedback.

**Acceptance**
1. Given Report a problem, then only reasons that apply to this version are listed [A]:
   - v1: bug, lost progress, a line that offends
   - "a bad ad" appears once ads exist; "a purchase" once purchases exist
2. Given I pick a reason, then I see the whole message before my email app opens, and nothing is sent until I press send there.
3. Given the game crashed earlier, then I can tick "Include the crash note" and read it before sending.
4. Given any line of dialogue, when I long-press it, then Report this line opens with that line's text filled in.
5. Given no email app is set up, then the game shows the game's email address to write to [A].

**When it fails:** as in criterion 5.

**Does not:**
- send anything automatically
- include device, account or advertising IDs
- upload crash data — Android vitals in Play Console covers crashes from players who share diagnostics with Google

### F20 · Offline, small and light
**Does:**
- Every v1 feature works with no connection. v1 has no internet permission, so it can't send anything anywhere.
- It runs in portrait only, on Android 7.0 and later.
- It runs smoothly on 2–3 GB RAM phones.
- The download is about 50 MB or less.

**Acceptance**
1. Given airplane mode from install onward, then every v1 feature works exactly the same.
2. Given the release build in Play Console's App bundle explorer, then the only device permission listed is vibration. The only other entry allowed is the app's own `…DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which AndroidX adds for its internal receivers and which grants no access to anything (TRD TD-24).
3. Given a 2–3 GB RAM phone, then the haggle, the auction and the reveal run without visible stutter [A — measured on a 2 GB emulator and the owner's phone, not on a cheap one; the closed test asks, Q13].
4. Given the Play listing, then the download size is about 50 MB or less.
5. Given I turn the phone sideways, then the game stays in portrait.
6. Given Android 7.0 (API 24) or later, then the game installs and plays.

**When it fails:** nothing to fail.

**Does not:** need the internet for anything in v1; ask for any runtime permission.

### F21 · The shop: cosmetic purchases (the purchases release, not v1)
*Arrives right after G3 (Q19, decided 2026-11-25). The model is in [MONETISATION.md](MONETISATION.md).*

**Does:**
- Sells looks only, one-time, through Google Play Billing:
  - the **Dealer Pack**, ₹149 — a theme set and a stall nameboard style
  - **single themes**, ₹49 each

  Prices are Play's own (DR37); the amounts are set in Play Console [A — IDEA §2].
- A bought theme shows on the stall and on the deal card.
- The shop is reached from the stall and from Settings. The game suggests it **once, ever**: a "See the shop" link on the first Tier-up card.
- Restore purchases, in the shop and at every launch. "Payment pending" for slow payments. Refunded items re-lock (DR38).
- A Help entry with the refund terms (Q20) and the grievance contact (CR32).

**Acceptance**
1. Given I've never had a tier-up, then the only signs of the shop are its button on the stall and its entry in Settings.
2. Given my first tier-up, then its card has one "See the shop" link. Closing the card costs nothing, and the link never appears again.
3. Given the shop, then every price is Play's formatted price, and every item says it changes looks only. Nothing sold changes cash, stock, reputation or progress (DR36).
4. Given I buy, then the item unlocks once and the purchase is acknowledged. A purchase that arrives twice is granted once.
5. Given I cancel in Play's sheet, then nothing changes. Given a payment that's pending, then "Payment pending", and nothing is granted until it's paid.
6. Given the game died after I paid, when I reopen it, then the item is there.
7. Given a refund, when I next open the game, then the item is locked again, and an equipped theme falls back to the default.
8. Given a new phone with the same Google account, then Restore brings my items back.
9. Given Play can't be reached, then the shop says "Can't reach Google Play", and the themes I own keep working.
10. Given I tap Buy twice, then one purchase sheet opens.

**When it fails:** "Can't reach Google Play" or "Payment pending". Nothing is granted until it's paid, and nothing owned is lost.

**Does not:**
- sell in-game cash, items, upgrades, time or chances
- show a timer, a discount, a "best value" badge or a pop-up
- appear during a haggle, an auction or the kanakku
- mention the shop more than once
- take payment any way but Google Play (CR29)

---

### F22 · Deepu, the genie
*Asked for by the owner on 2027-01-02, after playing: "an animated character like genie as assistant and gave first time tutorial over the game … and that attractive genie gives live reactions on our play". Built in Phase 30d.*

**Does:**
- **Deepu is the genie of an old brass lamp,** drawn and animated in code. The player is his boss.
- **He teaches the first time.** He says hello on the voice picker, then speaks each hint (F1, F2) where it's needed: how to offer, patience, "Last price?" (only while it can still be tapped), Inspect, the goal, the stall, the auction, and what to do once the day is done.
- **He reacts to the play as it happens,** in one short line with a pose to match:
  - **the haggle** — where to start; a good price on the table; an offer that hurt; patience running out; a last price; a fake the player has found. **While the slider is on a price that loses against the market, he says so** before the player taps Offer. He says too when a low offer on something a collector loves would cost reputation (DR22; *Phase 30b*)
  - **the result** — a deal at their limit, a good buy, a good sale, a loss, a deal that was no better than the market, a customer who left
  - **the auction** — who leads, and when the next bid is more than the player has
  - **the stall** — what there is to do now
  - **the day's accounts, and the tier-up**
  - **the shared deal card** (F12), where he cheers without a word (*Phase 30b*)
- **A tap on him opens "Deepu's tips":** the hints for where the player is, to read again at any time. At an auction he takes no tap, because the clock is running.
- **Settings → Deepu the genie** turns him off. The hints still show, as plain notes.

**Acceptance**
1. Given a fresh install, then Deepu says who he is on the first screen, and every hint until the end of the first day comes from him.
2. Given any hint or reaction, then every button still works while it shows, and nothing waits for him to finish.
3. Given the slider is above the market price while I buy, or below it while I sell, then he warns me before I offer. The warning goes as soon as the price doesn't lose.
4. Given any screen, then there is never more than one Deepu on it.
5. Given I tap him in a haggle or at the stall, then his tips open, and closing them changes nothing in the game.
6. Given I turn him off in Settings, then he's gone from every screen at once, stays gone after a relaunch, and the hints still show.
7. Given Android's "Remove animations" is on, then he never moves. Given it's off, then he moves for about two and a half seconds after something changes, then rests (DV-5).

**When it fails:** a drawing not made yet leaves his words alone; the customer's face and the item are always drawn before him. Where there's no room for his words, he shows without them, and a tap on him opens them. On the smallest phones at XL text the stall has no room for him at all (K55).

**Does not:**
- know anything the player can't see: never a customer's limit (DR7), a fake the player hasn't found, or what a rival thinks a lot is worth (DR19)
- ask for a bid, praise spending, or hurry the player (CR2)
- cheer a deal that lost money
- block a tap, pause the game or need a "Next"
- save anything but his own on-off setting, and which hints have been read, as before
- belong to any religion, region, caste or community (CR4)

*He isn't one of the hired assistants that may come after G3 (§5): he does no work in the shop.*

### F23 · Game feel: every choice gets an answer
*Asked for by the owner on 2027-01-02, after playing with Deepu: "make sure sfx, vfx, and animations make the game; more attractive and engaging; game should make psychologically to attractive to play … i felt fontography need more attraction; and color grading … take one by one and build it". Built in four phases: 30e the effects, 30f the sounds, 30g the lettering, 30h the colour.*

**What it's for:** the pull of this game is getting better at reading people. So everything here shows the player, at once and truthfully, what their own choice did. Nothing here makes luck look exciting.

**Does:**
- **The slider shows the deal before it's made.** Its track is green where an offer gains and red where it loses. The line under the price says how much, as the player drags: "₹430 below market" when buying, "+₹125 profit" when selling.
- **Accept shows it too** (*Phase 30i*). Under "Accept ₹945" the button says what taking that price would do: "₹245 too much" or "₹30 saved" when buying, "+₹125 profit" or "−₹145 loss" when selling. As the player haggles, they watch it turn from red to green. *Why:* in the first real game we could look at (2027-01-02, 21 minutes, before Phase 30b), nothing was sold at a profit. In simulation a beginner who takes whatever price they're answered with is down to ₹1,160 after eight days and sees a first profit at the 13th customer; one who follows these words has ₹4,085, and a first profit at the 6th.
- **The customer answers.** The price tag swings when their price moves, and the change floats off it. Their face pops at an offer they take well and shakes at one they take badly (*Phase 30f; it followed the mood's word, which changes at few offers*). A lost round of patience is seen to go.
- **Marigolds: 0 to 3 on every deal,** for how well it was bargained. What there was to win is the gap between the market price and the price they'd have gone to. Three is nine tenths of it or more, or within 3% of their own limit. Two is at least half. One is less than that, or a sale at a profit for less than the item is worth. None is a deal that gave something away: bought over the market price, or sold under it at no profit. It's the bargaining that's rated, so an item the player once overpaid for can still be sold for three. Words always say what the number means. They're worked out from the deal's own result, so the save holds nothing new.
- **Petals fall** behind the card for a deal with two or three marigolds that lost no money, and for the tier-up.
- **Money moves where you can see it:** the cash counts to its new amount, and the goal's bar fills with what the day brought.
- **The day's accounts** arrive line by line, and say how many marigolds the day earned out of how many it could.
- **The sounds** (30f) answer the same moments, each with its own, and the better the bargain the more of the tune is heard. The slider ticks as it moves, higher the better the price. Each says what the words on screen say, and luck has none of its own.
- **The lettering** (30g) is a painted signboard's: prices, amounts, titles and the mood's word in the display face, each letter on a shade of its own colour. No figure moves from its place as an amount changes. What's read as a sentence, and every button, stays in the plain face. The game's name hangs as the shop's sign on the first screen.
- **The colour** (30h) follows the day: the light on the stall's back wall goes from morning gold to cool noon, to terracotta, to a lamp at dusk. It moves on with the day's customers, never with a clock: it's **morning** until the stall is open and a quarter of them have gone, **day** until half have, **afternoon** until three quarters have, and **dusk** for the rest and for the accounts. Whoever is haggling counts once they've gone, so it never goes back. Every word reads as well on it as before (`palette.py`). What the customer says is on a paper bubble, and a button stands on a lip that it's pressed down onto.

**Acceptance**
1. Given the player drags the slider, then the words and the track's colour say whether that price gains or loses, and the colour changes exactly at the market price when buying, and at what they paid when selling.
2. Given a deal, then its result shows 0 to 3 marigolds by the rule above, with words that say what they mean.
3. Given a deal with two or three marigolds that lost no money, then petals fall for at most 3 seconds, behind the card. After a loss, a walk-away, a bid or a won lot, none ever do.
4. Given any effect is running, then every button works from its first frame, and nothing waits for it or is covered by it.
5. Given nothing has changed for 3 seconds, then nothing moves and no frame is drawn, except the auction's clock (DV-5).
6. Given Android's "Remove animations" is on, then nothing moves, grows, falls or counts: the words, the marigolds and the final numbers are there at once (DV-8).
7. Given the cash changes, then it counts to the new amount in at most 0.6 seconds.
8. Given a market day's end, then the accounts say how many marigolds its deals earned, out of three for each.
9. Given the sound is off, then every moment is still told by words and pictures; no sound carries anything on its own.
10. Given a market day is played through, then the light goes from morning to day, afternoon and dusk, in that order and never back; and a game closed at any point opens in the same light. Nothing on screen needs the light to be understood.
11. Given a haggle, then Accept says what taking the customer's price gains or loses, in words as well as colour; and if the player taps it, the result shows that same amount (*Phase 30i*).

**When it fails:** an effect that can't be drawn is left out. The words, which are always there, say the same thing.

**Does not:**
- reward opening the game: no streak, no daily gift, no "come back" message, no guilt for staying away
- hurry anyone: no countdown but the auction's own, and nothing that blinks or pulses at rest
- celebrate a bid, a won lot or what a lot holds, or make a rare item glow as it comes out: what's in a bag is luck, and luck isn't dressed up (CR2)
- show a near miss, a shower of coins, or any sound or picture from a casino (CR2)
- cheer a deal that lost money
- change a price, a rule or a customer

### F24 · A bazaar you can see
*Asked for by the owner on 2027-01-02, after eight market days on their phone: "this game is full text; rather than visualise and experience", "work on icons more realistic", "color family need an update along with font", "game need more animations for each stage; so it doesn't felt flat". Planned in Phases 30k to 30m and 30q. The details below are Claude's design, for the owner's review.*

**Does:**
- **People, items, places and Deepu are pictures with real light on them,** rendered by this project's own studio (`docs/design/studio/`), never taken from a photo, another game or a real person.
- **The haggle is a scene:** the customer stands at your counter with the item on it, and talks in a bubble. Their face, and a word, show their mood. Patience is a row of beads on the counter.
- **The stall, the auction, the bag and the evening are scenes too:** the queue's faces, the items on the shelves, the rivals raising a hand, the sack opening, the family at home.
- **Words do less.** A picture says it where it can; the numbers and the buttons sit in one panel below. Every number a decision needs is still there.
- **A colour family of its own:** deep plum, lamp gold, rani pink and peacock teal, with ivory for what people say.
- **Lettering people can read:** the characters, the prices and the buttons in one friendly, rounded face. Painted letters are only for the game's name and the chapters' titles.

**Acceptance**
1. Given any customer, then the same person stands there from hello to result, and after a relaunch.
2. Given a mood changes, then the face changes with it within 0.3 seconds, and the word is still there (DESIGN §10, 5).
3. Given each of the 40 kinds of item, then it has a picture of its own, and no two kinds look alike.
4. Given XL text on the smallest phone, then nothing is cut: the scene gets smaller before any word does.
5. Given "Remove animations" is on, then every scene is a still picture (DV-8). Given nothing changes for 3 seconds, then no frame is drawn, but for the auction's clock (DV-5).
6. Given a picture isn't ready or can't be read, then the screen works without it.
7. Given the release build, then the download is 30 MB or less (F20 AC2 allows 50).

**Does not:** say by a person's look what they're like (F3 AC4); use any mark of a religion, caste or community (CR4); show a real person, brand or place; make a fake look fake (F4).

### F25 · The story: Thatha's shop
*Asked for by the owner on 2027-01-02: "have animated narrative … level by level", "gta like animations storyline for introduction of the game and each characters", "this game doesnt know where it starting and where it ending", "why total amount 8k". Planned in Phase 30o. Names, lines and order are for the owner's review.*

**Does:**
- **It starts with a story, 45 seconds at most.** In the lane, one shop has been shut for years. It was your grandfather's. Thatha says nobody in the family can haggle any more. He puts an old brass lamp and a small stall in your hands: "Show me ₹8,000 made by talking, and the key is yours." You rub the lamp, and Deepu comes out.
- **So the goal means something** (F7): ₹8,000 is Thatha's test. Only haggled profit counts, because talking is what he's testing. Periyappa's ₹1,600 is his word for you, and the key costs no cash.
- **Chapters, like levels:** 1 "The stall", 2 "The lane knows you", 3 "Festival season", then the key: the shutter goes up. In the shop: 4 "A name above the door", 5 "Thatha's list", every kind of item found. Each opens with a short scene, and brings something new: surprises, then bigger orders, then harder customers.
- **Everyone gets an entrance.** The first time a character appears, their picture comes in with their name and a line of their own: Murugan, Selvi, the regulars, Periyappa, Amma, Kavya and the rest.
- **It ends.** With the list complete, the family comes to the shop, and a photograph is taken. Then the stall goes on for as long as the player likes (F11: the game never stops them).

**Acceptance**
1. Given a fresh install, then the story plays once after the voice is chosen, in that voice, and the first haggle follows.
2. Given any scene, then a tap shows its next picture, and Skip ends it at once. Nothing in it has to be read to play.
3. Given a scene was seen, or skipped, then it never plays again by itself. Settings → The story so far plays any of them again.
4. Given the game is closed during a scene, then it starts again from its first picture, and nothing else is lost.
5. Given a chapter's amount is reached, then its scene plays at the next quiet moment, never over a haggle, an auction or a result owed (§7.10).
6. Given a save from before the story, then the player gets one short scene that says where they are, not all of them.
7. Given "Remove animations" is on, then the scenes are still pictures that change on a tap.
8. Given the last scene, then the player can go on, and nothing they had is lost.

**Does not:** play a film file or need the internet; block play behind a scene that can't be skipped; change a price or a rule; tie the family to a religion, caste or community (CR4); make anyone feel bad for a loss.

### F26 · The bazaar's surprises
*Asked for by the owner on 2027-01-02: "runs on same pattern; auction > stall > close > open next day", "need to play unexpected situations to harden the game", "create some family character for the game; and have events". Planned in Phase 30p. The list and its numbers are for the owner's review.*

**Does:**
- **From the third market day, about every second day brings something nobody planned:** sudden rain, a power cut, a monkey with your brass kettle, an inspector, a film crew, a wedding rush, Murugan's low prices, a big order, a lost child. Some come in the morning, some between two customers, some at closing time.
- **Each is a scene with two or three choices.** What a choice costs or brings is written on it. Where the answer is a judgement, such as which things rain would ruin, what the player knows decides it, not a dice roll.
- **Some last:** an order for three brass pieces runs for days; a kindness comes back later.
- **The family takes part:** Amma, Kavya your younger sister, Periyappa, and Thatha, who says little and sees everything.

**Acceptance**
1. Given ten market days in a row, then no two days running bring the same surprise, and at least four do bring one.
2. Given any choice, then its cost or gain is shown before the tap, and the result says the same amount (DR1).
3. Given a surprise can take money or an item, then it never takes more than the player has, never ends the game, and never leaves them without a way forward (DR4).
4. Given a surprise, then it waits for the player: no countdown (CR5). Closing the game on it opens on it again.
5. Given a skill answer, right or wrong, then the scene says why, as the Lesson does.
6. Given the same save, then the same surprise comes: reopening the game never changes it.

**Does not:** happen because of the real clock, a missed day, or real money; punish a day away; ask for a bribe, a caste or a religious gift; show a child or an animal hurt.

### F27 · Music, and the bazaar's own sound
*Asked for by the owner on 2027-01-02: "i didnt hear any music; just tap sound". It replaces "Music" in §5's "Later". Planned in Phase 30n.*

**Does:**
- **Music written for this game,** played by instruments made in code (`docs/design/music.py`): plucked strings, a drone, hand drums and a flute. A tune for the morning, for trading, the auction, the evening and the story.
- **The bazaar behind it:** voices far off, birds, a cycle bell, rain when it rains.
- **Each character has a voice of a few soft syllables,** never words.
- **Settings has Music and Sound apart.** The stall's mute button turns off both.

**Acceptance**
1. Given music is on, then each part of the day has its own tune, and one fades into the next.
2. Given the game loses focus, a call comes or another app plays, then the music stops, and the player's own music is never stopped by ours unless ours is on.
3. Given Music off, then no tune plays and every sound still does; given Sound off, the reverse.
4. Given the phone is on silent, then it's silent.
5. Given no sound at all, then the game can be played without missing anything (F14).

**Does not:** use a track anyone else owns; sound like a casino (CR2); speed up to hurry the player, except the auction's own clock.

---

## 5. Not in v1

**Waits for reach — Milestone 4: ads, only if installs pass about 3,000 a month (Q19)**

| What | Why it waits | What brings it in |
|---|---|---|
| Rewarded ads, opt-in only:<br>• an extra 10-second peek<br>• reopening a haggle after a walk-away, once per customer<br><br>At most 12 a day. A reward only for a completed ad. The game saves before every ad | v1 must first prove that players come back, and below about 3,000 installs a month ads earn too little to pay out (MONETISATION.md) | Installs past about 3,000 a month, after G3 (Q19) |
| Ad compliance, all in the same release as the ads SDK:<br>• the age screen and ads consent<br>• Settings → Ads & privacy, and Settings → Your data<br>• Periyappa's tip for players under 18 or of unknown age<br>• the privacy policy's ads version, the Tamil and Hindi notice pages, app-ads.txt<br>• the Data safety update | Needed only once there are ads | Milestone 4 |
| The ad offers screen, with a "no ad right now" state | Same | Milestone 4 |

**Waits for G3 — the depth, once free channels prove they bring players**

| What | Why it waits | What brings it in |
|---|---|---|
| Restoration on timers, at a fixed time and cost and never a chance of failure:<br>• dust and rust visibly peeling off<br>• the workshop<br>• instant finish by rewarded ad | v1 tests the core verb. Pawn Shop Master reached 10M installs without restoration | G3 passed |
| Assistants; offline income (capped); the "while you were away" Welcome back screen | Real-time play only matters once restoration exists | G3 |
| Notifications:<br>• scheduled on the phone<br>• only for something the player started<br>• at most one a day<br>• never about ads or purchases<br>• explained before Android's prompt, at the first restoration | Nothing in v1 runs while the game is closed. Retention mustn't depend on notifications, because many Indian phones' battery savers block them | Restoration |
| More cities — Chennai, Madurai, Mumbai, Delhi — each with its own items and customer types; the market map. Content grows to 150+ items and 15+ customer types | Content costs time. v1 tests whether the haggle holds first | G3 |
| Indian seasons on an in-game calendar (Diwali rush, Pongal clearance, wedding-season brass and silver, monsoon godown damage); the event card | Same | G3 |
| Collections with set bonuses; the Dealer's Guide; item detail; reputation detail; the Help page | Same | G3 |
| Upgrades: magnifier, more display slots, storage, workshop slots | They need the depth above | G3 |
| Rival bluffing; godown-clearance auctions; 2–4 rivals | v1's auction is lite | G3 |

**Purchases — right after G3 (Q19)**

| What | Why it waits | What brings it in |
|---|---|---|
| Cosmetic purchases only:<br>• Dealer Pack ₹149 — a theme set and a stall nameboard style<br>• cosmetic themes ₹49<br>• restore purchases and "payment pending"<br>• the shop screen<br>• terms, refund policy and grievance page | G3 must first show that free channels bring players. A single sale brings GST, e-commerce seller duties, and the owner's address on Play | In order:<br>1. G3 passed<br>2. a CA's GST answer (ADV-2) and a lawyer's answer on seller status (ADV-3), paid once before the first sale: about ₹1,000–₹7,000 together [A]<br>3. the terms, refund (Q20) and grievance pages<br><br>Best case about May 2027 [A]. Specified in F21; the model is in [MONETISATION.md](MONETISATION.md) |

**Later, with no gate set**

| What | Why it waits | What brings it in |
|---|---|---|
| Cloud save and achievements through Play Games | They would give us each player's Play Games ID | Redo the data table first (§8.5) |
| Google's in-app review prompt — at most once, after a big win | Not needed for the closed test | After the public release [A] |
| Voice lines (audio), more languages, regulars' story arcs | Cost and download size | The owner's call, after G3 |
| Native-script Tamil and Hindi menus | Needs an Indic text renderer; the voices are in Latin script | Q10 |
| Throw-ins ("add the small lamp and I'll take it") | They need two-item deals on the haggle screen. Bohni, the first sale of the day, is in v1 (F2) | After G1 (Q8, decided 2026-12-01) |
| In-game seasons shown as Play "Events and offers" cards; Play Pass | Seasons must exist first; Google decides Play Pass | After seasons ship |
| Countries outside India | Each brings its own law — for EEA/UK, Google's consent form and an EU representative | Re-run RESEARCH L-13 first |
| iOS | Not planned | — |

**Dropped — decided; bringing one back means changing this file first**

| What | Why |
|---|---|
| Full-screen ads the player didn't ask for (interstitials) | The USP is false while they exist |
| A "Remove ads" purchase | There's nothing to remove |
| Content updates fetched from the web | A hijacked account could push any line to every player overnight. It would also send every player's IP address to the host, and the game would need the internet |
| The Dealer Pack's starter assistant | An assistant earns in-game cash, and nothing sold may convert to it |
| Ad mediation (other ad networks) | Each network is one more company receiving player data |
| Analytics, crash-reporting and attribution SDKs | Play Console, Share my stats, Android vitals and AdMob's own reports cover every gate |

**Known limits — decided; changing one means changing the engine**

| Limit | Why | What would change it |
|---|---|---|
| Screen readers (Android's TalkBack) can't read the game | The engine draws its own screens, and Android's accessibility services can't see inside them (TRD §11, decision 1). What the game offers instead: adjustable text size (F13), and mood shown as a face plus a word, never colour alone (F2) | Making screen-reader support a requirement, which means revisiting the engine (TRD TD-01) |

**Never, in any version**
- **A money game:**
  - no stakes, entry fees or prizes
  - no cash-out, and no trading items or cash for real money
  - no selling in-game cash, or anything that converts to it
  - no paid randomness — no lots or random items for real money
- **Online:** no accounts, sign-in, multiplayer, chat, guilds, leaderboards, trading between players, or server. Anything shared between players needs a server and a redesign first.
- **Ad-gated:**
  - no forced ads
  - no pay-or-watch-or-lose gates
  - no second (premium) currency
  - no energy limits
  - no chance-based repairs or appraisals
- **Pushy:**
  - no fake urgency or countdown offers
  - no guilt buttons
  - no streak penalties
  - no nagging — one review prompt at most, ever
  - no ads disguised as game content
  - no lot contents tuned to spending or to ads watched
- **A different kind of game:**
  - not an idle clicker — no tapping for money
  - not a story to sit through: every scene is short and can be skipped, and none has to be read to play (F25; *the owner, 2027-01-02. Until then this line said "not a story game — no cutscenes"*)
  - no side businesses (hotels, fishing, factories)
  - no locked tutorials
  - no live events or limited-time offers. The bazaar's surprises (F26) belong to the game's own days, and wait for the player
  - not a live service — content ships only in app updates
- **Real-world:** no real brands, shops, people, idols, coins or banknotes. Not a guide to real antiques or prices.
- **For children:** the game is declared 18+, and no ad ever reaches a player under 18.
- **Pay-to-win:** a purchase never sells what play earns in reasonable time.
- **Typing:** no names, chat or free text anywhere.
- **Running cost:** no server or paid service. The game costs ₹0 a month to run.

---

## 6. Screens

**v1: 10 screens plus overlays.** The Reveal and the Sort became two screens on 2026-11-24. How the screens connect — navigation, back, launch routing — is in [APP-FLOW.md](APP-FLOW.md). Every list screen has two empty states: one for never having had anything, and one for a filter that hides everything.

| # | Screen | Purpose | What it shows with no data |
|---|---|---|---|
| 1 | Voice picker | First launch: choose English, Tanglish or Hinglish, with a sample line in each; mute. One tap goes **straight into the first haggle** | It *is* the no-data screen |
| 2 | Stall (home) | Cash, reputation, day, display slots, next-goal bar, Today's special, mute; the route to everything.<br>Three states:<br>• **morning** — the auction card<br>• **trading** — customers waiting<br>• **evening** — "Day N done", with the button "Start Day N+1"<br><br>While broke: **"Periyappa can help"** | First visit, right after the first deal:<br>• the cash left after that deal<br>• the goal bar at 20% — Periyappa's gift<br>• the first item already on display (F6 AC8); other slots marked "Empty"<br>• the first buyer on the way |
| 3 | Haggle | Face, mood word, patience, item, slider, quick buttons, offers with reasons | Never opens without a customer and an item |
| 4 | Inspect | Clues, condition, whether the clues point to a fake. The game's one "item, close up" screen — Item detail merges into it later | Never opens without an item. A clue not yet found reads "Not checked yet", and the button **Look closer** finds the next (*Phase 15*) |
| 5 | Auction | Peek → live bidding → result with every rival's estimate | Today's auction done: "Next auction: tomorrow morning". Too little cash: the peek plays and the bid button says "Not enough cash" |
| 6a | Reveal | The gunny bag empties itself, item by item; tap to speed up. No decisions — back reveals the rest at once | A lot is never empty [A] |
| 6b | Sort | Every item listed as Keep, with its condition and scrap value; mark the junk, confirm once | A lot is never empty. With every item marked, the button reads "Scrap all for ₹X" (*Phase 18*: the game never calls a lot junk) |
| 7 | Godown | All items, filter and sort, "Found X of 40" | Never had items: "Your godown is empty. Buy at the morning auction or from walk-in sellers." Filtered to nothing: "Nothing matches this filter" and a Clear button |
| 8 | Day end (kanakku) | Best deal first, profit, reputation, today's deals, best deal ever, tomorrow's teaser, upgrade. It opens automatically after the last customer. **Continue** leads to the stall's evening state (*Phase 19; "Close for the day" is the trading stall's, DR40*) | No deals: "No deals today", then tomorrow's teaser. No best deal ever yet: "Your first deal will show here." |
| 9 | Settings | Voice, sound, vibration, text size, privacy policy, credits & licences, versions, Share my stats, Report a problem, Start over | Share my stats shows zeros before any play |

**v1 overlays and messages**

| Overlay | Purpose / text |
|---|---|
| Deal result | Profit or cost, the verdict line, reputation change, Share (never empty) |
| Tier-up | The stall → shop celebration, once |
| Low cash | Loan, scrap, or a cheap-seller day. Reopened by "Periyappa can help" on the stall while broke. The loan's terms are a second card, always read before it's taken (*Phase 20*) |
| Pause | Resume · Settings — back, during a haggle or an auction |
| Hints | One line, the first time each thing appears [A] |
| Report a problem | Reason, the whole message, the crash-note option (only when a note exists), then the email app |
| Credits & licences | Inside Settings |
| Backup restored | "Couldn't read your save; restored your backup from <time>." |
| Storage full | "Couldn't save. Phone storage is full." |
| Newer save (blocks play) | "This save is from a newer version. Update the game to keep playing.", with **Update on Play** and **Write to us** [A] |
| New game started | "Couldn't read your save or its backups, so a new game has started." The card's Report a problem button opens the message with "lost progress" and what the loader found (*Phase 25*) |
| Welcome back | "Welcome back. Your progress from <last played date> is here." Shown once, the first time a save arrives through Android's backup [A] |
| Welcome back, the starter lot | "Welcome back. Here's a cheap starter lot.", its items and its price, with **Take it for ₹X** and **Not now**. Opens by itself once a return; after that, from "Starter lot: ₹X" on the stall (F6 AC6, DR28; *Phase 20a; added by doc check 9*) |
| Window too small | "Make the window bigger to play" and "The game is paused.", over anything, in a split screen too small to play in. No button: it goes once the window is bigger (*Phase 23a; added by doc check 11*) |
| Leave the game? / Leave the auction? | Back-button confirmations |
| Start over | "Start over?", then "This can’t be undone". If the phone keeps a file: "Couldn’t delete everything", over the game as it was (*Phase 25*) |

Development builds also carry five dev screens (a text-and-content test, the haggle lab, the face sheet, the item sheet and the golden replays; *the item sheet since Phase 15, counted by doc check 9*). Release builds don't.

**Screens that arrive later**

| Screen | Purpose | Arrives with |
|---|---|---|
| Workshop | Restoration slots, timers, fixed costs and value gained, instant finish by ad | Restoration (after G3) |
| Assistants | Hire and assign | After G3 |
| Welcome back | What finished while you were away | After G3 |
| Upgrades | Tier, display slots, storage, magnifier, workshop slots | After G3 |
| Market map | Cities, unlock rules, travel | After G3 |
| Event card | What the season changes, and for how long | After G3 |
| Dealer's Guide | Items discovered, value ranges learned, clue tips — **with collections (set progress and bonuses) as sections**. Collections merged in on 2026-11-24 | After G3 |
| Reputation detail · Help | Trust and what moves it · one page on mood, patience, reputation and auctions | After G3 |
| *(Item detail)* | **Merged into Inspect (#4) on 2026-11-24.** Inspect grows price-paid and history sections | After G3 |
| Ad offers | Extra peek, reopen a haggle (and instant finish once restoration exists); a "no ad right now" state | Milestone 4 |
| Age screen + ads consent | "Ads need an age check first", then year of birth, then (for 18+) the notice: *Allow & watch* / *Not now* | Milestone 4 |
| Ads & privacy · Your data | Withdraw consent · everything kept on this phone, with Share and Start over | Milestone 4 |
| Notification explainer | Shown before Android's one-shot permission prompt | Notifications |
| Shop | Dealer Pack, themes, restore, payment pending, the refund terms. Suggested once, by a link on the first Tier-up card (F21) | Purchases |
| Rate prompt | Google's in-app review, after a big win, once ever | Later |

---

## 7. ⭐ The rules of the domain

This section holds the business logic that isn't obvious. Each rule says why when the why isn't plain.

### 7.1 Money
- **DR1 · One currency: cash.**
  - It is earned only by playing.
  - It is never sold, bought, converted, traded or cashed out.
  - There is no second currency.
  - *Why:* India's online-gaming law tests for exactly these things (L-1), and "no premium currency" is part of the USP.
- **DR2 · Cash never goes below ₹0.** You can't offer, bid or pay more than you hold [A]. *Why:* no debt spiral — DR4 handles being broke.
- **DR3 · Periyappa's loan:**
  - interest-free, with no deadline
  - offered only when the player is broke
  - repaid automatically from a share of each sale [A — the share is a tuning number], at least ₹1 per sale, or the rest of the loan if that's less
  - one open loan at a time [A]
  - *Phase 20, as built:* scrap isn't a sale, so it repays nothing. **With a loan open, no stock, and less cash than any seller could take,** Periyappa adds the same amount to the loan that's open. It stays one loan, on the same terms, and it's what keeps DR4's promise there.
- **DR4 · There is always a way forward.** From any state:
  - scrap sells at once, at its scrap price
  - a walk-in seller the player can afford always comes. *Phase 20, as built:* if no seller so far that day has asked a price the player can pay, the next one does
  - the loan is there when broke

  The simulator must show no dead end.
- **DR5 · Nothing depends on money spent or ads watched.** Not lots, not customers, not prices, not haggle outcomes — not in v1, and not after ads and purchases arrive.

### 7.2 Haggling — fair, but not solvable
- **DR6 · The walk-away price is fixed when the haggle starts.** It never moves in response to the player's offers. Mood and patience change how the customer responds, not where they'd walk away [A — if the haggle lab changes this, the verdict must say which price it reports]. *Why:* the verdict line has to be true, and "rigged!" is the genre's standing complaint. *Phase 12a (2026-12-14), after G1:* it's drawn once, when the customer arrives, up to 10% of the item's worth either side of their personality's usual share [A — tuning], and never below DR9's floor. *Why:* with the market price on screen (F2), a fixed share would make every haggle solvable.
- **DR7 · Hidden until the deal is done.**
  - During a haggle, the walk-away price is never shown, never hinted as a number, and never leaked by a button.
  - After a deal, the verdict shows it exactly.
  - After a walk-away it isn't shown; a "Lesson: …" line says why instead [A].
  - *Why:* showing it after a walk-away would make reopening a haggle (a later ad reward) a sure thing.
- **DR8 · No deal past the line.** A customer never agrees to a price past their walk-away price. If patience runs out while the player's offer already meets it, they accept rather than walk [A].
- **DR9 · Customers don't know your cost.** A walk-away price comes from the item, its condition and the customer's personality — never from what the player paid [A]. A seller's walk-away price is never below the item's scrap value plus a margin [A], so buying only to scrap never pays. A seller who comes at a price a broke player can pay (F11, DR4; *Phase 20*) asks less than usual, never less than that. *Why:* Dealer's Life 2 players complain that buyers anchor on what they paid.
- **DR10 · Every round explains itself:** one line on what changed in the customer's mood, and why.
- **DR11 · No single habit wins.** Each personality punishes one habit (F3). The simulator's bots (seven since Phase 9: the five habits of F3 AC1, plus walking away first and asking "Last price?" first, EDGE-CASES HE-3) must each lose to at least one personality. *Why:* if one opening offer and one step size beat everyone, haggling becomes a chore by day three. *Decided by the owner in Phase 9 (2026-12-06):* a bot's score against a personality is the money it makes per customer, in basis points of the item's worth (buying, worth − price; selling, price − worth; no deal, 0), and it **loses** to that personality when another bot makes at least 5% of the item's worth more there [A — 500 bp]. The tournament has seven bots (HE-3).
- **DR11a · Careless play can lose the deal** (*Phase 12a, after G1*). In the simulator, no habit closes every deal with every personality, except the two that take the customer's own price: `honest` takes the first price, and `last-price-first` takes the firm one. *Why:* at G1 (2026-12-14), five players found the haggle random, too easy and unclear on first play (§12.3). The tournament agreed: 5 of 7 bots closed every deal, so nothing a player did ended a haggle badly. *Tuned in Phase 12a, item 3 (2026-12-14):* the rushed buyer opens within about 8% of his limit and takes one counter-offer, so asking 10% more loses him; the tough bargainer asks about 25% above his limit, so a −25% opening falls short of it and creeping wears out his patience. In the tournament, `creeper` closes half its deals with the tough bargainer, and `creeper`, `splitter` and `impatient` none with the rushed buyer, from whom `last-price-first` makes the most; DR11 still holds.
- **DR12 · Patience counts rounds, not seconds.** No haggle has a real-time clock [A]. *Why:* calls and app switches are common on cheap phones, and resume must be exact.
- **DR13 · "Last price?" once per haggle.** The answer is a firm price the customer will accept at once. It isn't promised to be their walk-away price [A]. *Decided in Phase 9 (2026-12-06):* it's firm, so after it their counters hold there; asking isn't an offer, so it costs no patience; and it's never better for the player than their own last offer, which the customer would simply take [A].
- **DR14 · One call-back.** After the player walks away, a customer calls back at most once. A customer who has left doesn't return that day [A]. Later, a rewarded ad can reopen one haggle per customer. *Decided in Phase 9 (2026-12-06):* a call-back puts a better price on the table and the haggle goes on, so a second walk-away is final. Its chance is the personality's own, scaled by the patience they have left, and the rushed buyer never calls back (HE-3) [A].

### 7.3 Auctions and lots
- **DR15 · A lot is fixed before the peek** and never changes after it — not with bids, and not with how well the player is doing [A]. One thing is settled before the peek: a lot that would open above 60% of the player's cash gives way to a small sack of everyday things (F5; *Phase 30j*).
- **DR16 · Rivals see what the player sees.**
  - A rival sees only the peek, and bids from its own estimate, budget, risk appetite and favourite categories.
  - A rival never sees the hidden contents or the player's cash [A].
  - A rival never bids past its budget, and never bids while the game is paused.
  - *Why:* "rivals never cheat".
- **DR17 · Bids are final.**
  - A bid can't be withdrawn.
  - A new bid must beat the current one.
  - The player can't bid while leading: the bid buttons go, and the panel says they're winning (*Phase 30j*).
  - When the countdown ends, the highest bid wins [A for the countdown].
- **DR18 · Leaving an auction asks first.** Leaving means you don't win, and nothing is paid [A]. For Today's special, the question says what's lost: "Leave? Today's special lot goes to the rivals."
- **DR19 · After every auction, every rival's estimate is shown** — whether you won or lost.

### 7.4 Items, fakes, reputation and content
- **DR20 · Fake or genuine is decided when an item is created** and never changes.
- **DR21 · Clues never lie.** Every fake has at least one clue that gives it away to a player who inspects [A]. Clues are certain, and a fake's giveaway isn't always its first clue; each Inspect tap mid-haggle costs a point of patience, and in the godown it's free (Q4, decided by the owner 2026-12-15).
- **DR22 · Bad faith costs reputation:**
  - lowballing a collector on something they love. **An offer at the market price or better never costs reputation,** even when their own price is so high that they take it as an insult (*the owner, 2027-01-02; Phase 30j*)
  - selling a known fake at a genuine price: a fake you've found out (you've seen its giveaway clue), sold for more than its worth, its scrap value. Selling it at or below its worth is fair (*decided by the owner 2026-12-15; built in Phase 15*)

  An unknowing sale costs a third of that, −1, when the buyer finds out (Q5, decided by the owner 2026-12-15). *Phase 19, as built:* the buyer finds out by the end of the same day, and only a fake sold for more than its scrap value counts, as for a knowing sale. Buying a fake you've found out, for more than its scrap value, isn't bad faith: DR22 names selling, and the deal card already shows the overpayment in the loss colour, so the purchase counts as a fair deal (+1) like any other (*the owner, 2026-12-19, doc check 6*). *Decided while building Phase 9 (2026-12-06), for the owner's review:* only the lowball counts. Asking a collector far too much for something they love annoys them ("An insult."), but costs no reputation. The change applies when the haggle ends, and shows on the deal result or the Lesson (F8 AC1).
- **DR23 · Reputation touches future customers only.** It never changes the haggle in progress. It can always be rebuilt, and at its lowest, customers still come.
- **DR24 · The content rules hold in every line and every item:**
  - no real brands, people, shops, films, coins, stamps, banknotes, idols or temple artefacts
  - no personality tied to a region, religion, caste or community
  - women as well as men
  - a character calls the player "boss", never "sir" or "madam", in every voice: the game doesn't know who's playing (decided by the owner 2026-12-01, Phase 8)

  The validator checks words; a human read checks the rest.

### 7.5 Days and time
- **DR25 · In-game time moves only when the player acts.** In v1, nothing happens while the game is closed — no timers, no decay, no penalties.
- **DR26 · Today's special follows the phone's calendar date.**
  - One per calendar day. Which one comes from the date alone, so closing and reopening the game never changes it (*Phase 20a*).
  - Missing a day costs nothing.
  - If the date goes back by 1–2 days, nothing new appears until it passes the last date seen.
  - A jump back of **more than 2 days** counts as a clock correction: the special resets to today. *Why:* a phone whose date was wrong by a year mustn't lose specials for a year. Gaming this only changes the cheater's own game (H5-1). *(Decided 2026-11-24.)*
- **DR27 · A teaser is a promise.** What tomorrow's teaser names happens the next in-game day [A]. *Phase 19, as built:* a teaser names a customer, and what they want to buy or bring to sell. The evening picks only one that can come true, so someone "wants something in brass" only if the player holds brass that isn't a fake they've found out. That customer is the next day's first. **Inspecting never breaks it** (*Phase 19's review fix*): if all the player has in the category turns out to be fake that evening, the customer still comes for it, and what to ask for it is the player's choice (DR22). *The one exception:* the player scraps the last such item before opening the stall; then that customer type comes as on any day.
- **DR28 · Returning is welcomed, never punished.** After a gap, one "Welcome back. Here's a cheap starter lot." [A — the gap's length is a tuning number]. Never a guilt message, and never in a new game (*Phase 20a*). Taking the lot is a purchase like any other: it needs the cash and room in the godown. With any room at all, its four items may push the godown past its limit, as a won lot may (§7.6). Moving the phone's date forward brings a lot too, and moving it back and forward again brings another: that's accepted, since it only changes the player's own game (H5-1). (*Both written down by doc check 9.*)
- **DR29 · The day ends on a high.** The kanakku leads with the best deal and ends on tomorrow's teaser. A loss is a "Lesson: …", never the last word, and never the "best deal".
- **DR40 · The day's customers.** A day plans 5–8 customers [A], and every customer type comes at least once each day, so every week meets every personality, women and men (F3 AC3). Up to 3 wait at the stall at once [A]; as each haggle ends, the next of the day arrive to fill the line. A buyer asks for an item on display that nobody else has asked for, and holds it from then until they're served or leave, so it's never promised twice; a customer who only buys, with nothing on display for them, comes later in the day, or not that day. The player chooses whom to serve (F6 AC3). The day ends at Continue after the last customer's result, or when the player taps **"Close for the day"**: anyone still waiting leaves quietly, with no reputation change, and nobody else comes that day. Bohni comes back each morning. *Why:* AC3's "not served by the end of the day" needs a way to end a day early; without one, a player who wants to stop has to serve everyone. Every type each day fixes K16, where a week could miss the rushed buyer. *(Decided by the owner, 2026-12-14, Phase 14; when customers arrive, every type each day and the buyer's hold were worked out in item 4.)*

### 7.6 The maximums

| What | v1 | Later |
|---|---|---|
| Auctions per in-game day | 1, and one more on a calendar day whose special is a lot (*Phase 20a*) | More, with godown auctions |
| Rivals per auction | 2 | 2–4 |
| Peek | 10 seconds | +10 s with a rewarded ad, once per auction [A] |
| Customers per in-game day | 5–8 [A], and one more when the player meets a special visitor (*Phase 20a; written here by doc check 9*) | |
| Rounds per haggle | Until patience runs out; patience is set per personality [A] | |
| "Last price?" | Once per haggle [A] | |
| Call-backs after a walk-away | Once per haggle [A] | |
| Reopening a haggle | Never | Once per customer, by rewarded ad |
| Clues per item | 2–3 | |
| Items / customer types | 40 / 8 | 150+ / 15+ |
| Regulars | 3 (*Phase 20a*) | Story arcs later |
| Open loans | 1 [A] | |
| Today's special | 1 per calendar day | |
| Bid or offer | No more than your cash. A rival: no more than its budget | |
| Godown | 60 items [A], a soft limit: at or over it, bidding and buying say "Godown full"; a won lot may push it over | |
| Cash | Never below ₹0 [A] | |
| Rewarded ads | 0 | No more than 12 a day |
| Full-screen ads | 0 | 0, ever |
| Notifications | 0 | No more than 1 a day |
| Review prompt | 0 | 1, ever |
| "Minor" re-check | — | Once a year |
| Backups on the phone | 2 | |
| Crash notes kept | 3 | |
| Permissions | Vibration only | Ads add internet, network state and ad ID. Purchases add billing. Notifications add the notification permission |
| Time to the first offer | 30 seconds from first launch | |
| Download size | About 50 MB | |
| Auto Backup | Android's 25 MB limit | |
| One in-game day | About 3–5 minutes [A] | |
| Stall → shop | 30–45 minutes of play [A] | |

### 7.7 Conflicts — what wins

| When… | …this wins |
|---|---|
| A call or app switch mid-haggle | The customer waits; play resumes at the same round |
| An app switch mid-auction | The auction pauses; nobody bids while you're away |
| The game dies mid-action (deal, bid, payment, scrap, loan, upgrade) | The action happens exactly once, or not at all |
| Back pressed mid-haggle | Pause — never a walk-away |
| Back pressed at the stall | The game asks before closing |
| Back pressed during bidding | "Leave the auction?" Leaving means not winning, and nothing is paid [A] |
| Back pressed on the voice picker (first launch) | Leaves the app — there's no game yet, so nothing is lost |
| The voice or the text size changes while a haggle waits paused | Every open screen is made again in it. The haggle keeps its round, its offers and the price on the slider (*Phase 22*) |
| Settings say a voice was chosen, but there's no save | The voice picker, with that voice marked (*Phase 22*) |
| Back pressed in the first haggle | Pause — the stall doesn't exist yet to return to |
| Back pressed during the Reveal | Every remaining item is revealed at once |
| Back pressed on the Sort list | Everything is kept; nothing is scrapped |
| Back pressed on the kanakku | The stall's evening state; the day stays finished |
| Back pressed on any card | Its safe choice: Continue, Cancel, Keep, or Close |
| Patience runs out, but the offer already meets the walk-away price | The customer accepts |
| Reputation changes mid-day | It applies from the next customer |
| A damaged save | The newest good backup loads, and the player is told |
| Storage is full | The last good save is kept, the player is told, and the game retries at the next save |
| A save from a newer version | Left untouched, with "Update the game to keep playing." [A] |
| The phone's date moves back 1–2 days | No new Today's special until the date passes the last one seen |
| The phone's date moves back more than 2 days | A clock correction: Today's special resets to today (DR26) |
| The voice changes mid-game | Every line on screen changes at once, the one being read too; nothing else in the game changes (*Phase 22; doc check 10: it said only the next line*) |
| Start over vs the Drive backup | The phone is wiped at once; Android replaces the Drive copy at its next backup |
| The game is restored on a new phone | Saves and settings return. Once ads exist, age and consent are asked again |
| Text size vs line length | Lines wrap; nothing is cut off [A] |
| *Later:* an ad fails or is closed early | No reward and nothing lost — the game saved before the ad |
| *Later:* consent is withdrawn mid-session | Ad requests stop at once |
| *Later:* a purchase is pending | "Payment pending"; nothing is granted until it's paid |
| *Later:* a purchase is refunded | The item is re-locked at the next launch |

### 7.8 Who can see what

| Who | Sees | Never sees |
|---|---|---|
| The player | Their whole game: mood, patience and the reason each round; the exact walk-away price after a deal; every rival's estimate after an auction | The walk-away price during a haggle or after a walk-away; rivals' estimates before the hammer; whether an item is fake, except through clues |
| Rivals (game characters) | The peek, and their own budget | The hidden part of a lot; the player's cash [A] |
| Customers (game characters) | The offers on the table; the player's reputation | What the player paid |
| Other people | Only what a player chooses to send them (a deal card, stats, a report) | Anything else — there is no multiplayer |
| The owner | Play Console totals (installs, ratings, reviews, Android vitals); the reports and stats players choose to send; waitlist emails | Any player's save, progress or Drive backup; anything about a player who sends nothing |
| Google | The Auto Backup copy in the player's own Drive, under the player's account; crash reports from players who share diagnostics. *Later:* what the ads SDK collects from consenting adults, and purchase orders | — |

### 7.9 What is irreversible

| What | Why it's final | The guard |
|---|---|---|
| A closed deal | Deals are final in a bazaar | The verdict teaches instead |
| A bid | Bids are final | — |
| Scrapping | The item is sold | One confirmation, listing the items and the total |
| A tier-up | There's no going down | A tap at day end |
| Taking the loan | It's repaid from sales | The amount and the repayment share are shown before accepting |
| A reputation change | Only fair deals raise it again | Always shown with its reason |
| Start over | Everything on the phone is deleted | Two confirmations |
| *Later:* a completed purchase | Refunds go through Google Play | — |
| The app ID `io.github.rameshkumark24.bazaarboss` | A Play app ID can never change | — |
| Every save format ever released | Old saves must load forever | A migration test for every save version |
| Play App Signing, once on | It can't be switched off | The upload key is backed up (CR11) |
| *Later:* the owner's address on Play once purchases ship | Once shown, it's public | Accepted (H5-12) |

### 7.10 What must never happen twice

| Thing | Rule |
|---|---|
| Applying a deal | Cash, stock, kanakku and stats change once per deal, even across a crash |
| Paying for a won lot | Once |
| Periyappa's starting gift | Once per game (until Start over) |
| Today's special | Once per calendar day |
| The tier-up celebration | Once per tier |
| A result owed to the player (a deal, an auction, a Lesson, the tier-up) | Shown once, and shown again after a restart if it was never dismissed |
| The found counter | +1 per kind of item, once |
| "Last price?" | Once per haggle [A] |
| A call-back after a walk-away | Once per haggle [A] |
| The welcome-back starter lot | Once per return [A]; a second never comes while one still waits (*Phase 20a*) |
| First-time hints | Once each [A] |
| The waitlist email | One email to the list — the launch, or the news that the game won't launch — then the list is deleted |
| *Later:* an ad reward | Once per completed ad |
| *Later:* reopening a haggle | Once per customer |
| *Later:* the consent question | Once per notice version (and again after Start over) |
| *Later:* the age screen | Once (and again after Start over); "minor" can be re-checked once a year |
| *Later:* a purchase grant, and its acknowledgement | Once each |
| *Later:* the review prompt | Once, ever |

### 7.11 When ads and purchases arrive — rules decided now
- **DR30 · Ads only for consenting adults.** The ads SDK starts only when all three are true:
  - the age screen said adult
  - consent was given
  - that consent matches the current notice version

  Otherwise it never starts. For players under 18, or who didn't answer, ad offers become one free "Periyappa's tip" a day, and nothing in the game is locked.
- **DR31 · Every ad is one the player taps.**
  - Rewarded ads only — no full-screen ads.
  - Skipping one costs nothing.
  - Never at launch, at a customer's arrival, at an auction's start, or on the kanakku.
- **DR32 · A reward only for a completed ad, and only once.** The game saves before every ad. A failed, closed or interrupted ad grants nothing and costs nothing.
- **DR33 · At most 12 rewarded ads a day.** The count survives clock changes and resets the next day.
- **DR34 · Withdrawing consent stops ad requests at once,** and the SDK doesn't start at the next launch. A new notice version asks again.
- **DR35 · Age and consent records never leave the phone** and are never backed up. A restored or new phone asks again.
- **DR36 · Purchases are cosmetic only.**
  - Granting any product never changes cash, stock, reputation or progress.
  - Nothing sold converts to in-game cash.
  - There is no paid randomness.
- **DR37 · Prices come from Google Play.** They're shown as Play gives them, never written into the game.
- **DR38 · Grant only what's paid.**
  - A pending payment (UPI, for example) shows "payment pending" and grants nothing until it's paid.
  - Every purchase is acknowledged within 3 days.
  - Purchases are restored at launch and from Settings.
  - Refunded items are re-locked at the next launch.
- **DR39 · Notifications:**
  - no more than one a day
  - only for something the player started
  - never about ads or purchases
  - scheduled on the phone, with no push service
  - never posted while the game is open — an in-game banner instead
  - a tap never interrupts a haggle or an auction (APP-FLOW.md §1.6)

---

## 8. Compliance requirements

These are product requirements. The legal reasoning and sources are in RESEARCH.md (the L- and X-numbers). This is not legal advice. Where a professional is needed, the item says when.

### 8.1 Always, in every version
- **CR1 · A social game, never a money game** (Online Gaming Act 2025):
  - no stakes, entry fees, prizes, cash-out, or trading for money
  - in-game cash never sold or converted
  - no paid randomness
  - never claim to be "approved", "registered" or "certified"

  *(L-1, X1, X2)*
- **CR2 · Nothing looks or sounds like gambling.**
  - No slots, roulette or casino visuals; the reveal is a gunny bag.
  - Banned words are blocked in every voice.
  - Play's content-rating questionnaire is answered honestly: bidding is not wagering.

  *(X5; RESEARCH §3 #7)*
- **CR3 · Audience 18+ on Play.**
  - Restrict Minor Access stays off.
  - Content stays teen-suitable.
  - The listing and the icon face adults — no toddler styling.

  *(L-3)*
- **CR4 · Content and IP.** The content rules in DR24. Every line gets a human read, and the Hinglish lines get a native read before the closed test. *(L-12)*
- **CR5 · No dark patterns** (India's Dark Patterns Guidelines 2023). None of the 13: false urgency, basket sneaking, confirm shaming, forced action, subscription trap, interface interference, bait and switch, drip pricing, disguised advertisement, nagging, trick question, SaaS billing, rogue malware. *(L-9)*
- **CR6 · Assets and licences.**
  - Assets are CC0, CC BY with credit, OFL, Apache-2.0 (the Material Symbols icons), or made by the owner. Every asset and its licence is listed in DESIGN.md §8.
  - Music is CC0 only.
  - No GPL or AGPL code in the shipped game.
  - Credits & licences lists every notice the licences require.

  *(L-11)*
- **CR7 · The store listing:**
  - The title is 30 characters at most ("Bazaar Boss: Haggle Tycoon" is 26).
  - Keywords appear in natural sentences.
  - No "#1" or "best", and no emoji in the title.
  - Screenshots show only what the build has.
  - It promises "no forced ads", never "no ads".
  - It never says "earn", "win cash", "approved" or "registered".

  *(RESEARCH §3 #5; H4-17)*
- **CR8 · Honest marketing.**
  - Testers and friends never post reviews posing as ordinary players.
  - Rewards are never traded for ratings.
  - Paid influencer posts are labelled "advertisement", "sponsored", "collaboration" or "paid promotion".

  *(L-9)*
- **CR9 · Play's technical gates at every submission:**
  - the target API level Play requires (API 36 today)
  - compatibility with 16 KB memory pages
  - back working on Android 16 in both navigation modes

  *(RESEARCH §0 #8; R8, R17)*
- **CR10 · India only**, until RESEARCH L-13 is re-run for a new country.
- **CR11 · Accounts and keys.**
  - 2-step verification on the Google account (Play Console, AdMob, the form) and on GitHub.
  - Play App Signing on.
  - The upload key in a password manager, plus an offline copy.
  - Keystores never in git.

  *(H2-12)*
- **CR12 · Contact and requests.**
  - One contact email for the game, used on Play, on the waitlist page and in the policy. **Decided 2026-11-25: the owner's own Gmail**, not a separate one. It's public on those pages, and from Phase 7 it's built into every release (TRD §6.1), so changing it after that takes a release.
  - Removals within 7 days.
  - A private requests log: date in, acknowledged, done. Entries are kept 12 months after closing.
  - DPDP replies within 90 days, from 13 May 2027.

  *(H2-10, H2-11, L-2)*

### 8.2 v1 — before the first tester
- **CR13 · v1 sends nothing.**
  - No internet permission.
  - The only device permission is vibration. AndroidX also adds an app-private permission for its own receivers; it grants no access to anything (TRD TD-24).
  - No SDK that sends data.
  - A build that asks for any permission off the allowlist must not ship.

  *(H1-4, H2-8, L-4)*
- **CR14 · Play's Data safety form says "No data collected or shared",** and the advertising-ID declaration says "No". *(L-4)*
- **CR15 · A privacy policy before the closed test.**
  - It lives at a public URL on GitHub Pages, linked from Settings and from Play Console.
  - It is written only from the data table (§8.5).
  - It says:
    - who the developer is, and the contact email
    - that the game collects no personal data, and has no ads, analytics or accounts
    - that saves stay on the phone, and Android may back them up to the player's own Google Drive, which we can't access
    - that shares go only where the player sends them
    - what happens to emails and messages we receive, and that they're kept for 12 months
    - that the game is not designed for children
    - its effective date, and how changes are announced

  *Decided by the owner 2026-12-07 (Phase 7):* the policy and the short terms name the developer as **Rameshkumar Kannan**, with the contact email of CR12. *(L-14, H2-1)*
- **CR16 · Auto Backup carries saves and settings only,** within Android's 25 MB, and the policy mentions it. *(H1-10)*
- **CR17 · The closed test.**
  - At least 12 of the 14 testers stay opted in for 14 days in a row.
  - Feedback is logged by tester number, not name.
  - Testers are never pushed to review.

  *(RESEARCH §3 #1, H3)*
- **CR18 · Release blockers.** No release while any of these is true:
  - Hinglish lines haven't had a native read
  - the Data safety form doesn't match the build
  - a tester build contains a real ad

  *(H5)*

### 8.3 At Milestone 4 — ads, all in the same release as the ads SDK (only if installs pass about 3,000 a month, Q19)
- **CR19 · The age screen.**
  - A neutral year-of-birth screen: nothing pre-filled, and no hint of the age needed.
  - One neutral line says why: **"Ads need an age check first."** It never mentions the age that counts [A — ADV-1 checks the wording].
  - It appears at the first tap on an ad offer, never at launch.
  - It keeps only adult/minor and the date — never the year.
  - "Minor" can be re-checked once a year in Settings.

  *(L-2, L-3, H1-5)*
- **CR20 · Consent** (DPDP s.6):
  - For adults only: a plain notice saying what Google collects, and why.
  - Buttons *Allow & watch* / *Not now*; nothing pre-ticked.
  - The record (choice, date, notice version) stays on the phone and is never backed up.
  - Withdrawal is in Settings → Ads & privacy and is as easy as giving consent.

  *(L-2, H2-2)*
- **CR21 · Notice languages:** English in the app; Tamil and Hindi as web pages on GitHub Pages. *(L-2; accepted gap H5-8)*
- **CR22 · Rewarded ads only.** No interstitials, and placements only where DR31 allows. *(L-5)*
- **CR23 · AdMob controls.**
  - Set in the AdMob console as well as in code: gambling, real-money-game and loan ads blocked; maximum ad content rating "T".
  - No mediation.
  - Players' "bad ad" reports are checked in AdMob's ad review center within a week.

  *(L-6, H1-7)*
- **CR24 · Test ads in every build that isn't a release build.** The real ad unit IDs are never in git, and testers are told in writing never to tap real ads. *(L-6, H4-4)*
- **CR25 · Disclosures, in the same release:**
  - the privacy policy's next version (*it said v2: that number goes to the one that names crash notes, Phase 30; doc check 12*): Google Mobile Ads data, Google as a recipient, the age screen, consent and withdrawal, DPDP rights with a 90-day reply, a contact person
  - the Data safety form declares the Google Mobile Ads row
  - the advertising-ID declaration becomes "Yes"
  - app-ads.txt on GitHub Pages, with the developer website named in the listing
  - the permission allowlist extended with internet, network state and ad ID

  *(L-4, L-14, RESEARCH §3 #3)*
- **CR26 · DPDP duties from 13/14 May 2027:**
  - a published contact person
  - access, correction and erasure rights
  - grievances answered within 90 days
  - the complaint route to the Data Protection Board

  **ADVICE (ADV-1):** a privacy lawyer checks the age screen, our role alongside Google and the notice wording — by 13 May 2027 if ads are live by then, otherwise before ads go live. *(L-2)*
- **CR27 · EEA/UK:** Google's consent form (UMP) only if the game is ever distributed there. *(L-13)*

### 8.4 At purchases
- **CR28 · Preconditions:**
  - G3 passed (Q19)
  - **ADVICE (ADV-2):** a CA's answer on GST, paid once before the first sale (Q19)
  - **ADVICE (ADV-3):** a lawyer confirms our e-commerce seller status and the grievance details
  - live terms, refund policy, grievance page and in-game Help entry

  Google may then show the owner's home address on Play (accepted, H5-12). *(L-8, L-9, L-10)*
- **CR29 · Google Play Billing only,** with no steering to other ways to pay. The Billing Library version Play requires (8 or later today). Enrolled in the 15% service-fee tier. *(L-7)*
- **CR30 · The billing rules in DR37 and DR38.** *(L-7)*
- **CR31 · Cosmetic only (DR36).** Play Console's product list must equal the cosmetic list. There is no paid randomness, so there are no odds to publish. *(L-1, L-7)*
- **CR32 · Grievances.** A grievance officer, with name, designation and contact details. Complaints acknowledged within 48 hours and resolved within a month. The refund policy is honoured. *(L-9)*
- **CR33 · The permission allowlist adds billing.** *(H2-8)*

### 8.5 THE DATA TABLE

This is the live copy. The copy in IDEA.md → Hardening H3 is frozen as of 2026-11-24.
- **The privacy policy and Play's Data safety form are written from this table and nothing else.**
- A new SDK, field or form changes this table first, with a dated line in the [change log](#change-log). The policy and the form follow in the same release.

**SDKs in the app**
- **v1:** libGDX and AndroidX, with the small libraries AndroidX brings (Kotlin's among them): 28 in all, none of which sends anything. `content/licences/credits.json` credits every one, and the build fails on one it doesn't (*Phase 22; doc check 10*).
- **Ads:** adds the Google Mobile Ads SDK.
- **Purchases:** adds the Google Play Billing Library.
- **Never:** no analytics, crash, attribution or mediation SDK.

| What | Why | Kept where | Who else receives it | How long | Allowed by | On Play's Data safety form |
|---|---|---|---|---|---|---|
| **Now — the waitlist and the owner's inbox** | | | | | | |
| Email address | Send one email: the launch, or the news that it won't launch | Google Forms, in the owner's own Google account (decided 2026-11-25) | Google (runs Forms) | Deleted within 30 days of that email; removed on request within 7 days | Consent — submitted for that purpose | — (a web form, not the app) |
| Preferred voice (optional) | Choose which voice to polish first | Same | Google | Same | Consent | — |
| "I'm 18 or older" tick | Keep children's emails off the list | Same | Google | Same | Consent | — |
| Visitors' IP address and browser details | Serve the page and the form; security | GitHub's and Google's servers; we never see them | GitHub (hosts the page and logs IPs "for security purposes"); Google (Forms) | Their own retention | Their terms | — |
| Requests log: who asked (email), what, when, what was done | Keep the promises (7 days; 48 h / 1 month; DPDP 90 days) and show they were kept | A private Google Sheet | Google | 12 months after closing | Legal duty | — |
| **v1 — the game** | | | | | | |
| Game progress: cash, stock (each item's clues found so far), reputation, day (each deal with the item's market price as it was made, and whether it was a fake the player had found out; the morning's auction: its lot, the bids, and the rivals' budgets and estimates, *Phase 17*; a won lot's items as they come out of the bag, *Phase 18*; in the evening, the finished day's deals and which fakes their buyers found out, and tomorrow's teaser, *Phase 19*; whether a cheap-seller day is on or set for tomorrow, *Phase 20*; a welcome-back lot waiting to be taken, *Phase 20a*), Periyappa's loan and what each sale paid back of it (*Phase 20*), stats, when this game began (its faces are drawn from that number too, *Phase 20a; named by doc check 9*), the kinds of item found (*Phase 15*), the goal bar's progress, the hints already dismissed, each regular's last deal (the item, its price, which way it went, and whether it was a fake), and the calendar days of the last special claimed and the latest date seen (*Phase 20a*) | Play and resume | The phone, plus 2 local backups, and any copy that couldn't be read, kept in `broken/` for a report (*Phase 13*) | Android Auto Backup copies it to the player's own Google Drive; we can't read it | On the phone, until Start over or uninstall. A backup already made outlives both: it's the player's, in their Drive | The game needs it | No — it stays on the device |
| Launch markers: whether a load was under way, and whether it was the save's second try (*Phase 23*); and whether this install has seen its save (*Phase 13*) | Recover from a crash while loading (SV-6); greet a save restored onto a new phone, once | The phone only; the one that says this install has seen its save, in a folder Android never backs up | Nobody | The load's: until that load ends, or Start over. The install's: until uninstall | Contract | No: nothing about the player |
| Crash notes: the last three, each with the time, the app's, the save's and Android's version numbers, and the error's stack trace. No IDs, and no phone model (*Phase 25*) | Let a player who writes to us send what went wrong (F19) | The phone only; Android never backs them up. One leaves only inside a report the player sends, once they've ticked it | Nobody | Until three newer ones, Start over or uninstall | Contract | No: on the phone |
| Settings: voice, and whether one was ever chosen; sound, vibration, text size (*Phase 22*); whether the genie shows (*Phase 30d*) | Play and resume | The phone | Android Auto Backup copies it to the player's own Google Drive; we can't read it | Until Start over or uninstall | The game needs it | No — it stays on the device |
| Deal card image; Share my stats text | The player chooses to share | Leaves only through Android's share sheet. The image waits in the app's cache, and goes at the first launch more than an hour later (*Phase 21*), or at Start over (*Phase 25*) | Whoever the player sends it to | Not ours | The player's own action | No — user-initiated |
| Report or support email: the sender's address and what they write; the reason they picked; the app's, the save's and Android's versions; the line, if they reported one; what the load found wrong, if they lost progress; and a crash note, only if they ticked it. They read all of it before it goes (*Phase 25; spelled out by doc check 12*) | Reply and fix | The contact mailbox: the owner's own Gmail (CR12) | Google (Gmail) | 12 months after the last message | Sent voluntarily for that purpose (DPDP s.7(a)) | No — sent from the player's own email app |
| Closed testers' email addresses | Run the closed test | Play Console's tester list | Google | Removed after the production launch | They agreed to test | — |
| Crash and freeze reports | Fix crashes | Play Console (Android vitals) | Google, which collects them through Android from players who allow usage & diagnostics | Google's retention | Google's own collection | No. *Confirmed 2026-12-10 (Q16):* Google's guidance defines collecting as transmitting data off the device from the app, and the game has no internet permission, so it transmits nothing. The form was submitted as "No data collected or shared" |
| **Ads (Milestone 4)** | | | | | | |
| Adult/minor and the date asked — never the birth year | Keep ads away from under-18s | The phone; never backed up | Nobody | Until Start over or uninstall | The game needs it to obey the law | No — on the device |
| Ad consent: choice, date, notice version | Ads only with consent; proof on the phone | The phone; never backed up | Nobody | Replaced at each change; until Start over or uninstall | Same | No — on the device |
| Rewarded ads watched today | The 12-a-day cap | The phone | Nobody | Reset daily | The game needs it | No |
| What the Google Mobile Ads SDK collects and shares automatically: IP address (approximate location); product interactions (launches, taps, video views); diagnostics (launch time, hang rate, energy use); advertising ID, app set ID and, where applicable, identifiers of accounts signed in on the device. Encrypted in transit | Pay for the game with ads players choose | Google's servers | **Google (AdMob)** — no mediation, no other network | Google's retention | **Consent, adults only** (CR19, CR20) | **Yes — collected and shared**, for advertising, analytics and fraud prevention, from Google's own mapping, in the same release as the SDK |
| **Purchases** | | | | | | |
| Order number, item, price, date | Deliver, restore and refund | Google Play (the owner sees orders in Play Console). The app keeps only which items are owned | Google Play | Google's records; owned items until uninstall | The contract — the player buys | Whatever Play's guidance requires at that release [Q18] |

**What the forms say, from this table**
- **Privacy policy, version 2** (live since 2027-01-01, before the closed test): the waitlist rows and the v1 rows, as listed in CR15, with crash notes and problem reports named. Version 1, which left them out, keeps its own address (*final check, 2027-01-02*).
- **Data safety, v1:** "No data collected or shared". The ad-ID declaration says "No".
- **At ads:** a new version of the privacy policy adds the ads rows. Data safety declares the Google Mobile Ads row, and the ad-ID declaration becomes "Yes" — in the same release as the SDK.

**Never collected** (cut in Hardening H3; adding any of these means redoing this table first):
- names, phone numbers or cities
- a Google sign-in on the waitlist form
- the birth year
- an analytics SDK or install IDs
- a crash-reporting SDK
- player or shop names, or any free text
- push-notification tokens
- remote content requests
- the Play Games player ID
- purchase tokens after use
- other ad networks
- testers' names in the feedback log
- location, contacts, files, camera or microphone

---

## 9. Vocabulary

Pick one word and never drift.
- Menu labels and game terms are exact, in every voice.
- Characters' dialogue may use natural bazaar wording (a Tanglish seller may say "duplicate" for a fake), but never a word from the Never lists below.

| Say | Meaning | Not |
|---|---|---|
| **Bazaar Boss: Haggle Tycoon** (store title, 26 characters); **Bazaar Boss** for short | The game | — |
| **haggle** | One negotiation with one customer over one item, from the first price to a deal or a walk-away | negotiation, bargain session, battle |
| **round** | One offer and the reply to it | turn, move |
| **offer** | A price the player names in a haggle | bid (bids are for auctions only) |
| **counter** | The customer's reply price | — |
| **deal** | A price both sides agreed; the haggle ends | win, trade |
| **Walk away** | Ending a haggle without a deal — the player's button, and what a customer does | quit, cancel, leave, fold |
| **walk-away price** | The hidden price a customer won't go past. A docs word; players meet it only in the verdict | reservation price (IDEA's old word), secret price, max/min price |
| **verdict** | The one line after a deal, on what was left on the table | score, grade, rating |
| **Lesson** | The one line after a walk-away or a loss | fail, game over |
| **Last price?** | The quick button asking for a firm price | final offer, best price |
| **mood** · **patience** | How the customer feels (a face plus a word) · how many more rounds they'll take | anger meter · timer, energy |
| **customer** | Anyone who comes to the stall to deal. Say **walk-in seller** when they're selling to you | NPC, client, visitor |
| **personality** | Tough bargainer · emotional seller · rushed buyer · collector · con artist | class |
| **customer type** | One of the 8 characters built on a personality | — |
| **regular** | One of the 2–3 customers who come back and remember you | recurring NPC |
| **rival** | A game dealer bidding against you at an auction | opponent, bot, enemy |
| **kabadi auction** · **auction** | The morning auction | sale, bidding war |
| **lot** | What an auction sells as one | mystery box, crate, chest, loot, pack, bundle |
| **peek** | The 10-second partial look at a lot | preview, scan, x-ray |
| **bid** | A price in an auction | bet, wager, stake |
| **reveal** | Emptying the gunny bag, item by item | unboxing, opening, spin, draw |
| **Sort** | The list after the reveal, where items are kept (the default) or scrapped | — |
| **scrap** | Selling junk at once, at its fixed scrap price | trash, destroy, delete |
| **item** · **condition** · **rarity** | A thing you can own · its state · how rare it is | product, card, loot |
| **inspect** · **clue** | Look closer · what looking finds | scan, appraise |
| **fake** · **genuine** | — | duplicate, counterfeit, original |
| **godown** | Where your items are kept | inventory, storage, bag, warehouse |
| **display** | The stall's slots that customers buy from | shelf, showcase |
| **stall → shop → showroom → gallery** | The tiers (gallery = antique gallery) | level, rank, store |
| **tier** | One step on that ladder | level |
| **day** | One in-game market day. Say **calendar day** for the real date | round, level, session |
| **kanakku** | The day-end accounts screen | ledger, report, summary |
| **Today's special** | One special lot or visitor per calendar day | daily reward, daily bonus, login bonus |
| **Tomorrow: …** | The teaser line at day end | — |
| **next goal** | The bar on the stall | quest, mission, objective |
| **reputation** | The one trust meter | karma, rating, honour, stars |
| **cash** (₹ with the coin icon) | The one in-game currency | coins, gold, gems, points, bucks, money or rupees on their own |
| **Game money. No real money.** | The exact line on the deal card | — |
| **Periyappa** | The uncle behind the starting gift, the loan and, later, the tip. Same name in every voice [A] | uncle, bank, lender |
| **loan** | Periyappa's interest-free help | credit, debt, EMI |
| **Periyappa can help** | The stall's button while the player is broke | Get cash, Borrow |
| **deal card** | The share image | brag card, receipt, certificate |
| **voice** | English / Tanglish / Hinglish | language (for this setting) |
| **Share my stats** · **Report a problem** · **Report this line** · **Start over** | Exact Settings labels | Feedback, Reset, Delete account, Contact us |
| **no forced ads** | The store promise | no ads, ad-free |
| *Later:* **Watch an ad** | On every button that plays an ad | free, bonus, gift, claim |
| *Later:* **Periyappa's tip** | The daily alternative to ads for players under 18 or of unknown age | — |
| *Later:* **Ads & privacy** · **Your data** | Settings pages | privacy center |
| *Later:* **Dealer Pack** · **theme** | Cosmetic purchases | starter pack, booster, premium, VIP |
| *Later:* **payment pending** | A purchase waiting on UPI or similar | processing |

**Never, anywhere — including characters' dialogue, in every voice.** The validator blocks these; its banned-word list carries the Tanglish and Hinglish equivalents too (e.g. satta, juaa, soodhattam).
- **Gambling:** bet, wager, stake, gamble, casino, jackpot, slot, spin, lucky draw, lottery, odds, loot box, mystery box.
- **Real names:** any real brand, shop, film, celebrity, real person or deity.

**Never in menus, buttons, offers, notices, the store listing or marketing.** Dialogue is excused here: a rushed buyer may say they're in a hurry.
- **Money games:** earn money, earn cash, win cash, cash out, withdraw, redeem, prize, payout, reward money, and "real money" anywhere except "Game money. No real money.".
- **Claims:** approved, registered, certified, government-approved, licensed, official.
- **About ads:** "no ads" and "ad-free" — the promise is "no forced ads".
- **Pressure:** hurry, only today, last chance, limited time, don't miss out, streak, "you'll lose…".
- **Guilt:** any button in the style of "No thanks, I like losing money".

**Never in the store listing:**
- "#1", "best" or "top" as claims about the game ("Best deal ever" inside the game is fine).
- Emoji in the title.
- "For kids", "children" or "family game" — the audience is 18+.

---

## 10. Open questions

None of these is settled anywhere. Each carries a **recommendation** — my suggested answer, not a decision. A question stays open until the owner accepts or changes the recommendation. Then the answer moves into the right section, with a line in the change log.

**Product decisions still open**

| # | Question | Decide by | Recommended |
|---|---|---|---|
| Q1 | **The waitlist test's result** — go at ≥ 1,600 sign-ups, stop below 370, and between them build only to G1 (§12.1) | Day 7 of the test. **Decided 2026-11-25, by the owner: it no longer blocks the start.** The build starts before day 7 | **Closed 2026-12-14, by the owner: the test is skipped** (§12.1). No clip or count. G1 has been played, and the owner goes on after one rework (§12.3) |
| Q2 | **Who reads the Hinglish lines as a native speaker?** Also ask that reader whether "kanakku" should read "hisaab" in Hinglish, and whether "Periyappa" works there | Before the closed test. It's a release blocker | Ask a native Hindi speaker among your 14 testers to read the Hinglish column, and the Hinglish words in `content/banned/never.txt`, adding or removing words (about 2 hours; CL-4).<br>• Keep "kanakku" as the screen's name in every voice, and let Hinglish dialogue say "hisaab".<br>• Keep "Periyappa": he's the Coimbatore uncle, and Coimbatore is the setting.<br>• If nobody has read it in time, open the closed test with English and Tanglish only and add Hinglish in an update. Never ship it unread<br>**Closed 2027-01-01, on the owner's word:** a native speaker has read the lines and wants no changes. "Kanakku" and "Periyappa" stay |
| Q3 | **Closed-test reminders vs Check 1.** Play's production-access review favours an engaged closed test, and RESEARCH suggests a daily nudge. But Check 1 counts testers who play on day 7 "with nobody reminding them". Decide what reminders may say (for example, "stay opted in" only), or measure Check 1 only on testers who got none | Before the closed test | Send testers three messages only:<br>• day 0: welcome, and how to report<br>• day 8: "please send Share my stats"<br>• day 14: thanks<br><br>Never ask them to play. If a tester goes quiet, check only that they're still opted in. Check 1 then counts every tester honestly |
| Q4 | ~~What inspecting costs, and how sure a clue is~~ | **Decided 2026-12-15, by the owner, as recommended** (Phase 15) | Each Inspect tap reveals one clue.<br>• Mid-haggle, each tap costs the customer one point of patience. In your own godown it's free.<br>• Clues are certain: a "wrong" clue proves a fake.<br>• A fake has at least one wrong clue among its 2–3, but not always the first.<br><br>So full inspection is possible but costs patience, and the rushed seller and the con artist pull you opposite ways. Confirm it in the haggle lab |
| Q5 | ~~Selling a fake you didn't know was fake~~ | **Decided 2026-12-15, by the owner, as recommended**; built in Phase 19, with the kanakku's Lessons | Yes, a small drop — a third of the penalty for a knowing sale — shown at day end as a Lesson ("A buyer found out the lamp was fake"). It keeps inspection worth doing after you buy, without treating an honest mistake like fraud |
| Q6 | ~~What the next-goal bar counts~~ | **Decided 2026-11-24** | Profit earned since the last tier; the upgrade costs no cash once the bar is full; Periyappa's gift is a 20% head start. Now in F7 |
| Q7 | ~~What a v1 player meets after the shop~~ | **Decided 2026-12-22, by the owner, as recommended** (Phase 19); now in F7 | From the moment the shop opens, show the showroom as "Coming in an update" — never as a bar that fills to nothing. Make the next goal "Find all 40 items" (the found counter), which v1 can deliver. Once all 40 are found, keep a standing goal — "Beat your best deal (₹X)" — and say plainly that more of the bazaar arrives in updates (APP-FLOW.md §4). Don't build showroom content for v1 |
| Q8 | ~~Throw-ins and bohni in v1?~~ | **Decided 2026-12-01, by the owner** | Bohni in v1: one engine rule (a seller's first sale of the day comes a little cheaper, "for luck") and a few lines. Now in F2. Throw-ins after G1, because they need two-item deals on the haggle screen |
| Q9 | **The economy numbers** are set in tuning against the 30–45-minute pacing target, using the simulator. None is decided yet, so don't treat a placeholder as a decision:<br>• starting cash<br>• item, scrap and tier prices<br>• patience per personality<br>• what counts as broke<br>• loan size and repayment share<br>• display slots and any godown limit<br>• the welcome-back gap | M1–M3 tuning | *Settled in the simulator, 2026-12-31 (Phase 29): the starting cash is ₹3,000, and every other number keeps its value; TRD's tuning table says what each was judged by. The closed test (Check 3) still decides.* *Phase 20 set first values for "broke", the loan and its share, all still [A].* Keep the numbers out of this file. Tune them with the simulator in M1–M3 and record each in the TRD's tuning table. Fix two early, because they shape the code: a godown limit (start at 60 items) and the welcome-back gap (start at 3 calendar days) *Phase 20a built the gap at 3 calendar days, as recommended.* |
| Q10 | **Native-script Tamil and Hindi menus later** — still wanted, now that the voices are Tanglish and Hinglish? | Before any work on them | No — unless players ask for it in reviews after G3. Latin-script voices are the product, and native script needs a text renderer this engine doesn't have |
| Q19 | ~~Purchases before ads?~~ | **Decided 2026-11-25** | **Yes**, as recommended. Ship cosmetic purchases (F21) right after G3 passes. Build the ads (M4) only if installs pass about 3,000 a month. Pay once, before the first sale, for a CA's answer on GST (ADV-2) and a lawyer's on seller status (ADV-3): about ₹1,000–₹7,000 together [A], back within 1–9 months at G3's reach. This replaces the rule "a CA only once the game has made money". Purchases earn about 4× ads per install, and Play pays out monthly from ₹100 |
| Q20 | ~~The refund terms~~ | **Decided 2026-11-25** | As recommended. Google refunds within 48 hours. After that, ours: any reason within 30 days, by email with the order number; refunded through Play Console within 7 days, and re-locked. At any time, if an item doesn't work. Money goes back only through Google Play (MONETISATION.md §8) |

**Answers only the owner has**

| # | Question | Recommended |
|---|---|---|
| Q11 | Where are the idle engine and the Bus Mudhalali text code — and are they still wanted, given Latin-script voices? This is for the TRD; if the code doesn't arrive by M0, the save system and number formatting get written fresh (about 1–2 days) | Don't wait for it: write the save system and number formatting fresh in M0. If the code turns up, copy in only what's better, and never modify the originals. The Bus Mudhalali Indic text code isn't needed for Latin-script voices |
| Q12 | For how many weeks does ~5 hours a week hold? | Commit only to the weeks up to G1 (about 8), then decide the rest with G1's result. *After G1 (2026-12-14):* the owner goes on, to the rework and then M2 (§12.3) |
| Q13 | Can the owner draw (for art direction)? And is there a 2–3 GB RAM phone to test on? F20 needs one; borrowing is fine | No drawing needed: the look is built from shapes in code (IDEA D2). Borrow a 2–3 GB RAM phone before M2, when the auction and the reveal first run. *M2 is nearly built and none has been borrowed: the slow-phone checks have used `LowEnd_A9`, a virtual phone on a fast PC. BUILD-PLAN's Phase 29a needs a real one (doc check 11).* **Decided by the owner (2027-01-01):** none is borrowed. The 2 GB emulator and the owner's own phone stand in, and the closed test's players with cheap phones are asked if the game feels slow |
| Q14 | Which platform is the owner's social account on, and roughly how many followers? This moves one row of the reach estimate only | Post the test clip wherever you watch short video most (Reels or Shorts) — reach there comes from the platform more than from followers. Share the follower count only if you want the reach estimate redone |
| Q21 | The repository is public and has no licence file, so all rights are reserved: people may read the code, not reuse it. Is that what you want? (*The final check, 2027-01-02.*) | Yes, leave it. The game is meant to earn money, and an open licence would let anyone republish it. The README says so |
| Q15 | Before the first sale: whether the grievance page must publish a phone number (ADV-3). *The CA's half was settled by Q19: paid once, before the first sale, not after an ad payout (doc check 11)* | Ask the lawyer when you ask about seller status (ADV-3). If a number is required, decide then between your own number and a separate prepaid SIM |

**Facts to confirm at a set moment** (checks, not decisions)

| # | Check | When | Recommended |
|---|---|---|---|
| Q16 | That Play's content-rating questionnaire treats bidding as not gambling, and how Data safety treats Android-vitals crash reports | The first Play submission | Do both at the first internal-testing upload, before the closed test. Read the questionnaire's gambling definitions before answering. Follow Google's Data safety guidance on vitals data, and record the answer in §8.5. **Half answered 2026-12-10 (Phase 7):** Data safety is "No data collected or shared" (§8.5). The questionnaire asks "Does the game contain gambling, simulations of casino gambling/bingo or gambling themes?" For the haggle-only build the answer was No. **Open until the closed test's upload (Phase 30a):** the questionnaire is taken again now the auction exists. *Decided by the owner (2027-01-01):* the answer is No, by CR2's reading that bidding is not wagering, once Play's wording has been read. If it names auctions, mystery items or random rewards, it's asked first |
| Q17 | Whether AdMob's console can block "Gambling & betting" and loan ads, and offers frequency capping on rewarded units; and that Play labels the listing "Contains ads" | Milestone 4 | Do it the day the AdMob account is created (Milestone 4, slice 1): set the blocks and the "T" rating, try frequency capping on the rewarded unit, and save screenshots to the release checklist |
| Q18 | What Play's Data safety requires for purchase order data | Purchases | Check Play's Data safety guidance for Play Billing in the purchases slice, and update §8.5 before the form |

---

## 11. Accepted risks

These were decided in IDEA.md → Hardening H5. They stay decisions: reopen one only by changing it here.

**For v1**

| ID | The risk we live with | Why — and what the safe option would cost |
|---|---|---|
| H5-1 | Cheating in your own game: edited saves, clock changes, modified APKs | There's no server of ours, and tampering only changes the cheater's own single-player game. A server to stop it would cost money every month and need accounts — the opposite of the product |
| H5-2 | Auto Backup copies saves to the player's Google Drive | It's Android's feature, under the player's Google account, and we can't reach the copy. Turning it off would lose progress on a new phone — a top complaint in this genre |
| H5-3 | Fewer crash reports, with no crash SDK | Android vitals covers players who share diagnostics, and the crash note covers players who report. A crash SDK would put data collection on the Play form |
| H5-4 | Google holds the waitlist (Forms) and, with Gmail, the support inbox | There's no free alternative without our own server. The page says so |
| H5-5 | One Play account and one upload key are the only way to ship updates | 2-step verification and key backups reduce the risk, and Play App Signing lets Google reset a lost upload key. A second store (Indus Appstore) waits until there's something to protect |

**When ads and purchases arrive**

| ID | The risk we live with | Why — and what the safe option would cost |
|---|---|---|
| H5-6 | A minor lies at the age screen and gets ads | Real age checks need ID documents: they cost money and collect far more sensitive data. Restrict Minor Access would block every account Google thinks is a teen, and reach is what the business case hangs on. A neutral screen is the standard; ADV-1 confirms it's enough by May 2027 |
| H5-7 | Consent proof lives only on the player's phone | Sending consent records to a server needs a server and an install ID — more data about every player, not less. We can show the design, the code and every dated notice version. ADV-1 checks |
| H5-8 | The ads notice exists only in English, Tamil and Hindi | DPDP lets a player ask for a notice in any of the 22 scheduled languages, and translating all 22 costs money we don't have. ADV-1 checks |
| H5-9 | A gambling, loan or real-money-game ad slips past AdMob's categories | Blocking is Google's job; we add player reports and a weekly review. The only sure fix is no ads, which ends the money |
| H5-10 | Invalid traffic (bots, modified apps) gets the AdMob account suspended | The daily cap, rewards only for completed ads, and test ads for testers lower the risk; Google's filters do the rest |
| H5-11 | Cracked apps unlock cosmetics without paying | Checking purchases on a server means our own server, 2–3 build slices and a Google service-account key to guard. That would protect only buyers who'd crack the game rather than pay — a slice of a likely ~₹300 a month |
| H5-12 | The owner's home address on the Play listing, once purchases ship | The owner's decision, 2026-11-24. A business address costs money |
| H5-13 | ~~Purchases may wait a long time~~ | **Superseded 2026-11-25 (Q19):** purchases no longer wait for ad money. They follow G3, with the CA and the lawyer paid once from the owner's pocket |

**Not accepted — these block a release instead:** see CR18.

---

## 12. Success

### 12.1 The waitlist test

**Status (2026-12-14): skipped, by the owner's decision.** No clip was posted and no count will be taken, so the go or stop count below isn't measured. G1 has been played, and the owner goes on after one rework (§12.3); G2 and G3 are the next measures. The page and its form stay live as the launch waitlist, and removal requests go in the requests log (CR12).

*Before that,* **(2026-11-25): live, not counted yet.** The page is at https://rameshkumark24.github.io/bazaar-boss/ and its form is open. The seven days start with the first post. The build started before the count, by the owner's decision (Q1). Record the sign-up count and the date here when it's done:
- **Day 7 count:** count the Google Form's responses on day 7.
- **Each post's views:** note them from each platform's own numbers.
- **Count unique emails:** lower-case and trim them, record both the raw and the unique count, and decide on the unique one. A post whose sign-ups pass about 10% of its views is flagged as likely bots [A] (EDGE-CASES.md MS-1).

The Business verdict, word for word:

> **TEST FIRST — rests on ASSUMED numbers (reach, share who buy, ad engagement).** ₹10,000 a month in November 2027 needs ~10,350 installs a month from free channels — RARE, against a likely 402 — so run the one-week waitlist test (§7) before the build. Go at ≥ 1,600 sign-ups; stop below 370.

> - **Between 370 and 1,599:** build only to G1 (~5 weeks), then re-run this verdict with real tester retention.

**How to read the quotes:**
- "§7" means the Business verdict's own §7, in IDEA.md.
- "this verdict" means IDEA.md → Business verdict.
- "IDEA §7" (in §12.4) is where the gates in §12.3 come from.

### 12.2 v1 worked if any two of these hold, a month after v1 reaches real players

| Check | Passes when | How it's measured |
|---|---|---|
| **1. They come back without being pulled** | ≥ 7 of the 14 testers are still playing on day 7, with nobody reminding them (v1 has no notifications) | Each tester sends Share my stats on day 8. A last-played date at least 6 days after the first-played date counts as still playing. What counts as "reminding": Q3 |
| **2. Haggling is the reason** | Testers average ≥ 20 haggles per day played, and most can name a specific customer or deal unprompted | Share my stats: haggles ÷ days played, averaged across testers. A day-7 check-in asks one open question — "What do you remember from the game?" — logged by tester number. Count the testers who name a customer or a deal |
| **3. The pacing promise holds** | The median time to the shop tier is 30–45 minutes, within ±25% of the simulator's prediction | Share my stats: play time to the shop, for the testers who reached it. Compare the median with the simulator's prediction, which is written down before the test starts. **The prediction, written down on 2026-12-31 (Phase 29): 37 minutes.** ±25% of it is 28–46, so in practice the check passes at 30–45. It's `sim/reports/pace.csv`, and it doesn't change once testers have played (EDGE-CASES MS-5) |

**If stats are missing:** G2 is judged on the testers who sent Share my stats, if at least 10 of the 14 did. Below 10, the test runs one more week, and testers are asked once more (EDGE-CASES.md MS-2).

### 12.3 The gates

| Gate | When | Go if | Otherwise | Measured by |
|---|---|---|---|---|
| **G1** | After M1 — the haggle engine and the haggle lab | ≥ 3 of 5 people keep playing the haggle screen past 10 minutes unprompted, or ask to keep playing | Rework the haggle (at most 2 rounds), then stop | The owner watches 5 people play, with a stopwatch, and notes the minutes played and whether each asked to continue |
| **G2** | The end of the 14-day closed test | Checks 1 and 2 | Fix the top reason testers stopped, retest once, or stop | Share my stats, the day-7 check-in and the feedback log |
| **G3** | 30 days after the public release | ≥ 1,000 installs from free channels, and D7 retention ≥ 10% | Rethink acquisition or the hook before building more content | Play Console: installs in the first 30 days (there are no paid campaigns, so every install comes from a free channel), and its day-7 retention |

**G1, round 1 (2026-12-14): not passed.** The owner ran it on the G1 build (BUILD-PLAN Phase 12), with five players, P1–P5, no names in git:
- each stopped before 10 minutes, and none asked to keep playing: **0 of 5; the gate needs 3**
- their shared reaction, as the owner reported it: the haggle felt random and too easy, and on first play it wasn't clear what was happening or what came next; a game played once, then deleted
- exact minutes and each player's quote weren't recorded; the owner's own play (5 minutes) matched

**Decided by the owner (2026-12-14):** rework the haggle once (BUILD-PLAN Phase 12a), then go straight to M2, without a second G1; the owner judges the rework on the phone. The gate's own rule would run G1 again after each rework, up to two, then stop; the re-test is skipped by this decision, so the closed test (G2) is the next measure of whether people keep playing.

**The rework, judged by the owner (2026-12-14):** played fresh on the phone, the Phase 12a build "feels clear now, not random" (BUILD-PLAN Phase 12a, DONE WHEN 4). They didn't say whether it's still too easy; the bot tournament's DR11a is the evidence there until G2.

### 12.4 The stop rule — word for word from the Business verdict

> **If the test says go — DO IT, with this stop rule:**
> - **G1 ≈ 5 Jan 2027, G2 ≈ 15 Mar 2027, G3 ≈ 21 Apr 2027**, as set in IDEA §7.
>   - G3 is ≥ 1,000 installs in the first 30 days and D7 ≥ 10%.
> - **Money: ≥ 4,200 installs in June 2027** — on a straight line to 10,350 a month in November (10,350 × 3.3 ÷ 8.1) DERIVED.
>   - **Below that, stop building content** and leave the game up as it is.
>   - **Then check AdMob's balance.** If installs pass but the balance won't reach ₹9,293 by the end of July, your "money first" rule holds purchases past November. That's the moment to decide whether to pay a CA from your pocket — the only way purchases still make the bar.

How each part is measured:
- **June installs:** Play Console's install count for June 2027.
- **AdMob's balance:** read from AdMob's payments page at the end of July 2027.

*Since Q19 (2026-11-25), purchases don't wait for AdMob, so the AdMob-balance step applies only if ads ship.*

---

## Change log

| Date | Change |
|---|---|
| 2026-11-24 | Written from IDEA.md (including the USP changes, the Business verdict and the Hardening decisions), RESEARCH.md and COMPETITORS.md. This file becomes the source of truth, and the live data table moves here (§8.5). New in writing it:<br>• §7 writes down rules that IDEA implied but never stated; the ones that are real design choices are marked [A]<br>• Share my stats' contents, defined so the success checks can be measured (F18)<br>• open questions Q3–Q9, found while writing the rules |
| 2026-11-24 | Every open question in §10 now carries a recommendation. All of them stay open until the owner decides |
| 2026-11-24 | Applied the TRD's findings, as recommended:<br>• DR26, F6 and §7.7: a jump back of more than 2 days resets Today's special (a clock correction)<br>• §5: a Known limits entry — screen readers can't read the game<br>• Q6 decided: the goal bar counts profit earned since the last tier, and the upgrade costs no cash (F7, §6) |
| 2026-11-24 | Precision fix from the first build: F20 AC2 and CR13 name the app-private permission AndroidX adds (TRD TD-24). No product change |
| 2026-11-24 | From [APP-FLOW.md](APP-FLOW.md) — screens and flow:<br>• the first launch goes straight into the first haggle, with a patient first seller (F1, §6)<br>• quick buttons offer in one tap (F2)<br>• "Lot reveal & sort" is now two screens, Reveal and Sort (F5, §6)<br>• "Periyappa can help" on the stall while broke (F11, §6)<br>• the stall's three states; launch cards for a newer save (+ "Write to us"), an unreadable save, and a restore from backup (§6)<br>• Item detail merged into Inspect, and Collections into the Dealer's Guide (§6)<br>• back on every screen (§7.7)<br>• notifications never interrupt and are never posted while the game is open (DR39)<br>• Q7's recommendation adds a standing goal after all 40 items are found<br><br>The status bar now stays visible from the first frame (TRD TD-25) — no PRD text changed |
| 2026-11-24 | [DESIGN.md](DESIGN.md) written: direction A ("Dusk stall"), one fixed palette. On-screen text swept to its copy rules: no em dashes, e.g. "Annoyed. You barely moved.", and the one-sentence pitch, which store copy will reuse. The deal card's exact line is now **"Game money. No real money."** (F12, §9). CR6 adds Apache-2.0 for the icons |
| 2026-11-24 | APP-FLOW.md's three open recommendations, applied:<br>• new stock fills empty display slots automatically (F6 AC8, §6)<br>• the first hint says "All ₹ here is game money." (F1)<br>• the age screen opens with "Ads need an age check first.", wording to be checked by ADV-1 (CR19, §6) |
| 2026-11-25 | From [EDGE-CASES.md](EDGE-CASES.md) §5.1, as recommended:<br>• quick buttons always favour the player: −10%/−25% when buying, +10%/+25% when selling (§3, F2)<br>• only haggled sales fill the goal bar, and no seller's walk-away price is below scrap value (F7, DR9)<br>• no bidding while leading (DR17); leaving the special's auction says so (DR18)<br>• a soft godown limit of 60 (F9, §7.6)<br>• the stall opens after two sellers leave without a deal (F1)<br>• every sale repays at least ₹1 of a loan (DR3)<br>• results owed to the player survive a restart (F15 AC8, §7.10)<br>• play time counts only near a tap (F18)<br>• the waitlist is decided on unique emails (§12.1); G2 when stats are missing (§12.2) |
| 2026-11-25 | From [MONETISATION.md](MONETISATION.md): **F21, the shop**, specified so the build plan builds it (cosmetics only, one link on the first Tier-up card, restore, pending, refunds). The shop's rows in §5 and §6 point to it. New open questions **Q19** (purchases before ads; recommended yes) and **Q20** (refund terms). The order of ads and purchases is unchanged until Q19 is decided |
| 2026-11-25 | **Q19 and Q20 decided, as recommended** ([MONETISATION.md](MONETISATION.md)): purchases (F21) ship right after G3, before any ads; ads (M4) only if installs pass about 3,000 a month; ADV-2 and ADV-3 are paid once before the first sale (§5, §8.3, §8.4, §10, §11 H5-13, §12.4). The refund terms are set (Q20) |
| 2026-11-25 | The game's contact email is the owner's own Gmail (CR12), and the waitlist form lives in that Google account (§8.5). Decided in Phase 1 |
| 2026-11-25 | **Q1 changed by the owner:** the build starts now, before the waitlist test's day-7 count. The test still runs and its thresholds don't move; on day 7 they apply to the build in progress (Q1, §12.1). If the count says stop, the sessions spent before it are lost |
| 2026-11-25 | Doc check: the data table's support-email row names the contact mailbox, the owner's own Gmail (CR12). No product change |
| 2026-12-01 | Decided by the owner in Phases 6 and 8; doc check 2 wrote the last two in: **Q8**, bohni in v1 and throw-ins after G1 (F2, §5, §10); **when buying, your offers only rise** (F2); characters call the player **"boss"**, never "sir" (DR24) |
| 2026-12-02 | Decided by the owner after doc check 2, as recommended: **when selling, your price only comes down**, the mirror of "offers only rise" (F2). Built in Phase 9 |
| 2026-12-06 | Decided by the owner for Phase 9, as recommended: **bohni is the stall's own first sale** of the day (F2); **the collector buys and sells**, and loves categories (F3); **the con artist's stand-in habit** until Inspect, accepting without knowing an item's worth (F3) |
| 2026-12-06 | Decided while building Phase 9, for the owner's review: **"Last price?" is firm** (the counters after it hold there), costs no patience, and is never better for the player than their own last offer (DR13); **a call-back puts a better price on the table and the haggle goes on**, its chance scaled by the patience left (DR14) |
| 2026-12-06 | Decided by the owner from Phase 9's bot tournament: **what "loses" means in DR11** (another bot makes at least 5% of the item's worth more per customer against that personality; scored against worth, no deal 0). The tough bargainer not punishing the creeper in money is logged for the haggle lab (BUILD-PLAN K13) |
| 2026-12-06 | Decided while building Phase 9, for the owner's review: **bad faith is the lowball only** (DR22): asking a collector too much isn't. **Reputation changes when a haggle ends,** and customers read it only as they arrive (DR23; LLD's DR23 row) |
| 2026-12-07 | Decided by the owner for Phase 7: the policy and the terms name the developer as **Rameshkumar Kannan** (CR15). The terms keep every version at `…/terms/vN/`, as the policy does (TRD §5.4, §6.1). The data table is unchanged: v1's Settings shows the app and save versions and opens two pages in the browser, and collects nothing |
| 2026-12-10 | Phase 7's Play Console forms submitted. **Q16, half answered:** crash reports from Android vitals aren't collection by the app (§8.5), so Data safety says "No data collected or shared". The rating questionnaire's gambling question was answered No for the haggle-only build, and is answered again at Phase 30, after the auction. **Decided by the owner:** the rest of the Play Store work waits until the app is built (BUILD-PLAN Phase 30) |
| 2026-12-10 | Phase 11: development builds gain a third dev screen, the **face sheet** (each customer type's face in three moods), beside the haggle lab. Release builds still carry none (§6). The lab found that a week doesn't always bring all five personalities (F3 AC3 [A]; BUILD-PLAN K16): women and men come every week, the rushed buyer is missing from about 12% of weeks. No product change yet: Phase 14's stall queue decides who comes |
| 2026-12-10 | Doc check 3 (*accepted by the owner 2026-12-13*): F2 AC2 now says what Phase 11 built for DV-2: when the screen can't hold every round, the last two show and the rest are under "Earlier offers". §6 counts four dev screens, the golden replays among them. The data table is unchanged: Phase 11 stores nothing new (a face comes from the visit's id) and adds no SDK |
| 2026-12-14 | Decided by the owner after G1: **G1, round 1, didn't pass** (0 of 5; §12.3). **One rework of the haggle** (BUILD-PLAN Phase 12a), **then M2 without a second G1**; the owner judges the rework on the phone. **The waitlist test is skipped** (§12.1, Q1): no clip and no count; the page and form stay live. |
| 2026-12-14 | Phase 12a, the haggle rework, from its plan approved by the owner: **F2** shows the item's condition and market price, who's here and who's next, first-time hints, and each deal against the market price (AC2, AC5, AC11–AC13); **DR6** draws each walk-away price up to 10% either side of the usual share; **DR11a**, careless play can lose the deal; **F4**, the first plain items arrive early; **F7**, the goal bar shows on the haggle screen until the stall exists; **F1**, the first hints come before the voice picker. **The data table** names two fields of game progress the save already had: the goal bar's progress and the hints dismissed. |
| 2026-12-14 | Phase 12a, item 2, as built: the next customer is drawn as a haggle ends, so each result can say who comes next (F2 AC13); each deal keeps the item's market price as it was made, which **the data table** now names; who's here names the customer and which way the deal goes, never the item inside the sentence (F2; DESIGN §7). The save stays format 1, changed in place, as BUILD-PLAN's save-format rule allows until Phase 30. |
| 2026-12-14 | Phase 12a, item 3, the tuning: **DR11a holds.** The rushed buyer opens near his limit and takes one counter-offer (F3); the tough bargainer asks less above his limit, so creeping loses him (BUILD-PLAN K13, resolved). **F2 AC8:** a Lesson after a first offer or an insult that uses the last patience says to start nearer their price, not to make bigger moves |
| 2026-12-14 | Phase 13's plan, approved by the owner: a save that can be repaired is repaired, not refused (SV-3); a crash while loading starts the next launch from the next backup (SV-6); a save restored by Android is told by a marker Android never backs up, and greeted once (F15 AC5's card). The "Couldn't read any save" card's Report button arrives with Report a problem (Phase 25). **The data table** gains the two launch markers, which hold nothing about the player. "Write to us" hands the game's contact address to the player's email app, as Report a problem will (§8.5's support-email row) |
| 2026-12-14 | Phase 14's questions, decided by the owner: **DR40**, the day's customers: 5–8 a day, up to 3 waiting at once, and "Close for the day" sends anyone waiting away quietly. **F6:** 4 display slots at the stall [A]; until the godown screen (Phase 18), items go on and off display from the stall's own slots. |
| 2026-12-14 | Phase 14, item 4: **DR40** now says when customers arrive (as each haggle ends), that each day brings every customer type (K16), that a waiting buyer holds their item from arrival, that the day ends at Continue after its last result, and that bohni comes back each morning. |
| 2026-12-14 | Doc check 5 (after Phases 12, 12a and 13). **The data table:** game progress also sits in `broken/` when a copy can't be read, kept for a report (Phase 13 built it; the row didn't say). **§6:** the launch cards are named by their titles in the game, "Backup restored", "New game started" and "Welcome back" (were "Save recovered", "Couldn't read any save" and "Restored from backup": the last was one word from the first card's title). No product change. Accepted by the owner the same day |
| 2026-12-15 | Phase 15's questions, decided by the owner as recommended: **Q4**, inspecting (one clue a tap; a point of patience a tap mid-haggle, free in the godown; clues certain; a fake's giveaway not always first); **Q5**, an unknowing sale costs a third of a knowing one, at day end (built in Phase 19); the condition stays shown before an Inspect; a fake shows a genuine one's price until it's found out, then its scrap value; **DR22**'s fake half: a found-out fake sold above its scrap value is bad faith (built in Phase 15). F4, DR21, DR22, §10 |
| 2026-12-15 | Phase 15, item 5. **The data table:** game progress also keeps the clues each item has shown, whether a deal's item was a fake the player had found out, and the kinds of item found (F4's "Found X of 40"). All of it stays on the phone, like the rest of the save. |
| 2026-12-19 | Doc check 6 (after Phases 13a, 14 and 15). **F3 AC1 and DR11:** the simulator runs seven bots, not five (HE-3 added two in Phase 9; the gate has run seven since). **F3:** the con artist sells only fakes, as built in Phase 15 (it described him until Inspect). **F4:** finding a fake out doesn't move the customer's walk-away price (DR6), decided while building Phase 15. **DR22:** buying a found-out fake above its scrap value stays a fair deal. Both accepted by the owner the same day, with the rest of the doc check. **F8:** Q5 is decided, not open. The data table holds: no new SDK, field or form since Phase 15's line. |
| 2026-12-22 | Doc check 7 (after Phases 15a, 16 and 17). **F5,** as built in Phase 17: a lot nobody bids on isn't sold ("No sale"); a won item's price paid is its share of the lot's price by worth; a fake looks genuine in the peek; after a lost or skipped auction the day's customers come as on any day. **The data table:** game progress also keeps the morning's auction. It stays on the phone, like the rest of the save, and it holds nothing about the player beyond the game. |
| 2026-12-22 | Phase 18, as built. **F5 AC6:** what's marked on Sort isn't saved, and with every item marked the button says "Scrap all for ₹X": the game never calls a lot junk, which would give away a fake nobody has inspected. **F9 AC4:** an item a waiting customer wants can only be inspected until they've gone (HE-7). **The data table:** game progress also keeps a won lot's items as they come out of the bag. It stays on the phone, like the rest of the save. |
| 2026-12-22 | **Q7, decided by the owner, as recommended:** after the shop, the showroom reads "Coming in an update", with no bar; the goal is "Find all 40 items", then "Beat your best deal" (F7, §10). |
| 2026-12-22 | Phase 19, as built. **F7:** the shop shows 6 items, the stall 4 [A]. **F10:** the best deal is always a sale at a profit; the teaser stays in view above the buttons; the way out is Continue (§6 row 8). **DR22, Q5:** a buyer finds a fake out by the end of the same day, −1 each. **DR27:** the evening promises only what can come true, and that customer comes first; its one exception is an item scrapped before the stall opens. **The data table:** game progress also keeps the finished day's accounts and tomorrow's teaser. They stay on the phone, like the rest of the save. |
| 2026-12-22 | Doc check 8 (after Phases 17a, 18 and 19). **§6:** Inspect's "Not checked yet" and Sort's "Scrap all for ₹X", as built. **Accepted by the owner:** a fake whose buyer found out can still be the best deal (F10); the shop's 6 slots, −1 for a found-out fake and the teaser's one exception stay (F7, DR22, DR27); Settings opens from every screen but the Reveal and the player's own item (F16 AC1). Sort, the godown and the kanakku get the gear in Phase 22. **The data table** still lists every field, and there is no new SDK or web view. |
| 2026-12-22 | Phase 20, as built. **F11:** the low-cash card opens by itself once each time the player goes broke; what counts as broke is judged on what the player can see; a cheap-seller day is the next day to open. **DR3, DR4:** with a loan open, no stock, and less cash than any seller could take, Periyappa adds to the same loan, so there's always a way forward (BUILD-PLAN K10). **DR9:** a seller at an affordable price never asks less than scrap and its margin. **The data table:** game progress also keeps Periyappa's loan, what each sale paid back, and a cheap-seller day. They stay on the phone, like the rest of the save, and are only game money. |
| 2026-12-23 | **F7, Q9: the shop's target is ₹8,000, not ₹25,000** (BUILD-PLAN K31). The simulator now also counts minutes of play, by guesses for how long a person takes over each step [A]. At ₹25,000 a careful player who closes deals had the shop after 71–95 minutes; at ₹8,000 it's about 41, inside the 30–45 this feature promises (*it said 36, from a sample of 10 games; 300 games a player say 41: Phase 20a*). The bar still starts 20% full: Periyappa's gift is ₹1,600 of it. Phase 29 and the closed test (Check 3) still settle it. |
| 2026-12-23 | Phase 20a, as built. **F3:** three regulars, their names, faces and first lines. **F6 AC4, DR26:** ten specials, a lot or a visitor by the date, claimed by opening it; a special lot is one more auction that day (§7.6). **F6 AC6, DR28:** the welcome-back lot after 3 calendar days, offered once and then waiting. **The data table:** game progress also keeps each regular's last deal, a waiting welcome-back lot, and the dates of the last special and the last day seen. The regulars are characters in the game, and all of it stays on the phone, like the rest of the save. |
| 2026-12-23 | Doc check 9 (after Phases 19a, 20 and 20a; *accepted by the owner the same day*). No product change; the text now says what's built. **Phase 20a's own choices stay:** opening the special uses it up (F6 AC4), and each new game shows other faces (F3). **F5, §7.6:** a special lot is a second auction that day, and a special visitor one customer more than 5–8. **F3:** a special visitor is never a regular. **DR28:** the starter lot may push the godown past its limit, and moving the phone's date can bring more than one, which is accepted (H5-1). **§6:** the starter-lot card, and five dev screens. **The data table** names when this game began, a field it covered only as game progress; it stays on the phone, like the rest of the save. There is no new SDK, permission or web view. |
| 2026-12-23 | Phase 21, decided by the owner before the build. **F12:** only a sale at a profit can be shared. **F18:** a date that can't be right reads "unknown"; a restart shows as a later "First played", with no second line for it. |
| 2026-12-23 | Phase 21, as built. **F12:** Share deal, on the result, beside Continue; the card shows F12's list and nothing more. **F18:** eleven lines, shown first in Settings. On a new install, Haggles and Days played read 1, since the first seller is already haggling (F1). **The data table:** the deal cards shared in the last hour stay in the app's cache. No new data, permission or SDK. |
| 2026-12-23 | Phase 22, as built. **F1:** the voice picker is the first screen; the second seller, if the first leaves without a deal, comes at once with a different genuine item; the stall, the first auction and Inspect have their hints. **F13, F16:** four text sizes, following the phone's font size until one is chosen; another voice or size changes every open screen at once (§7.7). **F16 AC1:** the gear is on Sort, the godown and the kanakku. **The data table:** the Settings row is now real; it also keeps whether a voice was ever chosen. Nothing leaves the phone, and there's no new permission or SDK. |
| 2026-12-24 | Doc check 10 (after Phases 20b, 21 and 22). No product change; the text now says what's built. **§7.7:** another voice changes every line on screen at once, not only the next. **§8.5:** the SDK line names the small libraries AndroidX brings, 28 in all, none of which sends anything. **The data table** still lists every field, and there is no new permission or web view. |
| 2026-12-30 | Phase 23, as built. **F14:** nine sounds, all CC0, from Kenney's "RPG Audio", on moments and never on taps (DESIGN §4); one short pulse for a deal, a lot won and a tier-up; mute on the stall beside the gear. **F15:** a result not yet dismissed comes back over the stall, not over an empty haggle. *Decided by the owner, 2026-12-25:* a save is given up only after two launches in a row die loading it, since one may be only a kill (EDGE-CASES SV-6; BUILD-PLAN K36). The data table is unchanged: the loading marker says one thing more, and nothing about the player |
| 2026-12-30 | Phase 23a, as built. No rule changes. On a short screen the haggle, the auction and the stall say the same things in a tighter layout (DESIGN §6); in a window too small to play in, a card asks for a bigger one, with the haggle or the auction paused (EDGE-CASES DV-6); and with Android's "Remove animations" on, everything only fades (DESIGN §4). The data table is unchanged |
| 2026-12-30 | Doc check 11 (after Phases 22a, 23 and 23a). No product change; the text now says what's built. **§6:** the small-window card has its row. **Q15:** only the phone-number question is left, since Q19 settled the CA's half. **Q13:** the 2–3 GB phone is still to be borrowed. **The data table** lists every field; the launch marker's row says what Phase 23 added to it. No new library or web view |
| 2026-12-30 | Phase 25's plan, approved by the owner. **The data table** gains a row: the last three crash notes, kept on the phone, never backed up, with no IDs (F19). Its settings row now spells out what "Same" said, which had come to point at the launch markers. **F19:** the game's email address always shows beside the report, not only with no email app, because Gmail with no account signed in loses the report and the game isn't told; the player's own line comes last in the message. Still "No data collected": nothing leaves the phone but a report the player sends. The privacy policy names crash notes from its next version, before the next upload to Play (BUILD-PLAN Phase 30) |
| 2026-12-30 | Phase 26, as built. **F3:** each personality has its own lines in all three voices, and says a last word on the deal result and on the Lesson. No rule and no price changes. |
| 2026-12-31 | Phase 27, as built. **F5:** the two rival dealers speak as they bid, stop, win or lose, and never about the lot, their money or their plans. **F3:** each regular greets the player in their personality's words. **F11:** Periyappa has a line on the low-cash card and one when the loan is paid back. **F6, F13:** the welcome-back lot's line is in all three voices. No rule, no price and no saved field changes. |
| 2026-12-31 | Doc check 12 (after Phases 24 to 28). No product change; the text now says what's built. **F17:** Start over also deletes the crash notes and any shared card still waiting, and opens the voice picker at once; the 86 kB the owner accepted stands beside its criterion. **The data table:** the report email's row names everything a report can hold. **The privacy policy:** v2 is the version that names crash notes (Phase 30); the ads' version, called v2 until now, takes the next free number (CR25). No new library, permission or web view |
| 2026-12-31 | **Q9, §12.2: a new game starts with ₹3,000, not ₹2,500** (Phase 29). In the simulator the shop comes after about 37 minutes, not 42: the middle of F7's 30–45, not its edge. Check 3's prediction is written down in §12.2. No other number and no rule changes; a game already started keeps its cash |
| 2027-01-01 | **F13: what Tanglish is.** The owner read the Tanglish and said it wasn't Tanglish: it was written Tamil in English letters. F13 now says what it must be, and every Tanglish line is rewritten to it. No rule, no price and no English or Hinglish line changes |
| 2027-01-01 | **F13: the Hinglish, rewritten to the same rule,** on the owner's yes: 184 lines. The owner says the new Tanglish sounds right. No rule, no price and no English line changes. The Hinglish native read (Q2, CR4) is still to come |
| 2027-01-01 | Doc check 13 (after Phases 26, 29 and 29a). No product change. **F2 AC7:** its Hinglish example is the line the game says now. **F20 AC3, Q13:** no cheap phone is borrowed, by the owner's decision; the 2 GB emulator and the owner's phone stand in, and the closed test asks players with cheap phones. No new field, permission, library or web view |
| 2027-01-01 | Phase 30's plan, approved by the owner, and the phase split in two. No rule, no price and no saved field changes. **The save format is ready to freeze:** it may still change in place until the closed-test build (Phase 30a); after that, every change needs a migration. **CR15:** the policy that names crash notes is written now, read by the owner, and published just before the next upload to Play |
| 2027-01-01 | **§8.5, three cells made exact** for the policy that names crash notes (Phase 30). The game keeps nothing new. A backup Android has already made outlives Start over and an uninstall; the loading marker goes with Start over; and so does a shared picture that's still waiting. The policy's draft also names the requests log, which version 1 left out |
| 2027-01-01 | Phase 30a's plan, approved by the owner. No rule, no price and no saved field changes. **CR7:** the store listing is written, in `docs/store/`; a test holds its text to CR7, CR2 and the game's own numbers. **CR18, F13 AC4:** a native speaker has read the Hinglish, on the owner's word. **Q16:** the rating's gambling question is answered again at the closed test's upload, and the answer is No. **The save format freezes** at the tag `v0.1.0-2` |
| 2027-01-01 | The closed test's release, 0.1.0 (versionCode 2), is built and tagged `v0.1.0-2` (Phase 30a). **CR15:** the privacy policy's version 2 is live, effective that day; version 1 keeps its address. **The save format is frozen at 1:** from this tag, every change to a save needs a migration |
| 2027-01-02 | The final check (BUILD-PLAN, FINAL CHECK). No rule changes. §8.5 says the live privacy policy is version 2. New: Q21, whether the public repository should have a licence. **Waiting for the owner's yes:** F2, to show what you paid while you sell, and never to suggest an offer that loses against the market price, buying or selling (K54, Phase 30b) |
| 2027-01-02 | **F22, Deepu the genie,** asked for by the owner that day and built in Phase 30d: a guide who speaks the hints and reacts to the play. **F1:** he's the guide, and there are three new hints; it still isn't a tutorial to sit through. **F16:** a switch for him. **§8.5:** the settings row gains that switch; it stays on the phone. The privacy policy names the settings one by one, so its next version names this one too, before or with the release that has him (CR15). No rule, no price and no saved game field changes. **Still waiting for the owner's yes:** K54's change to F2 |
| 2027-01-02 | **F2, with the owner's yes:** the price the game suggests first is never a loss against the market (AC14), and a sale shows what you paid (AC2). K54, Phase 30b. **For the owner's review:** one exception, found by measuring it: for an item a collector loves, the market price can be a lowball that costs reputation (DR22), so there the game suggests the lowest price that doesn't. Under 1% of haggles. **F12, F22:** Deepu cheers on the shared deal card, unless he's off. No customer's price, limit or patience changes, and no saved field |
| 2027-01-02 | **Phase 30e begun** (*the owner's words:* "make sure sfx, vfx, and animations make the game; more attractive and engaging"): **F23 added, game feel.** Every choice gets an answer the player can see at once: the slider shows gain and loss as it moves, every deal is rated in marigolds by how much of what there was to win the player won, petals fall for a good bargain, and money counts. It celebrates skill only: never a bid, a lot's contents, a loss or opening the game |
| 2027-01-02 | **F14, F23, the sounds** (Phase 30f; the owner's "sfx"): 24 instead of nine, fifteen of them made for this game by a script in the repository, so F14's fourth criterion says that now and no longer names jsfxr. **F23:** the customer's face and sound follow how an offer landed, which the line on screen says, not the mood's word, which changes at few offers. A find in a bag and a won lot have no sound of their own: that's luck. No rule, price or saved field changes |
| 2027-01-02 | **F23, F12, the lettering** (Phase 30g; the owner's "i felt fontography need more attraction"): titles, prices and amounts in Rozha One, painted, and the game's name as the shop's sign on the first screen and on the shared deal card. Nothing a screen says changes, and no rule, price or saved field |
| 2027-01-02 | **F23, the colour** (Phase 30h; the owner's "color grading"): the light behind every screen follows the market day, in four hours that move with its customers, so there's no clock (DR12) and nothing to save (AC10). The customer's words stand on a paper bubble, and buttons on a lip. It says nothing a word doesn't, every text pair holds at its lightest point, and no rule, price or saved field changes |
| 2027-01-02 | **F23, Accept says what it does** (Phase 30i; the owner's "psychologically attractive to play"): under its price, the button shows what taking it gains or loses (AC11). The slider has shown that since Phase 30e, and Accept was the one way left to lose money without being told. No rule, price or saved field changes |
| 2027-01-02 | **DR22, F2, with the owner's yes:** an offer at the market price or better never costs reputation, so the game no longer has to suggest paying a collector more than the market. Phase 30j |
| 2027-01-02 | **F5, DR15, DR17** (*the owner's words:* "why can't i buy; options are disabled"): "Start bidding" ends the peek early; a small sack comes when the lot would open above 60% of the cash; no greyed-out bid button, but a line that says why. **For the owner's review:** the numbers. In the simulator the shop comes after about 40 minutes, not 37 (F7 AC5 holds). Phase 30j |
| 2027-01-02 | **F24 to F27 added, from the owner's own list after eight market days:** a bazaar you can see, the story of Thatha's shop, the bazaar's surprises with the family, and music. §5 changes with them: music leaves "Later", and "not a story game — no cutscenes" becomes "not a story to sit through". Everything in them that the owner didn't say in so many words is Claude's design, for their review. Phases 30k to 30r |
| 2027-01-02 | **F24, the lettering and the colours** (Phase 30k; the owner: "that font style doesnt suits here", "color family need an update along with font"): all text in Rubik with a ₹ of our own, Rozha One only on the sign, and a family of plum, gold and ivory | The owner saw the customers' old-fashioned letters and a flat dark blue | DESIGN §2.2, §2.3; TRD TD-42 |
