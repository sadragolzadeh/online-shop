package org.example.service;

import java.util.List;
import org.example.ShopFixture;
import org.example.model.entity.Product;
import org.example.model.entity.StockChange;
import org.example.model.enums.StockChangeReason;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryServiceTest {

    private final ShopFixture shop = new ShopFixture();
    private final Product phone = shop.newProduct("Phone", 100, 5);

    @Test
    void everyKindOfStockChangeIsRecorded() {
        shop.products.updateProduct(shop.admin, phone.getId(), shop.request("Phone", 100, 8));
        shop.inventory.adjustStock(shop.admin, " " + phone.getId() + " ", -2);
        shop.payments.payOrder(shop.sara.getId(), shop.placeOrder(shop.sara, phone, 1).getId(),
                ShopFixture.APPROVED_CARD);

        List<StockChangeReason> reasons = shop.inventory.getHistory(shop.admin, phone.getId()).stream()
                .map(StockChange::getReason).toList();
        assertEquals(List.of(StockChangeReason.INITIAL_STOCK, StockChangeReason.PRODUCT_EDIT,
                StockChangeReason.MANUAL_ADJUSTMENT, StockChangeReason.ORDER_PAID), reasons);
        assertEquals(5, phone.getStockQuantity());
    }

    @Test
    void editingWithoutAStockChangeAddsNoHistory() {
        shop.products.updateProduct(shop.admin, phone.getId(), shop.request("Renamed", 120, 5));
        assertEquals(1, shop.inventory.getHistory(shop.admin, phone.getId()).size());
    }

    @Test
    void stockStaysWithinItsLimits() {
        assertThrows(BusinessRuleException.class, () -> shop.inventory.adjustStock(shop.admin, phone.getId(), -6));
        BusinessRuleException tooLarge = assertThrows(BusinessRuleException.class,
                () -> shop.inventory.adjustStock(shop.admin, phone.getId(), Integer.MAX_VALUE));
        assertEquals("The new stock quantity is too large.", tooLarge.getMessage());
        assertEquals(5, phone.getStockQuantity());
    }

    @Test
    void onlyAdminsManageStock() {
        assertThrows(AccessDeniedException.class, () -> shop.inventory.getInventory(shop.sara));
        assertThrows(AccessDeniedException.class, () -> shop.inventory.adjustStock(shop.sara, phone.getId(), 1));
    }
}
