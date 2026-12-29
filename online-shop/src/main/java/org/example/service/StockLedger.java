package org.example.service;

import java.util.ArrayList;
import java.util.List;
import org.example.model.entity.StockChange;
import org.example.model.enums.StockChangeReason;

/** The single audit trail of stock changes, shared by every service that can change a stock. */
public class StockLedger {

    private final List<StockChange> changes = new ArrayList<>();
    private final IdGenerator idGenerator = new IdGenerator("S");

    public StockChange record(String productId, int previousQuantity, int newQuantity,
                              StockChangeReason reason, String changedBy) {
        StockChange change = new StockChange(idGenerator.next(), productId, previousQuantity, newQuantity,
                reason, changedBy);
        changes.add(change);
        return change;
    }

    public List<StockChange> getChangesOf(String productId) {
        return changes.stream().filter(change -> change.getProductId().equals(productId)).toList();
    }
}
