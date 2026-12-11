package com.example.nextbatch.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nextbatch.ProjectDetailActivity;
import com.example.nextbatch.R;
import com.example.nextbatch.adapter.ProjectAdapter;
import com.example.nextbatch.data.FirestoreRepository;
import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.util.CategoryStyle;
import com.example.nextbatch.util.FirebaseErrors;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class ExploreFragment extends Fragment {
    private static final String TAG = "ExploreFragment";

    private final FirestoreRepository repository = new FirestoreRepository();
    private ListenerRegistration registration;

    private final List<ProjectModel> allProjects = new ArrayList<>();
    private ProjectAdapter adapter;
    private String selectedCategory = null;
    private String searchQuery = "";
    private boolean loaded = false;

    private TextView txtCount;
    private View progress, emptyState;
    private TextView txtEmptyTitle, txtEmptyBody;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_explore, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        txtCount = view.findViewById(R.id.txtCount);
        progress = view.findViewById(R.id.progress);
        emptyState = view.findViewById(R.id.emptyState);
        txtEmptyTitle = emptyState.findViewById(R.id.txtEmptyTitle);
        txtEmptyBody = emptyState.findViewById(R.id.txtEmptyBody);

        RecyclerView recycler = view.findViewById(R.id.recyclerProjects);
        adapter = new ProjectAdapter(false, this::openDetail);
        recycler.setAdapter(adapter);

        setupChips(view.findViewById(R.id.chipGroupCategory));

        TextInputEditText inputSearch = view.findViewById(R.id.inputSearch);
        inputSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupChips(ChipGroup group) {
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        Chip all = (Chip) inflater.inflate(R.layout.item_chip_filter, group, false);
        all.setText(R.string.category_all);
        all.setId(View.generateViewId());
        group.addView(all);
        all.setChecked(true);

        for (String category : CategoryStyle.ALL) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_chip_filter, group, false);
            chip.setText(category);
            chip.setTag(category);
            chip.setId(View.generateViewId());
            group.addView(chip);
        }

        group.setOnCheckedStateChangeListener((chipGroup, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip checked = chipGroup.findViewById(checkedIds.get(0));
            selectedCategory = (String) checked.getTag();
            applyFilter();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: listening to public projects");
        registration = repository.listenPublicProjects(new FirestoreRepository.DataListener<List<ProjectModel>>() {
            @Override
            public void onData(List<ProjectModel> data) {
                loaded = true;
                allProjects.clear();
                allProjects.addAll(data);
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
        List<ProjectModel> filtered = new ArrayList<>();
        for (ProjectModel p : allProjects) {
            boolean categoryOk = selectedCategory == null || selectedCategory.equals(p.getCategory());
            if (categoryOk && p.matches(searchQuery)) filtered.add(p);
        }
        adapter.setProjects(filtered);

        progress.setVisibility(loaded ? View.GONE : View.VISIBLE);
        txtCount.setText(getResources().getQuantityString(R.plurals.project_count, filtered.size(), filtered.size()));
        txtCount.setVisibility(loaded ? View.VISIBLE : View.INVISIBLE);

        boolean empty = loaded && filtered.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) {
            boolean filtering = selectedCategory != null || !searchQuery.isEmpty();
            txtEmptyTitle.setText(filtering ? R.string.empty_search_title : R.string.empty_explore_title);
            txtEmptyBody.setText(filtering ? R.string.empty_search_body : R.string.empty_explore_body);
        }
    }

    private void openDetail(ProjectModel project) {
        Intent intent = new Intent(requireContext(), ProjectDetailActivity.class);
        intent.putExtra(ProjectDetailActivity.EXTRA_PROJECT_ID, project.getId());
        startActivity(intent);
    }
}
