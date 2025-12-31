package com.sallywang.jobcompare;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

public class MainActivityUnitTest {
    @Rule
    public ActivityScenarioRule<MainActivity> activityRule = new ActivityScenarioRule<>(MainActivity.class);

    @Before
    public void setUp() {
        Intents.init();

    }

    @After
    public void reset() {
        Intents.release();
    }

    @Test
    public void verifyMenu() {
        onView(ViewMatchers.withId(R.id.enterCurrentJob)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.listJobOffers)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.adjustWeights)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.compareOffers)).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void testJobUINavigation() {
        onView(withId(R.id.enterCurrentJob)).perform(click());
        intended(hasComponent(JobsUIActivity.class.getName()));
    }

    @Test
    public void testJobOfferListNavigation() {
        onView(withId(R.id.listJobOffers)).perform(click());
        intended(hasComponent(enterJobOfferActivity.class.getName()));
    }

    @Test
    public void testSettingsNavigation() {
        onView(withId(R.id.adjustWeights)).perform(click());
        intended(hasComponent(SettingsActivity.class.getName()));
    }

    @Test
    public void testCompareNavigation() {
        onView(withId(R.id.compareOffers)).perform(click());
        intended(hasComponent(ComparisonUIActivity.class.getName()));
    }

}
