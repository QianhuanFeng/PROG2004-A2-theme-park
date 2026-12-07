/**
 * The single park-wide tally of visitors served (Part 8).
 *
 * <p>Several attractions update this one number from different threads at the same time. A plain
 * {@code int} would be unsafe: {@code total = total + seats} is really "read, add, write", and two
 * threads can read the same old value and lose one of the additions. The methods are therefore
 * {@code synchronized}, so only one thread at a time can read-modify-write the field and the final
 * total is always correct, no matter how the cycles interleave.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class VisitorTally {

    /** Visitors served across every attraction so far. */
    private int totalVisitorsServed;

    /**
     * Adds the visitors served by one cycle to the park-wide total.
     *
     * @param seats how many visitors that cycle served; zero and negative values are ignored
     */
    public synchronized void add(int seats) {
        if (seats > 0) {
            totalVisitorsServed += seats;
        }
    }

    /**
     * @return the park-wide total of visitors served
     */
    public synchronized int getTotal() {
        return totalVisitorsServed;
    }

    /**
     * Sets the total back to zero, ready for a new demonstration.
     */
    public synchronized void reset() {
        totalVisitorsServed = 0;
    }
}
