package com.example.nextbatch;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import com.example.nextbatch.data.FirestoreRepository;
import com.example.nextbatch.model.UserModel;
import com.example.nextbatch.util.FirebaseErrors;
import com.example.nextbatch.util.Prefs;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** Email + password login with Firebase Authentication (Week 9). */
public class LoginActivity extends BaseActivity {

    private TextInputLayout layoutEmail, layoutPassword;
    private TextInputEditText inputEmail, inputPassword;
    private CheckBox checkRemember;
    private Button btnLogin;
    private LinearProgressIndicator progress;

    private FirebaseAuth auth;
    private final FirestoreRepository repository = new FirestoreRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        applySystemBarPadding(findViewById(R.id.main));

        auth = FirebaseAuth.getInstance();

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        checkRemember = findViewById(R.id.checkRemember);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.progress);

        // Restore the remembered email from SharedPreferences (Week 4)
        if (Prefs.isRememberEmail(this)) {
            checkRemember.setChecked(true);
            inputEmail.setText(Prefs.getRememberedEmail(this));
        }

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.btnGoRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = text(inputEmail);
        String password = text(inputPassword);

        layoutEmail.setError(null);
        layoutPassword.setError(null);

        boolean valid = true;
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError(getString(R.string.error_email));
            valid = false;
        }
        if (password.length() < 6) {
            layoutPassword.setError(getString(R.string.error_password));
            valid = false;
        }
        if (!valid) return;

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    Prefs.setRememberedEmail(this, checkRemember.isChecked(), email);
                    loadNameThenOpenMain(result.getUser());
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, FirebaseErrors.message(this, e), Toast.LENGTH_LONG).show();
                });
    }

    /** Caches the user's name (used as the owner name on new projects), then opens Main. */
    private void loadNameThenOpenMain(FirebaseUser user) {
        if (user == null) {
            setLoading(false);
            return;
        }
        repository.getUser(user.getUid())
                .addOnSuccessListener(doc -> {
                    UserModel profile = doc.toObject(UserModel.class);
                    if (profile != null && profile.getName() != null) {
                        Prefs.setUserName(this, profile.getName());
                    }
                    openMain();
                })
                .addOnFailureListener(e -> openMain());
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    private static String text(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }
}
