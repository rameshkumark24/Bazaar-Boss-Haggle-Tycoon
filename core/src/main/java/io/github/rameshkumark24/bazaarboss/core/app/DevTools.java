package io.github.rameshkumark24.bazaarboss.core.app;

/**
 * The dev menu's way into the game (LLD §1). Debug builds and the desktop window plug devtools in here before
 * the game starts; a release build plugs in nothing, so there's no menu to open (PRD §6). A long press on the
 * cash opens it.
 */
public interface DevTools {

    /** Opens the dev menu over the game. */
    void open(DevContext game);
}
