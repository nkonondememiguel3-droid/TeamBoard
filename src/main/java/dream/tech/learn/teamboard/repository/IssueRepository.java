package dream.tech.learn.teamboard.repository;

import dream.tech.learn.teamboard.domain.Issue;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Param;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The queries use "join fetch" so a page gets each issue with its project, reporter and
 * assignee in one SQL statement instead of one extra query per row (the N+1 problem).
 */
@Repository(dataStore = DataStores.TEAMBOARD)
public interface IssueRepository extends CrudRepository<Issue, Long> {

    @Query("""
            select i from Issue i
              join fetch i.project p
              join fetch i.reporter
              left join fetch i.assignee
             where p.projectKey = :projectKey and i.number = :number
            """)
    Optional<Issue> findByKey(@Param("projectKey") String projectKey, @Param("number") int number);

    @Query("""
            select i from Issue i
              join fetch i.project p
              join fetch i.reporter
              left join fetch i.assignee
             where p.projectKey = :projectKey
             order by i.number desc
            """)
    List<Issue> findByProject(@Param("projectKey") String projectKey);
}
