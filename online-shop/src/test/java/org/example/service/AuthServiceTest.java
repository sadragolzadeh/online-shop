package org.example.service;

import java.util.Locale;
import org.example.ShopFixture;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private static final String EMAIL = "sara@test.com";
    private static final String NEW_PASSWORD = "Another@123";

    private final ShopFixture shop = new ShopFixture();

    @Test
    void logsInWithEmailOrPhoneAndLogsOut() {
        assertEquals(shop.sara, shop.auth.login("SARA@test.com", ShopFixture.PASSWORD));
        assertEquals(shop.sara, shop.auth.login("+989120000001", ShopFixture.PASSWORD));
        shop.auth.logout();
        assertThrows(AccessDeniedException.class, shop.auth::requireCurrentUser);
    }

    @Test
    void rejectsWrongPasswordAndInactiveUser() {
        assertThrows(AccessDeniedException.class, () -> shop.auth.login(EMAIL, "wrong-password"));
        shop.sara.deactivate();
        assertThrows(AccessDeniedException.class, () -> shop.auth.login(EMAIL, ShopFixture.PASSWORD));
    }

    @Test
    void rejectsDuplicateContactAndWeakPassword() {
        assertThrows(BusinessRuleException.class,
                () -> shop.auth.register("Copy", EMAIL, null, ShopFixture.PASSWORD));
        assertThrows(ValidationException.class, () -> shop.auth.register("Weak", "weak@test.com", null, "short"));
        assertThrows(ValidationException.class,
                () -> shop.auth.register("No Contact", "", "", ShopFixture.PASSWORD));
    }

    @Test
    void resetCodeWorksExactlyOnce() {
        String code = shop.auth.requestPasswordReset(EMAIL);
        shop.auth.resetPassword(EMAIL, code, NEW_PASSWORD);
        assertEquals(shop.sara, shop.auth.login(EMAIL, NEW_PASSWORD));
        assertThrows(ValidationException.class, () -> shop.auth.resetPassword(EMAIL, code, NEW_PASSWORD));
    }

    @Test
    void wrongResetCodeInvalidatesTheToken() {
        String code = shop.auth.requestPasswordReset(EMAIL);
        assertThrows(ValidationException.class, () -> shop.auth.resetPassword(EMAIL, "wrong", NEW_PASSWORD));
        assertThrows(ValidationException.class, () -> shop.auth.resetPassword(EMAIL, code, NEW_PASSWORD));
    }

    @Test
    void resetCodeUsesLatinDigitsInEveryLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("fa-IR"));
            assertTrue(shop.auth.requestPasswordReset(EMAIL).matches("[0-9]{6}"));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    void realHasherSaltsAndVerifies() {
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        String hash = hasher.hash(ShopFixture.PASSWORD);
        assertTrue(hasher.matches(ShopFixture.PASSWORD, hash));
        assertFalse(hasher.matches(NEW_PASSWORD, hash));
        assertFalse(hash.equals(hasher.hash(ShopFixture.PASSWORD)));
    }
}
