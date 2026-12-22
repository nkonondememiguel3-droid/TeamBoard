package dream.tech.learn.teamboard.service;

import dream.tech.learn.teamboard.domain.IssueStatus;
import dream.tech.learn.teamboard.domain.Project;
import dream.tech.learn.teamboard.repository.ProjectRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProjectService {

    @Inject
    ProjectRepository projects;

    @PersistenceContext(unitName = "teamboard")
    EntityManager em;

    /**
     * PROJ-1: active projects with their open-issue counts, in a single query.
     * This one uses the EntityManager because it needs a JPQL constructor expression with a
     * grouped count, which is beyond what Jakarta Data 1.0 repositories describe portably.
     */
    public List<ProjectSummary> activeProjectSummaries() {
        return em.createQuery("""
                        select new dream.tech.learn.teamboard.service.ProjectSummary(
                               p.id, p.projectKey, p.name, p.description, count(i))
                          from Project p
                          left join p.issues i on i.status <> :done
                         where p.archived = false
                         group by p.id, p.projectKey, p.name, p.description
                         order by p.name
                        """, ProjectSummary.class)
                 .setParameter("done", IssueStatus.DONE)
                 .getResultList();
    }

    public List<Project> allProjects() {
        return projects.findAllOrderedByKey();
    }

    public Optional<Project> findByKey(String key) {
        return key == null ? Optional.empty() : projects.findByKey(key);
    }

    /** PROJ-2. The database's unique constraint on the key is the final guard against a race. */
    @Transactional
    public Project create(Project project) {
        if (projects.findByKey(project.getProjectKey()).isPresent()) {
            throw new ProjectKeyTakenException(project.getProjectKey());
        }
        return projects.insert(project);
    }
}
