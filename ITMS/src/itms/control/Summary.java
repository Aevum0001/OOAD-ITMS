package itms.control;

/** Immutable snapshot of the counts shown on the coordinator's summary screen. */
public final class Summary {

    private final int totalApplications;
    private final int pendingApplications;
    private final int approvedApplications;
    private final int rejectedApplications;
    private final int cancelledApplications;
    private final int approvedPlacements;
    private final int reviewedReports;
    private final int finalEvaluations;

    public Summary(int totalApplications, int pendingApplications, int approvedApplications,
                   int rejectedApplications, int cancelledApplications, int approvedPlacements,
                   int reviewedReports, int finalEvaluations) {
        this.totalApplications = totalApplications;
        this.pendingApplications = pendingApplications;
        this.approvedApplications = approvedApplications;
        this.rejectedApplications = rejectedApplications;
        this.cancelledApplications = cancelledApplications;
        this.approvedPlacements = approvedPlacements;
        this.reviewedReports = reviewedReports;
        this.finalEvaluations = finalEvaluations;
    }

    public int getTotalApplications() {
        return totalApplications;
    }

    public int getPendingApplications() {
        return pendingApplications;
    }

    public int getApprovedApplications() {
        return approvedApplications;
    }

    public int getRejectedApplications() {
        return rejectedApplications;
    }

    public int getCancelledApplications() {
        return cancelledApplications;
    }

    public int getApprovedPlacements() {
        return approvedPlacements;
    }

    public int getReviewedReports() {
        return reviewedReports;
    }

    public int getFinalEvaluations() {
        return finalEvaluations;
    }

    @Override
    public String toString() {
        return "Summary[applications=" + totalApplications + " (pending " + pendingApplications
                + ", approved " + approvedApplications + ", rejected " + rejectedApplications
                + ", cancelled " + cancelledApplications + "), placements=" + approvedPlacements
                + ", reviewedReports=" + reviewedReports + ", evaluations=" + finalEvaluations + "]";
    }
}
