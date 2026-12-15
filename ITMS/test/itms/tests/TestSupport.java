package itms.tests;

import itms.data.CsvDataLoader;
import itms.data.DataLoadException;
import itms.data.DataStore;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Tiny dependency-free test harness (no JUnit needed on the marker's machine).
 * Each test is a named Runnable; a test passes if it returns without throwing.
 */
final class TestSupport {

    /** Fixed "today" so dates in tests are predictable. */
    static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    enum Outcome { PASS, FAIL, NOT_IMPLEMENTED }

    interface Body {
        void run() throws Exception;
    }

    private final List<String> lines = new ArrayList<String>();
    private int passed;
    private int failed;
    private int notImplemented;

    static Path dataDirectory() {
        String override = System.getProperty("itms.data");
        return Paths.get(override != null ? override : "data");
    }

    /** Fresh copy of the sample data before every test, so tests do not affect each other. */
    static DataStore freshStore() throws DataLoadException {
        DataStore store = DataStore.getInstance();
        store.setClock(Clock.fixed(TODAY.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault()));
        new CsvDataLoader(dataDirectory()).loadInto(store);
        return store;
    }

    Outcome run(String name, Body body) {
        Outcome outcome;
        String detail = "";
        try {
            body.run();
            outcome = Outcome.PASS;
        } catch (UnsupportedOperationException e) {
            outcome = Outcome.NOT_IMPLEMENTED;
            detail = e.getMessage();
        } catch (AssertionError e) {
            outcome = Outcome.FAIL;
            detail = e.getMessage();
        } catch (Throwable e) {
            outcome = Outcome.FAIL;
            detail = "unexpected " + e;
        }
        switch (outcome) {
            case PASS:
                passed++;
                break;
            case FAIL:
                failed++;
                break;
            default:
                notImplemented++;
                break;
        }
        String line = String.format("%-16s %s%s", "[" + outcome.name().replace('_', ' ') + "]", name,
                detail.isEmpty() ? "" : "\n                   -> " + detail);
        lines.add(line);
        System.out.println(line);
        return outcome;
    }

    /** Prints totals; exits 1 if anything FAILED (NOT IMPLEMENTED does not fail the build). */
    void finish(String suite) {
        System.out.println();
        System.out.println(suite + ": " + passed + " passed, " + failed + " failed, " + notImplemented + " not implemented");
        System.exit(failed == 0 ? 0 : 1);
    }

    // ---- assertions -------------------------------------------------------------------

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    static void equal(Object expected, Object actual, String what) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(what + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }

    /** Asserts that body throws the given type and returns it (to inspect the message). */
    static <T extends Throwable> T expectThrows(Class<T> type, Body body, String what) {
        try {
            body.run();
        } catch (Throwable e) {
            if (e instanceof UnsupportedOperationException && type != UnsupportedOperationException.class) {
                throw (UnsupportedOperationException) e;
            }
            if (type.isInstance(e)) {
                return type.cast(e);
            }
            throw new AssertionError(what + ": expected " + type.getSimpleName() + " but got " + e);
        }
        throw new AssertionError(what + ": expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
