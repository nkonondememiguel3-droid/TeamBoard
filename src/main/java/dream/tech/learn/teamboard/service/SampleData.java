package dream.tech.learn.teamboard.service;

import dream.tech.learn.teamboard.domain.Issue;
import dream.tech.learn.teamboard.domain.IssuePriority;
import dream.tech.learn.teamboard.domain.IssueStatus;
import dream.tech.learn.teamboard.domain.IssueType;
import dream.tech.learn.teamboard.domain.Project;
import dream.tech.learn.teamboard.domain.Role;
import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.repository.ProjectRepository;
import dream.tech.learn.teamboard.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import jakarta.transaction.Transactional;

import java.time.LocalDate;

/** The local sample data. Every password is "changeme", stored as a PBKDF2 hash. carol is inactive. */
@ApplicationScoped
public class SampleData {

    @Inject
    UserRepository users;

    @Inject
    ProjectRepository projects;

    @Inject
    IssueService issueService;

    /** Jakarta Security's built-in PBKDF2 hasher, also used by the login in Phase 3. */
    @Inject
    Pbkdf2PasswordHash passwordHash;

    /** Returns true if data was inserted, false if the database already had users. */
    @Transactional
    public boolean insertIfEmpty() {
        if (users.countAll() > 0) {
            return false;
        }
        User admin = users.insert(user("admin", "Ada Admin", "admin@teamboard.local", Role.ADMIN));
        User alice = users.insert(user("alice", "Alice Martin", "alice@teamboard.local", Role.MEMBER));
        User bob = users.insert(user("bob", "Bob Nkem", "bob@teamboard.local", Role.MEMBER));
        User carol = user("carol", "Carol Former", "carol@teamboard.local", Role.MEMBER);
        carol.setActive(false); // a deactivated member: cannot sign in
        users.insert(carol);

        projects.insert(project("TB", "TeamBoard", "The issue tracker itself."));
        projects.insert(project("WEB", "Website", "The public marketing site."));

        LocalDate today = LocalDate.now();
        issue("TB", admin, alice, "Set up continuous integration", IssueType.TASK, IssuePriority.HIGH, today.plusDays(7), IssueStatus.IN_PROGRESS);
        issue("TB", alice, bob, "Login page shows a stack trace on wrong password", IssueType.BUG, IssuePriority.CRITICAL, today.minusDays(2), IssueStatus.OPEN);
        issue("TB", bob, null, "Board view with one column per status", IssueType.FEATURE, IssuePriority.MEDIUM, null, IssueStatus.OPEN);
        issue("TB", admin, admin, "Write the project README", IssueType.TASK, IssuePriority.LOW, null, IssueStatus.DONE);
        issue("WEB", alice, alice, "Update the pricing page", IssueType.TASK, IssuePriority.MEDIUM, today.plusDays(14), IssueStatus.IN_REVIEW);
        issue("WEB", bob, null, "Footer links are broken on mobile", IssueType.BUG, IssuePriority.HIGH, today.minusDays(5), IssueStatus.OPEN);
        return true;
    }

    private User user(String username, String displayName, String email, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setDisplayName(displayName);
        u.setEmail(email);
        u.setRole(role);
        u.setPasswordHash(passwordHash.generate("changeme".toCharArray()));
        return u;
    }

    private Project project(String key, String name, String description) {
        Project p = new Project();
        p.setProjectKey(key);
        p.setName(name);
        p.setDescription(description);
        return p;
    }

    private void issue(String projectKey, User reporter, User assignee, String title, IssueType type,
                       IssuePriority priority, LocalDate dueDate, IssueStatus status) {
        Issue i = new Issue();
        i.setTitle(title);
        i.setType(type);
        i.setPriority(priority);
        i.setDueDate(dueDate);
        i.setAssignee(assignee);
        Issue created = issueService.create(projectKey, i, reporter);
        created.setStatus(status);
    }
}
