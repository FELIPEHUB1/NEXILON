package com.nexilon.terminal;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {

    private final SharedPreferences preferences;

    public SettingsManager(Context context) {
        preferences = context.getSharedPreferences(
            "nexilon_settings",
            Context.MODE_PRIVATE
        );
    }

    public void setTheme(String theme) {
        preferences.edit().putString("theme", theme).apply();
    }

    public String getTheme() {
        return preferences.getString("theme", "dark");
    }
}
