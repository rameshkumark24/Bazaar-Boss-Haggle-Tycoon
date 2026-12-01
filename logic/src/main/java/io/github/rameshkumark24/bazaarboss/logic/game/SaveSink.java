package io.github.rameshkumark24.bazaarboss.logic.game;

/**
 * Where a commit's bytes go (LLD §3.1). game declares it, so the use cases never depend on files;
 * core.persist.SaveWriter implements it. It reports back through {@link Game#committed} and
 * {@link Game#commitFailed}, on the render thread.
 */
public interface SaveSink {

    /** Saves the whole state, as encoded bytes. A later commit may replace one not yet written (TD-04). */
    void commit(long seq, byte[] document);
}
