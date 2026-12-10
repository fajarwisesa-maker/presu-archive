package com.example.nextbatch.fragment;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.nextbatch.LoginActivity;
import com.example.nextbatch.R;
import com.example.nextbatch.data.FirestoreRepository;
import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.model.UserModel;
import com.example.nextbatch.util.CategoryStyle;
import com.example.nextbatch.util.Prefs;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Profile tab: who you are, your project stats, and logout. */
public class ProfileFragment extends Fragment {

    private final FirestoreRepository repository = new FirestoreRepository();
    private ListenerRegistration userRegistration, projectsRegistration;

    private TextView txtInitials, txtName, txtEmail, txtProgram, txtRole, txtNoStats;
    private View tileTotal, tilePublic, tileAwards;
    private LinearLayout categoryContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        txtInitials = view.findViewById(R.id.txtInitials);
        txtName = view.findViewById(R.id.txtName);
        txtEmail = view.findViewById(R.id.txtEmail);
        txtProgram = view.findViewById(R.id.txtProgram);
        txtRole = view.findViewById(R.id.txtRole);
        txtNoStats = view.findViewById(R.id.txtNoStats);
        tileTotal = view.findViewById(R.id.tileTotal);
        tilePublic = view.findViewById(R.id.tilePublic);
        tileAwards = view.findViewById(R.id.tileAwards);
        categoryContainer = view.findViewById(R.id.categoryContainer);

        // Show cached values right away, Firestore fills in the rest
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        showName(Prefs.getUserName(requireContext()));
        txtEmail.setText(user != null ? user.getEmail() : "");
        setTile(tileTotal, 0, R.string.stat_total);
        setTile(tilePublic, 0, R.string.stat_public);
        setTile(tileAwards, 0, R.string.stat_awards);

        view.findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        userRegistration = repository.listenUser(user.getUid(), new FirestoreRepository.DataListener<UserModel>() {
            @Override
            public void onData(UserModel data) {
                if (!isAdded() || data == null) return;
                showName(data.getName());
                txtProgram.setText(data.getStudyProgram());
                txtRole.setText(getString(R.string.profile_role_semester, data.getRole(), data.getSemester()));
            }

            @Override
            public void onError(Exception e) {
            }
        });

        projectsRegistration = repository.listenMyProjects(user.getUid(), new FirestoreRepository.DataListener<List<ProjectModel>>() {
            @Override
            public void onData(List<ProjectModel> data) {
                if (isAdded()) showStats(data);
            }

            @Override
            public void onError(Exception e) {
            }
        });
    }

    @Override
    public void onStop() {
        if (userRegistration != null) userRegistration.remove();
        if (projectsRegistration != null) projectsRegistration.remove();
        super.onStop();
    }

    private void showName(String name) {
        if (name == null || name.isEmpty()) return;
        txtName.setText(name);
        txtInitials.setText(initials(name));
    }

    private void showStats(List<ProjectModel> projects) {
        int publicCount = 0, awards = 0;
        // Count per category, keeping the standard category order
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String c : CategoryStyle.ALL) counts.put(c, 0);
        for (ProjectModel p : projects) {
            if (p.isPublicProject()) publicCount++;
            if (p.isWonCompetition()) awards++;
            String key = counts.containsKey(p.getCategory()) ? p.getCategory() : CategoryStyle.OTHER;
            counts.put(key, counts.get(key) + 1);
        }
        setTile(tileTotal, projects.size(), R.string.stat_total);
        setTile(tilePublic, publicCount, R.string.stat_public);
        setTile(tileAwards, awards, R.string.stat_awards);

        categoryContainer.removeAllViews();
        txtNoStats.setVisibility(projects.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() == 0) continue;
            View row = inflater.inflate(R.layout.item_category_stat, categoryContainer, false);
            int color = ContextCompat.getColor(requireContext(), CategoryStyle.colorRes(entry.getKey()));
            int soft = ContextCompat.getColor(requireContext(), CategoryStyle.softColorRes(entry.getKey()));

            ImageView icon = row.findViewById(R.id.imgCategory);
            icon.setImageResource(CategoryStyle.iconRes(entry.getKey()));
            icon.setImageTintList(ColorStateList.valueOf(color));
            ((TextView) row.findViewById(R.id.txtCategory)).setText(entry.getKey());
            ((TextView) row.findViewById(R.id.txtCount)).setText(String.valueOf(entry.getValue()));

            LinearProgressIndicator bar = row.findViewById(R.id.bar);
            bar.setIndicatorColor(color);
            bar.setTrackColor(soft);
            bar.setProgress(entry.getValue() * 100 / projects.size());
            categoryContainer.addView(row);
        }
    }

    private void setTile(View tile, int value, int labelRes) {
        ((TextView) tile.findViewById(R.id.txtStatValue)).setText(String.valueOf(value));
        ((TextView) tile.findViewById(R.id.txtStatLabel)).setText(labelRes);
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout, (dialog, which) -> logout())
                .show();
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();
        Prefs.clearUser(requireContext());
        // Clear the back stack so Back cannot return into the app after logging out
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private static String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty()) sb.append(Character.toUpperCase(parts[i].charAt(0)));
        }
        return sb.toString();
    }
}
