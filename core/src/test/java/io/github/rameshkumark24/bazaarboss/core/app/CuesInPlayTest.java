package io.github.rameshkumark24.bazaarboss.core.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.audio.Cue;
import io.github.rameshkumark24.bazaarboss.core.platform.SoundId;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.ui.OfferRange;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Which moments of a real game are heard and felt, each once, as its step shows (PRD F14; DESIGN §4; Phase 23): the
 * whole app, with a phone that writes down its sounds and pulses.
 */
class CuesInPlayTest {

    private static final List<Integer> ONE_PULSE = Collections.singletonList(25);
    private static final List<Integer> NO_PULSE = Collections.emptyList();

    @TempDir
    File folder;

    private WholeApp app;

    @BeforeEach
    void aPhone() {
        Content.useVoice(Voice.ENGLISH);
        app = new WholeApp(folder);
    }

    @AfterEach
    void afterwards() {
        app.close();
    }

    /** The deal has as much of the tune as it has marigolds (F23 AC2, AC9). */
    @Test
    void anOffer_thenTheDeal_felt() {
        app.holding(Saves.firstHaggle()).launch();
        app.flows().haggle.offer(null);
        assertHeard(NO_PULSE);
        app.settle();
        assertEquals(SoundId.OFFER, app.heard().get(0));
        app.heard().clear();
        app.flows().haggle.accept(null);
        app.settle();
        Cue deal = Cue.deal(app.flows().haggle.shown().deal().marigolds());
        assertEquals(deal.sounds(), app.heard());
        assertEquals(ONE_PULSE, app.pulses());
    }

    /** How an offer landed: what's heard is what the line beside their mood says, every time (F23 AC9). */
    @Test
    void anAnswer_soundsAsTheOfferLanded() {
        Set<HaggleView.Landed> landed = EnumSet.noneOf(HaggleView.Landed.class);
        for (int i = 0; i <= 9; i++) {
            app.holding(Saves.firstHaggle()).launch();
            HaggleView after = offer(i / 9f);
            for (float along = 0.5f; after != null; along = 0) {
                Cue expected = after.landed() == HaggleView.Landed.WELL ? Cue.PLEASED
                        : after.landed() == HaggleView.Landed.BADLY ? Cue.SORE : Cue.OFFER;
                assertEquals(expected.sounds(), app.heard(), after.landed() + ", " + i);
                landed.add(after.landed());
                after = offer(along);
            }
        }
        assertEquals(EnumSet.allOf(HaggleView.Landed.class), landed);
    }

    /** Offers this far along the slider, and the haggle after it; null once it's over, or there's nothing to offer. */
    private HaggleView offer(float along) {
        HaggleView now = app.flows().haggle.shown().haggle();
        OfferRange range = OfferRange.of(now.offerMin(), now.offerMax(), Content.pack().steps());
        if (range.isEmpty()) {
            return null;
        }
        app.heard().clear();
        app.flows().haggle.choose(range.valueAt(along));
        app.flows().haggle.offer(null);
        app.settle();
        return app.flows().haggle.shown().haggle();
    }

    /** A customer who calls the player back has a better price: that's good to hear, and nobody has left. */
    @Test
    void beingCalledBack_isGoodToHear() {
        app.holding(Saves.callsBack()).launch();
        app.flows().haggle.walkAway(null);
        app.settle();
        assertTrue(app.flows().haggle.shown().haggle().calledBack());
        assertHeard(NO_PULSE, SoundId.OFFER, SoundId.PLEASED);
    }

    /** A finger on the slider: a tick at each price, and the turn between gain and loss has its own sound each way. */
    @Test
    void theSlider_ticks_andSaysWhereTheDealTurns() {
        app.holding(Saves.firstHaggle()).launch();
        HaggleView haggle = app.flows().haggle.shown().haggle();
        assertTrue(haggle.gain(haggle.offerMin()) > 0 && haggle.gain(haggle.offerMax()) < 0, "both sides of the turn");
        app.flows().haggle.choose(haggle.offerMin());
        app.flows().haggle.slide(haggle.offerMin() + 5);
        app.flows().haggle.slide(haggle.offerMax());
        app.flows().haggle.slide(haggle.offerMax() - 5);
        app.flows().haggle.slide(haggle.offerMax() - 5);
        app.flows().haggle.slide(haggle.evenPrice());
        assertHeard(NO_PULSE, SoundId.STEP, SoundId.LOSS, SoundId.STEP, SoundId.GAIN);
    }

