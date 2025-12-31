package com.sallywang.jobcompare;

import android.os.Bundle;

import android.content.Intent;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Button;


public class MainActivity extends AppCompatActivity {

    private Button enterCurrentJob;
    private Button listJobOffers;
    private Button settings;
    private Button compare;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Finding buttons
        enterCurrentJob = findViewById(R.id.enterCurrentJob);
        enterCurrentJob.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, JobsUIActivity.class);
            startActivity(intent);
            finish();
        });

        listJobOffers = findViewById(R.id.listJobOffers);
        listJobOffers.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, enterJobOfferActivity.class);
            startActivity(intent);
            finish();
        });

        settings = findViewById(R.id.adjustWeights);
        settings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
            finish();
        });

        compare = findViewById(R.id.compareOffers);
        compare.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ComparisonUIActivity.class);
            startActivity(intent);
            finish();
        });
    }


}