package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;

/**
 * DESIGN §2.7's modal card: a title, then body lines, then the actions at the bottom right, the primary
 * last; at most 400 dp wide, radius 24 with the one shadow. Its text sits 24 dp in; its actions 16 dp from the
 * sides and bottom, so a button in a corner is concentric with it: 24 = 8 + 16 (DESIGN §2.4; the owner,
 * 2026-12-01). On a screen too short for it, what's between its title and its actions scrolls, so neither ever leaves
 * the card (Phase 20). {@link ModalLayer} shows it over the scrim. Its safe action is what back does (APP-FLOW §1.7).
 */
public final class ModalCard extends Panel {

    /** The name of the button a card is there for: it shows busy while its step saves. */
    public static final String ACTION = "action";
    /** DESIGN's widest card. */
    public static final float MAX_WIDTH = 400;
    /** The card's edge to its actions: radius 24 less the buttons' 8, so their corners nest. */
    static final float ACTIONS_INSET = Space.S16;
    /** And to its text, the rest of DESIGN's 24. */
    static final float TEXT_INSET = Space.S8;

    private final Styles styles;
    private final ActionRow actions = new ActionRow(false);
    /** Everything between the title and the actions. */
    private final Table body = new Table();
    /** Whether something in the body, a list, scrolls by itself: then the rest of it stays in view, whole. */
    private boolean listScrolls;
    private Runnable onBack;
    /** How many petals fall behind it as it comes. */
    private int petals;

    public ModalCard(Styles styles, CharSequence title) {
        super(styles, false);
        this.styles = styles;
        pad(Space.MODAL, ACTIONS_INSET, ACTIONS_INSET, ACTIONS_INSET);
        // The title wraps like the lines: unwrapped, a long one at XL widened the card past a 316 dp screen
        // ("Can't open Google Play", Phase 13).
        DfLabel heading = new DfLabel(styles, title, Type.TITLE, Palette.TEXT);
        heading.setWrap(true, Align.left);
        add(heading).growX().left().padLeft(TEXT_INSET).padRight(TEXT_INSET).row();
        setTransform(true);
    }

    /** A body line, wrapped to the card: plain, muted or in its own colour. */
    public ModalCard line(CharSequence text, Type type, Color color) {
        wrapped(new DfLabel(styles, text, type, color), Space.S8);
        return this;
    }

    /** The same, for a line the voices say: a long press on it reports it (F19 AC4). */
    public ModalCard voiced(String lineId, CharSequence text, Color color) {
        wrapped(new DfLabel(styles, text, Type.BODY, color).voiced(lineId), Space.S8);
        return this;
    }

    /** A longer text as it's written, line under line, each wrapped; an empty line leaves a gap (a report; F19). */
    public ModalCard lines(String text, Type type, Color color) {
        float above = Space.S8;
        for (String one : text.split("\n")) {
            if (one.isEmpty()) {
                above = Space.S12;
                continue;
            }
            // A row each, so a crash note's hundreds are drawn only where they show.
            wrapped(new DfLabel(styles, one, type, color), above);
            above = 0;
        }
        return this;
    }

    private void wrapped(DfLabel label, float above) {
        label.setWrap(true, Align.left);
        body.add(label).growX().left().padTop(above).padLeft(TEXT_INSET).padRight(TEXT_INSET).row();
    }

    /** Any other content, between the lines and the actions. A list in its own scroll pane is what scrolls. */
    public ModalCard content(Actor actor) {
        listScrolls |= actor instanceof CardList;
        body.add(actor).growX().left().padTop(Space.S8).padLeft(TEXT_INSET).padRight(TEXT_INSET).row();
        return this;
    }

    /** An action, right-aligned with the others; add the primary last (DESIGN §2.7). */
    public ModalCard action(GameButton button) {
        actions.button(button);
        return this;
    }

    /** This many marigold petals fall behind it as it comes: what it says was earned (F23 AC3; Phase 30e). */
    public ModalCard petals(int count) {
        petals = count;
        return this;
    }

    /** Those petals, which fall once: none when it comes back from behind another card. */
    int takePetals() {
        int due = petals;
        petals = 0;
        return due;
    }

    /** What back does while this card is up: its safe choice (APP-FLOW §1.7). */
    public ModalCard onBack(Runnable safeChoice) {
        this.onBack = safeChoice;
        return this;
    }

    /** Back's safe choice, or nothing if the card has none. */
    public Runnable backAction() {
        return onBack;
    }

    /** The button this card is there for ({@link #ACTION}), or null: it has none, or no card is up. */
    public static GameButton actionOf(ModalCard card) {
        return card == null ? null : (GameButton) card.findActor(ACTION);
    }

    /** That button busy with its screen's others, spinning if it's the one tapped; nothing while no card is up. */
    public static void setBusy(ModalCard card, boolean busy, Object tapped) {
        GameButton action = actionOf(card);
        if (action != null) {
            action.setBusy(busy, action == tapped);
        }
    }

    /** Puts the body under the title and the actions under it; called once the card is complete. */
    public ModalCard done() {
        if (listScrolls) {
            add(body).grow().row();
        } else {
            add(new CardList(styles, body, 0)).grow().row();
        }
        if (actions.hasChildren()) {
            add(actions).growX().padTop(Space.BETWEEN);
        } else {
            // Nothing to nest a corner with: its text sits 24 dp from the bottom, as from the sides.
            padBottom(Space.MODAL);
        }
        return this;
    }
}
