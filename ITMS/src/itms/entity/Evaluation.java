package itms.entity;

import java.time.LocalDate;

/**
 * Final company evaluation of one placement: three criteria scored 1-5 plus a short comment.
 *
 * <p>Score ranges and the comment are validated here. "Only for an approved placement, only
 * by its assigned company supervisor, only once" is enforced by the evaluation controller
 * (and the "only once" part is also guarded by {@link Placement#attachEvaluation(Evaluation)}).</p>
 */
public class Evaluation {

    public static final int MIN_SCORE = 1;
    public static final int MAX_SCORE = 5;
    public static final int MAX_COMMENT_LENGTH = 500;

    private final String id;
    private final Placement placement;
    private final CompanySupervisor evaluator;
    private final int workPerformance;
    private final int professionalism;
    private final int communication;
    private final String comment;
    private final LocalDate submittedOn;

    public Evaluation(String id, Placement placement, CompanySupervisor evaluator,
                      int workPerformance, int professionalism, int communication,
                      String comment, LocalDate submittedOn) {
        this.id = Validation.requireId(id, "Evaluation ID");
        this.placement = Validation.requireNonNull(placement, "Placement");
        this.evaluator = Validation.requireNonNull(evaluator, "Evaluator");
        this.workPerformance = checkScore(workPerformance, EvaluationCriterion.WORK_PERFORMANCE);
        this.professionalism = checkScore(professionalism, EvaluationCriterion.PROFESSIONALISM);
        this.communication = checkScore(communication, EvaluationCriterion.COMMUNICATION);
        this.comment = Validation.requireText(comment, "Comment", MAX_COMMENT_LENGTH);
        this.submittedOn = Validation.requireNonNull(submittedOn, "Submission date");
    }

    private static int checkScore(int score, EvaluationCriterion criterion) {
        return Validation.requireRange(score, MIN_SCORE, MAX_SCORE, criterion.getDisplayName() + " score");
    }

    public String getId() {
        return id;
    }

    public Placement getPlacement() {
        return placement;
    }

    public CompanySupervisor getEvaluator() {
        return evaluator;
    }

    public int getWorkPerformance() {
        return workPerformance;
    }

    public int getProfessionalism() {
        return professionalism;
    }

    public int getCommunication() {
        return communication;
    }

    public int getScore(EvaluationCriterion criterion) {
        switch (criterion) {
            case WORK_PERFORMANCE:
                return workPerformance;
            case PROFESSIONALISM:
                return professionalism;
            case COMMUNICATION:
                return communication;
            default:
                throw new IllegalArgumentException("Unknown criterion: " + criterion);
        }
    }

    /** Sum of the three scores (3-15). */
    public int getTotalScore() {
        return workPerformance + professionalism + communication;
    }

    /** Mean of the three scores (1.0-5.0). */
    public double getAverageScore() {
        return getTotalScore() / (double) EvaluationCriterion.values().length;
    }

    public String getComment() {
        return comment;
    }

    public LocalDate getSubmittedOn() {
        return submittedOn;
    }

    @Override
    public String toString() {
        return id + " - " + placement.getStudent().getName() + " total " + getTotalScore() + "/15";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Evaluation)) {
            return false;
        }
        return id.equals(((Evaluation) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
