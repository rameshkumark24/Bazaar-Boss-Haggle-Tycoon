package io.github.rameshkumark24.bazaarboss.core.auction;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GenieCorner;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.MoodFace;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.auction.AuctionView;
import io.github.rameshkumark24.bazaarboss.logic.content.LineId;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The auction's middle (DESIGN §7's auction; Phase 17), which scrolls when it doesn't fit: the save's error banner;
 * the two rivals, each a face and a word (DESIGN §10, 5); the lot, its peeked items with their drawings while the
 * peek runs, covered while paused (HE-11); the price and who leads; and the time left in figures and as a bar.
 * {@link #show} builds the rows when the auction changes; {@link #clock}, every frame, changes only the time's text
 * and bar, from text made once, so nothing is made per frame (LLD §6).
 */
final class AuctionMiddle extends Table {

    private static final float BAR_HEIGHT = Space.S8;

    private final Styles styles;
    private final PlatformServices platform;
    private final DfLabel title;
    private final Table faces = new Table();
    private final Table priceRow = new Table();
    private Cell<Actor> errorRow;
    private Actor error;
    private boolean tight;
    private final List<RivalTile> rivals = new ArrayList<>();
    /** Deepu, at the rivals' right (F22; Phase 30d); null while it's turned off. No tap: the time is running. */
    private final GenieCorner genie;
    private final DfLabel lotLine;
    private final Table lotItems = new Table();
    private final PriceTag priceTag;
    private long priceShown;
    private final DfLabel leaderLine;
    private final DfLabel saidLine;
    private final DfLabel clockLabel;
    private final Bar bar;
    /** "4.6 s", by tenths; "The peek: 7 s left", by seconds: made once, so a frame makes nothing. */
    private String[] countdownText = new String[0];
    private String[] peekText = new String[0];
    private boolean peeking;
    private boolean lotHidden;
    private int peekMs = 1;
    private int countdownFullMs = 1;
    private int tenthShown = -1;
    private int secondShown = -1;

    AuctionMiddle(Styles styles, PlatformServices platform) {
        this.styles = styles;
        this.platform = platform;
        title = label(Strings.text(UiLine.AUCTION_TITLE), Type.TITLE, Palette.TEXT);
        for (int i = 0; i < styles.rivalFaces.size(); i++) {
            RivalTile tile = new RivalTile(styles, platform, i);
            rivals.add(tile);
            faces.add(tile).top().left().padRight(i == 0 ? Space.S24 : 0);
        }
        genie = styles.genie == null ? null : new GenieCorner(styles, null);
        faces.add(genie).grow().padLeft(Space.S16);
        lotLine = label("", Type.LABEL, Palette.TEXT);
        lotItems.top().left();
        // The price on the bazaar's price tag (component 4; DESIGN §10, 15), and the countdown on its row, so at XL
        // text on a small phone the clock is in view with the price, not below the fold (§10, 12; Phase 17's proof).
        priceTag = new PriceTag(styles);
        priceTag.setCaption(Strings.text(UiLine.PRICE_NOW));
        clockLabel = new DfLabel(styles, "", Type.AMOUNT, Palette.TEXT);
        priceRow.add(priceTag).left().bottom();
        priceRow.add().expandX();
        priceRow.add(clockLabel).right().bottom().padLeft(Space.S16);
        leaderLine = label("", Type.BODY, Palette.TEXT_MUTED);
        saidLine = label("", Type.BODY, Palette.TEXT);
        bar = new Bar(styles);
        // A game reopened on the auction's result has no price to show; the screen's fade out would show an empty tag.
        priceTag.setVisible(false);
        bar.setVisible(false);
        top().left();
        build();
    }

    /**
     * On a short screen (K25; Phase 23a) the lot leads, then its price, who leads and the time: what a bid is decided
     * on. The rivals come last, their faces smaller.
     */
    void fit(boolean tight) {
        if (tight == this.tight) {
            return;
        }
        this.tight = tight;
        for (RivalTile tile : rivals) {
            tile.fit(tight);
        }
        build();
    }

    private void build() {
        clearChildren();
        errorRow = add((Actor) null).growX();
        row();
        showError(error);
        add(title).growX().left().row();
        if (!tight) {
            add(faces).growX().padTop(Space.S16).row();
        }
        float between = tight ? Space.S16 : Space.BETWEEN;
        add(lotLine).growX().left().padTop(tight ? Space.S8 : Space.BETWEEN).row();
        add(lotItems).growX().left().row();
        add(priceRow).growX().padTop(between).row();
        add(leaderLine).growX().left().padTop(Space.S4).row();
        add(bar).growX().height(BAR_HEIGHT).padTop(Space.S8).row();
        // Under the price and the time, so the longest line moves neither (Phase 27).
        add(saidLine).growX().left().padTop(Space.S16).row();
        if (tight) {
            add(faces).growX().padTop(between).padBottom(Space.S16).row();
        }
    }

    /** The save's error banner at the top, or none (F15 AC4; DESIGN §2.7, row 10). */
    void showError(Actor banner) {
        error = banner;
        if (banner == null) {
            errorRow.clearActor();
            errorRow.padBottom(0);
        } else {
            errorRow.setActor(banner);
            errorRow.padBottom(Space.BETWEEN);
        }
        invalidateHierarchy();
    }

    /** The auction as it changed; {@code covered} while a card is over it, so the peek can't be studied (HE-11). */
    void show(AuctionView view, boolean covered) {
        if (view.peekMs() != peekMs || view.countdownFullMs() != countdownFullMs || countdownText.length == 0) {
            makeTimeText(view.peekMs(), view.countdownFullMs());
        }
        peeking = view.peeking();
        lotHidden = covered || view.paused();
        for (int i = 0; i < rivals.size() && i < view.rivals().size(); i++) {
            rivals.get(i).show(view.rivals().get(i));
        }
        if (genie != null) {
            genie.show(GenieWords.auction(view));
        }
        showLot(view);
        priceTag.setVisible(true);
        bar.setVisible(true);
        // A bid moves the price, and the tag swings: who bid, and how much, is what the player watches for (Phase 30e).
        if (!view.peeking() && priceShown > 0 && view.price() > priceShown) {
            priceTag.moveTo(view.price(), null);
        } else {
            priceTag.setAmount(view.price());
        }
        priceShown = view.price();
        leaderLine.setText(leaderLine(view));
        AuctionView.Said said = view.said();
        saidLine.voiced(said == null ? null : said.lineId()).setText(said == null ? "" : saidLine(said));
        tenthShown = -1;
        secondShown = -1;
        clock(view.peekRemainingMs(), view.countdownMs());
        invalidateHierarchy();
    }

    /** One genie at a time: this one waits while a card has it, or covers the auction. */
    void showGenie(boolean here) {
        if (genie != null) {
            genie.setVisible(here);
        }
    }

    /** The time left, every frame: the peek's or the countdown's. Text changes from what was made once. */
    void clock(int peekRemainingMs, int countdownMs) {
        if (peeking) {
            int seconds = Math.min(peekText.length - 1, (peekRemainingMs + 999) / 1_000);
            if (seconds != secondShown && !lotHidden) {
                secondShown = seconds;
                lotLine.setText(peekText[seconds]);
            }
            if (tenthShown != -2) {
                tenthShown = -2;
                clockLabel.setText("");
            }
            bar.show(peekRemainingMs, peekMs);
            return;
        }
        int tenths = Math.min(countdownText.length - 1, (countdownMs + 99) / 100);
        if (tenths != tenthShown) {
            tenthShown = tenths;
            clockLabel.setText(countdownText[tenths]);
        }
        bar.show(countdownMs, countdownFullMs);
    }

    private void makeTimeText(int peekFullMs, int countdownFull) {
        peekMs = peekFullMs;
        countdownFullMs = countdownFull;
        peekText = new String[peekFullMs / 1_000 + 2];
        for (int i = 0; i < peekText.length; i++) {
            peekText[i] = Strings.count(UiLine.PEEK_LEFT, i);
        }
        countdownText = new String[countdownFull / 100 + 2];
        for (int i = 0; i < countdownText.length; i++) {
            countdownText[i] = Strings.fill(Strings.text(UiLine.COUNTDOWN), "n",
                    String.format(Locale.ROOT, "%d.%d", i / 10, i % 10));
        }
    }

    private void showLot(AuctionView view) {
        lotItems.clearChildren();
        if (lotHidden) {
            lotLine.setText(Strings.text(UiLine.LOT_COVERED));
            return;
        }
        if (!view.peeking()) {
            lotLine.setText(Strings.count(UiLine.LOT_SIZE, view.lotSize()));
            return;
        }
        for (AuctionView.Item item : view.shown()) {
            Table row = new Table();
            row.add(new ItemPicture(styles, platform, ItemPicture.ROW).show(item.artKit())).top().padRight(Space.ROW);
            Table words = new Table();
            words.add(label(Strings.text(item.itemLineId()), Type.BODY, Palette.TEXT)).growX().left().row();
            words.add(label(Strings.condition(item.condition()), Type.CAPTION, Palette.TEXT_MUTED)).growX().left();
            row.add(words).growX().left();
            lotItems.add(row).growX().left().padTop(Space.ROW).row();
        }
        lotItems.add(label(Strings.count(UiLine.PEEK_UNSEEN, view.lotSize() - view.shown().size()), Type.BODY,
                Palette.TEXT_MUTED)).growX().left().padTop(Space.ROW).row();
    }

    /** Who leads, or where bidding opens before anyone has bid (F5 AC2). */
    static String leaderLine(AuctionView view) {
        switch (view.leader()) {
            case PLAYER:
                return Strings.text(UiLine.YOU_LEAD);
            case RIVAL:
                return Strings.rival(UiLine.RIVAL_LEADS, view.leaderNameLineId());
            default:
                return Strings.price(UiLine.OPENING_BID, view.price());
        }
    }

    /** What a rival says, after their name: "Murugan: “₹550. Write it down.”" (F5; Phase 27). */
    static String saidLine(AuctionView.Said said) {
        return Strings.said(said.speakerNameLineId(), Strings.price(said.lineId(), said.price()));
    }

    private DfLabel label(String text, Type type, Color color) {
        DfLabel label = new DfLabel(styles, text, type, color);
        label.setWrap(true, Align.left);
        return label;
    }

    /** A rival: their face, their name, and a word for where they stand, as a customer's mood has (DESIGN §10, 5). */
    private static final class RivalTile extends Table {
        private final MoodFace face;
        private final DfLabel name;
        private final DfLabel word;
        private final Cell<DfLabel> wordRow;

        RivalTile(Styles styles, PlatformServices platform, int index) {
            face = new MoodFace(styles, platform, styles.rivalFaces.get(index));
            name = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
            word = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
            add(face).left().row();
            add(name).left().padTop(Space.S8).row();
            wordRow = add(word).left().padTop(Space.S4);
        }

        void fit(boolean tight) {
            face.setFaceSize(tight ? MoodFace.SMALL : MoodFace.SIZE);
            wordRow.padTop(tight ? 0 : Space.S4);
            invalidate();
        }

        void show(AuctionView.Rival rival) {
            // A rival's look comes from their id and gender, so they're the same every morning (Phase 17).
            face.show(rival.rivalDefId().hashCode(), rival.woman(),
                    rival.leads() ? LineId.MOOD_PLEASED : rival.out() ? LineId.MOOD_ANNOYED : LineId.MOOD_FIRM);
            name.setText(Strings.text(rival.nameLineId()));
            word.setText(Strings.text(rival.leads() ? UiLine.RIVAL_LEADING
                    : rival.out() ? UiLine.RIVAL_OUT : UiLine.RIVAL_BIDDING));
        }
    }

    /** The time left as a bar, its fill shrinking (F5 AC1, AC2). Nothing is made per frame. */
    private static final class Bar extends WidgetGroup {
        private final Image track;
        private final Image fill;
        private float share = 1;

        Bar(Styles styles) {
            track = new Image(styles.drawables.rounded(Radius.R4, Palette.SURFACE_TONAL));
            fill = new Image(styles.drawables.rounded(Radius.R4, Palette.TEXT_MUTED));
            addActor(track);
            addActor(fill);
        }

        void show(int left, int full) {
            float next = full <= 0 ? 0 : Math.max(0, Math.min(1, left / (float) full));
            if (next != share) {
                share = next;
                fill.setWidth(getWidth() * share);
            }
        }

        @Override
        public void layout() {
            track.setBounds(0, 0, getWidth(), getHeight());
            fill.setBounds(0, 0, getWidth() * share, getHeight());
        }

        @Override
        public float getPrefHeight() {
            return BAR_HEIGHT;
        }
    }
}
