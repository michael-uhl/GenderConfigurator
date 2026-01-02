package de.gendertransform.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Redis configuration for caching transformed texts.
 *
 * This configuration is only active when Redis connection properties are provided.
 * Caching helps reduce API calls to OpenRouter and improves response times.
 */
@Configuration
@ConditionalOnProperty(name = "spring.data.redis.host")
@Slf4j
public class RedisConfig {

    /**
     * Creates a StringRedisTemplate for caching text transformations.
     *
     * @param connectionFactory the Redis connection factory
     * @return configured StringRedisTemplate
     */
    @Bean
    public StringRedisTemplate redisTemplate(RedisConnectionFactory connectionFactory) {
        log.info("Initializing Redis cache for gender transformations");
        StringRedisTemplate template = new StringRedisTemplate();
        template.setConnectionFactory(connectionFactory);
        return template;
    }
}
