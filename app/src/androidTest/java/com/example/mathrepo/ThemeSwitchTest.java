package com.example.mathrepo;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.os.SystemClock;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.mathrepo.ui.ThemePreference;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class ThemeSwitchTest {
    @Test
    public void toggleChangesBothWaysAndRestoresTheSavedChoice() {
        var instrumentation = InstrumentationRegistry.getInstrumentation();
        Context context = instrumentation.getTargetContext();
        int originalMode = AppCompatDelegate.getDefaultNightMode();
        var preferences = context.getSharedPreferences("appearance", Context.MODE_PRIVATE);
        boolean hadSaved = preferences.contains("night_mode");
        int saved = preferences.getInt("night_mode", originalMode);
        try {
            instrumentation.runOnMainSync(() ->
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO));
            try (ActivityScenario<MainActivity> menu = ActivityScenario.launch(MainActivity.class)) {
                assertTheme(menu, false);
                onView(withId(R.id.themeToggle)).perform(click());
                assertTheme(menu, true);
            }
            instrumentation.runOnMainSync(() -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                ThemePreference.restore(context);
            });
            try (ActivityScenario<MainActivity> menu = ActivityScenario.launch(MainActivity.class)) {
                assertTheme(menu, true);
                onView(withId(R.id.themeToggle)).perform(click());
                assertTheme(menu, false);
            }
        } finally {
            var editor = preferences.edit();
            if (hadSaved) editor.putInt("night_mode", saved);
            else editor.remove("night_mode");
            editor.commit();
            instrumentation.runOnMainSync(() -> AppCompatDelegate.setDefaultNightMode(originalMode));
        }
    }

    private static void assertTheme(ActivityScenario<MainActivity> menu, boolean dark) {
        long deadline = SystemClock.uptimeMillis() + 8000;
        AssertionError last = null;
        do {
            try {
                onView(withId(R.id.themeToggle)).check(matches(withContentDescription(
                        dark ? R.string.enable_light_theme : R.string.enable_dark_theme)));
                menu.onActivity(activity -> assertEquals(dark, ThemePreference.isDark(activity)));
                return;
            } catch (AssertionError pendingRecreation) {
                last = pendingRecreation;
                SystemClock.sleep(120);
            }
        } while (SystemClock.uptimeMillis() < deadline);
        throw new AssertionError("Activity did not reach the requested theme", last);
    }
}
