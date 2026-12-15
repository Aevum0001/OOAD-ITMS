package itms.entity;

/**
 * Industry supervisor who works at exactly one {@link Company}.
 * Sees placements recorded against them and submits one final evaluation per placement.
 */
public class CompanySupervisor extends User {

    private final Company company;
    private final String jobTitle;

    public CompanySupervisor(String id, String name, String email, Company company, String jobTitle) {
        super(id, name, email);
        this.company = Validation.requireNonNull(company, "Company of company supervisor " + id);
        this.jobTitle = Validation.requireText(jobTitle, "Job title", 100);
    }

    public Company getCompany() {
        return company;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    @Override
    public Role getRole() {
        return Role.COMPANY_SUPERVISOR;
    }

    @Override
    public String getProfileSummary() {
        return jobTitle + " at " + company.getName();
    }
}
