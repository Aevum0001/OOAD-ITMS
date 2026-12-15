package itms.data;

import itms.entity.AcademicSupervisor;
import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.Company;
import itms.entity.CompanySupervisor;
import itms.entity.Evaluation;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.Role;
import itms.entity.RuleViolationException;
import itms.entity.Student;
import itms.entity.User;
import itms.entity.UserFactory;
import itms.entity.WeeklyReport;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Loads the sample data CSV files from a folder into the {@link DataStore}.
 *
 * <p>Load order follows the references: companies, users, opportunities, applications,
 * placements, reports, evaluations. Every reference and status is checked, so a typo in the
 * sample data fails fast with "file line N: reason" instead of breaking a screen later.
 * If loading fails, the store is left empty.</p>
 *
 * <p>companies.csv and users.csv are required; the other files are optional.</p>
 */
public final class CsvDataLoader {

    public static final String COMPANIES_FILE = "companies.csv";
    public static final String USERS_FILE = "users.csv";
    public static final String OPPORTUNITIES_FILE = "opportunities.csv";
    public static final String APPLICATIONS_FILE = "applications.csv";
    public static final String PLACEMENTS_FILE = "placements.csv";
    public static final String REPORTS_FILE = "reports.csv";
    public static final String EVALUATIONS_FILE = "evaluations.csv";

    private final Path dataDirectory;

    public CsvDataLoader(Path dataDirectory) {
        if (dataDirectory == null) {
            throw new IllegalArgumentException("dataDirectory is required");
        }
        this.dataDirectory = dataDirectory;
    }

    /** Clears the store and loads all files. On failure the store is cleared again and the error rethrown. */
    public void loadInto(DataStore store) throws DataLoadException {
        if (!Files.isDirectory(dataDirectory)) {
            throw new DataLoadException("Data folder not found: " + dataDirectory.toAbsolutePath()
                    + " (run the program from the project folder, or pass the data folder as the first argument)");
        }
        store.beginBulkLoad();
        boolean success = false;
        try {
            store.clear();
            loadCompanies(store);
            loadUsers(store);
            loadOpportunities(store);
            loadApplications(store);
            loadPlacements(store);
            loadReports(store);
            loadEvaluations(store);
            checkCrossFileRules(store);
            success = true;
        } finally {
            if (!success) {
                store.clear();
            }
            store.endBulkLoad();
        }
    }

    // ------------------------------------------------------------------------------------

    private void loadCompanies(DataStore store) throws DataLoadException {
        for (CsvRow row : rows(COMPANIES_FILE, true)) {
            try {
                store.addCompany(new Company(row.require("id"), row.require("name"), row.optional("industry")));
            } catch (RuleViolationException e) {
                throw row.error(e.getMessage());
            }
        }
    }

    private void loadUsers(DataStore store) throws DataLoadException {
        for (CsvRow row : rows(USERS_FILE, true)) {
            Role role = parseEnum(Role.class, row, "role");
            String companyId = row.optional("companyId");
            Company company = null;
            if (role == Role.COMPANY_SUPERVISOR) {
                if (companyId.isEmpty()) {
                    throw row.error("a COMPANY_SUPERVISOR needs a companyId");
                }
                company = existing(store.findCompany(companyId), row, "company", companyId);
            } else if (!companyId.isEmpty()) {
                throw row.error("companyId must be empty for role " + role.name());
            }
            try {
                User user = UserFactory.create(role, row.require("id"), row.require("name"),
                        row.optional("email"), row.optional("detail"), company);
                store.addUser(user);
            } catch (RuleViolationException e) {
                throw row.error(e.getMessage());
            }
        }
    }

    private void loadOpportunities(DataStore store) throws DataLoadException {
        for (CsvRow row : rows(OPPORTUNITIES_FILE, false)) {
            Company company = existing(store.findCompany(row.require("companyId")), row, "company", row.require("companyId"));
            try {
                store.addOpportunity(new Opportunity(row.require("id"), company, row.require("position"),
                        row.requireInt("capacity")));
            } catch (RuleViolationException e) {
                throw row.error(e.getMessage());
            }
        }
    }

