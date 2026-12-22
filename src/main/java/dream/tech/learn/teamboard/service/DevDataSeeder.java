package dream.tech.learn.teamboard.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Startup;
import jakarta.inject.Inject;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Adds an admin, two members, two projects and a few issues when the app starts with
 * SEED_SAMPLE_DATA=true and the database has no users yet. Set only for local runs
 * (pom.xml for liberty:dev, docker-compose.yml); never in production.
 */
@ApplicationScoped
public class DevDataSeeder {

    private static final Logger LOG = Logger.getLogger(DevDataSeeder.class.getName());

    @Inject
    SampleData sampleData;

    /** CDI 4 fires the Startup event once the application is ready. */
    void onStartup(@Observes Startup event) {
        if (!Boolean.parseBoolean(System.getenv("SEED_SAMPLE_DATA"))) {
            return;
        }
        try {
            if (sampleData.insertIfEmpty()) {
                LOG.info("Sample data added. Sign in later as admin / changeme.");
            }
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "Could not add sample data: {0}", e.getMessage());
        }
    }
}
