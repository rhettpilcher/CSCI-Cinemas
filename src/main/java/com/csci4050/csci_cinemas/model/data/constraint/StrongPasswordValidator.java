package com.csci4050.csci_cinemas.model.data.constraint;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Handles strength password validation.
 */
public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    @Override
    public boolean isValid(String s, ConstraintValidatorContext constraintValidatorContext) {
        if (s.length() < 8) {
            return false;
        }

        // Count the number of character types in the string
        int symCount = 0;
        int numCount = 0;
        int upperCount = 0;
        int lowerCount = 0;
        for (int i = 0; i < s.length(); i++) {
            String symbols = "~`!@#$%^&*()-_=+[{]}\\|;:'\"<,>.?/";
            String nums = "0123456789";
            String lowers = "abcdefghijklmnopqrstuvwxyz";
            String uppers = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

            char currentChar = s.charAt(i);
            if (symbols.contains(currentChar + "")) {
                symCount++;
            }
            if (nums.contains(currentChar + "")) {
                numCount++;
            }
            if (lowers.contains(currentChar + "")) {
                lowerCount++;
            }
            if (uppers.contains(currentChar + "")) {
                upperCount++;
            }
        }

        boolean enoughSyms = symCount >= 2;
        boolean enoughNums = numCount >= 2;
        boolean enoughLowers = lowerCount >= 2;
        boolean enoughUppers = upperCount >= 2;
        return enoughSyms && enoughNums && enoughLowers && enoughUppers;
    }
}
