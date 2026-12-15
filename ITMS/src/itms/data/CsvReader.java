package itms.data;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Minimal RFC-4180-style CSV reader (no external libraries).
 *
 * <ul>
 *   <li>First non-comment line is the header; blank lines and lines starting with '#' are skipped.</li>
 *   <li>Fields may be quoted: {@code "text, with comma"}; a quote inside quotes is written as {@code ""}.</li>
 *   <li>A quoted field cannot span several lines (keep summaries on one line).</li>
 *   <li>A UTF-8 byte-order mark (added by Excel) is ignored.</li>
 * </ul>
 */
public final class CsvReader {

    private static final char BYTE_ORDER_MARK = (char) 0xFEFF;

    private CsvReader() {
        // static helpers only
    }

    public static List<CsvRow> read(Path file) throws DataLoadException {
        String fileName = file.getFileName().toString();
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadException("Cannot read " + file.toAbsolutePath() + ": " + e.getMessage(), e);
        }

        List<CsvRow> rows = new ArrayList<CsvRow>();
        List<String> header = null;
        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);
            if (i == 0 && !line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
                line = line.substring(1);
            }
            if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                continue;
            }
            List<String> cells = parseLine(line, fileName, lineNumber);
            if (header == null) {
                header = trimAll(cells);
                checkHeader(header, fileName, lineNumber);
                continue;
            }
            if (cells.size() != header.size()) {
                throw new DataLoadException(fileName + " line " + lineNumber + ": expected " + header.size()
                        + " values but found " + cells.size() + " (check commas; quote text that contains commas)");
            }
            Map<String, String> values = new LinkedHashMap<String, String>();
            for (int c = 0; c < header.size(); c++) {
                values.put(header.get(c), cells.get(c));
            }
            rows.add(new CsvRow(fileName, lineNumber, values));
        }
        if (header == null) {
            throw new DataLoadException(fileName + ": file is empty (a header line is required)");
        }
        return rows;
    }

    /** Splits one CSV line into raw (untrimmed) cells. */
    static List<String> parseLine(String line, String fileName, int lineNumber) throws DataLoadException {
        List<String> cells = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean afterClosingQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                        afterClosingQuote = true;
                    }
                } else {
                    current.append(ch);
                }
            } else if (ch == ',') {
                cells.add(current.toString());
                current.setLength(0);
                afterClosingQuote = false;
            } else if (afterClosingQuote) {
                if (!Character.isWhitespace(ch)) {
                    throw new DataLoadException(fileName + " line " + lineNumber
                            + ": unexpected character after closing quote at position " + (i + 1));
                }
            } else if (ch == '"' && current.toString().trim().isEmpty()) {
                current.setLength(0);
                inQuotes = true;
            } else {
                current.append(ch);
            }
        }
        if (inQuotes) {
            throw new DataLoadException(fileName + " line " + lineNumber + ": unterminated quoted field");
        }
        cells.add(current.toString());
        return cells;
    }

    private static List<String> trimAll(List<String> cells) {
        List<String> result = new ArrayList<String>();
        for (String cell : cells) {
            result.add(cell.trim());
        }
        return result;
    }

    private static void checkHeader(List<String> header, String fileName, int lineNumber) throws DataLoadException {
        Set<String> seen = new HashSet<String>();
        for (String column : header) {
            if (column.isEmpty()) {
                throw new DataLoadException(fileName + " line " + lineNumber + ": empty column name in header");
            }
            if (!seen.add(column)) {
                throw new DataLoadException(fileName + " line " + lineNumber + ": duplicate column '" + column + "'");
            }
        }
    }
}
