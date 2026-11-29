package com.selfmade.nexus.iot.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.selfmade.nexus.iot.model.SensorReading;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Typed template for the latest-reading cache. Spring Boot only auto-configures
 * ReactiveRedisTemplate&lt;Object, Object&gt; and &lt;String, String&gt;, so IotService's
 * &lt;String, SensorReading&gt; one is declared here, with JSON values via Boot's ObjectMapper
 * (which already handles java.time types such as Instant).
 */
@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, SensorReading> sensorReadingRedisTemplate(
            ReactiveRedisConnectionFactory connectionFactory, ObjectMapper objectMapper) {
        var values = new Jackson2JsonRedisSerializer<>(objectMapper, SensorReading.class);
        RedisSerializationContext<String, SensorReading> context = RedisSerializationContext
                .<String, SensorReading>newSerializationContext(new StringRedisSerializer())
                .value(values)
                .build();
        return new ReactiveRedisTemplate<>(connectionFactory, context);
    }
}
