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
import io.github.rameshkumark24.bazaarboss.core.ui.GenieCorner;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Arriving;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Beat;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.day.SpecialView;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import io.github.rameshkumark24.bazaarboss.logic.game.StallStep;
import io.github.rameshkumark24.bazaarboss.logic.player.GoalView;
import java.util.ArrayList;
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

        /** The genie: its tips (F22; Phase 30d). */
        void genie();

        /** Today's special, while it can be claimed (F6 AC4; Phase 20a). */
        void special();

        /** The welcome-back lot, while it waits (F6 AC6). */
        void starterLot();
    }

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
    /** The awning, the day and what the player should know, then the counter's display, then who and what has come. */
    private final Table about = new Table();
    /** The day, the reputation and what goes with them; the genie stands at their right, where the screen isn't short. */
    private final Table facts = new Table();
    private final Table head = new Table();
    private final GenieCorner genie;
    private final Table display = new Table();
    private final Table callers = new Table();
    private boolean tight;
    private final DisplaySlots slots;
    private final DfLabel nothingToDisplay;
    /** The empty state's row, under the counter: empty, and no height, while there's something to display. */
    private final Cell<Actor> nothingRow;
    private final Table waiting = new Table();
    /** The customers who have just come, one after another, and since when (F23; Phase 30e). */
    private final List<Long> coming = new ArrayList<>();
    private final Beat arriving = new Beat();
    /**
     * Today's special right under the counter while it can be claimed; one that can't comes after the customers, and
     * so does any on Day 1, whose hint says to tap a customer (Phase 22).
     */
    private final Cell<Actor> specialRow;
    private final Cell<Actor> specialLaterRow;
    /** The customers' row: no height between customers, or outside trading. */
    private final Cell<Table> waitingRow;
    /** The way into the godown, on the display's own line, or the day's: in view, however many wait (F9; Phase 18). */
    private final GameButton godown;
    private final DfLabel displayLine;
    private final Cell<Actor> dayRow;
    private final Cell<Actor> displayRow;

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
        slots = new DisplaySlots(styles, taps);
        Scenery.Counter counter = new Scenery.Counter(styles);
        counter.add(slots).growX();

        about.add(new Scenery.Awning(styles)).growX().row();
        dayRow = facts.add((Actor) null).growX();
        facts.row();
        facts.add(reputation).growX().left().padTop(Space.S4).row();
        foundRow = row(facts);
        specialTomorrowRow = row(facts);
        loanRow = row(facts);
        genie = styles.genie == null ? null : new GenieCorner(styles, taps::genie);
        about.add(head).growX().row();
        starterLotRow = about.add((Actor) null).left();
        about.row();
        helpRow = about.add((Actor) null).left();
        displayLine = heading(UiLine.DISPLAY);
        displayRow = display.add((Actor) null).growX().padTop(Space.S16);
        display.row();
        display.add(counter).growX().padTop(Space.S8).row();
        nothingRow = row(display);
        specialRow = row(callers);
        waitingRow = callers.add(waiting).growX();
        callers.row();
        specialLaterRow = row(callers);
        top().left();
        build();
    }

    /**
     * On a short screen today's special and the customers come before the counter, which is taller than what's left
     * under it: they're what the player taps (K32, K35; Phase 23a). The godown's button moves up to the day's line, so
     * it stays in view.
     */
    void fit(boolean tight) {
        if (tight != this.tight) {
            this.tight = tight;
            build();
        }
    }

    private void build() {
        clearChildren();
        dayRow.setActor(tight ? new ActionRow(true).button(day).button(godown) : day)
                .padTop(tight ? Space.S8 : Space.S16);
        head.clearChildren();
        head.add(facts).grow().uniformX();
        if (genie != null && !tight) {
            head.add(genie).grow().uniformX().padTop(Space.S16);
        }
        displayRow.setActor(tight ? displayLine : new ActionRow(true).button(displayLine).button(godown));
        add(banners).growX().row();
        add(about).growX().row();
        add(tight ? callers : display).growX().row();
        add(tight ? display : callers).growX().row();
        add().padBottom(Space.S16);
    }

    /** A row for what isn't always there: no height without it. */
    private static Cell<Actor> row(Table column) {
        Cell<Actor> row = column.add((Actor) null).growX().left();
        column.row();
        return row;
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

    /** One genie at a time: this one waits while a hint or a card has it. */
    void showGenie(boolean here) {
        if (genie != null) {
            genie.setVisible(here);
        }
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
        if (genie != null) {
            genie.show(GenieWords.stall(step));
        }
        slots.show(step);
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

    @Override
    public void act(float delta) {
        super.act(delta);
        arriving.pass(delta);
    }

    /** Who of these came since the stall was last seen: each arrives a little after the one before. */
    private void notice(List<StallStep.Waiting> line) {
        if (!arriving.running()) {
            coming.clear();
        }
        int before = coming.size();
        for (StallStep.Waiting customer : line) {
            if (styles.seen.firstCall(customer.visitId()) && styles.motion.moves()) {
                coming.add(customer.visitId());
            }
        }
        if (coming.size() > before) {
            arriving.start(Arriving.length(coming.size(), Motion.CALLERS_APART));
        }
    }

    private void showWaiting(List<StallStep.Waiting> line) {
        waiting.clearChildren();
        notice(line);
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
            ListRow row = new ListRow(styles, picture, whoLine(customer), caption, () -> taps.waiting(visit));
            int place = coming.indexOf(visit);
            waiting.add(place < 0 ? row : new Arriving(row, arriving, place * Motion.CALLERS_APART)).growX().row();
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
