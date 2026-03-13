package com.transaction.report.export.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerConfig {

    @Value("${openapi.server.url}")
    private String swaggerUrl;

    @Bean
    public OpenAPI customOpenAPI() {

        SecurityScheme authScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)   // header based token
                .in(SecurityScheme.In.HEADER)
                .name("Authentication");

        return new OpenAPI()
                .info(new Info()
                        .title("Transaction Report Export Service API")
                        .version("1.0")
                        .description("APIs for Merchant Transaction Report Generation and CSV Download")
                        .contact(new Contact()
                                .name("LincPay Development Team")
                                .url("https://www.lincpay.in")
                                .email("support@lincpay.in")
                        )
                )
                .servers(java.util.Collections.singletonList(
                        new Server().url(swaggerUrl).description("Transaction Report Service Server")
                ))
                .components(new Components()
                        .addSecuritySchemes("Authentication", authScheme))
                .addSecurityItem(new SecurityRequirement().addList("Authentication"));
    }
}