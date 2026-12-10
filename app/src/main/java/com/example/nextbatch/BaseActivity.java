package com.example.nextbatch;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Parent of every Activity in NextBatch.
 * 1) Logs each lifecycle callback to Logcat (filter by tag "NextBatchLifecycle") - Week 2.
 * 2) Turns on edge-to-edge and pads the root view so content is not hidden
 *    behind the status bar or navigation bar (same code as the Empty Views Activity template).
 */
public abstract class BaseActivity extends AppCompatActivity {

    protected static final String LIFECYCLE_TAG = "NextBatchLifecycle";

    private String name() {
        return getClass().getSimpleName();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        Log.d(LIFECYCLE_TAG, name() + " onCreate");
    }

    /** Pads the given root view by the system bar sizes. */
    protected void applySystemBarPadding(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /**
     * For screens with a white bar pinned to the bottom: the root is padded at the top,
     * and the bottom bar itself grows under the navigation bar / keyboard, so its
     * white background reaches the screen edge.
     */
    protected void applySystemBarPadding(View root, View bottomBar) {
        int barBottom = bottomBar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            bottomBar.setPadding(bottomBar.getPaddingLeft(), bottomBar.getPaddingTop(),
                    bottomBar.getPaddingRight(), barBottom + Math.max(bars.bottom, ime.bottom));
            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(LIFECYCLE_TAG, name() + " onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(LIFECYCLE_TAG, name() + " onResume");
    }

    @Override
    protected void onPause() {
        Log.d(LIFECYCLE_TAG, name() + " onPause");
        super.onPause();
    }

    @Override
    protected void onStop() {
        Log.d(LIFECYCLE_TAG, name() + " onStop");
        super.onStop();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(LIFECYCLE_TAG, name() + " onRestart");
    }

    @Override
    protected void onDestroy() {
        Log.d(LIFECYCLE_TAG, name() + " onDestroy");
        super.onDestroy();
    }
}
