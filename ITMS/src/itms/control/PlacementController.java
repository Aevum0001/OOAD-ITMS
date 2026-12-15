package itms.control;

import itms.data.DataStore;
import itms.entity.AcademicSupervisor;
import itms.entity.CompanySupervisor;
import itms.entity.Placement;

/**
 * Control class - supervisor assignment on a Placement.
 *
 * <p>Two use cases, two owners (each method says which):</p>
 * <ul>
 *   <li>"Assign Academic Supervisor" (actor: Coordinator) - <b>module coordinator/placement</b></li>
 *   <li>"Assign Company Supervisor" (actor: Academic Supervisor) - <b>module academic-supervisor/report</b></li>
 * </ul>
 */
public class PlacementController {

    private final DataStore store;

    public PlacementController() {
        this(DataStore.getInstance());
    }

    public PlacementController(DataStore store) {
        this.store = store;
    }

    /**
     * Module coordinator/placement. Assigns (or re-assigns) the academic supervisor of an approved
     * placement, then store.markUpdated(placement).
     */
    public void assignAcademicSupervisor(Placement placement, AcademicSupervisor supervisor) {
        throw NotImplemented.yet("PlacementController.assignAcademicSupervisor", "coordinator/placement");
    }

    /**
     * Module academic-supervisor/report. Records the company supervisor the student reported.
     * Rules: {@code actingSupervisor} must be the placement's assigned academic supervisor;
     * the company supervisor must work at the placement's company (Placement also guards this).
     * Then store.markUpdated(placement) - the placement now appears in that company supervisor's account.
     */
    public void assignCompanySupervisor(AcademicSupervisor actingSupervisor, Placement placement,
                                        CompanySupervisor companySupervisor) {
        throw NotImplemented.yet("PlacementController.assignCompanySupervisor", "academic-supervisor/report");
    }

    protected DataStore getStore() {
        return store;
    }
}
