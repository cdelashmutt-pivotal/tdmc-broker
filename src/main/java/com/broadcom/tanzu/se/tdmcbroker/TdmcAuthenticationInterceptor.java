package com.broadcom.tanzu.se.tdmcbroker;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;

import com.broadcom.tanzu.se.tdmcbroker.model.TokenExchangeDto;

import reactor.core.publisher.Mono;

@Component
public class TdmcAuthenticationInterceptor {
    
    private static final Logger logger = LoggerFactory.getLogger(TdmcAuthenticationInterceptor.class);
    
    @Value("${tdmc.auth.client-id}")
    private String clientId;
    
    @Value("${tdmc.auth.client-secret}")
    private String clientSecret;
    
    @Value("${tdmc.auth.org-id}")
    private String orgId;
    
    private final TdmcAuthClient authClient;
    
    // Token cache to avoid frequent authentication requests
    private final AtomicReference<CachedToken> cachedTokenRef = new AtomicReference<>();
    
    public TdmcAuthenticationInterceptor(TdmcAuthClient authClient) {
        this.authClient = authClient;
    }
    
    public ExchangeFilterFunction authenticationFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(this::addAuthenticationHeader)
            .andThen(ExchangeFilterFunction.ofResponseProcessor(this::handleUnauthorizedResponse));
    }
    
    private Mono<ClientRequest> addAuthenticationHeader(ClientRequest request) {
        return getValidToken()
            .map(token -> ClientRequest.from(request)
                .header("csp-auth-token", token)
                .build());
    }
    
    private Mono<ClientResponse> handleUnauthorizedResponse(ClientResponse response) {
        if (response.statusCode().value() == 401) {
            // Clear cached token on 401 to force re-authentication
            cachedTokenRef.set(null);
            
            // For 401 responses, we'll let the client handle the retry logic
            // The next request will automatically get a fresh token via addAuthenticationHeader
        }
        return Mono.just(response);
    }
    
    private Mono<String> getValidToken() {
        CachedToken cached = cachedTokenRef.get();
        
        // Check if we have a valid cached token
        if (cached != null && !cached.isExpired()) {
            return Mono.just(cached.getToken());
        }
        
        // Obtain fresh token
        return authenticateAndCacheToken();
    }
    
    private Mono<String> authenticateAndCacheToken() {
        logger.info("Authenticating with TDMC - clientId: {}, orgId: {}", clientId, orgId);
        
        TokenExchangeDto tokenRequest = new TokenExchangeDto(
            clientId, 
            clientSecret,
            orgId,
            "client_credentials"
        );
        
        return authClient.getAccessToken(tokenRequest)
            .doOnError(error -> logger.error("Authentication failed: {}", error.getMessage()))
            .map(accessToken -> {
                // Since TDMC doesn't provide expiration info, use a default TTL
                // Most JWT tokens have 1-24 hour expiration, using 1 hour as default with buffer
                long expirationBufferSeconds = 60; // 1 minute buffer
                long defaultTtlSeconds = 3600 - expirationBufferSeconds; // 1 hour - buffer
                
                Instant expiresAt = Instant.now().plusSeconds(defaultTtlSeconds);
                
                // Cache the token
                CachedToken cachedToken = new CachedToken(accessToken, expiresAt);
                cachedTokenRef.set(cachedToken);
                
                return accessToken;
            });
    }
    
    // Inner class to hold cached token and expiration
    private static class CachedToken {
        private final String token;
        private final Instant expiresAt;
        
        public CachedToken(String token, Instant expiresAt) {
            this.token = token;
            this.expiresAt = expiresAt;
        }
        
        public String getToken() {
            return token;
        }
        
        public boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}