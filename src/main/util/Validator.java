package main.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Input checks used by all forms.
 * Every method throws IllegalArgumentException with a user-friendly message.
 */
public class Validator {

    private Validator() { }

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }

    /** Required text with a maximum length. */
    public static String required(String text, String field, int maxLen) {
        String t = clean(text);
        if (t.isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        if (t.length() > maxLen) {
            throw new IllegalArgumentException(field + " must be at most " + maxLen + " characters.");
        }
        return t;
    }

    /** Optional text. Returns null when empty so MySQL stores NULL. */
    public static String optional(String text, String field, int maxLen) {
        String t = clean(text);
        if (t.isEmpty()) {
            return null;
        }
        if (t.length() > maxLen) {
            throw new IllegalArgumentException(field + " must be at most " + maxLen + " characters.");
        }
        return t;
    }

    /** Whole number greater than 0 (used for IDs). */
    public static int positiveInt(String text, String field) {
        String t = clean(text);
        if (t.isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        try {
            int value = Integer.parseInt(t);
            if (value <= 0) {
                throw new IllegalArgumentException(field + " must be greater than 0.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a whole number.");
        }
    }

    /** Optional date in yyyy-MM-dd format. Returns null when empty. */
    public static LocalDate optionalDate(String text, String field) {
        String t = clean(text);
        if (t.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(field + " must be a real date in yyyy-MM-dd format "
                    + "(example: 2026-10-12).");
        }
    }

    /** Contact number: exactly 10 digits. Used from Part 3 onward (ContNo is decimal(10,0)). */
    public static long contactNo(String text, String field) {
        String t = clean(text);
        if (!t.matches("[1-9][0-9]{9}")) {
            throw new IllegalArgumentException(field + " must be exactly 10 digits and cannot start with 0 "
                    + "(it is stored as a number, so a leading 0 would be lost).");
        }
        return Long.parseLong(t);
    }
}
