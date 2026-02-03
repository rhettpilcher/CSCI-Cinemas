package com.csci4050.csci_cinemas.component.util;

/**
 * Checks if values are left blank (null or empty).
 */
public class ArgAssessor {

    /**
     * Checks if a string has no value.
     * @param s the string to check
     * @return {@code true} if {@code s} is {@code null} or empty, {@code false} otherwise
     */
    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Checks if a string has a value.
     * @param s the string to check
     * @return {@code true} if {@code s} is defined and non-empty, {@code false} otherwise
     */
    public static boolean isValue(String s) {
        return !isBlank(s);
    }

    /**
     * Checks if all strings have a value.
     * @param strs the strings to check
     * @return {@code true} if all strings have a value, {@code false} otherwise
     */
    public static boolean allAreValues(String... strs) {
        boolean hasBlank = false;
        int strCount = strs.length;
        int i = 0;
        while (!hasBlank && i < strCount) {
            hasBlank = isBlank(strs[i]);
            i++;
        }
        return !hasBlank;
    }

    /**
     * Checks if all strings are blank
     * @param strs the strings to check
     * @return {@code true} if all strings are blank, {@code false} otherwise
     */
    public static boolean allAreBlank(String... strs) {
        boolean hasNonBlank = false;
        int strCount = strs.length;
        int i = 0;
        while (!hasNonBlank && i < strCount) {
            hasNonBlank = isValue(strs[i]);
            i++;
        }
        return !hasNonBlank;
    }

    /**
     * Checks if all provided strings are {@code null}.
     * @param strs the strings whose nullity to check
     * @return whether {@code strs} contains all {@code null} values
     */
    public static boolean allAreNull(String... strs) {
        boolean hasNonNull = false;
        int strCount = strs.length;
        int i = 0;
        while (!hasNonNull && i < strCount) {
            hasNonNull = strs[i] != null;
            i++;
        }
        return hasNonNull;
    }

    /**
     * Determines whether the {@code current} string should be updated with the {@code proposed}
     * string, based on whether the {@code proposed} string is a value and not the same as the
     * {@code current} string.
     * @param current the current value whose update is proposed
     * @param proposed the proposed value to update the {@code current} with
     * @return whether {@code current} should be updated to {@code proposed}
     */
    public static boolean shouldUpdate(String current, String proposed) {
        return isValue(proposed) && !current.equals(proposed);
    }

    /**
     * Determines whether an update is warranted based on pairs of the provided strings.
     *
     * @param strs an even-lengthed set of strings where {@code strs[i]} is a current value and
     *             {@code strs[i + 1]} is a proposed value to update the current value with
     * @return {@code true} if any of the current strings have been updated by the proposed value
     * @throws IllegalArgumentException if {@code strs.length} is not of even length
     */
    public static boolean shouldUpdate(String... strs) throws IllegalArgumentException {
        if (strs.length % 2 != 0) {
            throw new IllegalArgumentException("Must provide an even number of strings");
        }

        boolean hasNewValue = false;
        int strCount = strs.length;
        int i = 0;
        while (!hasNewValue && i < strCount) {
            hasNewValue = (strs[i] != null && strs[i + 1] != null) && !strs[i].equals(strs[i + 1]);
            i += 2;
        }
        return hasNewValue;
    }
}
