package io.github.rameshkumark24.bazaarboss.core.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Banners come and go under the top bar (DESIGN §2.7 row 10), each in its own row with an 8 dp gap below.
 * One that leaves takes its row with it, so the next banner sits where the first one did.
 */
class BannerColumnTest {

    private static final float GAP = 8;

    /**
     * libGDX's Cell asks Gdx.files only to know whether its defaults are still current, and with no Files at all
     * it rebuilds them forever. With no backend in a JVM test, this stands in; Table never calls it.
     */
    private static final Files NO_FILES = new Files() {
        @Override
        public FileHandle getFileHandle(String path, FileType type) {
            return null;
        }

        @Override
        public FileHandle classpath(String path) {
            return null;
        }

        @Override
        public FileHandle internal(String path) {
            return null;
        }

        @Override
        public FileHandle external(String path) {
            return null;
        }

        @Override
        public FileHandle absolute(String path) {
            return null;
        }

        @Override
        public FileHandle local(String path) {
            return null;
        }

        @Override
        public String getExternalStoragePath() {
            return null;
        }

        @Override
        public boolean isExternalStorageAvailable() {
            return false;
        }

        @Override
        public String getLocalStoragePath() {
            return null;
        }

        @Override
        public boolean isLocalStorageAvailable() {
            return false;
        }
    };

    private Files before;

    @BeforeEach
    void giveCellsAFilesObject() {
        before = Gdx.files;
        Gdx.files = NO_FILES;
    }

    @AfterEach
    void putItBack() {
        Gdx.files = before;
    }

    /** HaggleScreen's error banner leaves with remove() when a save lands again (F15 AC4). */
    @Test
    void aBannerThatLeavesTakesItsRowWithIt() {
        BannerColumn column = new BannerColumn();
        Actor first = banner(50);
        column.add(first).growX().padBottom(GAP).row();
        column.add(banner(40)).growX().padBottom(GAP).row();
        first.remove();
        assertEquals(40 + GAP, column.getPrefHeight(), 0.001f);
        column.add(banner(30)).growX().padBottom(GAP).row();
        assertEquals(40 + GAP + 30 + GAP, column.getPrefHeight(), 0.001f);
    }

    /** An info banner leaves on its own, with Actions.removeActor(), once its time is up. */
    @Test
    void anInfoBannerThatTimesOutTakesItsRowWithIt() {
        BannerColumn column = new BannerColumn();
        Actor info = banner(50);
        info.addAction(Actions.removeActor());
        column.add(info).growX().padBottom(GAP).row();
        info.act(0);
        column.add(banner(40)).growX().padBottom(GAP).row();
        assertEquals(40 + GAP, column.getPrefHeight(), 0.001f);
    }

    private static Actor banner(float height) {
        Actor actor = new Actor();
        actor.setSize(100, height);
        return actor;
    }
}
