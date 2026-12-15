package itms.tests;

import itms.data.CsvDataLoader;
import itms.data.DataChangeEvent;
import itms.data.DataChangeListener;
import itms.data.DataLoadException;
import itms.data.DataStore;
import itms.data.IdGenerator;
import itms.entity.AcademicSupervisor;
import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.Company;
import itms.entity.CompanySupervisor;
import itms.entity.Coordinator;
import itms.entity.Evaluation;
import itms.entity.EvaluationCriterion;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.Role;
import itms.entity.RuleViolationException;
import itms.entity.Student;
import itms.entity.User;
import itms.entity.UserFactory;
import itms.entity.WeeklyReport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import static itms.tests.TestSupport.check;
import static itms.tests.TestSupport.equal;
import static itms.tests.TestSupport.expectThrows;
import static itms.tests.TestSupport.freshStore;

/**
 * Self-tests for the shared model, data store, CSV loader and observer wiring
 * (the integration lead's deliverable). These must always pass.
 *
 * Run: java -cp out itms.tests.ModelSelfTests   (from the project folder)
 */
public final class ModelSelfTests {

    private ModelSelfTests() {
    }

    public static void main(String[] args) {
        TestSupport t = new TestSupport();
        System.out.println("== Shared model self-tests ==");

        t.run("Sample data loads with expected counts", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                equal(15, s.getUsers().size(), "users");
                equal(6, s.getStudents().size(), "students");
                equal(3, s.getAcademicSupervisors().size(), "academic supervisors");
                equal(5, s.getCompanySupervisors().size(), "company supervisors");
                equal(1, s.getCoordinators().size(), "coordinators");
                equal(4, s.getCompanies().size(), "companies");
                equal(5, s.getOpportunities().size(), "opportunities");
                equal(9, s.getApplications().size(), "applications");
                equal(3, s.getPlacements().size(), "placements");
                equal(3, s.getReports().size(), "reports");
                equal(1, s.getEvaluations().size(), "evaluations");
            }
        });

        t.run("Polymorphism: every User subclass reports its own role and summary", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                for (User u : s.getUsers()) {
                    check(u.getProfileSummary() != null && !u.getProfileSummary().isEmpty(), "summary for " + u);
                }
                equal(Role.STUDENT, s.findUser("S001").get().getRole(), "S001 role");
                equal(Role.ACADEMIC_SUPERVISOR, s.findUser("A001").get().getRole(), "A001 role");
                equal(Role.COMPANY_SUPERVISOR, s.findUser("C001").get().getRole(), "C001 role");
                equal(Role.COORDINATOR, s.findUser("CO001").get().getRole(), "CO001 role");
                check(s.findUser("C001", CompanySupervisor.class).isPresent(), "typed find");
                check(!s.findUser("C001", Student.class).isPresent(), "typed find wrong type is empty");
                equal(6, s.getUsersByRole(Role.STUDENT).size(), "getUsersByRole");
            }
        });

        t.run("UserFactory creates the right subclass and checks company link", new TestSupport.Body() {
            public void run() throws Exception {
                Company c = new Company("X1", "X Corp", "Test");
                check(UserFactory.create(Role.STUDENT, "U1", "A", "", "SE", null) instanceof Student, "student");
                check(UserFactory.create(Role.ACADEMIC_SUPERVISOR, "U2", "B", "", "FCI", null) instanceof AcademicSupervisor, "academic");
                check(UserFactory.create(Role.COMPANY_SUPERVISOR, "U3", "C", "", "Lead", c) instanceof CompanySupervisor, "company sup");
                check(UserFactory.create(Role.COORDINATOR, "U4", "D", "", "", null) instanceof Coordinator, "coordinator");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        UserFactory.create(Role.COMPANY_SUPERVISOR, "U5", "E", "", "Lead", null);
                    }
                }, "company supervisor without company");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        UserFactory.create(Role.STUDENT, "U6", "F", "", "SE", new Company("X2", "Y", ""));
                    }
                }, "student with company");
            }
        });

        t.run("Validation rejects blank names, bad IDs, out-of-range capacity", new TestSupport.Body() {
            public void run() throws Exception {
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new Student("S9", "   ", "", "SE");
                    }
                }, "blank name");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new Student("S 9", "Name", "", "SE");
                    }
                }, "ID with space");
                final Company c = new Company("X1", "X Corp", "");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new Opportunity("O1", c, "Intern", 0);
                    }
                }, "capacity 0");
                final Opportunity o = new Opportunity("O2", c, "Intern", 1);
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        o.setCapacity(101);
                    }
                }, "capacity 101");
                equal(1, o.getCapacity(), "capacity unchanged after failed set");
            }
        });

        t.run("Application state machine: only PENDING can change", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                final Application approved = s.findApplication("APP001").get();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        approved.approve(TestSupport.TODAY);
                    }
                }, "approve an APPROVED application");
                final Application cancelled = s.findApplication("APP002").get();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        cancelled.reject(TestSupport.TODAY);
                    }
                }, "reject a CANCELLED application");
                Application pending = s.findApplication("APP008").get();
                pending.reject(TestSupport.TODAY);
                equal(ApplicationStatus.REJECTED, pending.getStatus(), "status after reject");
                equal(TestSupport.TODAY, pending.getDecidedOn(), "decidedOn");
            }
        });

        t.run("Placement: only from APPROVED application; delegates to application", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new Placement("PLX", s.findApplication("APP005").get(), TestSupport.TODAY);
                    }
                }, "placement from PENDING application");
                Placement p = s.findPlacement("PL001").get();
                equal("S001", p.getStudent().getId(), "delegated student");
                equal("CMP001", p.getCompany().getId(), "delegated company");
                equal("OPP001", p.getOpportunity().getId(), "delegated opportunity");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        s.addPlacement(new Placement("PL999", s.findApplication("APP001").get(), TestSupport.TODAY));
                    }
                }, "second placement for same application");
            }
        });

        t.run("Placement: company supervisor must work at the placement's company", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final Placement pl001 = s.findPlacement("PL001").get();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        pl001.assignCompanySupervisor(s.findUser("C003", CompanySupervisor.class).get());
                    }
                }, "C003 (Kopi Data) on a TechNova placement");
                equal("C001", pl001.getCompanySupervisor().getId(), "unchanged");
            }
        });

        t.run("Evaluation: scores 1-5 and comment are validated", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                final Placement p = s.findPlacement("PL001").get();
                final CompanySupervisor c = s.findUser("C001", CompanySupervisor.class).get();
                for (final int bad : new int[] {0, 6, -1}) {
                    expectThrows(RuleViolationException.class, new TestSupport.Body() {
                        public void run() {
                            new Evaluation("EVX", p, c, bad, 3, 3, "ok", TestSupport.TODAY);
                        }
                    }, "score " + bad);
                }
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new Evaluation("EVX", p, c, 3, 3, 3, "  ", TestSupport.TODAY);
                    }
                }, "blank comment");
                Evaluation e = new Evaluation("EVX", p, c, 5, 4, 3, "ok", TestSupport.TODAY);
                equal(12, e.getTotalScore(), "total");
                equal(4.0, e.getAverageScore(), "average");
                equal(4, e.getScore(EvaluationCriterion.PROFESSIONALISM), "criterion lookup");
            }
        });

        t.run("Placement holds at most one evaluation (store unchanged on second)", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final Placement p = s.findPlacement("PL002").get();
                final CompanySupervisor c = s.findUser("C002", CompanySupervisor.class).get();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        s.addEvaluation(new Evaluation(s.nextEvaluationId(), p, c, 1, 1, 1, "again", TestSupport.TODAY));
                    }
                }, "second evaluation");
                equal(1, s.getEvaluations().size(), "evaluation count");
                equal("EV001", p.getEvaluation().get().getId(), "original kept");
            }
        });

        t.run("WeeklyReport: revision must be same placement and week; review sets status", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final Placement pl002 = s.findPlacement("PL002").get();
                final WeeklyReport rpt003 = s.findReport("RPT003").get();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new WeeklyReport("RX", pl002, 2, "text", TestSupport.TODAY, rpt003);
                    }
                }, "revision for another week");
                WeeklyReport rev = new WeeklyReport(s.nextReportId(), pl002, 1, "More detail", TestSupport.TODAY, rpt003);
                s.addReport(rev);
                check(rev.isRevision(), "isRevision");
                equal(rev, pl002.getLatestReportForWeek(1).get(), "latest report for week 1");
                equal(2, pl002.getReportsForWeek(1).size(), "reports for week 1");
                rev.review(ReportStatus.REVIEWED, "Thanks", TestSupport.TODAY);
                equal(ReportStatus.REVIEWED, rev.getStatus(), "status");
                equal(TestSupport.TODAY, rev.getReviewedOn(), "reviewedOn");
                rev.review(ReportStatus.PENDING, "", null);
                equal(null, rev.getReviewedOn(), "reviewedOn cleared for PENDING");
            }
        });

        t.run("Capacity queries derive used slots from approved applications", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                Opportunity opp001 = s.findOpportunity("OPP001").get();
                Opportunity opp002 = s.findOpportunity("OPP002").get();
                Opportunity opp003 = s.findOpportunity("OPP003").get();
                equal(1, s.countApprovedApplications(opp001), "OPP001 approved");
                equal(1, s.getRemainingCapacity(opp001), "OPP001 remaining");
                check(s.isFull(opp002), "OPP002 full");
                check(s.isFull(s.findOpportunity("OPP004").get()), "OPP004 full");
                equal(2, s.getRemainingCapacity(opp003), "OPP003 remaining");
                check(!s.isFull(opp003), "OPP003 not full");
            }
        });

        t.run("Store queries used by the four dashboards", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                Student s001 = s.findUser("S001", Student.class).get();
                equal("PL001", s.findPlacementOf(s001).get().getId(), "placement of S001");
                check(!s.findPlacementOf(s.findUser("S003", Student.class).get()).isPresent(), "S003 has none");
                equal(2, s.getApplicationsOf(s001).size(), "applications of S001");
                equal(Arrays.asList("PL001"), ids(s.getPlacementsOf(s.findUser("C001", CompanySupervisor.class).get())), "C001 placements");
                equal(Arrays.asList("PL002"), ids(s.getPlacementsSupervisedBy(s.findUser("A002", AcademicSupervisor.class).get())), "A002 placements");
                equal(Arrays.asList("PL003"), ids(s.getPlacementsWithoutAcademicSupervisor()), "unassigned placements");
                equal(2, s.getCompanySupervisorsAt(s.findCompany("CMP001").get()).size(), "supervisors at CMP001");
                equal(4, s.getApplicationsWithStatus(ApplicationStatus.PENDING).size(), "pending applications");
                equal(1, s.getReportsWithStatus(ReportStatus.REVIEWED).size(), "reviewed reports");
                equal(2, s.getApplicationsFor(s.findOpportunity("OPP002").get()).size(), "applications for OPP002");
            }
        });

        t.run("Returned lists are read-only", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                expectThrows(UnsupportedOperationException.class, new TestSupport.Body() {
                    public void run() {
                        s.getApplications().clear();
                    }
                }, "getApplications().clear()");
                final Placement p = s.findPlacement("PL001").get();
                expectThrows(UnsupportedOperationException.class, new TestSupport.Body() {
                    public void run() {
                        p.getReports().clear();
                    }
                }, "getReports().clear()");
                equal(9, s.getApplications().size(), "applications intact");
            }
        });

        t.run("ID generator continues after loaded IDs", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                equal("CMP005", s.nextCompanyId(), "company");
                equal("OPP006", s.nextOpportunityId(), "opportunity");
                equal("APP010", s.nextApplicationId(), "application");
                equal("APP011", s.nextApplicationId(), "application again");
                equal("PL004", s.nextPlacementId(), "placement");
                equal("RPT004", s.nextReportId(), "report");
                equal("EV002", s.nextEvaluationId(), "evaluation");
                IdGenerator g = new IdGenerator();
                g.register("APP7");
                g.register("weird-id");
                equal("APP008", g.next("APP"), "after APP7");
            }
        });

        t.run("Referential integrity: cannot add objects that reference unknown data", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                expectThrows(IllegalArgumentException.class, new TestSupport.Body() {
                    public void run() {
                        s.addOpportunity(new Opportunity("OPP900", new Company("CMP900", "Ghost", ""), "Intern", 1));
                    }
                }, "opportunity of unknown company");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        s.addCompany(new Company("CMP001", "Duplicate", ""));
                    }
                }, "duplicate company ID");
            }
        });

        t.run("Observer: listeners get ADDED/UPDATED/RELOADED; removed ones do not", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                final List<DataChangeEvent> events = new ArrayList<DataChangeEvent>();
                DataChangeListener recorder = new DataChangeListener() {
                    public void onDataChanged(DataChangeEvent event) {
                        events.add(event);
                    }
                };
                DataChangeListener faulty = new DataChangeListener() {
                    public void onDataChanged(DataChangeEvent event) {
                        throw new IllegalStateException("broken screen");
                    }
                };
                int before = s.getListenerCount();
                // The store logs a warning for the deliberately faulty listener; silence it for this test.
                Logger storeLog = Logger.getLogger(DataStore.class.getName());
                Level previousLevel = storeLog.getLevel();
                storeLog.setLevel(Level.OFF);
                s.addListener(faulty);
                s.addListener(recorder);
                s.addListener(recorder);
                equal(before + 2, s.getListenerCount(), "no duplicate registration");
                Company c = new Company(s.nextCompanyId(), "New Co", "IT");
                s.addCompany(c);
                c.setName("Renamed Co");
                s.markUpdated(c);
                new CsvDataLoader(TestSupport.dataDirectory()).loadInto(s);
                equal(3, events.size(), "events received despite faulty listener");
                equal(DataChangeEvent.Kind.ADDED, events.get(0).getKind(), "first");
                check(events.get(0).concerns(Company.class) && !events.get(0).concerns(Application.class), "concerns()");
                equal(DataChangeEvent.Kind.UPDATED, events.get(1).getKind(), "second");
                equal(DataChangeEvent.Kind.RELOADED, events.get(2).getKind(), "third (one event for a whole load)");
                check(events.get(2).concerns(Application.class), "RELOADED concerns everything");
                s.removeListener(recorder);
                s.removeListener(faulty);
                s.addCompany(new Company(s.nextCompanyId(), "Another", ""));
                equal(3, events.size(), "no events after removal");
                equal(before, s.getListenerCount(), "listener count restored");
                storeLog.setLevel(previousLevel);
            }
        });

        t.run("CSV parser: quotes, escaped quotes, commas inside quotes", new TestSupport.Body() {
            public void run() throws Exception {
                Path dir = copySampleData();
                write(dir, "companies.csv", "\uFEFFid,name,industry\nCMP001,\"Comma, Quote \"\"Co\"\"\",IT\n"
                        + "CMP002,GreenGrid Energy Sdn Bhd,Energy\nCMP003,Kopi Data Analytics Sdn Bhd,Data\nCMP004,Harbour,Logistics\n");
                DataStore s = DataStore.getInstance();
                new CsvDataLoader(dir).loadInto(s);
                equal("Comma, Quote \"Co\"", s.findCompany("CMP001").get().getName(), "parsed name");
            }
        });

        t.run("Loader reports file + line for bad data and leaves the store empty", new TestSupport.Body() {
            public void run() throws Exception {
                expectLoadError("applications.csv", "APP005,S003,OPP003,PENDING,2026-12-01,",
                        "APP005,S003,OPP003,APROVED,2026-12-01,", "applications.csv line");
                expectLoadError("applications.csv", "APP005,S003,OPP003,PENDING,2026-12-01,",
                        "APP005,S999,OPP003,PENDING,2026-12-01,", "unknown student 'S999'");
                expectLoadError("applications.csv", "APP007,S004,OPP002,PENDING,2026-12-03,",
                        "APP007,S004,OPP002,APPROVED,2026-12-03,2026-12-04", "has no placement row");
                expectLoadError("reports.csv", "RPT002,PL001,2,",
                        "RPT002,PL001,1,", "must be a revision");
                expectLoadError("evaluations.csv", "EV001,PL002,C002,4,5,4",
                        "EV001,PL002,C002,4,9,4", "Professionalism score");
                expectLoadError("evaluations.csv", "EV001,PL002,C002,",
                        "EV001,PL002,C001,", "is not the company supervisor");
                expectLoadError("users.csv", "S001,STUDENT,Aisyah Rahman,s001@student.itms.test,Software Engineering,",
                        "S001,STUDENT,Aisyah Rahman,s001@student.itms.test,Software Engineering", "expected 6 values");
                expectLoadError("opportunities.csv", "OPP002,CMP001,QA Automation Intern,1",
                        "OPP002,CMP001,QA Automation Intern,abc", "whole number");
            }
        });

        t.run("Missing data folder gives a clear message", new TestSupport.Body() {
            public void run() throws Exception {
                final Path missing = Files.createTempDirectory("itms-missing").resolve("nope");
                DataLoadException e = expectThrows(DataLoadException.class, new TestSupport.Body() {
                    public void run() throws Exception {
                        new CsvDataLoader(missing).loadInto(DataStore.getInstance());
                    }
                }, "missing folder");
                check(e.getMessage().contains("Data folder not found"), "message: " + e.getMessage());
            }
        });

        t.finish("Model self-tests");
    }

    // ---- helpers ---------------------------------------------------------------------

    private static List<String> ids(List<Placement> placements) {
        List<String> result = new ArrayList<String>();
        for (Placement p : placements) {
            result.add(p.getId());
        }
        return result;
    }

    private static void expectLoadError(String file, String find, String replace, String expectedText) throws Exception {
        final Path dir = copySampleData();
        Path target = dir.resolve(file);
        String content = new String(Files.readAllBytes(target), StandardCharsets.UTF_8);
        check(content.contains(find), "test setup: '" + find + "' not found in " + file);
        write(dir, file, content.replace(find, replace));
        final DataStore s = DataStore.getInstance();
        DataLoadException e = expectThrows(DataLoadException.class, new TestSupport.Body() {
            public void run() throws Exception {
                new CsvDataLoader(dir).loadInto(s);
            }
        }, "load with bad " + file);
        check(e.getMessage().contains(expectedText), "message should contain '" + expectedText + "' but was: " + e.getMessage());
        check(e.getMessage().startsWith(file) || expectedText.equals("has no placement row"),
                "message should start with the file name: " + e.getMessage());
        equal(0, s.getUsers().size(), "store emptied after failed load");
    }

    private static Path copySampleData() throws IOException {
        Path dir = Files.createTempDirectory("itms-test-data");
        DirectoryStream<Path> files = Files.newDirectoryStream(TestSupport.dataDirectory(), "*.csv");
        try {
            for (Path f : files) {
                Files.copy(f, dir.resolve(f.getFileName().toString()));
            }
        } finally {
            files.close();
        }
        return dir;
    }

    private static void write(Path dir, String file, String content) throws IOException {
        Files.write(dir.resolve(file), content.getBytes(StandardCharsets.UTF_8));
    }
}
