package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Group;

import io.github.rameshkumark24.bazaarboss.core.auction.AuctionScreen;
import io.github.rameshkumark24.bazaarboss.core.auction.RevealScreen;
import io.github.rameshkumark24.bazaarboss.core.auction.SortScreen;
import io.github.rameshkumark24.bazaarboss.core.audio.Cues;
import io.github.rameshkumark24.bazaarboss.core.firstrun.VoicePickerScreen;
import io.github.rameshkumark24.bazaarboss.core.godown.GodownScreen;
import io.github.rameshkumark24.bazaarboss.core.godown.ItemScreen;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleScreen;
import io.github.rameshkumark24.bazaarboss.core.haggle.InspectScreen;
import io.github.rameshkumark24.bazaarboss.core.haggle.OwedResultCard;
import io.github.rameshkumark24.bazaarboss.core.kanakku.KanakkuScreen;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.settings.Credits;
import io.github.rameshkumark24.bazaarboss.core.settings.CreditsScreen;
import io.github.rameshkumark24.bazaarboss.core.settings.PlayerSettings;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsScreen;
import io.github.rameshkumark24.bazaarboss.core.share.Sharing;
import io.github.rameshkumark24.bazaarboss.core.stall.StallScreen;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.ScreenLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.content.Voice;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.util.Collections;
import java.util.List;

/**
 * The game's screens (APP-FLOW §1; LLD §1.2; out of {@link BazaarBossGame} since Phase 17a): each screen made for the
 * styles now, and what back does on it. They are a stack ({@link ScreenRouter}) under one layer of cards
 * ({@link ModalQueue}); back goes to one table ({@link BackDispatcher}). What leads where is {@link ScreenLinks}'s. A
 * new screen is an open method and its row of the table here, and what opens it there. The flows outlive the screens,
 * so {@link #build} makes the stack again as it stood (LC-2).
 */
final class Screens {

    private final PlatformServices platform;
    private final Launch launch;
    private final PlayerSettings settings;
    private final Sharing sharing;
    private final Cues cues;
    /** Opens the dev menu, from a long press on the cash; null in a release build. */
    private final Runnable devMenu;
    /** Null while there's no game: on the voice picker, and while a newer save blocks it. */
    private Flows flows;
    private Styles styles;
    private ScreenRouter router;
    private ModalQueue modals;
    private BackDispatcher dispatcher;
    private SmallWindow smallWindow;
    private StallScreen stallScreen;
    /** The newer-save block, while it stands; null otherwise. */
    private NewerSaveScreen newerSave;

    /** @param devMenu what a long press on the cash opens in debug builds and the desktop window; null otherwise */
    Screens(PlatformServices platform, Launch launch, PlayerSettings settings, Sharing sharing, Cues cues,
            Runnable devMenu) {
        this.platform = platform;
        this.launch = launch;
        this.settings = settings;
        this.sharing = sharing;
        this.cues = cues;
        this.devMenu = devMenu;
        connect();
    }

    /** The game's flows, once there's a game, each opening what it leads to, and heard. */
    private void connect() {
        flows = launch.flows();
        if (playing()) {
            new ScreenLinks(flows, this).connect();
            flows.onCue(cues::happened);
        }
    }

    /** Whether there's a game: not on the voice picker, nor while a newer save blocks it (APP-FLOW §1.3). */
    private boolean playing() {
        return flows != null;
    }

