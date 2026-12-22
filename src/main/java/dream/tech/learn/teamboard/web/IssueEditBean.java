package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.domain.Issue;
import dream.tech.learn.teamboard.domain.IssueKey;
import dream.tech.learn.teamboard.domain.Project;
import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.security.CurrentUser;
import dream.tech.learn.teamboard.service.IssueChangedException;
import dream.tech.learn.teamboard.service.IssueService;
import dream.tech.learn.teamboard.service.ProjectService;
import dream.tech.learn.teamboard.service.UserService;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * ISS-1 and ISS-3: /issue-edit.xhtml?project=TB creates an issue, ?key=TB-13 edits one.
 *
 * The bean is @ViewScoped, so the Issue loaded on the first request is kept, with its @Version,
 * until the form is saved. If someone else saves the issue in between, the version no longer
 * matches and the save is refused.
 */
@Named
@ViewScoped
public class IssueEditBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    IssueService issueService;

    @Inject
    ProjectService projectService;

    @Inject
    UserService userService;

    @Inject
    CurrentUser currentUser;

    private String projectKey;
    private String key;

    private Issue issue;
    private Project project;
    private List<User> assignableUsers;

    /** Runs once, on the first GET (f:viewAction does not run on postbacks by default). */
    public void load() {
        if (key != null) {
            issue = IssueKey.parse(key).flatMap(issueService::find).orElse(null);
            project = issue == null ? null : issue.getProject();
        } else {
            project = projectService.findByKey(projectKey).filter(p -> !p.isArchived()).orElse(null);
            issue = project == null ? null : new Issue();
        }
        if (issue == null) {
            FacesSupport.notFound();
            return;
        }
        assignableUsers = new ArrayList<>(userService.activeUsers());
        // Keep a deactivated assignee selectable, or the menu would reject the current value.
        if (issue.getAssignee() != null && !assignableUsers.contains(issue.getAssignee())) {
            assignableUsers.add(issue.getAssignee());
        }
    }

    public String save() {
        if (isNewIssue()) {
            User reporter = currentUser.getUser();
            if (reporter == null) {
                FacesSupport.error("You must be signed in to create an issue.");
                return null;
            }
            Issue created = issueService.create(project.getProjectKey(), issue, reporter);
            FacesSupport.infoAfterRedirect("Issue " + created.getKey() + " created.");
            return "/issue?faces-redirect=true&key=" + created.getKey();
        }
        try {
            Issue saved = issueService.update(issue);
            FacesSupport.infoAfterRedirect("Issue " + saved.getKey() + " saved.");
            return "/issue?faces-redirect=true&key=" + saved.getKey();
        } catch (IssueChangedException e) {
            FacesSupport.error("This issue was changed by someone else. Reload to see their changes.");
            return null;
        }
    }

    public boolean isNewIssue() {
        return issue != null && issue.getId() == null;
    }

    public String getPageTitle() {
        return isNewIssue() ? "New issue in " + project.getName() : "Edit " + issue.getKey();
    }

    public String getProjectKey() { return projectKey; }
    public void setProjectKey(String projectKey) { this.projectKey = projectKey; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public Issue getIssue() { return issue; }

    public Project getProject() { return project; }

    public List<User> getAssignableUsers() { return assignableUsers; }
}
