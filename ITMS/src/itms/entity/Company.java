package itms.entity;

/** A sample company offering internship opportunities. Editable by the coordinator. */
public class Company {

    public static final int MAX_NAME_LENGTH = 100;

    private final String id;
    private String name;
    private String industry;

    public Company(String id, String name, String industry) {
        this.id = Validation.requireId(id, "Company ID");
        setName(name);
        setIndustry(industry);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = Validation.requireText(name, "Company name", MAX_NAME_LENGTH);
    }

    public String getIndustry() {
        return industry;
    }

    public final void setIndustry(String industry) {
        this.industry = Validation.optionalText(industry, "Industry", 60);
    }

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
        if (!(other instanceof Company)) {
            return false;
        }
        return id.equals(((Company) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
