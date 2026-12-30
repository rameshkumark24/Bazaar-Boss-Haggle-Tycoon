package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import io.github.rameshkumark24.bazaarboss.core.testing.FakeGl;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveHealth;
import io.github.rameshkumark24.bazaarboss.logic.game.SaveProblem;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The frame's middle (SV-5): sent to its top, it stays there. */
class ScreenFrameTest {

    private static final float FRAME = 1 / 60f;

    @TempDir
    File folder;

    private Application appBefore;

    /** A scroll pane's touch timer only checks that there is an app: any instance will do. */
    @BeforeEach
    void anApp() {
        appBefore = Gdx.app;
        Gdx.app = (Application) Proxy.newProxyInstance(Application.class.getClassLoader(),
                new Class<?>[] {Application.class}, (proxy, method, args) -> {
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    @AfterEach
    void putBack() {
        Gdx.app = appBefore;
    }

    @Test
    void sentToItsTopMidFling_theMiddleStaysThere_soTheBannerIsInSight() {
        ScrollPane middle = flungDown();

        ScreenFrame.toTop(middle);
        for (int frame = 0; frame < 120; frame++) {
            middle.act(FRAME);
        }

        assertEquals(0, middle.getScrollY());
        assertEquals(0, middle.getVisualScrollY());
    }

    /** One copy for every screen whose middle is a column (Phase 22a): the banner comes to its first row, and leaves. */
    @Test
    void aColumnsFirstRow_holdsTheSavesBanner_onlyWhileSavingFails() throws IOException {
        FakeGl gl = new FakeGl();
        try {
            Table middle = new Table();
            Actor below = new Actor();
            ScreenFrame screen = new ScreenFrame(FakeGl.styles(folder)) {
            };
            screen.column(middle);
            middle.add(below);

            screen.saveHealth(SaveHealth.unsaved(SaveProblem.STORAGE_FULL));
            assertTrue(middle.getCells().first().getActor() instanceof Banner);
            assertSame(below, middle.getCells().get(1).getActor());

            screen.saveHealth(SaveHealth.OK);
            assertNull(middle.getCells().first().getActor());
        } finally {
            gl.close();
        }
    }

    /** A tablet, or an unfolded phone (DV-6; DESIGN §2.6): 480 dp of screen in the middle, and the panel's fill wide. */
    @Test
    void onAWideScreen_everythingStaysInOneColumn_inTheMiddle() throws IOException {
        FakeGl gl = new FakeGl();
        try {
            ScreenFrame screen = new ScreenFrame(FakeGl.styles(folder)) {
            };
            for (float[] widthAndSide : new float[][] {{411, 16}, {512, 16}, {800, 160}}) {
                screen.setFillParent(false);
                screen.setSize(widthAndSide[0], 900);
                screen.validate();
                assertEquals(widthAndSide[1], screen.scroll.getX());
                assertEquals(widthAndSide[0] - 2 * widthAndSide[1], screen.scroll.getWidth());
                assertEquals(screen.scroll.getX(), screen.top.getX());
                assertEquals(widthAndSide[0], screen.panel.getWidth());
                assertEquals(widthAndSide[1], screen.panel.getPadLeft());
            }
        } finally {
            gl.close();
        }
    }

    /** Scrolled partway down and still moving: the finger has just let go. */
    private static ScrollPane flungDown() {
        Actor tall = new Actor();
        tall.setSize(300, 4000);
        ScrollPane middle = new ScrollPane(tall);
        middle.setSize(300, 600);
        middle.validate();
        middle.fling(1, 0, -1500);
        for (int frame = 0; frame < 10; frame++) {
            middle.act(FRAME);
        }
        assertTrue(middle.isFlinging() && middle.getScrollY() > 0, "the fling is still going");
        return middle;
    }
}
