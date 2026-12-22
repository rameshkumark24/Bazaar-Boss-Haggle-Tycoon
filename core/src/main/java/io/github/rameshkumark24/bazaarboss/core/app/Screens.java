package io.github.rameshkumark24.bazaarboss.core.app;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import io.github.rameshkumark24.bazaarboss.core.auction.AuctionFlow;
import io.github.rameshkumark24.bazaarboss.core.auction.AuctionScreen;
import io.github.rameshkumark24.bazaarboss.core.auction.RevealFlow;
import io.github.rameshkumark24.bazaarboss.core.auction.RevealScreen;
import io.github.rameshkumark24.bazaarboss.core.auction.SortFlow;
import io.github.rameshkumark24.bazaarboss.core.auction.SortScreen;
import io.github.rameshkumark24.bazaarboss.core.godown.GodownFlow;
import io.github.rameshkumark24.bazaarboss.core.godown.GodownScreen;
import io.github.rameshkumark24.bazaarboss.core.godown.ItemFlow;
import io.github.rameshkumark24.bazaarboss.core.godown.ItemScreen;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleFlow;
import io.github.rameshkumark24.bazaarboss.core.haggle.HaggleScreen;
import io.github.rameshkumark24.bazaarboss.core.haggle.InspectScreen;
import io.github.rameshkumark24.bazaarboss.core.kanakku.KanakkuFlow;
import io.github.rameshkumark24.bazaarboss.core.kanakku.KanakkuScreen;
import io.github.rameshkumark24.bazaarboss.core.platform.Insets;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsRows;
import io.github.rameshkumark24.bazaarboss.core.settings.SettingsScreen;
import io.github.rameshkumark24.bazaarboss.core.stall.StallFlow;
import io.github.rameshkumark24.bazaarboss.core.stall.StallScreen;
import io.github.rameshkumark24.bazaarboss.core.text.Strings;
import io.github.rameshkumark24.bazaarboss.core.ui.ModalLayer;
import io.github.rameshkumark24.bazaarboss.core.ui.style.Styles;
import io.github.rameshkumark24.bazaarboss.logic.game.Game;
import java.util.Collections;
import java.util.List;

/**
 * The game's screens and how they lead to each other (APP-FLOW §1; LLD §1.2; out of {@link BazaarBossGame} since
 * Phase 17a): what each flow opens and closes, each screen made for the styles now, and what back does on it. They
 * are a stack ({@link ScreenRouter}) under one layer of cards ({@link ModalQueue}); back goes to one table
 * ({@link BackDispatcher}). A new screen is an open method, what opens it, and its row of the table, all here. The
 * flows outlive the screens, so {@link #build} makes the stack again as it stood (LC-2).
 */
final class Screens {

    private final PlatformServices platform;
    private final Launch launch;
    /** Opens the dev menu, from a long press on the cash; null in a release build. */
    private final Runnable devMenu;
    /** Null, all of them, while a newer save blocks the game. */
    private final HaggleFlow haggle;
    private final StallFlow stall;
    private final AuctionFlow auction;
    private final RevealFlow reveal;
    private final SortFlow sort;
    private final GodownFlow godown;
    private final ItemFlow item;
    private final KanakkuFlow kanakku;
    private Styles styles;
    private ScreenRouter router;
    private ModalQueue modals;
    private BackDispatcher dispatcher;
    private StallScreen stallScreen;
    /** The newer-save block, while it stands; null otherwise. */
    private NewerSaveScreen newerSave;

    /** @param devMenu what a long press on the cash opens in debug builds and the desktop window; null otherwise */
    Screens(PlatformServices platform, Launch launch, Runnable devMenu) {
        this.platform = platform;
        this.launch = launch;
        this.devMenu = devMenu;
        haggle = launch.flow();
        stall = launch.stall();
        auction = launch.auction();
        reveal = launch.reveal();
        sort = launch.sort();
        godown = launch.godown();
        item = launch.item();
        kanakku = launch.kanakku();
        if (!blocked()) {
            connect();
        }
    }

    /** Whether a newer save blocks the game: there's no game, and only the block shows (Phase 13). */
    private boolean blocked() {
        return stall == null;
    }

