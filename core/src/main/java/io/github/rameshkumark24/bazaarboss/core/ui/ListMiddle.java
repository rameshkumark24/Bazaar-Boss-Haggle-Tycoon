package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

/**
 * A screen's scrolling middle with one long list in it, which draws only the rows in view (LLD §6 row 6). A scroll
 * pane tells its own child what's in view, and a list inside that child never hears of it: with 60 items in the
 * godown every frame drew all 60. The screen adds the list where it belongs, as to any table.
 */
public final class ListMiddle extends Table {

    private final Table rows;
    private final Rectangle inView = new Rectangle();

    /** @param rows the list, a direct child of this table once the screen has added it */
    public ListMiddle(Table rows) {
        this.rows = rows;
    }

    /** What's in view, in this table's coordinates: the scroll pane says so before each draw. */
    @Override
    public void setCullingArea(Rectangle area) {
        super.setCullingArea(area);
        if (area == null) {
            rows.setCullingArea(null);
        } else {
            rows.setCullingArea(inView.set(area.x - rows.getX(), area.y - rows.getY(), area.width, area.height));
        }
    }
}
