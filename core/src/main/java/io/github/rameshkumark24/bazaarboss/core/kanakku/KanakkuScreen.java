package io.github.rameshkumark24.bazaarboss.core.kanakku;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.app.ModalQueue;
import io.github.rameshkumark24.bazaarboss.core.app.ScreenRouter;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.Purse;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenFrame;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import io.github.rameshkumark24.bazaarboss.logic.player.TierUpView;

/**
 * The day's end (APP-FLOW row 8; PRD F10; DESIGN, "The kanakku"; Phase 19): one screen. Its middle is the finished
 * day, the best deal first ({@link KanakkuMiddle}); its panel is tomorrow's teaser, then Continue, and with the goal
 * reached the one marigold button is Upgrade (F10 AC4). The tier-up is a card over it (F7 AC3). It renders what
 * {@link KanakkuFlow} hands it and decides nothing.
 */
public final class KanakkuScreen extends ScreenFrame implements KanakkuDisplay, ScreenRouter.Screen {
    /** The name of the card's button, so it can show busy while its step saves. */
    private static final String ACTION = "action";

    private final KanakkuFlow flow;
    private final ModalQueue modals;
    private final GameButton gear;
    private final Purse purse;
    private final Cell<Actor> errorRow;
    private final KanakkuMiddle day;
    private final DfLabel teaser;
    private final Table actions = new Table();
    /** Continue, the one thing to do; beside Upgrade it's the quiet one. */
    private final GameButton next;
    private final GameButton later;
    private final GameButton upgrade;
    private ModalCard card;

    /** @param onSettings the gear: the app pushes Settings over this screen */
    public KanakkuScreen(Styles styles, KanakkuFlow flow, PlatformServices platform, ModalQueue modals,
            Runnable onSettings) {
        super(styles);
        this.flow = flow;
        this.modals = modals;
        gear = gear(onSettings);
        purse = new Purse(styles);
        top.add(gear).left();
        top.add().expandX();
        top.add(purse).right();
        Table middle = new Table();
        middle.top().left();
        errorRow = middle.add((Actor) null).growX();
        middle.row();
        middle.add(new Scenery.Awning(styles)).growX().row();
        day = new KanakkuMiddle(styles, platform);
        middle.add(day).growX().row();
        middle(middle);
        teaser = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        teaser.setWrap(true, Align.left);
        next = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CONTINUE));
        next.onTap(() -> flow.next(next));
        later = GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CONTINUE));
        later.onTap(() -> flow.next(later));
        upgrade = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.UPGRADE));
        upgrade.onTap(() -> flow.upgrade(upgrade));
        panel.add(teaser).growX().left().row();
        panel.add(actions).growX().padTop(Space.S16);
        flow.attach(this);
    }

    @Override
    public Actor actor() {
        return this;
    }

    @Override
    public ScreenRouter.Kind kind() {
        return ScreenRouter.Kind.KANAKKU;
    }

    /** On top: the day as it stands, and the tier-up card while it's owed. */
    @Override
    public void shown() {
        card = null;
        flow.attach(this);
    }

    @Override
    public void render(DayStep step) {
        purse.show(step.cash());
        day.show(step);
        String promise = step.kanakku().teaserLineId();
        teaser.setText(promise == null ? "" : Strings.text(promise));
        actions.clearChildren();
        if (step.canUpgrade()) {
            actions.add(new ActionRow(true).button(later).button(upgrade)).growX();
        } else {
            actions.add(new ActionRow(false).button(next)).growX();
        }
        applyControls();
        keepScroll();
        invalidateHierarchy();
        invalidate();
    }

    @Override
    public void showTierUp(TierUpView tierUp) {
        if (tierUp == null) {
            if (card != null) {
                card = null;
                modals.hide();
            }
        } else if (card == null && getParent() != null) {
            // Until the screen is up the card waits, and shown() brings it.
            card = tierUpCard(tierUp);
            modals.show(card);
        }
        applyControls();
        Gdx.graphics.requestRendering();
    }

    @Override
    public void busy(boolean busy, Object tapped) {
        gear.setBusy(busy, false);
        next.setBusy(busy, next == tapped);
        later.setBusy(busy, later == tapped);
        upgrade.setBusy(busy, upgrade == tapped);
        GameButton action = cardButton();
        if (action != null) {
            action.setBusy(busy, action == tapped);
        }
    }

    @Override
    public void saveHealth(SaveHealth health) {
        if (saveHealthChanged(health)) {
            showSaveBanner(errorRow);
        }
    }

    /**
     * The tier-up (F7 AC3; DESIGN §4: plain, the same card as any): what the shop is, and the next goal (Q7). Its
     * one button is back's too. The shop link of F21 joins it in Phase 37.
     */
    private ModalCard tierUpCard(TierUpView tierUp) {
        ModalCard made = new ModalCard(styles, Strings.text(UiLine.TIER_UP))
                .line(Strings.of(UiLine.TIER_UP_SLOTS, tierUp.slotsBefore(), tierUp.slotsNow()), Type.BODY,
                        Palette.TEXT);
        GoalView goal = flow.shown().goal();
        if (goal.kind() == GoalView.Kind.FIND_ALL) {
            made.line(Strings.fill(Strings.text(UiLine.TIER_UP_GOAL), "total", Long.toString(goal.target())),
                    Type.BODY, Palette.TEXT);
        }
        GameButton action = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.CONTINUE));
        action.setName(ACTION);
        action.onTap(() -> flow.dismissTierUp(action));
        return made.action(action).onBack(() -> flow.dismissTierUp(action)).done();
    }

    /** The controls rest while the card is up, so one marigold button shows at a time (DESIGN §10, 3). */
    private void applyControls() {
        boolean resting = card != null;
        gear.setDisabled(resting);
        next.setDisabled(resting);
        later.setDisabled(resting);
        upgrade.setDisabled(resting);
    }

    private GameButton cardButton() {
        return card == null ? null : (GameButton) card.findActor(ACTION);
    }
}
