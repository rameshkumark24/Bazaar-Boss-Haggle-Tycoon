package io.github.rameshkumark24.bazaarboss.core.share;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.rameshkumark24.bazaarboss.core.testing.Clocks;
import io.github.rameshkumark24.bazaarboss.core.testing.Content;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.logic.content.CustomerTypeDef;
import io.github.rameshkumark24.bazaarboss.logic.content.ItemDef;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealRecord;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.haggle.Direction;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What leaves the game when the player shares, down to the byte, and what they're told when it can't (F12, F18). */
class SharingTest {

    /** An ID or a link in what's sent (AB-1): a content ID, a long number, a UUID, an address of any kind. */
    private static final Pattern AN_ID = Pattern.compile("_|[0-9]{7}|[0-9a-fA-F]{8}-|://|www\\.|@|\\.com|\\.dev");

    @TempDir
    File folder;

    private final List<String> told = new ArrayList<>();
    private FakeGl gl;
    private RecordingPlatform phone;
    private Sharing sharing;
    private long nowMs;

    @BeforeEach
    void aPhone() {
        gl = new FakeGl();
        Content.useVoice(Voice.ENGLISH);
        phone = new RecordingPlatform(folder);
        sharing = PlainSharing.on(phone, () -> nowMs);
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    /** TRD §5.3: exactly these words, with the card. */
    @Test
    void aDeal_goesOutAsItsCardAndTheseWords() {
        assertTrue(share(sold("brass_lamp", 200, 1_800)));
        phone.frame();
        assertEquals(Arrays.asList("Brass lamp: bought for ₹200, sold for ₹1,800. Game money. No real money. "
                + "Bazaar Boss"), phone.texts);
        assertEquals(new File(phone.cacheDir(), "share"), phone.pictures.get(0).getParentFile());
        assertEquals(Arrays.asList("done"), told);
    }

    /** F12 AC1, AB-1: no item's words hold an ID or a link. */
    @Test
    void noDealsWords_holdAnId() {
        for (ItemDef item : Content.pack().items()) {
            String text = Sharing.dealText(sold(item.id(), 125_000, 1_250_000));
            assertFalse(AN_ID.matcher(text).find(), text);
            assertTrue(text.contains("Game money. No real money."), text);
        }
    }

    /** F18 AC2: the stats as they're sent, from a game whose seed would show if it were in them. */
    @Test
    void theStats_holdNoId_andGoExactlyAsTheyAre() {
        Game game = Game.newGame(Content.pack(), Clocks.SLICE_DAY, (seq, document) -> { }, 7_734_512_889_001L, 1);
        String text = game.records().statsText(Strings::text, "0.0.1 (1)");
        sharing.stats(text, () -> told.add("failed"));
        assertEquals(Arrays.asList(text), phone.texts);
        assertNull(phone.pictures.get(0), "words alone");
        assertFalse(AN_ID.matcher(text).find(), text);
    }

    /** A PNG can carry a date, a program's name or a place: ours holds the picture and nothing else. */
    @Test
    void theCardsFile_holdsOnlyThePicture() throws IOException {
        share(sold("brass_lamp", 200, 1_800));
        phone.frame();
        List<String> chunks = new ArrayList<>();
        try (DataInputStream png = new DataInputStream(Files.newInputStream(phone.pictures.get(0).toPath()))) {
            png.readLong();
            while (chunks.isEmpty() || !chunks.get(chunks.size() - 1).equals("IEND")) {
                int length = png.readInt();
                byte[] type = new byte[4];
                png.readFully(type);
                chunks.add(new String(type, StandardCharsets.US_ASCII));
                png.readFully(new byte[length + 4]);
            }
            assertEquals(-1, png.read(), "nothing after the end");
        }
        assertEquals(Arrays.asList("IHDR", "IDAT", "IEND"), chunks);
    }

    /** IN-1: a double tap opens one sheet, whether the second lands while it's drawn or as the sheet comes up. */
    @Test
    void aSecondTap_opensNoSecondSheet() {
        DealResult deal = sold("brass_lamp", 200, 1_800);
        assertTrue(share(deal));
        assertFalse(share(deal), "the card is still being drawn");
        phone.frame();
        assertFalse(share(deal), "the sheet is coming up");
        nowMs = Sharing.SHEET_OPENS_MS;
        assertTrue(share(deal), "back from the sheet, it can be shared again");
        phone.frame();
        assertEquals(2, phone.texts.size());
        assertEquals(2, new File(phone.cacheDir(), "share").listFiles().length, "a file each (HO-4)");
    }

    @Test
    void aSecondTapOnTheStats_opensNoSecondSheet() {
        sharing.stats("x", () -> told.add("failed"));
        sharing.stats("x", () -> told.add("failed"));
        assertEquals(1, phone.texts.size());
    }

    /** A full phone (F12): nothing is sent, the player is told, and the next try starts afresh. */
    @Test
    void aCardThatCantBeWritten_isNotSent_andSaysSo() throws IOException {
        File inTheWay = new File(phone.cacheDir(), "share");
        assertTrue(phone.cacheDir().mkdirs());
        assertTrue(inTheWay.createNewFile());
        share(sold("brass_lamp", 200, 1_800));
        phone.frame();
        assertEquals(Arrays.asList("done", "failed"), told);
        assertTrue(phone.texts.isEmpty());

        assertTrue(inTheWay.delete());
        assertTrue(share(sold("brass_lamp", 200, 1_800)));
        phone.frame();
        assertEquals(1, phone.texts.size());
    }

    @Test
    void aPhoneWithNothingToShareWith_saysSo() {
        phone.noApp = true;
        share(sold("brass_lamp", 200, 1_800));
        phone.frame();
        assertEquals(Arrays.asList("done", "failed"), told);

        told.clear();
        nowMs = Sharing.SHEET_OPENS_MS;
        sharing.stats("x", () -> told.add("failed"));
        phone.frame();
        assertEquals(Arrays.asList("failed"), told);
    }

    /** HO-4: each launch makes one of these, and it clears the last hour's cards out by itself. */
    @Test
    void aLaunch_deletesTheOldCards() {
        share(sold("brass_lamp", 200, 1_800));
        phone.frame();
        File old = phone.pictures.get(0);
        assertTrue(old.setLastModified(System.currentTimeMillis() - 2 * ShareFiles.KEPT_MS));
        PlainSharing.on(phone, () -> nowMs);
        assertFalse(old.exists());
    }

    /** F12, F22 AC6: Deepu cheers on the card while he's on, and isn't drawn at all while he's off. */
    @Test
    void deepuIsOnTheCard_onlyWhileHesOn() {
        List<Boolean> genies = new ArrayList<>();
        sharing = PlainSharing.on(phone, () -> nowMs, genies);
        assertTrue(sharing.deal(sold("brass_lamp", 200, 1_800), true, () -> told.add("done"), () -> { }));
        phone.frame();
        nowMs += Sharing.SHEET_OPENS_MS;
        assertTrue(sharing.deal(sold("brass_lamp", 200, 1_800), false, () -> told.add("done"), () -> { }));
        phone.frame();
        assertEquals(Arrays.asList(true, false), genies);
        assertEquals(Arrays.asList("done", "done"), told);
    }

    private boolean share(DealResult deal) {
        return sharing.deal(deal, true, () -> told.add("done"), () -> told.add("failed"));
    }

    private static DealResult sold(String itemId, long cost, long price) {
        DealRecord deal = new DealRecord(1, 1, itemId, Direction.BUYS, price, cost, price - cost, 0, null, price, 700,
                false, false, 0, 1);
        CustomerTypeDef type = Content.pack().customerType("shrewd_trader");
        return DealResult.of(deal, Content.pack().item(itemId), type,
                Content.pack().personality(type.personalityId()), 0);
    }
}
