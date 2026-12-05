package com.kalebe.orion.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  /** Nome do esquema de segurança usado pelo botão "Authorize" do Swagger. */
  private static final String TOKEN = "token";

  @Bean
  OpenAPI orionOpenApi(){
    return new OpenAPI()
      .info(new Info()
           .title("Orion API")
           .version("v1")
           .description("API REST do Orion: Gestão de rotina pessoal por atributos."))
      // Botão "Authorize": cole o token do login, e o Swagger manda "Authorization: Bearer <token>".
      .components(new Components().addSecuritySchemes(TOKEN, new SecurityScheme()
           .type(SecurityScheme.Type.HTTP)
           .scheme("bearer")
           .bearerFormat("JWT")))
      .addSecurityItem(new SecurityRequirement().addList(TOKEN));
  }
}
