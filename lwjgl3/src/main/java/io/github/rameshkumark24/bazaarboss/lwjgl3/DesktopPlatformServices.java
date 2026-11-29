package io.github.rameshkumark24.bazaarboss.lwjgl3;

import io.github.rameshkumark24.bazaarboss.core.platform.PlatformServices;

/**
 * The desktop window's stand-in for the phone (development only). A dp is a pixel unless the
 * {@code bazaarboss.density} property says otherwise; {@code bazaarboss.fontScale} plays Android's font scale.
 */
final class DesktopPlatformServices implements PlatformServices {

    @Override
    public float fontScale() {
        return Float.parseFloat(System.getProperty("bazaarboss.fontScale", "1"));
    }

    @Override
    public float density() {
        return Float.parseFloat(System.getProperty("bazaarboss.density", "1"));
    }
}
