package com.ipnet.vibes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI ipnetvibes() {
        return new OpenAPI().info(new Info()
                .title("IPNETVIBES")
                .version("v1")
                .description("API du campus : identite, LMS, social, messagerie, notifications, moderation"));
    }
}
