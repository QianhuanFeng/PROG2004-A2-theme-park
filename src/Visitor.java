/**
 * A visitor of the theme park.
 *
 * <p>Part 1 additions on top of {@link Person}:</p>
 * <ul>
 *   <li>a {@code ticketType} and an {@code annualPassHolder} flag, which is the extra information
 *       appropriate to a visitor's role;</li>
 *   <li>{@link Comparable}: the park can order visitors by age with {@code Collections.sort(...)}
 *       or with a {@code TreeSet}, because the ordering rule lives inside the class itself;</li>
 *   <li>{@link #equals(Object)} / {@link #hashCode()} based on the id only: two {@code Visitor}
 *       objects that carry the same id represent the same human being. This is what later lets a
 *       {@code HashSet} (Part 6) drop duplicates and lets {@code ArrayList.contains(...)}
 *       (Part 4) recognise a visitor who has already been served.</li>
 * </ul>
 *
 * <p>Two constructors are provided (constructor overloading): the short one supplies a sensible
 * default ("Day Pass", not an annual holder) when the caller only knows the basics.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Default ticket used when the caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "Day Pass";

    /** Kind of ticket this visitor holds, e.g. "Day Pass" or "Family Pass". */
    private String ticketType;

    /** True when this visitor holds an annual pass. */
    private boolean annualPassHolder;

    /**
     * Convenience constructor: a day-pass visitor who is not an annual holder.
     *
     * @param id   identifier made of digits only
     * @param name full name
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE, false);
    }

    /**
     * Full constructor.
     *
     * @param id              identifier made of digits only
     * @param name            full name
     * @param age             age in years
     * @param ticketType      kind of ticket, must not be blank
     * @param annualPassHolder true when the visitor holds an annual pass
     */
    public Visitor(String id, String name, int age, String ticketType, boolean annualPassHolder) {
        super(id, name, age);
        setTicketType(ticketType);
        this.annualPassHolder = annualPassHolder;
    }

    /**
     * @return the kind of ticket this visitor holds
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Replaces the ticket type after validating it.
     *
     * @param ticketType the new ticket type, must not be blank
     * @throws IllegalArgumentException if the ticket type is null or blank
     */
    public void setTicketType(String ticketType) {
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("A ticket type is required.");
        }
        this.ticketType = ticketType.trim();
    }

    /**
     * @return true when this visitor holds an annual pass
     */
    public boolean isAnnualPassHolder() {
        return annualPassHolder;
    }

    /**
     * Changes the annual-pass flag.
     *
     * @param annualPassHolder the new value
     */
    public void setAnnualPassHolder(boolean annualPassHolder) {
        this.annualPassHolder = annualPassHolder;
    }

    /**
     * Orders visitors by age.
     *
     * <p>The natural order is age first (the rule the brief asks for). Visitors of the same age are
     * then ordered by name and finally by id, so the order is <b>total</b>: no two different
     * visitors ever compare as equal. That keeps {@code TreeSet} from silently dropping a
     * same-aged visitor, which would happen if {@code compareTo} returned 0 for different people.</p>
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number as this visitor is younger than, the
     *         same age as, or older than {@code other}
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new NullPointerException("Cannot compare a visitor with null.");
        }
        int byAge = Integer.compare(this.getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        int byName = this.getName().compareTo(other.getName());
        if (byName != 0) {
            return byName;
        }
        return this.getId().compareTo(other.getId());
    }

    /**
     * Two visitors are the same person when they carry the same id.
     *
     * <p>This is the Java way of expressing "same person": {@code HashSet}, {@code contains} and
     * {@code remove} all use {@code equals} to decide whether an element is already present.</p>
     *
     * @param other the object to compare with
     * @return true when {@code other} is a visitor with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return this.getId().equals(visitor.getId());
    }

    /**
     * @return a hash value consistent with {@link #equals(Object)}: derived from the id only
     */
    @Override
    public int hashCode() {
        return this.getId().hashCode();
    }

    /**
     * Prints every detail of the visitor in a readable form.
     *
     * @return the person details plus the ticket information
     */
    @Override
    public String toString() {
        String pass = annualPassHolder ? "annual pass holder" : "single day ticket";
        return "Visitor " + super.toString() + " | ticket: " + ticketType + " (" + pass + ")";
    }
}
