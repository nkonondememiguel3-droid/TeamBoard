package dream.tech.learn.teamboard.domain;

/** The two roles in TeamBoard. ADMIN can do everything a MEMBER can, plus manage users and projects. */
public enum Role {
    ADMIN("Admin"),
    MEMBER("Member");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
