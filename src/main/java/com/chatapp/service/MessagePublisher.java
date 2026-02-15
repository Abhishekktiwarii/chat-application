package com.chatapp.service;

import com.chatapp.model.ChatMessage;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Service for publishing messages to Redis Pub/Sub channels
 */
@Service
@Slf4j
public class MessagePublisher {
    
    private static final String CHANNEL_PREFIX = "chatroom:channel:";
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    public MessagePublisher(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Publish message to a chat room channel
     */
    public void publishMessage(String roomId, ChatMessage message) {
        try {
            String channel = CHANNEL_PREFIX + roomId;
            String messageJson = objectMapper.writeValueAsString(message);
            redisTemplate.convertAndSend(channel, messageJson);
            log.debug("Published message to channel: {}", channel);
        } catch (JsonProcessingException e) {
            log.error("Error publishing message", e);
            throw new RuntimeException("Failed to publish message", e);
        }
    }
}
