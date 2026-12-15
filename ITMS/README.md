# ITMS - Industrial Training Management System (CCP6224 Lab Exercise)

Simulated Java Swing desktop prototype. Sample data only; no database, e-mail or university
integration. Secure authentication is out of scope: the role-selection screen lists sample accounts.

> This file is the technical source for `Readme.docx`. Copy the build/run/test sections across
> when the final Readme is assembled. Team-internal notes are in `TEAM_GUIDE.md`.

## Requirements
* JDK 8 or newer (`javac -version`). No external libraries.

## Build and run from the command line

Linux / macOS / WSL (from the project folder):
```sh
mkdir -p out
javac -encoding UTF-8 -d out src/itms/*.java src/itms/entity/*.java src/itms/data/*.java src/itms/control/*.java src/itms/boundary/*.java
java -cp out itms.Main data
```

Windows (Command Prompt, from the project folder):
```bat
mkdir out
javac -encoding UTF-8 -d out src\itms\*.java src\itms\entity\*.java src\itms\data\*.java src\itms\control\*.java src\itms\boundary\*.java
java -cp out itms.Main data
```

Shortcuts: `./build.sh` + `./run.sh`, or `build.bat` + `run.bat`.
The optional argument (`data`) is the sample-data folder.

## Tests
```sh
./test.sh        # or test.bat on Windows
```
* `itms.tests.ModelSelfTests`: shared model, data store, CSV loader, observer wiring.
* `itms.tests.FunctionalTests`: the brief's five sample tests (successful approval, capacity
  rejection, report reviewed, evaluation submitted, duplicate evaluation rejected) plus edge cases.

## Project structure (Entity-Boundary-Control)
```
src/itms/entity/    entity classes (core data and their own invariants)
src/itms/control/   control classes (one per use-case group)
src/itms/boundary/  boundary classes (Swing screens)
src/itms/data/      DataStore (Singleton, Observer subject) and CSV sample-data loader
data/               sample data: companies, users, opportunities, applications, placements, reports, evaluations
docs/uml/           UML diagrams (PDF/PNG) and editable PlantUML sources
test/itms/tests/    dependency-free test runners
```

## Sample accounts
| Role | Accounts |
|---|---|
| Student | S001 Aisyah Rahman, S002 Daniel Lim, S003 Priya Nair, S004 Muhammad Hafiz, S005 Chen Wei Ling, S006 Farah Iskandar |
| Academic Supervisor | A001 Dr. Tan Mei Ling, A002 Dr. Rajesh Kumar, A003 Ms. Nurul Huda |
| Company Supervisor | C001 Kevin Ong, C002 Siti Aminah (TechNova); C003 Jason Teoh (Kopi Data); C004 Lee Hui Min (GreenGrid); C005 Ahmad Faizal (Harbour) |
| Coordinator | CO001 Pn. Zarina Yusof |

## Use case boundary decision
"Select Role" is modelled as a use case shared by all four actors through a generalised **User**
actor, mirroring the `User` class hierarchy.
