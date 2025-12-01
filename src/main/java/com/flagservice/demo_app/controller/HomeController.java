package com.flagservice.demo_app.controller;

import com.flagservice.demo_app.client.FeatureFlagClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {

    private final FeatureFlagClient flagClient;

    public HomeController(FeatureFlagClient flagClient) {
        this.flagClient = flagClient;
    }

    /**
     * Home page - shows different content based on flags
     * GET /?userId=user-123
     */
    @GetMapping("/")
    public Map<String, Object> home(@RequestParam(defaultValue = "guest") String userId) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("message", "Welcome to Demo App!");

        // Check dark mode flag
        boolean darkMode = flagClient.isFeatureEnabled("dark_mode", userId);
        response.put("darkMode", darkMode);
        response.put("theme", darkMode ? "dark" : "light");

        // Check AI recommendations flag
        boolean aiRecommendations = flagClient.isFeatureEnabled("ai_recommendations", userId);
        response.put("aiRecommendations", aiRecommendations);

        if (aiRecommendations) {
            response.put("recommendations", new String[]{
                    "Product A (AI Recommended)",
                    "Product B (AI Recommended)",
                    "Product C (AI Recommended)"
            });
        } else {
            response.put("recommendations", new String[]{
                    "Product X (Popular)",
                    "Product Y (Popular)",
                    "Product Z (Popular)"
            });
        }

        return response;
    }
}
