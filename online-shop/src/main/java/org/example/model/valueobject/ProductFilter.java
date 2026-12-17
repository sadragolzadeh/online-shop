package org.example.model.valueobject;

import java.math.BigDecimal;
import org.example.model.entity.Product;
import org.example.model.exception.ValidationException;

/** Immutable set of criteria for the product list; a {@code null} component means "no restriction". */
public record ProductFilter(String categoryId, Money minPrice, Money maxPrice, String brand,
                            Rating minRating, boolean inStockOnly) {

    public ProductFilter {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ValidationException("Minimum price must not be greater than maximum price.");
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean matches(Product product) {
        return matchesCategory(product)
                && matchesPrice(product)
                && matchesBrand(product)
                && matchesRating(product)
                && matchesStock(product);
    }

    private boolean matchesCategory(Product product) {
        return categoryId == null || product.getCategory().getId().equals(categoryId);
    }

    private boolean matchesPrice(Product product) {
        boolean aboveMin = minPrice == null || product.getPrice().compareTo(minPrice) >= 0;
        boolean belowMax = maxPrice == null || product.getPrice().compareTo(maxPrice) <= 0;
        return aboveMin && belowMax;
    }

    private boolean matchesBrand(Product product) {
        return brand == null || brand.equalsIgnoreCase(product.getBrand());
    }

    private boolean matchesRating(Product product) {
        return minRating == null || product.getAverageRating() >= minRating.value();
    }

    private boolean matchesStock(Product product) {
        return !inStockOnly || product.isAvailable();
    }

    /** Fluent builder that accepts raw, optional values. */
    public static final class Builder {

        private String categoryId;
        private Money minPrice;
        private Money maxPrice;
        private String brand;
        private Rating minRating;
        private boolean inStockOnly;

        private Builder() {
        }

        public Builder categoryId(String newCategoryId) {
            this.categoryId = trimToNull(newCategoryId);
            return this;
        }

        public Builder minPrice(BigDecimal newMinPrice) {
            this.minPrice = newMinPrice == null ? null : new Money(newMinPrice);
            return this;
        }

        public Builder maxPrice(BigDecimal newMaxPrice) {
            this.maxPrice = newMaxPrice == null ? null : new Money(newMaxPrice);
            return this;
        }

        public Builder brand(String newBrand) {
            this.brand = trimToNull(newBrand);
            return this;
        }

        public Builder minRating(Integer newMinRating) {
            this.minRating = newMinRating == null ? null : new Rating(newMinRating);
            return this;
        }

        public Builder inStockOnly(boolean newInStockOnly) {
            this.inStockOnly = newInStockOnly;
            return this;
        }

        public ProductFilter build() {
            return new ProductFilter(categoryId, minPrice, maxPrice, brand, minRating, inStockOnly);
        }

        private static String trimToNull(String raw) {
            return raw == null || raw.isBlank() ? null : raw.trim();
        }
    }
}
