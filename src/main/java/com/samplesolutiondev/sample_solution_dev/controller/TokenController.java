package com.samplesolutiondev.sample_solution_dev.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.samplesolutiondev.sample_solution_dev.service.FusionAuthService;

@RestController
public class TokenController {
    
    private static final Logger logger = LoggerFactory.getLogger(TokenController.class);
    
    private FusionAuthService fusionAuthService;
    
    public TokenController(FusionAuthService fusionAuthService) {
        this.fusionAuthService = fusionAuthService;
    }

    /**
     * Endpoint to provide FusionAuth token for Google STS token exchange
     * This endpoint is used by the credential_source.url in workload-identity-config.json
     */
    @GetMapping("/token/fusionauth")
    public ResponseEntity<JsonNode> getFusionAuthToken() {
        try {
            logger.debug("Token endpoint called for FusionAuth token");
            
            JsonNode token = fusionAuthService.getAccessToken();
            
            logger.debug("Returning FusionAuth token for STS exchange");
            return ResponseEntity.ok(token);
            
        } catch (Exception e) {
            logger.error("Failed to retrieve FusionAuth token: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
