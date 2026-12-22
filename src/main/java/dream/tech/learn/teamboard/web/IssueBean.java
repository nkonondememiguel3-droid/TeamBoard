package dream.tech.learn.teamboard.web;

import dream.tech.learn.teamboard.domain.Issue;
import dream.tech.learn.teamboard.domain.IssueKey;
import dream.tech.learn.teamboard.service.IssueService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

/** ISS-2: /issue.xhtml?key=TB-13, a bookmarkable issue page. */
@Named
@RequestScoped
public class IssueBean {

    @Inject
    IssueService issueService;

    private String key;
    private Issue issue;

    public void load() {
        issue = IssueKey.parse(key).flatMap(issueService::find).orElse(null);
        if (issue == null) {
            FacesSupport.notFound();
        }
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public Issue getIssue() { return issue; }
}
