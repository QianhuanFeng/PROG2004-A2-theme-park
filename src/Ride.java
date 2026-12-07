/**
 * A ride: a mechanical attraction that only runs when there is somebody to serve, and that must be
 * inspected by staff for technical reasons.
 *
 * <p>Design decisions (Part 2 and Part 5):</p>
 * <ul>
 *   <li>It <b>extends</b> {@link Attraction}, so the waiting line, the history, the operator, the
 *       batch size and the cycle counter are inherited instead of copied.</li>
 *   <li>It <b>implements</b> {@link Inspectable}, because a ride can be inspected while a show
 *       cannot. The interface is the reusable contract the brief asks for; it does not mention
 *       waiting lines or cycles, so the same contract can also be honoured by a toilet.</li>
 *   <li>Its own rule for a cycle lives in {@link #cyclePreconditionFailure()} - operator present,
 *       line not empty and not closed for inspection - while the shared machinery stays in the
 *       parent class. This is the template method pattern.</li>
 * </ul>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class Ride extends Attraction implements Inspectable {

    /** Minimum height a visitor needs to board this ride, in centimetres. */
    private final int minimumHeightCm;

    /** True while the ride may not be used because of an inspection. */
    private boolean closedForInspection;

    /** Outcome of the most recent inspection, e.g. "PASSED" or "NOT YET INSPECTED". */
    private String lastInspectionResult;

    /** Short notes recorded during the most recent inspection. */
    private String lastInspectionNotes;

    /** How many inspections this ride has had today. */
    private int inspectionsCarriedOut;

    /**
     * Creates a ride that has not been inspected yet.
     *
     * @param id                  unique code, e.g. "R1001"
     * @param name                public name, e.g. "Thunder Coaster"
     * @param maxVisitorsPerCycle how many visitors one dispatch serves
     * @param minimumHeightCm     minimum boarding height in centimetres
     */
    public Ride(String id, String name, int maxVisitorsPerCycle, int minimumHeightCm) {
        super(id, name, maxVisitorsPerCycle);
        if (minimumHeightCm < 0 || minimumHeightCm > 250) {
            throw new IllegalArgumentException("Minimum height must be between 0 and 250 cm but was "
                    + minimumHeightCm + ".");
        }
        this.minimumHeightCm = minimumHeightCm;
        this.lastInspectionResult = "NOT YET INSPECTED";
        this.lastInspectionNotes = "";
    }

    /**
     * @return the minimum boarding height in centimetres
     */
    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    /**
     * @return how many inspections this ride has had today
     */
    public int getInspectionsCarriedOut() {
        return inspectionsCarriedOut;
    }

    /**
     * @return the outcome of the most recent inspection
     */
    public String getLastInspectionResult() {
        return lastInspectionResult;
    }

    /**
     * @return the notes recorded during the most recent inspection
     */
    public String getLastInspectionNotes() {
        return lastInspectionNotes;
    }

    /**
     * Restores the inspection state when the ride is loaded from a backup file.
     *
     * @param lastResult the recorded outcome
     * @param notes      the recorded notes
     * @param closed     true when the ride was closed (out of service) in the backup
     */
    public void restoreInspectionState(String lastResult, String notes, boolean closed) {
        this.lastInspectionResult = (lastResult == null || lastResult.trim().isEmpty())
                ? "NOT YET INSPECTED" : lastResult.trim();
        this.lastInspectionNotes = (notes == null) ? "" : notes.trim();
        this.closedForInspection = closed;
    }

    /**
     * The ride's own rule: it runs only with an operator, with somebody waiting, and while it is
     * not closed for inspection.
     *
     * @return null when a dispatch may run, otherwise the reason it may not
     */
    @Override
    protected String cyclePreconditionFailure() {
        if (getOperator() == null) {
            return "no operator has been assigned";
        }
        if (closedForInspection) {
            return "the ride is closed for inspection (" + lastInspectionResult + ")";
        }
        if (getWaitingCount() == 0) {
            return "nobody is waiting in the line";
        }
        return null;
    }

    /**
     * @return "dispatch", the word used in this ride's cycle logs
     */
    @Override
    protected String getCycleVerb() {
        return "dispatch";
    }

    /**
     * @return "Ride"
     */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * @return the name used in inspection log messages
     */
    @Override
    public String getInspectionName() {
        return "Ride '" + getName() + "' (" + getId() + ")";
    }

    /**
     * @return the checks a ride needs
     */
    @Override
    public String getInspectionChecklist() {
        return "restraints, brakes and emergency stop";
    }

    /**
     * Closes the ride and marks the inspection as in progress.
     *
     * @param inspectorName the staff member carrying out the inspection
     */
    @Override
    public void beginInspection(String inspectorName) {
        closedForInspection = true;
        lastInspectionResult = "INSPECTION IN PROGRESS";
        lastInspectionNotes = "carried out by " + inspectorName;
    }

    /**
     * Records the outcome. A pass reopens the ride; a failure keeps it closed until it is repaired.
     *
     * @param passed true when the ride passed
     * @param notes  what was checked or what is wrong
     */
    @Override
    public void recordInspectionResult(boolean passed, String notes) {
        inspectionsCarriedOut++;
        lastInspectionResult = passed ? "PASSED" : "FAILED";
        lastInspectionNotes = (notes == null) ? "" : notes.trim();
        closedForInspection = !passed;
    }

    /**
     * @return true while the ride may not be used
     */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * @return a readable inspection status
     */
    @Override
    public String getInspectionStatus() {
        return lastInspectionResult
                + (closedForInspection ? " (OUT OF SERVICE)" : " (open to visitors)")
                + (lastInspectionNotes.isEmpty() ? "" : " - " + lastInspectionNotes);
    }

    /**
     * @return the attraction summary plus the ride's own details and inspection state
     */
    @Override
    public String toString() {
        return super.toString() + " | min height: " + minimumHeightCm + " cm | inspection: "
                + getInspectionStatus();
    }
}
