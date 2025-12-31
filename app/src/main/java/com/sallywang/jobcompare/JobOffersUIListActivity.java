package com.sallywang.jobcompare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class JobOffersUIListActivity extends AppCompatActivity {

    private Button backToMenuButton, addOfferButton;
    private RecyclerView offersRecyclerView;
    private TextView emptyOffersText;
    private JobManager jobManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.joboffer_list);

        // Initialize JobManager
        jobManager = JobManager.getInstance(this);

        // Initialize views
        backToMenuButton = findViewById(R.id.backToMenu);
        addOfferButton = findViewById(R.id.addOffer);
        offersRecyclerView = findViewById(R.id.offersRecyclerView);
        emptyOffersText = findViewById(R.id.emptyOffers);

        // Set up RecyclerView
        offersRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Load job offers
        loadJobOffers();

        // Set up button listeners
        if (backToMenuButton != null) {
            backToMenuButton.setOnClickListener(v -> {
                Intent intent = new Intent(JobOffersUIListActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (addOfferButton != null) {
            addOfferButton.setOnClickListener(v -> {
                Intent intent = new Intent(JobOffersUIListActivity.this, enterJobOfferActivity.class);
                startActivity(intent);
                // Don't finish() here - we want to come back to this list
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload job offers when returning from other activities
        loadJobOffers();
    }

    private void loadJobOffers() {
        List<Job> jobOffers = jobManager.getAllJobOffers();
        
        if (jobOffers.isEmpty()) {
            offersRecyclerView.setVisibility(android.view.View.GONE);
            emptyOffersText.setVisibility(android.view.View.VISIBLE);
        } else {
            offersRecyclerView.setVisibility(android.view.View.VISIBLE);
            emptyOffersText.setVisibility(android.view.View.GONE);
            
            // For now, just show a simple text representation
            // TODO: Implement proper RecyclerView adapter
            StringBuilder jobList = new StringBuilder();
            for (int i = 0; i < jobOffers.size(); i++) {
                Job job = jobOffers.get(i);
                jobList.append((i + 1)).append(". ").append(job.getTitle())
                       .append(" at ").append(job.getCompany()).append("\n");
            }
            emptyOffersText.setText(jobList.toString());
            emptyOffersText.setVisibility(android.view.View.VISIBLE);
            offersRecyclerView.setVisibility(android.view.View.GONE);
        }
    }
}