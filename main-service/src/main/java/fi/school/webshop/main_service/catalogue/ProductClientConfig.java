package fi.school.webshop.main_service.catalogue;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.client.HttpGraphQlClient;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class ProductClientConfig {

    // The Product Service's internal address, called directly — never through the gateway.
    @Bean
    HttpGraphQlClient productGraphQlClient() {
        WebClient webClient = WebClient.create("http://localhost:8081/graphql");
        return HttpGraphQlClient.builder(webClient).build();
    }
}
