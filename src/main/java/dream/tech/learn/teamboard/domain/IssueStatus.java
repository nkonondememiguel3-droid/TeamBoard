package dream.tech.learn.teamboard.domain;

/** Fixed workflow. Any status can move to any other; DONE sets the resolved date (see Issue#setStatus). */
public enum IssueStatus {
    OPEN("Open"),
    IN_PROGRESS("In progress"),
    IN_REVIEW("In review"),
    DONE("Done");

    private final String label;

    IssueStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
