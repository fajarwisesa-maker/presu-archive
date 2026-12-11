package com.example.nextbatch.model;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * One archived campus project. Stored in Firestore at projects/{id}.
 * IgnoreExtraProperties: older documents may still hold fields the app no longer uses.
 */
@IgnoreExtraProperties
public class ProjectModel {
    @DocumentId
    private String id;
    private String title;
    private String description;
    private String category;
    private String course;
    private int year;
    private String stage;          // "Idea", "Prototype" or "Finished"
    private int teamSize;          // 1 - 10
    private boolean publicProject; // shown in Explore when true
    private boolean wonCompetition;
    private String link;
    private String ownerUid;
    private String ownerName;
    @ServerTimestamp
    private Date createdAt;
    @ServerTimestamp
    private Date updatedAt;

    /** Required by Firestore's toObject(). */
    public ProjectModel() {
    }

    /**
     * The fields the owner can edit, as a Map for Firestore's set()/update().
     * Owner and createdAt are added only when the project is first created.
     */
    public Map<String, Object> toEditableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("description", description);
        map.put("category", category);
        map.put("course", course);
        map.put("year", year);
        map.put("stage", stage);
        map.put("teamSize", teamSize);
        map.put("publicProject", publicProject);
        map.put("wonCompetition", wonCompetition);
        map.put("link", link);
        map.put("updatedAt", FieldValue.serverTimestamp());
        return map;
    }

    /** True when the text matches the title, course, category or owner (used by search). */
    public boolean matches(String query) {
        if (query == null || query.isEmpty()) return true;
        String q = query.toLowerCase();
        return contains(title, q) || contains(course, q) || contains(ownerName, q)
                || contains(category, q) || contains(description, q);
    }

    private static boolean contains(String field, String q) {
        return field != null && field.toLowerCase().contains(q);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }

    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }

    public boolean isPublicProject() { return publicProject; }
    public void setPublicProject(boolean publicProject) { this.publicProject = publicProject; }

    public boolean isWonCompetition() { return wonCompetition; }
    public void setWonCompetition(boolean wonCompetition) { this.wonCompetition = wonCompetition; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }
}
