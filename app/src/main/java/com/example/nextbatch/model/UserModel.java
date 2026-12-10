package com.example.nextbatch.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

/**
 * One registered student. Stored in Firestore at users/{uid}.
 * Firestore needs the empty constructor and getters/setters to convert documents to objects.
 */
public class UserModel {
    @DocumentId
    private String uid;
    private String name;
    private String email;
    private String studyProgram;
    private String role;      // "Student" or "Alumni"
    private int semester;     // 1 - 14
    @ServerTimestamp
    private Date createdAt;

    public UserModel() {
    }

    public UserModel(String name, String email, String studyProgram, String role, int semester) {
        this.name = name;
        this.email = email;
        this.studyProgram = studyProgram;
        this.role = role;
        this.semester = semester;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStudyProgram() { return studyProgram; }
    public void setStudyProgram(String studyProgram) { this.studyProgram = studyProgram; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
