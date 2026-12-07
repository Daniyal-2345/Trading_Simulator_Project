package com.mycompany.tradingsim;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RegistrationValidatorTest {

    @Test
    public void testEmptyFieldsRejected() {
        assertFalse(RegistrationValidator.isRegistrationDataValid("", "", "", ""));
    }

    @Test
    public void testInvalidFirstNameRejected() {
        assertFalse(RegistrationValidator.isRegistrationDataValid("Daniyal123", "Saddique", "daniyal01", "Pass@123"));
    }

    @Test
    public void testInvalidLastNameRejected() {
        assertFalse(RegistrationValidator.isRegistrationDataValid("Daniyal", "Saddique_1", "daniyal01", "Pass@123"));
    }

    @Test
    public void testShortUsernameRejected() {
        assertFalse(RegistrationValidator.isRegistrationDataValid("Daniyal", "Saddique", "ab", "Pass@123"));
    }

    @Test
    public void testWeakPasswordRejected() {
        assertFalse(RegistrationValidator.isRegistrationDataValid("Daniyal", "Saddique", "daniyal01", "weak"));
    }

    @Test
    public void testValidDataAccepted() {
        assertTrue(RegistrationValidator.isRegistrationDataValid("Daniyal", "Saddique", "daniyal01", "Pass@123"));
    }
}