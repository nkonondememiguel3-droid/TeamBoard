package dream.tech.learn.teamboard.repository;

import dream.tech.learn.teamboard.domain.Project;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.OrderBy;
import jakarta.data.repository.Repository;

import java.util.List;
import java.util.Optional;

@Repository(dataStore = DataStores.TEAMBOARD)
public interface ProjectRepository extends CrudRepository<Project, Long> {

    @Find
    Optional<Project> findByKey(@By("projectKey") String projectKey);

    /** All projects, archived included, for the admin page. */
    @Find
    @OrderBy("projectKey")
    List<Project> findAllOrderedByKey();
}
