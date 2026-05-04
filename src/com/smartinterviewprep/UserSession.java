package com.smartinterviewprep;

/**
 * In-memory session for the signed-in user. Cleared on logout; set after successful login.
 * Window titles use {@link #windowTitle(String, String)} for a consistent app prefix.
 */
public final class UserSession {

    private static final String APP_NAME = "Smart Interview Preparation System";

    /** Shown in UI when no explicit user is available (e.g. opened without login). */
    public static final String GUEST_DISPLAY_NAME = "Guest";

    private static String currentUsername;

    private UserSession() {
    }

    public static synchronized void setCurrentUsername(String username) {
        if (username == null) {
            currentUsername = null;
            return;
        }
        String trimmed = username.trim();
        currentUsername = trimmed.isEmpty() ? null : trimmed;
    }

    public static synchronized String getCurrentUsername() {
        return currentUsername;
    }

    public static synchronized void clear() {
        currentUsername = null;
    }

    public static synchronized boolean isLoggedIn() {
        return currentUsername != null;
    }

    /**
     * Resolves the username to show or pass into screens: explicit non-blank value,
     * else active session, else {@link #GUEST_DISPLAY_NAME}.
     */
    public static String effectiveUsername(String preferredUsername) {
        if (preferredUsername != null && !preferredUsername.trim().isEmpty()) {
            return preferredUsername.trim();
        }
        String sessionUser = getCurrentUsername();
        return sessionUser != null ? sessionUser : GUEST_DISPLAY_NAME;
    }

    /**
     * Window title. Uses {@code preferredUsername} when non-blank; otherwise the session user.
     */
    public static String windowTitle(String pageLabel, String preferredUsername) {
        String u = preferredUsername;
        if (u == null || u.trim().isEmpty()) {
            synchronized (UserSession.class) {
                u = currentUsername;
            }
        } else {
            u = u.trim();
        }
        if (u != null && !u.isEmpty()) {
            return APP_NAME + " - " + pageLabel + " — " + u;
        }
        return APP_NAME + " - " + pageLabel;
    }
}
