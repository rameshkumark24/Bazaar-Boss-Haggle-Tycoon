package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.GoodsRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.MoodFace;
import io.github.rameshkumark24.bazaarboss.core.ui.PatienceMeter;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.SpeechLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;

/**
 * The haggle's middle, which scrolls when it doesn't fit (PRD F2; DESIGN §2.7): the customer's face, who they
 * are and which way the deal goes, their mood word, the reason it moved and their patience; what they say; the
 * item, its condition and market price, and its price tag; and the offers so far. While a hint about the goods takes
 * the room, they come before what the customer says, so the market price it speaks of shows without scrolling (DESIGN,
 * "the words, then the goods"; Phase 30h). It renders a {@link HaggleView} and decides nothing. Split
 * from {@link HaggleScreen} in Phase 12a (BUILD-PLAN K17). Phase 15 leads the goods with the item's drawing,
 * puts Inspect under them, and marks a found-out fake ({@link GoodsRow}; DESIGN §2.7, "Items and Inspect").
 */
final class HaggleMiddle extends Table {

    private final MoodFace face;
    private final DfLabel who;
    private final DfLabel mood;
    private final DfLabel reason;
    /** The reason's row: empty, and no height, before the first offer. */
    private final Cell<DfLabel> reasonRow;
    private final PatienceMeter patience;
    private final Cell<PatienceMeter> patienceRow;
    private final SpeechLine speech;
    private final ItemPicture picture;
    private final DfLabel item;
    /** Under the item's name: its condition and market price (F2; Phase 12a), or a found-out fake's scrap value. */
    private final DfLabel worth;
    /** Under that, while the player sells: "You paid ₹420", which only they see (PRD F2; Phase 30b). */
    private final DfLabel paid;
    private final Cell<DfLabel> paidRow;
    private final GoodsRow goods;
    /** Opens Inspect, which is free: only its "Look closer" costs patience (Q4; Phase 15). */
    private final GameButton inspect;
    private final OfferHistory history;
    private final Table customer = new Table();
    /** Beside the face, under who they are: the mood word, the reason it moved and their patience. */
    private final Table about = new Table();
    /** What's in sight, and a little more: {@link #setCullingArea}. */
    private final Rectangle near = new Rectangle();
    private boolean tight;
    private boolean stacked;
    /** What it showed last. */
    private HaggleView before;
    /**
     * A lasting error banner ("Couldn't save…"), then a first-time hint, at the top so they scroll with the rest:
     * at XL text on a 316 dp phone either is taller than the room above the panel, which covered them when they
     * sat above the middle (DESIGN §2; the error banner Phase 13). Empty, and no height, without one.
     */
    private Cell<Actor> errorRow;
    private Cell<Actor> hintRow;
    private Actor error;
    private Actor hint;
    private boolean hintAboutTheGoods;

