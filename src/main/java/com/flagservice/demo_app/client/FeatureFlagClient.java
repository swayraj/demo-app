package com.flagservice.demo_app.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class FeatureFlagClient {

    @Value("${flag.service.url}")
    private String flagServiceUrl;

    private final RestTemplate restTemplate;

    public FeatureFlagClient() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Check if a feature flag is enabled for a user
     */
    public boolean isFeatureEnabled(String flagName, String userId) {
        try {
            String url = flagServiceUrl + "/api/evaluate/" + flagName + "?userId=" + userId;

            FlagEvaluationResponse response = restTemplate.getForObject(
                    url,
                    FlagEvaluationResponse.class
            );

            return response != null && response.isEnabled();

        } catch (Exception e) {
            // If flag service is down or flag doesn't exist, default to false
            System.err.println("Error checking feature flag '" + flagName + "': " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if a feature flag is enabled for a user with detailed response
     */
    public FlagEvaluationResponse evaluateFeature(String flagName, String userId) {
        try {
            String url = flagServiceUrl + "/api/evaluate/" + flagName + "?userId=" + userId;

            return restTemplate.getForObject(url, FlagEvaluationResponse.class);

        } catch (Exception e) {
            System.err.println("Error evaluating feature flag '" + flagName + "': " + e.getMessage());
            return new FlagEvaluationResponse(flagName, false, userId, "Error: " + e.getMessage());
        }
    }

    /**
     * Get all flags for a user
     */
    public Map<String, Boolean> getAllFeaturesForUser(String userId) {
        try {
            String url = flagServiceUrl + "/api/evaluate/user/" + userId;

            // Get array of responses
            FlagEvaluationResponse[] responses = restTemplate.getForObject(
                    url,
                    FlagEvaluationResponse[].class
            );

            Map<String, Boolean> features = new HashMap<>();
            if (responses != null) {
                for (FlagEvaluationResponse response : responses) {
                    features.put(response.getFlagName(), response.isEnabled());
                }
            }

            return features;

        } catch (Exception e) {
            System.err.println("Error getting all features: " + e.getMessage());
            return new HashMap<>();
        }
    }
}