    private void loadApplications(DataStore store) throws DataLoadException {
        for (CsvRow row : rows(APPLICATIONS_FILE, false)) {
            String studentId = row.require("studentId");
            Student student = existing(store.findUser(studentId, Student.class), row, "student", studentId);
            String opportunityId = row.require("opportunityId");
            Opportunity opportunity = existing(store.findOpportunity(opportunityId), row, "opportunity", opportunityId);
            ApplicationStatus status = parseEnum(ApplicationStatus.class, row, "status");
            LocalDate appliedOn = row.requireDate("appliedOn");
            LocalDate decidedOn = row.optionalDate("decidedOn");
            if (status == ApplicationStatus.PENDING && decidedOn != null) {
                throw row.error("a PENDING application must not have a decidedOn date");
            }
            if (status != ApplicationStatus.PENDING && decidedOn == null) {
                throw row.error("a " + status.name() + " application needs a decidedOn date");
            }
            if (decidedOn != null && decidedOn.isBefore(appliedOn)) {
                throw row.error("decidedOn is before appliedOn");
            }
            try {
                store.addApplication(new Application(row.require("id"), student, opportunity, status, appliedOn, decidedOn));
            } catch (RuleViolationException e) {
                throw row.error(e.getMessage());
            }
        }
    }

    private void loadPlacements(DataStore store) throws DataLoadException {
        for (CsvRow row : rows(PLACEMENTS_FILE, false)) {
            String applicationId = row.require("applicationId");
            Application application = existing(store.findApplication(applicationId), row, "application", applicationId);
            String academicId = row.optional("academicSupervisorId");
            String companySupId = row.optional("companySupervisorId");
            if (!companySupId.isEmpty() && academicId.isEmpty()) {
                throw row.error("a company supervisor is recorded by the academic supervisor, so academicSupervisorId is required too");
            }
            try {
                Placement placement = new Placement(row.require("id"), application, row.requireDate("startDate"));
                if (!academicId.isEmpty()) {
                    placement.assignAcademicSupervisor(
                            existing(store.findUser(academicId, AcademicSupervisor.class), row, "academic supervisor", academicId));
                }
                if (!companySupId.isEmpty()) {
                    placement.assignCompanySupervisor(
                            existing(store.findUser(companySupId, CompanySupervisor.class), row, "company supervisor", companySupId));
                }
                store.addPlacement(placement);
            } catch (RuleViolationException e) {
                throw row.error(e.getMessage());
            }
        }
    }

    /** Also checks the duplicate-week rule, so the sample data obeys the same rule as the application. */
    private void loadReports(DataStore store) throws DataLoadException {
        for (CsvRow row : rows(REPORTS_FILE, false)) {
            String placementId = row.require("placementId");
            Placement placement = existing(store.findPlacement(placementId), row, "placement", placementId);
            int week = row.requireInt("weekNumber");
            String revisionOfId = row.optional("revisionOfId");
            WeeklyReport revisionOf = null;
            if (!revisionOfId.isEmpty()) {
                revisionOf = existing(store.findReport(revisionOfId), row, "report (revisionOfId must refer to an earlier row)", revisionOfId);
            }
            Optional<WeeklyReport> latestForWeek = placement.getLatestReportForWeek(week);
            if (latestForWeek.isPresent()) {
                if (revisionOf == null) {
                    throw row.error("week " + week + " already has report " + latestForWeek.get().getId()
                            + "; a second report for the same week must be a revision (set revisionOfId)");
                }
                if (revisionOf != latestForWeek.get() || revisionOf.getStatus() != ReportStatus.REVISION_REQUIRED) {
                    throw row.error("a revision must revise the latest report of the week and that report must be REVISION_REQUIRED");
                }
            } else if (revisionOf != null) {
                throw row.error("revisionOfId is set but week " + week + " has no earlier report");
            }
            ReportStatus status = parseEnum(ReportStatus.class, row, "status");
            LocalDate reviewedOn = row.optionalDate("reviewedOn");
            String feedback = row.optional("feedback");
            if (status != ReportStatus.PENDING) {
                if (!placement.hasAcademicSupervisor()) {
                    throw row.error("only a placement with an academic supervisor can have reviewed reports");
                }
                if (reviewedOn == null) {
                    throw row.error("a " + status.name() + " report needs a reviewedOn date");
                }
            } else if (reviewedOn != null) {
                throw row.error("a PENDING report must not have a reviewedOn date");
            }
            try {
                WeeklyReport report = new WeeklyReport(row.require("id"), placement, week,
                        row.require("activitySummary"), row.requireDate("submittedOn"), revisionOf);
                if (status != ReportStatus.PENDING || !feedback.isEmpty()) {
                    report.review(status, feedback, reviewedOn);
                }
                store.addReport(report);
            } catch (RuleViolationException e) {
                throw row.error(e.getMessage());
            }
        }
    }

