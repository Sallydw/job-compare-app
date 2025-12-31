package com.sallywang.jobcompare;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class JobDatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "jobCompareDB";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_JOBS = "jobs";
    private static final String TABLE_SETTINGS = "comparison_settings";

    // Jobs Table Columns
    private static final String KEY_JOB_ID = "id";
    private static final String KEY_JOB_TITLE = "title";
    private static final String KEY_JOB_COMPANY = "company";
    private static final String KEY_JOB_CITY = "city";
    private static final String KEY_JOB_STATE = "state";
    private static final String KEY_JOB_COST = "cost_of_living";
    private static final String KEY_JOB_SALARY = "yearly_salary";
    private static final String KEY_JOB_BONUS = "yearly_bonus";
    private static final String KEY_JOB_MATCH = "company_match";
    private static final String KEY_JOB_INTERNET = "internet_stipend";
    private static final String KEY_JOB_INSURANCE = "insurance";
    private static final String KEY_JOB_TUITION = "tuition";
    private static final String KEY_JOB_IS_CURRENT = "is_current_job";

    // Settings Table Columns
    private static final String KEY_SETTING_ID = "id";
    private static final String KEY_SALARY_WEIGHT = "salary_weight";
    private static final String KEY_BONUS_WEIGHT = "bonus_weight";
    private static final String KEY_MATCH_WEIGHT = "match_weight";
    private static final String KEY_INTERNET_WEIGHT = "internet_weight";
    private static final String KEY_INSURANCE_WEIGHT = "insurance_weight";
    private static final String KEY_TUITION_WEIGHT = "tuition_weight";

    private static JobDatabaseHelper instance;

    public static synchronized JobDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new JobDatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private JobDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Jobs table
        String CREATE_JOBS_TABLE = "CREATE TABLE " + TABLE_JOBS +
                "(" +
                KEY_JOB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                KEY_JOB_TITLE + " TEXT NOT NULL," +
                KEY_JOB_COMPANY + " TEXT NOT NULL," +
                KEY_JOB_CITY + " TEXT," +
                KEY_JOB_STATE + " TEXT," +
                KEY_JOB_COST + " REAL NOT NULL," +
                KEY_JOB_SALARY + " REAL NOT NULL," +
                KEY_JOB_BONUS + " REAL NOT NULL," +
                KEY_JOB_MATCH + " INTEGER NOT NULL," +
                KEY_JOB_INTERNET + " REAL NOT NULL," +
                KEY_JOB_INSURANCE + " REAL NOT NULL," +
                KEY_JOB_TUITION + " REAL NOT NULL," +
                KEY_JOB_IS_CURRENT + " INTEGER DEFAULT 0" +
                ")";
        db.execSQL(CREATE_JOBS_TABLE);

        // Create Settings table
        String CREATE_SETTINGS_TABLE = "CREATE TABLE " + TABLE_SETTINGS +
                "(" +
                KEY_SETTING_ID + " INTEGER PRIMARY KEY," +
                KEY_SALARY_WEIGHT + " INTEGER DEFAULT 1," +
                KEY_BONUS_WEIGHT + " INTEGER DEFAULT 1," +
                KEY_MATCH_WEIGHT + " INTEGER DEFAULT 1," +
                KEY_INTERNET_WEIGHT + " INTEGER DEFAULT 1," +
                KEY_INSURANCE_WEIGHT + " INTEGER DEFAULT 1," +
                KEY_TUITION_WEIGHT + " INTEGER DEFAULT 1" +
                ")";
        db.execSQL(CREATE_SETTINGS_TABLE);

        // Insert default settings
        ContentValues values = new ContentValues();
        values.put(KEY_SETTING_ID, 1);
        values.put(KEY_SALARY_WEIGHT, 1);
        values.put(KEY_BONUS_WEIGHT, 1);
        values.put(KEY_MATCH_WEIGHT, 1);
        values.put(KEY_INTERNET_WEIGHT, 1);
        values.put(KEY_INSURANCE_WEIGHT, 1);
        values.put(KEY_TUITION_WEIGHT, 1);
        db.insert(TABLE_SETTINGS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_JOBS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
            onCreate(db);
        }
    }

    // ============== JOB CRUD OPERATIONS ==============

    /**
     * Add a new job to the database
     * @param job The Job object to add
     * @param isCurrentJob true if this is the current job, false if it's a job offer
     * @return the row ID of the newly inserted job, or -1 if an error occurred
     */
    public long addJob(Job job, boolean isCurrentJob) {
        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();
        try {
            // If this is a current job, remove any existing current job flag
            if (isCurrentJob) {
                ContentValues updateValues = new ContentValues();
                updateValues.put(KEY_JOB_IS_CURRENT, 0);
                db.update(TABLE_JOBS, updateValues, KEY_JOB_IS_CURRENT + "=?", new String[]{"1"});
            }

            ContentValues values = new ContentValues();
            values.put(KEY_JOB_TITLE, job.getTitle());
            values.put(KEY_JOB_COMPANY, job.getCompany());
            
            if (job.getLocation() != null) {
                values.put(KEY_JOB_CITY, job.getLocation().getCity());
                values.put(KEY_JOB_STATE, job.getLocation().getState());
            }
            
            values.put(KEY_JOB_COST, job.getCost());
            values.put(KEY_JOB_SALARY, job.getYearSalary());
            values.put(KEY_JOB_BONUS, job.getYearBonus());
            values.put(KEY_JOB_MATCH, job.getCompanyMatch());
            values.put(KEY_JOB_INTERNET, job.getInternetStipend());
            values.put(KEY_JOB_INSURANCE, job.getInsurance());
            values.put(KEY_JOB_TUITION, job.getTuition());
            values.put(KEY_JOB_IS_CURRENT, isCurrentJob ? 1 : 0);

            long id = db.insertOrThrow(TABLE_JOBS, null, values);
            db.setTransactionSuccessful();
            return id;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Get a job by its ID
     */
    public Job getJob(long jobId) {
        SQLiteDatabase db = getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_JOBS + " WHERE " + KEY_JOB_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(jobId)});

        Job job = null;
        try {
            if (cursor.moveToFirst()) {
                job = getJobFromCursor(cursor);
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        
        return job;
    }

    /**
     * Get the current job (if exists)
     */
    public Job getCurrentJob() {
        SQLiteDatabase db = getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_JOBS + " WHERE " + KEY_JOB_IS_CURRENT + " = 1";
        Cursor cursor = db.rawQuery(query, null);

        Job job = null;
        try {
            if (cursor.moveToFirst()) {
                job = getJobFromCursor(cursor);
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        
        return job;
    }

    /**
     * Get all job offers (excluding current job)
     */
    public List<Job> getAllJobOffers() {
        List<Job> jobs = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_JOBS + " WHERE " + KEY_JOB_IS_CURRENT + " = 0";
        Cursor cursor = db.rawQuery(query, null);

        try {
            if (cursor.moveToFirst()) {
                do {
                    Job job = getJobFromCursor(cursor);
                    jobs.add(job);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        
        return jobs;
    }

    /**
     * Get all jobs (including current job and all offers)
     */
    public List<Job> getAllJobs() {
        List<Job> jobs = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_JOBS;
        Cursor cursor = db.rawQuery(query, null);

        try {
            if (cursor.moveToFirst()) {
                do {
                    Job job = getJobFromCursor(cursor);
                    jobs.add(job);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        
        return jobs;
    }

    /**
     * Update an existing job
     */
    public int updateJob(long jobId, Job job, boolean isCurrentJob) {
        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();
        try {
            // If this is being set as current job, remove any existing current job flag
            if (isCurrentJob) {
                ContentValues updateValues = new ContentValues();
                updateValues.put(KEY_JOB_IS_CURRENT, 0);
                db.update(TABLE_JOBS, updateValues, KEY_JOB_IS_CURRENT + "=?", new String[]{"1"});
            }

            ContentValues values = new ContentValues();
            values.put(KEY_JOB_TITLE, job.getTitle());
            values.put(KEY_JOB_COMPANY, job.getCompany());
            
            if (job.getLocation() != null) {
                values.put(KEY_JOB_CITY, job.getLocation().getCity());
                values.put(KEY_JOB_STATE, job.getLocation().getState());
            }
            
            values.put(KEY_JOB_COST, job.getCost());
            values.put(KEY_JOB_SALARY, job.getYearSalary());
            values.put(KEY_JOB_BONUS, job.getYearBonus());
            values.put(KEY_JOB_MATCH, job.getCompanyMatch());
            values.put(KEY_JOB_INTERNET, job.getInternetStipend());
            values.put(KEY_JOB_INSURANCE, job.getInsurance());
            values.put(KEY_JOB_TUITION, job.getTuition());
            values.put(KEY_JOB_IS_CURRENT, isCurrentJob ? 1 : 0);

            int rows = db.update(TABLE_JOBS, values, KEY_JOB_ID + " = ?", 
                    new String[]{String.valueOf(jobId)});
            db.setTransactionSuccessful();
            return rows;
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Delete a job
     */
    public void deleteJob(long jobId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_JOBS, KEY_JOB_ID + " = ?", new String[]{String.valueOf(jobId)});
    }

    /**
     * Delete all job offers (keeps current job)
     */
    public void deleteAllJobOffers() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_JOBS, KEY_JOB_IS_CURRENT + " = ?", new String[]{"0"});
    }

    /**
     * Delete all jobs (including current job)
     */
    public void deleteAllJobs() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_JOBS, null, null);
    }

    /**
     * Helper method to convert cursor to Job object
     */
    private Job getJobFromCursor(Cursor cursor) {
        Job job = new Job();
        
        job.setId(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_JOB_ID)));
        job.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_JOB_TITLE)));
        job.setCompany(cursor.getString(cursor.getColumnIndexOrThrow(KEY_JOB_COMPANY)));
        
        String city = cursor.getString(cursor.getColumnIndexOrThrow(KEY_JOB_CITY));
        String state = cursor.getString(cursor.getColumnIndexOrThrow(KEY_JOB_STATE));
        if (city != null || state != null) {
            Location location = new Location();
            location.setCity(city);
            location.setState(state);
            job.setLocation(location);
        }
        
        job.setCost(cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_JOB_COST)));
        job.setYearSalary(cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_JOB_SALARY)));
        job.setYearBonus(cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_JOB_BONUS)));
        job.setCompanyMatch(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_JOB_MATCH)));
        job.setInternetStipend(cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_JOB_INTERNET)));
        job.setInsurance(cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_JOB_INSURANCE)));
        job.setTuition(cursor.getFloat(cursor.getColumnIndexOrThrow(KEY_JOB_TUITION)));
        
        return job;
    }

    // ============== SETTINGS CRUD OPERATIONS ==============

    /**
     * Save comparison settings
     */
    public boolean saveSettings(ComparisonSettings settings) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_SALARY_WEIGHT, settings.getYearlySalaryWeight());
        values.put(KEY_BONUS_WEIGHT, settings.getYearlyBonusWeight());
        values.put(KEY_MATCH_WEIGHT, settings.getCompanyMatchWeight());
        values.put(KEY_INTERNET_WEIGHT, settings.getInternetStipendWeight());
        values.put(KEY_INSURANCE_WEIGHT, settings.getInsuranceWeight());
        values.put(KEY_TUITION_WEIGHT, settings.getTuitionWeight());

        int rows = db.update(TABLE_SETTINGS, values, KEY_SETTING_ID + " = ?", new String[]{"1"});
        return rows > 0;
    }

    /**
     * Load comparison settings
     */
    public ComparisonSettings loadSettings() {
        SQLiteDatabase db = getReadableDatabase();
        ComparisonSettings settings = new ComparisonSettings();
        
        String query = "SELECT * FROM " + TABLE_SETTINGS + " WHERE " + KEY_SETTING_ID + " = 1";
        Cursor cursor = db.rawQuery(query, null);

        try {
            if (cursor.moveToFirst()) {
                settings.setYearlySalaryWeight(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_SALARY_WEIGHT)));
                settings.setYearlyBonusWeight(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_BONUS_WEIGHT)));
                settings.setCompanyMatchWeight(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_MATCH_WEIGHT)));
                settings.setInternetStipendWeight(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_INTERNET_WEIGHT)));
                settings.setInsuranceWeight(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_INSURANCE_WEIGHT)));
                settings.setTuitionWeight(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TUITION_WEIGHT)));
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        
        return settings;
    }

    /**
     * Reset settings to default values
     */
    public void resetSettings() {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_SALARY_WEIGHT, 1);
        values.put(KEY_BONUS_WEIGHT, 1);
        values.put(KEY_MATCH_WEIGHT, 1);
        values.put(KEY_INTERNET_WEIGHT, 1);
        values.put(KEY_INSURANCE_WEIGHT, 1);
        values.put(KEY_TUITION_WEIGHT, 1);

        db.update(TABLE_SETTINGS, values, KEY_SETTING_ID + " = ?", new String[]{"1"});
    }
}

