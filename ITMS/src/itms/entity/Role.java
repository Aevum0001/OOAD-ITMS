package itms.entity;

/** The four actor roles of ITMS. Each concrete {@link User} subclass returns exactly one. */
public enum Role {
    STUDENT("Student"),
    ACADEMIC_SUPERVISOR("Academic Supervisor"),
    COMPANY_SUPERVISOR("Company Supervisor"),
    COORDINATOR("Industrial Training Coordinator");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
