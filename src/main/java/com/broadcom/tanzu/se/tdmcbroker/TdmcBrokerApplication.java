package com.broadcom.tanzu.se.tdmcbroker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.reactive.function.client.WebClientSsl;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@SpringBootApplication
public class TdmcBrokerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TdmcBrokerApplication.class, args);
	}

	@Bean 
	public WebClient tdmcWebClient(@Value("${tdmc.api.base}") String baseURL, WebClientSsl ssl) {
		return WebClient.builder()
			.baseUrl(baseURL)
			.apply(ssl.fromBundle("tdmc"))
			.build();
	}

	@Bean
	public TdmcClient tdmcClient(WebClient tdmcWebClient) {
		HttpServiceProxyFactory httpServiceProxyFactory = HttpServiceProxyFactory.builderFor(WebClientAdapter.create(tdmcWebClient)).build();
		return httpServiceProxyFactory.createClient(TdmcClient.class);
	}
}
