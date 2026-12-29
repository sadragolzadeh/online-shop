package org.example.cli;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.example.model.entity.Order;
import org.example.model.entity.Product;
import org.example.model.entity.StockChange;
import org.example.model.entity.User;
import org.example.model.enums.OrderStatus;
import org.example.model.exception.ValidationException;
import org.example.service.AuthService;
import org.example.service.CategoryService;
import org.example.service.InventoryService;
import org.example.service.OrderService;
import org.example.service.ProductService;
import org.example.service.dto.ProductRequest;

/** Admin panel: products, inventory and all orders. */
public class AdminMenu extends Menu {

    private static final String CLEAR_MARK = "-";

    private final EntityPrinter printer;
    private final AuthService authService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final InventoryService inventoryService;
    private final OrderService orderService;

    public AdminMenu(ConsoleIO io, EntityPrinter printer, AuthService authService, ProductService productService,
                     CategoryService categoryService, InventoryService inventoryService, OrderService orderService) {
        super(io);
        this.printer = printer;
        this.authService = authService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.inventoryService = inventoryService;
        this.orderService = orderService;
    }

    @Override
    public void open() {
        loop("Admin Panel", List.of(
                new MenuItem("Create category", this::createCategory),
                new MenuItem("Create product", this::createProduct),
                new MenuItem("Edit product", this::editProduct),
                new MenuItem("Deactivate product", this::deactivateProduct),
                new MenuItem("Reactivate product", this::activateProduct),
                new MenuItem("View product stock", this::showInventory),
                new MenuItem("Change product stock", this::adjustStock),
                new MenuItem("Stock change history", this::showStockHistory),
                new MenuItem("View orders (filter by status)", this::listOrders),
                new MenuItem("Order details", this::showOrderDetails),
                new MenuItem("Move order to its next status", this::advanceOrder)));
    }

    private User admin() {
        User user = authService.requireCurrentUser();
        user.ensureAdmin();
        return user;
    }

    private void createCategory() {
        categoryService.createCategory(admin(), io.readLine("Category name"));
        io.printSuccess("Category created.");
    }

    private void createProduct() {
        User admin = admin();
        printer.printCategories(categoryService.getActiveCategories());
        Product product = productService.createProduct(admin, readNewProduct());
        io.printSuccess("Product with ID " + product.getId() + " created.");
    }

    private void editProduct() {
        User admin = admin();
        Product current = productService.getProduct(io.readLine("Product ID"));
        printer.printCategories(categoryService.getActiveCategories());
        productService.updateProduct(admin, current.getId(), readChangedProduct(current));
        io.printSuccess("Product updated.");
    }

    private void deactivateProduct() {
        User admin = admin();
        Product product = productService.deactivateProduct(admin, io.readLine("Product ID"));
        io.printSuccess("Product '" + product.getName() + "' was deactivated; previous orders are kept.");
    }

    private void activateProduct() {
        User admin = admin();
        Product product = productService.activateProduct(admin, io.readLine("Product ID"));
        io.printSuccess("Product '" + product.getName() + "' is active again.");
    }

    private void showInventory() {
        printer.printInventory(inventoryService.getInventory(admin()));
    }

    private void adjustStock() {
        User admin = admin();
        String productId = io.readLine("Product ID");
        int amount = io.readInt("Change amount (positive = increase, negative = decrease)");
        StockChange change = inventoryService.adjustStock(admin, productId, amount);
        io.printSuccess("Stock changed from " + change.getPreviousQuantity() + " to " + change.getNewQuantity() + ".");
    }

    private void showStockHistory() {
        User admin = admin();
        printer.printStockChanges(inventoryService.getHistory(admin, io.readLine("Product ID")));
    }

    private void listOrders() {
        User admin = admin();
        printer.printOrders(orderService.getAllOrders(admin, readStatusFilter()));
    }

    /** Returns {@code null} when the admin does not want to filter. */
    private OrderStatus readStatusFilter() {
        OrderStatus[] statuses = OrderStatus.values();
        io.printNumbered(Arrays.stream(statuses).map(OrderStatus::getLabel).toList());
        Integer choice = io.readOptional("Status number to filter by", Integer::parseInt);
        if (choice == null) {
            return null;
        }
        if (choice < 1 || choice > statuses.length) {
            throw new ValidationException("The selected status is invalid.");
        }
        return statuses[choice - 1];
    }

    private void advanceOrder() {
        User admin = admin();
        Order order = orderService.advanceOrder(admin, io.readLine("Order ID"));
        io.printSuccess("Order " + order.getId() + " is now in status '" + order.getStatus().getLabel() + "'.");
    }

    private void showOrderDetails() {
        User admin = admin();
        printer.printOrderDetails(orderService.getOrderForAdmin(admin, io.readLine("Order ID")));
    }

    private ProductRequest readNewProduct() {
        String name = io.readLine("Product name");
        String description = io.readLine("Description");
        BigDecimal price = io.readDecimal("Price");
        int stock = io.readInt("Stock");
        String categoryId = io.readLine("Category ID");
        String brand = io.readLine("Brand");
        String images = io.readLine("Image URLs (comma-separated, may be empty)");
        return new ProductRequest(name, description, price, stock, categoryId, brand, splitImages(images));
    }

    private ProductRequest readChangedProduct(Product current) {
        String name = askText("Product name", current.getName());
        String description = askClearableText("Description", current.getDescription());
        BigDecimal price = askValue("Price", current.getPrice().amount(), BigDecimal::new);
        int stock = askValue("Stock", current.getStockQuantity(), Integer::parseInt);
        String categoryId = askText("Category ID", current.getCategory().getId());
        String brand = askClearableText("Brand", current.getBrand());
        String images = askClearableText("Image URLs (comma-separated)", String.join(",", current.getImageUrls()));
        return new ProductRequest(name, description, price, stock, categoryId, brand, splitImages(images));
    }

    private String askText(String label, String current) {
        String input = io.readLine(label + " [" + current + "] (Enter = keep)");
        return input.isEmpty() ? current : input;
    }

    private String askClearableText(String label, String current) {
        String input = io.readLine(label + " [" + current + "] (Enter = keep, - = clear)");
        if (input.isEmpty()) {
            return current;
        }
        return input.equals(CLEAR_MARK) ? "" : input;
    }

    private <T> T askValue(String label, T current, Function<String, T> parser) {
        T input = io.readOptional(label + " [" + current + "]", parser);
        return input == null ? current : input;
    }

    private static List<String> splitImages(String raw) {
        return Arrays.stream(raw.split(",")).map(String::trim).filter(url -> !url.isEmpty()).toList();
    }
}
