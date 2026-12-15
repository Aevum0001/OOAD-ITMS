package itms.entity;

/** Intern. Applies for opportunities and, once approved, submits weekly reports. */
public class Student extends User {

    private final String programme;

    public Student(String id, String name, String email, String programme) {
        super(id, name, email);
        this.programme = Validation.requireText(programme, "Programme", 100);
    }

    public String getProgramme() {
        return programme;
    }

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }

    @Override
    public String getProfileSummary() {
        return "Student - " + programme;
    }
}
