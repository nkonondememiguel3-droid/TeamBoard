package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.domain.Issue;
import dream.tech.learn.teamboard.domain.Project;
import dream.tech.learn.teamboard.service.IssueService;
import dream.tech.learn.teamboard.service.ProjectService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;

/**
 * /project.xhtml?key=TB: a project's issues. Filters, sorting and paging (FIND-1, FIND-2)
 * come in Phases 4 and 5.
 */
@Named
@RequestScoped
public class ProjectIssuesBean {

    @Inject
    ProjectService projectService;

    @Inject
    IssueService issueService;

    private String key;
    private Project project;
    private List<Issue> issues;

    /** Runs from f:viewAction after f:viewParam has set the key. */
    public void load() {
        project = projectService.findByKey(key).orElse(null);
        if (project == null) {
            FacesSupport.notFound();
            return;
        }
        issues = issueService.issuesOf(project.getProjectKey());
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public Project getProject() { return project; }

    public List<Issue> getIssues() { return issues; }
}
