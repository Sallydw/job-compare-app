package com.sallywang.jobcompare;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class JobRankUtilityTest {
    private Job exampleJob;
    private ComparisonSettings settings;
    private static final float EPS = 1e-3f; // 0.001 - chosen EPS value for test


    @Before
    public void setup() {

        //example of a valid data set
        exampleJob = new Job();
        exampleJob.setCost(100.0f);
        exampleJob.setYearSalary(100000.0f);
        exampleJob.setYearBonus(3000.0f);
        exampleJob.setCompanyMatch(3);
        exampleJob.setInternetStipend(200.0f);
        exampleJob.setInsurance(500.0f);
        exampleJob.setTuition(10000.0f);

        //default weights set to 1

        settings = new ComparisonSettings();
        settings.setYearlySalaryWeight(1);
        settings.setYearlyBonusWeight(1);
        settings.setCompanyMatchWeight(1);
        settings.setInternetStipendWeight(1);
        settings.setInsuranceWeight(1);
        settings.setTuitionWeight(1);

    }


    // all adjusted COL index tests (<= 0 , > 0 , null)

    @Test
    public  void adjustedCOL_negativeOrZeroIndex_returnsAmount() {
        float amount = 2305.78f; // random value
        assertEquals(amount, JobRankUtility.adjustedCOL(amount, 0f), EPS);
        assertEquals(amount, JobRankUtility.adjustedCOL(amount, -5f), EPS);
    }

    @Test
    public void adjustedCOL_positiveIndex_returnsAmount() {

        //adjustedCOL formula: adjusted = amount / (index / 100.0f);
        float amount = 1000f;

        //if index is 50, adjCOL = 1000 / 0.5
        float out50 = JobRankUtility.adjustedCOL(amount, 50f);
        assertEquals(2000f, out50, EPS);

        // if index is 500, adjCOL = 1000/ (500/100) = 1000/ 5
        float out500= JobRankUtility.adjustedCOL(amount, 500f);
        assertEquals(200f, out500, EPS);

    }

    @Test
    public void calculateJobScore_nullInputs_returnZero() {
        assertEquals(0f, JobRankUtility.calculateJobScore(null, settings), EPS);
        assertEquals(0f, JobRankUtility.calculateJobScore(exampleJob, null), EPS);

    }


     // Job Score calculation tests (0 weights, custom weights, null)
    //used helped function
    @Test
    public void calculateJobScore_zeroWeights_becomesEqualWeights() {
        settings.setYearlySalaryWeight(0);
        settings.setYearlyBonusWeight(0);
        settings.setCompanyMatchWeight(0);
        settings.setInternetStipendWeight(0);
        settings.setInsuranceWeight(0);
        settings.setTuitionWeight(0);

        float expected = computeExpectedScoreWithWeights(exampleJob, new int[]{1, 1, 1, 1, 1, 1});
        float actual = JobRankUtility.calculateJobScore(exampleJob, settings);
        assertEquals(expected, actual, EPS);
    }

    @Test
    public void calculateJobScore_customWeights_exampleGiven() {
        settings.setYearlySalaryWeight(2);
        settings.setYearlyBonusWeight(2);
        settings.setCompanyMatchWeight(2);
        settings.setInternetStipendWeight(1);
        settings.setInsuranceWeight(1);
        settings.setTuitionWeight(1);

        float expected = computeExpectedScoreWithWeights(exampleJob, new int[]{
                2, 2, 2, 1, 1, 1
        });

        float actual = JobRankUtility.calculateJobScore(exampleJob, settings);
        assertEquals(expected, actual, EPS);

    }

    @Test
    public void calculateJobScore_nullInput_returnsZero() {
        assertEquals(0f, JobRankUtility.calculateJobScore(null, settings), EPS);
        assertEquals(0f, JobRankUtility.calculateJobScore(exampleJob, null), EPS);
    }

    //helper method
    private float computeExpectedScoreWithWeights(Job job, int[] weights) {
        float colIndex = job.getCost();
        float AYS = (colIndex <= 0) ? job.getYearSalary() : job.getYearSalary() / (colIndex / 100.0f);
        float AYB = (colIndex <= 0) ? job.getYearBonus() : job.getYearBonus() / (colIndex / 100.0f);
        float match = (AYS * (float) job.getCompanyMatch()) / 100.0f;
        float IS = job.getInternetStipend();
        float AI = job.getInsurance();
        float TR = job.getTuition();

        int total = 0;
        for (int w: weights) total += w;

        if (total<= 0) {
            float each = 1f/6f;
            return each * AYS + each * AYB + each * match + each * IS + each * AI + each * TR;
        }

        return ((float)weights[0] / total) * AYS
                + ((float)weights[1] / total) * AYB
                + ((float)weights[2] / total) * match
                + ((float)weights[3] / total) * IS
                + ((float)weights[4] / total) * AI
                + ((float)weights[5] / total) * TR;
    }
}