package com.broadcom.tanzu.se.tdmcbroker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.web.reactive.function.client.WebClientSsl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class TdmcWebClientConfig {

    @Value("${tdmc.api.base}")
    private String apiBaseUrl;

    @Bean
    public WebClient.Builder webClientBuilder(WebClientSsl ssl) {
        return WebClient.builder()
            .apply(ssl.fromBundle("tdmc"));
    }
    
    @Bean
    public WebClient authWebClient(WebClient.Builder webClientBuilder) {
        return webClientBuilder
            .baseUrl(apiBaseUrl)
            .build();
    }
    
    @Bean
    public TdmcAuthClient tdmcAuthClient(WebClient authWebClient) {
        WebClientAdapter adapter = WebClientAdapter.create(authWebClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(TdmcAuthClient.class);
    }
    
    @Bean
    public WebClient authenticatedWebClient(
            WebClient.Builder webClientBuilder, 
            TdmcAuthenticationInterceptor authInterceptor) {
        return webClientBuilder
            .filter(authInterceptor.authenticationFilter())
            .build();
    }

    @Bean
    public TdmcControllerClient tdmcControllerClient(WebClient authenticatedWebClient) {
        WebClient controllerWebClient = authenticatedWebClient.mutate()
            .baseUrl(apiBaseUrl)
            .build();
            
        WebClientAdapter adapter = WebClientAdapter.create(controllerWebClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(TdmcControllerClient.class);
    }
    
    @Bean
    public TdmcTaskClient tdmcTaskClient(WebClient authenticatedWebClient) {
        WebClient taskWebClient = authenticatedWebClient.mutate()
            .baseUrl(apiBaseUrl)
            .build();
            
        WebClientAdapter adapter = WebClientAdapter.create(taskWebClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(TdmcTaskClient.class);
    }
}