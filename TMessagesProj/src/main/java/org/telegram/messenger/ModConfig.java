package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Persistent configuration store for RedTG mod toggles.
 */
public final class ModConfig {

    private static final String PREFS_NAME = "redtg_mod_config";
    private static final String KEY_GHOST_MODE = "ghost_mode";
    private static final String KEY_BYPASS_NO_FORWARDS = "bypass_no_forwards";
    private static final String KEY_SHOW_USER_ID_AND_DC = "show_user_id_and_dc";
    private static final String KEY_SHOW_ACCOUNT_DATE = "show_account_date";
    private static final String KEY_SHOW_MESSAGE_COUNTER = "show_message_counter";

    private static volatile SharedPreferences preferences;

    private ModConfig() {
    }

    private static SharedPreferences getPreferences() {
        if (preferences == null) {
            synchronized (ModConfig.class) {
                if (preferences == null && ApplicationLoader.applicationContext != null) {
                    preferences = ApplicationLoader.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                }
            }
        }
        return preferences;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        SharedPreferences prefs = getPreferences();
        return prefs != null ? prefs.getBoolean(key, defaultValue) : defaultValue;
    }

    public static void setBoolean(String key, boolean value) {
        SharedPreferences prefs = getPreferences();
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
    }

    public static boolean isGhostModeEnabled() {
        return getBoolean(KEY_GHOST_MODE, false);
    }

    public static void setGhostModeEnabled(boolean enabled) {
        setBoolean(KEY_GHOST_MODE, enabled);
    }

    public static boolean isBypassNoForwardsEnabled() {
        return getBoolean(KEY_BYPASS_NO_FORWARDS, true);
    }

    public static void setBypassNoForwardsEnabled(boolean enabled) {
        setBoolean(KEY_BYPASS_NO_FORWARDS, enabled);
    }

    public static boolean isShowUserIdAndDcEnabled() {
        return getBoolean(KEY_SHOW_USER_ID_AND_DC, true);
    }

    public static void setShowUserIdAndDcEnabled(boolean enabled) {
        setBoolean(KEY_SHOW_USER_ID_AND_DC, enabled);
    }

    public static boolean isShowAccountDateEnabled() {
        return getBoolean(KEY_SHOW_ACCOUNT_DATE, true);
    }

    public static void setShowAccountDateEnabled(boolean enabled) {
        setBoolean(KEY_SHOW_ACCOUNT_DATE, enabled);
    }

    public static boolean isShowMessageCounterEnabled() {
        return getBoolean(KEY_SHOW_MESSAGE_COUNTER, true);
    }

    public static void setShowMessageCounterEnabled(boolean enabled) {
        setBoolean(KEY_SHOW_MESSAGE_COUNTER, enabled);
    }
}
