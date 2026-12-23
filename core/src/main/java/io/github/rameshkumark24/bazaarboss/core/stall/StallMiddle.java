package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.ActionRow;
import io.github.rameshkumark24.bazaarboss.core.ui.BannerColumn;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.day.SpecialView;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import java.util.Collections;
import java.util.List;

/**
 * The stall's middle, which scrolls when it doesn't fit (PRD F6; DESIGN, "The stall"): any banners, the awning,
 * the day and reputation, the counter with its display slots, and while trading the customers waiting, each a row
 * to tap. It renders a {@link StallStep} and decides nothing: what a tap does is {@link StallFlow}'s, through the
 * screen.
 */
final class StallMiddle extends Table {

    /** What the middle's taps do. */
    interface Taps {
        /** An empty slot: choose an item to put there. */
        void emptySlot(int slot);

        /** A displayed item: take it off display. */
        void displayed(StallStep.Item item);

        /** A customer waiting: serve them. */
        void waiting(long visitId);

        /** The godown: everything the player holds (Phase 18). */
        void godown();

        /** "Periyappa can help": the ways out when broke (F11 AC5; Phase 20). */
        void help();

        /** Today's special, while it can be claimed (F6 AC4; Phase 20a). */
        void special();

        /** The welcome-back lot, while it waits (F6 AC6). */
        void starterLot();
    }

    /** Slots across the counter. */
    static final int COLUMNS = 2;

    private final Styles styles;
    private final PlatformServices platform;
    private final Taps taps;
    /** The error banner, a notice (HE-7), then a hint, at the top so they scroll with the rest (DESIGN §2.7, row 10). */
    private final BannerColumn banners = new BannerColumn();
    private final DfLabel day;
    private final DfLabel reputation;
    /** "Found 3 of 40 items" (F4 AC4; Phase 15). */
    private final DfLabel found;
    /** Its row: no height once the goal bar counts the same thing, after the shop (Phase 19). */
    private final Cell<Actor> foundRow;
    /** What's left of Periyappa's loan; its row has no height without one (DR3; Phase 20). */
    private final DfLabel loan;
    private final Cell<Actor> loanRow;
    /** "Periyappa can help", while the player is broke; no height otherwise (F11 AC5). */
    private final GameButton help;
    private final Cell<Actor> helpRow;
    /** "Today's special: back tomorrow.", once it's claimed (DR26; Phase 20a). */
    private final DfLabel specialTomorrow;
    private final Cell<Actor> specialTomorrowRow;
    /** "Starter lot: ₹330", while the welcome-back lot waits. */
    private final GameButton starterLot;
    private final Cell<Actor> starterLotRow;
    private final Table slots = new Table();
    private final DfLabel nothingToDisplay;
    /** The empty state's row, under the counter: empty, and no height, while there's something to display. */
    private final Cell<Actor> nothingRow;
    private final Table waiting = new Table();
    /**
     * Today's special right under the counter while it can be claimed; one that can't comes after the customers, and
     * so does any on Day 1, whose hint says to tap a customer (Phase 22).
     */
    private final Cell<Actor> specialRow;
    private final Cell<Actor> specialLaterRow;
    /** The customers' row: no height between customers, or outside trading. */
    private final Cell<Table> waitingRow;
    /** The way into the godown, on the display's own line: always in view, however many wait (F9; Phase 18). */
    private final GameButton godown;

