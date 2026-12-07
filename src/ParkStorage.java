import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves the whole park to a text file and reads it back (Part 7).
 *
 * <p>File design decision: <b>one file</b> for the whole park, one record per line, values separated
 * by commas. A single file keeps the day's state together and makes the backup easy to hand over;
 * one file per attraction would multiply the failure modes. The first value of each line is the
 * record type, so one file can hold several kinds of record:</p>
 *
 * <pre>
 * STAFF,id,name,age,role,shift
 * TOILET,id,location,cleanliness,inspectionStatus,closed
 * RIDE,id,name,maxPerCycle,cyclesRun,operatorId,minHeight,lastInspectionResult,notes,closed
 * SHOW,id,name,maxPerCycle,cyclesRun,operatorId,durationMinutes,genre
 * QUEUE,attractionId,visitorId,visitorName,visitorAge,ticketType,annualPass
 * HISTORY,attractionId,visitorId,visitorName,visitorAge,ticketType,annualPass
 * </pre>
 *
 * <p>Every queue and history line carries the visitor's details, so a visitor can be rebuilt even
 * when the same person appears in several lines; {@link Visitor#equals(Object)} then unites them
 * again in the park-wide distinct count.</p>
 *
 * <p>Failure handling, as the brief requires: a missing file, an unreadable file and a malformed
 * line are all reported and survived. Reading is done in two passes - records are first sorted by
 * type, then rebuilt in dependency order (staff, facilities, attractions, queues, histories) - and
 * each record is parsed inside its own try/catch, so one bad line never costs the rest of the park.
 * Both directions use try-with-resources, so the reader/writer is closed whatever happens.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public final class ParkStorage {

    /** First line of every backup file. */
    private static final String FILE_HEADER = "# PROG2004 A2 theme park backup - one record per line, comma separated";

    /** Record types this loader understands. */
    private static final String[] KNOWN_TYPES = {"STAFF", "TOILET", "RIDE", "SHOW", "QUEUE", "HISTORY"};

    /**
     * Utility class: it is never instantiated.
     */
    private ParkStorage() {
    }

    /**
     * Writes the park's staff, facilities, attractions, waiting lines and histories to a text file.
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return true when the whole park was written
     */
    public static boolean savePark(ThemePark park, String fileName) {
        if (park == null || fileName == null || fileName.trim().isEmpty()) {
            System.out.println("[SAVE] A park and a file name are required.");
            return false;
        }
        int attractionsWritten = 0;
        int queueEntriesWritten = 0;
        int historyEntriesWritten = 0;
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println(FILE_HEADER);
            writer.println("# park: " + clean(park.getParkName()));

            for (Staff staff : park.getStaff()) {
                writer.println("STAFF," + clean(staff.getId()) + "," + clean(staff.getName()) + ","
                        + staff.getAge() + "," + clean(staff.getRole()) + "," + clean(staff.getShift()));
            }
            for (Toilet toilet : park.getToilets()) {
                writer.println("TOILET," + clean(toilet.getId()) + "," + clean(toilet.getLocation())
                        + "," + clean(toilet.getCleanliness()) + ","
                        + clean(toilet.getInspectionStatus()) + ","
                        + toilet.isClosedForInspection());
            }
            for (Attraction attraction : park.getAttractionsSortedById()) {
                String operatorId = (attraction.getOperator() == null)
                        ? "" : attraction.getOperator().getId();
                if (attraction instanceof Ride) {
                    Ride ride = (Ride) attraction;
                    writer.println("RIDE," + clean(ride.getId()) + "," + clean(ride.getName()) + ","
                            + ride.getMaxVisitorsPerCycle() + "," + ride.getCyclesRun() + ","
                            + clean(operatorId) + "," + ride.getMinimumHeightCm() + ","
                            + clean(ride.getLastInspectionResult()) + ","
                            + clean(ride.getLastInspectionNotes()) + ","
                            + ride.isClosedForInspection());
                } else if (attraction instanceof Show) {
                    Show show = (Show) attraction;
                    writer.println("SHOW," + clean(show.getId()) + "," + clean(show.getName()) + ","
                            + show.getMaxVisitorsPerCycle() + "," + show.getCyclesRun() + ","
                            + clean(operatorId) + "," + show.getDurationMinutes() + ","
                            + clean(show.getGenre()));
                } else {
                    System.out.println("[SAVE] Skipped unknown attraction type: " + attraction);
                    continue;
                }
                attractionsWritten++;

                for (Visitor visitor : attraction.getWaitingLineSnapshot()) {
                    writer.println(visitorLine("QUEUE", attraction.getId(), visitor));
                    queueEntriesWritten++;
                }
                for (Visitor visitor : attraction.getVisitHistorySnapshot()) {
                    writer.println(visitorLine("HISTORY", attraction.getId(), visitor));
                    historyEntriesWritten++;
                }
            }
            // try-with-resources flushes and closes the writer here, even if something above failed
        } catch (IOException exception) {
            System.out.println("[SAVE] Could not write " + fileName + ": " + exception.getMessage());
            return false;
        }
        System.out.println("[SAVE] Saved " + park.getParkName() + " to "
                + new File(fileName).getAbsolutePath() + ": "
                + attractionsWritten + " attraction(s), " + queueEntriesWritten
                + " waiting visitor(s), " + historyEntriesWritten + " history entr(ies).");
        return true;
    }

    /**
     * Reads a backup file back into a fresh, working park.
     *
     * @param fileName the file to read
     * @return a park holding everything that could be restored (empty when the file is missing)
     */
    public static ThemePark loadPark(String fileName) {
        ThemePark park = new ThemePark("Restored Theme Park");
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("[LOAD] A file name is required - nothing was restored.");
            return park;
        }
        File file = new File(fileName.trim());
        if (!file.exists()) {
            System.out.println("[LOAD] Backup file " + new File(fileName).getAbsolutePath()
                    + " does not exist - starting with an empty park.");
            return park;
        }

        // pass 1: collect every line, grouped by record type, so records can be rebuilt in order
        Map<String, List<String[]>> records = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmedLine = line.trim();
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    continue;
                }
                String[] fields = trimmedLine.split(",", -1);
                for (int index = 0; index < fields.length; index++) {
                    fields[index] = fields[index].trim();
                }
                if (fields.length < 2) {
                    System.out.println("[LOAD] Line " + lineNumber + " is not a record and was skipped: "
                            + trimmedLine);
                    continue;
                }
                String type = fields[0].toUpperCase();
                List<String[]> bucket = records.get(type);
                if (bucket == null) {
                    bucket = new ArrayList<>();
                    records.put(type, bucket);
                }
                bucket.add(fields);
            }
        } catch (IOException exception) {
            System.out.println("[LOAD] Could not read '" + fileName + "': " + exception.getMessage()
                    + " - starting with an empty park.");
            return park;
        }

        for (String type : records.keySet()) {
            if (!isKnownType(type)) {
                System.out.println("[LOAD] Unknown record type '" + type + "' - "
                        + records.get(type).size() + " line(s) ignored.");
            }
        }

        int skipped = 0;

        // pass 2: rebuild staff first, because attractions refer to operators by id
        for (String[] row : rowsOfType(records, "STAFF")) {
            try {
                requireFields(row, 6, "STAFF");
                park.registerStaff(new Staff(row[1], row[2], parseInt(row[3], "age"),
                        row[4], row[5]));
            } catch (ParkDataException | IllegalArgumentException exception) {
                skipped++;
                reportBadRecord("STAFF", exception, row);
            }
        }

        // facilities next: they are independent of everything else
        for (String[] row : rowsOfType(records, "TOILET")) {
            try {
                requireFields(row, 6, "TOILET");
                Toilet toilet = new Toilet(row[1], row[2], row[3]);
                toilet.restoreState(row[3], row[4], parseBoolean(row[5], "closed"));
                park.registerToilet(toilet);
            } catch (ParkDataException | IllegalArgumentException exception) {
                skipped++;
                reportBadRecord("TOILET", exception, row);
            }
        }

        // attractions: rides and shows rebuild their own extra details and counters
        for (String[] row : rowsOfType(records, "RIDE")) {
            try {
                requireFields(row, 10, "RIDE");
                Ride ride = new Ride(row[1], row[2], parseInt(row[3], "max visitors per cycle"),
                        parseInt(row[6], "minimum height"));
                ride.restoreCycleCount(parseInt(row[4], "cycles run"));
                ride.restoreInspectionState(row[7], row[8], parseBoolean(row[9], "closed"));
                if (!park.registerAttraction(ride)) {
                    continue;
                }
                attachOperator(park, ride, row[5]);
            } catch (ParkDataException | IllegalArgumentException exception) {
                skipped++;
                reportBadRecord("RIDE", exception, row);
            }
        }
        for (String[] row : rowsOfType(records, "SHOW")) {
            try {
                requireFields(row, 8, "SHOW");
                Show show = new Show(row[1], row[2], parseInt(row[3], "max visitors per cycle"),
                        parseInt(row[6], "duration"), row[7]);
                show.restoreCycleCount(parseInt(row[4], "cycles run"));
                if (!park.registerAttraction(show)) {
                    continue;
                }
                attachOperator(park, show, row[5]);
            } catch (ParkDataException | IllegalArgumentException exception) {
                skipped++;
                reportBadRecord("SHOW", exception, row);
            }
        }

        // queues and histories last: they need the attractions to exist
        for (String[] row : rowsOfType(records, "QUEUE")) {
            try {
                Attraction attraction = attractionOf(park, row);
                Visitor visitor = visitorOf(row);
                attraction.addVisitorToWaitingLine(visitor);
            } catch (ParkDataException | IllegalArgumentException exception) {
                skipped++;
                reportBadRecord("QUEUE", exception, row);
            }
        }
        for (String[] row : rowsOfType(records, "HISTORY")) {
            try {
                Attraction attraction = attractionOf(park, row);
                Visitor visitor = visitorOf(row);
                attraction.recordServedVisitor(visitor);
            } catch (ParkDataException | IllegalArgumentException exception) {
                skipped++;
                reportBadRecord("HISTORY", exception, row);
            }
        }

        int waiting = 0;
        int served = 0;
        for (Attraction attraction : park.getAttractionsSortedById()) {
            waiting += attraction.getWaitingCount();
            served += attraction.getHistoryCount();
        }
        System.out.println("[LOAD] Restore finished from "
                + new File(fileName).getAbsolutePath() + ": "
                + park.getAttractionCount() + " attraction(s), " + waiting
                + " waiting visitor(s), " + served + " history entr(ies), " + skipped
                + " bad record(s) skipped.");
        return park;
    }

    /**
     * Rebuilds a visitor from a queue or history line.
     *
     * @param row the parsed line
     * @return the visitor
     * @throws ParkDataException if the visitor fields are wrong
     */
    private static Visitor visitorOf(String[] row) throws ParkDataException {
        requireFields(row, 7, row[0].toUpperCase());
        return new Visitor(row[2], row[3], parseInt(row[4], "age"), row[5],
                parseBoolean(row[6], "annual pass"));
    }

    /**
     * Finds the attraction a queue or history line belongs to.
     *
     * @param park the park being rebuilt
     * @param row  the parsed line
     * @return the attraction
     * @throws ParkDataException if the identifier is unknown
     */
    private static Attraction attractionOf(ThemePark park, String[] row) throws ParkDataException {
        requireFields(row, 7, row[0].toUpperCase());
        Attraction attraction = park.getAttraction(row[1]);
        if (attraction == null) {
            throw new ParkDataException("unknown attraction id '" + row[1] + "'");
        }
        return attraction;
    }

    /**
     * Links a restored attraction to its saved operator, warning when the staff member is missing.
     *
     * @param park       the park being rebuilt
     * @param attraction the restored attraction
     * @param operatorId the saved operator id, possibly empty
     */
    private static void attachOperator(ThemePark park, Attraction attraction, String operatorId) {
        if (operatorId == null || operatorId.isEmpty()) {
            return;
        }
        Staff operator = park.findStaff(operatorId);
        if (operator == null) {
            System.out.println("[LOAD] Operator " + operatorId + " for attraction "
                    + attraction.getId() + " was not found - the attraction has no operator.");
            return;
        }
        attraction.assignOperator(operator);
    }

    /**
     * Builds one QUEUE or HISTORY line for a visitor.
     *
     * @param type          "QUEUE" or "HISTORY"
     * @param attractionId  the attraction the line belongs to
     * @param visitor       the visitor to store
     * @return the line, without a line terminator
     */
    private static String visitorLine(String type, String attractionId, Visitor visitor) {
        return type + "," + clean(attractionId) + "," + clean(visitor.getId()) + ","
                + clean(visitor.getName()) + "," + visitor.getAge() + ","
                + clean(visitor.getTicketType()) + "," + visitor.isAnnualPassHolder();
    }

    /**
     * @param type the record type
     * @return the records of that type, or an empty list when there are none
     */
    private static List<String[]> rowsOfType(Map<String, List<String[]>> records, String type) {
        List<String[]> rows = records.get(type);
        return (rows == null) ? new ArrayList<>() : rows;
    }

    /**
     * @param type the record type
     * @return true when this loader understands the type
     */
    private static boolean isKnownType(String type) {
        for (String known : KNOWN_TYPES) {
            if (known.equals(type)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks that a record has the expected number of fields.
     *
     * @param row      the parsed line
     * @param expected the required field count
     * @param type     the record type, for the message
     * @throws ParkDataException if the count is wrong
     */
    private static void requireFields(String[] row, int expected, String type)
            throws ParkDataException {
        if (row.length != expected) {
            throw new ParkDataException(type + " record needs " + expected + " fields but had "
                    + row.length);
        }
    }

    /**
     * Parses a whole number field.
     *
     * @param text  the field text
     * @param field the field name, for the message
     * @return the parsed value
     * @throws ParkDataException if the field is not a whole number
     */
    private static int parseInt(String text, String field) throws ParkDataException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            throw new ParkDataException("'" + field + "' should be a whole number but was '"
                    + text + "'");
        }
    }

    /**
     * Parses a true/false field.
     *
     * @param text  the field text
     * @param field the field name, for the message
     * @return the parsed value
     * @throws ParkDataException if the field is neither true nor false
     */
    private static boolean parseBoolean(String text, String field) throws ParkDataException {
        if ("true".equalsIgnoreCase(text)) {
            return true;
        }
        if ("false".equalsIgnoreCase(text)) {
            return false;
        }
        throw new ParkDataException("'" + field + "' should be true or false but was '" + text + "'");
    }

    /**
     * Prints a clear explanation for a record that could not be used.
     *
     * @param type      the record type
     * @param exception what went wrong
     * @param row       the offending line
     */
    private static void reportBadRecord(String type, Exception exception, String[] row) {
        System.out.println("[LOAD] Skipped a bad " + type + " record (" + exception.getMessage()
                + "): " + String.join(",", row));
    }

    /**
     * Makes a value safe to store: a comma would break the record and a line break would break the
     * file, so both are replaced.
     *
     * @param text the value to store
     * @return the cleaned value, never null
     */
    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(',', ';').replace('\n', ' ').replace('\r', ' ');
    }
}
