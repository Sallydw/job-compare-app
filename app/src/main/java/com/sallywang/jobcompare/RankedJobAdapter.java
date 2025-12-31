package com.sallywang.jobcompare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RankedJobAdapter extends RecyclerView.Adapter<RankedJobAdapter.RankedJobViewHolder> {

    private List<Job> rankedJobs;
    private Job currentJob;

    public RankedJobAdapter(List<Job> rankedJobs, Job currentJob) {
        this.rankedJobs = rankedJobs;
        this.currentJob = currentJob;
    }

    @NonNull
    @Override
    public RankedJobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.ranked_job_item, parent, false);
        return new RankedJobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RankedJobViewHolder holder, int position) {
        Job job = rankedJobs.get(position);
        
        // Set title
        holder.titleText.setText(job.getTitle());
        
        // Set company with current job indicator
        String companyText = job.getCompany();
        if (currentJob != null && job.getId() == currentJob.getId()) {
            companyText += " (Current Job)";
        }
        holder.companyText.setText(companyText);
    }

    @Override
    public int getItemCount() {
        return rankedJobs.size();
    }

    public static class RankedJobViewHolder extends RecyclerView.ViewHolder {
        public TextView titleText;
        public TextView companyText;

        public RankedJobViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.titleText);
            companyText = itemView.findViewById(R.id.companyText);
        }
    }
}
