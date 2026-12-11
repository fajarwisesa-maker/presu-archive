package com.example.nextbatch;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends BaseActivity {
    private static final long DELAY_MS = 1200;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openNext = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_splash);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(openNext, DELAY_MS);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(openNext);
        super.onPause();
    }

    private void openNextScreen() {
        boolean loggedIn = FirebaseAuth.getInstance().getCurrentUser() != null;
        Class<?> next = loggedIn ? MainActivity.class : LoginActivity.class;
        startActivity(new Intent(this, next));
        finish();
    }
}
