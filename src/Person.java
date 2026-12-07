/**
 * Root class of every human being the park knows about: a {@link Visitor} or a {@link Staff} member.
 *
 * <p>Design decision (Part 1): the three pieces of information every person must carry - an id made
 * of digits only, a name and an age - are kept <b>private</b>. Outside code can read them through
 * getters, but it can only change them through setters that validate the value first, so an object
 * can never be put into an invalid state (for example an age of -3, an empty name or the id
 * "12A4"). The constructor re-uses the same validation methods, so both construction paths
 * (constructor and setter) enforce exactly the same rules.</p>
 *
 * <p>This class is abstract because a "person" on its own has no role in the park: only visitors
 * and staff exist. Making it abstract stops anybody creating a role-less person, and gives the two
 * concrete sub-classes one shared place for the id/name/age rules.</p>
 *
 * @author Feng Qianhuan (25258622)
 * @version 1.0 - Assessment 2
 */
public abstract class Person {

    /** Smallest age a person may have. */
    public static final int MINIMUM_AGE = 0;

    /** Largest age a person may have. */
    public static final int MAXIMUM_AGE = 120;

    /** Identifier of this person. Digits only, never changed after construction. */
    private final String id;

    /** Full name of this person. */
    private String name;

    /** Age of this person in years. */
    private int age;

    /**
     * Creates a person.
     *
     * @param id   identifier made of digits only
     * @param name full name, must not be blank
     * @param age  age in years, between {@value #MINIMUM_AGE} and {@value #MAXIMUM_AGE}
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Person(String id, String name, int age) {
        // final field: validated once here, and there is no setter, so the id can never change.
        this.id = validateId(id);
        setName(name);
        setAge(age);
    }

    /**
     * Checks that an id is present and contains digits only.
     *
     * <p>Escaping the rule is impossible because the user cannot type letters: the loop walks every
     * character and rejects anything that is not 0-9. This is deliberately simpler than a regular
     * expression, and is the approach used throughout the unit.</p>
     *
     * @param id the candidate id
     * @return the trimmed id
     * @throws IllegalArgumentException if the id is null, blank or contains a non-digit
     */
    public static String validateId(String id) {
        if (id == null) {
            throw new IllegalArgumentException("An id is required.");
        }
        String trimmed = id.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("An id is required.");
        }
        for (int index = 0; index < trimmed.length(); index++) {
            if (!Character.isDigit(trimmed.charAt(index))) {
                throw new IllegalArgumentException("The id must contain digits only but was '" + id + "'.");
            }
        }
        return trimmed;
    }

    /**
     * @return the identifier of this person (digits only)
     */
    public final String getId() {
        return id;
    }

    /**
     * @return the full name of this person
     */
    public final String getName() {
        return name;
    }

    /**
     * @return the age of this person in years
     */
    public final int getAge() {
        return age;
    }

    /**
     * Replaces the name after validating it.
     *
     * @param name the new name, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A name is required.");
        }
        this.name = name.trim();
    }

    /**
     * Replaces the age after validating it.
     *
     * @param age the new age, between {@value #MINIMUM_AGE} and {@value #MAXIMUM_AGE}
     * @throws IllegalArgumentException if the age is outside the allowed range
     */
    public void setAge(int age) {
        if (age < MINIMUM_AGE || age > MAXIMUM_AGE) {
            throw new IllegalArgumentException("Age must be between " + MINIMUM_AGE + " and "
                    + MAXIMUM_AGE + " but was " + age + ".");
        }
        this.age = age;
    }

    /**
     * Returns a readable summary of the shared person details.
     *
     * <p>Every sub-class overrides {@code toString()} and calls this version first, so
     * {@code System.out.println(person)} always shows the id, the name and the age without the
     * caller having to print each field by hand.</p>
     *
     * @return the id, name and age of this person
     */
    @Override
    public String toString() {
        return "[" + id + "] " + name + " (age " + age + ")";
    }
}
