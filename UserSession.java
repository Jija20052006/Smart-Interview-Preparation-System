/**
 * Holds the current logged-in username for the desktop session.
 * Cleared on logout; set after successful authentication.
 */
public final class UserSession {

    private static final String APP_NAME = "Smart Interview Preparation System";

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
     * Window title for a screen. Uses {@code preferredUsername} when non-blank, otherwise the session user.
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
