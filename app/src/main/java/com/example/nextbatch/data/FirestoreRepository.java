package com.example.nextbatch.data;

import com.example.nextbatch.model.ProjectModel;
import com.example.nextbatch.model.UserModel;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class FirestoreRepository {
    public static final String USERS = "users";
    public static final String PROJECTS = "projects";

    public interface DataListener<T> {
        void onData(T data);

        void onError(Exception e);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public Task<Void> saveUser(String uid, UserModel user) {
        return db.collection(USERS).document(uid).set(user);
    }

    public Task<DocumentSnapshot> getUser(String uid) {
        return db.collection(USERS).document(uid).get();
    }

    public ListenerRegistration listenUser(String uid, DataListener<UserModel> listener) {
        return db.collection(USERS).document(uid).addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                listener.onError(e);
            } else if (snapshot != null && snapshot.exists()) {
                listener.onData(snapshot.toObject(UserModel.class));
            }
        });
    }

    public Task<Void> addProject(ProjectModel project, String ownerUid, String ownerName) {
        Map<String, Object> data = project.toEditableMap();
        data.put("ownerUid", ownerUid);
        data.put("ownerName", ownerName);
        data.put("createdAt", FieldValue.serverTimestamp());

        DocumentReference ref = db.collection(PROJECTS).document();
        return ref.set(data);
    }

    public Task<Void> updateProject(String projectId, ProjectModel project) {
        return db.collection(PROJECTS).document(projectId).update(project.toEditableMap());
    }

    public Task<Void> deleteProject(String projectId) {
        return db.collection(PROJECTS).document(projectId).delete();
    }

    public Task<DocumentSnapshot> getProject(String projectId) {
        return db.collection(PROJECTS).document(projectId).get();
    }

    public ListenerRegistration listenProject(String projectId, DataListener<ProjectModel> listener) {
        return db.collection(PROJECTS).document(projectId).addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                listener.onError(e);
            } else if (snapshot != null) {
                listener.onData(snapshot.exists() ? snapshot.toObject(ProjectModel.class) : null);
            }
        });
    }

    public ListenerRegistration listenPublicProjects(DataListener<List<ProjectModel>> listener) {
        return db.collection(PROJECTS)
                .whereEqualTo("publicProject", true)
                .addSnapshotListener((snapshot, e) -> deliver(snapshot, e, listener));
    }

    public ListenerRegistration listenMyProjects(String uid, DataListener<List<ProjectModel>> listener) {
        return db.collection(PROJECTS)
                .whereEqualTo("ownerUid", uid)
                .addSnapshotListener((snapshot, e) -> deliver(snapshot, e, listener));
    }

    private void deliver(QuerySnapshot snapshot, Exception e, DataListener<List<ProjectModel>> listener) {
        if (e != null) {
            listener.onError(e);
            return;
        }
        List<ProjectModel> list = new ArrayList<>();
        if (snapshot != null) {
            list.addAll(snapshot.toObjects(ProjectModel.class));
        }
        Collections.sort(list, (a, b) -> {
            if (a.getYear() != b.getYear()) return Integer.compare(b.getYear(), a.getYear());
            return Long.compare(time(b.getCreatedAt()), time(a.getCreatedAt()));
        });
        listener.onData(list);
    }

    private static long time(Date date) {
        return date == null ? Long.MAX_VALUE : date.getTime();
    }
}
