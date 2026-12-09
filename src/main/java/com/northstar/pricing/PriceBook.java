package com.northstar.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

/**
 * Basket prices for the Northstar Market storefront.
 * basePrice is the storefront catalog price (apps/grocery-storefront/catalog.json in php-stock-tracker-app),
 * so the storefront's local fallback shows the same base and only a rule changes the price shown.
 */
@Component
public class PriceBook {

    public enum Rule {
        PERCENT_OFF_10(10);

        final int pct;
        Rule(int pct) { this.pct = pct; }
    }

    public record Price(String sku, BigDecimal price, BigDecimal basePrice, Rule rule) {}

    private record Entry(BigDecimal base, Rule rule) {}

    private final Map<String, Entry> book = new LinkedHashMap<>();

    public PriceBook() {
        add("NS-PRO-101", "34.00", Rule.PERCENT_OFF_10);
        add("NS-BAK-210", "21.50", null);
        add("NS-MEAL-301", "28.00", Rule.PERCENT_OFF_10);
        add("NS-PRO-115", "18.75", null);
        add("NS-PAN-410", "42.00", null);
        add("NS-DAI-520", "17.25", Rule.PERCENT_OFF_10);
        add("NS-MEA-610", "56.00", null);
        add("NS-MEAL-325", "31.00", null);
        add("NS-PRO-128", "14.50", null);
        add("NS-BAK-230", "16.00", null);
        add("NS-HOM-710", "29.00", null);
        add("NS-PAN-440", "38.00", null);
    }

    private void add(String sku, String base, Rule rule) {
        book.put(sku, new Entry(new BigDecimal(base), rule));
    }

    public Optional<Price> lookup(String sku) {
        Entry e = book.get(sku);
        if (e == null) {
            return Optional.empty();
        }
        BigDecimal price = e.base;
        if (e.rule != null) {
            price = e.base.multiply(BigDecimal.valueOf(100 - e.rule.pct))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return Optional.of(new Price(sku, price, e.base, e.rule));
    }
}
