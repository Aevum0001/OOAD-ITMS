package itms.entity;

import java.time.LocalDate;

/**
 * A student's application for one opportunity.
 *
 * <p>The entity guards its own state machine: only a PENDING application can be approved,
 * rejected or cancelled. Rules that need other objects (capacity, one approved placement per
 * student, auto-cancelling the student's other applications) belong to the controller.</p>
 */
public class Application {

    private final String id;
    private final Student student;
    private final Opportunity opportunity;
    private final LocalDate appliedOn;
    private ApplicationStatus status;
    private LocalDate decidedOn;

    /** Creates a new application in status PENDING. */
    public Application(String id, Student student, Opportunity opportunity, LocalDate appliedOn) {
        this(id, student, opportunity, ApplicationStatus.PENDING, appliedOn, null);
    }

    /** Full constructor, used when loading sample data. {@code decidedOn} may be null. */
    public Application(String id, Student student, Opportunity opportunity, ApplicationStatus status,
                       LocalDate appliedOn, LocalDate decidedOn) {
        this.id = Validation.requireId(id, "Application ID");
        this.student = Validation.requireNonNull(student, "Student");
        this.opportunity = Validation.requireNonNull(opportunity, "Opportunity");
        this.status = Validation.requireNonNull(status, "Application status");
        this.appliedOn = Validation.requireNonNull(appliedOn, "Application date");
        this.decidedOn = decidedOn;
    }

    public String getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public Opportunity getOpportunity() {
        return opportunity;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDate getAppliedOn() {
        return appliedOn;
    }

    /** Date the application left PENDING; null while still pending. */
    public LocalDate getDecidedOn() {
        return decidedOn;
    }

    public boolean isPending() {
        return status == ApplicationStatus.PENDING;
    }

    public boolean isApproved() {
        return status == ApplicationStatus.APPROVED;
    }

    /** PENDING -> APPROVED. Capacity must already have been validated by the caller. */
    public void approve(LocalDate on) {
        transitionTo(ApplicationStatus.APPROVED, on, "approved");
    }

    /** PENDING -> REJECTED. */
    public void reject(LocalDate on) {
        transitionTo(ApplicationStatus.REJECTED, on, "rejected");
    }

    /** PENDING -> CANCELLED (used by the system when another application of the student is approved). */
    public void cancel(LocalDate on) {
        transitionTo(ApplicationStatus.CANCELLED, on, "cancelled");
    }

    private void transitionTo(ApplicationStatus target, LocalDate on, String verb) {
        Validation.requireNonNull(on, "Decision date");
        if (status != ApplicationStatus.PENDING) {
            throw new RuleViolationException("Application " + id + " is " + status
                    + ". Only a Pending application can be " + verb + ".");
        }
        status = target;
        decidedOn = on;
    }

    @Override
    public String toString() {
        return id + " - " + student.getName() + " -> " + opportunity.getDisplayLabel() + " [" + status + "]";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Application)) {
            return false;
        }
        return id.equals(((Application) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
