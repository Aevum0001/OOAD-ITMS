package itms.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * An approved application. Supervisors, weekly reports and the final evaluation attach here.
 *
 * <p>Associations: exactly one Application; 0..1 AcademicSupervisor; 0..1 CompanySupervisor;
 * composition of 0..* WeeklyReport and 0..1 Evaluation.</p>
 *
 * <p>Delegation: {@link #getStudent()}, {@link #getOpportunity()} and {@link #getCompany()} forward
 * to the underlying Application instead of duplicating that data.</p>
 *
 * <p>The entity guards structural rules only (created from an APPROVED application, company
 * supervisor works at this company, at most one evaluation). Workflow and permission rules
 * (who may assign, duplicate week numbers, who may evaluate) are enforced by controllers.</p>
 */
public class Placement {

    private final String id;
    private final Application application;
    private final LocalDate startDate;
    private AcademicSupervisor academicSupervisor;
    private CompanySupervisor companySupervisor;
    private final List<WeeklyReport> reports = new ArrayList<WeeklyReport>();
    private Evaluation evaluation;

    public Placement(String id, Application application, LocalDate startDate) {
        this.id = Validation.requireId(id, "Placement ID");
        this.application = Validation.requireNonNull(application, "Application");
        this.startDate = Validation.requireNonNull(startDate, "Start date");
        if (!application.isApproved()) {
            throw new RuleViolationException("A placement can only be created from an Approved application ("
                    + application.getId() + " is " + application.getStatus() + ").");
        }
    }

    public String getId() {
        return id;
    }

    public Application getApplication() {
        return application;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    // ---- delegation to Application ------------------------------------------------------

    public Student getStudent() {
        return application.getStudent();
    }

    public Opportunity getOpportunity() {
        return application.getOpportunity();
    }

    public Company getCompany() {
        return application.getOpportunity().getCompany();
    }

    // ---- supervisors --------------------------------------------------------------------

    /** Null until the coordinator assigns one. */
    public AcademicSupervisor getAcademicSupervisor() {
        return academicSupervisor;
    }

    public boolean hasAcademicSupervisor() {
        return academicSupervisor != null;
    }

    public boolean isSupervisedBy(AcademicSupervisor supervisor) {
        return supervisor != null && supervisor.equals(academicSupervisor);
    }

    public void assignAcademicSupervisor(AcademicSupervisor supervisor) {
        this.academicSupervisor = Validation.requireNonNull(supervisor, "Academic supervisor");
    }

    /** Null until the academic supervisor records one. */
    public CompanySupervisor getCompanySupervisor() {
        return companySupervisor;
    }

    public boolean hasCompanySupervisor() {
        return companySupervisor != null;
    }

    public boolean isCompanySupervisedBy(CompanySupervisor supervisor) {
        return supervisor != null && supervisor.equals(companySupervisor);
    }

    /** The supervisor must work at this placement's company. */
    public void assignCompanySupervisor(CompanySupervisor supervisor) {
        Validation.requireNonNull(supervisor, "Company supervisor");
        if (!supervisor.getCompany().equals(getCompany())) {
            throw new RuleViolationException(supervisor.getName() + " works at " + supervisor.getCompany().getName()
                    + ", not at " + getCompany().getName() + ".");
        }
        this.companySupervisor = supervisor;
    }

    // ---- weekly reports (composition) --------------------------------------------------

    /** Read-only view in submission order. */
    public List<WeeklyReport> getReports() {
        return Collections.unmodifiableList(reports);
    }

    /** All reports (original and revisions) for a week, in submission order. */
    public List<WeeklyReport> getReportsForWeek(int weekNumber) {
        List<WeeklyReport> result = new ArrayList<WeeklyReport>();
        for (WeeklyReport report : reports) {
            if (report.getWeekNumber() == weekNumber) {
                result.add(report);
            }
        }
        return result;
    }

    /** The most recently submitted report for a week, if any. */
    public Optional<WeeklyReport> getLatestReportForWeek(int weekNumber) {
        List<WeeklyReport> forWeek = getReportsForWeek(weekNumber);
        return forWeek.isEmpty() ? Optional.<WeeklyReport>empty() : Optional.of(forWeek.get(forWeek.size() - 1));
    }

    /**
     * Attaches a report that was created for this placement. Duplicate-week / revision rules are
     * checked by the report controller BEFORE calling this. Prefer {@code DataStore.addReport(...)},
     * which calls this and also notifies open screens.
     */
    public void addReport(WeeklyReport report) {
        Validation.requireNonNull(report, "Weekly report");
        if (report.getPlacement() != this) {
            throw new IllegalArgumentException("Report " + report.getId() + " belongs to another placement.");
        }
        if (reports.contains(report)) {
            throw new IllegalArgumentException("Report " + report.getId() + " is already attached.");
        }
        reports.add(report);
    }

    // ---- final evaluation (composition, 0..1) -------------------------------------------

    public Optional<Evaluation> getEvaluation() {
        return Optional.ofNullable(evaluation);
    }

    public boolean hasEvaluation() {
        return evaluation != null;
    }

    /**
     * Enforces the 0..1 multiplicity as a safety net. The evaluation controller should check
     * {@link #hasEvaluation()} first and show a friendly message. Prefer {@code DataStore.addEvaluation(...)}.
     */
    public void attachEvaluation(Evaluation newEvaluation) {
        Validation.requireNonNull(newEvaluation, "Evaluation");
        if (newEvaluation.getPlacement() != this) {
            throw new IllegalArgumentException("Evaluation " + newEvaluation.getId() + " belongs to another placement.");
        }
        if (evaluation != null) {
            throw new RuleViolationException("A final evaluation has already been submitted for placement " + id + ".");
        }
        this.evaluation = newEvaluation;
    }

    /** "PL001 - Student Name @ Company" */
    public String getDisplayLabel() {
        return id + " - " + getStudent().getName() + " @ " + getCompany().getName();
    }

    @Override
    public String toString() {
        return getDisplayLabel();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Placement)) {
            return false;
        }
        return id.equals(((Placement) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
