package com.example.moviesandseries.data.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class PreferencesRepository {

    private static final String PREFS_NAME = "movie_app_prefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_WIFI_ONLY = "wifi_only";
    private static final String KEY_THEME = "theme";

    private final SharedPreferences sharedPreferences;

    public PreferencesRepository(Context context) {
        sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }

    public void setUsername(String username) {
        sharedPreferences.edit().putString(KEY_USERNAME, username).apply();
    }

    public String getLanguage() {
        return sharedPreferences.getString(KEY_LANGUAGE, "es-ES");
    }

    public void setLanguage(String language) {
        sharedPreferences.edit().putString(KEY_LANGUAGE, language).apply();
    }

    public boolean isWifiOnly() {
        return sharedPreferences.getBoolean(KEY_WIFI_ONLY, false);
    }

    public void setWifiOnly(boolean wifiOnly) {
        sharedPreferences.edit().putBoolean(KEY_WIFI_ONLY, wifiOnly).apply();
    }

    public int getThemeMode() {
        return sharedPreferences.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_NO);
    }

    public void setThemeMode(int mode) {
        sharedPreferences.edit().putInt(KEY_THEME, mode).apply();
    }

    public void clearPreferences() {
        sharedPreferences.edit().clear().apply();
    }
}