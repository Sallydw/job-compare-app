package com.sallywang.jobcompare;

import static androidx.test.espresso.Espresso.onView;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

import static org.hamcrest.Matchers.not;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ComparisonUIUnitTest {
    private JobManager jobManager;

    @Rule
    public ActivityScenarioRule<ComparisonUIActivity> activityRule = new ActivityScenarioRule<>(ComparisonUIActivity.class);

    @Before
    public void setUp() {
        Intents.init();
        Context context = ApplicationProvider.getApplicationContext();
        jobManager = JobManager.getInstance(context);
    }

    @After
    public void tearDown() {
        Intents.release();
    }


    @Test
    public void verifyComparisonView() {
        // Verify correct elements and show job offers after entering
        Location loc = new Location("Atlanta", "GA");
        Location loc2 = new Location("Austin", "TX");
        Job job1 = new Job("Software Engineer", "Goom Inc", loc, 230f, 123000f, 2300f, 100f, 230f, 1233f);
        Job job2 = new Job("Dev Ops", "VehicleGrill", loc2, 320f, 890023f, 1455f, 180f, 300f, 2000f);
        jobManager.addJobOffer(job1);
        jobManager.addJobOffer(job2);
        activityRule.getScenario().recreate();

        onView(withId(R.id.rankedJobsRecyclerView)).check(matches(isDisplayed()));
        onView(withId(R.id.emptyRanked)).check(matches(not(isDisplayed())));
        onView(withId(R.id.compareOffers)).check(matches(isEnabled()));

    }

    @Test
    public void verifyCompareNavigation() {
        Location loc = new Location("Atlanta", "GA");
        Location loc2 = new Location("Austin", "TX");
        Job job1 = new Job("Software Engineer", "Goom Inc", loc, 230f, 123000f, 2300f, 100f, 230f, 1233f);
        Job job2 = new Job("Dev Ops", "VehicleGrill", loc2, 320f, 890023f, 1455f, 180f, 300f, 2000f);

        jobManager.addJobOffer(job1);
        jobManager.addJobOffer(job2);

        activityRule.getScenario().recreate();

        onView(withId(R.id.compareOffers)).perform(scrollTo(), click());

        intended(hasComponent(ComparisonTableActivity.class.getName()));
    }

    @Test
    public void verifyMainMenuNavigation() {
        // Verify back to menu sends user back to menu
        onView(withId(R.id.backToMenu)).perform(click());
        intended(hasComponent(MainActivity.class.getName()));
    }
}

