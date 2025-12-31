package com.sallywang.jobcompare;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for Job class validation and basic functionality
 * 
 * Note: Full JobManager tests require Android context (instrumented tests)
 * These tests cover the Job model validation logic
 */
public class JobManagerTest {

    @Test
    public void testJobValidation_AllFieldsValid() {
        Job job = createValidJob();
        assertNull("Valid job should return null from validate()", job.validate());
    }

    @Test
    public void testJobValidation_MissingTitle() {
        Job job = createValidJob();
        job.setTitle(null);
        assertEquals("Please enter title", job.validate());
        
        job.setTitle("");
        assertEquals("Please enter title", job.validate());
    }

    @Test
    public void testJobValidation_MissingCompany() {
        Job job = createValidJob();
        job.setCompany(null);
        assertEquals("Please enter company", job.validate());
        
        job.setCompany("");
        assertEquals("Please enter company", job.validate());
    }

    @Test
    public void testJobValidation_MissingLocation() {
        Job job = createValidJob();
        job.setLocation(null);
        assertEquals("Please enter location", job.validate());
    }

    @Test
    public void testJobValidation_InvalidCost() {
        Job job = createValidJob();
        job.setCost(0);
        assertEquals("Cost of Living must be > 0", job.validate());
        
        job.setCost(-5);
        assertEquals("Cost of Living must be > 0", job.validate());
    }

    @Test
    public void testJobValidation_InvalidSalary() {
        Job job = createValidJob();
        job.setYearSalary(0);
        assertEquals("Yearly Salary must be > 0", job.validate());
        
        job.setYearSalary(-1000);
        assertEquals("Yearly Salary must be > 0", job.validate());
    }

    @Test
    public void testJobValidation_InvalidBonus() {
        Job job = createValidJob();
        job.setYearBonus(0);
        assertEquals("Yearly Bonus must be > 0", job.validate());
    }

    @Test
    public void testJobValidation_InvalidCompanyMatch() {
        Job job = createValidJob();
        job.setCompanyMatch(0);
        assertEquals("401k Company Match must be > 0", job.validate());
    }

    @Test
    public void testJobValidation_InvalidInternetStipend() {
        Job job = createValidJob();
        job.setInternetStipend(-1);
        assertTrue(job.validate().contains("Internet stipend"));
        
        job.setInternetStipend(400);
        assertTrue(job.validate().contains("Internet stipend"));
    }

    @Test
    public void testJobValidation_InvalidInsurance() {
        Job job = createValidJob();
        job.setInsurance(-1);
        assertTrue(job.validate().contains("Accident insurance"));
        
        job.setInsurance(60000);
        assertTrue(job.validate().contains("Accident insurance"));
    }

    @Test
    public void testJobValidation_InvalidTuition() {
        Job job = createValidJob();
        job.setTuition(-1);
        assertTrue(job.validate().contains("Tuition reimbursement"));
        
        job.setTuition(15000);
        assertTrue(job.validate().contains("Tuition reimbursement"));
    }

    @Test
    public void testJobGettersSetters() {
        Job job = new Job();
        
        job.setId(123L);
        assertEquals(123L, job.getId());
        
        job.setTitle("Software Engineer");
        assertEquals("Software Engineer", job.getTitle());
        
        job.setCompany("Google");
        assertEquals("Google", job.getCompany());
        
        Location location = new Location();
        location.setCity("Atlanta");
        location.setState("GA");
        job.setLocation(location);
        assertEquals("Atlanta", job.getLocation().getCity());
        assertEquals("GA", job.getLocation().getState());
        
        job.setCost(100.0f);
        assertEquals(100.0f, job.getCost(), 0.01);
        
        job.setYearSalary(120000.0f);
        assertEquals(120000.0f, job.getYearSalary(), 0.01);
        
        job.setYearBonus(15000.0f);
        assertEquals(15000.0f, job.getYearBonus(), 0.01);
        
        job.setCompanyMatch(6);
        assertEquals(6, job.getCompanyMatch());
        
        job.setInternetStipend(360.0f);
        assertEquals(360.0f, job.getInternetStipend(), 0.01);
        
        job.setInsurance(5000.0f);
        assertEquals(5000.0f, job.getInsurance(), 0.01);
        
        job.setTuition(12000.0f);
        assertEquals(12000.0f, job.getTuition(), 0.01);
    }

