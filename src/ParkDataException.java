/**
 * Checked exception raised when a line of the backup file cannot be understood.
 *
 * <p>Part 7 requires the loader to survive a malformed line instead of crashing, so a broken record
 * is reported by throwing this exception, which the loader catches per line, logs and then skips.
 * Because it is checked, the compiler forces every method that parses a record to declare it.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class ParkDataException extends Exception {

    /** Version number used when this exception is serialised. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with an explanation of what is wrong with the record.
     *
     * @param message the explanation, e.g. "RIDE record needs 10 fields but had 3"
     */
    public ParkDataException(String message) {
        super(message);
    }
}
