package com.example.attendance.auth;

public final class PasswordPolicyValidator {

    private static final int MIN_LENGTH = 12;
    private static final int MIN_CHAR_TYPES = 3;

    private PasswordPolicyValidator() {
    }

    public static boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            return false;
        }
        int typeCount = 0;
        if (password.chars().anyMatch(Character::isUpperCase)) typeCount++;
        if (password.chars().anyMatch(Character::isLowerCase)) typeCount++;
        if (password.chars().anyMatch(Character::isDigit)) typeCount++;
        if (password.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) typeCount++;
        return typeCount >= MIN_CHAR_TYPES;
    }
}
