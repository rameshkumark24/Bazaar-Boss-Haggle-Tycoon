package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * The coin and the player's cash, at the end of a screen's top bar (DESIGN §6; LLD §5: the haggle, the stall and the
 * auction each wrote it out until Phase 18's screens needed it too).
 */
public final class Purse extends Table {

    private final DfLabel cash;

    public Purse(Styles styles) {
        cash = new DfLabel(styles, "", Type.LABEL, Palette.TEXT);
        add(new DfLabel(styles, String.valueOf(Icons.COIN), Type.ICON, Palette.TEXT_MUTED)).padRight(Space.S8);
        add(cash);
    }

    public void show(long rupees) {
        cash.setText(IndianNumberFormat.rupees(rupees));
    }

    /** Debug builds and the desktop window: a long press on the cash opens the dev menu (LLD §1). */
    public void onLongPress(Runnable action) {
        setTouchable(Touchable.enabled);
        addListener(new ActorGestureListener() {
            @Override
            public boolean longPress(Actor actor, float x, float y) {
                action.run();
                return true;
            }
        });
    }
}
