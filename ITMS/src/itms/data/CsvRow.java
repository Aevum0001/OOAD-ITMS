package itms.data;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.Map;

/** One data row of a CSV file, addressed by header name. Error messages include file and line. */
public final class CsvRow {

    private final String fileName;
    private final int lineNumber;
    private final Map<String, String> values;

    CsvRow(String fileName, int lineNumber, Map<String, String> values) {
        this.fileName = fileName;
        this.lineNumber = lineNumber;
        this.values = Collections.unmodifiableMap(values);
    }

    public int getLineNumber() {
        return lineNumber;
    }

    /** Trimmed value; fails if the column is missing from the header or the cell is blank. */
    public String require(String column) throws DataLoadException {
        String value = optional(column);
        if (value.isEmpty()) {
            throw error("column '" + column + "' must not be empty");
        }
        return value;
    }

    /** Trimmed value or "" if blank; fails only if the column is missing from the header. */
    public String optional(String column) throws DataLoadException {
        if (!values.containsKey(column)) {
            throw error("missing column '" + column + "' in header");
        }
        return values.get(column).trim();
    }

    public int requireInt(String column) throws DataLoadException {
        String value = require(column);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw error("column '" + column + "' must be a whole number (was \"" + value + "\")");
        }
    }

    /** ISO date, e.g. 2026-11-02. */
    public LocalDate requireDate(String column) throws DataLoadException {
        return parseDate(column, require(column));
    }

    /** ISO date or null if blank. */
    public LocalDate optionalDate(String column) throws DataLoadException {
        String value = optional(column);
        return value.isEmpty() ? null : parseDate(column, value);
    }

    private LocalDate parseDate(String column, String value) throws DataLoadException {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw error("column '" + column + "' must be a date like 2026-11-02 (was \"" + value + "\")");
        }
    }

    /** Builds an exception that points at this row. */
    public DataLoadException error(String message) {
        return new DataLoadException(fileName + " line " + lineNumber + ": " + message);
    }
}
