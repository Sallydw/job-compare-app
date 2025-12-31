package com.sallywang.jobcompare;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.action.ViewActions.scrollTo;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.assertion.ViewAssertions;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mockito;

public class JobsUIUnitTest {
    private JobManager mockJobManager;
    @Rule
    public ActivityScenarioRule<JobsUIActivity> activityRule = new ActivityScenarioRule<>(JobsUIActivity.class);
    @Before
    public void setUp() {
        Intents.init();
        mockJobManager = Mockito.mock(JobManager.class);

        activityRule.getScenario().onActivity(activity -> {
            JobManager.setInstanceForTesting(mockJobManager);
        });

    }
    @After
    public void reset() {
        Intents.release();
        JobManager.resetTestingInstance();
    }

    @Test
    public void verifyCancelJob() {
        onView(withId(R.id.cancelCurrentJob)).perform(scrollTo(), click());
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void verifyJobUI() {
        // Verify all UI elements present
        onView(ViewMatchers.withId(R.id.saveCurrentJob)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.cancelCurrentJob)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentTitle)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentCompany)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentCity)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentState)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentCostOfLiving)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentYearlySalary)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentYearlyBonus)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.current401)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentInternetStipend)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentAccidentInsurance)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
        onView(ViewMatchers.withId(R.id.currentTuitionReimbursement)).perform(scrollTo()).check(ViewAssertions.matches(ViewMatchers.isDisplayed()));
    }

    @Test
    public void verifyInvalidInput() {
        onView(withId(R.id.currentTitle)).perform(replaceText("Dev Ops Engineer"), closeSoftKeyboard());
        onView(withId(R.id.currentCompany)).perform(replaceText("Unlocked Martin"), closeSoftKeyboard());
        onView(withId(R.id.currentYearlySalary)).perform(scrollTo(), replaceText(""), closeSoftKeyboard());
        onView(withId(R.id.saveCurrentJob)).perform(scrollTo(), click());
        // Check if still on same screen
        onView(withId(R.id.saveCurrentJob)).check(matches(isDisplayed()));
    }

    @Test
    public void verifyEnterJob() {
        // Tests if saving correctly navigates to menu
        onView(withId(R.id.currentTitle)).perform(scrollTo(), replaceText("Dev Ops Engineer"), closeSoftKeyboard());
        onView(withId(R.id.currentCompany)).perform(scrollTo(), replaceText("Goolegl"), closeSoftKeyboard());
        onView(withId(R.id.currentCity)).perform(scrollTo(), replaceText("Flint"), closeSoftKeyboard());
        onView(withId(R.id.currentState)).perform(scrollTo(), replaceText("MI"), closeSoftKeyboard());
        onView(withId(R.id.currentCostOfLiving)).perform(scrollTo(), replaceText("200"), closeSoftKeyboard());
        onView(withId(R.id.currentYearlySalary)).perform(scrollTo(), replaceText("120000"), closeSoftKeyboard());
        onView(withId(R.id.currentYearlyBonus)).perform(scrollTo(), replaceText("15000"), closeSoftKeyboard());
        onView(withId(R.id.current401)).perform(scrollTo(), replaceText("4"), closeSoftKeyboard());
        onView(withId(R.id.currentInternetStipend)).perform(scrollTo(), replaceText("100"), closeSoftKeyboard());
        onView(withId(R.id.currentAccidentInsurance)).perform(scrollTo(), replaceText("1000"), closeSoftKeyboard());
        onView(withId(R.id.currentTuitionReimbursement)).perform(scrollTo(), replaceText("4000"), closeSoftKeyboard());

        onView(withId(R.id.saveCurrentJob)).perform(scrollTo(), click());

        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void verifyNumericFormatting() {
        onView(withId(R.id.currentYearlySalary)).perform(scrollTo(), replaceText("incorrectFormat"), closeSoftKeyboard());
        onView(withId(R.id.saveCurrentJob)).perform(scrollTo(), click());
        // Stuck on same screen and can't progress
        onView(withId(R.id.saveCurrentJob)).check(matches(isDisplayed()));
    }

}
