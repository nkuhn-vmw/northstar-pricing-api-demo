package com.northstar.pricing;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringBootVersion;
import org.springframework.core.SpringVersion;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PricingController {

    private final PriceBook book;
    private final String appVersion;

    public PricingController(PriceBook book, @Value("${northstar.version:1.0.0}") String appVersion) {
        this.book = book;
        this.appVersion = appVersion;
    }

    @GetMapping("/api/prices")
    public ResponseEntity<Map<String, Object>> prices(@RequestParam(name = "skus", required = false) String skus) {
        if (skus == null || skus.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "skus required"));
        }
        List<PriceBook.Price> prices = Arrays.stream(skus.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .map(book::lookup)
                .flatMap(java.util.Optional::stream)
                .toList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("source", "northstar-pricing-api");
        body.put("version", appVersion);
        body.put("currency", "USD");
        body.put("prices", prices);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/version")
    public Map<String, String> version() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("app", "northstar-pricing-api");
        v.put("springBoot", Objects.toString(SpringBootVersion.getVersion(), "unknown"));
        v.put("springFramework", Objects.toString(SpringVersion.getVersion(), "unknown"));
        v.put("java", System.getProperty("java.version"));
        return v;
    }
}
