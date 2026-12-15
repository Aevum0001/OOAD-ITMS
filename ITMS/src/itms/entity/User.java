package itms.entity;

/**
 * Abstract base class for every sample account (generalisation of the four actors).
 *
 * <p>Inheritance: Student, AcademicSupervisor, CompanySupervisor and Coordinator extend this
 * class. Polymorphism: {@link #getRole()} and {@link #getProfileSummary()} are abstract and
 * are called through a {@code User} reference by the role-selection and dashboard screens.</p>
 *
 * <p>Identity is the ID: two User objects with the same concrete class and ID are equal.</p>
 */
public abstract class User {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 120;

    private final String id;
    private final String name;
    private final String email;

    protected User(String id, String name, String email) {
        this.id = Validation.requireId(id, "User ID");
        this.name = Validation.requireText(name, "Name", MAX_NAME_LENGTH);
        this.email = Validation.optionalText(email, "Email", MAX_EMAIL_LENGTH);
    }

    /** The actor role of this account. */
    public abstract Role getRole();

    /** Role-specific one-line description shown in the dashboard header. */
    public abstract String getProfileSummary();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    /** "Name (ID)" - used by combo boxes and tables. */
    public String getDisplayLabel() {
        return name + " (" + id + ")";
    }

    @Override
    public String toString() {
        return getDisplayLabel();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        return id.equals(((User) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
