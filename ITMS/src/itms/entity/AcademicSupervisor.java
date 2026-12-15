package itms.entity;

/**
 * University staff member assigned by the coordinator to approved placements.
 * Reviews weekly reports and records the company supervisor of each placement.
 */
public class AcademicSupervisor extends User {

    private final String department;

    public AcademicSupervisor(String id, String name, String email, String department) {
        super(id, name, email);
        this.department = Validation.requireText(department, "Department", 100);
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public Role getRole() {
        return Role.ACADEMIC_SUPERVISOR;
    }

    @Override
    public String getProfileSummary() {
        return "Academic Supervisor - " + department;
    }
}
