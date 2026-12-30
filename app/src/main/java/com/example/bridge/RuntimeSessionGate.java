package com.example.bridge;

/** Independent lifecycle guard; ready is supplied by the real driver, never by a timer. */
public final class RuntimeSessionGate {
    private final String sessionId;
    private final String version;
    private final String mode;
    private boolean resumed;
    private boolean closed;

    public RuntimeSessionGate(String sessionId, String version, String mode) {
        if (!validSessionId(sessionId) || !RuntimeLaunchPolicy.canRequest(version, mode, true, true))
            throw new IllegalArgumentException("Invalid runtime session");
        this.sessionId = sessionId;
        this.version = version;
        this.mode = mode;
    }

    public synchronized void resume() {
        if (closed) throw new IllegalStateException("Session closed");
        resumed = true;
    }
    public synchronized void pause() { resumed = false; }
    public synchronized void close() { resumed = false; closed = true; }

    public synchronized boolean permits(String actualId, String actualVersion, String actualMode,
                                        boolean driverReady, boolean mock) {
        return resumed && !closed && matches(sessionId, actualId)
            && RuntimeLaunchPolicy.verified(driverReady, mock, actualVersion, actualMode, version, mode);
    }

    public static boolean validSessionId(String id) {
        if (id == null || id.length() != 36) return false;
        try { return java.util.UUID.fromString(id).toString().equals(id); }
        catch (IllegalArgumentException e) { return false; }
    }
    public static boolean matches(String expected, String actual) {
        return validSessionId(expected) && expected.equals(actual);
    }
}
