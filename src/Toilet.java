/**
 * A toilet block: a park facility that is <b>not</b> an attraction but that staff must inspect.
 *
 * <p>This class is the proof that the {@link Inspectable} contract is reusable. A toilet has no
 * waiting line, no history, no operator and no cycles, so it shares no ancestor with a
 * {@link Ride}; it simply implements the same interface, and therefore
 * {@code staff.performInspection(toilet)} compiles and works exactly like the call on a ride.
 * Car parks and first-aid stations added later would follow this same pattern.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class Toilet implements Inspectable {

    /** Unique code of this facility, e.g. "T3001". */
    private final String id;

    /** Where the block is, e.g. "Block A, near the main gate". */
    private String location;

    /** Cleanliness of the block, e.g. "CLEAN" or "NEEDS ATTENTION". */
    private String cleanliness;

    /** True while the block may not be used because of an inspection. */
    private boolean closedForInspection;

    /** Readable status of the most recent inspection. */
    private String inspectionStatus;

    /** How many visitors have used this block today. */
    private int usesToday;

    /**
     * Creates a toilet block.
     *
     * @param id          unique code
     * @param location    where the block is, must not be blank
     * @param cleanliness current cleanliness, must not be blank
     */
    public Toilet(String id, String location, String cleanliness) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility id is required.");
        }
        this.id = id.trim();
        setLocation(location);
        setCleanliness(cleanliness);
        this.closedForInspection = false;
        this.inspectionStatus = "NOT YET INSPECTED";
    }

    /**
     * @return the unique code of this facility
     */
    public String getId() {
        return id;
    }

    /**
     * @return where the block is
     */
    public String getLocation() {
        return location;
    }

    /**
     * Replaces the location after validating it.
     *
     * @param location the new location, must not be blank
     */
    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility location is required.");
        }
        this.location = location.trim();
    }

    /**
     * @return the current cleanliness of the block
     */
    public String getCleanliness() {
        return cleanliness;
    }

    /**
     * Replaces the cleanliness after validating it.
     *
     * @param cleanliness the new cleanliness, must not be blank
     */
    public void setCleanliness(String cleanliness) {
        if (cleanliness == null || cleanliness.trim().isEmpty()) {
            throw new IllegalArgumentException("A cleanliness value is required.");
        }
        this.cleanliness = cleanliness.trim();
    }

    /**
     * @return how many visitors have used this block today
     */
    public int getUsesToday() {
        return usesToday;
    }

    /**
     * Lets a visitor use the block, unless it is closed for an inspection.
     *
     * @param visitor the visitor who wants to use the facility
     * @return true when the visitor could enter
     */
    public boolean use(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[TOILET] A null visitor cannot use " + getInspectionName() + ".");
            return false;
        }
        if (closedForInspection) {
            System.out.println("[TOILET] " + visitor.getName() + " cannot use " + getInspectionName()
                    + " - it is closed while it is being inspected.");
            return false;
        }
        usesToday++;
        System.out.println("[TOILET] " + visitor.getName() + " used " + getInspectionName() + ".");
        return true;
    }

    /**
     * Restores the state of this facility when the park is loaded from a backup file.
     *
     * @param cleanliness     the saved cleanliness value
     * @param inspectionStatus the saved inspection status
     * @param closed          true when the block was closed in the backup
     */
    public void restoreState(String cleanliness, String inspectionStatus, boolean closed) {
        setCleanliness(cleanliness);
        this.inspectionStatus = (inspectionStatus == null || inspectionStatus.trim().isEmpty())
                ? "NOT YET INSPECTED" : inspectionStatus.trim();
        this.closedForInspection = closed;
    }

    /**
     * @return the name used in inspection log messages
     */
    @Override
    public String getInspectionName() {
        return "Toilet " + id + " (" + location + ")";
    }

    /**
     * @return the checks a toilet block needs
     */
    @Override
    public String getInspectionChecklist() {
        return "cleanliness, supplies and hand dryers";
    }

    /**
     * Closes the block while an inspection is under way.
     *
     * @param inspectorName the staff member carrying out the inspection
     */
    @Override
    public void beginInspection(String inspectorName) {
        closedForInspection = true;
        inspectionStatus = "INSPECTION IN PROGRESS by " + inspectorName;
    }

    /**
     * Records the outcome. A pass reopens the block and marks it clean; a failure keeps it closed.
     *
     * @param passed true when the block passed
     * @param notes  what was found
     */
    @Override
    public void recordInspectionResult(boolean passed, String notes) {
        inspectionStatus = passed ? "PASSED" : "FAILED";
        closedForInspection = !passed;
        if (passed) {
            cleanliness = "CLEAN";
        } else {
            cleanliness = "NEEDS ATTENTION";
        }
        if (notes != null && !notes.trim().isEmpty()) {
            inspectionStatus = inspectionStatus + " - " + notes.trim();
        }
    }

    /**
     * @return true while the block may not be used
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
        return inspectionStatus;
    }

    /**
     * @return the facility summary
     */
    @Override
    public String toString() {
        return "Toilet [" + id + "] " + location + " | cleanliness: " + cleanliness
                + " | status: " + inspectionStatus + " | uses today: " + usesToday;
    }
}
