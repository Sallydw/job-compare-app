package com.sallywang.jobcompare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class ComparisonTableActivity extends AppCompatActivity {

    private TableLayout comparisonTable;
    private Button backToMenuButton, anotherComparisonButton;
    private JobManager jobManager;
    private Job jobA, jobB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.comparison_table_ui);

        // Initialize JobManager
        jobManager = JobManager.getInstance(this);

        // Initialize views
        comparisonTable = findViewById(R.id.comparisonTable);
        backToMenuButton = findViewById(R.id.backToMenuFromTable);
        anotherComparisonButton = findViewById(R.id.anotherComparison);

        // Get the selected jobs from the intent
        Intent intent = getIntent();
        long jobAId = intent.getLongExtra("jobA_id", -1);
        long jobBId = intent.getLongExtra("jobB_id", -1);

        // Load the jobs
        jobA = jobManager.getJobById(jobAId);
        jobB = jobManager.getJobById(jobBId);

        if (jobA != null && jobB != null) {
            displayComparisonTable();
        } else {
            // Add error row to table
            addTableRow("Error", "Could not load job details", "for comparison");
        }

        // Set up button listeners
        backToMenuButton.setOnClickListener(v -> {
            Intent mainIntent = new Intent(ComparisonTableActivity.this, MainActivity.class);
            startActivity(mainIntent);
            finish();
        });

        anotherComparisonButton.setOnClickListener(v -> {
            Intent compareIntent = new Intent(ComparisonTableActivity.this, ComparisonUIActivity.class);
            startActivity(compareIntent);
            finish();
        });
    }

    private void displayComparisonTable() {
        // Calculate scores
        float scoreA = jobManager.getJobScore(jobA);
        float scoreB = jobManager.getJobScore(jobB);

        // Calculate adjusted values
        float adjustedSalaryA = jobA.getYearSalary() / (jobA.getCost() / 100.0f);
        float adjustedBonusA = jobA.getYearBonus() / (jobA.getCost() / 100.0f);
        float adjustedSalaryB = jobB.getYearSalary() / (jobB.getCost() / 100.0f);
        float adjustedBonusB = jobB.getYearBonus() / (jobB.getCost() / 100.0f);

        // Add data rows to the table
        addTableRow("Title", jobA.getTitle(), jobB.getTitle());
        addTableRow("Company", jobA.getCompany(), jobB.getCompany());
        addTableRow("Location", 
            jobA.getLocation().getCity() + ", " + jobA.getLocation().getState(),
            jobB.getLocation().getCity() + ", " + jobB.getLocation().getState());
        addTableRow("Adj. Yearly Salary", String.format("$%.2f", adjustedSalaryA), String.format("$%.2f", adjustedSalaryB));
        addTableRow("Adj. Yearly Bonus", String.format("$%.2f", adjustedBonusA), String.format("$%.2f", adjustedBonusB));
        addTableRow("401K Match", String.format("%d%%", jobA.getCompanyMatch()), String.format("%d%%", jobB.getCompanyMatch()));
        addTableRow("Internet Stipend", String.format("$%.2f", jobA.getInternetStipend()), String.format("$%.2f", jobB.getInternetStipend()));
        addTableRow("Accident Insurance", String.format("$%.2f", jobA.getInsurance()), String.format("$%.2f", jobB.getInsurance()));
        addTableRow("Tuition Reimbursement", String.format("$%.2f", jobA.getTuition()), String.format("$%.2f", jobB.getTuition()));
        addTableRow("Job Score", String.format("%.2f", scoreA), String.format("%.2f", scoreB));

        // Add winner row
        String winner = scoreA > scoreB ? 
            jobA.getTitle() + " at " + jobA.getCompany() : 
            jobB.getTitle() + " at " + jobB.getCompany();
        
        addWinnerRow(winner);
    }

    private void addTableRow(String field, String valueA, String valueB) {
        TableRow row = new TableRow(this);
        row.setBackgroundColor(android.graphics.Color.WHITE);
        
        // Add bottom border to the row
        android.graphics.drawable.GradientDrawable rowBackground = new android.graphics.drawable.GradientDrawable();
        rowBackground.setColor(android.graphics.Color.WHITE);
        rowBackground.setStroke(2, android.graphics.Color.parseColor("#CCCCCC")); // All borders
        row.setBackground(rowBackground);
        
        // Field column
        TextView fieldView = createCellTextView(field, true);
        row.addView(fieldView);
        
        // Job A column
        TextView valueAView = createCellTextView(valueA, false);
        row.addView(valueAView);
        
        // Job B column
        TextView valueBView = createCellTextView(valueB, false);
        row.addView(valueBView);
        
        comparisonTable.addView(row);
    }

    private void addWinnerRow(String winner) {
        // Add a separator row before the winner
        TableRow separatorRow = new TableRow(this);
        separatorRow.setBackgroundColor(android.graphics.Color.parseColor("#CCCCCC"));
        separatorRow.setMinimumHeight(3);
        
        TextView separatorView = new TextView(this);
        separatorView.setText("");
        separatorView.setMinimumHeight(3);
        
        TableRow.LayoutParams separatorParams = new TableRow.LayoutParams();
        separatorParams.span = 3;
        separatorView.setLayoutParams(separatorParams);
        
        separatorRow.addView(separatorView);
        comparisonTable.addView(separatorRow);
        
        // Add the winner row
        TableRow winnerRow = new TableRow(this);
        winnerRow.setBackgroundColor(android.graphics.Color.parseColor("#E8F5E8"));
        
        TextView winnerView = new TextView(this);
        winnerView.setText("WINNER: " + winner);
        winnerView.setTextSize(16);
        winnerView.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
        winnerView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        winnerView.setPadding(16, 16, 16, 16);
        winnerView.setGravity(android.view.Gravity.CENTER);
        
        // Span all 3 columns
        TableRow.LayoutParams params = new TableRow.LayoutParams();
        params.span = 3;
        winnerView.setLayoutParams(params);
        
        winnerRow.addView(winnerView);
        comparisonTable.addView(winnerRow);
    }

    private TextView createCellTextView(String text, boolean isField) {
        TextView textView = new TextView(this);
        textView.setText(text);
        textView.setPadding(12, 12, 12, 12);
        textView.setTextSize(14);
        textView.setGravity(android.view.Gravity.CENTER);
        
        if (isField) {
            textView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            textView.setBackgroundColor(android.graphics.Color.parseColor("#F5F5F5"));
        } else {
            textView.setBackgroundColor(android.graphics.Color.WHITE);
        }
        
        // Add bottom border
        textView.setBackground(createCellBackground(isField));
        
        return textView;
    }

    private android.graphics.drawable.Drawable createCellBackground(boolean isField) {
        android.graphics.drawable.GradientDrawable background = new android.graphics.drawable.GradientDrawable();
        
        if (isField) {
            background.setColor(android.graphics.Color.parseColor("#F5F5F5"));
        } else {
            background.setColor(android.graphics.Color.WHITE);
        }
        
        // Make borders more prominent - thicker and darker
        background.setStroke(2, android.graphics.Color.parseColor("#CCCCCC"));
        
        return background;
    }
}
