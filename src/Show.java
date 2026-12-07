/**
 * A show: a live performance attraction.
 *
 * <p>It extends {@link Attraction} and therefore shares the identifier, the waiting line, the
 * history, the operator, the batch size and the cycle counter, but it deliberately does <b>not</b>
 * implement {@link Inspectable}: a show is just performers on a stage and needs no safety
 * inspection, which is exactly the distinction the brief draws in its table.</p>
 *
 * <p>Its own rule (Part 5): a performance goes ahead whenever there is an operator, even if nobody
 * is waiting - an empty performance still counts as a cycle. That is the only difference from a
 * ride, and it is expressed in one overridden method rather than in duplicated code.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class Show extends Attraction {

    /** How long one performance lasts, in minutes. */
    private final int durationMinutes;

    /** Genre of the show, e.g. "Magic", "Acrobatics" or "Comedy". */
    private String genre;

    /**
     * Creates a show.
     *
     * @param id                  unique code, e.g. "S2001"
     * @param name                public name, e.g. "Grand Illusion Show"
     * @param maxVisitorsPerCycle how many visitors one performance admits
     * @param durationMinutes     length of one performance in minutes
     * @param genre               genre of the show, must not be blank
     */
    public Show(String id, String name, int maxVisitorsPerCycle, int durationMinutes, String genre) {
        super(id, name, maxVisitorsPerCycle);
        if (durationMinutes < 1 || durationMinutes > 240) {
            throw new IllegalArgumentException("A show must last between 1 and 240 minutes but was "
                    + durationMinutes + ".");
        }
        this.durationMinutes = durationMinutes;
        setGenre(genre);
    }

    /**
     * @return the length of one performance in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * @return the genre of this show
     */
    public String getGenre() {
        return genre;
    }

    /**
     * Replaces the genre after validating it.
     *
     * @param genre the new genre, must not be blank
     * @throws IllegalArgumentException if the genre is null or blank
     */
    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("A show genre is required.");
        }
        this.genre = genre.trim();
    }

    /**
     * The show's own rule: it needs an operator, but it runs whether or not anybody is waiting.
     *
     * @return null when a performance may run, otherwise the reason it may not
     */
    @Override
    protected String cyclePreconditionFailure() {
        if (getOperator() == null) {
            return "no operator has been assigned";
        }
        return null;
    }

    /**
     * @return "performance", the word used in this show's cycle logs
     */
    @Override
    protected String getCycleVerb() {
        return "performance";
    }

    /**
     * @return "Show"
     */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * @return the attraction summary plus the show's own details
     */
    @Override
    public String toString() {
        return super.toString() + " | duration: " + durationMinutes + " min | genre: " + genre;
    }
}
