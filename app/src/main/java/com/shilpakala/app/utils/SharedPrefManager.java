package com.shilpakala.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static final String PREF_NAME = "ShilpaKalaPrefs";
    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SharedPrefManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void setArtisanName(String name) {
        editor.putString("artisan_name", name).apply();
    }

    public String getArtisanName() {
        return prefs.getString("artisan_name", "");
    }

    public void setString(String key, String value) {
        editor.putString(key, value).apply();
    }

    public String getString(String key, String defaultVal) {
        return prefs.getString(key, defaultVal);
    }

    public void setInt(String key, int value) {
        editor.putInt(key, value).apply();
    }

    public int getInt(String key, int defaultVal) {
        return prefs.getInt(key, defaultVal);
    }
}
