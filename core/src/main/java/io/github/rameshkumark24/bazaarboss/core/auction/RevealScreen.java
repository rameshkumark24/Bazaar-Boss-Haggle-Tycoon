package io.github.rameshkumark24.bazaarboss.core.auction;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.DropIn;
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.SackPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.RevealStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import java.util.ArrayList;
import java.util.List;

/**
 * The Reveal (APP-FLOW row 6a; PRD F5; DESIGN §4, the one motion moment; Phase 18): the gunny bag over the counter,
 * and each item falling out of it into its place. The counter has a place for every item from the start, so nothing
 * moves but what falls. A tap anywhere brings the next now; there's nothing here to decide or to scrap. It renders
 * what {@link RevealFlow} hands it, and gives it each frame's time while no card is over it.
 */
public final class RevealScreen extends ScreenFrame implements RevealDisplay, ScreenRouter.Screen {

    private final RevealFlow flow;
    private final PlatformServices platform;
    private final ModalQueue modals;
    private final Purse purse;
    private final Cell<Actor> errorRow;
    private final SackPicture sack;
    private final DfLabel left;
    private final DfLabel hurry;
    private final Table places = new Table();
    /** The counter's places, in order: the empty ones wait for what's still in the bag. */
    private final List<Cell<Actor>> cells = new ArrayList<>();
    private int out;
    private DropIn falling;
    private LotTile newest;
    /** Seconds the bag has waited for a drawing. */
    private float waited;

    public RevealScreen(Styles styles, RevealFlow flow, PlatformServices platform, ModalQueue modals) {
        super(styles);
        this.flow = flow;
        this.platform = platform;
        this.modals = modals;
        purse = new Purse(styles);
        top.add().height(Space.S48).expandX();
        top.add(purse).right();

        sack = new SackPicture(styles, platform);
        DfLabel title = new DfLabel(styles, Strings.text(UiLine.REVEAL_TITLE), Type.TITLE, Palette.TEXT);
        title.setWrap(true, Align.left);
        left = new DfLabel(styles, "", Type.BODY, Palette.TEXT_MUTED);
        left.setWrap(true, Align.left);
        Table about = new Table();
        about.add(title).growX().left().row();
        about.add(left).growX().left().padTop(Space.S4);
        Table bag = new Table();
        bag.add(sack).padRight(Space.S16);
        bag.add(about).growX();
        Scenery.Counter counter = new Scenery.Counter(styles);
        counter.add(places).growX();
        Table middle = new Table();
        middle.top().left();
        errorRow = middle.add((Actor) null).growX();
        middle.row();
        middle.add(bag).growX().row();
        middle.add(counter).growX().padTop(Space.S8).padBottom(Space.S16).row();
        middle(middle);

        hurry = new DfLabel(styles, "", Type.BODY, Palette.TEXT_MUTED);
        hurry.setWrap(true, Align.left);
        panel.add(hurry).growX().left();
        // A tap anywhere, on the panel too; a drag that scrolls isn't one.
        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                flow.hurry();
            }
        });
        flow.attach(this);
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.REVEAL;
    }

    @Override
    public void shown() {
        flow.attach(this);
    }

    /**
     * The bag empties by the frame, unless a launch card is over it, or it or the item that just fell isn't drawn
     * yet, as after a restart (K29): nothing of the show is missed. No drawing holds it up for long.
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        if (!modals.isShowing()) {
            boolean drawn = sack.isDrawn() && (newest == null || newest.isDrawn());
            if (drawn || waited >= Motion.REVEAL_ART_WAIT) {
                flow.frame(delta);
            } else {
                waited += delta;
            }
        }
        if (flow.active()) {
            Gdx.graphics.requestRendering();
        }
    }

    @Override
    public void render(RevealStep step) {
        purse.show(step.cash());
        if (cells.isEmpty()) {
            for (int i = 0; i < step.lotSize(); i++) {
                Cell<Actor> cell = places.add((Actor) null).growX().minHeight(LotTile.leastHeight(styles))
                        .pad(Space.S4);
                cells.add(cell);
                places.row();
            }
            // Those out before this screen was made are simply there: a restart, or larger text (F5; LC-2).
            while (out < step.items().size()) {
                place(step).finish();
            }
        }
        while (out < step.items().size()) {
            if (falling != null) {
                falling.finish();
            }
            falling = place(step);
        }
        sack.show(step.left(), step.lotSize());
        left.setText(step.allOut() ? Strings.text(UiLine.REVEAL_EMPTY)
                : Strings.count(UiLine.REVEAL_LEFT, step.left()));
        hurry.setText(Strings.text(step.allOut() ? UiLine.REVEAL_TAP_SORT : UiLine.REVEAL_TAP));
        invalidate();
    }

    /** The next item, into its place on the counter. */
    private DropIn place(RevealStep step) {
        newest = new LotTile(styles, platform, step.items().get(out));
        waited = 0;
        DropIn drop = new DropIn(newest, platform.animatorScale());
        cells.get(out).setActor(drop);
        out++;
        return drop;
    }

    /**
     * The item that just fell is in sight, even when the counter is taller than the screen (XL text). While the save's
     * error banner is up the middle stays at its top instead: the banner matters more, and Sort lists every item next.
     */
    @Override
    protected void laidOut() {
        if (saved() && falling != null && falling.getStage() != null) {
            float y = falling.localToAscendantCoordinates(scroll.getActor(), new Vector2()).y;
            scroll.scrollTo(0, y, 1, falling.getHeight());
        }
    }

    /** Nothing here is a button: the taps while an item saves are the flow's to remember. */
    @Override
    public void busy(boolean busy, Object tapped) {
    }

    @Override
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            showSaveBanner(errorRow);
        }
    }
}
