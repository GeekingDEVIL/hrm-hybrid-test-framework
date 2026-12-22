package com.orangehrm.utils;

import java.security.SecureRandom;

/** Generates unique, human-readable test data so runs never collide on the shared demo instance. */
public final class DataGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String[] FIRST_NAMES = {"Aarav", "Priya", "Rohan", "Ananya", "Kabir", "Meera", "Vihaan", "Isha"};
    private static final String[] LAST_NAMES = {"Sharma", "Verma", "Patel", "Iyer", "Khan", "Nair", "Singh", "Gupta"};

    private DataGenerator() {
    }

    public static String firstName() {
        return FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)] + suffix(3);
    }

    public static String lastName() {
        return LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)] + suffix(3);
    }

    /** OrangeHRM limits employee ids to 10 characters. */
    public static String employeeId() {
        return "QA" + digits(7);
    }

    public static String username() {
        return "qa.user" + digits(6);
    }

    private static String suffix(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append((char) ('a' + RANDOM.nextInt(26)));
        }
        return sb.toString();
    }

    private static String digits(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
