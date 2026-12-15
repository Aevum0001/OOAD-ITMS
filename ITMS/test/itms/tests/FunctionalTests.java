package itms.tests;

import itms.control.ApplicationController;
import itms.control.ApprovalController;
import itms.control.EvaluationController;
import itms.control.PlacementController;
import itms.control.ReportController;
import itms.control.Summary;
import itms.control.SummaryController;
import itms.data.DataStore;
import itms.entity.AcademicSupervisor;
import itms.entity.Application;
import itms.entity.ApplicationStatus;
import itms.entity.CompanySupervisor;
import itms.entity.Evaluation;
import itms.entity.Opportunity;
import itms.entity.Placement;
import itms.entity.ReportStatus;
import itms.entity.RuleViolationException;
import itms.entity.Student;
import itms.entity.WeeklyReport;

import static itms.tests.TestSupport.check;
import static itms.tests.TestSupport.equal;
import static itms.tests.TestSupport.expectThrows;
import static itms.tests.TestSupport.freshStore;

/**
 * Functional tests for the brief's five sample tests (Part 2 v) plus edge cases, written against
 * the controller contracts. A test shows NOT IMPLEMENTED until the owning module fills in its
 * controller; afterwards it must PASS. Paste this output into "Results of Testing" in the Readme.
 *
 * Run: java -cp out itms.tests.FunctionalTests   (from the project folder)
 */
public final class FunctionalTests {

    private FunctionalTests() {
    }

