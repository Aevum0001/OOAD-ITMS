package itms.data;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generates readable sequential IDs such as APP001, APP002 per prefix.
 * Every ID added to the DataStore is registered, so new IDs never reuse a loaded number.
 */
public final class IdGenerator {

    private static final Pattern ID_FORMAT = Pattern.compile("([A-Za-z]+)(\\d{1,9})");
    private static final Pattern PREFIX_FORMAT = Pattern.compile("[A-Za-z]{1,10}");

    private final Map<String, Integer> highestByPrefix = new HashMap<String, Integer>();

    /** Records an existing ID. IDs that are not letters followed by digits are ignored. */
    public void register(String id) {
        if (id == null) {
            return;
        }
        Matcher matcher = ID_FORMAT.matcher(id);
        if (!matcher.matches()) {
            return;
        }
        String key = matcher.group(1).toUpperCase(Locale.ROOT);
        int number = Integer.parseInt(matcher.group(2));
        Integer current = highestByPrefix.get(key);
        if (current == null || number > current) {
            highestByPrefix.put(key, number);
        }
    }

    /** Returns the next unused ID for the prefix, zero-padded to at least 3 digits, e.g. "OPP006". */
    public String next(String prefix) {
        if (prefix == null || !PREFIX_FORMAT.matcher(prefix).matches()) {
            throw new IllegalArgumentException("Prefix must be 1-10 letters: " + prefix);
        }
        String key = prefix.toUpperCase(Locale.ROOT);
        Integer current = highestByPrefix.get(key);
        int next = (current == null ? 0 : current) + 1;
        highestByPrefix.put(key, next);
        return prefix + String.format("%03d", next);
    }

    public void clear() {
        highestByPrefix.clear();
    }
}
