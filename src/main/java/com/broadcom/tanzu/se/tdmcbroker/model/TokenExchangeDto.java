package com.broadcom.tanzu.se.tdmcbroker.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TokenExchangeDto {
    @JsonProperty("clientId")
    private String clientId;
    
    @JsonProperty("clientSecret")
    private String clientSecret;
    
    @JsonProperty("orgId")
    private String orgId;
    
    @JsonProperty("oauthAppTypes")
    private String oauthAppTypes;

    public TokenExchangeDto() {
    }

    public TokenExchangeDto(String clientId, String clientSecret, String orgId, String oauthAppTypes) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.orgId = orgId;
        this.oauthAppTypes = oauthAppTypes;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getOrgId() {
        return orgId;
    }

    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    public String getOauthAppTypes() {
        return oauthAppTypes;
    }

    public void setOauthAppTypes(String oauthAppTypes) {
        this.oauthAppTypes = oauthAppTypes;
    }
}