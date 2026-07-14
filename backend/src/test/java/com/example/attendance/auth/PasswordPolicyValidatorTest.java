package com.example.attendance.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordPolicyValidatorTest {

    @Test
    @DisplayName("null → 無効")
    void isValid_null_returnsFalse() {
        assertThat(PasswordPolicyValidator.isValid(null)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"short", "Ab1!", "12345678901"})
    @DisplayName("12文字未満 → 無効")
    void isValid_tooShort_returnsFalse(String password) {
        assertThat(PasswordPolicyValidator.isValid(password)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcdefghijkl", "123456789012", "ABCDEFGHIJKL"})
    @DisplayName("1種類のみ → 無効")
    void isValid_singleType_returnsFalse(String password) {
        assertThat(PasswordPolicyValidator.isValid(password)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcdefghij12", "ABCDEFGHIJ12", "abcdefABCDEF"})
    @DisplayName("2種類のみ → 無効")
    void isValid_twoTypes_returnsFalse(String password) {
        assertThat(PasswordPolicyValidator.isValid(password)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"Abcdefgh1234", "Password123!", "abc123!@#ABC"})
    @DisplayName("12文字以上 + 3種類以上 → 有効")
    void isValid_meetsPolicy_returnsTrue(String password) {
        assertThat(PasswordPolicyValidator.isValid(password)).isTrue();
    }
}
