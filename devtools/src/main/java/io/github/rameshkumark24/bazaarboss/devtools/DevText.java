package io.github.rameshkumark24.bazaarboss.devtools;

import io.github.rameshkumark24.bazaarboss.logic.content.Voice;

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
}
