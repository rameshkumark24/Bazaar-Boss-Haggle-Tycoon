package io.github.rameshkumark24.bazaarboss.core.platform;

/** Hears the window's focus, on the render thread. */
public interface FocusListener {

    void focusChanged(boolean hasFocus);
}
