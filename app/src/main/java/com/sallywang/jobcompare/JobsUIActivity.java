package com.sallywang.jobcompare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class JobsUIActivity extends AppCompatActivity {

    private EditText titleInput, companyInput, cityInput, stateInput;
    private EditText costOfLivingInput, yearlySalaryInput, yearlyBonusInput;
    private EditText company401Input, internetStipendInput, accidentInsuranceInput, tuitionReimbursementInput;
    private Button saveButton, cancelButton;
    private JobManager jobManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.job_ui);

        // Initialize JobManager
        jobManager = JobManager.getInstance(this);

        // Initialize input fields
        titleInput = findViewById(R.id.currentTitle);
        companyInput = findViewById(R.id.currentCompany);
        cityInput = findViewById(R.id.currentCity);
        stateInput = findViewById(R.id.currentState);
        costOfLivingInput = findViewById(R.id.currentCostOfLiving);
        yearlySalaryInput = findViewById(R.id.currentYearlySalary);
        yearlyBonusInput = findViewById(R.id.currentYearlyBonus);
        company401Input = findViewById(R.id.current401);
        internetStipendInput = findViewById(R.id.currentInternetStipend);
        accidentInsuranceInput = findViewById(R.id.currentAccidentInsurance);
        tuitionReimbursementInput = findViewById(R.id.currentTuitionReimbursement);

        // Initialize buttons
        saveButton = findViewById(R.id.saveCurrentJob);
        cancelButton = findViewById(R.id.cancelCurrentJob);

        // Load existing current job if it exists
        loadCurrentJob();

        // Set up button listeners
        saveButton.setOnClickListener(v -> saveCurrentJob());
        cancelButton.setOnClickListener(v -> cancel());
    }

    private void loadCurrentJob() {
        Job currentJob = jobManager.getCurrentJob();
        if (currentJob != null) {
            titleInput.setText(currentJob.getTitle());
            companyInput.setText(currentJob.getCompany());
            if (currentJob.getLocation() != null) {
                cityInput.setText(currentJob.getLocation().getCity());
                stateInput.setText(currentJob.getLocation().getState());
            }
            costOfLivingInput.setText(String.valueOf(currentJob.getCost()));
            yearlySalaryInput.setText(String.valueOf((int)currentJob.getYearSalary()));
            yearlyBonusInput.setText(String.valueOf((int)currentJob.getYearBonus()));
            company401Input.setText(String.valueOf(currentJob.getCompanyMatch()));
            internetStipendInput.setText(String.valueOf((int)currentJob.getInternetStipend()));
            accidentInsuranceInput.setText(String.valueOf((int)currentJob.getInsurance()));
            tuitionReimbursementInput.setText(String.valueOf((int)currentJob.getTuition()));
        }
    }

    private void saveCurrentJob() {
        try {
            // Create Job object from input fields
            Job job = new Job();
            job.setTitle(titleInput.getText().toString().trim());
            job.setCompany(companyInput.getText().toString().trim());

            // Create Location
            Location location = new Location();
            location.setCity(cityInput.getText().toString().trim());
            location.setState(stateInput.getText().toString().trim());
            job.setLocation(location);

            // Parse numeric fields
            String costStr = costOfLivingInput.getText().toString().trim();
            String salaryStr = yearlySalaryInput.getText().toString().trim();
            String bonusStr = yearlyBonusInput.getText().toString().trim();
            String match401Str = company401Input.getText().toString().trim();
            String internetStr = internetStipendInput.getText().toString().trim();
            String insuranceStr = accidentInsuranceInput.getText().toString().trim();
            String tuitionStr = tuitionReimbursementInput.getText().toString().trim();

            if (costStr.isEmpty() || salaryStr.isEmpty() || bonusStr.isEmpty() || 
                match401Str.isEmpty() || internetStr.isEmpty() || insuranceStr.isEmpty() || tuitionStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENH_SHORT).show();
                return;
            }

            job.setCost(Float.parseFloat(costStr));
            job.setYearSalary(Float.parseFloat(salaryStr));
            job.setYearBonus(Float.parseFloat(bonusStr));
            job.setCompanyMatch(Integer.parseInt(match401Str));
            job.setInternetStipend(Float.parseFloat(internetStr));
            job.setInsurance(Float.parseFloat(insuranceStr));
            job.setTuition(Float.parseFloat(tuitionStr));

            // Validate and save
            String validationError = job.validate();
            if (validationError != null) {
                Toast.makeText(this, validationError, Toast.LENH_LONG).show();
                return;
            }

            boolean success = jobManager.saveCurrentJob(job);
            if (success) {
                Toast.makeText(this, "Current job saved successfully!", Toast.LENH_SHORT).show();
                navigateToMain();
            } else {
                Toast.makeText(this, "Failed to save job. Please try again.", Toast.LENH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for all numeric fields", Toast.LENH_SHORT).show();
        }
    }

    private void cancel() {
        navigateToMain();
    }

    private void navigateToMain() {
        Intent intent = new Intent(JobsUIActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}