    /** The stall opens for the day, and the genie comes when he's asked. */
    @Test
    void theMorning_andTheGenie() {
        app.holding(Saves.secondMorning()).launch();
        app.flows().stall.open(null);
        app.settle();
        assertHeard(NO_PULSE, SoundId.MORNING);
        app.flows().stall.genieAsked();
        assertHeard(NO_PULSE, SoundId.MORNING, SoundId.PUFF);
    }

    /** What a sale at a profit put in the goal's bar is heard as it fills, back at the stall: once. */
    @Test
    void aProfit_isHeardFillingTheGoal() {
        assertEquals(Collections.singletonList(SoundId.GOAL), afterTheSale(false));
        app.rebuild();
        app.settle();
        assertEquals(Collections.singletonList(SoundId.GOAL), app.heard(), "coming back isn't a sale");
    }

    /** The day's last sale: the accounts open over the stall, so its bar filling isn't seen, or heard. */
    @Test
    void theLastSale_isHeardEndingTheDay() {
        assertEquals(Arrays.asList(SoundId.DAY_END, SoundId.EVENING), afterTheSale(true));
    }

    private List<SoundId> afterTheSale(boolean last) {
        app.holding(Saves.sellingWhatCostNothing(last)).launch();
        app.flows().haggle.accept(null);
        app.settle();
        app.heard().clear();
        app.flows().haggle.next(null);
        app.settle();
        return app.heard();
    }

    @Test
    void walkingAway_isHeard_notFelt() {
        app.holding(Saves.firstHaggle()).launch();
        for (int i = 0; app.flows().haggle.shown().haggle() != null; i++) {
            goesOn(i);
            app.flows().haggle.walkAway(null);
            app.settle();
        }
        assertHeard(NO_PULSE, SoundId.LEFT);
    }

    /** Serving, opening Inspect, a hint, the godown, Settings and Pause: nothing happened that a sound should mark. */
    @Test
    void ordinaryTaps_areSilent_andAClueIsHeard() {
        app.holding(Saves.stall()).launch();
        app.flows().stall.serve(app.flows().stall.shown().waiting().get(0).visitId(), null);
        app.settle();
        app.flows().haggle.openInspect(null);
        assertHeard(NO_PULSE);
        app.flows().haggle.inspect(null);
        app.settle();
        assertHeard(NO_PULSE, SoundId.CLUE);
        app.back();
        app.back();
        app.back();
        assertHeard(NO_PULSE, SoundId.CLUE);
    }

    /** The first bid, each raise and the hammer; the clock itself makes no sound. */
    @Test
    void theAuction_eachBidAndTheHammer() {
        app.holding(Saves.peek()).launch();
        app.flows().auction.resume();
        app.settle();
        long price = 0;
        int bids = 0;
        for (int i = 0; app.flows().auction.shown().result() == null; i++) {
            goesOn(i);
            app.flows().auction.frame(0.1f);
            app.settle();
            AuctionView now = app.flows().auction.shown().auction();
            if (now != null && now.leader() != AuctionView.Leader.NOBODY && now.price() > price) {
                price = now.price();
                bids++;
            }
        }
        assertTrue(bids > 0, "the rivals bid");
        SoundId[] expected = new SoundId[bids + 1];
        Arrays.fill(expected, SoundId.RIVAL_BID);
        expected[bids] = SoundId.HAMMER;
        assertHeard(NO_PULSE, expected);
    }

    @Test
    void aLotWon_isFelt() {
        app.holding(Saves.bidding()).launch();
        app.flows().auction.resume();
        app.settle();
        for (int i = 0; app.flows().auction.shown().result() == null; i++) {
            goesOn(i);
            app.flows().auction.bid(0, null);
            app.settle();
            app.flows().auction.frame(0.1f);
            app.settle();
        }
        boolean won = app.flows().auction.shown().result().playerWon();
        assertEquals(SoundId.HAMMER, app.heard().get(app.heard().size() - 1));
        assertEquals(won ? ONE_PULSE : NO_PULSE, app.pulses());
        assertTrue(won, "bidding every time should win this lot: pick another save if the prices changed");
        assertTrue(app.heard().contains(SoundId.BID), "your bid isn't a rival's");
    }

