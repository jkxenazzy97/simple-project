package com.example.bridge;

/** Fail closed: no overlay on a launcher preview, online session or invalid host bounds. */
public final class RuntimeOverlayPolicy {
    private RuntimeOverlayPolicy() {}
    public static boolean sessionAllowed(boolean enabled, boolean connected, boolean mock,
            String expected, String requested, String actual, String expectedVersion, String version,
            String expectedMode, String mode) {
        return enabled && RuntimeSessionGate.matches(expected, requested)
            && RuntimeSessionGate.matches(expected, actual)
            && RuntimeLaunchPolicy.verified(connected, mock, version, mode, expectedVersion, expectedMode);
    }
    public static boolean validActionKey(String key) {
        return key != null && key.matches("[A-Za-z0-9_]{1,96}");
    }
    public static boolean validRegion(boolean resumed, boolean attached, int hostW, int hostH,
            int left, int top, int right, int bottom, int minSize) {
        return resumed && attached && hostW > 0 && hostH > 0 && minSize > 0
            && left >= 0 && top >= 0 && right <= hostW && bottom <= hostH
            && right > left && bottom > top
            && right - left >= minSize && bottom - top >= minSize;
    }
}
