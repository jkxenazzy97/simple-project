package com.example.bridge;

/** Production preflight: launch acceptance alone is not a verified game session. */
public final class RuntimeLaunchPolicy {
    private RuntimeLaunchPolicy() {}
    public static boolean canRequest(String version, String mode, boolean provider, boolean launcher) {
        return provider && launcher && "1.61.1".equals(version)
            && ("STORY".equals(mode) || "SANDBOX".equals(mode));
    }
    public static boolean verified(boolean connected, boolean mock, String version,
                                   String mode, String expectedVersion, String expectedMode) {
        return connected && !mock && "1.61.1".equals(expectedVersion)
            && expectedVersion.equals(version) && expectedMode != null && expectedMode.equals(mode)
            && ("STORY".equals(mode) || "SANDBOX".equals(mode));
    }
}
