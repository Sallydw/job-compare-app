package com.sallywang.jobcompare;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mockito;

public class SettingsUIUnitTest {
    private ComparisonSettings mockSettings;

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule = new ActivityScenarioRule<>(MainActivity.class);

    @Before
    public void setUp() {
        Intents.init();
        mockSettings = Mockito.mock(ComparisonSettings.class);
        ActivityScenario.launch(SettingsActivity.class);

    }
    @After
    public void reset() {
        Intents.release();
    }

    @Test
    public void verifyUpdateSettings() {
        onView(ViewMatchers.withId(R.id.salaryWeight)).perform(ViewActions.clearText(), ViewActions.typeText("5"));
        onView(ViewMatchers.withId(R.id.totalWeight)).check(ViewAssertions.matches(ViewMatchers.withText("10")));
    }

    @Test
    public void verifyOptions() {
        onView(ViewMatchers.withId(R.id.salaryWeight)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.bonusWeight)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.match401Weight)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.internetWeight)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.insuranceWeight)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.tuitionWeight)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.totalWeight)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.cancelSettings)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.saveSettings)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void verifyCancel() {
        // Test navigation back to main menu
        onView(ViewMatchers.withId(R.id.cancelSettings)).perform(scrollTo(), click());
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void verifyInvalidWeights() {
        onView(ViewMatchers.withId(R.id.salaryWeight)).perform(ViewActions.clearText(), ViewActions.typeText("10"));
        // Verify still on same screen
        onView(ViewMatchers.withId(R.id.saveSettings)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));

    }
}
