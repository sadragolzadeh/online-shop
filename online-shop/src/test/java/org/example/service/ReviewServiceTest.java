package org.example.service;

import org.example.ShopFixture;
import org.example.model.entity.Product;
import org.example.model.entity.Review;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReviewServiceTest {

    private static final double TOLERANCE = 1e-9;

    private final ShopFixture shop = new ShopFixture();
    private final Product phone = shop.newProduct("Phone", 100, 5);

    @BeforeEach
    void saraBuysThePhone() {
        shop.payments.payOrder(shop.sara.getId(), shop.placeOrder(shop.sara, phone, 1).getId(),
                ShopFixture.APPROVED_CARD);
    }

    @Test
    void onlyBuyersMayReviewOrRate() {
        shop.placeOrder(shop.reza, phone, 1);
        assertThrows(AccessDeniedException.class,
                () -> shop.reviews.addReview(shop.reza.getId(), phone.getId(), "Nice"));
        assertThrows(AccessDeniedException.class,
                () -> shop.reviews.rateProduct(shop.reza.getId(), phone.getId(), 5));
    }

    @Test
    void reviewShowsOnlyTheFirstName() {
        Review review = shop.reviews.addReview(shop.sara.getId(), phone.getId(), " Great phone ");
        assertEquals("Sara", review.getAuthorDisplayName());
        assertEquals("Great phone", shop.reviews.getReviews(phone.getId()).get(0).getText());
    }

    @Test
    void reviewTextIsBounded() {
        assertThrows(ValidationException.class,
                () -> shop.reviews.addReview(shop.sara.getId(), phone.getId(), "x".repeat(501)));
        assertThrows(ValidationException.class,
                () -> shop.reviews.addReview(shop.sara.getId(), phone.getId(), " "));
    }

    @Test
    void ratingAgainReplacesThePreviousScore() {
        shop.reviews.rateProduct(shop.sara.getId(), phone.getId(), 2);
        shop.reviews.rateProduct(shop.sara.getId(), phone.getId(), 5);
        assertEquals(1, phone.getRatingCount());
        assertEquals(5.0, phone.getAverageRating(), TOLERANCE);
    }
}
