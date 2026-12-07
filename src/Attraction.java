import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
 * Shared backbone of every attraction in the park: a ride or a show.
 *
 * <p>Part 2 asked where the shared state and behaviour should live so that it is written once. The
 * answer is this abstract class: the identifier, the name, the waiting line, the visit history, the
 * operator, the batch size and the cycle counter live here, and {@link Ride} / {@link Show} only
 * add their own details and their own rule for running a cycle. Because the class is
 * <b>abstract</b> nobody can create a "generic attraction" that is neither kind.</p>
 *
 * <p>Collections used in this class (Part 3 and Part 4):</p>
 * <ul>
 *   <li>{@code LinkedList<Visitor> waitingLine} - a queue. Visitors are served strictly in arrival
 *       order (FIFO) and there is no fixed cap, so {@code addLast}/{@code removeFirst} are O(1);
 *       an {@code ArrayList} would need a shift of every element on each removal, and a
 *       {@code HashSet}/{@code TreeSet} would destroy the arrival order.</li>
 *   <li>{@code ArrayList<Visitor> visitHistory} - the same visitor may legitimately be served
 *       several times, so duplicates must be allowed; the history is read by position and sorted
 *       on demand, which is exactly what an {@code ArrayList} is good at. A {@code Set} would
 *       wrongly remove repeat visits.</li>
 * </ul>
 *
 * <p>CRUD provided for the waiting line and the history:</p>
 * <pre>
 * create  addVisitorToWaitingLine(Visitor)   recordServedVisitor(Visitor)
 * read    displayWaitingLine()               displayHistory(), displayHistoryByAge(),
 *         getWaitingCount(), isVisitorWaiting(Visitor)
 *         displayHistoryByNameThenId(), getHistoryCount(), getSeatsServed(),
 *         isVisitorInHistory(Visitor)
 * update  serveNextVisitor() moves the head of the line into the history
 * delete  serveNextVisitor() removes the head of the line
 * </pre>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public abstract class Attraction {

    /** Largest batch size the park allows for a single cycle. */
    public static final int MAXIMUM_BATCH_SIZE = 200;

    /**
     * Second ordering used by {@link #displayHistoryByNameThenId()}: name first, id second.
     *
     * <p>A {@link Comparator} is the "additional mechanism" the brief asks for in Part 4: it orders
     * by two different pieces of visitor information and is completely independent of the
     * {@code Comparable} age ordering implemented in {@link Visitor}. It is written as an anonymous
     * class so the interface implementation is visible, and it is {@code static final} so one
     * instance is shared instead of being rebuilt on every call.</p>
     */
    private static final Comparator<Visitor> NAME_THEN_ID = new Comparator<Visitor>() {
        @Override
        public int compare(Visitor first, Visitor second) {
            int byName = first.getName().compareTo(second.getName());
            if (byName != 0) {
                return byName;
            }
            return first.getId().compareTo(second.getId());
        }
    };

    /** Unique code of this attraction, e.g. "R1001" or "S2001". */
    private final String id;

    /** Public name of this attraction. */
    private String name;

    /** How many visitors this attraction serves in one cycle. */
    private final int maxVisitorsPerCycle;

    /** Staff member currently running this attraction, or null when nobody is assigned. */
    private Staff operator;

    /** How many cycles this attraction has completed today. */
    private int cyclesRun;

    /** Visitors waiting for this attraction, in arrival order (FIFO queue). */
    protected final LinkedList<Visitor> waitingLine = new LinkedList<>();

    /** Visitors this attraction has served, in the order they were served. */
    protected final ArrayList<Visitor> visitHistory = new ArrayList<>();

    /**
     * Optional park-wide tally. When it is attached (Part 8), every cycle reports the seats it
     * served to the one shared counter, so the attractions themselves keep the total up to date
     * while they run on different threads.
     */
    private VisitorTally parkTally;

    /**
     * Creates an attraction.
     *
     * @param id                  unique code of the attraction, must not be blank
     * @param name                public name, must not be blank
     * @param maxVisitorsPerCycle how many visitors one cycle serves, 1 to {@value #MAXIMUM_BATCH_SIZE}
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Attraction(String id, String name, int maxVisitorsPerCycle) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction id is required.");
        }
        this.id = id.trim();
        setName(name);
        if (maxVisitorsPerCycle < 1 || maxVisitorsPerCycle > MAXIMUM_BATCH_SIZE) {
            throw new IllegalArgumentException("Visitors per cycle must be between 1 and "
                    + MAXIMUM_BATCH_SIZE + " but was " + maxVisitorsPerCycle + ".");
        }
        this.maxVisitorsPerCycle = maxVisitorsPerCycle;
    }

    /**
     * @return the unique code of this attraction
     */
    public final String getId() {
        return id;
    }

    /**
     * @return the public name of this attraction
     */
    public String getName() {
        return name;
    }

    /**
     * Replaces the public name after validating it.
     *
     * @param name the new name, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction name is required.");
        }
        this.name = name.trim();
    }

    /**
     * @return how many visitors this attraction serves in one cycle
     */
    public final int getMaxVisitorsPerCycle() {
        return maxVisitorsPerCycle;
    }

    /**
     * @return the staff member operating this attraction, or null when nobody is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Assigns the staff member who will run this attraction.
     *
     * @param staff the staff member, must not be null
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("[OPERATOR] No staff member supplied - " + getKind() + " '" + name
                    + "' keeps its current operator.");
            return;
        }
        if (staff.equals(operator)) {
            System.out.println("[OPERATOR] " + staff.getName() + " already operates " + getKind()
                    + " '" + name + "'.");
            return;
        }
        this.operator = staff;
        System.out.println("[OPERATOR] " + staff.getName() + " (" + staff.getId() + ", "
                + staff.getRole() + ") is now operating " + getKind() + " '" + name + "'.");
    }

    /**
     * Removes the current operator, leaving the attraction unstaffed.
     *
     * @return the staff member who was removed, or null when there was nobody assigned
     */
    public Staff removeOperator() {
        Staff removed = operator;
        operator = null;
        if (removed == null) {
            System.out.println("[OPERATOR] " + getKind() + " '" + name + "' already had no operator.");
        } else {
            System.out.println("[OPERATOR] " + removed.getName() + " (" + removed.getId()
                    + ") was removed from " + getKind() + " '" + name + "'.");
        }
        return removed;
    }

    /**
     * Attaches the park-wide tally this attraction should report to as it runs.
     *
     * @param tally the shared counter, or null to stop reporting
     */
    public void attachParkTally(VisitorTally tally) {
        this.parkTally = tally;
        if (tally != null) {
            System.out.println("[TALLY] " + getKind() + " '" + name
                    + "' now reports every served seat to the park-wide tally.");
        }
    }

    /**
     * @return how many cycles this attraction has completed today
     */
    public final int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Restores the cycle counter when the park is loaded from a backup file.
     *
     * @param cyclesRun the number of cycles read from the file, zero or more
     */
    public void restoreCycleCount(int cyclesRun) {
        if (cyclesRun < 0) {
            throw new IllegalArgumentException("A cycle count cannot be negative.");
        }
        this.cyclesRun = cyclesRun;
    }

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * <p>The same visitor is not allowed to stand in the same line twice: the check uses
     * {@code contains}, which relies on {@link Visitor#equals(Object)}, so two objects with the
     * same id are recognised as one person.</p>
     *
     * @param visitor the visitor joining the line
     * @return true when the visitor joined, false when the request was refused
     */
    public boolean addVisitorToWaitingLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[QUEUE] A null visitor cannot join the line of " + getKind()
                    + " '" + name + "'.");
            return false;
        }
        if (waitingLine.contains(visitor)) {
            System.out.println("[QUEUE] " + visitor.getName() + " (" + visitor.getId()
                    + ") is already waiting for " + getKind() + " '" + name + "' - not added twice.");
            return false;
        }
        waitingLine.addLast(visitor);
        System.out.println("[QUEUE] " + visitor.getName() + " (" + visitor.getId()
                + ") joined the line of " + getKind() + " '" + name + "' at position "
                + waitingLine.size() + ".");
        return true;
    }

    /**
     * Removes and returns the visitor who should be served next (the head of the line).
     *
     * @return the next visitor, or null when nobody is waiting
     */
    public Visitor serveNextVisitor() {
        if (waitingLine.isEmpty()) {
            System.out.println("[QUEUE] Nobody is waiting for " + getKind() + " '" + name
                    + "' - there is no next visitor to serve.");
            return null;
        }
        Visitor next = waitingLine.removeFirst();
        System.out.println("[QUEUE] " + next.getName() + " (" + next.getId()
                + ") is next to be served by " + getKind() + " '" + name + "'.");
        return next;
    }

    /**
     * Prints every waiting visitor in the order they joined.
     */
    public void displayWaitingLine() {
        System.out.println("[QUEUE] " + getKind() + " '" + name + "' waiting line: "
                + waitingLine.size() + " visitor(s).");
        if (waitingLine.isEmpty()) {
            System.out.println("        (the line is empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("        " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * @return how many visitors are currently waiting
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * @param visitor the visitor to look for
     * @return true when that visitor is currently waiting in this attraction's line
     */
    public boolean isVisitorWaiting(Visitor visitor) {
        return visitor != null && waitingLine.contains(visitor);
    }

    /**
     * Records a visitor in the visit history (used by a cycle and by the loader in Part 7).
     *
     * @param visitor the visitor who has been served
     */
    public void recordServedVisitor(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[HISTORY] A null visitor cannot be recorded by " + getKind()
                    + " '" + name + "'.");
            return;
        }
        visitHistory.add(visitor);
        System.out.println("[HISTORY] " + getKind() + " '" + name + "' recorded "
                + visitor.getName() + " (" + visitor.getId() + ") as served.");
    }

    /**
     * Checks whether a visitor already appears in the history.
     *
     * @param visitor the visitor to look for
     * @return true when the same person (same id) has been served before
     */
    public boolean isVisitorInHistory(Visitor visitor) {
        return visitor != null && visitHistory.contains(visitor);
    }

    /**
     * @return how many seats this attraction has served so far (repeat visits count again)
     */
    public int getSeatsServed() {
        return visitHistory.size();
    }

    /**
     * @return how many entries the history holds
     */
    public int getHistoryCount() {
        return visitHistory.size();
    }

    /**
     * @return a copy of the waiting line in arrival order, so callers cannot modify the real queue
     */
    public List<Visitor> getWaitingLineSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /**
     * @return a copy of the history, so callers cannot modify the attraction's own list
     */
    public List<Visitor> getVisitHistorySnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(visitHistory));
    }

    /**
     * Prints the whole history in the order the visitors were served.
     */
    public void displayHistory() {
        System.out.println("[HISTORY] " + getKind() + " '" + name + "' has served "
                + visitHistory.size() + " seat(s)"
                + (cyclesRun > 0 ? " in " + cyclesRun + " cycle(s)" : "")
                + ", in served order:");
        if (visitHistory.isEmpty()) {
            System.out.println("        (nobody has been served yet)");
            return;
        }
        for (Visitor visitor : visitHistory) {
            System.out.println("        - " + visitor);
        }
    }

    /**
     * Prints the history ordered by the visitor's age.
     *
     * <p>Uses {@code Collections.sort} on a copy, which calls
     * {@link Visitor#compareTo(Visitor)} - the ordering implemented directly in the visitor class
     * in Part 1. The history itself is not reordered, so the served order is preserved for
     * {@link #displayHistory()}.</p>
     */
    public void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered);
        System.out.println("[HISTORY BY AGE] " + getKind() + " '" + name + "' history, youngest first:");
        if (ordered.isEmpty()) {
            System.out.println("        (nobody has been served yet)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("        - " + visitor.getName() + " (age " + visitor.getAge() + ")");
        }
    }

    /**
     * Prints the history ordered by name, and by id when two visitors share a name.
     *
     * <p>Uses the {@link Comparator} declared at the top of this class: a second, independent
     * ordering that does not involve the age at all.</p>
     */
    public void displayHistoryByNameThenId() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered, NAME_THEN_ID);
        System.out.println("[HISTORY BY NAME + ID] " + getKind() + " '" + name + "' history:");
        if (ordered.isEmpty()) {
            System.out.println("        (nobody has been served yet)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("        - " + visitor.getName() + " (id " + visitor.getId() + ")");
        }
    }

    /**
     * Runs one cycle of this attraction.
     *
     * <p>Template method pattern: the shared machinery (check the operator, decide with the
     * sub-class rule whether a cycle may run, take a batch from the front of the line, move it into
     * the history and count the cycle) is written once here, while the <b>rule</b> that differs
     * between a ride and a show is supplied by {@link #cyclePreconditionFailure()} in each
     * sub-class.</p>
     *
     * @return the number of visitors served in this cycle, or -1 when the cycle was refused
     */
    public final int runCycle() {
        String failure = cyclePreconditionFailure();
        if (failure != null) {
            System.out.println("[CYCLE REFUSED] " + getKind() + " '" + name + "' did not run: "
                    + failure + ".");
            return -1;
        }

        List<Visitor> servedThisCycle = new ArrayList<>();
        for (int seat = 0; seat < maxVisitorsPerCycle && !waitingLine.isEmpty(); seat++) {
            servedThisCycle.add(waitingLine.removeFirst());
        }
        for (Visitor visitor : servedThisCycle) {
            visitHistory.add(visitor);
            System.out.println("        took from the line: " + visitor.getName()
                    + " (" + visitor.getId() + ")");
        }
        cyclesRun++;
        // Part 8: the attraction itself updates the one park-wide counter as it runs
        if (parkTally != null) {
            parkTally.add(servedThisCycle.size());
        }

        if (servedThisCycle.isEmpty()) {
            System.out.println("[CYCLE " + cyclesRun + "] " + getKind() + " '" + name
                    + "' completed a " + getCycleVerb() + " to an empty house (0 visitors served).");
        } else {
            System.out.println("[CYCLE " + cyclesRun + "] " + getKind() + " '" + name
                    + "' completed a " + getCycleVerb() + " and served "
                    + servedThisCycle.size() + " visitor(s).");
        }
        System.out.println("        line now: " + waitingLine.size()
                + " waiting | history now: " + visitHistory.size() + " seat(s)");
        return servedThisCycle.size();
    }

    /**
     * @return "Ride" or "Show", used in every log message
     */
    public abstract String getKind();

    /**
     * Supplies this kind of attraction's own rule for whether a cycle may run.
     *
     * @return null when the cycle may run, otherwise a short explanation of why it may not
     */
    protected abstract String cyclePreconditionFailure();

    /**
     * @return the word used in logs for one cycle of this kind, e.g. "dispatch" or "performance"
     */
    protected abstract String getCycleVerb();

    /**
     * @return a one line summary of the attraction
     */
    @Override
    public String toString() {
        String operatorName = (operator == null) ? "none" : operator.getName();
        return getKind() + " [" + id + "] '" + name + "' | max " + maxVisitorsPerCycle
                + "/cycle | cycles run: " + cyclesRun + " | operator: " + operatorName;
    }
}
