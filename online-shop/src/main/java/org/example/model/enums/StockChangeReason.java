package org.example.model.enums;

/** Why the stock of a product changed. */
public enum StockChangeReason {
    INITIAL_STOCK("Initial stock of a new product"),
    PRODUCT_EDIT("Product edited by admin"),
    MANUAL_ADJUSTMENT("Manual adjustment by admin"),
    ORDER_PAID("Sale (paid order)");

    private final String label;

    StockChangeReason(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
