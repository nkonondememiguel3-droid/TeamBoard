package dream.tech.learn.teamboard.domain;

import dream.tech.learn.teamboard.domain.validation.FutureOrTodayDate;
import dream.tech.learn.teamboard.domain.validation.OnCreate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/** A unit of work in a project, identified to people by its key, e.g. TB-13. */
@Entity
@Table(name = "issue",
       uniqueConstraints = @UniqueConstraint(name = "uk_issue_project_number",
                                             columnNames = {"project_id", "number"}))
public class Issue implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private Project project;

    @Column(nullable = false, updatable = false)
    private int number;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title can be at most 200 characters")
    @Column(nullable = false, length = 200)
    private String title;

    @Size(max = 10000, message = "Description can be at most 10,000 characters")
    @Column(length = 10000)
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssueStatus status = IssueStatus.OPEN;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssuePriority priority = IssuePriority.MEDIUM;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssueType type = IssueType.TASK;

    /**
     * Only checked in the OnCreate group: a new issue cannot be due in the past, but an existing
     * issue that is already overdue must still be editable.
     */
    @FutureOrTodayDate(groups = OnCreate.class)
    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    /** Optimistic lock: JPA increments it on every update and refuses to save a stale copy. */
    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false, updatable = false)
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    /** The issue's key, e.g. TB-13, or null before it is saved. */
    public String getKey() {
        return project == null || number == 0 ? null : project.getProjectKey() + "-" + number;
    }

    public boolean isOverdue() {
        return dueDate != null && status != IssueStatus.DONE && dueDate.isBefore(LocalDate.now());
    }

    /** Moving to DONE sets resolvedAt; moving away from DONE clears it (FLOW-1). */
    public void setStatus(IssueStatus newStatus) {
        Objects.requireNonNull(newStatus, "status");
        if (newStatus == IssueStatus.DONE && status != IssueStatus.DONE) {
            resolvedAt = Instant.now();
        } else if (newStatus != IssueStatus.DONE) {
            resolvedAt = null;
        }
        status = newStatus;
    }

    public Long getId() { return id; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public IssueStatus getStatus() { return status; }

    public IssuePriority getPriority() { return priority; }
    public void setPriority(IssuePriority priority) { this.priority = priority; }

    public IssueType getType() { return type; }
    public void setType(IssueType type) { this.type = type; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getResolvedAt() { return resolvedAt; }

    public long getVersion() { return version; }

    public User getReporter() { return reporter; }
    public void setReporter(User reporter) { this.reporter = reporter; }

    public User getAssignee() { return assignee; }
    public void setAssignee(User assignee) { this.assignee = assignee; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Issue other && id != null && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Issue[" + id + ", " + getKey() + "]";
    }
}
