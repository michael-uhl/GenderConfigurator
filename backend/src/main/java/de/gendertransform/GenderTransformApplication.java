package de.gendertransform;

import de.gendertransform.integration.openrouter.OpenRouterConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Main Spring Boot application class for the Gender Transform Backend.
 *
 * This application provides REST APIs for transforming German text between
 * various gendering styles (e.g., generic masculine, Binnen-I, gender star,
 * intelligent gendering, etc.).
 */
@SpringBootApplication
@EnableConfigurationProperties(OpenRouterConfig.class)
public class GenderTransformApplication {

    public static void main(String[] args) {
        SpringApplication.run(GenderTransformApplication.class, args);
    }

}
