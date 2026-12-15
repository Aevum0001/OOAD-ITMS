package itms.data;

/**
 * Notification sent by {@link DataStore} to its observers after data changes (Observer pattern).
 * Immutable.
 */
public final class DataChangeEvent {

    /** What happened. RELOADED means "everything may have changed" and carries no entity. */
    public enum Kind {
        ADDED,
        UPDATED,
        RELOADED
    }

    private final Kind kind;
    private final Object entity;

    public DataChangeEvent(Kind kind, Object entity) {
        if (kind == null) {
            throw new IllegalArgumentException("kind is required");
        }
        if (kind != Kind.RELOADED && entity == null) {
            throw new IllegalArgumentException("entity is required for " + kind);
        }
        this.kind = kind;
        this.entity = entity;
    }

    public Kind getKind() {
        return kind;
    }

    /** The added/updated entity (Application, Placement, ...); null for RELOADED. */
    public Object getEntity() {
        return entity;
    }

    /**
     * True if this event may affect data of the given type. A RELOADED event concerns every type.
     * Example: {@code if (event.concerns(Application.class)) reloadTable();}
     */
    public boolean concerns(Class<?> type) {
        return kind == Kind.RELOADED || type.isInstance(entity);
    }

    @Override
    public String toString() {
        return "DataChangeEvent[" + kind + (entity == null ? "" : ", " + entity) + "]";
    }
}
