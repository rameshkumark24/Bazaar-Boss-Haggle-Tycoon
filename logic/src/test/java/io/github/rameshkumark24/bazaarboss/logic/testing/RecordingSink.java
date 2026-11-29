package io.github.rameshkumark24.bazaarboss.logic.testing;

import io.github.rameshkumark24.bazaarboss.logic.game.SaveSink;
import java.util.ArrayList;
import java.util.List;

/** A save sink that keeps every commit, as the writer would receive them. */
public final class RecordingSink implements SaveSink {

    private final List<Long> seqs = new ArrayList<>();
    private final List<byte[]> documents = new ArrayList<>();

    @Override
    public void commit(long seq, byte[] document) {
        seqs.add(seq);
        documents.add(document.clone());
    }

    public int commits() {
        return seqs.size();
    }

    public List<Long> seqs() {
        return seqs;
    }

    /** The latest document: what would be on disk once the writer caught up. */
    public byte[] last() {
        return documents.get(documents.size() - 1).clone();
    }
}
