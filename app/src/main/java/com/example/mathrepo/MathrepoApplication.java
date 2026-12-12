package com.example.mathrepo;

import android.app.Application;

import com.example.mathrepo.ui.ThemePreference;

public final class MathrepoApplication extends Application {
    @Override public void onCreate() {
        super.onCreate();
        ThemePreference.restore(this);
    }
}
