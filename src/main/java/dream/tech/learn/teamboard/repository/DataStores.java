package dream.tech.learn.teamboard.repository;

/**
 * Where repositories store their entities.
 *
 * Without a dataStore, Liberty's Jakarta Data provider manages its own tables in the default
 * data source. Pointing it at a persistence unit reference (declared in web.xml) makes the
 * repositories use our persistence unit, so they share entities and tables with JPA code.
 */
public final class DataStores {

    public static final String TEAMBOARD = "java:app/env/persistence/teamboard";

    private DataStores() {
    }
}
