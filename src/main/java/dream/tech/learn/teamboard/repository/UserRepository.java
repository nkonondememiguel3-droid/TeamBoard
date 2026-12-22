package dream.tech.learn.teamboard.repository;

import dream.tech.learn.teamboard.domain.User;
import jakarta.data.repository.By;
import jakarta.data.repository.CrudRepository;
import jakarta.data.repository.Find;
import jakarta.data.repository.OrderBy;
import jakarta.data.repository.Query;
import jakarta.data.repository.Repository;

import java.util.List;
import java.util.Optional;

@Repository(dataStore = DataStores.TEAMBOARD)
public interface UserRepository extends CrudRepository<User, Long> {

    @Find
    Optional<User> findByUsername(@By("username") String username);

    @Find
    Optional<User> findByEmail(@By("email") String email);

    /** USER-1: everyone, active or not. */
    @Find
    @OrderBy("username")
    List<User> findAllOrderedByUsername();

    @Find
    @OrderBy("displayName")
    List<User> findByActive(@By("active") boolean active);

    @Query("select count(this) from User")
    long countAll();
}
