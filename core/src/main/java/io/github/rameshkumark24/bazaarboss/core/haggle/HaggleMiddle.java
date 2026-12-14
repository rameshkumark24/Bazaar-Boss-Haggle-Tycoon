package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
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
 * are and which way the deal goes, their mood word, the reason it moved and their patience; the item, its
 * condition and market price, and its price tag, so the anchor shows without scrolling (DESIGN, "the goods
 * first"); what they say; and the offers so far. It renders a {@link HaggleView} and decides nothing. Split
 * from {@link HaggleScreen} in Phase 12a (BUILD-PLAN K17).
 */
final class HaggleMiddle extends Table {

    private final MoodFace face;
    private final DfLabel who;
    private final DfLabel mood;
    private final DfLabel reason;
    /** The reason's row: empty, and no height, before the first offer. */
    private final Cell<DfLabel> reasonRow;
    private final PatienceMeter patience;
    private final SpeechLine speech;
    private final DfLabel item;
    /** Under the item's name: its condition and market price (F2; Phase 12a). */
    private final DfLabel worth;
    private final PriceTag tag;
    private final OfferHistory history;
    /**
     * A lasting error banner ("Couldn't save…"), then a first-time hint, at the top so they scroll with the rest:
     * at XL text on a 316 dp phone either is taller than the room above the panel, which covered them when they
     * sat above the middle (DESIGN §2; the error banner Phase 13). Empty, and no height, without one.
     */
    private final Cell<Actor> errorRow;
    private final Cell<Actor> hintRow;

    HaggleMiddle(Styles styles, HaggleFlow flow, PlatformServices platform) {
        face = new MoodFace(styles, platform);
        who = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        // "Antique collector, selling to you" is wider than the column beside the face, even at M text: it wraps.
        who.setWrap(true, Align.left);
        mood = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        reason = new DfLabel(styles, "", Type.BODY, Palette.TEXT_MUTED);
        reason.setWrap(true, Align.left);
        patience = new PatienceMeter(styles);
        Table about = new Table();
        about.add(who).growX().left().row();
        about.add(mood).left().row();
        reasonRow = about.add(reason).growX().left();
        about.row();
        about.add(patience).growX().left().padTop(Space.S8);
        Table customer = new Table();
        customer.add(face).size(MoodFace.SIZE).top().padRight(Space.S12);
        customer.add(about).growX().top();

        speech = new SpeechLine(styles);
        item = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        item.setWrap(true, Align.left);
        worth = new DfLabel(styles, "", Type.CAPTION, Palette.TEXT_MUTED);
        worth.setWrap(true, Align.left);
        Table named = new Table();
        named.add(item).growX().left().row();
        named.add(worth).growX().left().padTop(Space.S4);
        tag = new PriceTag(styles);
        Table goods = new Table();
        goods.add(named).growX().left().padRight(Space.S12);
        goods.add(tag).right().padRight(Space.S8);
        history = new OfferHistory(styles, flow);

        top().left();
        errorRow = add((Actor) null).growX();
        row();
        hintRow = add((Actor) null).growX();
        row();
        add(customer).growX().row();
        add(goods).growX().padTop(Space.BETWEEN).row();
        add(speech).growX().padTop(Space.BETWEEN).row();
        add(history).growX().padTop(Space.BETWEEN).padBottom(Space.S16).row();
    }

    /** The error banner at the top of the middle, or none. */
    void showError(Actor banner) {
        show(errorRow, banner);
    }

    /** The hint at the top of the middle, under any error banner, or none. */
    void showHint(Actor hint) {
        show(hintRow, hint);
    }

    private void show(Cell<Actor> row, Actor banner) {
        if (banner == null) {
            row.clearActor();
            row.padBottom(0);
        } else {
            row.setActor(banner);
            row.padBottom(Space.BETWEEN);
        }
        invalidateHierarchy();
    }

    /** The offers so far: DV-2 folds the older rounds when the middle can't hold them. */
    OfferHistory history() {
        return history;
    }

    /** "Good condition, market price ₹560": the anchor a price is judged against (F2; Phase 12a). */
    static String worthLine(int condition, long marketPrice) {
        return Strings.fill(Strings.price(Strings.WORTH, marketPrice), "condition", Strings.condition(condition));
    }

    /**
     * "Shrewd trader, selling to you": who's here, and which way the deal goes, from the customer's side (F2;
     * Phase 12a). The player buying means the customer is selling.
     */
    static String whoLine(boolean playerBuying, String customerLineId) {
        return Strings.fill(Strings.text(playerBuying ? Strings.SELLING_TO_YOU : Strings.BUYING_FROM_YOU),
                "customer", Strings.text(customerLineId));
    }

    void show(HaggleView haggle) {
        face.show(haggle.lookSeed(), haggle.customerIsWoman(), haggle.moodWordId());
        who.setText(whoLine(haggle.buying(), haggle.customerLineId()));
        mood.setText(Strings.text(haggle.aboutCustomer(haggle.moodWordId())));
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
            reason.setText(Strings.price(haggle.aboutCustomer(offered.reasonId()), offered.price()));
            reasonRow.setActor(reason);
        }
        patience.show(haggle.patience(), haggle.patienceMax());
        speech.say(said == null ? "" : Strings.price(haggle.aboutCustomer(said.reasonId()), said.price()));
        item.setText(Strings.text(haggle.itemLineId()));
        worth.setText(worthLine(haggle.condition(), haggle.marketPrice()));
        // Their price, both ways: "He asks" from a seller, "She offers" from a buyer.
        tag.setCaption(Strings.text(haggle.aboutCustomer(haggle.buying() ? Strings.ASKS : Strings.OFFERS)));
        tag.setAmount(haggle.priceOnTable());
        history.show(haggle);
    }
}
