package com.broadcom.tanzu.se.tdmcbroker;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import com.broadcom.tanzu.se.tdmcbroker.model.TokenExchangeDto;

import reactor.core.publisher.Mono;

@HttpExchange(url="/authservice", accept = "text/plain", contentType = "application/json")
public interface TdmcAuthClient {
    
    @PostExchange("/token")
    public Mono<String> getAccessToken(@RequestBody TokenExchangeDto tokenRequest);
    
}