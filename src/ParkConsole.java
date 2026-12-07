import java.util.Scanner;

/**
 * A small text menu wrapped around the park, so a new visitor, a new staff member and a new backup
 * can be entered by hand instead of being hard coded in the demonstration.
 *
 * <p>The brief's scripted demonstration lives in {@code AssignmentTwo}; this console is the optional
 * interactive front end for the same backbone. Each menu item is a "screen" and the Javadoc of every
 * private method below lists exactly which backbone methods that screen calls, so the mapping from
 * menu to model is easy to follow:</p>
 *
 * <pre>
 * 1  register a visitor   -&gt; Visitor(...), ThemePark.getAttraction, Attraction.addVisitorToWaitingLine
 * 2  register staff       -&gt; Staff(...), ThemePark.registerStaff
 * 3  assign operator      -&gt; ThemePark.findAttraction, ThemePark.findStaff, Attraction.assignOperator
 * 4  run a cycle          -&gt; ThemePark.findAttraction, Attraction.runCycle
 * 5  inspect              -&gt; ThemePark.findAttraction/findToilet, Staff.performInspection
 * 6  summary              -&gt; ThemePark.displaySummary
 * 7  save                 -&gt; ParkStorage.savePark
 * 8  load                 -&gt; ParkStorage.loadPark
 * 9  look up              -&gt; ThemePark.findAttraction
 * </pre>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public class ParkConsole {

    /** Keyboard input shared with the caller. */
    private final Scanner keyboard;

    /** The park being edited; replaced when a backup is loaded. */
    private ThemePark park;

    /**
     * Creates the console.
     *
     * @param keyboard the scanner to read from
     * @param park     the park to work with
     */
    public ParkConsole(Scanner keyboard, ThemePark park) {
        if (keyboard == null || park == null) {
            throw new IllegalArgumentException("A console needs a scanner and a park.");
        }
        this.keyboard = keyboard;
        this.park = park;
    }

    /**
     * Runs the menu until the user chooses 0 or the input ends.
     */
    public void start() {
        boolean running = true;
        System.out.println();
        System.out.println("=== INTERACTIVE PARK CONSOLE (" + park.getParkName() + ") ===");
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ", 0, 9);
            try {
                switch (choice) {
                    case 1:
                        registerVisitorScreen();
                        break;
                    case 2:
                        registerStaffScreen();
                        break;
                    case 3:
                        assignOperatorScreen();
                        break;
                    case 4:
                        runCycleScreen();
                        break;
                    case 5:
                        inspectScreen();
                        break;
                    case 6:
                        park.displaySummary();
                        break;
                    case 7:
                        saveScreen();
                        break;
                    case 8:
                        loadScreen();
                        break;
                    case 9:
                        lookUpScreen();
                        break;
                    default:
                        running = false;
                        System.out.println("[CONSOLE] Closed. The park remains in memory until the "
                                + "program ends.");
                        break;
                }
            } catch (IllegalStateException exception) {
                System.out.println("[CONSOLE] Input closed - leaving the console.");
                return;
            }
        }
    }

    /**
     * Prints the menu of screens.
     */
    private void printMenu() {
        System.out.println();
        System.out.println("--- MENU -------------------------------------------------");
        System.out.println(" 1. Register a new visitor and put them in a waiting line");
        System.out.println(" 2. Register a new staff member");
        System.out.println(" 3. Assign or remove an operator");
        System.out.println(" 4. Run one cycle of an attraction");
        System.out.println(" 5. Inspect a ride or a toilet");
        System.out.println(" 6. Show the park summary");
        System.out.println(" 7. Save the park to a file");
        System.out.println(" 8. Load the park from a file");
        System.out.println(" 9. Look up an attraction by its id");
        System.out.println(" 0. Exit the console");
        System.out.println("----------------------------------------------------------");
    }

    /**
     * Screen 1: reads a new visitor from the keyboard and adds them to an attraction's line.
     *
     * <p>Calls: {@code Visitor(...)} (validated constructor), {@code ThemePark.getAttraction},
     * {@code Attraction.addVisitorToWaitingLine}.</p>
     */
    private void registerVisitorScreen() {
        System.out.println();
        System.out.println("--- NEW VISITOR ---");
        String id = readValidId("Visitor id (digits only): ");
        String name = readText("Full name: ");
        int age = readInt("Age: ", 1, 120);
        String ticketType = readTextOrDefault("Ticket type [Day Pass]: ",
                Visitor.DEFAULT_TICKET_TYPE);
        boolean annualPass = readYesNo("Annual pass holder?");

        Visitor visitor = new Visitor(id, name, age, ticketType, annualPass);
        System.out.println("[CONSOLE] Created " + visitor);

        showAttractionIds();
        String attractionId = readText("Attraction id to join: ");
        Attraction attraction = park.getAttraction(attractionId);
        if (attraction == null) {
            System.out.println("[CONSOLE] No attraction with id '" + attractionId
                    + "' - the visitor exists but was not queued.");
            return;
        }
        attraction.addVisitorToWaitingLine(visitor);
    }

    /**
     * Screen 2: reads a new staff member from the keyboard and registers them in the park.
     *
     * <p>Calls: {@code Staff(...)} (validated constructor), {@code ThemePark.registerStaff}.</p>
     */
    private void registerStaffScreen() {
        System.out.println();
        System.out.println("--- NEW STAFF MEMBER ---");
        String id = readValidId("Staff id (digits only): ");
        String name = readText("Full name: ");
        int age = readInt("Age: ", 1, 120);
        String role = readTextOrDefault("Role [Attractions Attendant]: ",
                "Attractions Attendant");
        String shift = readTextOrDefault("Shift [Morning]: ", "Morning");

        Staff staff = new Staff(id, name, age, role, shift);
        park.registerStaff(staff);
    }

    /**
     * Screen 3: assigns a staff member to an attraction, or removes the current one.
     *
     * <p>Calls: {@code ThemePark.getAttraction}, {@code ThemePark.findStaff},
     * {@code Attraction.assignOperator}, {@code Attraction.removeOperator}.</p>
     */
    private void assignOperatorScreen() {
        System.out.println();
        System.out.println("--- ASSIGN AN OPERATOR ---");
        showAttractionIds();
        String attractionId = readText("Attraction id: ");
        Attraction attraction = park.getAttraction(attractionId);
        if (attraction == null) {
            System.out.println("[CONSOLE] No attraction with id '" + attractionId + "'.");
            return;
        }
        if (attraction.getOperator() != null) {
            attraction.removeOperator();
        }
        String staffId = readTextOrDefault("Staff id to assign (blank to leave it unstaffed): ", "");
        if (staffId.isEmpty()) {
            return;
        }
        Staff staff = park.findStaff(staffId);
        if (staff == null) {
            System.out.println("[CONSOLE] No staff member with id '" + staffId + "'.");
            return;
        }
        attraction.assignOperator(staff);
    }

    /**
     * Screen 4: runs exactly one cycle of a chosen attraction.
     *
     * <p>Calls: {@code ThemePark.getAttraction}, {@code Attraction.runCycle} - whose result also
     * shows the refusal cases, because the attraction's own rule decides.</p>
     */
    private void runCycleScreen() {
        System.out.println();
        System.out.println("--- RUN ONE CYCLE ---");
        showAttractionIds();
        String attractionId = readText("Attraction id: ");
        Attraction attraction = park.getAttraction(attractionId);
        if (attraction == null) {
            System.out.println("[CONSOLE] No attraction with id '" + attractionId + "'.");
            return;
        }
        int served = attraction.runCycle();
        System.out.println("[CONSOLE] This cycle served " + (served < 0 ? 0 : served)
                + " visitor(s); " + (served < 0 ? "it was refused." : "it ran."));
    }

    /**
     * Screen 5: lets a staff member inspect a ride or a toilet.
     *
     * <p>Calls: {@code ThemePark.getAttraction}, {@code ThemePark.findToilet},
     * {@code ThemePark.findStaff}, {@code Staff.performInspection(Inspectable, boolean, String)} -
     * the same call works for both types because both honour {@code Inspectable}.</p>
     */
    private void inspectScreen() {
        System.out.println();
        System.out.println("--- INSPECTION ---");
        for (Attraction attraction : park.getAttractionsSortedById()) {
            if (attraction instanceof Ride) {
                System.out.println("   ride   " + attraction.getId() + "  " + attraction.getName());
            }
        }
        for (Toilet toilet : park.getToilets()) {
            System.out.println("   toilet " + toilet.getId() + "  " + toilet.getLocation());
        }
        String targetId = readText("Id of the ride or toilet to inspect: ");

        Inspectable target = null;
        Attraction attraction = park.getAttraction(targetId);
        if (attraction instanceof Ride) {
            target = (Inspectable) attraction;
        } else {
            target = park.findToilet(targetId);
        }
        if (target == null) {
            System.out.println("[CONSOLE] No ride or toilet with id '" + targetId + "'.");
            return;
        }

        Staff inspector = null;
        while (inspector == null) {
            String staffId = readText("Staff id of the inspector: ");
            inspector = park.findStaff(staffId);
            if (inspector == null) {
                System.out.println("[CONSOLE] No staff member with id '" + staffId
                        + "' - please try again.");
            }
        }
        boolean passed = readYesNo("Did the inspection pass?");
        String notes = readTextOrDefault("Notes [Routine safety check.]: ", "Routine safety check.");
        inspector.performInspection(target, passed, notes);
    }

    /**
     * Screen 7: saves the park to a file, defaulting to {@code park-backup.txt}.
     *
     * <p>Calls: {@code ParkStorage.savePark}.</p>
     */
    private void saveScreen() {
        System.out.println();
        String fileName = readTextOrDefault("File to save to [park-backup.txt]: ",
                "park-backup.txt");
        ParkStorage.savePark(park, fileName);
    }

    /**
     * Screen 8: loads a park from a file, replacing the park in this console.
     *
     * <p>Calls: {@code ParkStorage.loadPark}.</p>
     */
    private void loadScreen() {
        System.out.println();
        String fileName = readTextOrDefault("File to load [park-backup.txt]: ",
                "park-backup.txt");
        this.park = ParkStorage.loadPark(fileName);
        park.displaySummary();
    }

    /**
     * Screen 9: looks an attraction up by identifier and prints it.
     *
     * <p>Calls: {@code ThemePark.findAttraction}.</p>
     */
    private void lookUpScreen() {
        System.out.println();
        String attractionId = readText("Attraction id: ");
        Attraction attraction = park.findAttraction(attractionId);
        if (attraction != null) {
            System.out.println("        " + attraction);
            System.out.println("        waiting: " + attraction.getWaitingCount()
                    + " | seats served: " + attraction.getSeatsServed()
                    + " | cycles: " + attraction.getCyclesRun());
        }
    }

    /**
     * Prints the ids of the registered attractions, to help the user type a valid id.
     */
    private void showAttractionIds() {
        if (park.getAttractionCount() == 0) {
            System.out.println("        (no attractions are registered)");
            return;
        }
        System.out.print("        attractions: ");
        for (Attraction attraction : park.getAttractionsSortedById()) {
            System.out.print(attraction.getId() + " (" + attraction.getName() + ")  ");
        }
        System.out.println();
    }

    /**
     * Reads an id until it passes {@link Person#validateId(String)}.
     *
     * @param prompt the prompt to show
     * @return the valid id
     */
    private String readValidId(String prompt) {
        while (true) {
            String candidate = readText(prompt);
            try {
                return Person.validateId(candidate);
            } catch (IllegalArgumentException exception) {
                System.out.println("  " + exception.getMessage());
            }
        }
    }

    /**
     * Reads a whole number inside a range, re-asking until it is valid.
     *
     * @param prompt  the prompt to show
     * @param minimum smallest accepted value
     * @param maximum largest accepted value
     * @return the accepted value
     */
    private int readInt(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            if (!keyboard.hasNextLine()) {
                return minimum;
            }
            String raw = keyboard.nextLine().trim();
            try {
                int value = Integer.parseInt(raw);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException exception) {
                // fall through to the message below
            }
            System.out.println("  Please type a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    /**
     * Reads a non-blank line.
     *
     * @param prompt the prompt to show
     * @return the trimmed line
     * @throws IllegalStateException when the input has ended
     */
    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!keyboard.hasNextLine()) {
                throw new IllegalStateException("Console input closed.");
            }
            String value = keyboard.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("  This value cannot be blank.");
        }
    }

    /**
     * Reads a line, returning a default when the user just presses Enter.
     *
     * @param prompt       the prompt to show
     * @param defaultValue the value used for a blank line
     * @return the trimmed line or the default
     * @throws IllegalStateException when the input has ended
     */
    private String readTextOrDefault(String prompt, String defaultValue) {
        System.out.print(prompt);
        if (!keyboard.hasNextLine()) {
            throw new IllegalStateException("Console input closed.");
        }
        String value = keyboard.nextLine().trim();
        return value.isEmpty() ? defaultValue : value;
    }

    /**
     * Reads a yes/no answer.
     *
     * @param prompt the prompt to show
     * @return true for y/yes, false for n/no
     */
    private boolean readYesNo(String prompt) {
        while (true) {
            String answer = readText(prompt + " (y/n): ");
            if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n") || answer.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("  Please answer y or n.");
        }
    }
}
