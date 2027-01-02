# Changelog

What each release of Bazaar Boss: Haggle Tycoon contains, newest first. The layout follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

A version is its name and, in brackets, the number Google Play counts by. Each release from 0.1.0 on has a git tag, such as `v0.1.1-3`.

## Unreleased

### Added

- **Deepu, a genie from an old brass lamp.** He shows a new player what to do, one line at a time, and reacts as you haggle, bid and trade. He warns you before you offer a price that loses against the market. Tap him to read his tips again, or turn him off in Settings.
- **You can see what you paid while you sell,** under the market price.
- Deepu cheers on the deal card you share.
- **The offer slider shows gain and loss as it moves:** green and red, with the amount in words, before you offer.
- **Accept says what it does to your money,** before you tap it: "₹245 too much", "₹30 saved", "+₹125 profit" or "−₹145 loss".
- **Every deal earns up to three marigolds** for how well you bargained, and the day's accounts add them up. Petals fall for a good bargain, never for luck or a loss.
- **The bazaar answers you.** The price tag swings when the price moves and shows by how much; the customer's face jumps or shakes; the cash, a deal's profit and the goal bar count up. Android's "Remove animations" turns all the movement off.
- **Fifteen new sounds, made for this game:** plucked strings, china bowls, wood and a small drum. The slider ticks higher as the price gets better, a good bargain plays more of its tune, and the morning, the evening and your first shop each have a short phrase. Nothing from a casino, no music, and mute still silences everything.
- Three new first-time tips: making an offer, "Last price?", and what to do when the day is done.
- A README, this changelog, and a list of the optional environment variables.
- Three groups of tests: every rupee is accounted for over whole games, a game closed after any tap comes back exactly as it was, and the app's code can't send anything over the internet.

### Changed

- **The first offer the game suggests is no longer a loss.** It starts at the market price or better, buying and selling.
- **The bazaar has light in it.** The wall behind the stall goes from morning gold, through a clear noon and a red afternoon, to lamps at dusk, as the day's customers come and go.
- **Customers' words stand on a paper bubble,** and buttons, the stall's slots and the lots stand up from the screen and go down under your finger.
- **An auction for every purse.** When your cash is short, a small sack of everyday things comes instead of a lot you couldn't bid on. "Start bidding" ends the peek as soon as you've seen enough, and there are no greyed-out buttons: a line tells you why you can't bid, or that you're winning.
- **An offer at the market price never costs reputation,** whatever a collector thinks of it.
- **New lettering and colours.** Everything people say and every price is in one friendly, rounded face, on deep plum with gold, ivory and a little festival pink. Figures no longer shift as a price slides or your cash counts. "Bazaar Boss" hangs as a painted sign on the first screen and on the deal card you share.

## 0.1.1 (3) — 2027-01-01

For the first closed test on Google Play. Not uploaded yet.

### Security

- Another app can no longer pose as the game when you tap its icon.
- Opening the game in an unusual way no longer crashes it.

### Fixed

- A damaged setting no longer stops the game from opening. That setting goes back to its default.

## 0.1.0 (2) — 2027-01-01

The first complete version. It was never uploaded: 0.1.1 replaced it the same day.

### Added

- **The bazaar day:** buy from sellers, sell to buyers, then close the stall and read the day's accounts.
- **Haggling** with five kinds of customer, each with a mood, patience and a hidden limit. After a deal you see the price they would have gone to.
- **40 kinds of item** to inspect for clues. Some are fakes.
- **The morning scrap auction** against two rival dealers, then a sack to open and sort.
- **Growth:** reputation, a goal, and the step up from a stall to a shop.
- **Help when you're broke:** a loan from Periyappa, so a game never gets stuck.
- **Reasons to come back:** Today's special, a welcome-back lot, and regulars who remember your last deal.
- **Three voices:** English, Tanglish and Hinglish.
- **Sharing:** a picture of a deal, or your stats.
- **Settings:** voice, sound, vibration, text size, Report a problem, Start over, privacy policy, terms and credits.
- **Saves that last:** the game saves after every move, keeps two older copies, and carries on where you stopped.

### Changed since the internal test

- A new game starts with ₹3,000.
- The game has its own icon.

## 0.0.1 (1) — 2026-12-10

The internal test on Google Play, for the owner only. It had the haggle and its customers, before the stall, the market day or the auction existed. It proved the save, the release build and the legal pages.
