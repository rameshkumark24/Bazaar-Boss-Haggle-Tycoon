package io.github.rameshkumark24.bazaarboss.core.platform;

/** This build's version, as the platform reports it (LLD §3.1). It grows with the hand-offs (HO-1's email). */
public final class AppVersions {

    /** The build's versionCode: what the save's {@code writtenBy} records (TRD §4.5). */
    public final int versionCode;
    /** The build's versionName, as Settings shows it (F16 AC4): "0.0.1". */
    public final String versionName;

    public AppVersions(int versionCode, String versionName) {
        this.versionCode = versionCode;
        this.versionName = versionName;
    }

    /** As Settings shows it: "0.0.1 (1)", the name and then the code. */
    public String shown() {
        return versionName + " (" + versionCode + ")";
    }

    @Override
    public String toString() {
        return "version " + shown();
    }
}
