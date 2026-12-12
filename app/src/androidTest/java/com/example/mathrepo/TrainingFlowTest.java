package com.example.mathrepo;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.INVISIBLE;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.VISIBLE;
import static androidx.test.espresso.matcher.ViewMatchers.isClickable;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.os.SystemClock;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.URLSpan;
import android.view.View;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(AndroidJUnit4.class)
public final class TrainingFlowTest {
    @Test
    public void everyAvailableTopicFinishesAndLockedCardsStayDisabled() {
        try (ActivityScenario<MainActivity> menu = ActivityScenario.launch(MainActivity.class)) {
            awaitTopics(menu);
            onView(withId(R.id.geometry)).check(matches(not(isEnabled())));
            onView(withId(R.id.comingSoon)).check(matches(not(isEnabled())));
            int[] topics = {R.id.logarithms, R.id.powers, R.id.trigonometry, R.id.quadratics};
            for (int tile : topics) {
                onView(withId(tile)).perform(scrollTo(), click());
                for (int number = 1; number <= 8; number++) {
                    awaitQuestion(number);
                    onView(withId(R.id.next)).check(matches(withEffectiveVisibility(GONE)));
                    onView(withId(R.id.answer1)).check(matches(isClickable()));
                    onView(allOf(withId(R.id.mark), isDescendantOfA(withId(R.id.answer1))))
                            .check(matches(withEffectiveVisibility(INVISIBLE)));
                    onView(withId(R.id.answer1)).perform(scrollTo(), click());
                    onView(withId(R.id.answer2)).check(matches(not(isClickable())));
                    if (tile == R.id.logarithms && number == 1) {
                        onView(allOf(withId(R.id.mark), isDescendantOfA(withId(R.id.answer1))))
                                .check(matches(withEffectiveVisibility(VISIBLE)));
                        onView(allOf(withId(R.id.mark), isDescendantOfA(withId(R.id.answer3))))
                                .check(matches(withEffectiveVisibility(VISIBLE)));
                    }
                    onView(withId(R.id.next))
                            .check(matches(withText(number == 8 ? R.string.return_to_topics
                                    : R.string.next_question)))
                            .perform(scrollTo(), click());
                }
                onView(withId(R.id.logarithms)).check(matches(isDisplayed()));
            }
        }
    }

    @Test
    public void aboutDisplaysCreditsAndGoesBackToMenu() {
        try (ActivityScenario<MainActivity> menu = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.about)).perform(scrollTo(), click());
            onView(withId(R.id.authorPhoto)).check(matches(isDisplayed()));
            onView(withId(R.id.linkTextView)).check((view, error) -> {
                if (error != null) throw error;
                TextView link = (TextView) view;
                assertSame(LinkMovementMethod.getInstance(), link.getMovementMethod());
                assertEquals("@redparsley", link.getText().toString());
                assertTrue(link.getText() instanceof Spanned);
                Spanned text = (Spanned) link.getText();
                URLSpan[] links = text.getSpans(0, text.length(), URLSpan.class);
                assertEquals(1, links.length);
                assertEquals("https://t.me/redparsley", links[0].getURL());
                assertEquals(0, text.getSpanStart(links[0]));
                assertEquals(text.length(), text.getSpanEnd(links[0]));
            });
            onView(withId(R.id.about_project_value)).check(matches(withText(R.string.about_project_value)));
            onView(withId(R.id.about_course_value)).check(matches(withText(R.string.about_course_value)));
            menu.onActivity(activity -> {
                try {
                    String installedVersion = activity.getPackageManager()
                            .getPackageInfo(activity.getPackageName(), 0).versionName;
                    assertEquals(BuildConfig.VERSION_NAME, installedVersion);
                } catch (android.content.pm.PackageManager.NameNotFoundException error) {
                    throw new AssertionError(error);
                }
            });
            onView(withId(R.id.about_version)).check(matches(withText(
                    InstrumentationRegistry.getInstrumentation().getTargetContext()
                            .getString(R.string.about_version_format, BuildConfig.VERSION_NAME))));
            onView(withId(R.id.about_supervisor_value)).check(matches(withText(R.string.about_supervisor_value)));
            onView(withId(R.id.back)).perform(scrollTo(), click());
            onView(withId(R.id.logarithms)).check(matches(isDisplayed()));
        }
    }

    private static void awaitQuestion(int number) {
        String label = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getString(R.string.question_number, number);
        long deadline = SystemClock.uptimeMillis() + 7000;
        AssertionError last = null;
        while (SystemClock.uptimeMillis() < deadline) {
            try {
                onView(withId(R.id.questionNumber)).check(matches(withText(label)));
                onView(withId(R.id.questionContent)).check(matches(withEffectiveVisibility(VISIBLE)));
                return;
            } catch (AssertionError pending) {
                last = pending;
                SystemClock.sleep(120);
            }
        }
        throw new AssertionError("Exercise did not load: " + number, last);
    }

    private static void awaitTopics(ActivityScenario<MainActivity> menu) {
        AtomicBoolean ready = new AtomicBoolean();
        long deadline = SystemClock.uptimeMillis() + 7000;
        do {
            menu.onActivity(activity -> {
                View tile = activity.findViewById(R.id.logarithms);
                ready.set(tile.isEnabled() && tile.isClickable());
            });
            if (!ready.get()) SystemClock.sleep(100);
        } while (!ready.get() && SystemClock.uptimeMillis() < deadline);
        assertTrue("Topic menu did not load", ready.get());
    }
}
