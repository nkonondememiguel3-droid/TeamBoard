package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.domain.Project;
import dream.tech.learn.teamboard.service.ProjectKeyTakenException;
import dream.tech.learn.teamboard.service.ProjectService;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * PROJ-2: /admin/projects.xhtml. @ViewScoped keeps the half-filled form across postbacks,
 * for example when validation fails.
 */
@Named
@ViewScoped
public class AdminProjectsBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    ProjectService projectService;

    private Project newProject = new Project();
    private transient List<Project> projects;

    public String create() {
        try {
            Project created = projectService.create(newProject);
            FacesSupport.infoAfterRedirect("Project " + created.getProjectKey() + " created.");
            return "/admin/projects?faces-redirect=true";
        } catch (ProjectKeyTakenException e) {
            FacesSupport.fieldError("projectForm:key", "This key is already used by another project.");
            return null;
        }
    }

    public Project getNewProject() {
        return newProject;
    }

    public List<Project> getProjects() {
        if (projects == null) {
            projects = projectService.allProjects();
        }
        return projects;
    }
}
