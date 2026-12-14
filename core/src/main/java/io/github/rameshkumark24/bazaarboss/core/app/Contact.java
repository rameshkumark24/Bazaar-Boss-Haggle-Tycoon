package io.github.rameshkumark24.bazaarboss.core.app;

/**
 * The game's public addresses (TRD §5.3): one contact email, the owner's own, public on Play, the waitlist page
 * and the policy (CR12), and the release's Play listing. The debug build's package has ".dev"; the listing never.
 */
public final class Contact {

    public static final String EMAIL = "rameshkumaroff@gmail.com";
    public static final String PLAY_APP = "market://details?id=io.github.rameshkumark24.bazaarboss";
    public static final String PLAY_WEB = "https://play.google.com/store/apps/details?id=io.github.rameshkumark24.bazaarboss";

    private Contact() {
    }
}
