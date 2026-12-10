package com.example.nextbatch.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextbatch.R;
import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.util.CategoryStyle;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows projects as cards in a RecyclerView (Week 5).
 * Used by both the Explore tab and the My Projects tab.
 */
public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {

    public interface OnProjectClickListener {
        void onProjectClick(ProjectModel project);
    }

    private final List<ProjectModel> projects = new ArrayList<>();
    private final OnProjectClickListener listener;
    private final boolean showVisibility;

    /**
     * @param showVisibility true on My Projects, where each card says Public or Private.
     */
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
        holder.bind(projects.get(position));
    }

    @Override
    public int getItemCount() {
        return projects.size();
    }

    class ProjectViewHolder extends RecyclerView.ViewHolder {
        final View iconBox;
        final ImageView icon, imgVisibility, imgAward;
        final TextView txtCategory, txtTitle, txtDescription, txtStage, txtTeam, txtYear, txtOwner;

        ProjectViewHolder(@NonNull View itemView) {
            super(itemView);
            iconBox = itemView.findViewById(R.id.iconBox);
            icon = itemView.findViewById(R.id.imgCategory);
            imgVisibility = itemView.findViewById(R.id.imgVisibility);
            imgAward = itemView.findViewById(R.id.imgAward);
            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtStage = itemView.findViewById(R.id.txtStage);
            txtTeam = itemView.findViewById(R.id.txtTeam);
            txtYear = itemView.findViewById(R.id.txtYear);
            txtOwner = itemView.findViewById(R.id.txtOwner);
        }

        void bind(ProjectModel project) {
            Context context = itemView.getContext();
            int color = ContextCompat.getColor(context, CategoryStyle.colorRes(project.getCategory()));
            int soft = ContextCompat.getColor(context, CategoryStyle.softColorRes(project.getCategory()));

            // Category color + icon
            iconBox.setBackgroundTintList(ColorStateList.valueOf(soft));
            icon.setImageResource(CategoryStyle.iconRes(project.getCategory()));
            icon.setImageTintList(ColorStateList.valueOf(color));
            txtCategory.setText(project.getCategory());
            txtCategory.setTextColor(color);

            txtTitle.setText(project.getTitle());
            txtDescription.setText(project.getDescription());

            // Meta pills
            txtStage.setText(project.getStage());
            txtStage.setBackgroundTintList(ColorStateList.valueOf(soft));
            txtStage.setTextColor(color);
            txtTeam.setText(context.getString(R.string.team_of, project.getTeamSize()));
            txtYear.setText(String.valueOf(project.getYear()));
            txtOwner.setText(context.getString(R.string.by_owner, project.getOwnerName()));

            imgAward.setVisibility(project.isWonCompetition() ? View.VISIBLE : View.GONE);

            if (showVisibility) {
                imgVisibility.setVisibility(View.VISIBLE);
                imgVisibility.setImageResource(project.isPublicProject() ? R.drawable.ic_public : R.drawable.ic_lock);
                imgVisibility.setContentDescription(context.getString(
                        project.isPublicProject() ? R.string.public_label : R.string.private_label));
            } else {
                imgVisibility.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onProjectClick(project));
        }
    }
}
