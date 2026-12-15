package itms.control;

import itms.data.DataStore;
import itms.entity.Application;
import itms.entity.Opportunity;
import itms.entity.Student;

import java.util.List;

/**
 * Control class - use cases "Apply for Placement" and "View Status" (actor: Student).
 *
 * <p><b>Module: student/application.</b> This is the agreed contract (signatures + rules) from the
 * integration lead. Implement the bodies; if you need to change a signature, tell the integration
 * lead so the class/sequence diagrams and the functional tests are updated too.</p>
 */
public class ApplicationController {

    private final DataStore store;

    public ApplicationController() {
        this(DataStore.getInstance());
    }

    public ApplicationController(DataStore store) {
        this.store = store;
    }

    /** Opportunities a student can browse. Tip: show store.getRemainingCapacity(o) as a column. */
    public List<Opportunity> getAvailableOpportunities() {
        throw NotImplemented.yet("ApplicationController.getAvailableOpportunities", "student/application");
    }

    /**
     * Creates a PENDING application and adds it to the store.
     *
     * <p>Rules (throw RuleViolationException with a clear message):</p>
     * <ol>
     *   <li>The student must not already hold an approved placement (store.findPlacementOf).</li>
     *   <li>The student must not already have a PENDING or APPROVED application for this opportunity.</li>
     *   <li>Optional: refuse if store.isFull(opportunity) (approval re-checks capacity anyway).</li>
     * </ol>
     * Use store.nextApplicationId() and store.today(); then store.addApplication(...) (notifies screens).
     *
     * @return the new application
     */
    public Application apply(Student student, Opportunity opportunity) {
        throw NotImplemented.yet("ApplicationController.apply", "student/application");
    }

    /** All applications of the student with their status (View Status). */
    public List<Application> getApplicationsOf(Student student) {
        throw NotImplemented.yet("ApplicationController.getApplicationsOf", "student/application");
    }

    protected DataStore getStore() {
        return store;
    }
}
