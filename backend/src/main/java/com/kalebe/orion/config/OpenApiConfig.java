package com.kalebe.orion.config; 

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  OpenAPI orionOpenApi(){
    return new OpenAPI()
      .info(new Info()
           .title("Orion API")
           .version("v1")
           .description("API REST do Orion: Gestão de rotina pessoal por atributos."));
    
  }
}



  