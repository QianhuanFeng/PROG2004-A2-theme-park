/**
 * A member of the park's staff who operates an attraction and can inspect anything that is
 * {@link Inspectable}.
 *
 * <p>Part 2 additions on top of {@link Person}: a job role and a shift (the extra information
 * appropriate to a staff member's role), a count of the inspections this staff member has carried
 * out, and the behaviour {@link #performInspection(Inspectable)}. Thanks to the
 * {@code Inspectable} contract that method accepts a ride <b>or</b> a toilet: the staff class does
 * not need to know which concrete class it is inspecting, which is the whole point of a shared
 * interface.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class Staff extends Person {

    /** Job title of this staff member, e.g. "Ride Operator" or "Safety Inspector". */
    private String role;

    /** Shift worked today, e.g. "Morning" or "Afternoon". */
    private String shift;

    /** How many inspections this staff member has completed today. */
    private int inspectionsCompleted;

    /**
     * Convenience constructor: an attractions attendant on the morning shift.
     *
     * @param id   identifier made of digits only
     * @param name full name
     * @param age  age in years
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Attractions Attendant", "Morning");
    }

    /**
     * Full constructor.
     *
     * @param id    identifier made of digits only
     * @param name  full name
     * @param age   age in years
     * @param role  job title, must not be blank
     * @param shift shift worked, must not be blank
     */
    public Staff(String id, String name, int age, String role, String shift) {
        super(id, name, age);
        setRole(role);
        setShift(shift);
    }

    /**
     * @return the job title of this staff member
     */
    public String getRole() {
        return role;
    }

    /**
     * Replaces the job title after validating it.
     *
     * @param role the new job title, must not be blank
     * @throws IllegalArgumentException if the role is null or blank
     */
    public void setRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("A role is required.");
        }
        this.role = role.trim();
    }

    /**
     * @return the shift this staff member works today
     */
    public String getShift() {
        return shift;
    }

    /**
     * Replaces the shift after validating it.
     *
     * @param shift the new shift, must not be blank
     * @throws IllegalArgumentException if the shift is null or blank
     */
    public void setShift(String shift) {
        if (shift == null || shift.trim().isEmpty()) {
            throw new IllegalArgumentException("A shift is required.");
        }
        this.shift = shift.trim();
    }

    /**
     * @return how many inspections this staff member has completed today
     */
    public int getInspectionsCompleted() {
        return inspectionsCompleted;
    }

    /**
     * Carries out a routine inspection that is expected to pass.
     *
     * @param target the ride or toilet to inspect
     * @return true when the target passed the inspection
     */
    public boolean performInspection(Inspectable target) {
        return performInspection(target, true, "Routine safety check passed.");
    }

    /**
     * Carries out an inspection of anything that can be inspected, recording the outcome.
     *
     * <p>Sequence enforced by the contract: the target is closed
     * ({@link Inspectable#beginInspection(String)}), the checks are "performed" (in this simulation
     * that is these two log lines), the result is recorded
     * ({@link Inspectable#recordInspectionResult(boolean, String)}), and the target is reopened only
     * if it passed. A ride that fails stays closed, so it cannot serve guests until it is fixed and
     * re-inspected - which is what a real safety process would do.</p>
     *
     * @param target the ride or toilet to inspect
     * @param passed true when the checks passed
     * @param notes  short description of what was checked or found
     * @return true when the target passed the inspection
     */
    public boolean performInspection(Inspectable target, boolean passed, String notes) {
        if (target == null) {
            System.out.println("[INSPECTION] " + getName() + " cannot inspect 'null'.");
            return false;
        }
        System.out.println("[INSPECTION] " + getName() + " (" + role + ") begins inspecting "
                + target.getInspectionName() + ".");
        // 1. close the target so it cannot be used while the inspection is under way
        target.beginInspection(getName());
        System.out.println("             status now: " + target.getInspectionStatus()
                + " | closed for use: " + target.isClosedForInspection());
        // 2. "perform" the checks - a simulation of the physical walk-around
        System.out.println("             checking " + target.getInspectionChecklist() + "...");
        // 3. record the result; a failed item stays closed until it is repaired
        target.recordInspectionResult(passed, notes);
        inspectionsCompleted++;
        System.out.println("             result recorded: " + (passed ? "PASSED" : "FAILED")
                + " (" + notes + ") | status: " + target.getInspectionStatus()
                + " | closed for use: " + target.isClosedForInspection());
        return passed;
    }

    /**
     * Prints every detail of the staff member.
     *
     * @return the person details plus role, shift and inspections completed
     */
    @Override
    public String toString() {
        return "Staff " + super.toString() + " | role: " + role + " | shift: " + shift
                + " | inspections today: " + inspectionsCompleted;
    }
}
