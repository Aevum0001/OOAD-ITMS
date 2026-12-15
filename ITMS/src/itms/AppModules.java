package itms;

/**
 * The ONE place where each module plugs its dashboard into the application.
 *
 * <p>When your dashboard panel is ready, add one line below (and the import), e.g.</p>
 * <pre>
 * DashboardRegistry.register(Role.STUDENT, Student.class, StudentDashboard::new);
 * DashboardRegistry.register(Role.COORDINATOR, Coordinator.class, CoordinatorDashboard::new);
 * DashboardRegistry.register(Role.ACADEMIC_SUPERVISOR, AcademicSupervisor.class, AcademicSupervisorDashboard::new);
 * DashboardRegistry.register(Role.COMPANY_SUPERVISOR, CompanySupervisor.class, CompanySupervisorDashboard::new);
 * </pre>
 * Roles without a registration show a placeholder, so the program always runs.
 */
public final class AppModules {

    private AppModules() {
    }

    public static void registerAll() {
        // Module owners: add your DashboardRegistry.register(...) line here.
    }
}
