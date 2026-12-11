package com.example.nextbatch;

import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.nextbatch.adapter.HintSpinnerAdapter;
import com.example.nextbatch.data.FirestoreRepository;
import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.util.FirebaseErrors;
import com.example.nextbatch.util.Prefs;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Calendar;

/**
 * Form to add a new project, or edit one when started with EXTRA_PROJECT_ID.
 */
public class AddEditProjectActivity extends BaseActivity {

    public static final String EXTRA_PROJECT_ID = "extra_project_id";

    private TextInputLayout layoutTitle, layoutDescription, layoutYear, layoutLink;
    private TextInputEditText inputTitle, inputDescription, inputCourse, inputYear, inputLink, inputNotes;
    private Spinner spinnerCategory;
    private HintSpinnerAdapter categoryAdapter;
    private TextView txtCategoryError, txtTeamValue;
    private RadioGroup radioStage;
    private SeekBar seekTeam;
    private CheckBox checkAward, checkPublic;
    private Button btnSave;
    private LinearProgressIndicator progress;

    private final FirestoreRepository repository = new FirestoreRepository();
    private String projectId; // null when adding

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_project);
        applySystemBarPadding(findViewById(R.id.main), findViewById(R.id.saveBar));

        bindViews();
        projectId = getIntent().getStringExtra(EXTRA_PROJECT_ID);
        boolean editing = projectId != null;

        ((TextView) findViewById(R.id.txtTopTitle)).setText(editing ? R.string.edit_title : R.string.add_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        categoryAdapter = new HintSpinnerAdapter(this, getResources().getStringArray(R.array.project_categories));
        spinnerCategory.setAdapter(categoryAdapter);
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) txtCategoryError.setVisibility(View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // SeekBar progress 0..9 means a team of 1..10 people
        updateTeamLabel(seekTeam.getProgress());
        seekTeam.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateTeamLabel(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnSave.setOnClickListener(v -> save());

        if (editing && savedInstanceState == null) {
            loadProject();
        } else if (!editing) {
            inputYear.setText(String.valueOf(currentYear()));
        }
    }

    private void bindViews() {
        layoutTitle = findViewById(R.id.layoutTitle);
        layoutDescription = findViewById(R.id.layoutDescription);
        layoutYear = findViewById(R.id.layoutYear);
        layoutLink = findViewById(R.id.layoutLink);
        inputTitle = findViewById(R.id.inputTitle);
        inputDescription = findViewById(R.id.inputDescription);
        inputCourse = findViewById(R.id.inputCourse);
        inputYear = findViewById(R.id.inputYear);
        inputLink = findViewById(R.id.inputLink);
        inputNotes = findViewById(R.id.inputNotes);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        txtCategoryError = findViewById(R.id.txtCategoryError);
        txtTeamValue = findViewById(R.id.txtTeamValue);
        radioStage = findViewById(R.id.radioStage);
        seekTeam = findViewById(R.id.seekTeam);
        checkAward = findViewById(R.id.checkAward);
        checkPublic = findViewById(R.id.checkPublic);
        btnSave = findViewById(R.id.btnSave);
        progress = findViewById(R.id.progress);
    }

    private void updateTeamLabel(int progress) {
        int people = progress + 1;
        txtTeamValue.setText(people == 1 ? getString(R.string.team_size_solo)
                : getString(R.string.team_size_value, people));
    }

    /** Edit mode: read the project once and fill the form. */
    private void loadProject() {
        setLoading(true);
        repository.getProject(projectId)
                .addOnSuccessListener(doc -> {
                    setLoading(false);
                    ProjectModel p = doc.toObject(ProjectModel.class);
                    if (p == null) {
                        Toast.makeText(this, R.string.project_not_found, Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    fillForm(p);
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, FirebaseErrors.message(this, e), Toast.LENGTH_LONG).show();
                });
    }

    private void fillForm(ProjectModel p) {
        inputTitle.setText(p.getTitle());
        inputDescription.setText(p.getDescription());
        spinnerCategory.setSelection(categoryAdapter.positionOf(p.getCategory()));
        inputCourse.setText(p.getCourse());
        inputYear.setText(p.getYear() > 0 ? String.valueOf(p.getYear()) : "");
        if (getString(R.string.stage_idea).equals(p.getStage())) radioStage.check(R.id.radioIdea);
        else if (getString(R.string.stage_prototype).equals(p.getStage())) radioStage.check(R.id.radioPrototype);
        else if (getString(R.string.stage_finished).equals(p.getStage())) radioStage.check(R.id.radioFinished);
        seekTeam.setProgress(Math.max(0, p.getTeamSize() - 1));
        checkAward.setChecked(p.isWonCompetition());
        checkPublic.setChecked(p.isPublicProject());
        inputLink.setText(p.getLink());
        inputNotes.setText(p.getNotes());
    }

    private void save() {
        ProjectModel project = readForm();
        if (project == null) return; // validation failed

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        // Firestore saves the change on the phone first and uploads it in the background.
        // We don't wait for the server, so saving is instant even on a slow or offline
        // connection; the lists show the new data right away through their listeners.
        // A rejected write (e.g. security rules) is only logged, because this screen is closed by then.
        if (projectId == null) {
            String ownerName = Prefs.getUserName(this);
            if (ownerName.isEmpty()) ownerName = user.getEmail();
            repository.addProject(project, user.getUid(), ownerName)
                    .addOnFailureListener(e -> Log.e(LIFECYCLE_TAG, "Add project failed", e));
            done(R.string.saved_project);
        } else {
            repository.updateProject(projectId, project)
                    .addOnFailureListener(e -> Log.e(LIFECYCLE_TAG, "Update project failed", e));
            done(R.string.updated_project);
        }
    }

    /** Validates every field. Returns null and shows errors when something is wrong. */
    private ProjectModel readForm() {
        layoutTitle.setError(null);
        layoutDescription.setError(null);
        layoutYear.setError(null);
        layoutLink.setError(null);
        txtCategoryError.setVisibility(View.GONE);

        String title = text(inputTitle);
        String description = text(inputDescription);
        String yearText = text(inputYear);
        String link = text(inputLink);
        int maxYear = currentYear() + 1;
        boolean valid = true;

        if (title.length() < 3) {
            layoutTitle.setError(getString(R.string.error_title));
            valid = false;
        }
        if (description.length() < 10) {
            layoutDescription.setError(getString(R.string.error_description));
            valid = false;
        }
        if (spinnerCategory.getSelectedItemPosition() == 0) {
            txtCategoryError.setVisibility(View.VISIBLE);
            valid = false;
        }
        int year = 0;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ignored) {
        }
        if (year < 2000 || year > maxYear) {
            layoutYear.setError(getString(R.string.error_year, maxYear));
            valid = false;
        }
        int stageId = radioStage.getCheckedRadioButtonId();
        if (stageId == -1) {
            Toast.makeText(this, R.string.error_stage, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!link.isEmpty()) {
            if (!link.startsWith("http://") && !link.startsWith("https://")) link = "https://" + link;
            if (!Patterns.WEB_URL.matcher(link).matches()) {
                layoutLink.setError(getString(R.string.error_link));
                valid = false;
            }
        }
        if (!valid) return null;

        ProjectModel p = new ProjectModel();
        p.setTitle(title);
        p.setDescription(description);
        p.setCategory((String) spinnerCategory.getSelectedItem());
        p.setCourse(text(inputCourse));
        p.setYear(year);
        p.setStage(stageId == R.id.radioIdea ? getString(R.string.stage_idea)
                : stageId == R.id.radioPrototype ? getString(R.string.stage_prototype)
                : getString(R.string.stage_finished));
        p.setTeamSize(seekTeam.getProgress() + 1);
        p.setWonCompetition(checkAward.isChecked());
        p.setPublicProject(checkPublic.isChecked());
        p.setLink(link);
        p.setNotes(text(inputNotes));
        return p;
    }

    private void done(int messageRes) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void showError(Exception e) {
        setLoading(false);
        Toast.makeText(this, FirebaseErrors.message(this, e), Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }

    private static int currentYear() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