    private void loadEvaluations(DataStore store) throws DataLoadException {
        for (CsvRow row : rows(EVALUATIONS_FILE, false)) {
            String placementId = row.require("placementId");
            Placement placement = existing(store.findPlacement(placementId), row, "placement", placementId);
            String evaluatorId = row.require("evaluatorId");
            CompanySupervisor evaluator = existing(store.findUser(evaluatorId, CompanySupervisor.class), row,
                    "company supervisor", evaluatorId);
            if (!placement.isCompanySupervisedBy(evaluator)) {
                throw row.error(evaluatorId + " is not the company supervisor recorded for placement " + placementId);
            }
            try {
                store.addEvaluation(new Evaluation(row.require("id"), placement, evaluator,
                        row.requireInt("workPerformance"), row.requireInt("professionalism"),
                        row.requireInt("communication"), row.require("comment"), row.requireDate("submittedOn")));
            } catch (RuleViolationException e) {
                throw row.error(e.getMessage());
            }
        }
    }

    /** Rules that span files: every approved application has a placement, capacity, one approval per student. */
    private void checkCrossFileRules(DataStore store) throws DataLoadException {
        Map<Student, Application> approvedByStudent = new HashMap<Student, Application>();
        for (Application application : store.getApplicationsWithStatus(ApplicationStatus.APPROVED)) {
            if (!store.findPlacementFor(application).isPresent()) {
                throw new DataLoadException(PLACEMENTS_FILE + ": approved application " + application.getId()
                        + " has no placement row");
            }
            Application previous = approvedByStudent.put(application.getStudent(), application);
            if (previous != null) {
                throw new DataLoadException(APPLICATIONS_FILE + ": student " + application.getStudent().getId()
                        + " has two approved applications (" + previous.getId() + ", " + application.getId() + ")");
            }
        }
        for (Opportunity opportunity : store.getOpportunities()) {
            int approved = store.countApprovedApplications(opportunity);
            if (approved > opportunity.getCapacity()) {
                throw new DataLoadException(OPPORTUNITIES_FILE + ": " + opportunity.getId() + " has " + approved
                        + " approved applications but capacity " + opportunity.getCapacity());
            }
        }
    }

    // ------------------------------------------------------------------------------------

    private List<CsvRow> rows(String fileName, boolean required) throws DataLoadException {
        Path file = dataDirectory.resolve(fileName);
        if (!Files.exists(file)) {
            if (required) {
                throw new DataLoadException("Required file missing: " + file.toAbsolutePath());
            }
            return Collections.<CsvRow>emptyList();
        }
        return CsvReader.read(file);
    }

    private static <T> T existing(Optional<T> value, CsvRow row, String what, String id) throws DataLoadException {
        if (!value.isPresent()) {
            throw row.error("unknown " + what + " '" + id + "'");
        }
        return value.get();
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, CsvRow row, String column) throws DataLoadException {
        String raw = row.require(column);
        try {
            return Enum.valueOf(type, raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            StringBuilder allowed = new StringBuilder();
            for (E constant : type.getEnumConstants()) {
                allowed.append(allowed.length() == 0 ? "" : "|").append(constant.name());
            }
            throw row.error("column '" + column + "' must be one of " + allowed + " (was \"" + raw + "\")");
        }
    }
}
