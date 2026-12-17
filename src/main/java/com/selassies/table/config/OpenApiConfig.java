package com.selassies.table.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Selassie's Table: Reservations API", version = "1.0.0",
                description = "Errors use the ApiError shape. One exception: the older table and "
                        + "reservation endpoints answer unreadable JSON, dates or ids with a plain "
                        + "400 that has no message or fields."),
        servers = @Server(url = "/"))
public class OpenApiConfig {
}
