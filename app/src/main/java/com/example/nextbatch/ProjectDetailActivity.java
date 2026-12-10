package com.example.nextbatch;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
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

/**
 * Shows one project. Receives the project id through an Intent extra (Week 2).
 * Uses implicit Intents to open the project link and to share the project.
 */
public class ProjectDetailActivity extends BaseActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    private final FirestoreRepository repository = new FirestoreRepository();
    private ListenerRegistration registration;
    private String projectId;
    private ProjectModel project;

    private View hero, content, progress;
    private ImageView imgCategory;
    private TextView txtCategory, txtTitle, txtMeta, txtVisibility, txtAward, txtDescription,
            labelCourse, txtCourse, txtNotes;
    private View tileStage, tileTeam, tileYear;
    private Button btnEdit, btnDelete, btnOpenLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // The colored hero goes behind the status bar, so use white status bar icons.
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
        hero = findViewById(R.id.hero);
        content = findViewById(R.id.content);
        progress = findViewById(R.id.progress);
        imgCategory = findViewById(R.id.imgCategory);
        txtCategory = findViewById(R.id.txtCategory);
        txtTitle = findViewById(R.id.txtTitle);
        txtMeta = findViewById(R.id.txtMeta);
        txtVisibility = findViewById(R.id.txtVisibility);
        txtAward = findViewById(R.id.txtAward);
        txtDescription = findViewById(R.id.txtDescription);
        labelCourse = findViewById(R.id.labelCourse);
        txtCourse = findViewById(R.id.txtCourse);
        txtNotes = findViewById(R.id.txtNotes);
        tileStage = findViewById(R.id.tileStage);
        tileTeam = findViewById(R.id.tileTeam);
        tileYear = findViewById(R.id.tileYear);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnOpenLink = findViewById(R.id.btnOpenLink);
    }

    /** Hero reaches the top edge; only its buttons move down below the status bar. */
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

    // Live updates while visible: after editing, this screen refreshes by itself.
    @Override
    protected void onStart() {
        super.onStart();
        if (projectId == null) return;
        registration = repository.listenProject(projectId, new FirestoreRepository.DataListener<ProjectModel>() {
            @Override
            public void onData(ProjectModel data) {
                if (data == null) {
                    // Deleted (by us or elsewhere)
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

        int color = ContextCompat.getColor(this, CategoryStyle.colorRes(p.getCategory()));
        hero.setBackgroundTintList(ColorStateList.valueOf(color));
        imgCategory.setImageResource(CategoryStyle.iconRes(p.getCategory()));
        txtCategory.setText(p.getCategory());
        txtTitle.setText(p.getTitle());

        String when = p.getCourse() == null || p.getCourse().isEmpty()
                ? String.valueOf(p.getYear()) : p.getCourse();
        txtMeta.setText(getString(R.string.detail_meta, p.getOwnerName(), when));

        txtVisibility.setText(p.isPublicProject() ? R.string.public_label : R.string.private_label);
        txtAward.setVisibility(p.isWonCompetition() ? View.VISIBLE : View.GONE);

        setTile(tileStage, p.getStage(), getString(R.string.detail_stage));
        setTile(tileTeam, String.valueOf(p.getTeamSize()), getString(R.string.detail_team));
        setTile(tileYear, String.valueOf(p.getYear()), getString(R.string.detail_year));

        txtDescription.setText(p.getDescription());

        boolean hasCourse = !TextUtils.isEmpty(p.getCourse());
        labelCourse.setVisibility(hasCourse ? View.VISIBLE : View.GONE);
        txtCourse.setVisibility(hasCourse ? View.VISIBLE : View.GONE);
        txtCourse.setText(p.getCourse());

        txtNotes.setText(TextUtils.isEmpty(p.getNotes()) ? getString(R.string.detail_no_notes) : p.getNotes());

        btnOpenLink.setEnabled(!TextUtils.isEmpty(p.getLink()));
        btnOpenLink.setText(TextUtils.isEmpty(p.getLink()) ? R.string.no_link : R.string.open_link);

        // Only the owner may edit or delete
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean isOwner = user != null && user.getUid().equals(p.getOwnerUid());
        btnEdit.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        btnDelete.setVisibility(isOwner ? View.VISIBLE : View.GONE);
    }

    private void setTile(View tile, String value, String label) {
        ((TextView) tile.findViewById(R.id.txtStatValue)).setText(value);
        ((TextView) tile.findViewById(R.id.txtStatLabel)).setText(label);
    }

    /** Implicit Intent: let the phone choose the app (browser, Drive, Instagram...). */
    private void openLink() {
        if (project == null || TextUtils.isEmpty(project.getLink())) return;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(project.getLink()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_app_for_link, Toast.LENGTH_SHORT).show();
        }
    }

    /** Implicit Intent: share the project as text to WhatsApp, LINE, email, etc. */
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
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        repository.deleteProject(projectId)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this, R.string.deleted_project, Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .addOnFailureListener(e -> Toast.makeText(this,
                                        FirebaseErrors.message(this, e), Toast.LENGTH_LONG).show()))
                .show();
    }
}
