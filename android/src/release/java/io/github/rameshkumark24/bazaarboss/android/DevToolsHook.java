package io.github.rameshkumark24.bazaarboss.android;

import android.content.Intent;
import android.view.View;
import io.github.rameshkumark24.bazaarboss.core.app.BazaarBossGame;
import io.github.rameshkumark24.bazaarboss.core.persist.FileSaveDisk;

/** Release builds: no dev tools, by construction (LLD §1, PRD §6). The debug twin plugs them in. */
final class DevToolsHook {

    private DevToolsHook() {
    }

    static void install(BazaarBossGame game) {
        // Release builds have no dev tools: nothing to plug in, so a long press on the cash does nothing.
    }

    static FileSaveDisk.Replace replace(Intent intent, FileSaveDisk.Replace real) {
        return real;
    }

    static void afterInitialize(Intent intent, View view) {
        // Release builds keep libGDX's own handling of the GL context: no dev switch reaches them.
    }
}
