package dream.tech.learn.teamboard.service;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reports on the infrastructure the app depends on. For now it only checks the database,
 * which is how Phase 1 proves the datasource in server.xml works.
 *
 * It asks the DataSource directly rather than going through JPA: if the database is down
 * when the app starts, the persistence unit cannot start either, but this check still works
 * and can say what is wrong.
 */
@ApplicationScoped
public class SystemInfoService {

    private static final Logger LOG = Logger.getLogger(SystemInfoService.class.getName());

    // Resource injection: the container looks up the datasource defined in server.xml by its JNDI name.
    @Resource(lookup = "jdbc/teamboard")
    private DataSource dataSource;

    /** Returns e.g. "PostgreSQL 17.2", or empty if the database cannot be reached. */
    public Optional<String> databaseVersion() {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            return Optional.of(meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Database check failed: {0}", e.getMessage());
            return Optional.empty();
        }
    }
}
