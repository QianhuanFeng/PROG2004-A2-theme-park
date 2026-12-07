# PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System

**Student:** Feng Qianhuan (25258622)
**Unit:** PROG2004 Object Oriented Programming
**Assessment:** Assessment 2 - Portfolio / programming (60%)

A Java console application that models one day of a theme park: the people (staff and visitors),
the attractions (rides and shows), the facilities (toilets), the waiting lines, the visit
histories, a single backup file, and several attractions running at the same time.

There is no GUI and no menu in the assessed demonstration: `AssignmentTwo.main` is a scripted
simulation, split into eight commented parts, that creates objects and exercises their behaviour
exactly as the brief requires. An optional interactive console (`ParkConsole`) is offered at the
very end so new visitors and staff can also be entered by hand.

---

## 1. Requirements

- JDK 11 or newer (tested with Java 11; the code uses only Java 7/8 features).
- No external libraries. Only `java.util`, `java.io` and `java.util.concurrent`.

## 2. Project structure

```
A2-25258622/
├── src/
│   ├── AssignmentTwo.java          main method + one demonstration per part
│   ├── Person.java                 abstract base class: id (digits only), name, age
│   ├── Visitor.java                ticket type, annual pass, Comparable, equals/hashCode
│   ├── Staff.java                  role, shift, performInspection(Inspectable)
│   ├── Inspectable.java            interface shared by Ride and Toilet
│   ├── Attraction.java             abstract backbone: queue, history, operator, cycles
│   ├── Ride.java                   extends Attraction, implements Inspectable
│   ├── Show.java                   extends Attraction, never Inspectable
│   ├── Toilet.java                 facility, implements Inspectable, no common ancestor
│   ├── ThemePark.java              HashMap of attractions, HashSet of distinct visitors
│   ├── ParkStorage.java            save/load the whole park (CSV text file)
│   ├── ParkDataException.java      checked exception for a malformed record
│   ├── VisitorTally.java           synchronized park-wide counter
│   ├── AttractionCycleTask.java    Runnable used by the thread pool
│   └── ParkConsole.java            optional interactive menu (new visitor / new staff)
├── README.md
└── park-backup.txt                 created when the program runs (Part 7)
```

Class relationships:

```
Person (abstract)
├── Visitor            implements Comparable<Visitor>
└── Staff              has performInspection(Inspectable)

Attraction (abstract)
├── Ride               implements Inspectable
└── Show

Toilet                 implements Inspectable   (not an Attraction)

Inspectable            shared contract: ride + toilet

ThemePark              HashMap<String, Attraction>, LinkedHashMap<String, Staff>, List<Toilet>
ParkStorage            static savePark / loadPark
VisitorTally           synchronized counter (Part 8)
```

## 3. How to run (VS Code)

1. Open the `A2-25258622` folder in VS Code (install the *Extension Pack for Java*).
2. Open `src/AssignmentTwo.java` and press **Run** above `main`, or use a terminal:

```bash
javac -d bin src/*.java
java -cp bin AssignmentTwo
```

3. The eight scripted demonstrations print one after another. At the end, type `menu` and press
   Enter to open the interactive console (add a visitor, add a staff member, run a cycle, inspect,
   save, load, look up). Pressing Enter alone finishes the program.

Because Part 7 writes files, run the program from the project folder so `park-backup.txt`,
`park-corrupt.txt` and `park-missing.txt` land there.

## 4. Where each part of the brief is implemented

