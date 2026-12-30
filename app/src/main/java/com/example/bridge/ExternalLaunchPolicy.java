package com.example.bridge;

/** External launch metadata checks, not proof of native readiness or app authenticity. */
public final class ExternalLaunchPolicy {
    public static final String PACKAGE = "com.thegwchr.fuzzy";
    public static final String BASELINE = "1.61.1";
    private ExternalLaunchPolicy() {}

    public static boolean supportedVersion(String version) { return BASELINE.equals(version); }

    public static boolean eligibleActivity(String ownPackage, String actualPackage, String className,
            boolean exported, boolean enabled, boolean applicationEnabled, boolean requiresPermission) {
        return ownPackage != null && !PACKAGE.equals(ownPackage) && PACKAGE.equals(actualPackage)
            && className != null && !className.trim().isEmpty()
            && exported && enabled && applicationEnabled && !requiresPermission;
    }

    public static boolean unambiguous(int eligibleCount) { return eligibleCount == 1; }
}
