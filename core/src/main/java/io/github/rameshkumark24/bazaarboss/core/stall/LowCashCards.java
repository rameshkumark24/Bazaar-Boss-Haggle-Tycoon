package io.github.rameshkumark24.bazaarboss.core.stall;

import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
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
    static ModalCard ways(Styles styles, LowCashView low, StallCardFlow cards) {
        Table rows = new Table();
        rows.add(loan(styles, low, cards)).growX().row();
        rows.add(low.canScrap()
                ? new ListRow(styles, Strings.text(UiLine.SCRAP_WAY), Strings.text(UiLine.SCRAP_WAY_BODY),
                        cards::scrapSomething)
                : new ListRow(styles, Strings.text(UiLine.SCRAP_WAY), Strings.text(UiLine.NOTHING_TO_SCRAP), null)
                        .resting()).growX().row();
        ListRow sellers = new ListRow(styles, Strings.text(UiLine.CHEAP_DAY), cheapDayLine(low),
                low.canSendSellers() ? cards::cheapSellerDay : null);
        rows.add(low.canSendSellers() ? sellers : sellers.resting()).growX().row();
        ScrollPane list = new ScrollPane(rows);
        list.setScrollingDisabled(true, false);
        return new ModalCard(styles, Strings.text(UiLine.LOW_CASH))
                .line(Strings.text(UiLine.LOW_CASH_BODY), Type.BODY, Palette.TEXT)
                .content(list)
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CLOSE))
                        .onTap(cards::close))
                .onBack(cards::close).done();
    }

    /** The loan's terms, before it's taken: how much, how it's paid back, and what it never costs (AC2; DR3). */
    static ModalCard terms(Styles styles, LowCashView low, StallCardFlow cards) {
        ModalCard card = new ModalCard(styles, Strings.price(low.owed() > 0 ? UiLine.LOAN_MORE : UiLine.LOAN,
                low.loan()))
                .line(Strings.price(UiLine.LOAN_SHARE, low.repayPercent()), Type.BODY, Palette.TEXT)
                .line(Strings.text(UiLine.LOAN_FREE), Type.BODY, Palette.TEXT)
                .line(low.owed() > 0 ? Strings.price(UiLine.LOAN_JOINS, low.owed()) : Strings.text(UiLine.LOAN_ONCE),
                        Type.CAPTION, Palette.TEXT_MUTED);
        GameButton take = GameButton.labelled(styles, GameButton.Kind.PRIMARY, Strings.text(UiLine.TAKE_LOAN));
        take.setName(ACTION);
        return card
                .action(GameButton.labelled(styles, GameButton.Kind.TEXT, Strings.text(UiLine.CANCEL))
                        .onTap(cards::close))
                .action(take.onTap(() -> cards.takeLoan(take)))
                .onBack(cards::close).done();
    }

    /** The loan's row: its terms are the next card. With one open, it rests and says what's owed (one at a time). */
    private static ListRow loan(Styles styles, LowCashView low, StallCardFlow cards) {
        if (!low.canBorrow()) {
            return new ListRow(styles, Strings.price(UiLine.LOAN, low.loan()),
                    Strings.price(UiLine.LOAN_OPEN, low.owed()), null).resting();
        }
        return new ListRow(styles, Strings.price(low.owed() > 0 ? UiLine.LOAN_MORE : UiLine.LOAN, low.loan()),
                Strings.text(UiLine.LOAN_ROW), cards::loanTerms);
    }

    /** What a cheap-seller day would do, or why it can't be chosen now. */
    static String cheapDayLine(LowCashView low) {
        if (low.cheapSellersComing()) {
            return Strings.text(low.cheapSellersToday() ? UiLine.CHEAP_SET_TODAY : UiLine.CHEAP_SET_TOMORROW);
        }
        if (!low.canSendSellers()) {
            return Strings.price(UiLine.CHEAP_NO_CASH, low.leastPrice());
        }
        return Strings.text(low.cheapSellersToday() ? UiLine.CHEAP_TODAY : UiLine.CHEAP_TOMORROW);
    }
}
