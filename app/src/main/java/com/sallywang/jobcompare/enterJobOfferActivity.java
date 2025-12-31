package com.sallywang.jobcompare;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class enterJobOfferActivity extends AppCompatActivity {

    private EditText titleInput, companyInput, cityInput, stateInput;
    private EditText costOfLivingInput, yearlySalaryInput, yearlyBonusInput;
    private EditText company401Input, internetStipendInput, accidentInsuranceInput, tuitionReimbursementInput;
    private Button saveButton, cancelButton, saveAndAddAnotherButton, saveAndCompareButton;
    private JobManager jobManager;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.joboffer_ui);

        // Initialize JobManager
        jobManager = JobManager.getInstance(this);



        // Initialize input fields
        titleInput = findViewById(R.id.offerTitle);
        companyInput = findViewById(R.id.offerCompany);
        cityInput = findViewById(R.id.offerCity);
        stateInput = findViewById(R.id.offerState);
        costOfLivingInput = findViewById(R.id.offerCostOfLiving);
        yearlySalaryInput = findViewById(R.id.offerYearlySalary);
        yearlyBonusInput = findViewById(R.id.offerYearlyBonus);
        company401Input = findViewById(R.id.offer401);
        internetStipendInput = findViewById(R.id.offerInternetStipend);
        accidentInsuranceInput = findViewById(R.id.offerAccidentInsurance);
        tuitionReimbursementInput = findViewById(R.id.offerTuitionReimbursement);

        // Initialize buttons
        saveButton = findViewById(R.id.saveOffer);
        cancelButton = findViewById(R.id.cancelOffer);
        saveAndAddAnotherButton = findViewById(R.id.saveAndAddAnother);
        saveAndCompareButton = findViewById(R.id.saveAndCompare);


        // Set up button listeners
        if (saveButton != null) {
            saveButton.setClickable(true);
            saveButton.setFocusable(true);
            saveButton.setEnabled(true);
            saveButton.setOnClickListener(v -> {
                saveOffer(false, false);
            });
            // Also try onTouchListener as backup
            saveButton.setOnTouchListener((v, event) -> {
                if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                }
                return false;
            });
        }
        
        if (cancelButton != null) {
            cancelButton.setClickable(true);
            cancelButton.setFocusable(true);
            cancelButton.setEnabled(true);
            cancelButton.setOnClickListener(v -> {
                cancel();
            });
            // Also try onTouchListener as backup
            cancelButton.setOnTouchListener((v, event) -> {
                if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                    cancel();
                }
                return false;
            });
        }
        
        if (saveAndAddAnotherButton != null) {
            saveAndAddAnotherButton.setClickable(true);
            saveAndAddAnotherButton.setFocusable(true);
            saveAndAddAnotherButton.setOnClickListener(v -> {
                saveOffer(true, false);
            });
        }
        
        if (saveAndCompareButton != null) {
            saveAndCompareButton.setClickable(true);
            saveAndCompareButton.setFocusable(true);
            saveAndCompareButton.setOnClickListener(v -> {
                saveOffer(false, true);
            });
        }
    }

    private void saveOffer(boolean addAnother, boolean goToCompare) {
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

            long jobId = jobManager.addJobOffer(job);
            if (jobId != -1) {
                Toast.makeText(this, "Job offer saved successfully!", Toast.LENH_SHORT).show();
                
                if (addAnother) {
                    // Clear form and stay on same page
                    clearForm();
                } else if (goToCompare) {
                    // Navigate to comparison screen
                    navigateToComparison();
                } else {
                    // Navigate back to main
                    navigateToMain();
                }
            } else {
                Toast.makeText(this, "Failed to save job offer. Please try again.", Toast.LENH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for all numeric fields", Toast.LENH_SHORT).show();
        }
    }

    private void clearForm() {
        titleInput.setText("");
        companyInput.setText("");
        cityInput.setText("");
        stateInput.setText("");
        costOfLivingInput.setText("");
        yearlySalaryInput.setText("");
        yearlyBonusInput.setText("");
        company401Input.setText("");
        internetStipendInput.setText("");
        accidentInsuranceInput.setText("");
        tuitionReimbursementInput.setText("");
        
        // Set focus to first field
        titleInput.requestFocus();
    }

    private void cancel() {
        navigateToMain();
    }

    private void navigateToMain() {
        // Go back to main menu
        Intent intent = new Intent(enterJobOfferActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void navigateToComparison() {
        Intent intent = new Intent(enterJobOfferActivity.this, ComparisonUIActivity.class);
        startActivity(intent);
        finish();
    }
}