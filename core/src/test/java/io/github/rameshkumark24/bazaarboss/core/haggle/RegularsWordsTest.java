package io.github.rameshkumark24.bazaarboss.core.haggle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.Evenings;
import io.github.rameshkumark24.bazaarboss.core.testing.Saves;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import java.io.File;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** F3 AC2 on screen: a returning regular's first line names the item of the last deal, whole, in every voice. */
class RegularsWordsTest {

    @TempDir
    File dir;

    @Test
    void f03_aRegularsFirstLine_namesTheItemOfTheLastDeal() {
        HaggleView view = Evenings.resumed(dir, Saves.regularReturns(), (seq, document) -> { }).haggle().current()
                .haggle();
        for (Voice voice : Voice.values()) {
            Content.useVoice(voice);
            String said = HaggleMiddle.said(view, view.offers().get(0));
            assertFalse(said.contains("{"), voice + ": " + said);
            assertTrue(said.contains(Strings.text(view.rememberedItemLineId())), voice + ": " + said);
        }
        Content.useVoice(Voice.ENGLISH);
        assertTrue(HaggleMiddle.whoLine(view.buying(), view.customerLineId()).startsWith("Regular "));
    }
}
