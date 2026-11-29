package io.github.rameshkumark24.bazaarboss.logic.kernel;

/** What a command returns: its view, or why it changed nothing. Expected results only; bugs throw (LLD §4). */
public final class Outcome<V> {

    private final V view;
    private final Rejected reason;

    private Outcome(V view, Rejected reason) {
        this.view = view;
        this.reason = reason;
    }

    public static <V> Outcome<V> ok(V view) {
        Check.arg(view != null, "an outcome that went through needs its view");
        return new Outcome<>(view, null);
    }

    public static <V> Outcome<V> rejected(Rejected reason) {
        Check.arg(reason != null, "a rejection needs its reason");
        return new Outcome<>(null, reason);
    }

    public boolean isOk() {
        return reason == null;
    }

    public V view() {
        Check.state(isOk(), "a rejected outcome has no view: " + reason);
        return view;
    }

    public Rejected reason() {
        Check.state(!isOk(), "an outcome that went through has no reason");
        return reason;
    }

    @Override
    public String toString() {
        return isOk() ? "ok(" + view + ")" : "rejected(" + reason + ")";
    }
}
