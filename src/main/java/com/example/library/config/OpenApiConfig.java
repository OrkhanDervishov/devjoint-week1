package com.example.library.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger UI: http://localhost:8080/swagger-ui.html
 * OpenAPI spec: http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI libraryOpenAPI() {
        Info info = new Info()
                .title("Library Management API")
                .version("1.0.0")
                .description("""
                        REST API for a small library: authors, books, members and loans.

                        Layering: Controller -> Service -> Repository. Entities never leave
                        the service layer; every payload is a DTO, which is what keeps the
                        bidirectional JPA associations out of the JSON and prevents the
                        infinite recursion / StackOverflowError.

                        Status codes: 201 on create (with Location), 200 on read/update,
                        204 on delete, 400 on validation errors, 404 on unknown ids,
                        409 on conflicts.""")
                .contact(new Contact().name("Library Team").email("support@example.com"))
                .license(new License().name("MIT").url("https://opensource.org/licenses/MIT"));

        return new OpenAPI()
                .info(info)
                .servers(List.of(new Server().url("http://localhost:8080").description("Local")));
    }
}