    /**
     * The screens for these styles, on this layer, the stack as it stood: a new launch's from the save (APP-FLOW
     * §1.3), a rebuilt one's from the flows, Settings over them again if it was open.
     */
    void build(Styles now, Group app) {
        List<ScreenRouter.Kind> stood = router == null ? Collections.<ScreenRouter.Kind>emptyList() : router.kinds();
        styles = now;
        ScreenLayer layer = new ScreenLayer(styles.motion);
        modals = new ModalQueue(new ModalLayer(styles));
        smallWindow = new SmallWindow(styles, layer, modals.layer());
        app.addActor(smallWindow);
        router = new ScreenRouter(layer);
        router.onChange(modals::clear);
        if (playing()) {
            openGame(stood);
        } else if (launch.first() == LaunchRouter.First.VOICE_PICKER) {
            router.root(new VoicePickerScreen(styles, settings, Strings::sample, this::startWith));
        } else {
            newerSave = new NewerSaveScreen(styles, platform, launch.newerSaveFound());
            router.root(newerSave);
        }
        dispatcher = new BackDispatcher(router, modals, () -> stallScreen.askLeave(),
                () -> flows.haggle.backFromHaggle(), () -> flows.haggle.closeInspect(), () -> newerSave.back())
                .row(ScreenRouter.Kind.AUCTION, () -> flows.auction.back())
                .row(ScreenRouter.Kind.REVEAL, () -> flows.reveal.back())
                .row(ScreenRouter.Kind.SORT, () -> flows.sort.keepAll(null))
                .row(ScreenRouter.Kind.GODOWN, () -> flows.godown.close())
                .row(ScreenRouter.Kind.ITEM, () -> flows.item.close())
                .row(ScreenRouter.Kind.KANAKKU, () -> flows.kanakku.next(null))
                .row(ScreenRouter.Kind.VOICE_PICKER, () -> Gdx.app.exit());
    }

    /** The game: the stall, and over it what the save says, then what stood over that before a rebuild. */
    private void openGame(List<ScreenRouter.Kind> stood) {
        openStall();
        openWhereTheSaveSays();
        if (router.top() == stallScreen) {
            showTop();
        }
        if (stood.contains(ScreenRouter.Kind.SETTINGS)) {
            openSettings();
        }
        if (stood.contains(ScreenRouter.Kind.CREDITS)) {
            openCredits();
        }
        launch.showCards(styles, modals, this::showTop);
    }

    /**
     * The top screen as it stands, its own card with it. Over the stall, a result the last run still owes comes first
     * (LC-3; K21): it goes up before the stall is shown, so the stall's controls rest under it.
     */
    private void showTop() {
        if (router.top() == stallScreen && flows.haggle.owedResultOnly()) {
            new OwedResultCard(styles, flows.haggle, modals, sharing, this::openHaggle).show();
        }
        router.top().shown();
    }

    /** One tap on the voice picker (F1 AC2): that voice, and the new game, on its first haggle in the same frame. */
    private void startWith(Voice voice) {
        settings.chooseVoice(voice);
        launch.startNewGame();
        connect();
        openGame(Collections.<ScreenRouter.Kind>emptyList());
        Gdx.graphics.requestRendering();
    }

    /** The stall, under everything else (F6). */
    private void openStall() {
        stallScreen = new StallScreen(styles, flows.stall, platform, modals, settings, this::openSettings);
        if (devMenu != null) {
            stallScreen.onCashLongPress(devMenu);
        }
        router.root(stallScreen);
    }

    /**
     * Over the stall, where the save says (APP-FLOW §1.3): a haggle in progress; the morning's auction, paused as it
     * comes back (F5 AC8), or its result (Phase 17); or a won lot, still coming out of its bag or waiting to be sorted
     * (Phase 18); or the day's kanakku, its tier-up card too (Phase 19). A haggle's result with no haggle left behind it
     * needs no screen of its own ({@link #showTop}). A rebuild opens the godown and Inspect again; a restart doesn't.
     */
    private void openWhereTheSaveSays() {
        if (flows.haggle.owedResultOnly()) {
            return;
        }
        if (flows.haggle.active()) {
            openHaggle();
            if (flows.haggle.inspecting()) {
                openInspect();
            }
        } else if (flows.auction.active()) {
            openAuction();
        } else if (flows.reveal.active()) {
            openReveal();
        } else if (flows.sort.active()) {
            openSort();
        } else if (flows.kanakku.active()) {
            openKanakku();
        } else if (flows.godown.active()) {
            openGodown();
        }
        if (flows.item.active()) {
            openItem();
        }
    }

