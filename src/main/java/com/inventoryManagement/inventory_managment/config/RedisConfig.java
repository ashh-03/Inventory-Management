package com.inventoryManagement.inventory_managment.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Configuration
@Profile("!test")
public class RedisConfig {



    //----------------this is for manual redis operation...like doing in the bash
    //----------------or like doing in purchase stock service--> locking
    @Bean
    public RedisTemplate<String, Object> redisTemplate(
            RedisConnectionFactory connectionFactory ,
            GenericJackson2JsonRedisSerializer serializer
    ){

        RedisTemplate<String, Object> template =
                new RedisTemplate<>();

        template.setConnectionFactory(connectionFactory);

        // KEY as STRING
        template.setKeySerializer(
                new StringRedisSerializer()
        );

        // VALUE as JSON
        template.setValueSerializer(
                serializer
        );

        return template;
    }


    //----------this is to support @cacheable we provided
    @Bean
    public RedisCacheManager cacheManager(
            RedisConnectionFactory connectionFactory,
            GenericJackson2JsonRedisSerializer serializer
    ) {

        RedisSerializationContext.SerializationPair<Object> jsonSerializer =
                RedisSerializationContext.SerializationPair
                        .fromSerializer(
                                serializer
                        );

        RedisCacheConfiguration config =
                RedisCacheConfiguration.defaultCacheConfig()
                        .entryTtl(
                                Duration.ofSeconds(40)
                        )
                        .serializeValuesWith(
                                jsonSerializer
                        );

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .build();
    }

    //---------------The default serializer doesn't know how to serialize: LocalDateTime
    //which is why Redis throws:  ProductResponse["createdAt"]
    @Bean
    public GenericJackson2JsonRedisSerializer redisSerializer() {

        ObjectMapper objectMapper = new ObjectMapper();

        objectMapper.registerModule(
                new JavaTimeModule()
        );

        objectMapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
        );

        return new GenericJackson2JsonRedisSerializer(
                objectMapper
        );
    }
}