package org.example.service;

import org.example.ShopFixture;
import org.example.model.entity.Address;
import org.example.model.exception.NotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddressServiceTest {

    private final ShopFixture shop = new ShopFixture();

    @Test
    void exactlyOneAddressIsTheDefault() {
        Address first = shop.newAddress(shop.sara);
        Address second = shop.newAddress(shop.sara);
        assertTrue(first.isDefaultAddress());

        shop.addresses.setDefaultAddress(shop.sara.getId(), second.getId());
        assertFalse(first.isDefaultAddress());
        assertTrue(second.isDefaultAddress());

        shop.addresses.deleteAddress(shop.sara.getId(), second.getId());
        assertTrue(first.isDefaultAddress());
    }

    @Test
    void addressesOfOtherCustomersAreUnreachable() {
        Address address = shop.newAddress(shop.sara);
        assertThrows(NotFoundException.class,
                () -> shop.addresses.deleteAddress(shop.reza.getId(), address.getId()));
    }
}
