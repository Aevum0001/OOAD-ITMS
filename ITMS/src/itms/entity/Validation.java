package itms.entity;

import java.util.regex.Pattern;

/**
 * Shared input checks used by entity constructors and setters, so every module
 * validates text, ranges and IDs the same way.
 * All failures throw {@link RuleViolationException} with a user-facing message.
 */
public final class Validation {

    /** IDs: letters, digits, '-' or '_', 1-20 characters (safe for CSV files and file-system use). */
    private static final Pattern ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1,20}");

    private Validation() {
        // static helpers only
    }

    /** Returns the trimmed text; rejects null, blank or over-long values. */
    public static String requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new RuleViolationException(fieldName + " is required.");
        }
        return checkLength(value.trim(), fieldName, maxLength);
    }

    /** Returns the trimmed text, or "" for null; rejects over-long values. */
    public static String optionalText(String value, String fieldName, int maxLength) {
        if (value == null) {
            return "";
        }
        return checkLength(value.trim(), fieldName, maxLength);
    }

    public static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new RuleViolationException(fieldName + " is required.");
        }
        return value;
    }

    public static int requireRange(int value, int min, int max, String fieldName) {
        if (value < min || value > max) {
            throw new RuleViolationException(
                    fieldName + " must be between " + min + " and " + max + " (was " + value + ").");
        }
        return value;
    }

    public static String requireId(String id, String fieldName) {
        String trimmed = requireText(id, fieldName, 20);
        if (!ID_PATTERN.matcher(trimmed).matches()) {
            throw new RuleViolationException(
                    fieldName + " may only contain letters, digits, '-' or '_' (was \"" + trimmed + "\").");
        }
        return trimmed;
    }

    private static String checkLength(String value, String fieldName, int maxLength) {
        if (value.length() > maxLength) {
            throw new RuleViolationException(
                    fieldName + " must be at most " + maxLength + " characters (was " + value.length() + ").");
        }
        return value;
    }
}