    /** What each flow opens, and where it goes back to. */
    private void connect() {
        // The morning's auction over the stall; Leave or its result's Continue brings the stall back (Phase 17).
        stall.onAuction(() -> {
            auction.begin();
            openAuction();
        });
        auction.onBackAtStall(step -> {
            stall.backAtStall(step);
            close();
            if (reveal.begin()) {
                openReveal();
            }
        });
        // A won lot comes out of its bag, then waits to be sorted, then the stall's morning goes on (Phase 18).
        reveal.onAllOut(() -> {
            close();
            if (sort.begin()) {
                openSort();
            }
        });
        sort.onBackAtStall(step -> {
            stall.backAtStall(step);
            close();
        });
        // One of the player's own items, close up, over the screen it was opened from.
        sort.onInspect(id -> {
            if (item.open(id, Strings.BACK_TO_LOT)) {
                openItem();
            }
        });
        // The godown over the stall; back brings the stall, its display as the godown left it.
        stall.onGodown(() -> {
            godown.begin();
            openGodown();
        });
        godown.onInspect(id -> {
            if (item.open(id, Strings.BACK_TO_GODOWN)) {
                openItem();
            }
        });
        godown.onBackAtStall(step -> {
            stall.backAtStall(step);
            close();
        });
        item.onClose(this::close);
        // Serving a customer opens their haggle over the stall; its Continue brings the stall back (F6 AC3).
        stall.onServe(() -> {
            haggle.begin();
            openHaggle();
        });
        haggle.onBackAtStall(step -> {
            stall.backAtStall(step);
            close();
            endTheDay();
        });
        // The day's end over the stall, whichever ended it; its Continue brings the stall's evening (Phase 19).
        stall.onKanakku(this::endTheDay);
        kanakku.onBackAtStall(step -> {
            stall.backAtStall(step);
            close();
        });
        // Inspect over the haggle; closing it brings the haggle back, which takes the display (Phase 15).
        haggle.onInspect(this::openInspect, this::close);
    }

    /** The kanakku, if the day has just ended. */
    private void endTheDay() {
        if (kanakku.begin()) {
            openKanakku();
        }
    }

    /**
     * The screens for these styles, on this layer, the stack as it stood: a new launch's from the save (APP-FLOW
     * §1.3), a rebuilt one's from the flows, Settings over them again if it was open.
     */
    void build(Styles now, Group app) {
        List<ScreenRouter.Kind> stood = router == null ? Collections.<ScreenRouter.Kind>emptyList() : router.kinds();
        styles = now;
        WidgetGroup layer = new WidgetGroup();
        layer.setFillParent(true);
        modals = new ModalQueue(new ModalLayer(styles));
        app.addActor(layer);
        app.addActor(modals.layer());
        router = new ScreenRouter(layer);
        router.onChange(modals::clear);
        if (blocked()) {
            newerSave = new NewerSaveScreen(styles, platform, launch.newerSaveFound());
            router.root(newerSave);
        } else {
            openStall();
            openWhereTheSaveSays();
            if (stood.contains(ScreenRouter.Kind.SETTINGS)) {
                openSettings();
            }
            launch.showCards(styles, modals, () -> router.top().shown());
        }
        dispatcher = new BackDispatcher(router, modals, () -> stallScreen.askLeave(), () -> haggle.backFromHaggle(),
                () -> haggle.closeInspect(), () -> newerSave.back())
                .row(ScreenRouter.Kind.AUCTION, () -> auction.back())
                .row(ScreenRouter.Kind.REVEAL, () -> reveal.back())
                .row(ScreenRouter.Kind.SORT, () -> sort.keepAll(null))
                .row(ScreenRouter.Kind.GODOWN, () -> godown.close())
                .row(ScreenRouter.Kind.ITEM, () -> item.close())
                .row(ScreenRouter.Kind.KANAKKU, () -> kanakku.next(null));
    }

    /** The stall, under everything else (F6). */
    private void openStall() {
        stallScreen = new StallScreen(styles, stall, platform, modals, this::openSettings);
        if (devMenu != null) {
            stallScreen.onCashLongPress(devMenu);
        }
        router.root(stallScreen);
    }