    @Test
    public void testComparisonSettings_DefaultWeights() {
        ComparisonSettings settings = new ComparisonSettings();
        
        assertEquals(1, settings.getYearlySalaryWeight());
        assertEquals(1, settings.getYearlyBonusWeight());
        assertEquals(1, settings.getCompanyMatchWeight());
        assertEquals(1, settings.getInternetStipendWeight());
        assertEquals(1, settings.getInsuranceWeight());
        assertEquals(1, settings.getTuitionWeight());
        assertEquals(6, settings.totalWeight());
    }

    @Test
    public void testComparisonSettings_CustomWeights() {
        ComparisonSettings settings = new ComparisonSettings();
        
        settings.setYearlySalaryWeight(2);
        settings.setYearlyBonusWeight(2);
        settings.setCompanyMatchWeight(2);
        settings.setInternetStipendWeight(1);
        settings.setInsuranceWeight(1);
        settings.setTuitionWeight(1);
        
        assertEquals(2, settings.getYearlySalaryWeight());
        assertEquals(9, settings.totalWeight());
    }

    @Test
    public void testJobRankUtility_AdjustedCOL() {
        float adjusted = JobRankUtility.adjustedCOL(100000, 100);
        assertEquals(1000.0f, adjusted, 0.01);
        
        // Test with 0 COL (should return original amount)
        adjusted = JobRankUtility.adjustedCOL(100000, 0);
        assertEquals(100000.0f, adjusted, 0.01);
    }

    @Test
    public void testJobRankUtility_CalculateJobScore() {
        Job job = createValidJob();
        ComparisonSettings settings = new ComparisonSettings();
        
        float score = JobRankUtility.calculateJobScore(job, settings);
        assertTrue("Score should be positive", score > 0);
    }

    @Test
    public void testJobRankUtility_ScoreComparison() {
        // Create two jobs with different salaries
        Job job1 = createValidJob();
        job1.setYearSalary(100000);
        
        Job job2 = createValidJob();
        job2.setYearSalary(150000);
        
        ComparisonSettings settings = new ComparisonSettings();
        
        float score1 = JobRankUtility.calculateJobScore(job1, settings);
        float score2 = JobRankUtility.calculateJobScore(job2, settings);
        
        assertTrue("Job with higher salary should have higher score", score2 > score1);
    }

    @Test
    public void testJobRankUtility_WeightedScoring() {
        Job job = createValidJob();
        
        // Default weights (all 1)
        ComparisonSettings defaultSettings = new ComparisonSettings();
        float defaultScore = JobRankUtility.calculateJobScore(job, defaultSettings);
        
        // Higher weight on salary
        ComparisonSettings weightedSettings = new ComparisonSettings();
        weightedSettings.setYearlySalaryWeight(10);
        float weightedScore = JobRankUtility.calculateJobScore(job, weightedSettings);
        
        // Scores should be different but both positive
        assertTrue("Both scores should be positive", defaultScore > 0 && weightedScore > 0);
        assertNotEquals("Scores should differ with different weights", defaultScore, weightedScore, 0.01);
    }

    @Test
    public void testLocation_GettersSetters() {
        Location location = new Location();
        
        location.setCity("Atlanta");
        assertEquals("Atlanta", location.getCity());
        
        location.setState("Georgia");
        assertEquals("Georgia", location.getState());
    }

    // Helper method to create a valid job for testing
    private Job createValidJob() {
        Job job = new Job();
        job.setTitle("Software Engineer");
        job.setCompany("Tech Company");
        
        Location location = new Location();
        location.setCity("Atlanta");
        location.setState("GA");
        job.setLocation(location);
        
        job.setCost(100.0f);
        job.setYearSalary(100000.0f);
        job.setYearBonus(10000.0f);
        job.setCompanyMatch(5);
        job.setInternetStipend(360.0f);
        job.setInsurance(5000.0f);
        job.setTuition(10000.0f);
        
        return job;
    }
}

