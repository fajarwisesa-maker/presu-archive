package com.example.nextbatch.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Small SharedPreferences helper (same idea as the Week 4 Preferences class).
 * Stores simple values only: the remembered email and the logged-in user's name.
 */
public class Prefs {
    private static final String FILE = "presu_archive_prefs";
    private static final String KEY_REMEMBER = "remember_email";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAME = "user_name";

    private static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static void setRememberedEmail(Context context, boolean remember, String email) {
        get(context).edit()
                .putBoolean(KEY_REMEMBER, remember)
                .putString(KEY_EMAIL, remember ? email : "")
                .apply();
    }

    public static boolean isRememberEmail(Context context) {
        return get(context).getBoolean(KEY_REMEMBER, false);
    }

    public static String getRememberedEmail(Context context) {
        return get(context).getString(KEY_EMAIL, "");
    }

    public static void setUserName(Context context, String name) {
        get(context).edit().putString(KEY_NAME, name).apply();
    }

    public static String getUserName(Context context) {
        return get(context).getString(KEY_NAME, "");
    }

    /** Called on logout. The remembered email is kept on purpose. */
    public static void clearUser(Context context) {
        get(context).edit().remove(KEY_NAME).apply();
    }
}
