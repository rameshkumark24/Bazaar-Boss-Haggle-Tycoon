package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A long list draws only its rows in view, wherever it sits in the middle (LLD §6 row 6). */
class ListMiddleTest {

    private static final float HEADER = 100;
    private static final float ROW = 72;

    private final List<Integer> drawn = new ArrayList<>();
    private Files filesBefore;
    private ListMiddle middle;

    /** A table's cells read {@code Gdx.files} only to see whether the app has restarted: any instance will do. */
    @BeforeEach
    void aLongList() {
        filesBefore = Gdx.files;
        Gdx.files = (Files) Proxy.newProxyInstance(Files.class.getClassLoader(), new Class<?>[] {Files.class},
                (proxy, method, args) -> {
                    throw new UnsupportedOperationException(method.getName());
                });
        Table rows = new Table();
        middle = new ListMiddle(rows);
        middle.top();
        middle.add(new Actor()).size(300, HEADER).row();
        for (int i = 0; i < 60; i++) {
            rows.add(new Row(i)).size(300, ROW).row();
        }
        middle.add(rows).row();
        middle.setSize(300, HEADER + 60 * ROW);
        middle.validate();
    }

    @AfterEach
    void putBack() {
        Gdx.files = filesBefore;
    }

    @Test
    void onlyTheRowsInView_areDrawn() {
        // The top 300: the header, then two rows and most of a third.
        assertEquals(Arrays.asList(0, 1, 2), draw(middle.getHeight() - 300, 299));
        // Halfway down, from inside row 30 to inside row 33.
        assertEquals(Arrays.asList(30, 31, 32, 33), draw(middle.getHeight() - HEADER - 33 * ROW - 40, 3 * ROW + 20));
        // The very end.
        assertEquals(Arrays.asList(58, 59), draw(0, 2 * ROW - 1));
    }

    @Test
    void withNothingSaidAboutTheView_everyRowIsDrawn() {
        middle.setCullingArea(new Rectangle(0, 0, 300, 10));
        middle.setCullingArea(null);
        middle.draw(null, 1);
        assertEquals(60, drawn.size());
    }

    private List<Integer> draw(float bottom, float height) {
        drawn.clear();
        middle.setCullingArea(new Rectangle(0, bottom, 300, height));
        middle.draw(null, 1);
        List<Integer> inOrder = new ArrayList<>(drawn);
        Collections.sort(inOrder);
        return inOrder;
    }

    private final class Row extends Actor {
        private final int index;

        Row(int index) {
            this.index = index;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {
            drawn.add(index);
        }
    }
}
