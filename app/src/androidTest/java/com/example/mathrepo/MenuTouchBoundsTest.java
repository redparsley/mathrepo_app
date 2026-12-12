package com.example.mathrepo;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.action.GeneralClickAction;
import androidx.test.espresso.action.Press;
import androidx.test.espresso.action.Tap;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(AndroidJUnit4.class)
public final class MenuTouchBoundsTest {
    @Test
    public void cardHeightsFollowTheDesignAndTheBottomEdgeStillOpensTheTopic() {
        try (ActivityScenario<MainActivity> menu = ActivityScenario.launch(MainActivity.class)) {
            AtomicBoolean ready = new AtomicBoolean();
            long deadline = SystemClock.uptimeMillis() + 7000;
            do {
                menu.onActivity(activity -> {
                    View card = activity.findViewById(R.id.quadratics);
                    ready.set(card.isClickable() && card.isEnabled() && card.getHeight() > 0);
                });
                if (!ready.get()) SystemClock.sleep(120);
            } while (!ready.get() && SystemClock.uptimeMillis() < deadline);
            assertTrue("Topic did not become clickable", ready.get());

            menu.onActivity(activity -> {
                View viewport = ((ViewGroup) activity.findViewById(android.R.id.content)).getChildAt(0);
                float factor = viewport.getHeight() / 778f;
                float density = activity.getResources().getDisplayMetrics().density;
                int small = Math.max(Math.round(48 * density), Math.round(70 * factor));
                int geometry = Math.max(Math.round(48 * density), Math.round(214 * factor));
                int gap = Math.round(30 * factor);
                assertEquals(small, activity.findViewById(R.id.logarithms).getHeight());
                assertEquals(small, activity.findViewById(R.id.trigonometry).getHeight());
                assertEquals(geometry, activity.findViewById(R.id.geometryCard).getHeight());
                assertEquals(geometry + gap + small, activity.findViewById(R.id.quadratics).getHeight());
            });

            onView(withId(R.id.quadratics)).perform(scrollTo(), new GeneralClickAction(
                    Tap.SINGLE, view -> {
                        int[] location = new int[2];
                        view.getLocationOnScreen(location);
                        return new float[] {location[0] + view.getWidth() / 2f,
                                location[1] + view.getHeight() - 6f};
                    }, Press.FINGER, InputDevice.SOURCE_TOUCHSCREEN, MotionEvent.BUTTON_PRIMARY));
            onView(withId(R.id.questionNumber)).check(matches(isDisplayed()));
        }
    }
}
