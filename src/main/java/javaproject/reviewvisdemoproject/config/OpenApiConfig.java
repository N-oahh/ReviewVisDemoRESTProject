package javaproject.reviewvisdemoproject.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hotelManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hotel Management API")
                        .description("REST API for managing hotel guests and rooms")
                        .version("1.0")
                        .contact(new Contact()
                                .name("Hotel Management Team")
                                .email("contact@hotelmanagement.com")));
    }
}