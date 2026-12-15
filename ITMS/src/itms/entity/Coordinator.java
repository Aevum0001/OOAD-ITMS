package itms.entity;

/**
 * Industrial Training Coordinator. Manages companies and opportunities, approves or rejects
 * applications, assigns academic supervisors and views the summary.
 */
public class Coordinator extends User {

    public Coordinator(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    public Role getRole() {
        return Role.COORDINATOR;
    }

    @Override
    public String getProfileSummary() {
        return Role.COORDINATOR.getDisplayName();
    }
}
