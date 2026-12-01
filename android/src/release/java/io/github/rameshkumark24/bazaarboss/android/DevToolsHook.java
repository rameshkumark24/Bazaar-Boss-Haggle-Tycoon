package io.github.rameshkumark24.bazaarboss.android;

import io.github.rameshkumark24.bazaarboss.core.app.BazaarBossGame;

/** Release builds: no dev tools, by construction (LLD §1, PRD §6). The debug twin plugs them in. */
final class DevToolsHook {

    private DevToolsHook() {
    }

    static void install(BazaarBossGame game) {
        // Release builds have no dev tools: nothing to plug in, so a long press on the cash does nothing.
    }
}
