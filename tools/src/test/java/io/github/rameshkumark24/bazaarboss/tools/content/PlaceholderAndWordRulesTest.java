package io.github.rameshkumark24.bazaarboss.tools.content;

import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.fails;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.passes;
import static io.github.rameshkumark24.bazaarboss.tools.content.Fixtures.release;

import org.junit.jupiter.api.Test;

/**
 * F13 AC1's broken placeholder and over-length line, with CL-2's longest fill; and CR2's banned words, matched
 * as whole words with a reviewed allowlist (CL-4). The banned words are also the part of DR24 that a test can
 * hold; a person's read holds the rest.
 */
class PlaceholderAndWordRulesTest {

    private static String counter(String en, String tanglish, String hinglish, int maxLen) {
        return "reason_counter.m," + en + "," + tanglish + "," + hinglish + "," + maxLen + ",Spoken: a counter";
    }

    private static String counterF(String en, String tanglish, String hinglish, int maxLen) {
        return "reason_counter.f," + en + "," + tanglish + "," + hinglish + "," + maxLen + ",Spoken: a counter";
    }

    private static final String OK_M = counter("{price} only.", "{price} dhaan.", "{price} bas.", 30);
    private static final String OK_F = counterF("{price} only.", "{price} dhaan.", "{price} bas.", 30);

    @Test
    void aBrokenPlaceholderFails() {
        fails(release(counter("{price only.", "{price} dhaan.", "{price} bas.", 30), OK_F), "reason_counter.m (en)",
                "a broken placeholder");
        fails(release(counter("{price} only.", "price} dhaan.", "{price} bas.", 30), OK_F), "reason_counter.m (tanglish)",
                "a broken placeholder");
        fails(release(counter("{price} only.", "{price} dhaan.", "{Price} bas.", 30), OK_F), "reason_counter.m (hinglish)",
                "a broken placeholder");
    }

    @Test
    void wholePlaceholdersPass() {
        passes(release(OK_M, OK_F));
    }

    @Test
    void aPlaceholderTheGameDoesntFillFails() {
        fails(release(counter("{prize} only.", "{prize} dhaan.", "{prize} bas.", 30),
                counterF("{prize} only.", "{prize} dhaan.", "{prize} bas.", 30)), "reason_counter.m (en)", "has {prize}",
                "{price}, {n}, {percent}, {item}");
    }

    @Test
    void placeholdersThatDifferBetweenVoicesFail() {
        fails(release(counter("{price} only.", "Idhu dhaan.", "{price} bas.", 30), OK_F), "reason_counter.m (tanglish)",
                "fills in none where the English fills in {price}");
    }

    @Test
    void aLineThatFitsAsWrittenButNotFilledInFails() {
        // 21 characters as written; 24 with ₹99,99,999 in place of {price} (CL-2).
        fails(release(counter("For you: {price} only", "{price} dhaan.", "{price} bas.", 22),
                counterF("For you: {price} only", "{price} dhaan.", "{price} bas.", 22)), "reason_counter.m (en)",
                "is 24 characters with the longest values filled in", "“For you: ₹99,99,999 only”", "max_len of 22");
    }

    @Test
    void theLongestItemNameIsWhatItemIsFilledWith() {
        fails(release("ui_you_paid,{item}: you paid {price}.,,,20,Deal card"), "ui_you_paid (en)",
                "“Lamp: you paid ₹99,99,999.”");
        passes(release("ui_you_paid,{item}: you paid {price}.,,,27,Deal card"));
    }

    @Test
    void aMaxLenThatIsntANumberFails() {
        fails(release("ui_close,Close,,,twenty,Button"), "ui_close", "max_len that isn’t a whole number");
        fails(release("ui_close,Close,,,,Button"), "ui_close", "max_len that isn’t a whole number");
    }

    @Test
    void aLineWithinItsMaxLenFilledInPasses() {
        passes(release(OK_M, OK_F, "ui_close,Close,,,5,Button"));
    }

    @Test
    void aBannedWordFails() {
        fails(release("ui_luck,Jackpot day,,,24,Notice"), "ui_luck (en)", "“jackpot”", "banned/never.txt");
    }

    @Test
    void aWordThatOnlyHoldsABannedOnePasses() {
        passes(release("ui_find,A betel box and a better lamp,,,40,Notice"));
    }

    @Test
    void aBannedWordInHinglishFailsEvenInDialogue() {
        fails(release(counter("{price} only.", "{price} dhaan.", "{price} satta laga lo!", 30), OK_F),
                "reason_counter.m (hinglish)", "“satta”");
    }

    @Test
    void theTamilWordForShirtPasses() {
        passes(release(counter("{price} only.", "{price} sattai kooda.", "{price} bas.", 30),
                counterF("{price} only.", "{price} sattai kooda.", "{price} bas.", 30)));
    }

    @Test
    void aBannedPhraseFails() {
        fails(release("ui_bag,A LOOT  BOX,,,24,Notice"), "“loot box”");
        fails(release("ui_bag,Loot box,,,24,Notice"), "ui_bag (en)", "“loot box”");
    }

    @Test
    void aMenuWordInTheGamesOwnLineFails() {
        fails(release("ui_hurry,Hurry up,,,24,Button"), "ui_hurry (en)", "“hurry”", "banned/not-in-menus.txt",
                "Only a character may say it");
        fails(release("ui_oops,Oops. Couldn’t save.,,,40,Banner"), "“oops”");
    }

    @Test
    void aMenuWordACharacterSaysPasses() {
        passes(release(counter("Hurry: {price} only.", "{price} dhaan.", "{price} bas.", 30),
                counterF("Hurry: {price} only.", "{price} dhaan.", "{price} bas.", 30)));
    }

    @Test
    void anAllowedPhrasePasses() {
        passes(release("ui_game_money,Game money. No real money.,,,40,Deal card"));
    }

    @Test
    void aBannedWordOutsideTheAllowedPhraseFails() {
        fails(release("ui_real,Play for real money,,,40,Notice"), "ui_real (en)", "“real money”");
        fails(release("ui_game_money,Game money. No real money. Win real money.,,,60,Deal card"), "“real money”");
    }
}
