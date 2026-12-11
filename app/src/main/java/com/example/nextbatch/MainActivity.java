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

public class MainActivity extends BaseActivity {
    private static final String KEY_TAB = "selected_tab";

    private BottomNavigationView bottomNav;
    private ExtendedFloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            return insets;
        });

        bottomNav = findViewById(R.id.bottomNav);
        fabAdd = findViewById(R.id.fabAdd);

        fabAdd.setOnClickListener(v -> openAddProject());

        bottomNav.setOnItemSelectedListener(item -> {
            showTab(item.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_explore);
        } else {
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

    private void updateFab(int itemId) {
        fabAdd.setVisibility(itemId == R.id.nav_profile ? View.GONE : View.VISIBLE);
    }

    public void openAddProject() {
        startActivity(new Intent(this, AddEditProjectActivity.class));
    }

    public void selectTab(int itemId) {
        bottomNav.setSelectedItemId(itemId);
    }
}
