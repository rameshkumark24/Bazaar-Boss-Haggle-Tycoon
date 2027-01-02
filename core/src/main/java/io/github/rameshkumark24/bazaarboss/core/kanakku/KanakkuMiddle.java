package io.github.rameshkumark24.bazaarboss.core.kanakku;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GenieRow;
import io.github.rameshkumark24.bazaarboss.core.ui.GoalBar;
import io.github.rameshkumark24.bazaarboss.core.ui.GoodsRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Arriving;
import io.github.rameshkumark24.bazaarboss.core.ui.fx.Beat;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.day.KanakkuView;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.game.GenieWords;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * The kanakku's parts, in the order the game gives them ({@link KanakkuView#PARTS}, DR29): the best deal with its
 * profit on a price tag, the day's profit over the goal bar it fills, reputation, the day's deals, its Lessons and
 * the best deal ever. The last part, tomorrow's teaser, is the panel's, so it's in view however long the day was. It
 * renders a {@link DayStep} and decides nothing. The first time a day's accounts show, they arrive a part after another
 * (F23; Phase 30e).
 */
final class KanakkuMiddle extends Table {

    /** The flower beside the day's marigolds, dp (DESIGN §2.7, component 16). */
    private static final float FLOWER = 20;

    private final Styles styles;
    private final PlatformServices platform;
    /** What the genie makes of the day (F22; Phase 30d); null while it's turned off. */
    private GenieRow genie;
    /** Since this day's accounts came, and how many parts have. */
    private final Beat arriving = new Beat();
    private int parts;

    KanakkuMiddle(Styles styles, PlatformServices platform) {
        this.styles = styles;
        this.platform = platform;
        top().left();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        arriving.pass(delta);
    }

    void show(DayStep step) {
        clearChildren();
        parts = 0;
        boolean first = styles.seen.firstAccounts(step.dayNumber()) && styles.motion.moves();
        // Drawn again on its way in, as its screen comes on top, it goes on from where it was.
        boolean arrives = first || arriving.running();
        for (KanakkuView.Part part : KanakkuView.PARTS) {
            switch (part) {
                case BEST_DEAL:
                    bestDeal(step.dayNumber(), step.kanakku());
                    break;
                case PROFIT:
                    profit(step, arrives);
                    break;
                case REPUTATION:
                    reputation(step);
                    break;
                case DEALS:
                    deals(step.kanakku());
                    break;
                case LESSONS:
                    for (String lesson : step.kanakku().lessonLineIds()) {
                        part(text(Strings.text(lesson), Type.BODY, Palette.TEXT).voiced(lesson), Space.S16);
                    }
                    break;
                case BEST_EVER:
                    bestEver(step.kanakku());
                    break;
                default:
                    // The teaser: the panel's.
                    break;
            }
        }
        add().padBottom(Space.S16);
        if (first) {
            arriving.start(Arriving.length(parts, Motion.PARTS_APART));
        }
        invalidateHierarchy();
    }

    /** "Best deal today", what it was bought and sold for (F10 AC1); or that there was none, and what's next. */
    private void bestDeal(int dayNumber, KanakkuView day) {
        part(text(Strings.count(UiLine.KANAKKU, dayNumber), Type.CAPTION, Palette.TEXT_MUTED), Space.S16);
        KanakkuView.Deal best = day.best();
        if (best == null) {
            boolean none = day.deals().isEmpty();
            part(text(Strings.text(none ? UiLine.NO_DEALS : UiLine.NO_PROFIT), Type.TITLE, Palette.TEXT), Space.S4);
            if (none || day.onlyBought()) {
                part(text(Strings.text(none ? UiLine.NO_DEALS_BODY : UiLine.NO_PROFIT_BODY), Type.BODY,
                        Palette.TEXT_MUTED), Space.S4);
            }
            return;
        }
        part(text(Strings.text(UiLine.BEST_TODAY), Type.TITLE, Palette.TEXT), Space.S4);
        DfLabel name = text(Strings.text(best.itemLineId()), Type.LABEL, Palette.TEXT);
        DfLabel bought = text(Strings.price(UiLine.BOUGHT_FOR, best.cost()), Type.CAPTION, Palette.TEXT_MUTED);
        DfLabel sold = text(Strings.price(UiLine.SOLD_FOR, best.price()), Type.CAPTION, Palette.TEXT_MUTED);
        Table named = new Table();
        named.add(name).growX().left().row();
        named.add(bought).growX().left().padTop(Space.S4).row();
        named.add(sold).growX().left().padTop(Space.S4).row();
        GoodsRow goods = new GoodsRow(new ItemPicture(styles, platform, ItemPicture.LARGE).show(best.artKit()), named,
                new PriceTag(styles), null, name, bought, sold);
        goods.showPrice(Strings.text(UiLine.TAG_PROFIT), best.profit());
        part(goods, Space.S12);
    }

