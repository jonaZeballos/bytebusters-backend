package com.bytebusters.bytebusters_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bytebustersOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ByteBusters API")
                        .description("Documentacion de la API de ByteBusters")
                        .version("v1")
                        .contact(new Contact()
                                .name("ByteBusters")
                                .email("support@bytebusters.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
