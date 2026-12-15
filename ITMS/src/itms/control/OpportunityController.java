package itms.control;

import itms.data.DataStore;
import itms.entity.Company;
import itms.entity.Opportunity;

/**
 * Control class - use case "Manage Opportunity" (actor: Coordinator).
 *
 * <p><b>Module: coordinator/placement.</b> Contract from the integration lead; implement the bodies.
 * Entity setters already validate text and capacity range; this class adds the workflow rules.</p>
 */
public class OpportunityController {

    private final DataStore store;

    public OpportunityController() {
        this(DataStore.getInstance());
    }

    public OpportunityController(DataStore store) {
        this.store = store;
    }

    /** New company with store.nextCompanyId(); store.addCompany(...). */
    public Company createCompany(String name, String industry) {
        throw NotImplemented.yet("OpportunityController.createCompany", "coordinator/placement");
    }

    /** Uses the entity setters, then store.markUpdated(company). */
    public void updateCompany(Company company, String name, String industry) {
        throw NotImplemented.yet("OpportunityController.updateCompany", "coordinator/placement");
    }

    /** New opportunity with store.nextOpportunityId(); store.addOpportunity(...). */
    public Opportunity createOpportunity(Company company, String position, int capacity) {
        throw NotImplemented.yet("OpportunityController.createOpportunity", "coordinator/placement");
    }

    /**
     * Edits an opportunity, then store.markUpdated(opportunity).
     * Rule: capacity may not drop below store.countApprovedApplications(opportunity).
     * Rule: the company may not change once the opportunity has applications.
     * Validate everything first, then call the setters (so a failed edit changes nothing).
     */
    public void updateOpportunity(Opportunity opportunity, Company company, String position, int capacity) {
        throw NotImplemented.yet("OpportunityController.updateOpportunity", "coordinator/placement");
    }

    protected DataStore getStore() {
        return store;
    }
}
