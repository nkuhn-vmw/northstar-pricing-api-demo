package com.northstar.pricing;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PricingControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void discountedAndPlainSkus() throws Exception {
        mvc.perform(get("/api/prices").param("skus", "NS-PRO-101,NS-BAK-210,NOPE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("northstar-pricing-api"))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.prices.length()").value(2))
                .andExpect(jsonPath("$.prices[0].sku").value("NS-PRO-101"))
                .andExpect(jsonPath("$.prices[0].basePrice").value(34.00))
                .andExpect(jsonPath("$.prices[0].price").value(30.60))
                .andExpect(jsonPath("$.prices[0].rule").value("PERCENT_OFF_10"))
                .andExpect(jsonPath("$.prices[1].price").value(21.50))
                .andExpect(jsonPath("$.prices[1].rule").doesNotExist());
    }

    @Test
    void missingSkusIs400() throws Exception {
        mvc.perform(get("/api/prices")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("skus required"));
    }

    @Test
    void versionAndHealth() throws Exception {
        mvc.perform(get("/version")).andExpect(status().isOk())
                .andExpect(jsonPath("$.springBoot").value("3.3.4"))
                .andExpect(jsonPath("$.springFramework").value("6.1.13"));
        mvc.perform(get("/actuator/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
