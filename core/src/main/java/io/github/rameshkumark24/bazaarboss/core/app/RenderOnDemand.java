package io.github.rameshkumark24.bazaarboss.core.app;

/**
 * Frames only when something changes (DV-5; TRD TD-35). libGDX draws on input, on postRunnable and while a
 * stage's actions run; the platform asks for a frame when the insets or back change. The stage acts on the
 * real frame time, so motion keeps its pace below 30 fps; but a frame after an idle spell would carry the whole
 * spell, so a frame longer than 100 ms counts as 1/60 s and nothing jumps (LLD §5; U4).
 */
public final class RenderOnDemand {

    /** Longer than this is an idle spell, not a slow frame. */
    static final float IDLE = 0.1f;
    static final float ONE_FRAME = 1 / 60f;

    private RenderOnDemand() {
    }

    /** The time the stage should act on, for a frame that took this long. */
    public static float actTime(float frameSeconds) {
        return frameSeconds > IDLE ? ONE_FRAME : Math.max(0, frameSeconds);
    }
}
