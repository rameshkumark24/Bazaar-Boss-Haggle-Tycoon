package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A card taller than the screen (XL text on a small phone): its title and its actions stay on it, and what's between
 * them scrolls. Without that they slid under the phone's own bars, the way out with them (Phase 20, the deal card).
 */
class ModalCardTest {

    private static final float PHONE_WIDTH = 316;
    private static final float PHONE_HEIGHT = 600;
    /** Layout sums floats: a hair over isn't over. */
    private static final float HAIR = 0.01f;

    @TempDir
    File folder;

    private FakeGl gl;
    private Styles styles;
    private GameButton next;

    @BeforeEach
    void styles() throws IOException {
        gl = new FakeGl();
        styles = FakeGl.styles(folder);
        next = GameButton.labelled(styles, GameButton.Kind.PRIMARY, "x");
    }

    @AfterEach
    void putBack() {
        gl.close();
    }

    @Test
    void moreLinesThanFit_scrollBetweenTheTitleAndTheActions() {
        ModalCard card = withLines(40);
        shown(card);

        assertEquals(PHONE_HEIGHT - 2 * Space.SIDE, card.getHeight(), HAIR);
        assertOnTheCard(card, card.getChild(0));
        assertOnTheCard(card, next);
        ScrollPane lines = scrollOf(card);
        assertNotNull(lines);
        assertTrue(lines.getMaxY() > 0, "the rest is a scroll away");
        float bar = ((CardList) lines).shown();
        assertTrue(bar > 0 && bar < 0.5f, "and the bar says so (K30, K33): " + bar);
    }

    /** The screen's other buttons rest while a step saves; the card's own says "Saving…" when it's the one tapped. */
    @Test
    void theCardsOwnButton_isBusyWithTheScreen_andNoCardIsNoTrouble() {
        next.setName(ModalCard.ACTION);
        ModalCard card = new ModalCard(styles, "x").action(next).done();

        assertSame(next, ModalCard.actionOf(card));
        ModalCard.setBusy(card, true, next);
        assertTrue(next.isBusy());
        ModalCard.setBusy(card, false, null);
        assertFalse(next.isBusy());

        assertNull(ModalCard.actionOf(null));
        assertNull(ModalCard.actionOf(new ModalCard(styles, "x").done()));
        ModalCard.setBusy(null, true, null);
    }

    @Test
    void aCardThatFits_isAsTallAsWhatItSays_withNothingToScroll() {
        ModalCard two = withLines(2);
        shown(two);
        float before = two.getHeight();
        ModalCard three = withLines(3);
        shown(three);

        assertTrue(before < three.getHeight() && three.getHeight() < PHONE_HEIGHT / 2);
        assertEquals(0, scrollOf(three).getMaxY(), HAIR);
        assertEquals(1, ((CardList) scrollOf(three)).shown(), "no bar");
        assertOnTheCard(three, next);
    }

    /** A list that scrolls by itself still does: the lines around it stay in view, whole. */
    @Test
    void aListThatScrolls_isTheOnlyThingThatDoes() {
        Table rows = new Table();
        for (int row = 0; row < 40; row++) {
            rows.add(new DfLabel(styles, "x", Type.BODY, Palette.TEXT)).row();
        }
        CardList list = new CardList(styles, rows);
        ModalCard card = new ModalCard(styles, "x").line("x", Type.BODY, Palette.TEXT).content(list).action(next).done();
        shown(card);

        assertEquals(list, scrollOf(card));
        assertTrue(list.getMaxY() > 0);
        assertOnTheCard(card, card.getChild(0));
        assertOnTheCard(card, next);
    }

    private ModalCard withLines(int count) {
        ModalCard card = new ModalCard(styles, "x");
        for (int line = 0; line < count; line++) {
            card.line("x", Type.BODY, Palette.TEXT);
        }
        return card.action(next).done();
    }

    private void shown(ModalCard card) {
        ModalLayer layer = new ModalLayer(styles);
        layer.setSize(PHONE_WIDTH, PHONE_HEIGHT);
        layer.show(card);
        layer.validate();
        card.validate();
    }

    private static void assertOnTheCard(ModalCard card, Actor actor) {
        float bottom = actor.localToAscendantCoordinates(card, new Vector2()).y;
        assertTrue(bottom >= -HAIR && bottom + actor.getHeight() <= card.getHeight() + HAIR,
                "from " + bottom + " to " + (bottom + actor.getHeight()) + " on a card " + card.getHeight() + " high");
    }

    private static ScrollPane scrollOf(Group group) {
        for (Actor child : group.getChildren()) {
            ScrollPane found = child instanceof ScrollPane ? (ScrollPane) child
                    : child instanceof Group ? scrollOf((Group) child) : null;
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
