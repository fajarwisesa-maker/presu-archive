package com.example.nextbatch;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.nextbatch.fragment.ExploreFragment;
import com.example.nextbatch.fragment.MyProjectsFragment;
import com.example.nextbatch.fragment.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Home screen. Holds the bottom navigation and swaps three Fragments in the
 * FragmentContainerView with FragmentManager transactions (Week 3).
 */
public class MainActivity extends BaseActivity {

    private static final String KEY_TAB = "selected_tab";

    private BottomNavigationView bottomNav;
    private ExtendedFloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Not logged in (e.g. session expired) -> back to Login
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        // Pad only the top/sides; the BottomNavigationView handles the bottom inset itself.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        bottomNav = findViewById(R.id.bottomNav);
        fabAdd = findViewById(R.id.fabAdd);

        // Explicit Intent to the form for a new project
        fabAdd.setOnClickListener(v -> openAddProject());

        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_explore);
        } else {
            // After rotation the FragmentManager restores the fragment itself; only fix the FAB.
            updateFab(savedInstanceState.getInt(KEY_TAB, R.id.nav_explore));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (bottomNav != null) outState.putInt(KEY_TAB, bottomNav.getSelectedItemId());
    }

    private void showTab(int itemId) {
        Class<? extends Fragment> fragment;
        if (itemId == R.id.nav_mine) {
            fragment = MyProjectsFragment.class;
        } else if (itemId == R.id.nav_profile) {
            fragment = ProfileFragment.class;
        } else {
            fragment = ExploreFragment.class;
        }

        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment, null)
                .setReorderingAllowed(true)
                .commit();
        updateFab(itemId);
    }

    /** The "New project" button is not needed on the Profile tab. */
    private void updateFab(int itemId) {
        fabAdd.setVisibility(itemId == R.id.nav_profile ? View.GONE : View.VISIBLE);
    }

    public void openAddProject() {
        startActivity(new Intent(this, AddEditProjectActivity.class));
    }

    /** Lets a fragment switch tabs (e.g. the empty state's "Add" button). */
    public void selectTab(int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }
}
