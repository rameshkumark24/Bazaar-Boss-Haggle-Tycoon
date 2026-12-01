package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.sources;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * F13 AC1: every character line exists in all three voices, and a release build stops on a missing one. CL-1:
 * a line about a customer is a .m and a .f row.
 */
class VoiceAndGenderRulesTest {

    private static final String FIRM_M = "mood_firm.m,Firm,Uruthi,Adiyal,12,Mood";
    private static final String FIRM_F = "mood_firm.f,Firm,Uruthi,Adiyal,12,Mood";

    @Test
    void aMissingHinglishLineFailsARelease() {
        fails(release(FIRM_M, "mood_firm.f,Firm,Uruthi,,12,Mood"), "mood_firm.f (hinglish)", "is missing",
                "A release build stops here");
    }

    @Test
    void aMissingHinglishLineIsOnlyAWarningInADebugBuild() {
        Problems problems = ContentValidator.validate(sources(FIRM_M, "mood_firm.f,Firm,Uruthi,,12,Mood"),
                ContentValidator.Mode.DEBUG).problems();
        passes(problems);
        assertEquals(1, problems.count(false), problems.toString());
        assertTrue(problems.toString().contains("This debug build shows the English"), problems.toString());
    }

    @Test
    void aLineInAllThreeVoicesPasses() {
        passes(release(FIRM_M, FIRM_F));
    }

    @Test
    void anEmptyEnglishLineFails() {
        fails(release(FIRM_M, "mood_firm.f,,Uruthi,Adiyal,12,Mood"), "mood_firm.f (en)", "Every line has its English");
    }

    @Test
    void theGamesOwnWordsInAnotherVoiceFail() {
        fails(release("ui_walk_away,Walk away,Poyidunga,,24,Button"), "ui_walk_away (tanglish)",
                "English in every voice (F13)");
    }

    @Test
    void theGamesOwnWordsInEnglishOnlyPass() {
        passes(release("ui_walk_away,Walk away,,,24,Button"));
    }

    @Test
    void aLineAboutTheCustomerWithOneVariantFails() {
        fails(release(FIRM_M), "mood_firm.m", "has no mood_firm.f row", "CL-1");
    }

    @Test
    void aLineAboutTheCustomerWrittenOnceFails() {
        fails(release("mood_firm,Firm,Uruthi,Adiyal,12,Mood"), "mood_firm", "two rows instead: mood_firm.m and mood_firm.f");
    }

    @Test
    void aLineAboutTheCustomerAsAPairPasses() {
        passes(release(FIRM_M, FIRM_F));
    }

    @Test
    void aLineThatSaysHeWithoutAPairFails() {
        fails(release("ui_asks,He asks,,,24,Price tag"), "ui_asks", "says “he”", "ui_asks.m and ui_asks.f");
    }

    @Test
    void aLineThatSaysHeAsAPairPasses() {
        passes(release("ui_asks.m,He asks,,,24,Price tag", "ui_asks.f,She asks,,,24,Price tag"));
    }

    @Test
    void theMansRowSayingSheFails() {
        fails(release("ui_asks.m,She asks,,,24,Price tag", "ui_asks.f,She asks,,,24,Price tag"), "ui_asks.m (en)",
                "says “she” in the man’s row");
    }

    @Test
    void thePairFillingInDifferentPlaceholdersFails() {
        fails(release("ui_asked.m,He asked {price},,,28,History", "ui_asked.f,She asked,,,28,History"), "ui_asked.m (en)",
                "The pair takes the same ones");
    }

    @Test
    void aLineWrittenOnceAndAsAPairFails() {
        fails(release("ui_asks,The seller asks,,,24,Price tag", "ui_asks.m,He asks,,,24,Price tag",
                "ui_asks.f,She asks,,,24,Price tag"), "ui_asks", "Keep only the pair");
    }
}
