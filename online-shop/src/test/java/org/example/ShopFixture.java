package org.example;

import java.math.BigDecimal;
import java.util.List;
import org.example.model.entity.Address;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.User;
import org.example.model.enums.UserRole;
import org.example.service.AddressService;
import org.example.service.AuthService;
import org.example.service.CartService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.PasswordHasher;
import org.example.service.PaymentService;
import org.example.service.ProductService;
import org.example.service.ReviewService;
import org.example.service.StockLedger;
import org.example.service.UserService;
import org.example.service.dto.AddressRequest;
import org.example.service.dto.ProductRequest;
import org.example.service.payment.PaymentGateway;
import org.example.service.payment.SimulatedPaymentGateway;

/** A fully wired shop with one admin, two customers and one category, shared by the service tests. */
public class ShopFixture {

    public static final String APPROVED_CARD = "1234567812345678";
    public static final String DECLINED_CARD = "1234567812345670";
    public static final String PASSWORD = "Secret@123";

    public final UserService users = new UserService();
    public final AuthService auth = new AuthService(users, new PlainTextHasher());
    public final AddressService addresses = new AddressService(users);
    public final CategoryService categories = new CategoryService();
    public final StockLedger ledger = new StockLedger();
    public final ProductService products = new ProductService(categories, ledger);
    public final InventoryService inventory = new InventoryService(products, ledger);
    public final CartService carts = new CartService(products);
    public final OrderService orders = new OrderService(carts, users, products, inventory);
    public final PaymentService payments;
    public final ReviewService reviews = new ReviewService(products, orders, users);

    public final User admin = users.createUser("Shop Admin", "admin@test.com", null, PASSWORD, UserRole.ADMIN);
    public final User sara = auth.register("Sara Ahmadi", "sara@test.com", "09120000001", PASSWORD);
    public final User reza = auth.register("Reza Karimi", "reza@test.com", null, PASSWORD);
    public final String categoryId = categories.createCategory(admin, "Phones").getId();

    public ShopFixture() {
        this(new SimulatedPaymentGateway());
    }

    public ShopFixture(PaymentGateway gateway) {
        payments = new PaymentService(orders, gateway);
    }

    public Product newProduct(String name, long price, int stock) {
        return products.createProduct(admin, request(name, price, stock));
    }

    public ProductRequest request(String name, long price, int stock) {
        return new ProductRequest(name, "", BigDecimal.valueOf(price), stock, categoryId, "Acme", List.of());
    }

    public Address newAddress(User user) {
        return addresses.addAddress(user.getId(), new AddressRequest("Home", user.getFullName(), "09120000001",
                "Iran", "Tehran", "Hafez St. 424", "1591634311", false));
    }

    public Order placeOrder(User user, Product product, int quantity) {
        carts.addProduct(user.getId(), product.getId(), quantity);
        return orders.placeOrder(user.getId(), newAddress(user).getId());
    }

    /** Keeps the tests fast; the real hasher has its own test. */
    private static final class PlainTextHasher implements PasswordHasher {

        @Override
        public String hash(String rawPassword) {
            return rawPassword;
        }

        @Override
        public boolean matches(String rawPassword, String storedHash) {
            return rawPassword.equals(storedHash);
        }
    }
}
