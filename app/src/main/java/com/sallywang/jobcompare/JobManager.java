package com.sallywang.jobcompare;

import android.content.Context;

import androidx.annotation.VisibleForTesting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class JobManager {
    private JobDatabaseHelper dbHelper;
    private ComparisonSettings comparisonSettings;
    private Context context;

    // Singleton instance
    private static JobManager instance;

    /**
     * Get singleton instance of JobManager
     */
    public static synchronized JobManager getInstance(Context context) {
        if (instance == null) {
            instance = new JobManager(context);
        }
        return instance;
    }

    /**
     * Private constructor for singleton pattern
     */
    private JobManager(Context context) {
        this.context = context.getApplicationContext();
        this.dbHelper = JobDatabaseHelper.getInstance(this.context);
        this.comparisonSettings = loadSettings();
    }

    /**
     * For testing
     */

    public static void setInstanceForTesting(JobManager mockInstance) {
        instance = mockInstance;
    }

    public static void resetTestingInstance() {
        instance = null;
    }

    @VisibleForTesting
    protected JobManager() {
        // Just for mocking and testing
    }

    // ============== CURRENT JOB OPERATIONS ==============

    /**
     * Save or update the current job
     * @param job The job to save as current job
     * @return true if successful, false otherwise
     */
    public boolean saveCurrentJob(Job job) {
        String validationError = job.validate();
        if (validationError != null) {
            return false; // Validation failed
        }

        Job existingCurrentJob = getCurrentJob();
        if (existingCurrentJob == null) {
            // No current job exists, add new one
            long id = dbHelper.addJob(job, true);
            if (id != -1) {
                job.setId(id);
                return true;
            }
            return false;
        } else {
            // Update existing current job
            int rows = dbHelper.updateJob(existingCurrentJob.getId(), job, true);
            if (rows > 0) {
                job.setId(existingCurrentJob.getId());
                return true;
            }
            return false;
        }
    }

    /**
     * Get the current job
     * @return Current job or null if not set
     */
    public Job getCurrentJob() {
        return dbHelper.getCurrentJob();
    }

    /**
     * Check if current job exists
     * @return true if current job is set, false otherwise
     */
    public boolean hasCurrentJob() {
        return getCurrentJob() != null;
    }

    // ============== JOB OFFER OPERATIONS ==============

    /**
     * Add a new job offer
     * @param job The job offer to add
     * @return the job ID if successful, -1 otherwise
     */
    public long addJobOffer(Job job) {
        String validationError = job.validate();
        if (validationError != null) {
            return -1; // Validation failed
        }

        long id = dbHelper.addJob(job, false);
        if (id != -1) {
            job.setId(id);
        }
        return id;
    }

    /**
     * Get all job offers (excluding current job)
     * @return List of job offers
     */
    public List<Job> getAllJobOffers() {
        return dbHelper.getAllJobOffers();
    }

    /**
     * Get all jobs (including current job and all offers)
     * @return List of all jobs
     */
    public List<Job> getAllJobs() {
        return dbHelper.getAllJobs();
    }

    /**
     * Delete a specific job offer
     * @param jobId The ID of the job to delete
     */
    public void deleteJobOffer(long jobId) {
        dbHelper.deleteJob(jobId);
    }

    /**
     * Delete all job offers (keeps current job)
     */
    public void deleteAllJobOffers() {
        dbHelper.deleteAllJobOffers();
    }

    // ============== JOB RANKING AND COMPARISON ==============

    /**
     * Get all jobs ranked by their scores (highest to lowest)
     * Includes both current job and job offers
     * @return List of jobs sorted by score
     */
    public List<Job> getRankedJobs() {
        List<Job> allJobs = getAllJobs();
        
        if (allJobs.isEmpty()) {
            return allJobs;
        }

        // Calculate scores for all jobs and sort
        Collections.sort(allJobs, new Comparator<Job>() {
            @Override
            public int compare(Job job1, Job job2) {
                float score1 = JobRankUtility.calculateJobScore(job1, comparisonSettings);
                float score2 = JobRankUtility.calculateJobScore(job2, comparisonSettings);
                
                // Sort in descending order (highest score first)
                return Float.compare(score2, score1);
            }
        });

        return allJobs;
    }

    /**
     * Get ranked job offers only (excluding current job)
     * @return List of job offers sorted by score
     */
    public List<Job> getRankedJobOffers() {
        List<Job> jobOffers = getAllJobOffers();
        
        if (jobOffers.isEmpty()) {
            return jobOffers;
        }

        // Calculate scores for all jobs and sort
        Collections.sort(jobOffers, new Comparator<Job>() {
            @Override
            public int compare(Job job1, Job job2) {
                float score1 = JobRankUtility.calculateJobScore(job1, comparisonSettings);
                float score2 = JobRankUtility.calculateJobScore(job2, comparisonSettings);
                
                // Sort in descending order (highest score first)
                return Float.compare(score2, score1);
            }
        });

        return jobOffers;
    }

    /**
     * Get job score for a specific job
     * @param job The job to calculate score for
     * @return The calculated job score
     */
    public float getJobScore(Job job) {
        return JobRankUtility.calculateJobScore(job, comparisonSettings);
    }

    /**
     * Get a job by its ID
     * @param jobId The ID of the job to retrieve
     * @return The job with the specified ID, or null if not found
     */
    public Job getJobById(long jobId) {
        // First check if it's the current job
        Job currentJob = getCurrentJob();
        if (currentJob != null && currentJob.getId() == jobId) {
            return currentJob;
        }
        
        // Then check job offers
        List<Job> allJobs = getAllJobs();
        for (Job job : allJobs) {
            if (job.getId() == jobId) {
                return job;
            }
        }
        
        return null;
    }

    /**
     * Compare two jobs and return their scores
     * @param job1 First job to compare
     * @param job2 Second job to compare
     * @return Array with two scores [job1Score, job2Score]
     */
    public float[] compareJobs(Job job1, Job job2) {
        float score1 = JobRankUtility.calculateJobScore(job1, comparisonSettings);
        float score2 = JobRankUtility.calculateJobScore(job2, comparisonSettings);
        return new float[]{score1, score2};
    }

    // ============== SETTINGS OPERATIONS ==============

    /**
     * Save comparison settings
     * @param settings The settings to save
     * @return true if successful
     */
    public boolean saveSettings(ComparisonSettings settings) {
        boolean success = dbHelper.saveSettings(settings);
        if (success) {
            this.comparisonSettings = settings;
        }
        return success;
    }

    /**
     * Load comparison settings from database
     * @return ComparisonSettings object
     */
    public ComparisonSettings loadSettings() {
        return dbHelper.loadSettings();
    }

    /**
     * Get current comparison settings
     * @return Current ComparisonSettings object
     */
    public ComparisonSettings getSettings() {
        if (comparisonSettings == null) {
            comparisonSettings = loadSettings();
        }
        return comparisonSettings;
    }

    /**
     * Reset settings to default values
     */
    public void resetSettings() {
        dbHelper.resetSettings();
        this.comparisonSettings = loadSettings();
    }

    // ============== UTILITY METHODS ==============

    /**
     * Get count of job offers
     * @return Number of job offers (excluding current job)
     */
    public int getJobOfferCount() {
        return getAllJobOffers().size();
    }

    /**
     * Get total count of all jobs
     * @return Total number of jobs (including current job)
     */
    public int getTotalJobCount() {
        return getAllJobs().size();
    }

    /**
     * Clear all data (jobs and reset settings)
     */
    public void clearAllData() {
        dbHelper.deleteAllJobs();
        dbHelper.resetSettings();
        this.comparisonSettings = loadSettings();
    }
}
