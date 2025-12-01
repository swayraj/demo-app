package com.flagservice.demo_app.controller;


import com.flagservice.demo_app.client.FeatureFlagClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/checkout")
public class CheckoutController {

    private final FeatureFlagClient flagClient;

    public CheckoutController(FeatureFlagClient flagClient) {
        this.flagClient = flagClient;
    }

    /**
     * Process checkout - uses new or old flow based on flag
     * POST /checkout?userId=user-123&amount=99.99
     */
    @PostMapping
    public Map<String, Object> processCheckout(
            @RequestParam(defaultValue = "guest") String userId,
            @RequestParam(defaultValue = "0.00") double amount) {

        boolean useNewCheckout = flagClient.isFeatureEnabled("new_checkout", userId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("amount", amount);
        response.put("checkoutVersion", useNewCheckout ? "v2.0" : "v1.0");

        if (useNewCheckout) {
            // New checkout flow (faster, more features)
            response.put("processingTime", "1.2 seconds");
            response.put("features", new String[]{
                    "One-click payment",
                    "Saved payment methods",
                    "Real-time shipping estimates",
                    "Express checkout"
            });
            response.put("convenienceFee", 0.00);  // No fee in new version!
        } else {
            // Old checkout flow (slower, legacy)
            response.put("processingTime", "3.5 seconds");
            response.put("features", new String[]{
                    "Standard payment form",
                    "Manual shipping calculation"
            });
            response.put("convenienceFee", 2.99);  // Old version has fee
        }

        response.put("status", "success");
        response.put("orderId", "ORDER-" + System.currentTimeMillis());

        return response;
    }
}