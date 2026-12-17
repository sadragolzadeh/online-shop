package org.example.service;

import java.math.BigDecimal;
import java.util.List;
import org.example.ShopFixture;
import org.example.model.entity.Product;
import org.example.model.enums.ProductSortOption;
import org.example.model.exception.AccessDeniedException;
import org.example.model.exception.NotFoundException;
import org.example.model.exception.ValidationException;
import org.example.model.valueobject.ProductFilter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductServiceTest {

    private final ShopFixture shop = new ShopFixture();
    private final Product cheap = shop.newProduct("Basic Phone", 100, 5);
    private final Product expensive = shop.newProduct("Smart Phone", 900, 0);

    @Test
    void searchIsCaseInsensitiveAndValidated() {
        assertEquals(List.of(expensive), shop.products.searchProducts(" SMART "));
        assertThrows(ValidationException.class, () -> shop.products.searchProducts(" "));
        assertThrows(ValidationException.class, () -> shop.products.searchProducts("x".repeat(101)));
    }

    @Test
    void filterCombinesCriteria() {
        assertEquals(List.of(cheap),
                shop.products.filterProducts(ProductFilter.builder().inStockOnly(true).brand("acme").build()));
        assertEquals(List.of(expensive),
                shop.products.filterProducts(ProductFilter.builder().minPrice(BigDecimal.valueOf(500)).build()));
        assertThrows(NotFoundException.class,
                () -> shop.products.filterProducts(ProductFilter.builder().categoryId("C-99").build()));
    }

    @Test
    void sortsByPrice() {
        List<Product> all = shop.products.getActiveProducts();
        assertEquals(List.of(cheap, expensive), shop.products.sortProducts(all, ProductSortOption.CHEAPEST));
        assertEquals(List.of(expensive, cheap), shop.products.sortProducts(all, ProductSortOption.MOST_EXPENSIVE));
    }

    @Test
    void deactivatedProductIsHiddenUntilReactivated() {
        shop.products.deactivateProduct(shop.admin, cheap.getId());
        assertEquals(List.of(expensive), shop.products.getActiveProducts());
        shop.products.activateProduct(shop.admin, cheap.getId());
        assertEquals(List.of(cheap, expensive), shop.products.getActiveProducts());
    }

    @Test
    void onlyAdminsManageProducts() {
        assertThrows(AccessDeniedException.class,
                () -> shop.products.createProduct(shop.sara, shop.request("Fake", 1, 1)));
        assertThrows(AccessDeniedException.class,
                () -> shop.products.deactivateProduct(shop.sara, cheap.getId()));
    }

    @Test
    void rejectedEditLeavesTheProductUntouched() {
        assertThrows(ValidationException.class,
                () -> shop.products.updateProduct(shop.admin, cheap.getId(), shop.request("New name", 1, -1)));
        assertEquals("Basic Phone", cheap.getName());
        assertEquals(5, cheap.getStockQuantity());
    }
}
