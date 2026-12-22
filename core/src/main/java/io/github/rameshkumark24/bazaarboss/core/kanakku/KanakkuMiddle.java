package io.github.rameshkumark24.bazaarboss.core.kanakku;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GoalBar;
import io.github.rameshkumark24.bazaarboss.core.ui.GoodsRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.day.KanakkuView;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * The kanakku's parts, in the order the game gives them ({@link KanakkuView#PARTS}, DR29): the best deal with its
 * profit on a price tag, the day's profit over the goal bar it fills, reputation, the day's deals, its Lessons and
 * the best deal ever. The last part, tomorrow's teaser, is the panel's, so it's in view however long the day was. It
 * renders a {@link DayStep} and decides nothing.
 */
final class KanakkuMiddle extends Table {
    private final Styles styles;
    private final PlatformServices platform;

    KanakkuMiddle(Styles styles, PlatformServices platform) {
        this.styles = styles;
        this.platform = platform;
        top().left();
    }

    void show(DayStep step) {
        clearChildren();
        for (KanakkuView.Part part : KanakkuView.PARTS) {
            switch (part) {
                case BEST_DEAL:
                    bestDeal(step.dayNumber(), step.kanakku());
                    break;
                case PROFIT:
                    profit(step);
                    break;
                case REPUTATION:
                    reputation(step);
                    break;
                case DEALS:
                    deals(step.kanakku());
                    break;
                case LESSONS:
                    for (String lesson : step.kanakku().lessonLineIds()) {
                        part(text(Strings.text(lesson), Type.BODY, Palette.TEXT), Space.S16);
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
        invalidateHierarchy();
    }

    /** "Best deal today", what it was bought and sold for (F10 AC1); or that there was none, and what's next. */
    private void bestDeal(int dayNumber, KanakkuView day) {
        part(text(Strings.count(Strings.DAY, dayNumber), Type.CAPTION, Palette.TEXT_MUTED), Space.S16);
        KanakkuView.Deal best = day.best();
        if (best == null) {
            boolean none = day.deals().isEmpty();
            part(text(Strings.text(none ? Strings.NO_DEALS : Strings.NO_PROFIT), Type.TITLE, Palette.TEXT), Space.S4);
            if (none || boughtSomething(day)) {
                part(text(Strings.text(none ? Strings.NO_DEALS_BODY : Strings.NO_PROFIT_BODY), Type.BODY,
                        Palette.TEXT_MUTED), Space.S4);
            }
            return;
        }
        part(text(Strings.text(Strings.BEST_TODAY), Type.TITLE, Palette.TEXT), Space.S4);
        DfLabel name = text(Strings.text(best.itemLineId()), Type.LABEL, Palette.TEXT);
        DfLabel bought = text(Strings.price(Strings.BOUGHT_FOR, best.cost()), Type.CAPTION, Palette.TEXT_MUTED);
        DfLabel sold = text(Strings.price(Strings.SOLD_FOR, best.price()), Type.CAPTION, Palette.TEXT_MUTED);
        Table named = new Table();
        named.add(name).growX().left().row();
        named.add(bought).growX().left().padTop(Space.S4).row();
        named.add(sold).growX().left().padTop(Space.S4).row();
        GoodsRow goods = new GoodsRow(new ItemPicture(styles, platform, ItemPicture.LARGE).show(best.artKit()), named,
                new PriceTag(styles), null, name, bought, sold);
        goods.showPrice(Strings.text(Strings.TAG_PROFIT), best.profit());
        part(goods, Space.S12);
    }

    /** "Profit today", or "Loss today", over the goal bar a profit fills; and, with the bar full, what it means. */
    private void profit(DayStep step) {
        long profit = step.kanakku().profit();
        Color color = profit > 0 ? Palette.PROFIT : profit < 0 ? Palette.LOSS : Palette.TEXT;
        Table row = new Table();
        row.add(text(Strings.text(profit < 0 ? Strings.DAY_LOSS : Strings.DAY_PROFIT), Type.LABEL, Palette.TEXT))
                .growX().left();
        row.add(new DfLabel(styles, IndianNumberFormat.rupees(Math.abs(profit)), Type.LABEL, color)).right();
        part(row, Space.S16);
        GoalBar goal = new GoalBar(styles);
        goal.show(step.goal());
        part(goal, Space.S8);
        if (step.canUpgrade()) {
            part(text(Strings.text(Strings.UPGRADE_READY), Type.BODY, Palette.TEXT), Space.S8);
        }
    }

    private void reputation(DayStep step) {
        part(text(Strings.count(Strings.REPUTATION, step.reputation()), Type.CAPTION, Palette.TEXT_MUTED), Space.S16);
        String why = step.kanakku().foundOutReasonId();
        if (why != null) {
            part(text(Strings.signed(why, step.kanakku().foundOutChange()), Type.BODY, Palette.TEXT), Space.S4);
        }
    }

    /** Today's deals, in the order they were made; none, and the heading goes too. */
    private void deals(KanakkuView day) {
        if (day.deals().isEmpty()) {
            return;
        }
        part(text(Strings.text(Strings.TODAYS_DEALS), Type.LABEL, Palette.TEXT), Space.BETWEEN);
        float gap = Space.S8;
        for (KanakkuView.Deal deal : day.deals()) {
            part(row(deal), gap);
            gap = 0;
        }
    }

    /** The best deal ever: today's, as the first part showed it; an earlier one; or where it will show (F10). */
    private void bestEver(KanakkuView day) {
        boolean today = day.bestEverIsToday();
        part(text(Strings.text(today ? Strings.BEST_EVER_TODAY : Strings.BEST_EVER), Type.LABEL, Palette.TEXT),
                Space.BETWEEN);
        if (day.bestEver() == null) {
            part(text(Strings.text(day.soldBefore() ? Strings.BEST_EVER_NONE : Strings.FIRST_DEAL), Type.BODY,
                    Palette.TEXT_MUTED), Space.S4);
        } else if (!today) {
            part(row(day.bestEver()), Space.S8);
        }
    }

    /** A deal: its item, what it was bought and sold for, and a sale's profit or loss with its word. */
    private ListRow row(KanakkuView.Deal deal) {
        String paid = Strings.price(Strings.BOUGHT_FOR, deal.cost());
        ItemPicture picture = new ItemPicture(styles, platform, ItemPicture.ROW).show(deal.artKit());
        ListRow row = new ListRow(styles, picture, Strings.text(deal.itemLineId()),
                deal.bought() ? paid : paid + " " + Strings.price(Strings.SOLD_FOR, deal.price()), null);
        if (!deal.bought()) {
            row.end(Strings.profit(deal.profit()), deal.profit() < 0 ? Palette.LOSS : Palette.PROFIT);
        }
        if (deal.foundOut()) {
            row.note(Strings.text(Strings.FOUND_OUT));
        }
        return row;
    }

    private static boolean boughtSomething(KanakkuView day) {
        for (KanakkuView.Deal deal : day.deals()) {
            if (deal.bought()) {
                return true;
            }
        }
        return false;
    }

    private void part(Actor actor, float above) {
        add(actor).growX().left().padTop(above).row();
    }

    private DfLabel text(CharSequence words, Type type, Color color) {
        DfLabel label = new DfLabel(styles, words, type, color);
        label.setWrap(true, Align.left);
        return label;
    }
}
