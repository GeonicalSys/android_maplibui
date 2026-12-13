package com.nextgis.maplibui.service;

/** A denial at the service boundary is recoverable. Programming errors must still surface. */
public final class ForegroundFillPolicy {
    private ForegroundFillPolicy() { }

    public static String denial(RuntimeException error) {
        if (error instanceof SecurityException) return "permission";
        // Refer to the API 31 exception by its exact platform name on older Android releases.
        if ("android.app.ForegroundServiceStartNotAllowedException".equals(error.getClass().getName())) {
            String reason = error.getMessage();
            return reason != null && reason.contains("Time limit already exhausted")
                    && reason.contains("dataSync") ? "data_sync_quota" : "foreground_not_allowed";
        }
        return null;
    }
}
