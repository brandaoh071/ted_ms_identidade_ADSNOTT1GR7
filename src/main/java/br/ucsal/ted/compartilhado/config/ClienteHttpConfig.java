package br.ucsal.ted.compartilhado.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

/** @Primary comum (Eureka fala com http://eureka:8761); @LoadBalanced resolve nomes do Eureka (http://ms-auditoria). */
@Configuration
public class ClienteHttpConfig {

    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder restClientBuilderBalanceado() {
        return RestClient.builder();
    }
}
