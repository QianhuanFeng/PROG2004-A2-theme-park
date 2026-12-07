import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Entry point of the theme park backbone and the scripted demonstration the brief asks for.
 *
 * <p>The {@code main} method contains no logic of its own: it only calls one demonstration method
 * per part, in order, so each part of the assessment can be read (and marked) on its own. Every
 * demonstration builds its own objects, so a failure in one part cannot hide another.</p>
 *
 * <p>Parts 1-6 print their results directly, Part 7 writes and re-reads a real file, and Part 8 runs
 * attractions on a thread pool. Finally the user may type {@code menu} to open the optional
 * interactive console, where new visitors and staff can be entered by hand.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class AssignmentTwo {

    /** File used by the backup demonstration. */
    private static final String BACKUP_FILE = "park-backup.txt";

    /** Deliberately broken file used to prove the loader survives corruption. */
    private static final String CORRUPT_FILE = "park-corrupt.txt";

    /** File that is never created, used to prove the loader survives a missing file. */
    private static final String MISSING_FILE = "park-missing.txt";

    /**
     * Runs the eight demonstrations, one per part of the brief.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        printBanner();

        // Part 1 - people
        demonstratePart1();
        // Part 2 - attractions, facilities and inspection
        demonstratePart2();
        // Part 3 - the waiting line
        demonstratePart3();
        // Part 4 - the visit history
        demonstratePart4();
        // Part 5 - running a cycle
        demonstratePart5();
        // Part 6 - managing the whole park
        demonstratePart6();
        // Part 7 - backing up and restoring
        demonstratePart7();
        // Part 8 - running attractions concurrently
        demonstratePart8();

        offerInteractiveConsole();
    }

    /**
     * Part 1 - modelling the park's people.
     *
     * <p>Shows: staff and visitor objects printed with {@code toString()}, visitors ordered by age,
     * the same-person rule via {@code equals}/{@code hashCode}, and the validation that stops an
     * object being put into an invalid state.</p>
     */
    private static void demonstratePart1() {
        printPartHeader(1, "Modelling the park's people");

        Staff alice = new Staff("1001", "Alice Chen", 28, "Ride Operator", "Morning");
        Staff marcus = new Staff("1002", "Marcus Wu", 41);
        System.out.println("Two staff objects printed with toString():");
        System.out.println("  " + alice);
        System.out.println("  " + marcus);

        List<Visitor> visitors = sampleVisitors();
        System.out.println();
        System.out.println("Visitors printed with toString():");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        System.out.println();
        System.out.println("Visitors ordered by age - Collections.sort uses Visitor.compareTo():");
        List<Visitor> byAge = new ArrayList<>(visitors);
        Collections.sort(byAge);
        for (Visitor visitor : byAge) {
            System.out.println("  age " + visitor.getAge() + "  " + visitor.getName()
                    + " (id " + visitor.getId() + ")");
        }

        System.out.println();
        System.out.println("A TreeSet also keeps visitors in age order, because Visitor is Comparable:");
        Set<Visitor> ageOrdered = new TreeSet<>(visitors);
        for (Visitor visitor : ageOrdered) {
            System.out.println("  " + visitor.getName() + " - " + visitor.getAge());
        }

        System.out.println();
        System.out.println("The same person is recognised by id (equals/hashCode):");
        Visitor secondObjectForBen = new Visitor("2002", "Ben Carter", 19);
        System.out.println("  visitors.get(1).equals(secondObjectForBen) -> "
                + visitors.get(1).equals(secondObjectForBen));
        System.out.println("  visitors.get(1).hashCode() == secondObjectForBen.hashCode() -> "
                + (visitors.get(1).hashCode() == secondObjectForBen.hashCode()));
        System.out.println("  visitors.get(1).equals(visitors.get(3)) (different people) -> "
                + visitors.get(1).equals(visitors.get(3)));

        System.out.println();
        System.out.println("Invalid states are refused by the constructor and by the setters:");
        try {
            new Visitor("20A1", "Bad Id", 10);
        } catch (IllegalArgumentException exception) {
            System.out.println("  [VALIDATION] new Visitor(\"20A1\", ...) rejected: "
                    + exception.getMessage());
        }
        try {
            alice.setAge(-5);
        } catch (IllegalArgumentException exception) {
            System.out.println("  [VALIDATION] alice.setAge(-5) rejected: "
                    + exception.getMessage());
        }
    }

    /**
     * Part 2 - modelling attractions, the inspection contract and operator assignment.
     *
     * <p>Shows: one ride, one show and one toilet; assigning and removing an operator; the same
     * staff method inspecting a ride <b>and</b> a toilet through {@code Inspectable}; a failed
     * inspection keeping the ride closed until it is re-inspected.</p>
     */
    private static void demonstratePart2() {
        printPartHeader(2, "Modelling the park's attractions");

        Ride coaster = new Ride("R1001", "Thunder Coaster", 20, 120);
        Show illusion = new Show("S2001", "Grand Illusion Show", 50, 45, "Magic");
        Toilet toilet = new Toilet("T3001", "Block A, near the main gate", "NEEDS ATTENTION");
        System.out.println("Three objects created:");
        System.out.println("  " + coaster);
        System.out.println("  " + illusion);
        System.out.println("  " + toilet);

        Staff alice = new Staff("1001", "Alice Chen", 28, "Ride Operator", "Morning");
        System.out.println();
        System.out.println("--- Operator assignment and removal ---");
        coaster.assignOperator(alice);
        System.out.println("  " + coaster);
        coaster.removeOperator();
        System.out.println("  " + coaster);
        coaster.assignOperator(alice);

        System.out.println();
        System.out.println("--- A passing inspection of a ride ---");
        alice.performInspection(coaster, true, "Restraints, brakes and emergency stop checked.");
        System.out.println("  ride closed for use now? " + coaster.isClosedForInspection());

        System.out.println();
        System.out.println("--- The same staff method inspects a toilet (no common ancestor) ---");
        alice.performInspection(toilet, true, "Cleanliness and supplies checked.");
        System.out.println("  toilet status: " + toilet.getInspectionStatus());

        System.out.println();
        System.out.println("--- While the toilet is inspected, visitors cannot use it ---");
        Visitor waitingGuest = sampleVisitors().get(1);
        toilet.beginInspection(alice.getName());
        System.out.println("  toilet closed? " + toilet.isClosedForInspection());
        toilet.use(waitingGuest);
        toilet.recordInspectionResult(true, "Cleaned and reopened.");
        System.out.println("  toilet closed? " + toilet.isClosedForInspection());
        toilet.use(waitingGuest);

        System.out.println();
        System.out.println("--- A failed inspection keeps the ride closed until it is fixed ---");
        alice.performInspection(coaster, false, "Left wheel bearing noise found.");
        System.out.println("  ride closed for use now? " + coaster.isClosedForInspection());
        System.out.println("  (a real dispatch would now be refused - see Part 5)");
        alice.performInspection(coaster, true, "Bearing replaced and re-inspected.");
        System.out.println("  ride closed for use now? " + coaster.isClosedForInspection());

        System.out.println();
        System.out.println("A show is not Inspectable, so staff.performInspection(illusion) would not "
                + "compile -");
        System.out.println("which is why Show deliberately does not implement the interface.");
        System.out.println("Alice has completed " + alice.getInspectionsCompleted()
                + " inspections today.");
    }

    /**
     * Part 3 - the waiting line.
     *
     * <p>Shows: five visitors joining in order, the line displayed in arrival order, the next
     * visitor being served, a refused duplicate and a refused service on an empty line.</p>
     */
    private static void demonstratePart3() {
        printPartHeader(3, "The waiting line");

        Ride coaster = new Ride("R1001", "Thunder Coaster", 20, 120);
        List<Visitor> visitors = sampleVisitors();
        System.out.println("Adding five visitors to " + coaster.getName() + ":");
        for (Visitor visitor : visitors) {
            coaster.addVisitorToWaitingLine(visitor);
        }

        System.out.println();
        coaster.displayWaitingLine();

        System.out.println();
        System.out.println("Serving the next visitor twice - first in, first out:");
        Visitor first = coaster.serveNextVisitor();
        System.out.println("  served: " + first);
        Visitor second = coaster.serveNextVisitor();
        System.out.println("  served: " + second);

        System.out.println();
        coaster.displayWaitingLine();

        System.out.println();
        System.out.println("A visitor already in the line cannot join it twice:");
        coaster.addVisitorToWaitingLine(visitors.get(2));

        System.out.println();
        System.out.println("Serving the three remaining visitors, then asking for one more:");
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        coaster.serveNextVisitor();
        System.out.println("  waiting now: " + coaster.getWaitingCount());
    }

    /**
     * Part 4 - the visit history.
     *
     * <p>Shows: several visitors recorded (one of them twice, which is allowed), a membership check,
     * the count, and the same history displayed in served order, by age and by name + id.</p>
     */
    private static void demonstratePart4() {
        printPartHeader(4, "The visit history");

        Ride coaster = new Ride("R1001", "Thunder Coaster", 20, 120);
        List<Visitor> visitors = sampleVisitors();
        System.out.println("Recording five seats (visitor 2003 rode twice):");
        coaster.recordServedVisitor(visitors.get(0));
        coaster.recordServedVisitor(visitors.get(1));
        coaster.recordServedVisitor(visitors.get(3));
        coaster.recordServedVisitor(visitors.get(4));
        coaster.recordServedVisitor(visitors.get(3));

        System.out.println();
        System.out.println("Does the history already hold the same person as visitors.get(1)? -> "
                + coaster.isVisitorInHistory(visitors.get(1)));
        System.out.println("Does it hold visitor 2003 (recorded twice)? -> "
                + coaster.isVisitorInHistory(visitors.get(3)));
        System.out.println("A visitor nobody served: -> "
                + coaster.isVisitorInHistory(new Visitor("2999", "Nobody Here", 30)));
        System.out.println("History count: " + coaster.getHistoryCount()
                + " | seats served: " + coaster.getSeatsServed()
                + " (repeat visits count again)");

        System.out.println();
        coaster.displayHistory();
        System.out.println();
        coaster.displayHistoryByAge();
        System.out.println();
        coaster.displayHistoryByNameThenId();
    }

    /**
     * Part 5 - operating an attraction.
     *
     * <p>Shows: a ride dispatching batches, a ride refusing when the line is empty, a ride refusing
     * while it is closed for inspection, and a show performing to an empty house.</p>
     */
    private static void demonstratePart5() {
        printPartHeader(5, "Operating an attraction");

        Ride coaster = new Ride("R1001", "Thunder Coaster", 3, 120);
        Staff alice = new Staff("1001", "Alice Chen", 28, "Ride Operator", "Morning");
        coaster.assignOperator(alice);
        List<Visitor> visitors = sampleVisitors();
        System.out.println("Putting five visitors in the ride's line (batch size 3):");
        for (Visitor visitor : visitors) {
            coaster.addVisitorToWaitingLine(visitor);
        }
        System.out.println("  before: waiting " + coaster.getWaitingCount()
                + " | history " + coaster.getSeatsServed()
                + " | cycles " + coaster.getCyclesRun());

        System.out.println();
        System.out.println("--- Two dispatches ---");
        coaster.runCycle();
        coaster.runCycle();
        System.out.println("  after: waiting " + coaster.getWaitingCount()
                + " | history " + coaster.getSeatsServed()
                + " | cycles " + coaster.getCyclesRun());

        System.out.println();
        System.out.println("--- An empty line: the ride must refuse ---");
        coaster.runCycle();

        System.out.println();
        System.out.println("--- Closed for inspection: the ride must refuse ---");
        coaster.beginInspection(alice.getName());
        coaster.runCycle();
        coaster.recordInspectionResult(true, "Inspection finished, ride reopened.");
        System.out.println("  ride closed now? " + coaster.isClosedForInspection());

        System.out.println();
        System.out.println("--- A show runs even with nobody waiting ---");
        Show illusion = new Show("S2001", "Grand Illusion Show", 30, 45, "Magic");
        Staff marcus = new Staff("1002", "Marcus Wu", 41, "Stage Manager", "Afternoon");
        illusion.assignOperator(marcus);
        illusion.runCycle();
        System.out.println("  show cycles: " + illusion.getCyclesRun()
                + " | seats served: " + illusion.getSeatsServed());

        System.out.println();
        System.out.println("--- A show with an audience ---");
        for (Visitor visitor : visitors) {
            illusion.addVisitorToWaitingLine(visitor);
        }
        illusion.runCycle();
        System.out.println("  show cycles: " + illusion.getCyclesRun()
                + " | seats served: " + illusion.getSeatsServed());

        System.out.println();
        System.out.println("--- A show without an operator must refuse ---");
        Show unstaffedShow = new Show("S2002", "Sunset Parade", 40, 30, "Parade");
        unstaffedShow.runCycle();

        System.out.println();
        coaster.displayHistory();
        illusion.displayHistory();
    }

    /**
     * Part 6 - managing the whole park.
     *
     * <p>Shows: three attractions registered, one looked up by id (and a failed lookup), seats
     * served per attraction, and the park-wide distinct visitor count where a guest who attended
     * two attractions is counted once.</p>
     */
    private static void demonstratePart6() {
        printPartHeader(6, "Managing the park");

        ThemePark park = new ThemePark("Sunshine Theme Park");
        Ride coaster = new Ride("R1001", "Thunder Coaster", 10, 120);
        Show illusion = new Show("S2001", "Grand Illusion Show", 20, 45, "Magic");
        Ride carousel = new Ride("R1002", "Rainbow Carousel", 5, 90);

        park.registerStaff(new Staff("1001", "Alice Chen", 28, "Ride Operator", "Morning"));
        park.registerStaff(new Staff("1002", "Marcus Wu", 41, "Stage Manager", "Afternoon"));
        park.registerStaff(new Staff("1003", "Priya Nair", 33, "Ride Operator", "Afternoon"));
        coaster.assignOperator(park.findStaff("1001"));
        illusion.assignOperator(park.findStaff("1002"));
        carousel.assignOperator(park.findStaff("1003"));

        System.out.println();
        park.registerAttraction(coaster);
        park.registerAttraction(illusion);
        park.registerAttraction(carousel);

        System.out.println();
        System.out.println("Looking attractions up directly by id (HashMap, one step):");
        park.findAttraction("R1001");
        park.findAttraction("S2001");
        park.findAttraction("R9999");

        System.out.println();
        System.out.println("Filling lines and running one cycle each:");
        List<Visitor> firstGroup = createVisitors("300", 5);
        for (Visitor visitor : firstGroup) {
            coaster.addVisitorToWaitingLine(visitor);
        }
        coaster.runCycle();

        // ids 300103 and 300104 already rode the coaster, so they are the same people here
        List<Visitor> secondGroup = createVisitors("300", 6);
        for (int index = 3; index < 6; index++) {
            illusion.addVisitorToWaitingLine(secondGroup.get(index));
        }
        illusion.runCycle();

        for (int index = 4; index < 6; index++) {
            carousel.addVisitorToWaitingLine(secondGroup.get(index));
        }
        carousel.runCycle();

        System.out.println();
        park.displaySummary();

        System.out.println();
        System.out.println("Seats served (repeat visits count again): " + park.getTotalSeatsServed());
        System.out.println("Distinct visitors admitted (each person once): " + park.countDistinctVisitors());
        System.out.print("The distinct visitors are: ");
        for (Visitor visitor : new TreeSet<>(park.getDistinctVisitors())) {
            System.out.print(visitor.getName() + " (" + visitor.getId() + ")  ");
        }
        System.out.println();
        System.out.println("A HashSet did that: adding a visitor who is already present changes nothing.");
    }

    /**
     * Part 7 - backing up and restoring the park.
     *
     * <p>Shows: a park saved to a file, loaded into a fresh park, and every attraction, operator,
     * queue and history compared; then a corrupted file and a missing file, both survived.</p>
     */
    private static void demonstratePart7() {
        printPartHeader(7, "Backing up and restoring the park");

        ThemePark original = buildParkForBackup();
        System.out.println();
        System.out.println("--- Saving the park ---");
        ParkStorage.savePark(original, BACKUP_FILE);

        System.out.println();
        System.out.println("--- Loading it into a fresh park ---");
        ThemePark restored = ParkStorage.loadPark(BACKUP_FILE);

        System.out.println();
        System.out.println("--- Comparing the two parks ---");
        compareParks(original, restored);

        System.out.println();
        System.out.println("--- A corrupted file must not crash the loader ---");
        writeCorruptedBackup(CORRUPT_FILE);
        ThemePark partlyRestored = ParkStorage.loadPark(CORRUPT_FILE);
        System.out.println("  after loading the corrupted file the park still holds "
                + partlyRestored.getAttractionCount() + " attraction(s):");
        for (Attraction attraction : partlyRestored.getAttractionsSortedById()) {
            System.out.println("    " + attraction);
        }

        System.out.println();
        System.out.println("--- A missing file must not crash the loader ---");
        ThemePark emptyPark = ParkStorage.loadPark(MISSING_FILE);
        System.out.println("  attractions restored from a missing file: "
                + emptyPark.getAttractionCount() + " (the program carries on safely)");
    }

    /**
     * Part 8 - running several attractions at the same time.
     *
     * <p>Shows: a fixed thread pool running a ride, a show and a second ride concurrently, a shared
     * {@link VisitorTally} updated by every cycle, and a final park-wide total verified against the
     * sum of all histories.</p>
     */
    private static void demonstratePart8() {
        printPartHeader(8, "Running the park concurrently");

        ThemePark park = new ThemePark("Concurrent Theme Park");
        Ride coaster = new Ride("R1001", "Thunder Coaster", 4, 120);
        Show illusion = new Show("S2001", "Grand Illusion Show", 4, 45, "Magic");
        Ride carousel = new Ride("R1002", "Rainbow Carousel", 4, 90);
        park.registerAttraction(coaster);
        park.registerAttraction(illusion);
        park.registerAttraction(carousel);

        Staff alice = new Staff("1001", "Alice Chen", 28, "Ride Operator", "Morning");
        Staff marcus = new Staff("1002", "Marcus Wu", 41, "Stage Manager", "Afternoon");
        Staff priya = new Staff("1003", "Priya Nair", 33, "Ride Operator", "Afternoon");
        coaster.assignOperator(alice);
        illusion.assignOperator(marcus);
        carousel.assignOperator(priya);

        for (Visitor visitor : createVisitors("500", 12)) {
            coaster.addVisitorToWaitingLine(visitor);
        }
        for (Visitor visitor : createVisitors("600", 12)) {
            illusion.addVisitorToWaitingLine(visitor);
        }
        for (Visitor visitor : createVisitors("700", 12)) {
            carousel.addVisitorToWaitingLine(visitor);
        }

        System.out.println();
        System.out.println("Queues ready: coaster " + coaster.getWaitingCount()
                + ", show " + illusion.getWaitingCount()
                + ", carousel " + carousel.getWaitingCount());

        VisitorTally tally = new VisitorTally();
        coaster.attachParkTally(tally);
        illusion.attachParkTally(tally);
        carousel.attachParkTally(tally);
        int cyclesPerAttraction = 3;
        ExecutorService pool = Executors.newFixedThreadPool(3);
        System.out.println();
        System.out.println("Handing three tasks to a pool of three worker threads...");
        pool.submit(new AttractionCycleTask(coaster, cyclesPerAttraction, 60));
        pool.submit(new AttractionCycleTask(illusion, cyclesPerAttraction, 60));
        pool.submit(new AttractionCycleTask(carousel, cyclesPerAttraction, 60));

        pool.shutdown();
        try {
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("[CONCURRENCY] The pool did not finish in time - stopping it.");
                pool.shutdownNow();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("[CONCURRENCY] The main thread was interrupted while waiting.");
        }
        System.out.println("[CONCURRENCY] All tasks finished; the pool is shut down.");

        System.out.println();
        int summedFromHistories = coaster.getSeatsServed() + illusion.getSeatsServed()
                + carousel.getSeatsServed();
        System.out.println("Park-wide tally held by the shared counter : " + tally.getTotal());
        System.out.println("Sum of the three attractions' histories  : " + summedFromHistories);
        System.out.println("The two numbers agree, so no update was lost: "
                + (tally.getTotal() == summedFromHistories));
        System.out.println("Cycles run: coaster " + coaster.getCyclesRun()
                + ", show " + illusion.getCyclesRun()
                + ", carousel " + carousel.getCyclesRun());
    }

    /**
     * Offers the optional interactive console at the end of the scripted demonstration.
     *
     * <p>The scripted run never blocks: when there is no keyboard input (for example when the
     * output is redirected to a file) the program simply finishes.</p>
     */
    private static void offerInteractiveConsole() {
        System.out.println();
        System.out.println("=== END OF THE SCRIPTED DEMONSTRATION ===");
        System.out.print("Type 'menu' and press Enter for the interactive console, "
                + "or just press Enter to finish: ");
        Scanner keyboard = new Scanner(System.in);
        if (keyboard.hasNextLine()) {
            String answer = keyboard.nextLine().trim();
            if ("menu".equalsIgnoreCase(answer)) {
                new ParkConsole(keyboard, buildStarterPark()).start();
            } else {
                System.out.println("[MAIN] Finished. Run the program again and type 'menu' "
                        + "if you want to add visitors and staff by hand.");
            }
        }
        keyboard.close();
    }

    /**
     * Builds a small but complete park for the interactive console.
     *
     * @return a park with two rides, one show, one toilet and three staff members
     */
    private static ThemePark buildStarterPark() {
        ThemePark park = new ThemePark("Console Theme Park");
        Ride coaster = new Ride("R1001", "Thunder Coaster", 10, 120);
        Ride carousel = new Ride("R1002", "Rainbow Carousel", 6, 90);
        Show illusion = new Show("S2001", "Grand Illusion Show", 20, 45, "Magic");
        Toilet toilet = new Toilet("T3001", "Block A, near the main gate", "CLEAN");

        Staff alice = new Staff("1001", "Alice Chen", 28, "Ride Operator", "Morning");
        Staff marcus = new Staff("1002", "Marcus Wu", 41, "Stage Manager", "Afternoon");
        Staff priya = new Staff("1003", "Priya Nair", 33, "Ride Operator", "Afternoon");
        park.registerStaff(alice);
        park.registerStaff(marcus);
        park.registerStaff(priya);

        park.registerAttraction(coaster);
        park.registerAttraction(carousel);
        park.registerAttraction(illusion);
        park.registerToilet(toilet);

        coaster.assignOperator(alice);
        illusion.assignOperator(marcus);
        carousel.assignOperator(priya);

        for (Visitor visitor : createVisitors("800", 4)) {
            coaster.addVisitorToWaitingLine(visitor);
        }
        return park;
    }

    /**
     * Builds the park used by the backup demonstration: two rides and a show, each with visitors
     * still waiting and visitors already served.
     *
     * @return the park to save
     */
    private static ThemePark buildParkForBackup() {
        ThemePark park = new ThemePark("Backup Theme Park");
        Ride coaster = new Ride("R1001", "Thunder Coaster", 3, 120);
        Show illusion = new Show("S2001", "Grand Illusion Show", 2, 45, "Magic");
        Ride carousel = new Ride("R1002", "Rainbow Carousel", 2, 90);
        Toilet toilet = new Toilet("T3001", "Block B, beside the carousel", "CLEAN");

        Staff alice = new Staff("1001", "Alice Chen", 28, "Ride Operator", "Morning");
        Staff marcus = new Staff("1002", "Marcus Wu", 41, "Stage Manager", "Afternoon");
        park.registerStaff(alice);
        park.registerStaff(marcus);
        park.registerAttraction(coaster);
        park.registerAttraction(illusion);
        park.registerAttraction(carousel);
        park.registerToilet(toilet);
        coaster.assignOperator(alice);
        illusion.assignOperator(marcus);
        carousel.assignOperator(alice);

        for (Visitor visitor : createVisitors("900", 6)) {
            coaster.addVisitorToWaitingLine(visitor);
        }
        coaster.runCycle();
        coaster.runCycle();

        for (Visitor visitor : createVisitors("950", 4)) {
            illusion.addVisitorToWaitingLine(visitor);
        }
        illusion.runCycle();

        for (Visitor visitor : createVisitors("990", 2)) {
            carousel.addVisitorToWaitingLine(visitor);
        }
        carousel.runCycle();

        System.out.println("Park prepared: " + park);
        System.out.println("  coaster  waiting " + coaster.getWaitingCount()
                + " | history " + coaster.getHistoryCount());
        System.out.println("  show     waiting " + illusion.getWaitingCount()
                + " | history " + illusion.getHistoryCount());
        System.out.println("  carousel waiting " + carousel.getWaitingCount()
                + " | history " + carousel.getHistoryCount());
        return park;
    }

    /**
     * Compares a park with the park restored from its backup file.
     *
     * @param original the park that was saved
     * @param restored the park that was loaded back
     */
    private static void compareParks(ThemePark original, ThemePark restored) {
        boolean allMatch = true;
        for (Attraction expected : original.getAttractionsSortedById()) {
            Attraction actual = restored.getAttraction(expected.getId());
            if (actual == null) {
                System.out.println("  MISMATCH: attraction " + expected.getId()
                        + " is missing after the restore.");
                allMatch = false;
                continue;
            }
            String expectedOperator = (expected.getOperator() == null)
                    ? "none" : expected.getOperator().getName();
            String actualOperator = (actual.getOperator() == null)
                    ? "none" : actual.getOperator().getName();
            boolean same = expected.getWaitingCount() == actual.getWaitingCount()
                    && expected.getHistoryCount() == actual.getHistoryCount()
                    && expected.getCyclesRun() == actual.getCyclesRun()
                    && expectedOperator.equals(actualOperator);
            if (!same) {
                allMatch = false;
            }
            System.out.println("  " + (same ? "MATCH   " : "MISMATCH") + " " + expected.getId()
                    + " '" + expected.getName() + "' -> operator " + actualOperator
                    + ", waiting " + actual.getWaitingCount() + "/" + expected.getWaitingCount()
                    + ", history " + actual.getHistoryCount() + "/" + expected.getHistoryCount()
                    + ", cycles " + actual.getCyclesRun() + "/" + expected.getCyclesRun());
        }
        System.out.println("  attractions restored: " + restored.getAttractionCount()
                + " of " + original.getAttractionCount()
                + " | facilities restored: " + restored.getToilets().size()
                + " of " + original.getToilets().size());
        System.out.println("  RESULT: " + (allMatch ? "the restored park matches the saved park."
                : "differences were found - see the lines above."));
    }

    /**
     * Writes a deliberately broken backup file: one good show, plus rides and queue lines that
     * cannot be used (wrong field count, non-numeric values, unknown attraction, unknown type).
     *
     * @param fileName the file to write
     */
    private static void writeCorruptedBackup(String fileName) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("# deliberately corrupted backup, used to test the loader");
            writer.println("STAFF,1001,Alice Chen,28,Ride Operator,Morning");
            writer.println("RIDE,R9001,Broken Ride,20,not-a-number,1001,120,PASS,,false");
            writer.println("RIDE,R9002,Short Line");
            writer.println("QUEUE,R9003,2001,Ava Thompson,34,Day Pass,false");
            writer.println("??? ,garbage");
            writer.println("SHOW,S9004,Recovered Show,30,2,1002,20,Comedy");
        } catch (IOException exception) {
            System.out.println("[PART 7] Could not write the corrupted file: "
                    + exception.getMessage());
        }
        System.out.println("[PART 7] Wrote a corrupted file '" + fileName + "' on purpose.");
    }

    /**
     * Creates a list of visitors for demonstrations.
     *
     * <p>The first ten names repeat on purpose when more than ten visitors are created, which shows
     * in Part 4 that the name ordering falls back to the id for two people with the same name.</p>
     *
     * @param idPrefix the numeric prefix of the ids, e.g. "300"
     * @param count    how many visitors to create
     * @return the visitors, oldest first is not guaranteed: the ages cycle through a small table
     */
    private static List<Visitor> createVisitors(String idPrefix, int count) {
        String[] names = {"Ava Thompson", "Ben Carter", "Chloe Nguyen", "Dylan Brooks",
                "Ethan Reed", "Fiona Park", "Gabriel Ortiz", "Hana Sato", "Isaac Levi",
                "Julia Costa"};
        int[] ages = {34, 19, 27, 52, 8, 41, 23, 31, 16, 45};
        List<Visitor> visitors = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            String id = idPrefix + (100 + index);
            visitors.add(new Visitor(id, names[index % names.length], ages[index % ages.length],
                    (index % 3 == 0) ? "Family Pass" : "Day Pass", index % 4 == 0));
        }
        return visitors;
    }

    /**
     * Creates the five visitors used by Parts 1, 3, 4 and 5.
     *
     * <p>Two of them share the name "Ava Thompson" with different ids, so the name-then-id ordering
     * has a real tie to break.</p>
     *
     * @return five visitors
     */
    private static List<Visitor> sampleVisitors() {
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor("2001", "Ava Thompson", 34, "Day Pass", false));
        visitors.add(new Visitor("2002", "Ben Carter", 19, "Day Pass", false));
        visitors.add(new Visitor("2003", "Chloe Nguyen", 8, "Family Pass", true));
        visitors.add(new Visitor("2004", "Dylan Brooks", 52, "Day Pass", false));
        visitors.add(new Visitor("2005", "Ava Thompson", 27, "Day Pass", false));
        return visitors;
    }

    /**
     * Prints the program banner.
     */
    private static void printBanner() {
        System.out.println("================================================================");
        System.out.println("  PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println("  Theme Park Attraction and Visitor Management System");
        System.out.println("  Student: Feng Qianhuan (25258622)");
        System.out.println("  A scripted demonstration of all eight parts.");
        System.out.println("================================================================");
    }

    /**
     * Prints the heading of one part.
     *
     * @param part  the part number
     * @param title the part title
     */
    private static void printPartHeader(int part, String title) {
        System.out.println();
        System.out.println("================================================================");
        System.out.println("  PART " + part + " - " + title);
        System.out.println("================================================================");
    }
}
