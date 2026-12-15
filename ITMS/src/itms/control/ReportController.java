package itms.control;

import itms.data.DataStore;
import itms.entity.AcademicSupervisor;
import itms.entity.ReportStatus;
import itms.entity.Student;
import itms.entity.WeeklyReport;

import java.util.List;

/**
 * Control class - use cases "Submit Weekly Report" (actor: Student) and
 * "Review Weekly Report" (actor: Academic Supervisor).
 *
 * <p><b>Module: academic-supervisor/report.</b> Contract from the integration lead; implement the bodies.</p>
 */
public class ReportController {

    private final DataStore store;

    public ReportController() {
        this(DataStore.getInstance());
    }

    public ReportController(DataStore store) {
        this.store = store;
    }

    /**
     * Submits a report for the student's approved placement.
     * <ol>
     *   <li>The student must have an approved placement (store.findPlacementOf(student)).</li>
     *   <li>If the placement already has a report for {@code weekNumber}: reject, UNLESS
     *       {@code revisionOf} is the latest report of that week and its status is REVISION_REQUIRED.</li>
     *   <li>If {@code revisionOf} is given but the week has no such report, reject.</li>
     * </ol>
     * Use store.nextReportId(), store.today(), then store.addReport(...).
     *
     * @param revisionOf the "Revision Required" report being revised, or null for a first submission
     */
    public WeeklyReport submitReport(Student student, int weekNumber, String activitySummary, WeeklyReport revisionOf) {
        throw NotImplemented.yet("ReportController.submitReport", "academic-supervisor/report");
    }

    /** Reports of the student's placement (empty list if no placement). */
    public List<WeeklyReport> getReportsOf(Student student) {
        throw NotImplemented.yet("ReportController.getReportsOf", "academic-supervisor/report");
    }

    /** Reports of every placement the academic supervisor is assigned to. */
    public List<WeeklyReport> getReportsFor(AcademicSupervisor supervisor) {
        throw NotImplemented.yet("ReportController.getReportsFor", "academic-supervisor/report");
    }

    /**
     * Rule: only the placement's assigned academic supervisor may review.
     * Calls report.review(status, feedback, store.today()), then store.markUpdated(report).
     */
    public void reviewReport(AcademicSupervisor reviewer, WeeklyReport report, ReportStatus status, String feedback) {
        throw NotImplemented.yet("ReportController.reviewReport", "academic-supervisor/report");
    }

    protected DataStore getStore() {
        return store;
    }
}
