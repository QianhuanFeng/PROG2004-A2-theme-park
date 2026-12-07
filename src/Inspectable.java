/**
 * The shared contract for "something a member of staff can inspect".
 *
 * <p>Part 2 of the brief needs one reusable idea of an inspectable thing, honoured by types that
 * share <b>no common ancestor</b>: a {@link Ride} (which is also an {@link Attraction}) and a
 * {@link Toilet} (which is a facility, not an attraction). A class hierarchy cannot express that,
 * because a toilet must not extend {@code Attraction}; an <b>interface</b> can, because any class
 * may implement it while keeping its own inheritance.</p>
 *
 * <p>What belongs in the contract is only what any inspectable object must be able to do:
 * report its display name, be closed when an inspection starts, have the outcome recorded, say
 * whether it is currently closed, and report its status. What does <b>not</b> belong is anything
 * about running an attraction (serving visitors, waiting lines, cycles): a toilet has none of
 * that, and putting it here would force the toilet to pretend it does.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public interface Inspectable {

    /**
     * @return a human readable name used in inspection log messages, e.g.
     *         "Ride Thunder Coaster" or "Toilet T3001 (Block A)"
     */
    String getInspectionName();

    /**
     * @return the checks that must be carried out on this kind of object, e.g.
     *         "restraints, brakes and emergency stop" for a ride or
     *         "cleanliness, supplies and hand dryers" for a toilet
     */
    String getInspectionChecklist();

    /**
     * Closes the object while an inspection is under way, so it cannot be used.
     *
     * @param inspectorName name of the staff member performing the inspection
     */
    void beginInspection(String inspectorName);

    /**
     * Records the outcome of the inspection. Passing reopens the object; failing keeps it closed
     * until it is repaired and inspected again.
     *
     * @param passed true when the object passed
     * @param notes  short description of the checks or of the fault found
     */
    void recordInspectionResult(boolean passed, String notes);

    /**
     * @return true while the object may not be used because an inspection is in progress or because
     *         it failed its last inspection
     */
    boolean isClosedForInspection();

    /**
     * @return a readable description of the current inspection status
     */
    String getInspectionStatus();
}
