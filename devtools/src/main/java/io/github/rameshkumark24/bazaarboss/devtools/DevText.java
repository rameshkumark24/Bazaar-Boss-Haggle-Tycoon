package io.github.rameshkumark24.bazaarboss.devtools;

import io.github.rameshkumark24.bazaarboss.core.app.FrameTimes;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import java.util.Locale;

/** The dev tools' words for a voice. The text test's fills are logic's {@code LongestFills}, as the validator's. */
final class DevText {

    private DevText() {
    }

    /** A voice's name, as the voice picker will say it. */
    static String name(Voice voice) {
        switch (voice) {
            case TANGLISH:
                return "Tanglish";
            case HINGLISH:
                return "Hinglish";
            default:
                return "English";
        }
    }

    /**
     * "Render time on the CPU: p95 12.3 ms, the slowest 20.1 ms, over the last 300 frames drawn." Only act and draw:
     * F20 AC3's whole frame adds the GPU and the buffer swap, which Phase 29 measures on the phone (K18).
     */
    static String frameTime(FrameTimes times) {
        if (times.count() == 0) {
            return "Render time: no frames drawn yet.";
        }
        return String.format(Locale.ROOT, "Render time on the CPU: p95 %.1f ms, the slowest %.1f ms, over the last"
                + " %d frames drawn. The GPU and the swap aren't in it.", times.p95Ms(), times.maxMs(), times.count());
    }
}
