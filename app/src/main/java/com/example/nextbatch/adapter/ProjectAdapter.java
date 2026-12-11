package com.example.nextbatch.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextbatch.R;
import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.util.CategoryStyle;

import java.util.ArrayList;
import java.util.List;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {
    public interface OnProjectClickListener {
        void onProjectClick(ProjectModel project);
    }

    private final List<ProjectModel> projects = new ArrayList<>();
    private final OnProjectClickListener listener;
    private final boolean showVisibility;

    public ProjectAdapter(boolean showVisibility, OnProjectClickListener listener) {
        this.showVisibility = showVisibility;
        this.listener = listener;
    }

    public void setProjects(List<ProjectModel> newProjects) {
        projects.clear();
        projects.addAll(newProjects);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_project, parent, false);
        return new ProjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
        ProjectModel project = projects.get(position);
        boolean newYear = position == 0 || projects.get(position - 1).getYear() != project.getYear();
        holder.bind(project, newYear);
    }

    @Override
    public int getItemCount() {
        return projects.size();
    }

    class ProjectViewHolder extends RecyclerView.ViewHolder {
        final View yearHeader, row;
        final TextView txtYearHeader, txtYearShort, txtCategory, txtAward, txtVisibility,
                txtTitle, txtDescription, txtMeta;

        ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            yearHeader = itemView.findViewById(R.id.yearHeader);
            row = itemView.findViewById(R.id.row);
            txtYearHeader = itemView.findViewById(R.id.txtYearHeader);
            txtYearShort = itemView.findViewById(R.id.txtYearShort);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtAward = itemView.findViewById(R.id.txtAward);
            txtVisibility = itemView.findViewById(R.id.txtVisibility);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtMeta = itemView.findViewById(R.id.txtMeta);
        }

        void bind(ProjectModel project, boolean showYearHeader) {
            Context context = itemView.getContext();

            yearHeader.setVisibility(showYearHeader ? View.VISIBLE : View.GONE);
            txtYearHeader.setText(context.getString(R.string.class_of, project.getYear()));
            txtYearShort.setText(context.getString(R.string.year_short, project.getYear() % 100));

            String category = project.getCategory();
            txtCategory.setText(category);
            txtCategory.setTextColor(ContextCompat.getColor(context, CategoryStyle.colorRes(category)));
            txtCategory.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, CategoryStyle.softColorRes(category))));

            txtAward.setVisibility(project.isWonCompetition() ? View.VISIBLE : View.GONE);
            txtVisibility.setVisibility(showVisibility ? View.VISIBLE : View.GONE);
            txtVisibility.setText(project.isPublicProject() ? R.string.public_label : R.string.private_label);

            txtTitle.setText(project.getTitle());
            txtDescription.setText(project.getDescription());
            txtMeta.setText(context.getString(R.string.project_meta,
                    project.getStage(), project.getTeamSize(), project.getOwnerName()));

            row.setOnClickListener(v -> listener.onProjectClick(project));
        }
    }
}