    StallMiddle(Styles styles, PlatformServices platform, Taps taps) {
        this.styles = styles;
        this.platform = platform;
        this.taps = taps;
        day = new DfLabel(styles, "", Type.TITLE, Palette.TEXT);
        reputation = wrapped("", Type.CAPTION, Palette.TEXT_MUTED);
        found = wrapped("", Type.CAPTION, Palette.TEXT_MUTED);
        loan = wrapped("", Type.CAPTION, Palette.TEXT);
        help = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(UiLine.PERIYAPPA_CAN_HELP))
                .onTap(taps::help);
        specialTomorrow = wrapped(Strings.text(UiLine.SPECIAL_TOMORROW), Type.CAPTION, Palette.TEXT_MUTED);
        starterLot = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "").onTap(taps::starterLot);
        nothingToDisplay = wrapped(Strings.text(UiLine.NOTHING_TO_DISPLAY), Type.BODY, Palette.TEXT_MUTED);
        godown = GameButton.labelled(styles, GameButton.Kind.SECONDARY, "").onTap(taps::godown);
        Scenery.Counter counter = new Scenery.Counter(styles);
        counter.add(slots).growX();

        top().left();
        add(banners).growX().row();
        add(new Scenery.Awning(styles)).growX().row();
        add(day).left().padTop(Space.S16).row();
        add(reputation).growX().left().padTop(Space.S4).row();
        foundRow = add((Actor) null).growX().left();
        row();
        specialTomorrowRow = add((Actor) null).growX().left();
        row();
        loanRow = add((Actor) null).growX().left();
        row();
        starterLotRow = add((Actor) null).left();
        row();
        helpRow = add((Actor) null).left();
        row();
        add(new ActionRow(true).button(heading(UiLine.DISPLAY)).button(godown)).growX().padTop(Space.S16).row();
        add(counter).growX().padTop(Space.S8).row();
        nothingRow = add((Actor) null).growX().left();
        row();
        specialRow = add((Actor) null).growX().left();
        row();
        waitingRow = add(waiting).growX();
        row();
        specialLaterRow = add((Actor) null).growX().left();
        row();
        add().padBottom(Space.S16);
    }

    /** A line that wraps in the middle's width. */
    private DfLabel wrapped(String text, Type type, Color colour) {
        DfLabel label = new DfLabel(styles, text, type, colour);
        label.setWrap(true, Align.left);
        return label;
    }

    /** It rests while a card is up, and while a step saves. */
    GameButton godownButton() {
        return godown;
    }

    /** It rests with the others. */
    GameButton helpButton() {
        return help;
    }

    /** And so does this one. */
    GameButton starterLotButton() {
        return starterLot;
    }

    /** The error banner, the notice and the first-time hint, in that order; any may be null. */
    void showBanners(Actor error, Actor notice, Actor hint) {
        banners.clearChildren();
        for (Actor banner : new Actor[] {error, notice, hint}) {
            if (banner != null) {
                banners.add(banner).growX().padBottom(Space.S16).row();
            }
        }
        invalidateHierarchy();
    }

    void show(StallStep step) {
        day.setText(Strings.count(step.shop() ? UiLine.SHOP_DAY : UiLine.DAY, step.dayNumber()));
        reputation.setText(Strings.count(UiLine.REPUTATION, step.reputation()));
        found.setText(Strings.found(step.found(), step.foundOf()));
        showRow(foundRow, step.goal().kind() == GoalView.Kind.FIND_ALL ? null : found, Space.S4);
        loan.setText(Strings.price(UiLine.LOAN_LEFT, step.loanLeft()));
        showRow(loanRow, step.loanLeft() > 0 ? loan : null, Space.S4);
        showRow(helpRow, step.lowCash() != null ? help : null, Space.S12);
        if (step.starterLot() != null) {
            starterLot.setText(Strings.price(UiLine.STARTER_LOT, step.starterLot().price()));
        }
        showRow(starterLotRow, step.starterLot() != null ? starterLot : null, Space.S12);
        showSpecial(step.special(), step.dayNumber() > 1);
        showSlots(step);
        boolean empty = step.offDisplay().isEmpty();
        for (StallStep.Slot slot : step.slots()) {
            empty &= slot.item() == null;
        }
        // The empty state (DESIGN §5): what goes here, and how it gets there (F6 AC8).
        showRow(nothingRow, empty ? nothingToDisplay : null, Space.S12);
        List<StallStep.Waiting> line = step.trading() ? step.waiting() : Collections.<StallStep.Waiting>emptyList();
        showWaiting(line);
        waitingRow.padTop(line.isEmpty() ? 0 : Space.BETWEEN);
        godown.setText(Strings.godown(step.held(), step.godownLimit()));
        invalidateHierarchy();
    }

    /** Today's special: a row to tap, one that says when it comes, or, once claimed, a line by the day (DR26). */
    private void showSpecial(SpecialView special, boolean beforeCustomers) {
        boolean gone = special.when() == SpecialView.When.BACK_TOMORROW;
        boolean first = special.canClaim() && beforeCustomers;
        SpecialRow row = gone ? null
                : new SpecialRow(styles, platform, special, special.canClaim() ? taps::special : null);
        showRow(specialTomorrowRow, gone ? specialTomorrow : null, Space.S4);
        showRow(specialRow, first ? row : null, Space.BETWEEN);
        showRow(specialLaterRow, first ? null : row, Space.BETWEEN);
    }

    /** This in the row, so far below the one above; or nothing, and no height. */
    private static void showRow(Cell<Actor> row, Actor actor, float padTop) {
        if (actor == null) {
            row.clearActor();
            row.padTop(0);
        } else {
            row.setActor(actor).padTop(padTop);
        }
    }

    private void showSlots(StallStep step) {
        slots.clearChildren();
        boolean somethingToPut = !step.canPutOn().isEmpty();
        int column = 0;
        for (StallStep.Slot slot : step.slots()) {
            StallStep.Item item = slot.item();
            SlotTile tile;
            if (item == null) {
                int at = slot.slot();
                tile = new SlotTile(styles, Strings.text(UiLine.EMPTY_SLOT),
                        somethingToPut ? Strings.text(UiLine.SLOT_PUT_ON) : "",
                        somethingToPut ? () -> taps.emptySlot(at) : null);
            } else if (item.spokenFor()) {
                tile = new SlotTile(styles, Strings.text(item.itemLineId()), Strings.text(UiLine.SLOT_SPOKEN_FOR),
                        null);
            } else {
                tile = new SlotTile(styles, Strings.text(item.itemLineId()), Strings.text(UiLine.SLOT_TAKE_OFF),
                        () -> taps.displayed(item));
            }
            // Columns of equal width: a long name wraps inside its tile, never widening the counter.
            slots.add(tile).uniformX().growX().fillY().pad(Space.S4);
            if (++column % COLUMNS == 0) {
                slots.row();
            }
        }
    }

    private void showWaiting(List<StallStep.Waiting> line) {
        waiting.clearChildren();
        if (line.isEmpty()) {
            return;
        }
        waiting.add(heading(UiLine.WAITING)).left().padBottom(Space.S8).row();
        for (StallStep.Waiting customer : line) {
            String caption = customer.itemLineId() == null ? "" : Strings.text(customer.itemLineId());
            long visit = customer.visitId();
            // The item's drawing leads the row (DESIGN §2.7, 11); none when what they wanted has gone (HE-7).
            ItemPicture picture = customer.artKit() == null ? null
                    : new ItemPicture(styles, platform, ItemPicture.ROW).show(customer.artKit());
            waiting.add(new ListRow(styles, picture, whoLine(customer), caption, () -> taps.waiting(visit))).growX()
                    .row();
        }
    }

    /** "Busy shopper, buying from you": the haggle screen's own words for who's here (Phase 12a). */
    static String whoLine(StallStep.Waiting customer) {
        boolean playerBuying = customer.who().selling();
        return Strings.fill(Strings.text(playerBuying ? UiLine.SELLING_TO_YOU : UiLine.BUYING_FROM_YOU),
                "customer", Strings.text(customer.who().customerLineId()));
    }

    private DfLabel heading(String id) {
        return new DfLabel(styles, Strings.text(id), Type.LABEL, Palette.TEXT);
    }
}
