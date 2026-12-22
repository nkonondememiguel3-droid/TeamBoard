package dream.tech.learn.teamboard.domain;

public enum IssueType {
    BUG("Bug"),
    TASK("Task"),
    FEATURE("Feature");

    private final String label;

    IssueType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
