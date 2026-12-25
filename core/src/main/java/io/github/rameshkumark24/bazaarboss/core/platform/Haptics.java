package io.github.rameshkumark24.bazaarboss.core.platform;

/** What makes the phone pulse (LLD §3.1). The caller checks the Vibration setting. */
public interface Haptics {

    void pulse(int ms);
}
