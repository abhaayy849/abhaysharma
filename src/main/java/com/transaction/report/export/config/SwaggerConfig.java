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

public class SwaggerConfig  {
	
	@Value("${openapi.server.url}")
    private String swaggerUrl;


	@Bean
	public OpenAPI customOpenAPI() {

	    SecurityScheme authScheme = new SecurityScheme()
	            .type(SecurityScheme.Type.APIKEY)
	            .in(SecurityScheme.In.HEADER)
	            .name("Authentication");

	    return new OpenAPI()
	            .info(new Info()
	                    .title("Spring Boot REST API")
	                    .version("1.0.0")
	                    .description("Spring Boot REST API for Merchant Panel")
	                    .contact(new Contact()
	                            .name("Nagesh")
	                            .url("www.lincpay.in")
	                            .email("www.merchantpanel.com"))
	            )
	            .servers(java.util.Collections.singletonList(new Server().url(swaggerUrl)))
	            .components(new Components()
	                    .addSecuritySchemes("Authentication", authScheme))
	            .addSecurityItem(new SecurityRequirement().addList("Authentication"));
	}
	
	
}
