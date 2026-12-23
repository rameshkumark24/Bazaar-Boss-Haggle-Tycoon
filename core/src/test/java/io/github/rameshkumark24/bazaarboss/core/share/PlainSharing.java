package io.github.rameshkumark24.bazaarboss.core.share;

import com.badlogic.gdx.graphics.Pixmap;
import io.github.rameshkumark24.bazaarboss.core.testing.RecordingPlatform;
import io.github.rameshkumark24.bazaarboss.logic.haggle.DealResult;
import java.util.function.LongSupplier;

/**
 * Sharing as a launch makes it, on a phone that writes down what's sent, but with a blank card and no second thread:
 * what's drawn on the real card takes the emulator (LLD §7.6).
 */
public final class PlainSharing {

    private PlainSharing() {
    }

    public static Sharing on(RecordingPlatform phone, LongSupplier monotonicMs) {
        return new Sharing(phone, Runnable::run, new BlankCard(), monotonicMs);
    }

    private static final class BlankCard implements Sharing.Painter {
        @Override
        public int itemPixels() {
            return 16;
        }

        @Override
        public Pixmap paint(DealResult deal, Pixmap item) {
            return new Pixmap(16, 16, Pixmap.Format.RGBA8888);
        }
    }
}
