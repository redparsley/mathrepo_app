package com.example.mathrepo.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemePreference {
    private static final String FILE = "appearance";
    private static final String MODE = "night_mode";

    private ThemePreference() {}

    public static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static SharedPreferences settings(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static void restore(Context context) {
        int saved = settings(context).getInt(MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(saved);
    }

    public static void toggle(Context context) {
        int mode = isDark(context) ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES;
        settings(context).edit().putInt(MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }
}
