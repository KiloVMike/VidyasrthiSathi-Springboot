package com.krishna.vidyarthisathi.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "classroom_sync_logs")
public class ClassroomSyncLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "synced_at", nullable = false)
    private LocalDateTime syncedAt;

    @Column(nullable = false)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "courses_found")
    private int coursesFound;

    @Column(name = "assignments_synced")
    private int assignmentsSynced;

    @PrePersist
    protected void onCreate() {
        syncedAt = LocalDateTime.now();
    }

    public ClassroomSyncLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LocalDateTime getSyncedAt() { return syncedAt; }
    public void setSyncedAt(LocalDateTime syncedAt) { this.syncedAt = syncedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public int getCoursesFound() { return coursesFound; }
    public void setCoursesFound(int coursesFound) { this.coursesFound = coursesFound; }
    public int getAssignmentsSynced() { return assignmentsSynced; }
    public void setAssignmentsSynced(int assignmentsSynced) { this.assignmentsSynced = assignmentsSynced; }
}
