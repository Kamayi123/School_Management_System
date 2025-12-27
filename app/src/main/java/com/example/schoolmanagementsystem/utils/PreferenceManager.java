package com.example.schoolmanagementsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.schoolmanagementsystem.models.User;
import com.google.gson.Gson;

/**
 * SharedPreferences helper for storing user session data
 */
public class PreferenceManager {

    private static final String PREF_NAME = "SchoolManagementPrefs";
    private static final String KEY_USER = "current_user";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_THEME = "app_theme";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";

    private static PreferenceManager instance;
    private final SharedPreferences preferences;
    private final Gson gson;

    private PreferenceManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public static synchronized PreferenceManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferenceManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUser(User user) {
        String userJson = gson.toJson(user);
        preferences.edit().putString(KEY_USER, userJson).apply();
        setLoggedIn(true);
    }

    public User getUser() {
        String userJson = preferences.getString(KEY_USER, null);
        if (userJson != null) {
            return gson.fromJson(userJson, User.class);
        }
        return null;
    }

    public void clearUser() {
        preferences.edit().remove(KEY_USER).apply();
        setLoggedIn(false);
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    private void setLoggedIn(boolean loggedIn) {
        preferences.edit().putBoolean(KEY_IS_LOGGED_IN, loggedIn).apply();
    }

    public void setDarkTheme(boolean isDark) {
        preferences.edit().putBoolean(KEY_THEME, isDark).apply();
    }

    public boolean isDarkTheme() {
        return preferences.getBoolean(KEY_THEME, false);
    }

    public void setNotificationsEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply();
    }

    public boolean areNotificationsEnabled() {
        return preferences.getBoolean(KEY_NOTIFICATIONS, true);
    }

    public void clearAll() {
        preferences.edit().clear().apply();
    }
}

