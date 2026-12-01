package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Every character in the baked font (TRD §4.4; DV-1), and DESIGN §7's punctuation. */
class TextRulesTest {

    private static final String SPOKEN_F = "reason_holds.f,Not a rupee less!,Kammi illa!,Kam nahi!,30,Spoken: holds";

    @Test
    void aCharacterTheFontLacksFails() {
        fails(release("item_kettle,Kettle क,,,24,Item name"), "item_kettle (en)", "U+0915 DEVANAGARI LETTER KA",
                "draw as a box");
        fails(release("item_kettle,Kettle 🫖,,,24,Item name"), "item_kettle (en)", "U+1FAD6 TEAPOT");
    }

    @Test
    void theTypographyTheFontHasPasses() {
        passes(release("item_kettle,“Kettle” ‘old’ 9–5 ₹50 −10 …,,,40,Item name"));
    }

    @Test
    void aFontWithoutTheMinusSignFailsTheNumberCheck() {
        Set<Integer> font = new HashSet<>(ContentValidator.bakedFont());
        font.remove((int) '−');
        fails(release(sources().withFont(font)), "the baked font", "U+2212 MINUS SIGN", "DV-1");
    }

    @Test
    void theBakedFontHasEveryCharacterTheNumberFormatsWrite() {
        passes(release(sources()));
    }

    @Test
    void anExclamationMarkOutsideDialogueFails() {
        fails(release("ui_saved,Saved!,,,24,Notice"), "ui_saved (en)", "exclamation mark", "“Spoken”");
    }

    @Test
    void anExclamationMarkACharacterSaysPasses() {
        passes(release("reason_holds.m,Not a rupee less!,Kammi illa!,Kam nahi!,30,Spoken: holds", SPOKEN_F));
    }

    @Test
    void anEmDashFails() {
        fails(release("ui_saved,Saved — for now,,,24,Notice"), "ui_saved (en)", "em dash");
    }

    @Test
    void anEnDashOutsideARangeFails() {
        fails(release("ui_saved,Saved – for now,,,24,Notice"), "ui_saved (en)", "en dash outside a range");
    }

    @Test
    void anEnDashInARangePasses() {
        passes(release("ui_hours,Open 9–5,,,24,Notice"));
    }

    @Test
    void aHyphenInARangeFails() {
        fails(release("ui_hours,Open 9-5,,,24,Notice"), "ui_hours (en)", "hyphen in a range");
    }

    @Test
    void threeDotsFail() {
        fails(release("ui_saving,Saving...,,,24,Button"), "ui_saving (en)", "three dots");
    }

    @Test
    void theEllipsisPasses() {
        passes(release("ui_saving,Saving…,,,24,Button"));
    }

    @Test
    void aHyphenAsAMinusSignFails() {
        fails(release("ui_loss,Loss: -{price},,,24,Kanakku"), "ui_loss (en)", "hyphen as a minus sign");
        fails(release("ui_loss,Loss -₹50,,,24,Kanakku"), "hyphen as a minus sign");
    }

    @Test
    void theTrueMinusSignAndAHyphenatedWordPass() {
        passes(release("ui_loss,Loss: −{price},,,24,Kanakku", "customer_walk_in,Walk-in seller,,,24,Name"));
    }

    @Test
    void aButtonThatSaysOkOnItsOwnFails() {
        fails(release("ui_done,OK,,,24,Button"), "ui_done (en)", "on its own");
        fails(release("ui_more,Learn more,,,24,Button"), "on its own");
    }

    @Test
    void aButtonThatNamesItsActionPasses() {
        passes(release("ui_done,Close the card,,,24,Button"));
    }

    @Test
    void spacesAroundOrDoubledFail() {
        fails(release("ui_done, Close,,,24,Button"), "starts or ends with a space");
        fails(release("ui_done,Close the  card,,,24,Button"), "two spaces in a row");
    }
}
