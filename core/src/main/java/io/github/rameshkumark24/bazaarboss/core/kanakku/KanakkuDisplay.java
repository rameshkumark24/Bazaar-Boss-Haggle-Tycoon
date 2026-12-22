package io.github.rameshkumark24.bazaarboss.core.kanakku;

import io.github.rameshkumark24.bazaarboss.core.app.ScreenFlow;
import io.github.rameshkumark24.bazaarboss.logic.game.DayStep;
import io.github.rameshkumark24.bazaarboss.logic.player.TierUpView;

/** What the day's end asks of its screen (PRD F10; Phase 19). */
public interface KanakkuDisplay extends ScreenFlow.Display {
    /** The finished day, its goal and whether the upgrade is there. */
    void render(DayStep step);

    /** The tier-up card, or null for none (F7 AC3). */
    void showTierUp(TierUpView tierUp);
}
