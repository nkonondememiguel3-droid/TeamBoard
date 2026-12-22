package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.service.ProjectService;
import dream.tech.learn.teamboard.service.ProjectSummary;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;

/** PROJ-1: /projects.xhtml. */
@Named
@RequestScoped
public class ProjectsBean {

    @Inject
    ProjectService projectService;

    private List<ProjectSummary> projects;

    public List<ProjectSummary> getProjects() {
        if (projects == null) {
            projects = projectService.activeProjectSummaries();
        }
        return projects;
    }
}
