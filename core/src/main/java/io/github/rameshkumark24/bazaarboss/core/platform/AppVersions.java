package io.github.rameshkumark24.bazaarboss.core.platform;

/** This build's version and the system it runs on, as the platform reports them (LLD §3.1): for Settings and reports. */
public final class AppVersions {

    /** The build's versionCode: what the save's {@code writtenBy} records (TRD §4.5). */
    public final int versionCode;
    /** The build's versionName, as Settings shows it (F16 AC4): "0.0.1". */
    public final String versionName;
    /** The system, for a report and a crash note (F19): "Android 16 (API 36)". Never the phone's model. */
    public final String system;

    public AppVersions(int versionCode, String versionName, String system) {
        this.versionCode = versionCode;
        this.versionName = versionName;
        this.system = system;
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
