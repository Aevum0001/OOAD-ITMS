# ITMS - Team guide (from the integration and model lead)

This is the shared foundation for our CCP6224 lab exercise (ITMS). It contains the entity classes,
the shared data store with sample data, the role-selection screen and the empty controller
"contracts" that each module fills in. **Start your module from this folder. Do not create your own
copies of Student, Application, etc.**

Build: `./build.sh` (Linux/macOS/WSL) or `build.bat` (Windows). Run: `./run.sh` / `run.bat`.
Tests: `./test.sh` / `test.bat`.

---

## 1. What is already done (shared layer)

| Package | Classes | What it gives you |
|---|---|---|
| `itms.entity` | `User` (abstract), `Student`, `AcademicSupervisor`, `CompanySupervisor`, `Coordinator`, `Company`, `Opportunity`, `Application`, `Placement`, `WeeklyReport`, `Evaluation`, enums `Role`, `ApplicationStatus`, `ReportStatus`, `EvaluationCriterion`, `UserFactory`, `Validation`, `RuleViolationException` | The domain model. Entities validate their own data and state changes |
| `itms.data` | `DataStore` (Singleton + Observer subject), `DataChangeListener`, `DataChangeEvent`, `IdGenerator`, `CsvDataLoader`, `CsvReader`, `CsvRow`, `DataLoadException` | One shared in-memory store, loaded from `data/*.csv`, with queries for every dashboard |
| `itms.control` | `ApplicationController`, `ApprovalController`, `OpportunityController`, `PlacementController`, `ReportController`, `EvaluationController`, `SummaryController`, `Summary` | **Stubs.** Signatures and rules are fixed; the bodies are yours |
| `itms.boundary` | `RoleSelectionFrame`, `DashboardFrame`, `DashboardRegistry`, `BasePanel`, `ListTableModel`, `PlaceholderPanel` | The app shell. Your dashboard plugs in with one line |
| `itms` | `Main`, `AppModules` | Entry point and the single place where modules register |
| `test/itms/tests` | `ModelSelfTests` (19 tests, all pass), `FunctionalTests` (the brief's 5 sample tests + 8 edge cases) | `FunctionalTests` shows NOT IMPLEMENTED until your controller is done |

The program already runs. Each role opens a placeholder until its dashboard is registered.

---

## 2. Who owns what

The brief (Part 3) says work must be divided among **student/application, coordinator/placement,
academic-supervisor/report and company-supervisor/evaluation**. Our current split leaves
**coordinator/placement without an owner**. Suggested split, matching the brief:

| Module | Controllers to implement | Dashboard to build | Sequence diagram |
|---|---|---|---|
| Integration + **coordinator/placement** (Patmish) | `OpportunityController`, `ApprovalController`, `PlacementController.assignAcademicSupervisor`, `SummaryController` | `CoordinatorDashboard` (opportunities, pending applications, approve/reject, assign academic supervisor, summary) | (a) approval half, with the full-capacity alternative |
| student/application | `ApplicationController` | `StudentDashboard` (browse, apply, status, plus a tab that calls `ReportController.submitReport`) | (a) apply half |
| academic-supervisor/report | `ReportController`, `PlacementController.assignCompanySupervisor` | `AcademicSupervisorDashboard` (my placements, reports, review, record company supervisor) | optional (c) report review |
| company-supervisor/evaluation | `EvaluationController` | `CompanySupervisorDashboard` (assigned interns, submit and view evaluation) | (b) evaluation + duplicate prevention |

Sequence diagram (a) spans two modules, so draw it together using the method names in the contracts.

---

## 3. Where rules live (keep this consistent; graders check UML against the code)

* **Entities** guard their own data and state: text and ranges (`Validation`), only a PENDING
  `Application` can be approved/rejected/cancelled, a `Placement` is created only from an APPROVED
  application, the company supervisor must work at the placement's company, and at most one
  `Evaluation` per placement.
* **Controllers** enforce workflow and permission rules that involve several objects: capacity,
  one approved placement per student, auto-cancel, duplicate week/revision, "only the assigned
  supervisor", "only once".
* **Boundary** classes never change entities directly. They call a controller inside
  `runAction(...)`, which shows any `RuleViolationException` message as a dialog.

**Every controller method that changes an entity in place must call `store.markUpdated(entity)`**
(the `add...` methods notify automatically). That is what keeps the other open windows up to date.

Do all checks **before** changing anything, so a rejected action leaves the data untouched.
`FunctionalTests` FT2 checks this.

---

## 4. How to build your dashboard

1. Create `src/itms/boundary/<YourRole>Dashboard.java` that `extends BasePanel`.
2. Implement `refresh()` to reload your tables from your controller. It runs automatically when the
   window opens and whenever shared data changes.
3. Wrap every button action in `runAction(() -> controller.someAction(...))`.
4. Register it with one line in `itms/AppModules.java`:
   ```java
   DashboardRegistry.register(Role.STUDENT, Student.class, StudentDashboard::new);
   ```

A complete working example (tested with a reference controller) is in
`docs/examples/StudentDashboard.java.txt`. Copy the pattern; it uses `ListTableModel`,
`getSelected(table)`, `runAction` and `isInterestedIn`.

Useful `DataStore` queries (`DataStore.getInstance()`, or the `store` field in `BasePanel`):

| Need | Call |
|---|---|
| A student's applications / placement | `getApplicationsOf(student)`, `findPlacementOf(student)` |
| Capacity | `countApprovedApplications(o)`, `getRemainingCapacity(o)`, `isFull(o)` |
| Academic supervisor's placements | `getPlacementsSupervisedBy(a)` |
| Company supervisor's placements | `getPlacementsOf(c)` |
| Unassigned placements | `getPlacementsWithoutAcademicSupervisor()` |
| Supervisors at a company (for a combo box) | `getCompanySupervisorsAt(company)` |
| Reports / evaluations | `getReports()`, `getReportsWithStatus(...)`, `placement.getReports()`, `placement.getEvaluation()` |
| New IDs and today's date | `nextApplicationId()`, `nextPlacementId()`, `nextReportId()`, `nextEvaluationId()`, `nextCompanyId()`, `nextOpportunityId()`, `today()` |

---

## 5. Sample data: who to use for each demo or test

| Scenario | Data |
|---|---|
| Successful approval + auto-cancel | Approve **APP005** (Priya S003 -> Data Analyst OPP003). Her other pending **APP006** must become Cancelled |
| Capacity rejection | Approve **APP007** (Hafiz S004 -> QA Automation OPP002, capacity 1, already full) |
| Reject | **APP008** (S004 -> OPP005) |
| Assign academic supervisor | **PL003** (Chen Wei Ling S005 @ Kopi Data) has none; assign **A003** |
| Record company supervisor | Then, as **A003**, record **C003** (Jason Teoh, Kopi Data) on PL003; C003's account now shows it |
| Submit report / duplicate week | **S001** has weeks 1-2; submitting week 2 again is rejected, week 3 is accepted |
| Revision | **S002** week 1 (**RPT003**) is Revision Required; resubmitting week 1 as a revision is accepted |
| Report reviewed | **A001** reviews **RPT002** (S001, week 2, Pending) |
| Evaluation submitted | **C001** evaluates **PL001** (Aisyah S001) |
| Duplicate evaluation rejected | **C002** on **PL002** (already has EV001), or C001 submitting twice on PL001 |
| Fresh student | **S006** has no applications |

Press **Reload sample data** on the role screen to reset everything between demo takes.

---

## 6. UML decisions (keep every diagram consistent with these)

* **Select Role** is drawn as a use case shared by all actors through a generalised **User** actor
  (Student, Academic Supervisor, Company Supervisor and Coordinator specialise User). This mirrors the
  `User` class hierarchy, so the use case diagram and class diagram agree. Do NOT also say in the
  Readme that it is outside the system boundary. Pick one, and this is the one.
* **Approve Application &laquo;include&raquo; Validate Capacity**: the capacity check is performed every time
  an approval is attempted (`ApprovalController.approve` always calls `validateCapacity`).
* Suggested **&laquo;extend&raquo;**: **Submit Revised Report** extends **Submit Weekly Report**, because it
  happens only on the condition that the earlier report was marked Revision Required (the
  `revisionOf` parameter of `submitReport`).
* Optional extra &laquo;include&raquo;: **Submit Final Evaluation &laquo;include&raquo; Check Evaluation Eligibility**
  (approved placement, assigned supervisor, not already evaluated), because that check is always performed.
* Class diagrams: `docs/uml/class-entity-model.*` (entities, multiplicities) and
  `docs/uml/class-architecture.*` (boundary/control/data/entity). The `.puml` files are the editable
  sources (IntelliJ PlantUML plugin or plantuml.com). When you add your dashboard class, add it to the
  architecture diagram.

---

## 7. Design patterns (for the Readme's mapping table)

| Pattern | Problem it solves | Participating classes | Evidence in code |
|---|---|---|---|
| **Observer** | Several dashboards can be open at once (e.g. Student and Coordinator side by side). When one changes data, the others must refresh without the data layer depending on any Swing class | Subject `DataStore`; observer interface `DataChangeListener`; concrete observers `BasePanel` (and every dashboard extending it), `RoleSelectionFrame`; message `DataChangeEvent` | `DataStore.addListener/removeListener/fire/markUpdated`; `BasePanel.addNotify/removeNotify/onDataChanged`; tested in `ModelSelfTests` "Observer..." |
| **Singleton** | All controllers and screens must work on the same objects; two stores would let an approval in one window be invisible in another | `DataStore` | private constructor, `DataStore.getInstance()` |
| Simple Factory (supporting idiom) | The CSV loader knows a role only as text; one place maps a role to the right `User` subclass | `UserFactory`, `User` subclasses, `CsvDataLoader` | `UserFactory.create(...)`, called in `CsvDataLoader.loadUsers` |

Inheritance, delegation and polymorphism (also required): `User` hierarchy with abstract `getRole()` /
`getProfileSummary()` called polymorphically by `DashboardFrame`; `Placement.getStudent()/getCompany()`
delegate to `Application`; `BasePanel.refresh()` is overridden by every dashboard.

---

## 8. Rules so the marker's machine can build it

* Keep the syntax **Java 8 compatible**: no `var`, records, `List.of`, text blocks, or switch
  expressions. The shared code compiles with `javac --release 8`.
* The file name must match the class name **exactly, including case** (`StudentDashboard.java`).
  Linux is case-sensitive.
* No absolute paths, no Windows-only code. Load data only through `CsvDataLoader`.
* New package folder? Add it to `build.sh`, `build.bat`, `test.sh`, `test.bat`.
* Don't edit `itms.entity` / `itms.data` / a controller signature yourself. Message the integration
  lead, so the diagrams and tests change together.
* Before every merge: run `./test.sh`. `ModelSelfTests` must stay 19/19, and your `FunctionalTests`
  must turn from NOT IMPLEMENTED to PASS.

## 9. Final ZIP (`TutorialGroup_GroupID.zip`)

`src/`, `data/`, `docs/uml/` (PDF/PNG of every diagram), build/run scripts, `Readme.docx`
(team table, video link, diagrams, work breakdown summing to 100%, design patterns, command-line
build/run, usage, test results = output of `test.sh`), plus the unlisted YouTube link.
Leave out `out/`.
