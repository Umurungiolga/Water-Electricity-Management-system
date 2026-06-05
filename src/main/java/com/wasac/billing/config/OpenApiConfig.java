package com.wasac.billing.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SCHEME = "bearerAuth";

    @Bean
    public OpenAPI utilityBillingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("WASAC / REG Utility Billing System API")
                        .description("Backend API for managing customers, meters, readings, tariffs, "
                                + "postpaid/prepaid bills, payments and notifications. "
                                + "Authenticate via /api/auth/login, then click 'Authorize' and paste the JWT.")
                        .version("1.0.0")
                        .contact(new Contact().name("Backend Team").email("backend@wasac.rw"))
                        .license(new License().name("Educational use")))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME))
                .components(new Components().addSecuritySchemes(SCHEME,
                        new SecurityScheme()
                                .name(SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
