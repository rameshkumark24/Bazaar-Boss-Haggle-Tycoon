package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.report.Reporting;
import io.github.rameshkumark24.bazaarboss.core.settings.Credits;
import io.github.rameshkumark24.bazaarboss.core.settings.CreditsScreen;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsScreen;
import io.github.rameshkumark24.bazaarboss.core.settings.StartOverCards;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalCard;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import java.util.List;

/**
 * Settings, over the screen with the gear or the Pause card, and what opens from it (APP-FLOW row 9): Credits &
 * licences, Report a problem and Start over. Out of {@link Screens} before the reports made it longer (Phase 25). Made
 * again with the screens.
 */
final class SettingsLinks implements SettingsScreen.Links {

    private final Styles styles;
    private final PlatformServices platform;
    private final Launch launch;
    private final PlayerSettings settings;
    private final Sharing sharing;
    private final StartOver startOver;
    private final ModalQueue modals;
    private final Screens screens;
    private final Reporting reporting;
    /** Start over's second card, while it's up. */
    private ModalCard lastCard;

    SettingsLinks(Styles styles, PlatformServices platform, Launch launch, PlayerSettings settings, Sharing sharing,
            StartOver startOver, ModalQueue modals, Screens screens) {
        this.styles = styles;
        this.platform = platform;
        this.launch = launch;
        this.settings = settings;
        this.sharing = sharing;
        this.startOver = startOver;
        this.modals = modals;
        this.screens = screens;
        reporting = new Reporting(styles, platform, modals, launch.found(), screens::showTop);
    }

    /** Settings over the screen that asked for it, a haggle still paused under it. */
    void open() {
        screens.open(new SettingsScreen(styles, platform, modals, settings, launch::statsText, sharing, this));
    }

    /** Settings, and Credits over it, if they were open before a rebuild (LC-2). */
    void reopen(List<ScreenRouter.Kind> stood) {
        if (stood.contains(ScreenRouter.Kind.SETTINGS)) {
            open();
        }
        if (stood.contains(ScreenRouter.Kind.CREDITS)) {
            credits();
        }
        if (startOver.running()) {
            askAgain();
        }
    }

    /** After a Start over the phone cut short: the card that says so, once whatever else is up has gone. */
    void sayWhatStayed() {
        if (startOver.failed()) {
            modals.offer(StartOverCards.notDeleted(styles, () -> {
                startOver.told();
                closeCard();
            }));
        }
    }

    /** Reports, for the launch card too, and a long press on a line (F19). */
    Reporting reporting() {
        return reporting;
    }

    /** Credits & licences over Settings (F16 AC3). Its file is read each time: it's seldom opened. */
    @Override
    public void credits() {
        screens.open(new CreditsScreen(styles, Credits.read(Gdx.files.internal(Credits.FILE).readString("UTF-8")),
                screens::close));
    }

    @Override
    public void report() {
        reporting.choose();
    }

    /** Twice (F17 AC1): what goes, then that it's for good. */
    @Override
    public void startOver() {
        show(StartOverCards.first(styles, this::askAgain, this::closeCard));
    }

    private void askAgain() {
        lastCard = StartOverCards.second(styles, this::deleteMyGame, this::closeCard);
        if (startOver.running()) {
            StartOverCards.deleting(lastCard);
        }
        show(lastCard);
    }

    /** From here the card only waits: the voice picker takes its place (F17 AC3). */
    private void deleteMyGame() {
        StartOverCards.deleting(lastCard);
        startOver.start();
    }

    private void show(ModalCard card) {
        modals.show(card);
        Gdx.graphics.requestRendering();
    }

    private void closeCard() {
        modals.hide();
        Gdx.graphics.requestRendering();
    }

    @Override
    public void back() {
        screens.close();
    }
}
