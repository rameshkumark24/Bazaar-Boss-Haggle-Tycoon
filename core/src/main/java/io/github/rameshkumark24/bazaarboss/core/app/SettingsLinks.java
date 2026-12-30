package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.report.Reporting;
import io.github.rameshkumark24.bazaarboss.core.settings.Credits;
import io.github.rameshkumark24.bazaarboss.core.settings.CreditsScreen;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsScreen;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import java.util.List;

/**
 * Settings, over the screen with the gear or the Pause card, and what opens from it (APP-FLOW row 9): Credits &
 * licences and Report a problem. Out of {@link Screens} before the reports made it longer (Phase 25). Made again with
 * the screens.
 */
final class SettingsLinks implements SettingsScreen.Links {

    private final Styles styles;
    private final PlatformServices platform;
    private final Launch launch;
    private final PlayerSettings settings;
    private final Sharing sharing;
    private final ModalQueue modals;
    private final Screens screens;
    private final Reporting reporting;

    SettingsLinks(Styles styles, PlatformServices platform, Launch launch, PlayerSettings settings, Sharing sharing,
            ModalQueue modals, Screens screens) {
        this.styles = styles;
        this.platform = platform;
        this.launch = launch;
        this.settings = settings;
        this.sharing = sharing;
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

    @Override
    public void back() {
        screens.close();
    }
}
