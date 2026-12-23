package io.github.rameshkumark24.bazaarboss.core.persist;

/** Where the settings are kept (LLD §3.1's port). A fake in memory stands in for it in tests. */
public interface SettingsStore {

    /** What was last saved, or {@link Settings#FRESH} on a new install. Never fails: what can't be read is its default. */
    Settings load();

    void save(Settings settings);
}
