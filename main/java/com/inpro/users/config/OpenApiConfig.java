package com.inpro.users.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI usersOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Back Login API")
                        .version("v1")
                        .description("API de autenticação e usuários"))
                .servers(List.of(new Server()
                        .url("/api/v1")
                        .description("API v1")));
    }
}
