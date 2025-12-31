package com.sallywang.jobcompare;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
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
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.containsString;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ComparisonTableUnitTest {
    private JobManager jobManager;
    private Job job1;
    private Job job2;
    private Job currentJob;


    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        Intents.init();
        jobManager = JobManager.getInstance(context);
        Location loc = new Location("Atlanta", "GA");
        Location loc2 = new Location("Austin", "TX");
        Location loc3 = new Location("Cupertino", "CA");
        job1 = new Job("Software Engineer", "Goom Inc", loc, 230f, 123000f, 2300f, 100f, 230f, 1233f);
        job2 = new Job("Dev Ops", "VehicleGrill", loc2, 320f, 890023f, 1455f, 180f, 300f, 2000f);
        currentJob = new Job("Hardware Engineer", "Orange", loc3, 444f, 143000f, 1034f, 60f, 150f, 2000f);
        jobManager.addJobOffer(job1);
        jobManager.addJobOffer(job2);
        jobManager.saveCurrentJob(currentJob);
    }

    @After
    public void tearDown() {
        Intents.release();
    }

    @Test
    public void verifyJobData() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ComparisonTableActivity.class)
                .putExtra("jobA_id", job1.getId())
                .putExtra("jobB_id", job2.getId());
        ActivityScenario.launch(intent);

        onView(withText("Software Engineer")).check(matches(isDisplayed()));
        onView(withText("Goom Inc")).check(matches(isDisplayed()));

        onView(withText("Dev Ops")).check(matches(isDisplayed()));
        onView(withText("VehicleGrill")).check(matches(isDisplayed()));

    }

    @Test
    public void verifyWinner() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ComparisonTableActivity.class)
                .putExtra("jobA_id", job1.getId())
                .putExtra("jobB_id", job2.getId());
        ActivityScenario.launch(intent);

        onView(withText(containsString("WINNER: Dev Ops at VehicleGrill"))).check(matches(isDisplayed()));

    }

    @Test
    public void navigateToComparisonUI() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ComparisonTableActivity.class)
                .putExtra("jobA_id", job1.getId())
                .putExtra("jobB_id", job2.getId());
        ActivityScenario.launch(intent);

        onView(withId(R.id.anotherComparison)).perform(click());
        intended(hasComponent(ComparisonUIActivity.class.getName()));
    }

    @Test
    public void navigateToMainMenu() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ComparisonTableActivity.class)
                .putExtra("jobA_id", job1.getId())
                .putExtra("jobB_id", job2.getId());
        ActivityScenario.launch(intent);

        onView(withId(R.id.backToMenuFromTable)).perform(click());
        intended(hasComponent(MainActivity.class.getName()));
    }

}
