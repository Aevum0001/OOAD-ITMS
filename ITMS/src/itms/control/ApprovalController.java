package itms.control;

import itms.data.DataStore;
import itms.entity.Application;
import itms.entity.Opportunity;
import itms.entity.Placement;

import java.util.List;

/**
 * Control class - use case "Approve Application" which &laquo;include&raquo;s "Validate Capacity"
 * (actor: Coordinator).
 *
 * <p><b>Module: coordinator/placement.</b> Contract from the integration lead; implement the bodies.</p>
 */
public class ApprovalController {

    private final DataStore store;

    public ApprovalController() {
        this(DataStore.getInstance());
    }

    public ApprovalController(DataStore store) {
        this.store = store;
    }

    /** Applications waiting for a decision (status PENDING). */
    public List<Application> getPendingApplications() {
        throw NotImplemented.yet("ApprovalController.getPendingApplications", "coordinator/placement");
    }

    /**
     * Approves a PENDING application and creates its Placement. Suggested order (matches sequence diagram a):
     * <ol>
     *   <li>application must be PENDING (Application.approve() also guards this);</li>
     *   <li>{@link #validateCapacity(Opportunity)} - always performed (&laquo;include&raquo;);</li>
     *   <li>the student must not already hold an approved placement;</li>
     *   <li>application.approve(store.today()); store.markUpdated(application);</li>
     *   <li>new Placement(store.nextPlacementId(), application, store.today()); store.addPlacement(...);</li>
     *   <li>cancel() every other PENDING application of the same student and markUpdated each.</li>
     * </ol>
     * Do all checks BEFORE changing anything, so a rejected attempt leaves the data untouched.
     *
     * @return the new placement
     */
    public Placement approve(Application application) {
        throw NotImplemented.yet("ApprovalController.approve", "coordinator/placement");
    }

    /** PENDING -> REJECTED, then store.markUpdated(application). */
    public void reject(Application application) {
        throw NotImplemented.yet("ApprovalController.reject", "coordinator/placement");
    }

    /**
     * Throws RuleViolationException when store.isFull(opportunity), i.e. approved count >= capacity.
     * Message should include used/capacity, e.g. "QA Automation Intern is full (1 of 1 slots used)."
     */
    public void validateCapacity(Opportunity opportunity) {
        throw NotImplemented.yet("ApprovalController.validateCapacity", "coordinator/placement");
    }

    protected DataStore getStore() {
        return store;
    }
}
