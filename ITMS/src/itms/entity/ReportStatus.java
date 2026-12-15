package itms.entity;

/** Review status of a {@link WeeklyReport}, set by the assigned academic supervisor. */
public enum ReportStatus {
    PENDING("Pending"),
    REVIEWED("Reviewed"),
    REVISION_REQUIRED("Revision Required");

    private final String displayName;

    ReportStatus(String displayName) {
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
