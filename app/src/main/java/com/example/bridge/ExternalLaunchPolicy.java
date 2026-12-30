package com.example.bridge;

/** Public-activity metadata checks. External launch alone is never native readiness. */
public final class ExternalLaunchPolicy {
    public static final String PACKAGE = "com.thegwchr.fuzzy";
    public static final String BASELINE = "1.61.1";
    private ExternalLaunchPolicy() {}
    private static boolean nonBlank(String value) { return value != null && !value.trim().isEmpty(); }
    public static boolean supportedVersion(String version) { return BASELINE.equals(version); }
    public static boolean eligibleActivity(String ownPackage, String actualPackage, String className,
            boolean exported, boolean enabled, boolean applicationEnabled, boolean requiresPermission) {
        return nonBlank(ownPackage) && nonBlank(actualPackage) && !ownPackage.equals(actualPackage)
            && nonBlank(className) && exported && enabled && applicationEnabled && !requiresPermission;
    }
    public static boolean matchesSelection(String selectedPackage, String selectedClass,
            String actualPackage, String actualClass) {
        return nonBlank(selectedPackage) && nonBlank(selectedClass)
            && selectedPackage.equals(actualPackage) && selectedClass.equals(actualClass);
    }
    public static boolean preferred(String packageName, String version) {
        return PACKAGE.equals(packageName) && supportedVersion(version);
    }
}
