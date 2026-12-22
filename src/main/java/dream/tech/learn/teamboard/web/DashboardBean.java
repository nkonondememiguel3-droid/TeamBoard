package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.service.SystemInfoService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/**
 * Backing bean for /index.xhtml. In Phase 1 it only shows whether the database is reachable;
 * FIND-4 (Phase 4) turns this page into the real dashboard.
 */
@Named
@RequestScoped
public class DashboardBean {

    @Inject
    SystemInfoService systemInfo;

    private String databaseVersion;

    @PostConstruct
    void init() {
        databaseVersion = systemInfo.databaseVersion().orElse(null);
    }

    public boolean isDatabaseConnected() {
        return databaseVersion != null;
    }

    public String getDatabaseVersion() {
        return databaseVersion;
    }
}