| Part | Requirement | Where | What the demonstration shows |
|------|-------------|-------|------------------------------|
| 1 | Staff and visitor classes; id digits only, name, age, extra role information; order visitors by age | `Person`, `Visitor`, `Staff` | Two staff and five visitors printed; `Collections.sort` and `TreeSet` in age order; `equals`/`hashCode` proving two objects with id 2002 are one person; invalid id and negative age rejected |
| 2 | Attraction family + toilet; shared state in one place; no generic attraction; unique id; per-kind cycle rule; operator assign/remove; inspection contract | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable` | Ride, show and toilet created; operator assigned, removed, re-assigned; one `performInspection` method inspects a ride **and** a toilet; a failed inspection keeps the ride closed; toilet refuses visitors while it is inspected |
| 3 | Waiting line: add, remove next, display, in arrival order, no cap | `Attraction.addVisitorToWaitingLine`, `serveNextVisitor`, `displayWaitingLine`, `getWaitingCount` (`LinkedList`) | Five visitors join in order, line displayed, two served FIFO, duplicate refused, empty line refused |
| 4 | Visit history: record, contains, count, display; two orderings (age and name + another attribute) | `Attraction.recordServedVisitor`, `isVisitorInHistory`, `getHistoryCount`, `displayHistory`, `displayHistoryByAge`, `displayHistoryByNameThenId` (`ArrayList` + `Comparator`) | Five seats recorded (one visitor twice), membership and count checked, history shown in served order, by age, and by name then id |
| 5 | Run one cycle per kind; ride refuses without operator / queue / when closed; show runs to an empty house; batch size; cycle count; queue → history | `Attraction.runCycle` (template method), `Ride.cyclePreconditionFailure`, `Show.cyclePreconditionFailure`, `getMaxVisitorsPerCycle`, `getCyclesRun` | Two dispatches of 3 and 2; empty-line refusal; closed-for-inspection refusal; show performing to an empty house; show without operator refused; counts before/after printed |
| 6 | Park class: hold attractions, look up by id, seats per attraction, distinct visitors across the park | `ThemePark` (`HashMap`, `HashSet`) | Three attractions registered, two lookups found one failed, per-attraction seats, distinct count 6 from 10 seats |
| 7 | Save and restore attractions, operators, waiting lines, histories; survive missing / unreadable / malformed data | `ParkStorage`, `ParkDataException` | Park saved to `park-backup.txt`, restored into a fresh park, every field compared (all MATCH); corrupted file skipped 3 bad records and kept the good show; missing file handled |
| 8 | Several attractions at the same time; one park-wide total updated by every attraction; wait for all to finish; thread pool | `AttractionCycleTask`, `VisitorTally`, `Attraction.attachParkTally` | Three tasks on a fixed pool of three threads, cycles interleaved in the output, `awaitTermination`, final tally 36 equals the sum of the three histories |

## 5. Collections used, and why

| Collection | Where | Why this one |
|------------|-------|--------------|
| `LinkedList<Visitor>` (used as a queue) | `Attraction.waitingLine` | Visitors are served strictly in arrival order (FIFO) and the line has no fixed capacity: `addLast` / `removeFirst` are O(1), while an `ArrayList` would shift every element on each removal and a `Set` would destroy the order |
| `ArrayList<Visitor>` | `Attraction.visitHistory` | The same visitor may be served more than once, so duplicates must be kept (a `Set` would wrongly merge repeat visits); the history is read by position and sorted on demand |
| `Comparator<Visitor>` (anonymous class) | `Attraction.NAME_THEN_ID` | A second ordering by name and id, independent of the `Comparable` age ordering in `Visitor` |
| `HashMap<String, Attraction>` | `ThemePark.attractionsById` | Direct lookup of an attraction from its identifier in one step, instead of scanning a list |
| `HashSet<Visitor>` | `ThemePark.countDistinctVisitors` | Unites all histories without duplicates, so a guest who attended several attractions is counted once; relies on `Visitor.equals`/`hashCode` |
| `LinkedHashMap<String, Staff>` | `ThemePark.staffRegister` | Fast lookup by id, but insertion order kept so backups are stable |
| `ArrayList<Toilet>` | `ThemePark.toilets` | A short ordered list of facilities; no key lookup required |
| `TreeSet<Visitor>` (in the demo) | `AssignmentTwo` Part 1 | Shows that a sorted set uses the `Comparable` age order directly |
| `ExecutorService` (fixed thread pool) | `AssignmentTwo` Part 8 | Hands the three tasks to a pool instead of starting threads by hand, then `awaitTermination` waits for all of them |

## 6. The four OOP pillars in this code

| Pillar | Where | Why it matters here |
|--------|-------|---------------------|
| **Encapsulation** | `Person` (private id/name/age, validating setters), `Attraction` (private line/history, public CRUD methods), `Ride` (inspection state private) | Outside code can read but never put an object into an invalid state, and the queue/history can only change through the methods that also log what happened |
| **Inheritance** | `Person` → `Visitor` / `Staff`; `Attraction` → `Ride` / `Show` | Shared state and behaviour written once; a ride and a show inherit the line, history, operator and cycle counter |
| **Polymorphism** | `Attraction.runCycle` calling the abstract `cyclePreconditionFailure()`; `Staff.performInspection(Inspectable)` accepting a ride or a toilet; `toString()` overridden in every class | One call, different correct behaviour per type - the ride refuses on an empty line while the show performs to an empty house |
| **Abstraction** | abstract `Person` and `Attraction`; `Inspectable` interface; collections hide their internal storage | Only the meaningful operations are exposed, a "generic attraction" cannot be created, and a toilet can honour the same inspection contract without pretending to be an attraction |

## 7. Backup file format (Part 7)

One file, one record per line, comma separated; the first field is the record type:

```
STAFF,id,name,age,role,shift
TOILET,id,location,cleanliness,inspectionStatus,closed
RIDE,id,name,maxPerCycle,cyclesRun,operatorId,minHeight,lastInspectionResult,notes,closed
SHOW,id,name,maxPerCycle,cyclesRun,operatorId,durationMinutes,genre
QUEUE,attractionId,visitorId,visitorName,visitorAge,ticketType,annualPass
HISTORY,attractionId,visitorId,visitorName,visitorAge,ticketType,annualPass
```

A single file keeps the day's state together and is simpler to validate than one file per
attraction. The loader reads in two passes (records grouped by type, then rebuilt in dependency
order), catches a bad record per line, and uses try-with-resources in both directions so the
reader/writer is always closed.

## 8. GenAI declaration (edit to match what you actually did)

The brief requires one of these statements in the submission comments:

> I acknowledge that I have used Generative AI tools to complete this assessment in accordance
> with the conditions outlined in the Assessment Brief. I used [tool name] to [briefly describe
> how the tool was used, e.g. generate ideas, check grammar, organise structure].

or

> I acknowledge that I have not knowingly used GenAI to complete this assessment.

## 9. Submission checklist

- [ ] Zip the project as `A2-<your MySCU username>.zip` (this folder already follows that layout).
- [ ] Push the project to GitHub with regular, descriptive commits across the assessment period.
- [ ] Add the GitHub link in the submission comments.
- [ ] Add the WakaTime screenshots/report showing the time spent on the Java project.
- [ ] Upload the video (max 5 minutes) to SCU OneDrive, create a shareable link, add it in the comments.
- [ ] Add the GenAI declaration in the comments.
- [ ] Check that the zip contains `src/` with every `.java` file.
