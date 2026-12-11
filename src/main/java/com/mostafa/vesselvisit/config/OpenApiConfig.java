package com.mostafa.vesselvisit.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Builds the OpenAPI description that springdoc serves at /v3/api-docs and Swagger UI renders.
 * The title, description and version come from application.yml. The server URL is left relative
 * ("/"), so the same build documents itself correctly on localhost, in a container or behind any
 * host name.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI vesselVisitOpenAPI(@Value("${app.openapi.title}") String title,
                                      @Value("${app.openapi.description}") String description,
                                      @Value("${app.openapi.version}") String version) {
        return new OpenAPI()
                .info(new Info().title(title).description(description).version(version))
                .servers(List.of(new Server().url("/").description("This host")));
    }
}
