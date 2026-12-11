package com.example.nextbatch;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.example.nextbatch.model.UserModel;
import com.example.nextbatch.util.FirebaseErrors;
import com.example.nextbatch.util.Prefs;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Registration form. This screen contains every component the project brief asks for:
 * text input, password input, Spinner, RadioButton, CheckBox, SeekBar and Button.
 */
public class RegisterActivity extends BaseActivity {

    private TextInputLayout layoutName, layoutEmail, layoutPassword, layoutConfirm;
    private TextInputEditText inputName, inputEmail, inputPassword, inputConfirm;
    private Spinner spinnerProgram;
    private TextView txtProgramError, txtSemesterLabel, txtSemesterValue;
    private RadioGroup radioRole;
    private SeekBar seekSemester;
    private CheckBox checkTerms;
    private Button btnRegister;
    private LinearProgressIndicator progress;

    private final FirestoreRepository repository = new FirestoreRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        applySystemBarPadding(findViewById(R.id.main));

        bindViews();
        setupTopBar();
        setupSpinner();
        setupRoleAndSemester();

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.btnGoLogin).setOnClickListener(v -> finish());
    }

    private void bindViews() {
        layoutName = findViewById(R.id.layoutName);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        inputName = findViewById(R.id.inputName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        inputConfirm = findViewById(R.id.inputConfirm);
        spinnerProgram = findViewById(R.id.spinnerProgram);
        txtProgramError = findViewById(R.id.txtProgramError);
        radioRole = findViewById(R.id.radioRole);
        txtSemesterLabel = findViewById(R.id.txtSemesterLabel);
        txtSemesterValue = findViewById(R.id.txtSemesterValue);
        seekSemester = findViewById(R.id.seekSemester);
        checkTerms = findViewById(R.id.checkTerms);
        btnRegister = findViewById(R.id.btnRegister);
        progress = findViewById(R.id.progress);
    }

    private void setupTopBar() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    private void setupSpinner() {
        String[] programs = getResources().getStringArray(R.array.study_programs);
        spinnerProgram.setAdapter(new HintSpinnerAdapter(this, programs));
        spinnerProgram.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) txtProgramError.setVisibility(View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupRoleAndSemester() {
        // SeekBar progress is 0..13, shown to the user as semester 1..14
        updateSemesterLabel(seekSemester.getProgress());
        seekSemester.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateSemesterLabel(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // Alumni have finished studying, so the label changes to "Last semester taken"
        radioRole.setOnCheckedChangeListener((group, checkedId) ->
                txtSemesterLabel.setText(checkedId == R.id.radioAlumni
                        ? R.string.last_semester : R.string.current_semester));
    }

    private void updateSemesterLabel(int progress) {
        txtSemesterValue.setText(getString(R.string.semester_value, progress + 1));
    }

    private void attemptRegister() {
        String name = text(inputName);
        String email = text(inputEmail);
        String password = text(inputPassword);
        String confirm = text(inputConfirm);

        layoutName.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirm.setError(null);
        txtProgramError.setVisibility(View.GONE);

        boolean valid = true;
        if (name.length() < 3) {
            layoutName.setError(getString(R.string.error_name));
            valid = false;
        }
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError(getString(R.string.error_email));
            valid = false;
        } else if (!isPresUnivEmail(email)) {
            // Only President University students and staff can join the archive
            layoutEmail.setError(getString(R.string.error_campus_email));
            valid = false;
        }
        if (password.length() < 6) {
            layoutPassword.setError(getString(R.string.error_password));
            valid = false;
        }
        if (!password.equals(confirm)) {
            layoutConfirm.setError(getString(R.string.error_confirm));
            valid = false;
        }
        if (spinnerProgram.getSelectedItemPosition() == 0) {
            txtProgramError.setVisibility(View.VISIBLE);
            valid = false;
        }
        if (radioRole.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, R.string.error_role, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!checkTerms.isChecked()) {
            Toast.makeText(this, R.string.error_terms, Toast.LENGTH_SHORT).show();
            valid = false;
        }
        if (!valid) return;

        String program = (String) spinnerProgram.getSelectedItem();
        String role = getString(radioRole.getCheckedRadioButtonId() == R.id.radioAlumni
                ? R.string.role_alumni : R.string.role_student);
        int semester = seekSemester.getProgress() + 1;
        UserModel user = new UserModel(name, email, program, role, semester);

        setLoading(true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> saveProfile(result.getUser(), user))
                .addOnFailureListener(this::showError);
    }

    /** After the account is created, store the profile in Firestore at users/{uid}. */
    private void saveProfile(FirebaseUser firebaseUser, UserModel user) {
        if (firebaseUser == null) {
            setLoading(false);
            return;
        }
        repository.saveUser(firebaseUser.getUid(), user)
                .addOnSuccessListener(unused -> {
                    Prefs.setUserName(this, user.getName());
                    Toast.makeText(this, getString(R.string.welcome_user, user.getName()),
                            Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .addOnFailureListener(this::showError);
    }

    private void showError(Exception e) {
        setLoading(false);
        Toast.makeText(this, FirebaseErrors.message(this, e), Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }

    /** True for ...@president.ac.id and ...@student.president.ac.id addresses. */
    private static boolean isPresUnivEmail(String email) {
        String e = email.toLowerCase();
        return e.endsWith("@president.ac.id") || e.endsWith(".president.ac.id");
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
