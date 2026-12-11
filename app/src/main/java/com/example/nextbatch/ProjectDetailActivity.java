package com.example.nextbatch;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.nextbatch.data.FirestoreRepository;
import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.util.CategoryStyle;
import com.example.nextbatch.util.FirebaseErrors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

public class ProjectDetailActivity extends BaseActivity {
    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    private final FirestoreRepository repository = new FirestoreRepository();
    private ListenerRegistration registration;
    private String projectId;
    private ProjectModel project;

    private View content, progress, rowCourse;
    private TextView txtCategory, txtAward, txtTitle, txtOwner, txtYearBig,
            txtStage, txtTeam, txtCourse, txtVisibility, txtDescription;
    private Button btnEdit, btnDelete, btnOpenLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT));
        setContentView(R.layout.activity_project_detail);

        projectId = getIntent().getStringExtra(EXTRA_PROJECT_ID);
        if (projectId == null) {
            finish();
            return;
        }

        bindViews();
        applyInsets();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnShare).setOnClickListener(v -> shareProject());
        btnOpenLink.setOnClickListener(v -> openLink());
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditProjectActivity.class);
            intent.putExtra(AddEditProjectActivity.EXTRA_PROJECT_ID, projectId);
            startActivity(intent);
        });
        btnDelete.setOnClickListener(v -> confirmDelete());

        content.setVisibility(View.INVISIBLE);
    }

    private void bindViews() {
        content = findViewById(R.id.content);
        progress = findViewById(R.id.progress);
        rowCourse = findViewById(R.id.rowCourse);
        txtCategory = findViewById(R.id.txtCategory);
        txtAward = findViewById(R.id.txtAward);
        txtTitle = findViewById(R.id.txtTitle);
        txtOwner = findViewById(R.id.txtOwner);
        txtYearBig = findViewById(R.id.txtYearBig);
        txtStage = findViewById(R.id.txtStage);
        txtTeam = findViewById(R.id.txtTeam);
        txtCourse = findViewById(R.id.txtCourse);
        txtVisibility = findViewById(R.id.txtVisibility);
        txtDescription = findViewById(R.id.txtDescription);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnOpenLink = findViewById(R.id.btnOpenLink);
    }

    private void applyInsets() {
        View heroBar = findViewById(R.id.heroBar);
        View actionBar = findViewById(R.id.actionBar);
        int heroBarTop = heroBar.getPaddingTop();
        int actionBottom = actionBar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            heroBar.setPadding(heroBar.getPaddingLeft(), heroBarTop + bars.top, heroBar.getPaddingRight(), 0);
            actionBar.setPadding(actionBar.getPaddingLeft(), actionBar.getPaddingTop(),
                    actionBar.getPaddingRight(), actionBottom + bars.bottom);
            v.setPadding(bars.left, 0, bars.right, 0);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (projectId == null) return;
        registration = repository.listenProject(projectId, new FirestoreRepository.DataListener<ProjectModel>() {
            @Override
            public void onData(ProjectModel data) {
                if (data == null) {
                    finish();
                    return;
                }
                project = data;
                showProject(data);
            }

            @Override
            public void onError(Exception e) {
                progress.setVisibility(View.GONE);
                Toast.makeText(ProjectDetailActivity.this,
                        FirebaseErrors.message(ProjectDetailActivity.this, e), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onStop() {
        if (registration != null) registration.remove();
        super.onStop();
    }

    private void showProject(ProjectModel p) {
        progress.setVisibility(View.GONE);
        content.setVisibility(View.VISIBLE);

        txtCategory.setText(p.getCategory());
        txtCategory.setTextColor(ContextCompat.getColor(this, CategoryStyle.colorRes(p.getCategory())));
        txtCategory.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
        txtAward.setVisibility(p.isWonCompetition() ? View.VISIBLE : View.GONE);

        txtTitle.setText(p.getTitle());
        txtOwner.setText(getString(R.string.by_owner, p.getOwnerName()));
        txtYearBig.setText(getString(R.string.year_short, p.getYear() % 100));

        txtStage.setText(p.getStage());
        txtTeam.setText(getString(R.string.team_size_value, p.getTeamSize()));
        rowCourse.setVisibility(TextUtils.isEmpty(p.getCourse()) ? View.GONE : View.VISIBLE);
        txtCourse.setText(p.getCourse());
        txtVisibility.setText(p.isPublicProject() ? R.string.public_label : R.string.private_label);
        txtDescription.setText(p.getDescription());

        boolean hasLink = !TextUtils.isEmpty(p.getLink());
        btnOpenLink.setEnabled(hasLink);
        btnOpenLink.setText(hasLink ? R.string.open_link : R.string.no_link);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean isOwner = user != null && user.getUid().equals(p.getOwnerUid());
        btnEdit.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        btnDelete.setVisibility(isOwner ? View.VISIBLE : View.GONE);
    }

    private void openLink() {
        if (project == null || TextUtils.isEmpty(project.getLink())) return;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(project.getLink()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app_for_link, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareProject() {
        if (project == null) return;
        String link = project.getLink() == null ? "" : project.getLink();
        String text = getString(R.string.share_text, project.getTitle(), project.getCategory(),
                project.getOwnerName(), link).trim();
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, project.getTitle());
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }

    private void confirmDelete() {
        if (project == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_body, project.getTitle()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (registration != null) registration.remove();
                    repository.deleteProject(projectId)
                            .addOnFailureListener(e -> Log.e(LIFECYCLE_TAG, "Delete failed", e));
                    Toast.makeText(this, R.string.deleted_project, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}
