package com.sallywang.jobcompare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private EditText salaryWeightInput, bonusWeightInput, match401WeightInput;
    private EditText internetWeightInput, insuranceWeightInput, tuitionWeightInput;
    private TextView totalWeightText;
    private Button cancelButton, saveButton;
    private JobManager jobManager;
    private ComparisonSettings currentSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.settings_ui);

        // Initialize JobManager
        jobManager = JobManager.getInstance(this);

        // Initialize input fields
        salaryWeightInput = findViewById(R.id.salaryWeight);
        bonusWeightInput = findViewById(R.id.bonusWeight);
        match401WeightInput = findViewById(R.id.match401Weight);
        internetWeightInput = findViewById(R.id.internetWeight);
        insuranceWeightInput = findViewById(R.id.insuranceWeight);
        tuitionWeightInput = findViewById(R.id.tuitionWeight);
        totalWeightText = findViewById(R.id.totalWeight);

        // Initialize buttons
        cancelButton = findViewById(R.id.cancelSettings);
        saveButton = findViewById(R.id.saveSettings);

        // Load current settings
        loadCurrentSettings();

        // Set up button listeners
        cancelButton.setOnClickListener(v -> cancel());
        saveButton.setOnClickListener(v -> saveSettings());

        // Add text change listeners to update total weight
        salaryWeightInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updateTotalWeight();
            }
        });

        bonusWeightInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updateTotalWeight();
            }
        });

        match401WeightInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updateTotalWeight();
            }
        });

        internetWeightInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updateTotalWeight();
            }
        });

        insuranceWeightInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updateTotalWeight();
            }
        });

        tuitionWeightInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                updateTotalWeight();
            }
        });
    }


    private void loadCurrentSettings() {
        currentSettings = jobManager.getSettings();
        if (currentSettings != null) {
            salaryWeightInput.setText(String.valueOf(currentSettings.getYearlySalaryWeight()));
            bonusWeightInput.setText(String.valueOf(currentSettings.getYearlyBonusWeight()));
            match401WeightInput.setText(String.valueOf(currentSettings.getCompanyMatchWeight()));
            internetWeightInput.setText(String.valueOf(currentSettings.getInternetStipendWeight()));
            insuranceWeightInput.setText(String.valueOf(currentSettings.getInsuranceWeight()));
            tuitionWeightInput.setText(String.valueOf(currentSettings.getTuitionWeight()));
            updateTotalWeight();
        } else {
            // Set default values
            salaryWeightInput.setText("1");
            bonusWeightInput.setText("1");
            match401WeightInput.setText("1");
            internetWeightInput.setText("1");
            insuranceWeightInput.setText("1");
            tuitionWeightInput.setText("1");
            updateTotalWeight();
        }
    }

    private void updateTotalWeight() {
        try {
            int salary = getIntValue(salaryWeightInput.getText().toString());
            int bonus = getIntValue(bonusWeightInput.getText().toString());
            int match401 = getIntValue(match401WeightInput.getText().toString());
            int internet = getIntValue(internetWeightInput.getText().toString());
            int insurance = getIntValue(insuranceWeightInput.getText().toString());
            int tuition = getIntValue(tuitionWeightInput.getText().toString());

            int total = salary + bonus + match401 + internet + insurance + tuition;
            totalWeightText.setText(String.valueOf(total));
        } catch (Exception e) {
            totalWeightText.setText("0");
        }
    }

    private int getIntValue(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void saveSettings() {
        try {
            int salary = getIntValue(salaryWeightInput.getText().toString());
            int bonus = getIntValue(bonusWeightInput.getText().toString());
            int match401 = getIntValue(match401WeightInput.getText().toString());
            int internet = getIntValue(internetWeightInput.getText().toString());
            int insurance = getIntValue(insuranceWeightInput.getText().toString());
            int tuition = getIntValue(tuitionWeightInput.getText().toString());

            // Validate weights (0-9 range)
            if (salary < 0 || salary > 9 || bonus < 0 || bonus > 9 || 
                match401 < 0 || match401 > 9 || internet < 0 || internet > 9 ||
                insurance < 0 || insurance > 9 || tuition < 0 || tuition > 9) {
                Toast.makeText(this, "All weights must be between 0 and 9", Toast.LENH_SHORT).show();
                return;
            }

            // Create new settings
            ComparisonSettings newSettings = new ComparisonSettings();
            newSettings.setYearlySalaryWeight(salary);
            newSettings.setYearlyBonusWeight(bonus);
            newSettings.setCompanyMatchWeight(match401);
            newSettings.setInternetStipendWeight(internet);
            newSettings.setInsuranceWeight(insurance);
            newSettings.setTuitionWeight(tuition);

            boolean success = jobManager.saveSettings(newSettings);
            if (success) {
                Toast.makeText(this, "Settings saved successfully!", Toast.LENH_SHORT).show();
                navigateToMain();
            } else {
                Toast.makeText(this, "Failed to save settings. Please try again.", Toast.LENH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error saving settings: " + e.getMessage(), Toast.LENH_SHORT).show();
        }
    }

    private void cancel() {
        navigateToMain();
    }

    private void navigateToMain() {
        Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}