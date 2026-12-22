package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.domain.IssuePriority;
import dream.tech.learn.teamboard.domain.IssueStatus;
import dream.tech.learn.teamboard.domain.IssueType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

/** Choices for select menus, e.g. #{options.statuses}. Faces converts enum values automatically. */
@Named
@ApplicationScoped
public class Options {

    public IssueStatus[] getStatuses() {
        return IssueStatus.values();
    }

    public IssuePriority[] getPriorities() {
        return IssuePriority.values();
    }

    public IssueType[] getTypes() {
        return IssueType.values();
    }
}
