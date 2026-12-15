package itms.data;

import itms.entity.AcademicSupervisor;
import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.Company;
import itms.entity.CompanySupervisor;
import itms.entity.Coordinator;
import itms.entity.Evaluation;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.Role;
import itms.entity.RuleViolationException;
import itms.entity.Student;
import itms.entity.User;
import itms.entity.Validation;
import itms.entity.WeeklyReport;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Single shared in-memory repository for all ITMS data.
 *
 * <p><b>Singleton:</b> every controller and screen uses {@link #getInstance()}, so they all work
 * on the same objects (an approval made in the coordinator window is the same Application the
 * student window shows).</p>
 *
 * <p><b>Observer (subject):</b> screens register a {@link DataChangeListener}. Every add*()
 * notifies them automatically. After changing an entity in place (approve, assign, review, edit)
 * a controller MUST call {@link #markUpdated(Object)} so open screens refresh.</p>
 *
 * <p>Weekly reports and evaluations are owned by their Placement (composition); the store reaches
 * them through the placements instead of keeping a second copy.</p>
 *
 * <p>Threading: not thread-safe by design. All calls happen on the Swing event thread.
 * All returned lists are new, unmodifiable lists; modify data only through entity methods
 * and the add*() / markUpdated() methods here.</p>
 */
public final class DataStore {

    public static final String COMPANY_PREFIX = "CMP";
    public static final String OPPORTUNITY_PREFIX = "OPP";
    public static final String APPLICATION_PREFIX = "APP";
    public static final String PLACEMENT_PREFIX = "PL";
    public static final String REPORT_PREFIX = "RPT";
    public static final String EVALUATION_PREFIX = "EV";

    private static final Logger LOG = Logger.getLogger(DataStore.class.getName());

    private static DataStore instance;

    private final Map<String, User> users = new LinkedHashMap<String, User>();
    private final Map<String, Company> companies = new LinkedHashMap<String, Company>();
    private final Map<String, Opportunity> opportunities = new LinkedHashMap<String, Opportunity>();
    private final Map<String, Application> applications = new LinkedHashMap<String, Application>();
    private final Map<String, Placement> placements = new LinkedHashMap<String, Placement>();
    private final IdGenerator idGenerator = new IdGenerator();
    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<DataChangeListener>();
    private Clock clock = Clock.systemDefaultZone();
    private boolean eventsSuspended;

    private DataStore() {
        // use getInstance()
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    // =====================================================================================
    // Observer: listener registration and notification
    // =====================================================================================

    public void addListener(DataChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(DataChangeListener listener) {
        listeners.remove(listener);
    }

    /** Number of registered observers (used by tests to check screens unregister). */
    public int getListenerCount() {
        return listeners.size();
    }

    /**
     * Tell open screens that an entity already in the store was changed in place.
     * Call this from controllers after approve()/reject()/cancel(), supervisor assignment,
     * report review, opportunity/company edits, etc.
     */
    public void markUpdated(Object entity) {
        Validation.requireNonNull(entity, "Updated entity");
        fire(new DataChangeEvent(DataChangeEvent.Kind.UPDATED, entity));
    }

    private void fire(DataChangeEvent event) {
        if (eventsSuspended) {
            return;
        }
        for (DataChangeListener listener : listeners) {
            try {
                listener.onDataChanged(event);
            } catch (RuntimeException e) {
                // One faulty screen must not break the controller operation that triggered the event.
                LOG.log(Level.WARNING, "Listener " + listener + " failed on " + event, e);
            }
        }
    }

    /** Used by CsvDataLoader: no per-row events while loading; one RELOADED event at the end. */
    void beginBulkLoad() {
        eventsSuspended = true;
    }

    void endBulkLoad() {
        eventsSuspended = false;
        fire(new DataChangeEvent(DataChangeEvent.Kind.RELOADED, null));
    }

    /** Removes all data and resets ID counters. Listeners stay registered and receive RELOADED. */
    public void clear() {
        users.clear();
        companies.clear();
        opportunities.clear();
        applications.clear();
        placements.clear();
        idGenerator.clear();
        fire(new DataChangeEvent(DataChangeEvent.Kind.RELOADED, null));
    }

    // =====================================================================================
    // Date and ID helpers
    // =====================================================================================

    /** Today's date. Controllers use this instead of LocalDate.now() so tests can fix the date. */
    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /** For tests and demos only. */
    public void setClock(Clock clock) {
        this.clock = Validation.requireNonNull(clock, "Clock");
    }

    public String nextCompanyId() {
        return idGenerator.next(COMPANY_PREFIX);
    }

    public String nextOpportunityId() {
        return idGenerator.next(OPPORTUNITY_PREFIX);
    }

    public String nextApplicationId() {
        return idGenerator.next(APPLICATION_PREFIX);
    }

    public String nextPlacementId() {
        return idGenerator.next(PLACEMENT_PREFIX);
    }

    public String nextReportId() {
        return idGenerator.next(REPORT_PREFIX);
    }

    public String nextEvaluationId() {
        return idGenerator.next(EVALUATION_PREFIX);
    }

    // =====================================================================================
    // Users
    // =====================================================================================

    public void addUser(User user) {
        Validation.requireNonNull(user, "User");
        putUnique(users, user.getId(), user, "user");
        added(user, user.getId());
    }

    public Optional<User> findUser(String id) {
        return Optional.ofNullable(id == null ? null : users.get(id.trim()));
    }

    /** Finds a user only if it is of the requested type, e.g. findUser("S001", Student.class). */
    public <T extends User> Optional<T> findUser(String id, Class<T> type) {
        Optional<User> user = findUser(id);
        if (user.isPresent() && type.isInstance(user.get())) {
            return Optional.of(type.cast(user.get()));
        }
        return Optional.empty();
    }

    public List<User> getUsers() {
        return snapshot(users.values());
    }

    public List<User> getUsersByRole(Role role) {
        List<User> result = new ArrayList<User>();
        for (User user : users.values()) {
            if (user.getRole() == role) {
                result.add(user);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public <T extends User> List<T> getUsersOfType(Class<T> type) {
        List<T> result = new ArrayList<T>();
        for (User user : users.values()) {
            if (type.isInstance(user)) {
                result.add(type.cast(user));
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Student> getStudents() {
        return getUsersOfType(Student.class);
    }

    public List<AcademicSupervisor> getAcademicSupervisors() {
        return getUsersOfType(AcademicSupervisor.class);
    }

    public List<CompanySupervisor> getCompanySupervisors() {
        return getUsersOfType(CompanySupervisor.class);
    }

    public List<Coordinator> getCoordinators() {
        return getUsersOfType(Coordinator.class);
    }

    /** Company supervisors who work at the given company (choices when recording a company supervisor). */
    public List<CompanySupervisor> getCompanySupervisorsAt(Company company) {
        List<CompanySupervisor> result = new ArrayList<CompanySupervisor>();
        for (CompanySupervisor supervisor : getCompanySupervisors()) {
            if (supervisor.getCompany().equals(company)) {
                result.add(supervisor);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // =====================================================================================
    // Companies and opportunities
    // =====================================================================================

    public void addCompany(Company company) {
        Validation.requireNonNull(company, "Company");
        putUnique(companies, company.getId(), company, "company");
        added(company, company.getId());
    }

    public Optional<Company> findCompany(String id) {
        return Optional.ofNullable(id == null ? null : companies.get(id.trim()));
    }

    public List<Company> getCompanies() {
        return snapshot(companies.values());
    }

    public void addOpportunity(Opportunity opportunity) {
        Validation.requireNonNull(opportunity, "Opportunity");
        requireStored(companies, opportunity.getCompany().getId(), opportunity.getCompany(), "Company");
        putUnique(opportunities, opportunity.getId(), opportunity, "opportunity");
        added(opportunity, opportunity.getId());
    }

    public Optional<Opportunity> findOpportunity(String id) {
        return Optional.ofNullable(id == null ? null : opportunities.get(id.trim()));
    }

    public List<Opportunity> getOpportunities() {
        return snapshot(opportunities.values());
    }

    public List<Opportunity> getOpportunitiesOf(Company company) {
        List<Opportunity> result = new ArrayList<Opportunity>();
        for (Opportunity opportunity : opportunities.values()) {
            if (opportunity.getCompany().equals(company)) {
                result.add(opportunity);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** Number of APPROVED applications for the opportunity (= slots used). */
    public int countApprovedApplications(Opportunity opportunity) {
        int count = 0;
        for (Application application : applications.values()) {
            if (application.getOpportunity().equals(opportunity) && application.isApproved()) {
                count++;
            }
        }
        return count;
    }

    /** capacity - approved, never negative. */
    public int getRemainingCapacity(Opportunity opportunity) {
        return Math.max(0, opportunity.getCapacity() - countApprovedApplications(opportunity));
    }

    /** True when approved count >= capacity (the brief's capacity rule). */
    public boolean isFull(Opportunity opportunity) {
        return countApprovedApplications(opportunity) >= opportunity.getCapacity();
    }

    // =====================================================================================
    // Applications
    // =====================================================================================

    public void addApplication(Application application) {
        Validation.requireNonNull(application, "Application");
        requireStored(users, application.getStudent().getId(), application.getStudent(), "Student");
        requireStored(opportunities, application.getOpportunity().getId(), application.getOpportunity(), "Opportunity");
        putUnique(applications, application.getId(), application, "application");
        added(application, application.getId());
    }

    public Optional<Application> findApplication(String id) {
        return Optional.ofNullable(id == null ? null : applications.get(id.trim()));
    }

    public List<Application> getApplications() {
        return snapshot(applications.values());
    }

    public List<Application> getApplicationsOf(Student student) {
        List<Application> result = new ArrayList<Application>();
        for (Application application : applications.values()) {
            if (application.getStudent().equals(student)) {
                result.add(application);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Application> getApplicationsFor(Opportunity opportunity) {
        List<Application> result = new ArrayList<Application>();
        for (Application application : applications.values()) {
            if (application.getOpportunity().equals(opportunity)) {
                result.add(application);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Application> getApplicationsWithStatus(ApplicationStatus status) {
        List<Application> result = new ArrayList<Application>();
        for (Application application : applications.values()) {
            if (application.getStatus() == status) {
                result.add(application);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // =====================================================================================
    // Placements
    // =====================================================================================

    /** The application must already be APPROVED (checked by Placement) and stored here. */
    public void addPlacement(Placement placement) {
        Validation.requireNonNull(placement, "Placement");
        Application application = placement.getApplication();
        requireStored(applications, application.getId(), application, "Application");
        if (findPlacementFor(application).isPresent()) {
            throw new RuleViolationException("Application " + application.getId() + " already has a placement.");
        }
        putUnique(placements, placement.getId(), placement, "placement");
        added(placement, placement.getId());
    }

    public Optional<Placement> findPlacement(String id) {
        return Optional.ofNullable(id == null ? null : placements.get(id.trim()));
    }

    public List<Placement> getPlacements() {
        return snapshot(placements.values());
    }

    public Optional<Placement> findPlacementFor(Application application) {
        for (Placement placement : placements.values()) {
            if (placement.getApplication().equals(application)) {
                return Optional.of(placement);
            }
        }
        return Optional.empty();
    }

    /** The student's current placement (a student holds at most one approved placement). */
    public Optional<Placement> findPlacementOf(Student student) {
        for (Placement placement : placements.values()) {
            if (placement.getStudent().equals(student) && placement.getApplication().isApproved()) {
                return Optional.of(placement);
            }
        }
        return Optional.empty();
    }

    public List<Placement> getPlacementsSupervisedBy(AcademicSupervisor supervisor) {
        List<Placement> result = new ArrayList<Placement>();
        for (Placement placement : placements.values()) {
            if (placement.isSupervisedBy(supervisor)) {
                result.add(placement);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** Placements visible to a company supervisor: those recorded against them. */
    public List<Placement> getPlacementsOf(CompanySupervisor supervisor) {
        List<Placement> result = new ArrayList<Placement>();
        for (Placement placement : placements.values()) {
            if (placement.isCompanySupervisedBy(supervisor)) {
                result.add(placement);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public List<Placement> getPlacementsWithoutAcademicSupervisor() {
        List<Placement> result = new ArrayList<Placement>();
        for (Placement placement : placements.values()) {
            if (!placement.hasAcademicSupervisor()) {
                result.add(placement);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // =====================================================================================
    // Weekly reports (owned by Placement)
    // =====================================================================================

    /**
     * Attaches the report to its placement and notifies screens. Duplicate-week and revision
     * rules must be checked by the report controller before calling this.
     */
    public void addReport(WeeklyReport report) {
        Validation.requireNonNull(report, "Weekly report");
        Placement placement = report.getPlacement();
        requireStored(placements, placement.getId(), placement, "Placement");
        if (findReport(report.getId()).isPresent()) {
            throw new RuleViolationException("Duplicate report ID: " + report.getId());
        }
        placement.addReport(report);
        added(report, report.getId());
    }

    public Optional<WeeklyReport> findReport(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String key = id.trim();
        for (Placement placement : placements.values()) {
            for (WeeklyReport report : placement.getReports()) {
                if (report.getId().equals(key)) {
                    return Optional.of(report);
                }
            }
        }
        return Optional.empty();
    }

    public List<WeeklyReport> getReports() {
        List<WeeklyReport> result = new ArrayList<WeeklyReport>();
        for (Placement placement : placements.values()) {
            result.addAll(placement.getReports());
        }
        return Collections.unmodifiableList(result);
    }

    public List<WeeklyReport> getReportsWithStatus(ReportStatus status) {
        List<WeeklyReport> result = new ArrayList<WeeklyReport>();
        for (WeeklyReport report : getReports()) {
            if (report.getStatus() == status) {
                result.add(report);
            }
        }
        return Collections.unmodifiableList(result);
    }

    // =====================================================================================
    // Evaluations (owned by Placement)
    // =====================================================================================

    /**
     * Attaches the evaluation to its placement (which rejects a second one) and notifies screens.
     * Permission checks (assigned company supervisor only) belong to the evaluation controller.
     */
    public void addEvaluation(Evaluation evaluation) {
        Validation.requireNonNull(evaluation, "Evaluation");
        Placement placement = evaluation.getPlacement();
        requireStored(placements, placement.getId(), placement, "Placement");
        if (findEvaluation(evaluation.getId()).isPresent()) {
            throw new RuleViolationException("Duplicate evaluation ID: " + evaluation.getId());
        }
        placement.attachEvaluation(evaluation);
        added(evaluation, evaluation.getId());
    }

    public Optional<Evaluation> findEvaluation(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String key = id.trim();
        for (Evaluation evaluation : getEvaluations()) {
            if (evaluation.getId().equals(key)) {
                return Optional.of(evaluation);
            }
        }
        return Optional.empty();
    }

    public List<Evaluation> getEvaluations() {
        List<Evaluation> result = new ArrayList<Evaluation>();
        for (Placement placement : placements.values()) {
            if (placement.hasEvaluation()) {
                result.add(placement.getEvaluation().get());
            }
        }
        return Collections.unmodifiableList(result);
    }

    // =====================================================================================
    // Internal helpers
    // =====================================================================================

    private <T> void putUnique(Map<String, T> map, String id, T value, String label) {
        if (map.containsKey(id)) {
            throw new RuleViolationException("Duplicate " + label + " ID: " + id);
        }
        map.put(id, value);
    }

    /** Referential integrity: the referenced object must be the instance held by this store. */
    private <T> void requireStored(Map<String, ? super T> map, String id, T value, String label) {
        if (map.get(id) != value) {
            throw new IllegalArgumentException(label + " " + id + " is not in the data store. Add it first.");
        }
    }

    private void added(Object entity, String id) {
        idGenerator.register(id);
        fire(new DataChangeEvent(DataChangeEvent.Kind.ADDED, entity));
    }

    private static <T> List<T> snapshot(java.util.Collection<T> values) {
        return Collections.unmodifiableList(new ArrayList<T>(values));
    }
}
