package io.github.rameshkumark24.bazaarboss.core.share;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.rameshkumark24.bazaarboss.core.text.Fonts;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.text.UiLine;
import io.github.rameshkumark24.bazaarboss.core.ui.DfLabel;
import io.github.rameshkumark24.bazaarboss.core.ui.Icons;
import io.github.rameshkumark24.bazaarboss.core.ui.PriceTag;
import io.github.rameshkumark24.bazaarboss.core.ui.Scenery;
import io.github.rameshkumark24.bazaarboss.core.ui.Signboard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Motion;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Palette;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Space;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.core.ui.style.TextSize;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Type;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import io.github.rameshkumark24.bazaarboss.logic.kernel.IndianNumberFormat;

/**
 * The deal card (PRD F12; DESIGN §2.7): 1080 pixels square, the same from every phone. It holds F12's list and nothing
 * more: the item, what it was bought and sold for, the coin, the game's name, "Game money. No real money." and Deepu
 * cheering (Phase 30b), with no IDs, no links and no banknotes, and never the look of a receipt (AB-1). The stall's
 * awning and paper tag make it this game's. Built from the screens' own components, drawn once off screen, on the render thread.
 */
final class DealCardPicture implements Sharing.Painter {

    static final int SIDE_PIXELS = 1080;
    /** The card is laid out in dp, as a screen is, three pixels to each. */
    private static final float DENSITY = 3;
    private static final float SIDE = SIDE_PIXELS / DENSITY;
    /** The item's drawing, dp. */
    private static final float ITEM = 96;
    /** Deepu's, in the corner the words at the foot leave free, and how far he is from its edges, dp. */
    private static final float GENIE = 104;
    /** The shop's sign at the foot, beside Deepu, dp. */
    private static final float SIGN = 208;
    private static final float ARROW = Type.ICON.sizeDp;

    private final Fonts fonts;

    DealCardPicture(Fonts fonts) {
        this.fonts = fonts;
    }

    @Override
    public int itemPixels() {
        return Math.round(ITEM * DENSITY);
    }

    @Override
    public int geniePixels() {
        return Math.round(GENIE * DENSITY);
    }

    @Override
    public Pixmap paint(DealResult deal, Pixmap item, Pixmap genie) {
        // The text size M whatever the player's own: it's the same picture for everyone.
        Styles styles = new Styles(fonts, DENSITY, TextSize.M, new Motion(() -> 0));
        Texture drawing = texture(item);
        Texture cheer = genie == null ? null : texture(genie);
        SpriteBatch batch = new SpriteBatch(100);
        FrameBuffer canvas = new FrameBuffer(Pixmap.Format.RGBA8888, SIDE_PIXELS, SIDE_PIXELS, false);
        try {
            Table card = layout(styles, deal, image(drawing));
            if (cheer != null) {
                Image cheering = image(cheer);
                cheering.setBounds(SIDE - Space.S12 - GENIE, Space.S12, GENIE, GENIE);
                card.addActor(cheering);
            }
            batch.getProjectionMatrix().setToOrtho2D(0, 0, SIDE, SIDE);
            canvas.begin();
            ScreenUtils.clear(Palette.SURFACE);
            // The picture stays opaque: blending an edge would otherwise thin its alpha too.
            Gdx.gl.glColorMask(true, true, true, false);
            batch.begin();
            card.draw(batch, 1);
            batch.end();
            Gdx.gl.glColorMask(true, true, true, true);
            Pixmap picture = Pixmap.createFromFrameBuffer(0, 0, SIDE_PIXELS, SIDE_PIXELS);
            canvas.end();
            return picture;
        } finally {
            canvas.dispose();
            batch.dispose();
            drawing.dispose();
            if (cheer != null) {
                cheer.dispose();
            }
            styles.dispose();
        }
    }

    private static Texture texture(Pixmap drawn) {
        Texture texture = new Texture(drawn);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }

    private static Image image(Texture texture) {
        return new Image(new TextureRegionDrawable(new TextureRegion(texture)));
    }

    /** The awning; the item and its name; bought, an arrow, sold; then what the money is, and whose card it is. */
    private static Table layout(Styles styles, DealResult deal, Image item) {
        Table card = new Table();
        card.top().left();
        card.add(new Scenery.Awning(styles)).growX().row();
        Table goods = new Table();
        goods.add(item).size(ITEM);
        DfLabel name = new DfLabel(styles, Strings.text(deal.itemLineId()), Type.TITLE, Palette.TEXT);
        name.setWrap(true, Align.left);
        goods.add(name).growX().padLeft(Space.S16);
        card.add(goods).growX().pad(Space.S24, Space.S24, 0, Space.S24).row();
        card.add(prices(styles, deal)).left().pad(Space.S24, Space.S24, 0, Space.S24).row();
        Table money = new Table();
        money.add(new DfLabel(styles, String.valueOf(Icons.COIN), Type.ICON, Palette.TEXT_MUTED)).padRight(Space.GAP);
        money.add(new DfLabel(styles, Strings.text(UiLine.GAME_MONEY), Type.LABEL, Palette.TEXT));
        card.add(money).left().expandY().bottom().padLeft(Space.S24).row();
        card.add(new Signboard(styles)).width(SIGN).left().pad(Space.INSIDE, Space.S24, Space.S24, Space.S24);
        card.setBounds(0, 0, SIDE, SIDE);
        // A wrapped name knows its height only once it has its width: the second time settles it.
        card.validate();
        card.invalidate();
        card.validate();
        return card;
    }

    /** "Bought ₹200", the arrow, and the price tag: "Sold ₹1,800". */
    private static Table prices(Styles styles, DealResult deal) {
        Table prices = new Table();
        Table bought = new Table();
        bought.left();
        bought.add(new DfLabel(styles, Strings.text(UiLine.CARD_BOUGHT), Type.CAPTION, Palette.TEXT_MUTED)).left().row();
        bought.add(new DfLabel(styles, IndianNumberFormat.rupees(deal.costBasis()), Type.TAG, Palette.TEXT)).left();
        PriceTag sold = new PriceTag(styles);
        sold.setCaption(Strings.text(UiLine.CARD_SOLD));
        sold.setAmount(deal.price());
        prices.add(bought).left();
        prices.add(arrow(styles)).size(ARROW).padLeft(Space.S16).padRight(Space.S16);
        prices.add(sold);
        return prices;
    }

    /** The back arrow, turned to point on: no font of ours has an arrow, and the icons have only this one. */
    private static Actor arrow(Styles styles) {
        Container<DfLabel> arrow = new Container<>(new DfLabel(styles, String.valueOf(Icons.BACK), Type.ICON,
                Palette.TEXT_MUTED));
        arrow.setTransform(true);
        arrow.setOrigin(ARROW / 2, ARROW / 2);
        arrow.setRotation(180);
        return arrow;
    }
}