    public static void main(String[] args) {
        TestSupport t = new TestSupport();
        System.out.println("== Functional tests: the brief's 5 sample tests ==");

        t.run("FT1 Successful approval (APP005 -> placement; S003's other pending APP006 auto-cancelled)", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                Application app005 = s.findApplication("APP005").get();
                Placement placement = new ApprovalController(s).approve(app005);
                equal(ApplicationStatus.APPROVED, app005.getStatus(), "APP005 status");
                check(placement != null && placement.getApplication() == app005, "placement created for APP005");
                equal(placement, s.findPlacementFor(app005).orElse(null), "placement stored");
                equal(ApplicationStatus.CANCELLED, s.findApplication("APP006").get().getStatus(), "APP006 auto-cancelled");
                equal(1, s.countApprovedApplications(s.findOpportunity("OPP003").get()), "OPP003 slots used");
                equal(4, s.getPlacements().size(), "placement count");
            }
        });

        t.run("FT2 Capacity rejection (APP007 -> OPP002 which is full; nothing changes)", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final Application app007 = s.findApplication("APP007").get();
                RuleViolationException e = expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new ApprovalController(s).approve(app007);
                    }
                }, "approve into a full opportunity");
                check(e.getMessage() != null && !e.getMessage().isEmpty(), "has a user-facing message");
                equal(ApplicationStatus.PENDING, app007.getStatus(), "APP007 still pending");
                check(!s.findPlacementFor(app007).isPresent(), "no placement created");
                equal(ApplicationStatus.PENDING, s.findApplication("APP008").get().getStatus(), "S004's other application untouched");
                equal(3, s.getPlacements().size(), "placement count unchanged");
            }
        });

        t.run("FT3 Report reviewed (A001 marks RPT002 Reviewed with feedback)", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                WeeklyReport rpt002 = s.findReport("RPT002").get();
                AcademicSupervisor a001 = s.findUser("A001", AcademicSupervisor.class).get();
                new ReportController(s).reviewReport(a001, rpt002, ReportStatus.REVIEWED, "Clear and well tested.");
                equal(ReportStatus.REVIEWED, rpt002.getStatus(), "status");
                equal("Clear and well tested.", rpt002.getFeedback(), "feedback");
                equal(TestSupport.TODAY, rpt002.getReviewedOn(), "reviewedOn");
            }
        });

        t.run("FT4 Evaluation submitted (C001 evaluates PL001)", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                Placement pl001 = s.findPlacement("PL001").get();
                CompanySupervisor c001 = s.findUser("C001", CompanySupervisor.class).get();
                Evaluation e = new EvaluationController(s).submitEvaluation(c001, pl001, 5, 4, 5, "Excellent intern.");
                check(pl001.hasEvaluation(), "placement has evaluation");
                equal(e, pl001.getEvaluation().get(), "stored on placement");
                equal(14, e.getTotalScore(), "total score");
                equal(2, s.getEvaluations().size(), "evaluation count");
            }
        });

        t.run("FT5 Duplicate evaluation rejected (C002 on PL002 which already has EV001)", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final Placement pl002 = s.findPlacement("PL002").get();
                final CompanySupervisor c002 = s.findUser("C002", CompanySupervisor.class).get();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new EvaluationController(s).submitEvaluation(c002, pl002, 3, 3, 3, "Second try");
                    }
                }, "second evaluation");
                equal("EV001", pl002.getEvaluation().get().getId(), "original evaluation kept");
                equal(1, s.getEvaluations().size(), "evaluation count");
            }
        });

        System.out.println();
        System.out.println("== Functional tests: edge cases ==");

        t.run("EC1 Only PENDING can be approved/rejected; reject works once", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final ApprovalController c = new ApprovalController(s);
                final Application app008 = s.findApplication("APP008").get();
                c.reject(app008);
                equal(ApplicationStatus.REJECTED, app008.getStatus(), "rejected");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.reject(app008);
                    }
                }, "reject twice");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.approve(s.findApplication("APP002").get());
                    }
                }, "approve a CANCELLED application");
            }
        });

        t.run("EC2 Validate Capacity on its own: full vs free opportunity", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final ApprovalController c = new ApprovalController(s);
                c.validateCapacity(s.findOpportunity("OPP003").get());
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.validateCapacity(s.findOpportunity("OPP002").get());
                    }
                }, "OPP002 full");
            }
        });

        t.run("EC3 Evaluation only by the placement's own company supervisor", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final EvaluationController c = new EvaluationController(s);
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.submitEvaluation(s.findUser("C002", CompanySupervisor.class).get(),
                                s.findPlacement("PL001").get(), 4, 4, 4, "Not my intern");
                    }
                }, "C002 evaluating PL001");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.submitEvaluation(s.findUser("C003", CompanySupervisor.class).get(),
                                s.findPlacement("PL003").get(), 4, 4, 4, "Not recorded yet");
                    }
                }, "C003 before being recorded on PL003");
                equal(1, s.getEvaluations().size(), "no evaluation added");
            }
        });

        t.run("EC4 Weekly report: duplicate week rejected, revision of 'Revision Required' accepted", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final ReportController c = new ReportController(s);
                final Student s001 = s.findUser("S001", Student.class).get();
                final Student s002 = s.findUser("S002", Student.class).get();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.submitReport(s001, 2, "Week 2 again", null);
                    }
                }, "duplicate week 2");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.submitReport(s001, 1, "Revise a reviewed report", s.findReport("RPT001").get());
                    }
                }, "revision of a REVIEWED report");
                WeeklyReport week3 = c.submitReport(s001, 3, "Built the dashboard page.", null);
                equal(ReportStatus.PENDING, week3.getStatus(), "new report pending");
                WeeklyReport revision = c.submitReport(s002, 1, "Listed 12 test cases and what I learned.", s.findReport("RPT003").get());
                check(revision.isRevision(), "revision accepted");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.submitReport(s.findUser("S003", Student.class).get(), 1, "No placement yet", null);
                    }
                }, "student without placement");
                equal(5, s.getReports().size(), "report count");
            }
        });

        t.run("EC5 Only the assigned academic supervisor can review", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        new ReportController(s).reviewReport(s.findUser("A002", AcademicSupervisor.class).get(),
                                s.findReport("RPT002").get(), ReportStatus.REVIEWED, "Not mine");
                    }
                }, "A002 reviewing A001's report");
                equal(ReportStatus.PENDING, s.findReport("RPT002").get().getStatus(), "unchanged");
            }
        });

        t.run("EC6 Supervisor assignment chain on PL003 (academic, then company; company sup then sees it)", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final PlacementController c = new PlacementController(s);
                final Placement pl003 = s.findPlacement("PL003").get();
                final AcademicSupervisor a003 = s.findUser("A003", AcademicSupervisor.class).get();
                final CompanySupervisor c003 = s.findUser("C003", CompanySupervisor.class).get();
                c.assignAcademicSupervisor(pl003, a003);
                equal(a003, pl003.getAcademicSupervisor(), "academic supervisor");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.assignCompanySupervisor(s.findUser("A001", AcademicSupervisor.class).get(), pl003, c003);
                    }
                }, "A001 recording on someone else's placement");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.assignCompanySupervisor(a003, pl003, s.findUser("C001", CompanySupervisor.class).get());
                    }
                }, "company supervisor from another company");
                c.assignCompanySupervisor(a003, pl003, c003);
                equal(1, s.getPlacementsOf(c003).size(), "C003 now sees PL003");
            }
        });

        t.run("EC7 Apply: new application is PENDING; duplicates and students with a placement are refused", new TestSupport.Body() {
            public void run() throws Exception {
                final DataStore s = freshStore();
                final ApplicationController c = new ApplicationController(s);
                final Student s006 = s.findUser("S006", Student.class).get();
                final Opportunity opp005 = s.findOpportunity("OPP005").get();
                Application created = c.apply(s006, opp005);
                equal(ApplicationStatus.PENDING, created.getStatus(), "status");
                equal(1, c.getApplicationsOf(s006).size(), "S006 applications");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.apply(s006, opp005);
                    }
                }, "same opportunity twice");
                expectThrows(RuleViolationException.class, new TestSupport.Body() {
                    public void run() {
                        c.apply(s.findUser("S001", Student.class).get(), opp005);
                    }
                }, "student who already has a placement");
            }
        });

        t.run("EC8 Summary counts on the sample data", new TestSupport.Body() {
            public void run() throws Exception {
                DataStore s = freshStore();
                Summary sum = new SummaryController(s).getSummary();
                equal(9, sum.getTotalApplications(), "applications");
                equal(4, sum.getPendingApplications(), "pending");
                equal(3, sum.getApprovedApplications(), "approved");
                equal(1, sum.getRejectedApplications(), "rejected");
                equal(1, sum.getCancelledApplications(), "cancelled");
                equal(3, sum.getApprovedPlacements(), "placements");
                equal(1, sum.getReviewedReports(), "reviewed reports");
                equal(1, sum.getFinalEvaluations(), "evaluations");
            }
        });

        t.finish("Functional tests");
    }
}
