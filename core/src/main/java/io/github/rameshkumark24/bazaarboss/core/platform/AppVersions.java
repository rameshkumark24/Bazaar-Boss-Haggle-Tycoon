package io.github.rameshkumark24.bazaarboss.core.platform;

/** This build's version, as the platform reports it (LLD §3.1). It grows with the hand-offs (HO-1's email). */
public final class AppVersions {

    /** The build's versionCode: what the save's {@code writtenBy} records (TRD §4.5). */
    public final int versionCode;

    public AppVersions(int versionCode) {
        this.versionCode = versionCode;
    }

    @Override
    public String toString() {
        return "versionCode " + versionCode;
    }
}
