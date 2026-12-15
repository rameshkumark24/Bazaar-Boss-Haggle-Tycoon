package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;

import org.junit.jupiter.api.Test;

/**
 * Items and their clues (PRD F4, DR21; TRD §4.4; Phase 15): every item has 2–3 clues, one of each kind at most,
 * every clue says how a genuine item and a fake look, in English in every voice, and the message says where.
 */
class ItemRulesTest {

    @Test
    void anItemWithOneClueFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"clues\": [\"heft\", \"stamp\"]",
                "\"clues\": [\"heft\"]"))), "content/*.json", "item lamp", "an item has 2–3 clues");
    }

    @Test
    void anItemWithTwoCluesOfOneKindFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"kind\": \"marks\"", "\"kind\": \"weight\""))),
                "content/*.json", "two of its clues are about its weight");
    }

    @Test
    void anItemNamingAClueThePoolLacksFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"clues\": [\"heft\", \"stamp\"]",
                "\"clues\": [\"heft\", \"shine\"]"))), "content/*.json", "item lamp names no known clue, shine");
    }

    @Test
    void aClueNoItemUsesFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"clues\": [\"heft\", \"stamp\"]",
                "\"clues\": [\"heft\", \"heft\"]"))), "content/*.json", "two of its clues are about its weight");
    }

    @Test
    void aClueWithoutItsFakeLineFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"fakeLineId\": \"clue_stamp_fake\"",
                "\"fakeLineId\": \"clue_stamp_real\""))), "content/*.json",
                "a clue says how a fake looks, in a line of its own");
    }

    @Test
    void aClueLineTheCsvLacksFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"fakeLineId\": \"clue_heft_fake\"",
                "\"fakeLineId\": \"clue_heft_hollow\""))), "items.json, clue heft",
                "asks for the line clue_heft_hollow");
    }

    /** F13: a clue describes what the player sees, so it's English in every voice, like the item's name. */
    @Test
    void aClueWrittenInAVoiceFails() {
        fails(release("clue_shine_real,Shiny all over.,Minnudhu.,,64,Inspect"), "clue_shine_real (tanglish)");
    }

    @Test
    void anItemOfNoKnownRarityFails() {
        fails(release(sources().withItems(Fixtures.ITEMS.replace("\"rarity\": \"common\"",
                "\"rarity\": \"legendary\""))), "content/*.json", "common, uncommon or rare, not legendary");
    }

    @Test
    void aTuningWithoutAWeightForEachRarityFails() {
        fails(release(sources().withTuning(Fixtures.TUNING.replace("[60, 30, 10]", "[60, 30]"))),
                "content/*.json", "one weight for each rarity");
    }

    @Test
    void theFixturesItemPasses() {
        passes(release());
    }
}
