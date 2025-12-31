package com.sallywang.jobcompare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ComparisonUIActivity extends AppCompatActivity {

    private RecyclerView rankedJobsRecyclerView;
    private TextView emptyRankedText;
    private Spinner spinnerJobA, spinnerJobB;
    private Button backToMenuButton, compareOffersButton;
    private JobManager jobManager;
    private List<Job> allJobs;
    private Job selectedJobA, selectedJobB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.comparison_ui);

        // Initialize JobManager
        jobManager = JobManager.getInstance(this);

        // Initialize views
        rankedJobsRecyclerView = findViewById(R.id.rankedJobsRecyclerView);
        emptyRankedText = findViewById(R.id.emptyRanked);
        spinnerJobA = findViewById(R.id.spinnerJobA);
        spinnerJobB = findViewById(R.id.spinnerJobB);
        backToMenuButton = findViewById(R.id.backToMenu);
        compareOffersButton = findViewById(R.id.compareOffers);

        // Set up RecyclerView
        rankedJobsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load data
        loadRankedJobs();
        setupSpinners();

        // Set up button listeners
        backToMenuButton.setOnClickListener(v -> {
            navigateToMain();
        });
        compareOffersButton.setOnClickListener(v -> {
            compareSelectedJobs();
        });
    }

    private void loadRankedJobs() {
        List<Job> rankedJobs = jobManager.getRankedJobs();
        
        if (rankedJobs.isEmpty()) {
            rankedJobsRecyclerView.setVisibility(android.view.View.GONE);
            emptyRankedText.setVisibility(android.view.View.VISIBLE);
            emptyRankedText.setText("No jobs available for ranking.\nAdd job offers to see rankings.");
        } else {
            // Use RecyclerView to display ranked jobs in table format
            RankedJobAdapter adapter = new RankedJobAdapter(rankedJobs, jobManager.getCurrentJob());
            rankedJobsRecyclerView.setAdapter(adapter);
            
            rankedJobsRecyclerView.setVisibility(android.view.View.VISIBLE);
            emptyRankedText.setVisibility(android.view.View.GONE);
        }
    }

    private void setupSpinners() {
        allJobs = jobManager.getAllJobs();

        
        if (allJobs.isEmpty()) {

            List<String> emptyList = new ArrayList<>();
            emptyList.add("No jobs available");
            
            ArrayAdapter<String> emptyAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, emptyList);
            emptyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            
            spinnerJobA.setAdapter(emptyAdapter);
            spinnerJobB.setAdapter(emptyAdapter);
            compareOffersButton.setEnabled(false);
        } else {

            List<String> jobStrings = new ArrayList<>();
            for (Job job : allJobs) {
                String jobString = job.getTitle() + " at " + job.getCompany();
                if (jobManager.getCurrentJob() != null && job.getId() == jobManager.getCurrentJob().getId()) {
                    jobString += " (Current Job)";
                }
                jobStrings.add(jobString);
            }
            
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_item, jobStrings);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            
            spinnerJobA.setAdapter(adapter);
            spinnerJobB.setAdapter(adapter);
            
            // Set up spinner listeners
            spinnerJobA.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                    selectedJobA = allJobs.get(position);
                }
                
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    selectedJobA = null;
                }
            });
            
            spinnerJobB.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                    selectedJobB = allJobs.get(position);
                }
                
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    selectedJobB = null;
                }
            });
            
            // Select first job by default if available
            if (allJobs.size() > 0) {
                selectedJobA = allJobs.get(0);
                if (allJobs.size() > 1) {
                    selectedJobB = allJobs.get(1);
                    spinnerJobB.setSelection(1);
                }
            }
        }
    }

    private void compareSelectedJobs() {
        Toast.makeText(this, "Starting comparison...", Toast.LENH_SHORT).show();
        
        if (selectedJobA == null || selectedJobB == null) {
            Toast.makeText(this, "Please select two different jobs to compare", Toast.LENH_SHORT).show();
            return;
        }
        
        if (selectedJobA.getId() == selectedJobB.getId()) {
            Toast.makeText(this, "Please select two different jobs to compare", Toast.LENH_SHORT).show();
            return;
        }
        
        // Calculate scores
        float scoreA = jobManager.getJobScore(selectedJobA);
        float scoreB = jobManager.getJobScore(selectedJobB);

        
        // Navigate to comparison table activity
        Intent intent = new Intent(ComparisonUIActivity.this, ComparisonTableActivity.class);
        intent.putExtra("jobA_id", selectedJobA.getId());
        intent.putExtra("jobB_id", selectedJobB.getId());
        startActivity(intent);
        finish();
    }

    private String createComparisonTable(Job jobA, Job jobB, float scoreA, float scoreB) {
        StringBuilder table = new StringBuilder();
        table.append("JOB COMPARISON TABLE\n");
        table.append("═══════════════════════════════════════\n\n");
        
        // Calculate adjusted values
        float adjustedSalaryA = jobA.getYearSalary() / (jobA.getCost() / 100.0f);
        float adjustedBonusA = jobA.getYearBonus() / (jobA.getCost() / 100.0f);
        float adjustedSalaryB = jobB.getYearSalary() / (jobB.getCost() / 100.0f);
        float adjustedBonusB = jobB.getYearBonus() / (jobB.getCost() / 100.0f);
        
        table.append(String.format("%-20s %-20s %-20s\n", "FIELD", "JOB A", "JOB B"));
        table.append("─────────────────────────────────────────────────────────────\n");
        table.append(String.format("%-20s %-20s %-20s\n", "Title", jobA.getTitle(), jobB.getTitle()));
        table.append(String.format("%-20s %-20s %-20s\n", "Company", jobA.getCompany(), jobB.getCompany()));
        table.append(String.format("%-20s %-20s %-20s\n", "Location", 
            jobA.getLocation().getCity() + ", " + jobA.getLocation().getState(),
            jobB.getLocation().getCity() + ", " + jobB.getLocation().getState()));
        table.append(String.format("%-20s $%-19.2f $%-19.2f\n", "Adj. Yearly Salary", adjustedSalaryA, adjustedSalaryB));
        table.append(String.format("%-20s $%-19.2f $%-19.2f\n", "Adj. Yearly Bonus", adjustedBonusA, adjustedBonusB));
        table.append(String.format("%-20s %-20s%% %-20s%%\n", "401K Match", jobA.getCompanyMatch(), jobB.getCompanyMatch()));
        table.append(String.format("%-20s $%-19.2f $%-19.2f\n", "Internet Stipend", jobA.getInternetStipend(), jobB.getInternetStipend()));
        table.append(String.format("%-20s $%-19.2f $%-19.2f\n", "Accident Insurance", jobA.getInsurance(), jobB.getInsurance()));
        table.append(String.format("%-20s $%-19.2f $%-19.2f\n", "Tuition Reimbursement", jobA.getTuition(), jobB.getTuition()));
        table.append(String.format("%-20s %-20.2f %-20.2f\n", "Job Score", scoreA, scoreB));
        
        table.append("\n═══════════════════════════════════════\n");
        if (scoreA > scoreB) {
            table.append("WINNER: ").append(jobA.getTitle()).append(" at ").append(jobA.getCompany());
        } else {
            table.append("WINNER: ").append(jobB.getTitle()).append(" at ").append(jobB.getCompany());
        }
        
        return table.toString();
    }

    private void navigateToMain() {
        Intent intent = new Intent(ComparisonUIActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}