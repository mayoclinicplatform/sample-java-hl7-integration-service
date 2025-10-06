package com.samplesolutiondev.sample_solution_dev.service;

import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

@Service
public class FusionAuthService {
    
    @Value("${fusionauth.client-id}")
    private String clientId;

    @Value("${fusionauth.client-secret}")
    private String clientSecret;

    @Value("${fusionauth.token-url}")
    private String tokenUrl;

    @Value("${fusionauth.wif.entity-id}")
    private String wifEntityId;

    /**
     * Get FusionAuth access token (full response)
     */
    public JsonNode getAccessToken(){
        WebClient client = WebClient.create(tokenUrl);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("grant_type", "client_credentials");
        formData.add("scope", "target-entity:"+ wifEntityId);
        formData.add("client_id", clientId);
        formData.add("client_secret", clientSecret);

        return client.post()
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(BodyInserters.fromFormData(formData))
            .retrieve()
            .bodyToMono(JsonNode.class)
            .log()
            .block();
    }
    
    /**
     * Get just the access token string
     */
    public String getAccessTokenString() {
        JsonNode response = getAccessToken();
        return response.get("access_token").asText();
    }
}
