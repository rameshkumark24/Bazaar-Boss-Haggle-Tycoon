package io.github.rameshkumark24.bazaarboss.core.haggle;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.logic.haggle.HaggleView;

/**
 * The item and its price on the table (DESIGN §2.7, "Items and Inspect"): the item's drawing, its name and the
 * lines under it, the price tag, and on the haggle Inspect under them. The tag sits beside the name while the
 * name's column still holds the name on one line and every word of the lines under it. When it can't, as at XL
 * text on a 316 dp phone, the tag moves under the drawing and the name, as the action row stacks, so no word
 * breaks in two (DESIGN §6). Found on the emulator in Phase 15: the 72 dp drawing and a ₹2,170 tag left "table
 * radio" a 35 dp column; a ₹655 tag left "Brass lamp" one word a line. The haggle and Inspect both use it.
 */
final class GoodsRow extends Table {

    private final Actor picture;
    private final Table named;
    private final DfLabel name;
    private final DfLabel[] lines;
    private final PriceTag tag;
    /** Inspect on the haggle; null on Inspect itself. */
    private final Actor under;
    private boolean beside = true;

    /**
     * @param named the name and the lines under it, as one column
     * @param name the item's name in that column, kept on one line beside the tag
     * @param lines the other labels in that column, each kept from breaking a word
     */
    GoodsRow(Actor picture, Table named, PriceTag tag, Actor under, DfLabel name, DfLabel... lines) {
        this.picture = picture;
        this.named = named;
        this.name = name;
        this.lines = lines;
        this.tag = tag;
        this.under = under;
        build();
    }

    /** The price on the table, their price both ways: "He asks" from a seller, "She offers" from a buyer. */
    void showPrice(HaggleView haggle) {
        tag.setCaption(Strings.text(haggle.aboutCustomer(haggle.buying() ? Strings.ASKS : Strings.OFFERS)));
        tag.setAmount(haggle.priceOnTable());
    }

    /**
     * Whether the tag fits beside the name: the name's column, after the drawing, the tag and the gaps between,
     * is still as wide as the column needs.
     */
    static boolean tagFitsBeside(float width, float tagWidth, float needed) {
        float column = width - (ItemPicture.LARGE + Space.S12) - (Space.S12 + tagWidth + Space.S8);
        return column >= needed;
    }

    @Override
    public void layout() {
        float width = getWidth();
        float needed = name.oneLineWidth();
        for (DfLabel line : lines) {
            needed = Math.max(needed, line.widestWord());
        }
        boolean fits = width <= 0 || tagFitsBeside(width, tag.getPrefWidth(), needed);
        if (fits != beside) {
            beside = fits;
            build();
            // As the action row does: a row that changed shape once it knew its width asks for layout again.
            invalidateHierarchy();
        }
        super.layout();
    }

    private void build() {
        clearChildren();
        // The name sits beside the drawing: items of one shape and material look alike (DESIGN §2.7, 14).
        add(picture).top().padRight(Space.S12);
        if (beside) {
            add(named).growX().top().left().padRight(Space.S12);
            add(tag).top().right().padRight(Space.S8);
            if (under != null) {
                row();
                add(under).colspan(3).left().padTop(Space.S12);
            }
        } else {
            add(named).growX().top().left().row();
            add(tag).colspan(2).left().padTop(Space.S12);
            if (under != null) {
                row();
                add(under).colspan(2).left().padTop(Space.S12);
            }
        }
    }
}