    HaggleMiddle(Styles styles, HaggleFlow flow, PlatformServices platform) {
        face = new MoodFace(styles, platform);
        who = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        // "Antique collector, selling to you" is wider than the column beside the face, even at M text: it wraps.
        who.setWrap(true, Align.left);
        mood = new DfLabel(styles, "", Type.TITLE, Palette.TEXT);
        reason = new DfLabel(styles, "", Type.BODY, Palette.TEXT_MUTED);
        reason.setWrap(true, Align.left);
        patience = new PatienceMeter(styles);
        about.add(mood).left().row();
        reasonRow = about.add(reason).growX().left();
        about.row();
        patienceRow = about.add(patience).growX().left();

        speech = new SpeechLine(styles);
        picture = new ItemPicture(styles, platform, ItemPicture.LARGE);
        item = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        item.setWrap(true, Align.left);
        worth = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        worth.setWrap(true, Align.left);
        PriceTag tag = new PriceTag(styles);
        inspect = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(UiLine.INSPECT));
        inspect.onTap(() -> flow.openInspect(inspect));
        Table named = new Table();
        named.add(item).growX().left().row();
        named.add(worth).growX().left().padTop(Space.S4).row();
        paid = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT);
        paidRow = named.add(paid).left();
        goods = new GoodsRow(picture, named, tag, inspect, item, worth, paid);
        history = new OfferHistory(styles, flow);

        top().left();
        build();
    }

    /**
     * How the middle sits on this screen (K14, K35; Phase 23a): on a short one a smaller face and drawing and closer
     * groups, and at XL text on a narrow one, where the goods take three rows, what they say straight after the face
     * even with a hint up, and who they are on a line of its own over it: a regular's greeting takes four lines (K32).
     *
     * @param stacked the text is that large for the width
     */
    void fit(boolean tight, boolean stacked) {
        if (tight == this.tight && stacked == this.stacked) {
            return;
        }
        this.tight = tight;
        this.stacked = stacked;
        face.setFaceSize(tight ? MoodFace.SMALL : MoodFace.SIZE);
        mood.setType(tight ? Type.LABEL : Type.TITLE);
        goods.setTight(tight);
        inspect.tight(tight);
        build();
    }

    private void build() {
        clearChildren();
        patienceRow.padTop(tight ? Space.S4 : Space.S8);
        float between = tight ? Space.S16 : Space.BETWEEN;
        errorRow = add((Actor) null).growX();
        row();
        hintRow = add((Actor) null).growX();
        row();
        show(errorRow, error);
        show(hintRow, hint);
        buildCustomer();
        add(customer).growX().row();
        boolean wordsFirst = wordsFirst();
        speech.onPaper(wordsFirst ? (tight ? MoodFace.SMALL : MoodFace.SIZE) / 2 : SpeechLine.NO_TAIL, tight);
        add(wordsFirst ? speech : goods).growX().padTop(stacked ? Space.S8 : between).row();
        add(wordsFirst ? goods : speech).growX().padTop(between).row();
        add(history).growX().padTop(between).padBottom(Space.S16).row();
    }

    /**
     * Whether what they say comes right under their face, where its tail points at who says it. A hint takes the room
     * of one of the two: one about the goods puts them first, so they're in sight as it's read.
     */
    private boolean wordsFirst() {
        return stacked || !hintAboutTheGoods;
    }

    private void buildCustomer() {
        customer.clearChildren();
        Table beside = about;
        if (stacked) {
            customer.add(who).colspan(2).growX().left().row();
        } else {
            beside = new Table();
            beside.add(who).growX().left().row();
            beside.add(about).growX().left();
        }
        customer.add(face).top().padRight(Space.S12);
        customer.add(beside).growX().top();
    }

    /** The error banner at the top of the middle, or none. */
    void showError(Actor banner) {
        error = banner;
        show(errorRow, banner);
    }

    /**
     * The hint at the top of the middle, under any error banner, or none.
     *
     * @param aboutTheGoods it speaks of the item, its price or Inspect
     */
    void showHint(Actor banner, boolean aboutTheGoods) {
        boolean wordsWereFirst = wordsFirst();
        hint = banner;
        hintAboutTheGoods = aboutTheGoods;
        show(hintRow, banner);
        if (wordsFirst() != wordsWereFirst) {
            build();
        }
    }

    private void show(Cell<Actor> row, Actor banner) {
        if (banner == null) {
            row.clearActor();
            row.padBottom(0);
        } else {
            row.setActor(banner);
            row.padBottom(tight ? Space.S16 : Space.BETWEEN);
        }
        invalidateHierarchy();
    }

    /**
     * Where the middle starts so that all they say is in sight, in dp down from its top: past who they are, read as
     * they arrived, when a round's reason pushes the end of it under the panel (XL text on a 316 dp phone; Phase 26).
     * 0 when it fits, and when a banner is above them: that's read first.
     */
    float startFor(float room) {
        boolean fits = getHeight() - speech.getY() + speech.paperUnder() <= room;
        return fits || !stacked || error != null || hint != null ? 0 : who.getHeight();
    }

    /**
     * The scroll's own rule is to skip what's out of its sight, by its bounds. The paper behind what they say reaches
     * past the line's, so it's drawn until all of it is gone (Phase 30h).
     */
    @Override
    public void setCullingArea(Rectangle area) {
        super.setCullingArea(area == null ? null : near.set(area.x, area.y - Space.S16, area.width,
                area.height + 2 * Space.S16));
    }

    /** The offers so far: DV-2 folds the older rounds when the middle can't hold them. */
    OfferHistory history() {
        return history;
    }

    /** Inspect's button: the screen rests it with the other controls. */
    GameButton inspectButton() {
        return inspect;
    }

    /** "Good condition, market price ₹560": the anchor a price is judged against (F2; Phase 12a). */
    static String worthLine(int condition, long marketPrice) {
        return Strings.fill(Strings.price(UiLine.WORTH, marketPrice), "condition", Strings.condition(condition));
    }

    /**
     * "Good condition, but fake: worth ₹150 as scrap": a fake the player has found out, at its scrap value, which
     * logic gives as its market price (PRD F4, the owner 2026-12-15).
     */
    static String fakeWorthLine(int condition, long scrapValue) {
        return Strings.fill(Strings.price(UiLine.WORTH_FAKE, scrapValue), "condition", Strings.condition(condition));
    }

    /** Whose price is on the table, their price both ways: "He asks" from a seller, "She offers" from a buyer. */
    static String priceCaption(HaggleView haggle) {
        return Strings.text(haggle.aboutCustomer(haggle.buying() ? UiLine.ASKS : UiLine.OFFERS));
    }

    /**
     * "Shrewd trader, selling to you": who's here, and which way the deal goes, from the customer's side (F2;
     * Phase 12a). The player buying means the customer is selling.
     */
    static String whoLine(boolean playerBuying, String customerLineId) {
        return Strings.fill(Strings.text(playerBuying ? UiLine.SELLING_TO_YOU : UiLine.BUYING_FROM_YOU),
                "customer", Strings.text(customerLineId));
    }

    void show(HaggleView haggle) {
        // The same customer, who has just answered: what moved shows that it did (F23; Phase 30e).
        boolean answered = before != null && before.lookSeed() == haggle.lookSeed()
                && haggle.offers().size() > before.offers().size();
        if (answered) {
            face.showAnswer(haggle.lookSeed(), haggle.customerIsWoman(), haggle.moodWordId(), haggle.landed());
        } else {
            face.show(haggle.lookSeed(), haggle.customerIsWoman(), haggle.moodWordId());
        }
        who.setText(whoLine(haggle.buying(), haggle.customerLineId()));
        String moodId = haggle.aboutCustomer(haggle.moodWordId());
        mood.voiced(moodId).setText(Strings.text(moodId));
        HaggleView.Line said = null;
        HaggleView.Line offered = null;
        for (HaggleView.Line line : haggle.offers()) {
            if (line.byPlayer()) {
                offered = line;
            } else {
                said = line;
            }
        }
        // One line explains the mood: how your last offer landed (F2 AC1). None before your first.
        if (offered == null) {
            reasonRow.clearActor();
        } else {
            String reasonId = offered.lineId();
            reason.voiced(reasonId).setText(Strings.price(reasonId, offered.price()));
            reasonRow.setActor(reason);
        }
        patience.show(haggle.patience(), haggle.patienceMax());
        speech.say(said == null ? null : said.lineId(), said == null ? "" : said(haggle, said));
        picture.show(haggle.artKit());
        item.setText(Strings.text(haggle.itemLineId()));
        // Nothing differs from a genuine one until a found clue gives it away (F4: never without an inspection).
        if (haggle.knownFake()) {
            worth.setText(fakeWorthLine(haggle.condition(), haggle.marketPrice()));
            worth.setTextColor(Palette.LOSS);
        } else {
            worth.setText(worthLine(haggle.condition(), haggle.marketPrice()));
            worth.setTextColor(Palette.TEXT_MUTED);
        }
        if (haggle.buying()) {
            paid.setText("");
            paidRow.clearActor();
        } else {
            paid.setText(Strings.price(UiLine.PAID_FOR_IT, haggle.paid()));
            paidRow.setActor(paid);
        }
        if (answered && before.priceOnTable() != haggle.priceOnTable()) {
            goods.movePrice(priceCaption(haggle), haggle.priceOnTable(), changeLine(before, haggle));
        } else {
            goods.showPrice(priceCaption(haggle), haggle.priceOnTable());
        }
        history.show(haggle);
        before = haggle;
    }

    /** "₹35 down" as a seller's price falls, "₹35 up" as a buyer's rises; null when it didn't move the player's way. */
    static String changeLine(HaggleView before, HaggleView now) {
        long better = now.buying() ? before.priceOnTable() - now.priceOnTable()
                : now.priceOnTable() - before.priceOnTable();
        return better <= 0 ? null : Strings.price(now.buying() ? UiLine.PRICE_DOWN : UiLine.PRICE_UP, better);
    }

    /** What the customer says with this price: a regular's first line names the item of the last deal (F3 AC2). */
    static String said(HaggleView haggle, HaggleView.Line line) {
        String words = Strings.price(line.lineId(), line.price());
        String remembered = haggle.rememberedItemLineId();
        return remembered == null ? words : Strings.fill(words, "item", Strings.text(remembered));
    }
}
