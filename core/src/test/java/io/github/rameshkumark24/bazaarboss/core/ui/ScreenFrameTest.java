package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The frame's middle (SV-5): sent to its top, it stays there. */
class ScreenFrameTest {

    private static final float FRAME = 1 / 60f;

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
