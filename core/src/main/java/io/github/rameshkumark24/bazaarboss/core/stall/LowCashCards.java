package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ListRow;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.player.LowCashView;

/**
 * The cards when cash is low (PRD F11; Phase 20): the three ways out, then the loan's terms, which are always read
 * before it's taken (AC2). A way that can't be taken now rests and says why. Close and Cancel are back's too.
 */
final class LowCashCards {

    /** The name of the terms' marigold button, so the screen can show it busy while the loan saves. */
    static final String ACTION = "action";

    private LowCashCards() {
    }

    /** "Low on cash": Periyappa's loan, scrap, or a cheap-seller day (AC1). */
    static ModalCard ways(Styles styles, LowCashView low, StallFlow flow) {
        Table rows = new Table();
        rows.add(loan(styles, low, flow)).growX().row();
        rows.add(low.canScrap()
                ? new ListRow(styles, Strings.text(Strings.SCRAP_WAY), Strings.text(Strings.SCRAP_WAY_BODY),
                        flow::scrapSomething)
                : new ListRow(styles, Strings.text(Strings.SCRAP_WAY), Strings.text(Strings.NOTHING_TO_SCRAP), null)
                        .resting()).growX().row();
        ListRow sellers = new ListRow(styles, Strings.text(Strings.CHEAP_DAY), cheapDayLine(low),
                low.canSendSellers() ? flow::cheapSellerDay : null);
        rows.add(low.canSendSellers() ? sellers : sellers.resting()).growX().row();
        ScrollPane list = new ScrollPane(rows);
        list.setScrollingDisabled(true, false);
        return new ModalCard(styles, Strings.text(Strings.LOW_CASH))
                .line(Strings.text(Strings.LOW_CASH_BODY), Type.BODY, Palette.TEXT)
                .content(list)
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.CLOSE))
                        .onTap(flow::closeCard))
                .onBack(flow::closeCard).done();
    }

    /** The loan's terms, before it's taken: how much, how it's paid back, and what it never costs (AC2; DR3). */
    static ModalCard terms(Styles styles, LowCashView low, StallFlow flow) {
        ModalCard card = new ModalCard(styles, Strings.price(low.owed() > 0 ? Strings.LOAN_MORE : Strings.LOAN,
                low.loan()))
                .line(Strings.price(Strings.LOAN_SHARE, low.repayPercent()), Type.BODY, Palette.TEXT)
                .line(Strings.text(Strings.LOAN_FREE), Type.BODY, Palette.TEXT)
                .line(low.owed() > 0 ? Strings.price(Strings.LOAN_JOINS, low.owed()) : Strings.text(Strings.LOAN_ONCE),
                        Type.CAPTION, Palette.TEXT_MUTED);
        GameButton take = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(Strings.TAKE_LOAN));
        take.setName(ACTION);
        return card
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(Strings.CANCEL))
                        .onTap(flow::closeCard))
                .action(take.onTap(() -> flow.takeLoan(take)))
                .onBack(flow::closeCard).done();
    }

    /** The loan's row: its terms are the next card. With one open, it rests and says what's owed (one at a time). */
    private static ListRow loan(Styles styles, LowCashView low, StallFlow flow) {
        if (!low.canBorrow()) {
            return new ListRow(styles, Strings.price(Strings.LOAN, low.loan()),
                    Strings.price(Strings.LOAN_OPEN, low.owed()), null).resting();
        }
        return new ListRow(styles, Strings.price(low.owed() > 0 ? Strings.LOAN_MORE : Strings.LOAN, low.loan()),
                Strings.text(Strings.LOAN_ROW), flow::loanTerms);
    }

    /** What a cheap-seller day would do, or why it can't be chosen now. */
    static String cheapDayLine(LowCashView low) {
        if (low.cheapSellersComing()) {
            return Strings.text(low.cheapSellersToday() ? Strings.CHEAP_SET_TODAY : Strings.CHEAP_SET_TOMORROW);
        }
        if (!low.canSendSellers()) {
            return Strings.price(Strings.CHEAP_NO_CASH, low.leastPrice());
        }
        return Strings.text(low.cheapSellersToday() ? Strings.CHEAP_TODAY : Strings.CHEAP_TOMORROW);
    }
}
