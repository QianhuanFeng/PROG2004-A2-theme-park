import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The whole park: every attraction, every staff member, every facility, and the park-wide numbers
 * management asks for (Part 6).
 *
 * <p>Collections chosen here and why:</p>
 * <ul>
 *   <li>{@code HashMap<String, Attraction> attractionsById} - the park must find an attraction
 *       <b>directly from its identifier</b>, in one step. A map associates the key with the object,
 *       giving {@code get} without scanning; an {@code ArrayList} would need a loop over every
 *       attraction on every lookup. A {@code TreeMap} would sort by key but is not needed, so the
 *       plain hash map is the right fit.</li>
 *   <li>{@code HashSet<Visitor> detected per report} - distinct visitors. A {@code Set} refuses
 *       duplicates, so a visitor who attended three attractions is counted once; the history of an
 *       attraction, by contrast, is an {@code ArrayList}, because there a repeat visit must be
 *       counted again.</li>
 *   <li>{@code LinkedHashMap<String, Staff> staffRegister} - staff keyed by id for fast lookup, but
 *       insertion order is kept so a backup file lists staff in a stable order.</li>
 *   <li>{@code ArrayList<Toilet> toilets} - a small, ordered list of facilities; there is no key
 *       lookup requirement, so a list is enough.</li>
 * </ul>
 *
 * <p>CRUD offered by this class:</p>
 * <pre>
 * create  registerAttraction(Attraction), registerStaff(Staff), registerToilet(Toilet)
 * read    findAttraction(String), getAttraction(String), findStaff(String), findToilet(String),
 *         getAttractionsSortedById(), getToilets(), displaySummary(),
 *         getTotalSeatsServed(), countDistinctVisitors()
 * update  an attraction found by id is a live object: runCycle, assignOperator etc. act on it
 * delete  (not required by the brief: a park does not remove an attraction mid-day)
 * </pre>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class ThemePark {

    /** Name of the park, used in log messages. */
    private final String parkName;

    /** Attractions keyed by their unique identifier: O(1) lookup by id. */
    private final Map<String, Attraction> attractionsById = new HashMap<>();

    /** Staff keyed by id, insertion order preserved for stable backups. */
    private final Map<String, Staff> staffRegister = new LinkedHashMap<>();

    /** Toilets and other inspectable facilities. */
    private final List<Toilet> toilets = new ArrayList<>();

    /**
     * Creates an empty park.
     *
     * @param parkName the name of the park
     */
    public ThemePark(String parkName) {
        if (parkName == null || parkName.trim().isEmpty()) {
            throw new IllegalArgumentException("A park name is required.");
        }
        this.parkName = parkName.trim();
    }

    /**
     * @return the name of the park
     */
    public String getParkName() {
        return parkName;
    }

    /**
     * Adds an attraction to the park.
     *
     * <p>The identifier is the map key, so it must be unique: registering a second attraction with
     * an existing id is refused, which protects the single-step lookup used everywhere else.</p>
     *
     * @param attraction the attraction to add
     * @return true when it was registered
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[PARK] A null attraction cannot be registered.");
            return false;
        }
        if (attractionsById.containsKey(attraction.getId())) {
            System.out.println("[PARK] An attraction with id " + attraction.getId()
                    + " is already registered - '" + attraction.getName() + "' was not added.");
            return false;
        }
        attractionsById.put(attraction.getId(), attraction);
        System.out.println("[PARK] Registered " + attraction.getKind() + " '" + attraction.getName()
                + "' with id " + attraction.getId() + " in " + parkName + ".");
        return true;
    }

    /**
     * Looks an attraction up by identifier and logs the result.
     *
     * @param id the identifier to look for
     * @return the attraction, or null when the id is unknown
     */
    public Attraction findAttraction(String id) {
        Attraction found = getAttraction(id);
        if (found == null) {
            System.out.println("[PARK] Lookup for id '" + id + "' failed: no such attraction in "
                    + parkName + ".");
            return null;
        }
        System.out.println("[PARK] Lookup for id '" + id + "' found " + found.getKind() + " '"
                + found.getName() + "'.");
        return found;
    }

    /**
     * Looks an attraction up by identifier without printing anything (used by the file loader,
     * which has its own messages).
     *
     * @param id the identifier to look for
     * @return the attraction, or null when the id is unknown
     */
    public Attraction getAttraction(String id) {
        if (id == null) {
            return null;
        }
        return attractionsById.get(id.trim());
    }

    /**
     * @return how many attractions are registered
     */
    public int getAttractionCount() {
        return attractionsById.size();
    }

    /**
     * @return every attraction, ordered by identifier so the console output is stable
     */
    public List<Attraction> getAttractionsSortedById() {
        List<Attraction> all = new ArrayList<>(attractionsById.values());
        Collections.sort(all, new Comparator<Attraction>() {
            @Override
            public int compare(Attraction first, Attraction second) {
                return first.getId().compareTo(second.getId());
            }
        });
        return all;
    }

    /**
     * Adds a staff member to the park register.
     *
     * @param staff the staff member
     * @return true when the staff member was added
     */
    public boolean registerStaff(Staff staff) {
        if (staff == null) {
            System.out.println("[PARK] A null staff member cannot be registered.");
            return false;
        }
        if (staffRegister.containsKey(staff.getId())) {
            System.out.println("[PARK] Staff id " + staff.getId()
                    + " already exists - " + staff.getName() + " was not added.");
            return false;
        }
        staffRegister.put(staff.getId(), staff);
        System.out.println("[PARK] Registered staff " + staff.getName() + " (" + staff.getId()
                + ", " + staff.getRole() + ").");
        return true;
    }

    /**
     * @param id the staff identifier
     * @return the staff member, or null when the id is unknown
     */
    public Staff findStaff(String id) {
        if (id == null) {
            return null;
        }
        return staffRegister.get(id.trim());
    }

    /**
     * @return the staff register in insertion order
     */
    public Collection<Staff> getStaff() {
        return Collections.unmodifiableCollection(staffRegister.values());
    }

    /**
     * Adds a toilet block to the park's facilities.
     *
     * @param toilet the toilet block
     * @return true when it was added
     */
    public boolean registerToilet(Toilet toilet) {
        if (toilet == null) {
            System.out.println("[PARK] A null toilet cannot be registered.");
            return false;
        }
        for (Toilet existing : toilets) {
            if (existing.getId().equals(toilet.getId())) {
                System.out.println("[PARK] A facility with id " + toilet.getId()
                        + " already exists - not added.");
                return false;
            }
        }
        toilets.add(toilet);
        System.out.println("[PARK] Registered facility " + toilet.getInspectionName() + ".");
        return true;
    }

    /**
     * @param id the facility identifier
     * @return the toilet, or null when the id is unknown
     */
    public Toilet findToilet(String id) {
        if (id == null) {
            return null;
        }
        for (Toilet toilet : toilets) {
            if (toilet.getId().equals(id.trim())) {
                return toilet;
            }
        }
        return null;
    }

    /**
     * @return the facilities of the park
     */
    public List<Toilet> getToilets() {
        return Collections.unmodifiableList(toilets);
    }

    /**
     * @return the total number of seats served by every attraction in the park
     */
    public int getTotalSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractionsById.values()) {
            total += attraction.getSeatsServed();
        }
        return total;
    }

    /**
     * Counts the distinct visitors the park has admitted today.
     *
     * <p>All histories are united in one {@link HashSet}: adding an element that {@code equals} an
     * element already present does nothing, so a visitor who attended several attractions is
     * counted exactly once. This relies on {@link Visitor#equals(Object)} and
     * {@link Visitor#hashCode()} being based on the id.</p>
     *
     * @return the number of different people served anywhere in the park
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractionsById.values()) {
            distinct.addAll(attraction.getVisitHistorySnapshot());
        }
        return distinct.size();
    }

    /**
     * @return the distinct visitors themselves, for reporting by name
     */
    public Set<Visitor> getDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractionsById.values()) {
            distinct.addAll(attraction.getVisitHistorySnapshot());
        }
        return distinct;
    }

    /**
     * Prints a management summary: one line per attraction with its seats served, then the totals.
     */
    public void displaySummary() {
        System.out.println("[PARK SUMMARY] " + parkName + " - " + attractionsById.size()
                + " attraction(s), " + toilets.size() + " facility(ies).");
        for (Attraction attraction : getAttractionsSortedById()) {
            String operatorName = (attraction.getOperator() == null)
                    ? "none" : attraction.getOperator().getName();
            System.out.println("        " + attraction.getId() + "  " + attraction.getName()
                    + "  | seats served: " + attraction.getSeatsServed()
                    + " | waiting: " + attraction.getWaitingCount()
                    + " | cycles: " + attraction.getCyclesRun()
                    + " | operator: " + operatorName);
        }
        System.out.println("        TOTAL seats served (repeat visits count again): "
                + getTotalSeatsServed());
        System.out.println("        DISTINCT visitors admitted (each person counted once): "
                + countDistinctVisitors());
    }

    /**
     * @return a one line description of the park
     */
    @Override
    public String toString() {
        return "ThemePark '" + parkName + "' with " + attractionsById.size() + " attraction(s) and "
                + toilets.size() + " facility(ies)";
    }
}