    /** One a commit: a tap's item, then all the rest together on back. Then scrap, heard; keeping isn't. */
    @Test
    void theBag_thenScrap() {
        app.holding(Saves.halfRevealed()).launch();
        app.flows().reveal.hurry();
        app.settle();
        assertHeard(NO_PULSE, SoundId.ITEM_OUT);
        app.back();
        assertHeard(NO_PULSE, SoundId.ITEM_OUT, SoundId.ITEM_OUT);
        app.holding(Saves.sort()).launch();
        app.flows().sort.frame(1);
        app.flows().sort.toggle(app.flows().sort.shown().items().get(0).id());
        app.flows().sort.askScrap();
        app.flows().sort.scrap(null);
        app.settle();
        assertHeard(NO_PULSE, SoundId.SCRAP);
        app.holding(Saves.sort()).launch();
        app.flows().sort.frame(1);
        app.back();
        assertHeard(NO_PULSE);
    }

    @Test
    void theGodownsScrap_butNotItsDisplay() {
        app.holding(Saves.stall()).launch();
        app.flows().stall.goToGodown();
        app.flows().godown.choose(app.flows().godown.shown().godown().items().get(0));
        app.flows().godown.moveDisplay();
        app.settle();
        assertHeard(NO_PULSE);
        app.flows().godown.choose(app.flows().godown.shown().godown().items().get(0));
        app.flows().godown.askScrap();
        app.flows().godown.scrap(null);
        app.settle();
        assertHeard(NO_PULSE, SoundId.SCRAP);
    }

    @Test
    void theDaysEnd_thenTheShop_felt() {
        app.holding(Saves.stall()).launch();
        app.flows().stall.closeForTheDay(null);
        app.settle();
        assertHeard(NO_PULSE, SoundId.DAY_END, SoundId.EVENING);
        app.holding(Saves.barFull()).launch();
        app.flows().kanakku.upgrade(null);
        app.settle();
        assertHeard(ONE_PULSE, SoundId.TIER_UP, SoundId.SHOP);
        app.back();
        app.back();
        assertHeard(ONE_PULSE, SoundId.TIER_UP, SoundId.SHOP);
    }

    /** The stall's own button (F6 AC1, F14 AC2): silent at once, still silent after a kill, and it says which it is. */
    @Test
    void theStallsMute_stays() {
        app.holding(Saves.stall()).launch();
        app.tap("Mute sounds");
        assertEquals(1, app.hushed());
        app.launch();
        app.flows().stall.closeForTheDay(null);
        app.settle();
        assertHeard(NO_PULSE);
        app.back();
        app.tap("Turn sounds on");
        assertTrue(app.settings().now().soundOn());
        assertEquals(0, app.hushed());
    }

    @Test
    void theStallsMute_showsWhatSettingsDid() {
        app.holding(Saves.stall()).launch();
        app.tap("Settings");
        app.tap("Sound");
        app.back();
        app.tap("Turn sounds on");
        assertTrue(app.settings().now().soundOn());
    }

    /** What a launch or a new text size shows again already happened (LC-2, LC-3). */
    @Test
    void comingBack_isSilent() {
        for (byte[] save : new byte[][] {Saves.firstHaggle(), Saves.dealResult(), Saves.lesson(), Saves.bidding(),
                Saves.lostLot(), Saves.wonLot(), Saves.halfRevealed(), Saves.sort(), Saves.kanakku(),
                Saves.tierUp(new File(folder, "played"))}) {
            app.holding(save).launch();
            app.rebuild();
            app.settle();
            assertHeard(NO_PULSE);
        }
    }

    /** A haggle or an auction that never ends is a failure, not a build that hangs. */
    private static void goesOn(int steps) {
        assertTrue(steps < 5_000, "it never ended");
    }

    private void assertHeard(List<Integer> pulses, SoundId... sounds) {
        assertEquals(Arrays.asList(sounds), app.heard());
        assertEquals(pulses, app.pulses());
    }
}
