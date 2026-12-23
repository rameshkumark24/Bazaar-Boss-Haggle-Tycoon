package io.github.rameshkumark24.bazaarboss.core.auction;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.GameButton;
import io.github.rameshkumark24.bazaarboss.core.ui.ItemPicture;
import io.github.rameshkumark24.bazaarboss.core.ui.TapListener;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Radius;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.stock.OwnedItemView;

/**
 * One of a won lot's items on the counter (DESIGN §2.7, "The Reveal and Sort"; Phase 18): its drawing, its name over
 * its condition, and, once the player has found it out, that it's a fake. The Reveal shows just that. On Sort it's
 * also a control: whether it's kept or goes for scrap, in words, with the selected item's border on one that goes; a
 * tap changes it, and Inspect is its own button. When Inspect would squeeze the words, it sits under them.
 */
final class LotTile extends Table {

    private final Styles styles;
    private final ItemPicture picture;
    private final Table words = new Table();
    private final DfLabel name;
    private final DfLabel condition;
    /** "Fake: worth ₹150 as scrap", or null until the player has found it out. */
    private final DfLabel fake;
    /** "Keep. Scrap value ₹40" or "Scrap for ₹40"; null on the Reveal. */
    private DfLabel state;
    /** The wider of its two wordings on one line: so marking an item never changes a tile's height. */
    private float stateWidth;
    private GameButton inspect;
    private TapListener click;
    private long scrapValue;
    private boolean marked;
    private boolean beside = true;

    LotTile(Styles styles, PlatformServices platform, OwnedItemView item) {
        this.styles = styles;
        picture = new ItemPicture(styles, platform, ItemPicture.ROW).show(item.artKit());
        name = wrapped(Strings.text(item.itemLineId()), Type.LABEL);
        name.setTextColor(Palette.TEXT);
        condition = wrapped(Strings.condition(item.condition()), Type.CAPTION);
        // In text, not loss: loss on a tile's pressed fill is under 4.5:1 (palette.py), and the words say it.
        fake = item.knownFake() ? wrapped(Strings.price(UiLine.FAKE, item.scrapValue()), Type.BODY) : null;
        if (fake != null) {
            fake.setTextColor(Palette.TEXT);
        }
        pad(Space.S12);
        setTouchable(Touchable.disabled);
        build();
    }

    /** The height of a tile whose words each take one line: the place kept for an item still in the bag. */
    static float leastHeight(Styles styles) {
        return 2 * Space.S12 + Math.max(ItemPicture.ROW, new DfLabel(styles, "", Type.LABEL, Palette.TEXT).getPrefHeight()
                + Space.S4 + new DfLabel(styles, "", Type.CAPTION, Palette.TEXT).getPrefHeight());
    }

    /** Whether the item's drawing shows yet. */
    boolean isDrawn() {
        return picture.isDrawn();
    }

    /** On Sort: a tap keeps it or marks it for scrap, and Inspect opens it. */
    LotTile sorting(OwnedItemView item, Runnable onTap, Runnable onInspect) {
        scrapValue = item.scrapValue();
        state = wrapped(Strings.price(UiLine.SCRAP_FOR, scrapValue), Type.BODY);
        stateWidth = state.oneLineWidth();
        state.setText(Strings.price(UiLine.KEEPING, scrapValue));
        stateWidth = Math.max(stateWidth, state.oneLineWidth());
        inspect = GameButton.labelled(styles, GameButton.Kind.SECONDARY, Strings.text(UiLine.INSPECT))
                .onTap(onInspect);
        click = new TapListener(onTap) {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                // Inspect's own taps never change the mark.
                return !event.getTarget().isDescendantOf(inspect) && super.touchDown(event, x, y, pointer, button);
            }
        };
        addListener(click);
        setTouchable(Touchable.enabled);
        mark(false);
        build();
        return this;
    }

    /** Kept, or going for scrap: in words, and with the border (DESIGN §2.3: never one alone). */
    void mark(boolean scrap) {
        marked = scrap;
        state.setText(Strings.price(scrap ? UiLine.SCRAP_FOR : UiLine.KEEPING, scrapValue));
        state.setTextColor(scrap ? Palette.TEXT : Palette.TEXT_MUTED);
        invalidateHierarchy();
    }

    /** Resting while a card is up or a step saves: no tap marks it. */
    void rest(boolean resting) {
        setTouchable(resting ? Touchable.disabled : Touchable.enabled);
        inspect.setDisabled(resting);
    }

    @Override
    public void layout() {
        if (inspect != null && getWidth() > 0) {
            float needed = Math.max(name.oneLineWidth(), Math.max(condition.widestWord(), stateWidth));
            float column = getWidth() - 2 * Space.S12 - ItemPicture.ROW - Space.S12 - Space.S12
                    - inspect.getPrefWidth();
            boolean fits = column >= needed;
            if (fits != beside) {
                beside = fits;
                build();
                invalidateHierarchy();
            }
        }
        super.layout();
    }

    @Override
    protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
        boolean pressed = click != null && click.isVisualPressed();
        batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
        styles.drawables.rounded(Radius.R8, pressed ? Palette.SURFACE_TONAL : Palette.SURFACE_RAISED)
                .draw(batch, x, y, getWidth(), getHeight());
        if (marked) {
            styles.drawables.border(Palette.TEXT).draw(batch, x, y, getWidth(), getHeight());
        }
    }

    private void build() {
        clearChildren();
        words.clearChildren();
        words.add(name).growX().left().row();
        words.add(condition).growX().left().padTop(Space.S4).row();
        if (fake != null) {
            words.add(fake).growX().left().padTop(Space.S4).row();
        }
        if (state != null) {
            words.add(state).growX().left().padTop(Space.S4).row();
        }
        top().left();
        add(picture).top().padRight(Space.S12);
        add(words).growX().top().left();
        if (inspect != null && beside) {
            add(inspect).top().right().padLeft(Space.S12);
        } else if (inspect != null) {
            row();
            add();
            add(inspect).left().padTop(Space.S8);
        }
    }

    private DfLabel wrapped(String text, Type type) {
        DfLabel label = new DfLabel(styles, text, type, Palette.TEXT_MUTED);
        label.setWrap(true, Align.left);
        return label;
    }
}
