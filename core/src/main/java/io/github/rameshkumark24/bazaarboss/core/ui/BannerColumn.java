package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/**
 * The banners under the top bar (DESIGN §2.7 row 10), one to a row. A banner that leaves takes its row with it:
 * libGDX 1.14.2's Table keeps an empty cell, padding and all, for a removed actor, so each banner that left
 * would push the next one 8 dp lower. Every way out comes through here: remove(), and the info banner's
 * Actions.removeActor().
 */
public final class BannerColumn extends Table {

    @Override
    public Actor removeActorAt(int index, boolean unfocus) {
        Cell<Actor> cell = getCell(getChildren().get(index));
        Actor removed = super.removeActorAt(index, unfocus);
        if (cell != null) {
            getCells().removeValue(cell, true);
            invalidate();
        }
        return removed;
    }
}
