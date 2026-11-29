package com.florafinder.app.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI documentation configuration with HTTP Basic security scheme.
 */
@Configuration
public class OpenApiConfig {

  private static final String SECURITY_SCHEME_NAME = "basicAuth";

  /**
   * Defines the OpenAPI specification metadata and Basic Auth scheme.
   *
   * @return configured {@link OpenAPI} bean
   */
  @Bean
  public OpenAPI floraFinderOpenApi() {
    return new OpenAPI()
        .info(new Info()
            .title("FloraFinder API")
            .version("1.0.0")
            .description("Novenyhatarozo es terepi megfigyeles-nyilvantarto REST API")
            .contact(new Contact().name("FloraFinder Team")))
        .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
        .components(new Components()
            .addSecuritySchemes(
                SECURITY_SCHEME_NAME,
                new SecurityScheme()
                    .name(SECURITY_SCHEME_NAME)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("basic")));
  }
}
