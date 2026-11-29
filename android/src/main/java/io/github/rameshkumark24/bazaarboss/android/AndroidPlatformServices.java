package io.github.rameshkumark24.bazaarboss.android;

import android.app.Activity;
import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;

/** What Android does for the game (LLD §3.1). The hand-offs, insets and back join in Phase 6's checkpoint 6. */
final class AndroidPlatformServices implements PlatformServices {

    private final Activity activity;

    AndroidPlatformServices(Activity activity) {
        this.activity = activity;
    }

    @Override
    public float fontScale() {
        return activity.getResources().getConfiguration().fontScale;
    }

    @Override
    public float density() {
        return activity.getResources().getDisplayMetrics().density;
    }
}