    /** The served customer's haggle over the stall. */
    void openHaggle() {
        HaggleScreen screen = new HaggleScreen(styles, flows.haggle, platform, launch.pack().steps(), modals,
                sharing, this::openSettings);
        if (devMenu != null) {
            screen.onCashLongPress(devMenu);
        }
        open(screen);
    }

    /** The morning's auction over the stall (APP-FLOW row 5). */
    void openAuction() {
        open(new AuctionScreen(styles, flows.auction, platform, modals, this::openSettings));
    }

    /** A won lot coming out of its bag (APP-FLOW row 6a). */
    void openReveal() {
        open(new RevealScreen(styles, flows.reveal, platform, modals));
    }

    /** The lot to sort: keep or scrap (APP-FLOW row 6b). */
    void openSort() {
        open(new SortScreen(styles, flows.sort, platform, modals, this::openSettings));
    }

    /** The day's end, over the stall (APP-FLOW row 8; Phase 19). */
    void openKanakku() {
        open(new KanakkuScreen(styles, flows.kanakku, platform, modals, this::openSettings));
    }

    /** Everything the player holds, over the stall (APP-FLOW row 7; Phase 18). */
    void openGodown() {
        open(new GodownScreen(styles, flows.godown, platform, modals, this::openSettings));
    }

    /** Inspect of one of the player's own items (APP-FLOW row 4; Phase 18). */
    void openItem() {
        open(new ItemScreen(styles, flows.item, platform));
    }

    /** Inspect over the haggle, showing the haggle's item (APP-FLOW row 4; Phase 15). */
    void openInspect() {
        open(new InspectScreen(styles, flows.haggle, platform, modals, this::openSettings));
    }

    /** Settings over the screen with the gear or the Pause card, a haggle still paused under it (APP-FLOW row 9). */
    private void openSettings() {
        open(new SettingsScreen(styles, platform, modals, settings, launch::statsText, sharing, this::openCredits,
                this::close));
    }

    /** Credits & licences over Settings (APP-FLOW row 9; F16 AC3). Its file is read each time: it's seldom opened. */
    private void openCredits() {
        open(new CreditsScreen(styles, Credits.read(Gdx.files.internal(Credits.FILE).readString("UTF-8")),
                this::close));
    }

    /** This screen over the top one, showing its own card, if any, once it's on top. */
    private void open(ScreenRouter.Screen screen) {
        router.push(screen);
        screen.shown();
        Gdx.graphics.requestRendering();
    }

    /** The top screen goes, and the one under it comes back. The stall never goes: only the card over it does. */
    void close() {
        if (!router.pop()) {
            modals.clear();
            router.top().shown();
        }
        Gdx.graphics.requestRendering();
    }

    /**
     * Back: the card that's up, or the top screen's row of the one table (APP-FLOW §1.7). In a window too small to play
     * in it does nothing: whatever it did, the player couldn't see it.
     */
    void back() {
        if (!smallWindow.isUp()) {
            dispatcher.back();
        }
    }

    /** The window's new size, or a rebuilt game's: too small to play in, it pauses behind a card (DV-6). */
    void window(boolean tooSmall) {
        if (tooSmall) {
            focusLost();
        }
        smallWindow.show(tooSmall);
    }

    /** The bars and cutout, in screen pixels, at this density: the top screen and the cards stay inside them. */
    void setInsets(Insets insets, float density) {
        router.setInsets(insets);
        modals.setSafeArea(insets.left / density, insets.bottom / density, insets.right / density,
                insets.top / density);
        smallWindow.setSafeArea(insets.left / density, insets.bottom / density, insets.right / density,
                insets.top / density);
    }

    /** The shade down, a dialog, split screen: the haggle pauses, and the auction, so nobody bids meanwhile (LC-6). */
    void focusLost() {
        if (playing()) {
            flows.haggle.pause();
            flows.auction.pause();
        }
    }

    /** Going to the background: the auction pauses, so it's saved paused before the drain (F5 AC8). */
    void toBackground() {
        if (playing()) {
            flows.auction.pause();
        }
    }
}
