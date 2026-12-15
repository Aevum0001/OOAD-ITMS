package itms.control;

/**
 * Marker used by controller stubs that a module owner has not implemented yet.
 * When you implement a method, delete its {@code throw NotImplemented.yet(...)} line.
 * When no method uses this class any more, delete this file.
 */
final class NotImplemented {

    private NotImplemented() {
    }

    static UnsupportedOperationException yet(String method, String module) {
        return new UnsupportedOperationException(method + " (module: " + module + ")");
    }
}
