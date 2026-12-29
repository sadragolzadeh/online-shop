package org.example.model;

import java.math.BigDecimal;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Email;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.PhoneNumber;
import org.example.model.valueobject.PostalCode;
import org.example.model.valueobject.ProductFilter;
import org.example.model.valueobject.Rating;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValueObjectTest {

    @Test
    void emailIsNormalised() {
        assertEquals(new Email("ali.r+shop@mail.example.com"), new Email("  Ali.R+Shop@Mail.Example.com "));
    }

    @Test
    void malformedEmailsAreRejected() {
        for (String raw : new String[] {null, " ", "ali", "ali@shop", "a..b@shop.com", "ali@shop..com"}) {
            assertThrows(ValidationException.class, () -> new Email(raw));
        }
    }

    @Test
    void phoneNumberAcceptsInternationalForms() {
        PhoneNumber expected = new PhoneNumber("09123456789");
        assertEquals(expected, new PhoneNumber("+98 912 345 6789"));
        assertEquals(expected, new PhoneNumber("0098-912-345-6789"));
        assertThrows(ValidationException.class, () -> new PhoneNumber("02112345678"));
    }

    @Test
    void moneyIsEqualByValueAndNeverNegative() {
        assertEquals(Money.of(10), new Money(new BigDecimal("10.000")));
        assertEquals(Money.of(35), Money.of(10).multiply(3).add(Money.of(5)));
        assertThrows(ValidationException.class, () -> Money.of(-1));
    }

    @Test
    void moneyRejectsAbsurdExponents() {
        assertThrows(ValidationException.class, () -> new Money(new BigDecimal("1e999999999")));
        assertThrows(ValidationException.class, () -> new Money(new BigDecimal("1e-999999999")));
    }

    @Test
    void ratingAndPostalCodeAreBounded() {
        assertThrows(ValidationException.class, () -> new Rating(0));
        assertThrows(ValidationException.class, () -> new Rating(6));
        assertThrows(ValidationException.class, () -> new PostalCode("12a45"));
    }

    @Test
    void filterRejectsReversedPriceRange() {
        ProductFilter.Builder builder = ProductFilter.builder().minPrice(BigDecimal.TEN).maxPrice(BigDecimal.ONE);
        assertThrows(ValidationException.class, builder::build);
    }
}
