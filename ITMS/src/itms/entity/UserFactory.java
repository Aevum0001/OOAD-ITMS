package itms.entity;

/**
 * Creates the correct {@link User} subclass for a {@link Role} (Simple Factory idiom).
 *
 * <p>The CSV loader only knows the role column as text; this class is the single place that
 * maps a role to a concrete class, so adding a role means changing one method.</p>
 */
public final class UserFactory {

    private UserFactory() {
        // static factory only
    }

    /**
     * @param detail  programme (Student), department (Academic Supervisor),
     *                job title (Company Supervisor); ignored for Coordinator
     * @param company required for Company Supervisor, must be null for every other role
     */
    public static User create(Role role, String id, String name, String email, String detail, Company company) {
        Validation.requireNonNull(role, "Role");
        if (role != Role.COMPANY_SUPERVISOR && company != null) {
            throw new RuleViolationException("Only a company supervisor can be linked to a company (user " + id + ").");
        }
        switch (role) {
            case STUDENT:
                return new Student(id, name, email, detail);
            case ACADEMIC_SUPERVISOR:
                return new AcademicSupervisor(id, name, email, detail);
            case COMPANY_SUPERVISOR:
                return new CompanySupervisor(id, name, email, company, detail);
            case COORDINATOR:
                return new Coordinator(id, name, email);
            default:
                throw new IllegalArgumentException("Unsupported role: " + role);
        }
    }
}
