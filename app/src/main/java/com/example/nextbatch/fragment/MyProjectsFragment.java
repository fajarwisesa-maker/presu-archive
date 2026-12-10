package com.example.nextbatch.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextbatch.MainActivity;
import com.example.nextbatch.ProjectDetailActivity;
import com.example.nextbatch.R;
import com.example.nextbatch.adapter.ProjectAdapter;
import com.example.nextbatch.data.FirestoreRepository;
import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.util.FirebaseErrors;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/** My Projects tab: the user's own archive, public and private. */
public class MyProjectsFragment extends Fragment {

    private static final String TAG = "MyProjectsFragment";

    private final FirestoreRepository repository = new FirestoreRepository();
    private ListenerRegistration registration;

    private final List<ProjectModel> myProjects = new ArrayList<>();
    private ProjectAdapter adapter;
    private int filterId = R.id.chipAll;
    private boolean loaded = false;

    private TextView txtSummary;
    private View progress, emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_projects, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        txtSummary = view.findViewById(R.id.txtSummary);
        progress = view.findViewById(R.id.progress);
        emptyState = view.findViewById(R.id.emptyState);

        ((TextView) emptyState.findViewById(R.id.txtEmptyTitle)).setText(R.string.empty_mine_title);
        ((TextView) emptyState.findViewById(R.id.txtEmptyBody)).setText(R.string.empty_mine_body);
        Button btnEmpty = emptyState.findViewById(R.id.btnEmptyAction);
        btnEmpty.setText(R.string.add_first_project);
        btnEmpty.setOnClickListener(v -> ((MainActivity) requireActivity()).openAddProject());

        RecyclerView recycler = view.findViewById(R.id.recyclerProjects);
        adapter = new ProjectAdapter(true, this::openDetail);
        recycler.setAdapter(adapter);

        ChipGroup chips = view.findViewById(R.id.chipGroupVisibility);
        chips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            filterId = checkedIds.get(0);
            applyFilter();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        Log.d(TAG, "onStart: listening to my projects");
        registration = repository.listenMyProjects(user.getUid(), new FirestoreRepository.DataListener<List<ProjectModel>>() {
            @Override
            public void onData(List<ProjectModel> data) {
                loaded = true;
                myProjects.clear();
                myProjects.addAll(data);
                applyFilter();
            }

            @Override
            public void onError(Exception e) {
                loaded = true;
                applyFilter();
                if (isAdded()) {
                    Toast.makeText(requireContext(), FirebaseErrors.message(requireContext(), e),
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    public void onStop() {
        Log.d(TAG, "onStop: listener removed");
        if (registration != null) registration.remove();
        super.onStop();
    }

    private void applyFilter() {
        if (adapter == null || !isAdded()) return;
        int publicCount = 0;
        List<ProjectModel> filtered = new ArrayList<>();
        for (ProjectModel p : myProjects) {
            if (p.isPublicProject()) publicCount++;
            if (filterId == R.id.chipPublic && !p.isPublicProject()) continue;
            if (filterId == R.id.chipPrivate && p.isPublicProject()) continue;
            filtered.add(p);
        }
        adapter.setProjects(filtered);

        int total = myProjects.size();
        txtSummary.setText(getString(R.string.mine_summary, total, publicCount, total - publicCount));
        progress.setVisibility(loaded ? View.GONE : View.VISIBLE);

        boolean empty = loaded && filtered.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        // The "Add my first project" button only makes sense when the archive is truly empty
        emptyState.findViewById(R.id.btnEmptyAction).setVisibility(total == 0 ? View.VISIBLE : View.GONE);
        if (empty && total > 0) {
            ((TextView) emptyState.findViewById(R.id.txtEmptyTitle)).setText(R.string.empty_search_title);
            ((TextView) emptyState.findViewById(R.id.txtEmptyBody)).setText(R.string.empty_search_body);
        } else if (empty) {
            ((TextView) emptyState.findViewById(R.id.txtEmptyTitle)).setText(R.string.empty_mine_title);
            ((TextView) emptyState.findViewById(R.id.txtEmptyBody)).setText(R.string.empty_mine_body);
        }
    }

    private void openDetail(ProjectModel project) {
        Intent intent = new Intent(requireContext(), ProjectDetailActivity.class);
        intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.getId());
        startActivity(intent);
    }
}
