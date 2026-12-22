package dream.tech.learn.teamboard.service;

import dream.tech.learn.teamboard.domain.Issue;
import dream.tech.learn.teamboard.domain.IssueKey;
import dream.tech.learn.teamboard.domain.IssueStatus;
import dream.tech.learn.teamboard.domain.Project;
import dream.tech.learn.teamboard.domain.User;
import dream.tech.learn.teamboard.repository.IssueRepository;
import jakarta.data.exceptions.OptimisticLockingFailureException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class IssueService {

    @Inject
    IssueRepository issues;

    @PersistenceContext(unitName = "teamboard")
    EntityManager em;

    public Optional<Issue> find(IssueKey key) {
        return issues.findByKey(key.projectKey(), key.number());
    }

    public List<Issue> issuesOf(String projectKey) {
        return issues.findByProject(projectKey);
    }

    /**
     * ISS-1: gives the issue the next number in its project, status OPEN and the reporter.
     *
     * The project row is locked (SELECT ... FOR UPDATE) while its counter is read and incremented,
     * so two people creating issues at the same moment cannot get the same number. Jakarta Data 1.0
     * has no lock modes, so this step uses the EntityManager directly.
     */
    @Transactional
    public Issue create(String projectKey, Issue issue, User reporter) {
        Project project = em.createQuery("select p from Project p where p.projectKey = :key", Project.class)
                            .setParameter("key", projectKey)
                            .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                            .getResultStream()
                            .findFirst()
                            .orElseThrow(() -> new UnknownProjectException(projectKey));

        issue.setProject(project);
        issue.setNumber(project.takeNextIssueNumber());
        issue.setStatus(IssueStatus.OPEN);
        issue.setReporter(em.getReference(User.class, reporter.getId()));
        if (issue.getAssignee() != null) {
            issue.setAssignee(em.getReference(User.class, issue.getAssignee().getId()));
        }
        em.persist(issue);
        return issue;
    }

    /**
     * ISS-3: saves an edited copy of an issue. If someone else saved it after this copy was loaded,
     * its @Version no longer matches and the update is refused.
     */
    @Transactional
    public Issue update(Issue issue) {
        try {
            return issues.update(issue);
        } catch (OptimisticLockingFailureException e) {
            throw new IssueChangedException(issue.getKey(), e);
        }
    }
}
