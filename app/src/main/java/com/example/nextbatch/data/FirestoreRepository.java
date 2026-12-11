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

/**
 * Every Firestore read and write in the app goes through this class (Week 10).
 *
 * Collections:
 *   users/{uid}         -> UserModel
 *   projects/{autoId}   -> ProjectModel
 */
public class FirestoreRepository {

    public static final String USERS = "users";
    public static final String PROJECTS = "projects";

    /** Callback for live data. */
    public interface DataListener<T> {
        void onData(T data);

        void onError(Exception e);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // ---------- Users ----------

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

    // ---------- Projects: write ----------

    /** Creates a new project owned by the current user. */
    public Task<Void> addProject(ProjectModel project, String ownerUid, String ownerName) {
        Map<String, Object> data = project.toEditableMap();
        data.put("ownerUid", ownerUid);
        data.put("ownerName", ownerName);
        data.put("createdAt", FieldValue.serverTimestamp());
        // document() makes the new id on the phone, so no server round trip is needed.
        DocumentReference ref = db.collection(PROJECTS).document();
        return ref.set(data);
    }

    /** Updates only the editable fields, so the owner and createdAt never change. */
    public Task<Void> updateProject(String projectId, ProjectModel project) {
        return db.collection(PROJECTS).document(projectId).update(project.toEditableMap());
    }

    public Task<Void> deleteProject(String projectId) {
        return db.collection(PROJECTS).document(projectId).delete();
    }

    // ---------- Projects: read ----------

    public Task<DocumentSnapshot> getProject(String projectId) {
        return db.collection(PROJECTS).document(projectId).get();
    }

    /** Live updates for one project (detail screen). Sends null if it was deleted. */
    public ListenerRegistration listenProject(String projectId, DataListener<ProjectModel> listener) {
        return db.collection(PROJECTS).document(projectId).addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                listener.onError(e);
            } else if (snapshot != null) {
                listener.onData(snapshot.exists() ? snapshot.toObject(ProjectModel.class) : null);
            }
        });
    }

    /** Live list of every public project (Explore tab). */
    public ListenerRegistration listenPublicProjects(DataListener<List<ProjectModel>> listener) {
        return db.collection(PROJECTS)
                .whereEqualTo("publicProject", true)
                .addSnapshotListener((snapshot, e) -> deliver(snapshot, e, listener));
    }

    /** Live list of the user's own projects, public and private (My Projects + Profile). */
    public ListenerRegistration listenMyProjects(String uid, DataListener<List<ProjectModel>> listener) {
        return db.collection(PROJECTS)
                .whereEqualTo("ownerUid", uid)
                .addSnapshotListener((snapshot, e) -> deliver(snapshot, e, listener));
    }

    /**
     * Converts a query result into a list sorted newest first.
     * Sorting happens on the phone, so Firestore does not need a composite index.
     */
    private void deliver(QuerySnapshot snapshot, Exception e, DataListener<List<ProjectModel>> listener) {
        if (e != null) {
            listener.onError(e);
            return;
        }
        List<ProjectModel> list = new ArrayList<>();
        if (snapshot != null) {
            list.addAll(snapshot.toObjects(ProjectModel.class));
        }
        Collections.sort(list, (a, b) -> Long.compare(time(b.getCreatedAt()), time(a.getCreatedAt())));
        listener.onData(list);
    }

    /** A project saved a moment ago has no server time yet: treat it as the newest. */
    private static long time(Date date) {
        return date == null ? Long.MAX_VALUE : date.getTime();
    }
}
