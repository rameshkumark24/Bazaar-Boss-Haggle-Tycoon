package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;
import java.util.List;

/**
 * The offers so far, oldest first, each with its reason (F2 AC2): what he asked or offered and said, what you
 * offered or asked and how it landed. Nothing here can name the walk-away price: the view has none (DR7).
 *
 * <p>When the haggle's middle can't hold every round, the screen collapses it: the last two rounds stay, under
 * "Earlier offers", and a tap on that shows every round for the rest of the haggle (DV-2; DESIGN §6).
 */
final class OfferHistory extends Table {

    /** Collapsed, the history keeps this many rounds. */
    static final int KEPT_ROUNDS = 2;

    private final Styles styles;
    /** Remembers an opened history through a screen built again (a font or display-size change). */
    private final HaggleFlow flow;
    private final GameButton earlier;
    private HaggleView haggle;
    private boolean collapsed;
    private boolean expanded;

    OfferHistory(Styles styles, HaggleFlow flow) {
        this.styles = styles;
        this.flow = flow;
        top().left();
        earlier = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.EARLIER_OFFERS))
                .onTap(this::expand);
    }

    void show(HaggleView next) {
        if (haggle == null || haggle.visitId() != next.visitId()) {
            // A new customer's history starts whole; one opened before this screen was built stays open.
            collapsed = false;
            expanded = flow.historyOpened(next.visitId());
        }
        haggle = next;
        rebuild();
    }

    /** Whether collapsing would hide anything: more than two rounds, and the player hasn't asked for them all. */
    boolean canCollapse() {
        return haggle != null && !collapsed && !expanded && firstShown(haggle.offers(), true) > 0;
    }

    /** Keeps the last two rounds under "Earlier offers", for the rest of this haggle. */
    void collapse() {
        collapsed = true;
        rebuild();
    }

    boolean collapsed() {
        return collapsed;
    }

    private void expand() {
        flow.openHistory(haggle.visitId());
        expanded = true;
        collapsed = false;
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        List<HaggleView.Line> lines = haggle.offers();
        int first = firstShown(lines, collapsed);
        if (first > 0) {
            // The text button's own padding only widens its target: its words line up with the rows'.
            add(earlier).left().padLeft(-Space.S12).row();
        }
        for (int i = first; i < lines.size(); i++) {
            HaggleView.Line line = lines.get(i);
            String who = Strings.price(rowId(haggle, line.byPlayer()), line.price());
            String reason = HaggleMiddle.said(haggle, line);
            if (!line.byPlayer()) {
                reason = "“" + reason + "”";
            }
            DfLabel why = new DfLabel(styles, reason, Type.BODY, Palette.TEXT_MUTED)
                    .voiced(haggle.aboutCustomer(line.reasonId()));
            why.setWrap(true, Align.left);
            add(new DfLabel(styles, who, Type.LABEL, Palette.TEXT)).left().padTop(i == first ? 0 : Space.ROW).row();
            add(why).growX().left().row();
        }
    }

    /**
     * The index of the first line shown. Whole, the first; collapsed, the first of the last two rounds. A round
     * is one of your offers and the answer to it; the customer's opening price is a round of its own, and a
     * call-back or a last price belongs to the round it answers.
     */
    static int firstShown(List<HaggleView.Line> lines, boolean collapsed) {
        if (!collapsed) {
            return 0;
        }
        int rounds = 0;
        for (int i = lines.size() - 1; i > 0; i--) {
            if (lines.get(i).byPlayer() && ++rounds == KEPT_ROUNDS) {
                return i;
            }
        }
        return 0;
    }

    /** Whose price it was: "He asked" and "You offered" when buying; "He offered" and "You asked" when selling. */
    static String rowId(HaggleView haggle, boolean byPlayer) {
        if (byPlayer) {
            return haggle.buying() ? UiLine.YOU_OFFERED : UiLine.YOU_ASKED;
        }
        return haggle.aboutCustomer(haggle.buying() ? UiLine.ASKED : UiLine.OFFERED);
    }
}
