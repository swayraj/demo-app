package com.flagservice.demo_app.controller;

import com.flagservice.demo_app.client.FeatureFlagClient;
import com.flagservice.demo_app.client.FlagEvaluationResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/features")
public class FeaturesController {

    private final FeatureFlagClient flagClient;

    public FeaturesController(FeatureFlagClient flagClient) {
        this.flagClient = flagClient;
    }

    /**
     * Get all features for a user
     * GET /features?userId=user-123
     */
    @GetMapping
    public Map<String, Object> getFeatures(@RequestParam(defaultValue = "guest") String userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);

        // Get all feature flags
        Map<String, Boolean> features = flagClient.getAllFeaturesForUser(userId);
        response.put("features", features);
        response.put("featureCount", features.size());

        // Count enabled features
        long enabledCount = features.values().stream().filter(enabled -> enabled).count();
        response.put("enabledFeatures", enabledCount);
        response.put("disabledFeatures", features.size() - enabledCount);

        return response;
    }

    /**
     * Check a specific feature with detailed info
     * GET /features/check?userId=user-123&flagName=dark_mode
     */
    @GetMapping("/check")
    public FlagEvaluationResponse checkFeature(
            @RequestParam(defaultValue = "guest") String userId,
            @RequestParam String flagName) {
        return flagClient.evaluateFeature(flagName, userId);
    }
}
