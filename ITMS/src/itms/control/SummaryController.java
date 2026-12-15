package itms.control;

import itms.data.DataStore;

/**
 * Control class - use case "View Summary" (actor: Coordinator).
 *
 * <p><b>Module: coordinator/placement.</b> Contract from the integration lead; implement the body.</p>
 */
public class SummaryController {

    private final DataStore store;

    public SummaryController() {
        this(DataStore.getInstance());
    }

    public SummaryController(DataStore store) {
        this.store = store;
    }

    /**
     * Counts required by the brief: applications (total and per status), approved placements,
     * REVIEWED weekly reports and submitted final evaluations.
     */
    public Summary getSummary() {
        throw NotImplemented.yet("SummaryController.getSummary", "coordinator/placement");
    }

    protected DataStore getStore() {
        return store;
    }
}