    /** "Profit today", or "Loss today", over the goal bar a profit fills; and, with the bar full, what it means. */
    private void profit(DayStep step, boolean arrives) {
        long profit = step.kanakku().profit();
        Color color = profit > 0 ? Palette.PROFIT : profit < 0 ? Palette.LOSS : Palette.TEXT;
        Table row = new Table();
        row.add(text(Strings.text(profit < 0 ? UiLine.DAY_LOSS : UiLine.DAY_PROFIT), Type.LABEL, Palette.TEXT))
                .growX().left();
        row.add(new DfLabel(styles, IndianNumberFormat.rupees(Math.abs(profit)), Type.AMOUNT, color)).right();
        part(row, Space.S16);
        GoalBar goal = new GoalBar(styles);
        goal.showDay(step.goal(), step.kanakku().towardGoal(), arrives);
        part(goal, Space.S8);
        if (step.canUpgrade()) {
            part(text(Strings.text(UiLine.UPGRADE_READY), Type.BODY, Palette.TEXT), Space.S8);
        }
        if (styles.genie != null) {
            genie = new GenieRow(styles, GenieWords.dayEnd(step));
            part(genie, Space.S12);
        }
    }

    /** One genie at a time: this one waits while the tier-up card has it. */
    void showGenie(boolean here) {
        if (genie != null) {
            genie.setVisible(here);
        }
    }

    private void reputation(DayStep step) {
        part(text(Strings.count(UiLine.REPUTATION, step.reputation()), Type.CAPTION, Palette.TEXT_MUTED), Space.S16);
        String why = step.kanakku().foundOutReasonId();
        if (why != null) {
            part(text(Strings.signed(why, step.kanakku().foundOutChange()), Type.BODY, Palette.TEXT).voiced(why),
                    Space.S4);
        }
    }

    /** Today's deals, in the order they were made; none, and the heading goes too. */
    private void deals(KanakkuView day) {
        if (day.deals().isEmpty()) {
            return;
        }
        part(text(Strings.text(UiLine.TODAYS_DEALS), Type.LABEL, Palette.TEXT), Space.BETWEEN);
        part(marigolds(day), Space.S4);
        float gap = Space.S8;
        for (KanakkuView.Deal deal : day.deals()) {
            part(row(deal), gap);
            gap = 0;
        }
    }

    /** A flower, and how many the day's deals earned, of three each (F23 AC8). */
    private Table marigolds(KanakkuView day) {
        Table row = new Table();
        row.add(new Image(new TextureRegionDrawable(styles.drawables.flower(true)))).size(FLOWER).padRight(Space.S8);
        row.add(text(Strings.of(UiLine.MARIGOLDS_TODAY, day.marigolds(), day.marigoldsMost()), Type.BODY, Palette.TEXT))
                .growX().left();
        return row;
    }

    /** The best deal ever: today's, as the first part showed it; an earlier one; or where it will show (F10). */
    private void bestEver(KanakkuView day) {
        boolean today = day.bestEverIsToday();
        part(text(Strings.text(today ? UiLine.BEST_EVER_TODAY : UiLine.BEST_EVER), Type.LABEL, Palette.TEXT),
                Space.BETWEEN);
        if (day.bestEver() == null) {
            part(text(Strings.text(day.soldBefore() ? UiLine.BEST_EVER_NONE : UiLine.FIRST_DEAL), Type.BODY,
                    Palette.TEXT_MUTED), Space.S4);
        } else if (!today) {
            part(row(day.bestEver()), Space.S8);
        }
    }

    /** A deal: its item, what it was bought and sold for, and a sale's profit or loss with its word. */
    private ListRow row(KanakkuView.Deal deal) {
        String paid = Strings.price(UiLine.BOUGHT_FOR, deal.cost());
        ItemPicture picture = new ItemPicture(styles, platform, ItemPicture.ROW).show(deal.artKit());
        ListRow row = new ListRow(styles, picture, Strings.text(deal.itemLineId()),
                deal.bought() ? paid : paid + " " + Strings.price(UiLine.SOLD_FOR, deal.price()), null);
        if (!deal.bought()) {
            row.end(Strings.profit(deal.profit()), deal.profit() < 0 ? Palette.LOSS : Palette.PROFIT);
        }
        if (deal.foundOut()) {
            row.note(Strings.text(UiLine.FOUND_OUT));
        }
        return row;
    }

    private void part(Actor actor, float above) {
        add(new Arriving(actor, arriving, parts * Motion.PARTS_APART)).growX().left().padTop(above).row();
        parts++;
    }

    private DfLabel text(CharSequence words, Type type, Color color) {
        DfLabel label = new DfLabel(styles, words, type, color);
        label.setWrap(true, Align.left);
        return label;
    }
}
