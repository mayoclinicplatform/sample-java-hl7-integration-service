package com.samplesolutiondev.sample_solution_dev.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import com.google.auth.Credentials;
import com.google.auth.oauth2.ExternalAccountCredentials;
import com.google.auth.oauth2.GoogleCredentials;

@Service
public class WifGoogleCredentialService {
    private static final Logger logger = LoggerFactory.getLogger(WifGoogleCredentialService.class);
    
    private final ResourceLoader resourceLoader;
    private final String workloadIdentityConfigFile;
    private final AtomicReference<GoogleCredentials> currentCredentials;

    public WifGoogleCredentialService(
        ResourceLoader resourceLoader,
        @Value("${gcp.workload-identity-config-file}") String workloadIdentityConfigFile) {

        this.resourceLoader = resourceLoader;
        this.workloadIdentityConfigFile = workloadIdentityConfigFile;
        this.currentCredentials = new AtomicReference<>();
    }

    public Credentials getCredentials() {
        GoogleCredentials credentials = currentCredentials.get();
        if (credentials == null) {
            // If no credentials are available, try to refresh synchronously
            refreshCredentials();
            credentials = currentCredentials.get();
        }
        return credentials;
    }

    private void refreshCredentials(){
        logger.info("Attempting to refresh Google Cloud credentials via Workload Identity Federation...");
        try {
            try (InputStream is = resourceLoader.getResource(workloadIdentityConfigFile).getInputStream()) {
                // Load the external account credentials (Workload Identity Federation config)
                GoogleCredentials credentials = ExternalAccountCredentials.fromStream(is)
                        .createScoped("https://www.googleapis.com/auth/cloud-platform", "https://www.googleapis.com/auth/pubsub");

                // For Workload Identity Federation, the external token (FusionAuth ID token) 
                // needs to be provided through the credential source configuration
                // The token exchange happens internally within the ExternalAccountCredentials
                
                // Force refresh to get the actual access token
                try {
                    credentials.refreshIfExpired();
                } catch (IOException e) {
                    logger.error("Error creating or refreshing credentials using Workload Identity config file: {}", e.getMessage(), e);
                    throw e;
                }
                currentCredentials.set(credentials);
                logger.info("Successfully refreshed Google Cloud credentials.");
            }
        } catch (IOException e) {
            logger.error("Error loading Workload Identity config file or creating credentials: {}", e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error during Workload Identity Federation: {}", e.getMessage(), e);
        }
    }
}
