package itms.entity;

import java.time.LocalDate;

/**
 * A weekly progress report submitted by the student for one placement.
 *
 * <p>A report may be a revision of an earlier report of the SAME placement and SAME week
 * ({@link #getRevisionOf()}). Whether that earlier report is actually in "Revision Required"
 * status, and whether the week is a duplicate, is checked by the report controller.</p>
 */
public class WeeklyReport {

    public static final int MIN_WEEK = 1;
    public static final int MAX_WEEK = 52;
    public static final int MAX_SUMMARY_LENGTH = 1000;
    public static final int MAX_FEEDBACK_LENGTH = 500;

    private final String id;
    private final Placement placement;
    private final int weekNumber;
    private final String activitySummary;
    private final LocalDate submittedOn;
    private final WeeklyReport revisionOf;
    private ReportStatus status = ReportStatus.PENDING;
    private String feedback = "";
    private LocalDate reviewedOn;

    /**
     * @param revisionOf the earlier report this one revises, or null for a first submission
     */
    public WeeklyReport(String id, Placement placement, int weekNumber, String activitySummary,
                        LocalDate submittedOn, WeeklyReport revisionOf) {
        this.id = Validation.requireId(id, "Report ID");
        this.placement = Validation.requireNonNull(placement, "Placement");
        this.weekNumber = Validation.requireRange(weekNumber, MIN_WEEK, MAX_WEEK, "Week number");
        this.activitySummary = Validation.requireText(activitySummary, "Activity summary", MAX_SUMMARY_LENGTH);
        this.submittedOn = Validation.requireNonNull(submittedOn, "Submission date");
        if (revisionOf != null) {
            if (revisionOf.getPlacement() != placement || revisionOf.getWeekNumber() != weekNumber) {
                throw new RuleViolationException("A revision must be for the same placement and week as report "
                        + revisionOf.getId() + ".");
            }
        }
        this.revisionOf = revisionOf;
    }

    public String getId() {
        return id;
    }

    public Placement getPlacement() {
        return placement;
    }

    /** Delegates to the placement. */
    public Student getStudent() {
        return placement.getStudent();
    }

    public int getWeekNumber() {
        return weekNumber;
    }

    public String getActivitySummary() {
        return activitySummary;
    }

    public LocalDate getSubmittedOn() {
        return submittedOn;
    }

    /** The earlier report this one revises, or null. */
    public WeeklyReport getRevisionOf() {
        return revisionOf;
    }

    public boolean isRevision() {
        return revisionOf != null;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public String getFeedback() {
        return feedback;
    }

    /** Null while the report is Pending. */
    public LocalDate getReviewedOn() {
        return reviewedOn;
    }

    /**
     * Sets the review outcome. The brief allows Pending, Reviewed or Revision Required.
     * Permission (only the assigned academic supervisor) is checked by the report controller.
     */
    public void review(ReportStatus newStatus, String newFeedback, LocalDate on) {
        Validation.requireNonNull(newStatus, "Report status");
        String checkedFeedback = Validation.optionalText(newFeedback, "Feedback", MAX_FEEDBACK_LENGTH);
        if (newStatus != ReportStatus.PENDING) {
            Validation.requireNonNull(on, "Review date");
        }
        this.status = newStatus;
        this.feedback = checkedFeedback;
        this.reviewedOn = newStatus == ReportStatus.PENDING ? null : on;
    }

    @Override
    public String toString() {
        return id + " - Week " + weekNumber + (isRevision() ? " (revision)" : "") + " [" + status + "]";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof WeeklyReport)) {
            return false;
        }
        return id.equals(((WeeklyReport) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
