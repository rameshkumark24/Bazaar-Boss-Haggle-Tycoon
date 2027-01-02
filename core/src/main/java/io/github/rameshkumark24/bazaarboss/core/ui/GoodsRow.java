package io.github.rameshkumark24.bazaarboss.core.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;

/**
 * The item and its price on the table (DESIGN §2.7, "Items and Inspect"): the item's drawing, its name and the
 * lines under it, the price tag, and on the haggle Inspect under them. The tag sits beside the name while the
 * name's column still holds the name on one line and every word of the lines under it. When it can't, as at XL
 * text on a 316 dp phone, the tag moves under the drawing and the name, as the action row stacks, so no word
 * breaks in two (DESIGN §6). Found on the emulator in Phase 15: the 72 dp drawing and a ₹2,170 tag left "table
 * radio" a 35 dp column; a ₹655 tag left "Brass lamp" one word a line. The haggle and both Inspects use it (the
 * player's own item's from Phase 18, when it moved here from core.haggle).
 */
public final class GoodsRow extends Table {

    private final ItemPicture picture;
    private final Table named;
    private final DfLabel name;
    private final DfLabel[] lines;
    private final PriceTag tag;
    /** Inspect on the haggle; null on Inspect itself. */
    private final Actor under;
    private boolean beside = true;
    private boolean tight;

    /**
     * @param named the name and the lines under it, as one column
     * @param name the item's name in that column, kept on one line beside the tag
     * @param lines the other labels in that column, each kept from breaking a word
     */
    public GoodsRow(ItemPicture picture, Table named, PriceTag tag, Actor under, DfLabel name, DfLabel... lines) {
        this.picture = picture;
        this.named = named;
        this.name = name;
        this.lines = lines;
        this.tag = tag;
        this.under = under;
        build();
    }

    /** The tag's words over its amount: "He asks" from a seller, "Market price" on the player's own item. */
    public void showPrice(CharSequence caption, long amount) {
        tag.setCaption(caption);
        tag.setAmount(amount);
    }

    /**
     * The same price tag, whose price just moved: it swings (F23; Phase 30e).
     *
     * @param change what moved, in the player's favour, or null. It lifts off the tag only where the tag is beside the
     *     name, with the gap between two groups over it
     */
    public void movePrice(CharSequence caption, long amount, CharSequence change) {
        tag.setCaption(caption);
        tag.moveTo(amount, beside ? change : null);
    }

    /** On a short screen: a smaller drawing, and Inspect at the end of the tag's row when the tag moves under (K14). */
    public void setTight(boolean tight) {
        if (tight != this.tight) {
            this.tight = tight;
            picture.setShownSize(tight ? ItemPicture.SMALL : ItemPicture.LARGE);
            build();
            invalidateHierarchy();
        }
    }

    /**
     * Whether the tag fits beside the name: the name's column, after the drawing, the tag and the gaps between,
     * is still as wide as the column needs.
     */
    static boolean tagFitsBeside(float width, float pictureWidth, float tagWidth, float needed) {
        float column = width - (pictureWidth + Space.S12) - (Space.S12 + tagWidth + Space.S8);
        return column >= needed;
    }

    @Override
    public void layout() {
        float width = getWidth();
        float needed = name.oneLineWidth();
        for (DfLabel line : lines) {
            needed = Math.max(needed, line.widestWord());
        }
        boolean fits = width <= 0 || tagFitsBeside(width, picture.getPrefWidth(), tag.getPrefWidth(), needed);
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
                add(under).colspan(3).left().padTop(tight ? Space.S8 : Space.S12);
            }
        } else {
            add(named).growX().top().left().row();
            if (tight && under != null) {
                add(new ActionRow(true).button(tag).button(under)).colspan(2).growX().padTop(Space.S12).padRight(Space.S8);
                return;
            }
            add(tag).colspan(2).left().padTop(Space.S12);
            if (under != null) {
                row();
                add(under).colspan(2).left().padTop(Space.S12);
            }
        }
    }
}
