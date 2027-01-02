package io.github.rameshkumark24.bazaarboss.core.share;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import io.github.rameshkumark24.bazaarboss.core.art.GenieArt;
import io.github.rameshkumark24.bazaarboss.core.art.ItemKit;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.ArtWorker;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.function.LongSupplier;

/**
 * What the player sends out of the game, always through Android's share sheet (PRD F12, F18; TRD §5.3): a deal's card
 * with its words, or their stats. Nothing goes by itself, and the game never hears where it went. The slow parts, the
 * item's drawing and the file, are the art worker's; the card itself is drawn on the render thread, which all of this is
 * called on. One share at a time.
 */
public final class Sharing {

    /** Draws a deal's card, on the render thread. */
    interface Painter {
        /** How large it wants the item's drawing, in pixels a side. */
        int itemPixels();

        /** And Deepu's. */
        int geniePixels();

        /** The card, with this item's drawing in it, and Deepu's, or null while he's off. The caller disposes them all. */
        Pixmap paint(DealResult deal, Pixmap item, Pixmap genie);
    }

    /** While the sheet comes up, a second tap would open a second one over it. */
    static final long SHEET_OPENS_MS = 1_000L;

    private final PlatformServices platform;
    private final Executor worker;
    private final Painter painter;
    private final LongSupplier monotonicMs;
    private final ShareFiles files;
    private boolean drawing;
    private boolean opened;
    private long openedAtMs;

    /** One for each launch: it deletes the cards of an hour ago first, off the frame (HO-4). */
    public Sharing(PlatformServices platform, Fonts fonts) {
        this(platform, ArtWorker.get(), new DealCardPicture(fonts), () -> System.nanoTime() / 1_000_000L);
    }

    Sharing(PlatformServices platform, Executor worker, Painter painter, LongSupplier monotonicMs) {
        this.platform = platform;
        this.worker = worker;
        this.painter = painter;
        this.monotonicMs = monotonicMs;
        files = new ShareFiles(platform.cacheDir());
        worker.execute(() -> files.deleteOld(System.currentTimeMillis()));
    }

    /** Where the shared cards are: Start over deletes it (F17). */
    public static File folder(File cacheDir) {
        return new File(cacheDir, "share");
    }

    /**
     * Share deal (F12): draws the card, writes it, and opens the share sheet with it.
     *
     * @param genie whether Deepu cheers on it: not while he's off in Settings (F22 AC6)
     * @param done runs once, when the drawing is over: the share sheet is about to open, or the share has failed
     * @param failed runs after it if the deal couldn't be shared: nothing was sent
     * @return whether it started: not while another share is on its way
     */
    public boolean deal(DealResult deal, boolean genie, Runnable done, Runnable failed) {
        if (busy()) {
            return false;
        }
        drawing = true;
        worker.execute(() -> {
            Pixmap item = ItemKit.draw(deal.artKit(), painter.itemPixels()).toPixmap();
            Pixmap cheer = genie ? ItemKit.draw(GenieArt.SHARED, painter.geniePixels()).toPixmap() : null;
            platform.post(() -> {
                Pixmap card = painter.paint(deal, item, cheer);
                item.dispose();
                if (cheer != null) {
                    cheer.dispose();
                }
                worker.execute(() -> write(card, dealText(deal), done, failed));
            });
        });
        return true;
    }

    /** Share, on the stats' preview (F18): exactly the words the player has just read. */
    public void stats(String text, Runnable failed) {
        if (!busy()) {
            sheetOpens();
            platform.shareText(text, failed);
        }
    }

    /** The words that go with the card (TRD §5.3): what a player reads beside it, and nothing about them. */
    static String dealText(DealResult deal) {
        String text = Strings.fill(Strings.text(UiLine.SHARE_DEAL_TEXT), "item", Strings.text(deal.itemLineId()));
        return Strings.fill(Strings.fill(text, "paid", IndianNumberFormat.rupees(deal.costBasis())), "price",
                IndianNumberFormat.rupees(deal.price()));
    }

    /** On the worker: the card's file, then the sheet, or what went wrong, on the render thread. */
    private void write(Pixmap card, String text, Runnable done, Runnable failed) {
        File file;
        try {
            file = files.write(card, System.currentTimeMillis());
        } catch (IOException e) {
            // Most likely a full phone. The player is told; nothing was sent, and nothing in the game changed.
            Gdx.app.error("BazaarBoss", "couldn't write the deal card", e);
            platform.post(() -> {
                drawing = false;
                done.run();
                failed.run();
            });
            return;
        } finally {
            card.dispose();
        }
        platform.post(() -> {
            drawing = false;
            sheetOpens();
            done.run();
            platform.shareImage(file, text, failed);
        });
    }

    private boolean busy() {
        return drawing || (opened && monotonicMs.getAsLong() - openedAtMs < SHEET_OPENS_MS);
    }

    private void sheetOpens() {
        opened = true;
        openedAtMs = monotonicMs.getAsLong();
    }
}
