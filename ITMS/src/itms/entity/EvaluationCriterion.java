package itms.entity;

/** The three final-evaluation criteria, each scored 1-5. Lets UIs loop instead of hard-coding three fields. */
public enum EvaluationCriterion {
    WORK_PERFORMANCE("Work performance"),
    PROFESSIONALISM("Professionalism"),
    COMMUNICATION("Communication");

    private final String displayName;

    EvaluationCriterion(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
