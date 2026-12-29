package org.example.service;

import org.example.ShopFixture;
import org.example.model.entity.Product;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartServiceTest {

    private final ShopFixture shop = new ShopFixture();
    private final String userId = shop.sara.getId();
    private final Product phone = shop.newProduct("Phone", 100, 5);

    @Test
    void addingTheSameProductIncreasesItsQuantity() {
        shop.carts.addProduct(userId, phone.getId(), 2);
        shop.carts.addProduct(userId, phone.getId(), 1);
        assertEquals(3, shop.carts.getCart(userId).getTotalQuantity());
        assertEquals(Money.of(300), shop.carts.getCart(userId).getTotalAmount());
    }

    @Test
    void nonPositiveQuantityNeverChangesAnExistingItem() {
        shop.carts.addProduct(userId, phone.getId(), 3);
        assertThrows(ValidationException.class, () -> shop.carts.addProduct(userId, phone.getId(), -2));
        assertThrows(ValidationException.class, () -> shop.carts.addProduct(userId, phone.getId(), 0));
        assertEquals(3, shop.carts.getCart(userId).getTotalQuantity());
    }

    @Test
    void quantityIsLimitedByStockEvenOnOverflow() {
        shop.carts.addProduct(userId, phone.getId(), 3);
        assertThrows(BusinessRuleException.class, () -> shop.carts.addProduct(userId, phone.getId(), 3));
        assertThrows(BusinessRuleException.class,
                () -> shop.carts.addProduct(userId, phone.getId(), Integer.MAX_VALUE));
    }

    @Test
    void inactiveProductsCannotBeAdded() {
        shop.products.deactivateProduct(shop.admin, phone.getId());
        assertThrows(BusinessRuleException.class, () -> shop.carts.addProduct(userId, phone.getId(), 1));
    }

    @Test
    void itemsCanBeChangedRemovedAndCleared() {
        shop.carts.addProduct(userId, phone.getId(), 1);
        shop.carts.changeQuantity(userId, phone.getId(), 5);
        assertEquals(5, shop.carts.getCart(userId).getTotalQuantity());
        shop.carts.removeProduct(userId, phone.getId());
        assertThrows(NotFoundException.class, () -> shop.carts.removeProduct(userId, phone.getId()));
        shop.carts.addProduct(userId, phone.getId(), 1);
        shop.carts.clear(userId);
        assertTrue(shop.carts.getCart(userId).isEmpty());
    }
}
