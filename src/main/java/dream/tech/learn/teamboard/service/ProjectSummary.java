package dream.tech.learn.teamboard.service;

/** One row of the projects list (PROJ-1): a project and how many of its issues are not DONE. */
public record ProjectSummary(Long id, String projectKey, String name, String description, Long openIssues) {
}
