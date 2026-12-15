package itms.control;

import itms.data.DataStore;
import itms.entity.CompanySupervisor;
import itms.entity.Evaluation;
import itms.entity.Placement;

import java.util.List;

/**
 * Control class - use case "Submit Final Evaluation" (actor: Company Supervisor).
 *
 * <p><b>Module: company-supervisor/evaluation.</b> Contract from the integration lead; implement the bodies.</p>
 */
public class EvaluationController {

    private final DataStore store;

    public EvaluationController() {
        this(DataStore.getInstance());
    }

    public EvaluationController(DataStore store) {
        this.store = store;
    }

    /** Placements recorded against this company supervisor (store.getPlacementsOf). */
    public List<Placement> getAssignedPlacements(CompanySupervisor supervisor) {
        throw NotImplemented.yet("EvaluationController.getAssignedPlacements", "company-supervisor/evaluation");
    }

    /**
     * Brief, Part 2 (iv): allowed only for an approved placement, only by its assigned company supervisor,
     * and only once per placement. Check in that order and throw RuleViolationException with a clear
     * message ("An evaluation has already been submitted for ..."). Scores 1-5 and the comment are
     * validated by the Evaluation constructor. Use store.nextEvaluationId(), store.today(), store.addEvaluation(...).
     */
    public Evaluation submitEvaluation(CompanySupervisor evaluator, Placement placement,
                                       int workPerformance, int professionalism, int communication, String comment) {
        throw NotImplemented.yet("EvaluationController.submitEvaluation", "company-supervisor/evaluation");
    }

    protected DataStore getStore() {
        return store;
    }
}
