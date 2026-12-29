package org.example.service;

import org.example.ShopFixture;
import org.example.model.entity.Order;
import org.example.model.entity.Payment;
import org.example.model.entity.Product;
import org.example.model.enums.OrderStatus;
import org.example.model.enums.PaymentStatus;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.Money;
import org.example.service.payment.GatewayResult;
import org.example.service.payment.PaymentGateway;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentServiceTest {

    @Test
    void approvedPaymentPaysTheOrderAndReducesStock() {
        ShopFixture shop = new ShopFixture();
        Product phone = shop.newProduct("Phone", 100, 5);
        Order order = shop.placeOrder(shop.sara, phone, 2);

        assertEquals(PaymentStatus.SUCCESSFUL, pay(shop, order, ShopFixture.APPROVED_CARD).getStatus());
        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(3, phone.getStockQuantity());
        assertEquals(2, phone.getSalesCount());
        assertThrows(BusinessRuleException.class, () -> pay(shop, order, ShopFixture.APPROVED_CARD));
    }

    @Test
    void declinedPaymentCanBeRetried() {
        ShopFixture shop = new ShopFixture();
        Product phone = shop.newProduct("Phone", 100, 5);
        Order order = shop.placeOrder(shop.sara, phone, 1);

        assertEquals(PaymentStatus.FAILED, pay(shop, order, ShopFixture.DECLINED_CARD).getStatus());
        assertEquals(OrderStatus.AWAITING_PAYMENT, order.getStatus());
        assertEquals(5, phone.getStockQuantity());
        assertEquals(PaymentStatus.SUCCESSFUL, pay(shop, order, ShopFixture.APPROVED_CARD).getStatus());
        assertEquals(2, shop.payments.getPaymentsOfOrder(shop.sara.getId(), order.getId()).size());
    }

    @Test
    void soldOutOrderIsRejectedBeforeCharging() {
        ShopFixture shop = new ShopFixture();
        Product phone = shop.newProduct("Phone", 100, 1);
        Order first = shop.placeOrder(shop.sara, phone, 1);
        Order second = shop.placeOrder(shop.reza, phone, 1);
        pay(shop, first, ShopFixture.APPROVED_CARD);

        assertThrows(BusinessRuleException.class, () -> shop.payments.payOrder(shop.reza.getId(), second.getId(),
                ShopFixture.APPROVED_CARD));
        assertEquals(0, shop.payments.getPaymentsOfOrder(shop.reza.getId(), second.getId()).size());
    }

    @Test
    void reusedTransactionReferenceFailsThePayment() {
        ShopFixture shop = new ShopFixture((orderId, amount, card) -> new GatewayResult(true, "TX-1", amount, "ok"));
        Product phone = shop.newProduct("Phone", 100, 5);
        pay(shop, shop.placeOrder(shop.sara, phone, 1), ShopFixture.APPROVED_CARD);

        Order second = shop.placeOrder(shop.sara, phone, 1);
        assertEquals(PaymentStatus.FAILED, pay(shop, second, ShopFixture.APPROVED_CARD).getStatus());
        assertEquals(OrderStatus.AWAITING_PAYMENT, second.getStatus());
    }

    @Test
    void untrustworthyGatewayAnswersFailThePayment() {
        assertGatewayAnswerFails((orderId, amount, card) -> new GatewayResult(true, null, amount, "ok"));
        assertGatewayAnswerFails((orderId, amount, card) -> new GatewayResult(true, "TX-1", Money.of(1), "ok"));
        assertGatewayAnswerFails((orderId, amount, card) -> new GatewayResult(true, "TX-1", null, "ok"));
    }

    @Test
    void cardNumberMustHaveSixteenDigits() {
        ShopFixture shop = new ShopFixture();
        Order order = shop.placeOrder(shop.sara, shop.newProduct("Phone", 100, 5), 1);
        assertThrows(ValidationException.class, () -> pay(shop, order, "1234"));
    }

    private static void assertGatewayAnswerFails(PaymentGateway gateway) {
        ShopFixture shop = new ShopFixture(gateway);
        Order order = shop.placeOrder(shop.sara, shop.newProduct("Phone", 100, 5), 1);
        assertEquals(PaymentStatus.FAILED, pay(shop, order, ShopFixture.APPROVED_CARD).getStatus());
        assertEquals(OrderStatus.AWAITING_PAYMENT, order.getStatus());
    }

    private static Payment pay(ShopFixture shop, Order order, String card) {
        return shop.payments.payOrder(shop.sara.getId(), order.getId(), card);
    }
}
