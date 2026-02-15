package com.chatapp.repository;

import com.chatapp.model.ChatMessage;
import com.chatapp.model.ChatRoom;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Repository class for Redis operations
 * Handles all data persistence operations using Redis data structures
 */
@Repository
@Slf4j
public class ChatRepository {
    
    private static final String ROOM_METADATA_PREFIX = "chatroom:metadata:";
    private static final String ROOM_PARTICIPANTS_PREFIX = "chatroom:participants:";
    private static final String ROOM_MESSAGES_PREFIX = "chatroom:messages:";
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    
    public ChatRepository(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Create a new chat room
     */
    public void createChatRoom(ChatRoom chatRoom) {
        String key = ROOM_METADATA_PREFIX + chatRoom.getRoomId();
        redisTemplate.opsForHash().put(key, "roomId", chatRoom.getRoomId());
        redisTemplate.opsForHash().put(key, "roomName", chatRoom.getRoomName());
        redisTemplate.opsForHash().put(key, "createdAt", chatRoom.getCreatedAt().toString());
        log.debug("Created chat room: {}", chatRoom.getRoomId());
    }
    
    /**
     * Check if chat room exists
     */
    public boolean chatRoomExists(String roomId) {
        String key = ROOM_METADATA_PREFIX + roomId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    /**
     * Get chat room metadata
     */
    public ChatRoom getChatRoom(String roomId) {
        String key = ROOM_METADATA_PREFIX + roomId;
        if (!chatRoomExists(roomId)) {
            return null;
        }
        
        String roomName = (String) redisTemplate.opsForHash().get(key, "roomName");
        String createdAtStr = (String) redisTemplate.opsForHash().get(key, "createdAt");
        Instant createdAt = Instant.parse(createdAtStr);
        
        Set<String> participants = getParticipants(roomId);
        
        return new ChatRoom(roomId, roomName, createdAt, participants);
    }
    
    /**
     * Add participant to chat room
     */
    public void addParticipant(String roomId, String participant) {
        String key = ROOM_PARTICIPANTS_PREFIX + roomId;
        redisTemplate.opsForSet().add(key, participant);
        log.debug("Added participant {} to room {}", participant, roomId);
    }
    
    /**
     * Get all participants in a chat room
     */
    public Set<String> getParticipants(String roomId) {
        String key = ROOM_PARTICIPANTS_PREFIX + roomId;
        Set<Object> members = redisTemplate.opsForSet().members(key);
        if (members == null) {
            return Set.of();
        }
        return members.stream()
                .map(Object::toString)
                .collect(Collectors.toSet());
    }
    
    /**
     * Save message to chat room
     */
    public void saveMessage(String roomId, ChatMessage message) {
        String key = ROOM_MESSAGES_PREFIX + roomId;
        try {
            String messageJson = objectMapper.writeValueAsString(message);
            redisTemplate.opsForList().rightPush(key, messageJson);
            log.debug("Saved message to room {}", roomId);
        } catch (JsonProcessingException e) {
            log.error("Error serializing message", e);
            throw new RuntimeException("Failed to save message", e);
        }
    }
    
    /**
     * Get last N messages from chat room
     */
    public List<ChatMessage> getMessages(String roomId, int limit) {
        String key = ROOM_MESSAGES_PREFIX + roomId;
        Long size = redisTemplate.opsForList().size(key);
        
        if (size == null || size == 0) {
            return new ArrayList<>();
        }
        
        // Calculate range to get last N messages
        long start = Math.max(0, size - limit);
        long end = size - 1;
        
        List<Object> messageJsonList = redisTemplate.opsForList().range(key, start, end);
        
        if (messageJsonList == null) {
            return new ArrayList<>();
        }
        
        return messageJsonList.stream()
                .map(obj -> {
                    try {
                        return objectMapper.readValue(obj.toString(), ChatMessage.class);
                    } catch (JsonProcessingException e) {
                        log.error("Error deserializing message", e);
                        return null;
                    }
                })
                .filter(msg -> msg != null)
                .collect(Collectors.toList());
    }
    
    /**
     * Delete chat room and all associated data
     */
    public void deleteChatRoom(String roomId) {
        redisTemplate.delete(ROOM_METADATA_PREFIX + roomId);
        redisTemplate.delete(ROOM_PARTICIPANTS_PREFIX + roomId);
        redisTemplate.delete(ROOM_MESSAGES_PREFIX + roomId);
        log.debug("Deleted chat room: {}", roomId);
    }
}
