package itms.entity;

/**
 * A position offered by a company, with a capacity (number of internship slots).
 *
 * <p>The number of slots already used is NOT stored here: it is derived from the approved
 * applications in the DataStore ({@code DataStore.countApprovedApplications(opportunity)}),
 * so it can never drift out of sync.</p>
 */
public class Opportunity {

    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 100;

    private final String id;
    private Company company;
    private String position;
    private int capacity;

    public Opportunity(String id, Company company, String position, int capacity) {
        this.id = Validation.requireId(id, "Opportunity ID");
        setCompany(company);
        setPosition(position);
        setCapacity(capacity);
    }

    public String getId() {
        return id;
    }

    public Company getCompany() {
        return company;
    }

    public final void setCompany(Company company) {
        this.company = Validation.requireNonNull(company, "Company");
    }

    public String getPosition() {
        return position;
    }

    public final void setPosition(String position) {
        this.position = Validation.requireText(position, "Position", 100);
    }

    public int getCapacity() {
        return capacity;
    }

    /**
     * Range check only. Whether the new capacity is below the number of already-approved
     * placements is a workflow rule checked by the coordinator's controller.
     */
    public final void setCapacity(int capacity) {
        this.capacity = Validation.requireRange(capacity, MIN_CAPACITY, MAX_CAPACITY, "Capacity");
    }

    /** "Position @ Company (ID)" */
    public String getDisplayLabel() {
        return position + " @ " + company.getName() + " (" + id + ")";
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
        if (!(other instanceof Opportunity)) {
            return false;
        }
        return id.equals(((Opportunity) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
