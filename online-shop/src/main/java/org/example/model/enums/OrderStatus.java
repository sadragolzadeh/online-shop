package org.example.model.enums;

import java.util.Optional;

/** Life cycle of an order. */
public enum OrderStatus {
    AWAITING_PAYMENT("Awaiting payment", false),
    PAID("Paid", true),
    PROCESSING("Processing", true),
    SHIPPED("Shipped", true),
    DELIVERED("Delivered", true),
    CANCELLED("Cancelled", false);

    private final String label;
    private final boolean paidState;

    OrderStatus(String label, boolean paidState) {
        this.label = label;
        this.paidState = paidState;
    }

    public String getLabel() {
        return label;
    }

    /** True when the order has been paid for (regardless of later fulfilment steps). */
    public boolean isPaidState() {
        return paidState;
    }

    /** The status that follows this one after payment; empty when there is no further step. */
    public Optional<OrderStatus> nextFulfilmentStep() {
        return switch (this) {
            case PAID -> Optional.of(PROCESSING);
            case PROCESSING -> Optional.of(SHIPPED);
            case SHIPPED -> Optional.of(DELIVERED);
            case AWAITING_PAYMENT, DELIVERED, CANCELLED -> Optional.empty();
        };
    }
}
