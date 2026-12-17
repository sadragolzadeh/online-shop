package org.example.service;

import java.util.List;
import org.example.ShopFixture;
import org.example.model.entity.Address;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.NotFoundException;
import org.example.model.valueobject.Money;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {

    private final ShopFixture shop = new ShopFixture();
    private final Product phone = shop.newProduct("Phone", 100, 5);

    @Test
    void placingAnOrderEmptiesTheCartAndKeepsASnapshot() {
        Order order = shop.placeOrder(shop.sara, phone, 2);
        shop.products.updateProduct(shop.admin, phone.getId(), shop.request("Renamed", 999, 5));

        assertTrue(shop.carts.getCart(shop.sara.getId()).isEmpty());
        assertEquals(Money.of(200), order.getTotalAmount());
        assertEquals("Phone", order.getItems().get(0).productName());
        assertEquals(5, phone.getStockQuantity());
    }

    @Test
    void emptyCartCannotBeCheckedOut() {
        assertThrows(BusinessRuleException.class, () -> shop.orders.startCheckout(shop.sara.getId()));
    }

    @Test
    void addressOfAnotherCustomerIsRejected() {
        Address foreign = shop.newAddress(shop.reza);
        shop.carts.addProduct(shop.sara.getId(), phone.getId(), 1);
        assertThrows(NotFoundException.class,
                () -> shop.orders.placeOrder(shop.sara.getId(), foreign.getId()));
    }

    @Test
    void customersSeeOnlyTheirOwnOrders() {
        Order order = shop.placeOrder(shop.sara, phone, 1);
        assertThrows(AccessDeniedException.class,
                () -> shop.orders.getOrderOfUser(shop.reza.getId(), order.getId()));
        assertThrows(AccessDeniedException.class,
                () -> shop.orders.cancelOrder(shop.reza.getId(), order.getId()));
        assertThrows(AccessDeniedException.class, () -> shop.orders.getAllOrders(shop.sara, null));
    }

    @Test
    void cancelledOrderCannotBePaid() {
        Order order = shop.placeOrder(shop.sara, phone, 1);
        shop.orders.cancelOrder(shop.sara.getId(), order.getId());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertThrows(BusinessRuleException.class, () -> shop.payments.payOrder(shop.sara.getId(), order.getId(),
                ShopFixture.APPROVED_CARD));
    }

    @Test
    void paidOrderMovesThroughFulfilmentAndCannotBeCancelled() {
        Order order = shop.placeOrder(shop.sara, phone, 1);
        assertThrows(BusinessRuleException.class, () -> shop.orders.advanceOrder(shop.admin, order.getId()));
        shop.payments.payOrder(shop.sara.getId(), order.getId(), ShopFixture.APPROVED_CARD);
        assertThrows(BusinessRuleException.class,
                () -> shop.orders.cancelOrder(shop.sara.getId(), order.getId()));
        for (OrderStatus expected : List.of(OrderStatus.PROCESSING, OrderStatus.SHIPPED, OrderStatus.DELIVERED)) {
            assertEquals(expected, shop.orders.advanceOrder(shop.admin, order.getId()).getStatus());
        }
        assertThrows(BusinessRuleException.class, () -> shop.orders.advanceOrder(shop.admin, order.getId()));
        assertEquals(List.of(order), shop.orders.getAllOrders(shop.admin, OrderStatus.DELIVERED));
    }
}
