package itms.entity;

/**
 * Thrown when an operation would break an ITMS business rule or receives invalid input.
 *
 * <p>The message is written for the end user: boundary classes catch this exception and
 * show {@link #getMessage()} directly in a dialog. It is unchecked so that Swing action
 * listeners and lambdas stay short; BasePanel.runAction(...) handles it centrally.</p>
 */
public class RuleViolationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RuleViolationException(String message) {
        super(message);
    }
}
