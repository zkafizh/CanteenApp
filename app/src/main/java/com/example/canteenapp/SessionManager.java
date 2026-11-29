package com.example.canteenapp;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the login session in SharedPreferences so "Remember me" survives
 * process death and app restarts.
 */
public class SessionManager {

    private static final String PREFS_NAME = "canteen_session";
    private static final String KEY_REMEMBERED_EMAIL = "remembered_email";
    private static final String KEY_LAST_EMAIL = "last_email";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void login(String email, boolean remember) {
        SharedPreferences.Editor editor = prefs.edit().putString(KEY_LAST_EMAIL, email);
        if (remember) {
            editor.putString(KEY_REMEMBERED_EMAIL, email);
        } else {
            editor.remove(KEY_REMEMBERED_EMAIL);
        }
        editor.apply();
    }

    /** Email that should be restored automatically on launch, or null. */
    public String getRememberedEmail() {
        return prefs.getString(KEY_REMEMBERED_EMAIL, null);
    }

    /** Last successfully used email, used to pre-fill the login form. */
    public String getLastEmail() {
        return prefs.getString(KEY_LAST_EMAIL, null);
    }

    public void setLastEmail(String email) {
        prefs.edit().putString(KEY_LAST_EMAIL, email).apply();
    }

    public void logout() {
        prefs.edit().remove(KEY_REMEMBERED_EMAIL).apply();
    }
}
