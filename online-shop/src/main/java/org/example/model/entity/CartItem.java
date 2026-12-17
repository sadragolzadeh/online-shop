package org.example.model.entity;

import org.example.model.validation.Validations;
import org.example.model.valueobject.Money;

/** One product line of a cart; its quantity always stays between 1 and the available stock. */
public class CartItem {

    private final Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = Validations.requirePresent(product, "Product");
        this.quantity = validQuantity(quantity);
    }

    public void changeQuantity(int newQuantity) {
        this.quantity = validQuantity(newQuantity);
    }

    public void increaseBy(int amount) {
        Validations.requirePositive(amount, "Quantity");
        this.product.ensureCanBePurchased((long) quantity + amount);
        this.quantity += amount;
    }

    private int validQuantity(int candidate) {
        Validations.requirePositive(candidate, "Quantity");
        product.ensureCanBePurchased(candidate);
        return candidate;
    }

    public Money subtotal() {
        return product.getPrice().multiply(quantity);
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}
