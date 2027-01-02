package io.github.rameshkumark24.bazaarboss.core.audio;

/** What the flows tell as it happens (PRD F14). Whether it's heard and felt is for who listens: {@link Cues}. */
public interface Moments {

    /** Until a game is heard: what a launch comes back to has already happened (LC-3). */
    Moments UNHEARD = new Moments() {
        @Override
        public void happened(Cue cue) {
        }

        @Override
        public void slid(float good) {
        }
    };

    void happened(Cue cue);

    /** The player's finger moved the offer slider: 0 is the price on it that's worst for them, and 1 the best. */
    void slid(float good);
}
