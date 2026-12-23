package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.stock.InspectView;

/**
 * An item's clues, as Inspect lists them (PRD F4 AC1; DESIGN §2.7, "Items and Inspect"): "Clues", then one row a clue
 * in the item's order, its kind over what it showed, or "Not checked yet"; one that gives a fake away says so. The
 * haggle's Inspect and the player's own item's share it (Phase 18).
 */
public final class ClueList extends Table {

    private final Styles styles;
    private final Table rows = new Table();

    public ClueList(Styles styles) {
        this.styles = styles;
        add(new DfLabel(styles, Strings.text(UiLine.CLUES), Type.LABEL, Palette.TEXT)).left().row();
        add(rows).growX().padTop(Space.S12);
    }

    public void show(InspectView inspect) {
        rows.clearChildren();
        boolean first = true;
        for (InspectView.Row clue : inspect.rows()) {
            Table row = new Table();
            row.add(new DfLabel(styles, Strings.clueKind(clue.kindId()), Type.CAPTION, Palette.TEXT_MUTED)).left()
                    .row();
            String said = Strings.text(clue.found() ? clue.lineId() : UiLine.NOT_CHECKED);
            row.add(wrapped(said, clue.found() ? Palette.TEXT : Palette.TEXT_MUTED)).growX().left().padTop(Space.S4)
                    .row();
            if (clue.givesAway()) {
                // The words carry it, never the colour alone (DESIGN §2.3).
                Table away = new Table();
                away.add(new DfLabel(styles, String.valueOf(Icons.ERROR), Type.ICON, Palette.LOSS)).top()
                        .padRight(Space.GAP);
                away.add(wrapped(Strings.text(UiLine.GIVES_AWAY), Palette.LOSS)).growX().left();
                row.add(away).growX().left().padTop(Space.S4);
            }
            rows.add(row).growX().left().padTop(first ? 0 : Space.S16).row();
            first = false;
        }
        invalidateHierarchy();
    }

    private DfLabel wrapped(String text, Color color) {
        DfLabel label = new DfLabel(styles, text, Type.BODY, color);
        label.setWrap(true, Align.left);
        return label;
    }
}
