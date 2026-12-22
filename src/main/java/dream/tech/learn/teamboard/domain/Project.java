package dream.tech.learn.teamboard.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A project groups issues. Its key (e.g. TB) prefixes every issue key and never changes.
 * The Java field is projectKey rather than key because KEY is a reserved word in JPQL.
 */
@Entity
@Table(name = "project")
public class Project implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Key is required")
    @Pattern(regexp = "[A-Z]{2,10}", message = "Key must be 2–10 uppercase letters, e.g. TB")
    @Column(name = "project_key", nullable = false, unique = true, updatable = false, length = 10)
    private String projectKey;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name can be at most 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 2000, message = "Description can be at most 2,000 characters")
    @Column(length = 2000)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean archived;

    /** Number the next issue in this project will get. Read and incremented under a row lock. */
    @Column(name = "next_issue_number", nullable = false)
    private int nextIssueNumber = 1;

    @OneToMany(mappedBy = "project")
    private List<Issue> issues = new ArrayList<>();

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    /** Returns the number for a new issue and advances the counter. Call only while holding a lock on this row. */
    public int takeNextIssueNumber() {
        return nextIssueNumber++;
    }

    public Long getId() { return id; }

    public String getProjectKey() { return projectKey; }
    public void setProjectKey(String projectKey) { this.projectKey = projectKey; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Instant getCreatedAt() { return createdAt; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }

    public int getNextIssueNumber() { return nextIssueNumber; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Project other && id != null && id.equals(other.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Project[" + id + ", " + projectKey + "]";
    }
}
