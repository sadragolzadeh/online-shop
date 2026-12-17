package org.example.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.example.model.entity.Category;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.enums.ProductSortOption;
import org.example.model.enums.StockChangeReason;
import org.example.model.exception.NotFoundException;
import org.example.model.validation.Validations;
import org.example.model.valueobject.Money;
import org.example.model.valueobject.ProductFilter;
import org.example.service.dto.ProductRequest;

/** Product catalog: customer browsing (search/filter/sort) and admin management. */
public class ProductService {

    private static final int MAX_SEARCH_LENGTH = 100;

    private final Map<String, Product> products = new LinkedHashMap<>();
    private final IdGenerator idGenerator = new IdGenerator("P");
    private final CategoryService categoryService;
    private final StockLedger stockLedger;

    public ProductService(CategoryService categoryService, StockLedger stockLedger) {
        this.categoryService = categoryService;
        this.stockLedger = stockLedger;
    }

    // ----- admin use cases -----

    public Product createProduct(User admin, ProductRequest request) {
        admin.ensureAdmin();
        Category category = categoryService.getActiveCategory(request.categoryId());
        Product product = new Product(idGenerator.next(), request.name(), request.description(),
                new Money(request.price()), request.stockQuantity(), category, request.brand(),
                request.imageUrls());
        products.put(product.getId(), product);
        recordStockChange(product, 0, StockChangeReason.INITIAL_STOCK, admin);
        return product;
    }

    public Product updateProduct(User admin, String productId, ProductRequest request) {
        admin.ensureAdmin();
        Product product = getProduct(productId);
        Category category = categoryService.getActiveCategory(request.categoryId());
        int previousStock = product.getStockQuantity();
        product.update(request.name(), request.description(), new Money(request.price()),
                request.stockQuantity(), category, request.brand(), request.imageUrls());
        recordStockChange(product, previousStock, StockChangeReason.PRODUCT_EDIT, admin);
        return product;
    }

    /** Deactivates (never deletes) a product so past orders stay intact. */
    public Product deactivateProduct(User admin, String productId) {
        admin.ensureAdmin();
        Product product = getProduct(productId);
        product.deactivate();
        return product;
    }

    /** Puts a deactivated product back on sale. */
    public Product activateProduct(User admin, String productId) {
        admin.ensureAdmin();
        Product product = getProduct(productId);
        product.activate();
        return product;
    }

    public List<Product> getAllProducts(User admin) {
        admin.ensureAdmin();
        return List.copyOf(products.values());
    }

    // ----- customer use cases -----

    public Product getProduct(String productId) {
        Product product = productId == null ? null : products.get(productId.trim());
        if (product == null) {
            throw new NotFoundException("The requested product does not exist.");
        }
        return product;
    }

    public List<Product> getActiveProducts() {
        return activeProducts().toList();
    }

    public List<Product> getProductsByCategory(String categoryId) {
        Category category = categoryService.getActiveCategory(categoryId);
        return activeProducts().filter(product -> product.getCategory().equals(category)).toList();
    }

    public List<Product> searchProducts(String query) {
        String keyword = Validations.requireNotBlank(query, "Search term");
        Validations.requireMaxLength(keyword, MAX_SEARCH_LENGTH, "Search term");
        return activeProducts().filter(product -> product.matchesKeyword(keyword)).toList();
    }

    public List<Product> filterProducts(ProductFilter filter) {
        if (filter.categoryId() != null) {
            categoryService.getActiveCategory(filter.categoryId());
        }
        return activeProducts().filter(filter::matches).toList();
    }

    public List<Product> sortProducts(List<Product> source, ProductSortOption option) {
        return source.stream().sorted(option.getComparator()).toList();
    }

    private void recordStockChange(Product product, int previousStock, StockChangeReason reason, User admin) {
        if (product.getStockQuantity() != previousStock) {
            stockLedger.record(product.getId(), previousStock, product.getStockQuantity(), reason, admin.getId());
        }
    }

    private Stream<Product> activeProducts() {
        return products.values().stream().filter(Product::isActive);
    }
}
