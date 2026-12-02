package mk.finki.orangehrm.utils;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates unique, clearly-tagged test data.
 * The "selTest" prefix + timestamp + random suffix guarantees:
 *   1. No collision between parallel/repeated test runs.
 *   2. Every username created by the suite is trivially identifiable,
 *      so tests only ever touch/delete data they created themselves.
 */
public final class TestDataFactory {

    private static final String PREFIX = "selTest";

    private TestDataFactory() {
    }

    /** The shared prefix every generated username starts with - useful for
     *  searching/filtering multiple of this run's own users at once. */
    public static String usernamePrefix() {
        return PREFIX;
    }

    public static String uniqueUsername() {
        long timestamp = System.currentTimeMillis();
        int random = ThreadLocalRandom.current().nextInt(100, 999);
        return PREFIX + timestamp + random;
    }

    public static String defaultPassword() {
        return "Sel3nium@Test!";
    }

    /**
     * A broad, 2-character query for the Employee Name autocomplete field.
     * OrangeHRM's autocomplete widget requires at least 2 characters before
     * it fires its lookup at all - a single letter never triggers a request,
     * so the suggestion dropdown would never appear. "an" is common enough
     * across first/last names to reliably return at least one match against
     * the demo's seeded employee data.
     */
    public static String employeeSearchTerm() {
        return "an";
    }
}