    /**
     * Over the stall, where the save says (APP-FLOW §1.3): a haggle in progress, or a result owed; the morning's
     * auction, paused as it comes back (F5 AC8), or its result (Phase 17); or a won lot, still coming out of its bag
     * or waiting to be sorted (Phase 18); or the day's kanakku, its tier-up card too (Phase 19). A rebuild opens the godown and Inspect again; a restart doesn't.
     */
    private void openWhereTheSaveSays() {
        if (haggle.active()) {
            openHaggle();
            if (haggle.inspecting()) {
                openInspect();
            }
        } else if (auction.active()) {
            openAuction();
        } else if (reveal.active()) {
            openReveal();
        } else if (sort.active()) {
            openSort();
        } else if (kanakku.active()) {
            openKanakku();
        } else if (godown.active()) {
            openGodown();
        }
        if (item.active()) {
            openItem();
        }
    }

    /** The served customer's haggle over the stall. */
    private void openHaggle() {
        HaggleScreen screen = new HaggleScreen(styles, haggle, platform, launch.pack().steps(), modals,
                this::openSettings);
        if (devMenu != null) {
            screen.onCashLongPress(devMenu);
        }
        open(screen);
    }

    /** The morning's auction over the stall (APP-FLOW row 5). */
    private void openAuction() {
        open(new AuctionScreen(styles, auction, platform, modals, this::openSettings));
    }

    /** A won lot coming out of its bag (APP-FLOW row 6a). */
    private void openReveal() {
        open(new RevealScreen(styles, reveal, platform, modals));
    }

    /** The lot to sort: keep or scrap (APP-FLOW row 6b). */
    private void openSort() {
        open(new SortScreen(styles, sort, platform, modals));
    }

    /** The day's end, over the stall (APP-FLOW row 8; Phase 19). */
    private void openKanakku() {
        open(new KanakkuScreen(styles, kanakku, platform, modals));
    }

    /** Everything the player holds, over the stall (APP-FLOW row 7; Phase 18). */
    private void openGodown() {
        open(new GodownScreen(styles, godown, platform, modals));
    }

    /** Inspect of one of the player's own items (APP-FLOW row 4; Phase 18). */
    private void openItem() {
        open(new ItemScreen(styles, item, platform));
    }

    /** Inspect over the haggle, showing the haggle's item (APP-FLOW row 4; Phase 15). */
    private void openInspect() {
        open(new InspectScreen(styles, haggle, platform, modals, this::openSettings));
    }

    /** Settings over the stall, or over the haggle, which stays paused under it (APP-FLOW row 9; F16 AC1). */
    private void openSettings() {
        open(new SettingsScreen(styles, platform, modals, SettingsRows.of(platform.versions(), Game.saveFormat()),
                router::pop));
    }

    /** This screen over the top one, showing its own card, if any, once it's on top. */
    private void open(ScreenRouter.Screen screen) {
        router.push(screen);
        screen.shown();
        Gdx.graphics.requestRendering();
    }

    /** The top screen goes, and the one under it comes back. */
    private void close() {
        router.pop();
        Gdx.graphics.requestRendering();
    }

    /** Back: the card that's up, or the top screen's row of the one table (APP-FLOW §1.7). */
    void back() {
        dispatcher.back();
    }

    /** The bars and cutout, in screen pixels, at this density: the top screen and the cards stay inside them. */
    void setInsets(Insets insets, float density) {
        router.setInsets(insets);
        modals.setSafeArea(insets.left / density, insets.bottom / density, insets.right / density,
                insets.top / density);
    }

    /** The shade down, a dialog, split screen: the haggle pauses, and the auction, so nobody bids meanwhile (LC-6). */
    void focusLost() {
        if (!blocked()) {
            haggle.pause();
            auction.pause();
        }
    }

    /** Going to the background: the auction pauses, so it's saved paused before the drain (F5 AC8). */
    void toBackground() {
        if (!blocked()) {
            auction.pause();
        }
    }
}
