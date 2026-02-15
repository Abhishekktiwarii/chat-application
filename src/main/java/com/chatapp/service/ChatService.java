package com.chatapp.service;

import com.chatapp.exception.ChatRoomAlreadyExistsException;
import com.chatapp.exception.ChatRoomNotFoundException;
import com.chatapp.model.ChatMessage;
import com.chatapp.model.ChatRoom;
import com.chatapp.repository.ChatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class containing business logic for chat operations
 * Implements the Strategy pattern for different chat operations
 */
@Service
@Slf4j
public class ChatService {
    
    private final ChatRepository chatRepository;
    private final MessagePublisher messagePublisher;
    
    public ChatService(ChatRepository chatRepository, MessagePublisher messagePublisher) {
        this.chatRepository = chatRepository;
        this.messagePublisher = messagePublisher;
    }
    
    /**
     * Create a new chat room
     * 
     * @param roomName Name of the chat room
     * @return Created chat room object
     * @throws ChatRoomAlreadyExistsException if room already exists
     */
    public ChatRoom createChatRoom(String roomName) {
        log.info("Creating chat room: {}", roomName);
        
        // Check if room already exists
        if (chatRepository.chatRoomExists(roomName)) {
            log.warn("Chat room already exists: {}", roomName);
            throw new ChatRoomAlreadyExistsException(roomName);
        }
        
        // Create new chat room
        ChatRoom chatRoom = new ChatRoom(roomName);
        chatRepository.createChatRoom(chatRoom);
        
        log.info("Chat room created successfully: {}", roomName);
        return chatRoom;
    }
    
    /**
     * Add participant to a chat room
     * 
     * @param roomId ID of the chat room
     * @param participant Name of the participant
     * @throws ChatRoomNotFoundException if room doesn't exist
     */
    public void joinChatRoom(String roomId, String participant) {
        log.info("Participant {} joining room {}", participant, roomId);
        
        // Validate room exists
        if (!chatRepository.chatRoomExists(roomId)) {
            log.warn("Chat room not found: {}", roomId);
            throw new ChatRoomNotFoundException(roomId);
        }
        
        // Add participant to room
        chatRepository.addParticipant(roomId, participant);
        
        log.info("Participant {} joined room {} successfully", participant, roomId);
    }
    
    /**
     * Send a message to a chat room
     * 
     * @param roomId ID of the chat room
     * @param participant Name of the participant sending the message
     * @param messageContent Content of the message
     * @throws ChatRoomNotFoundException if room doesn't exist
     */
    public void sendMessage(String roomId, String participant, String messageContent) {
        log.info("Sending message from {} to room {}", participant, roomId);
        
        // Validate room exists
        if (!chatRepository.chatRoomExists(roomId)) {
            log.warn("Chat room not found: {}", roomId);
            throw new ChatRoomNotFoundException(roomId);
        }
        
        // Create message
        ChatMessage message = new ChatMessage(participant, messageContent);
        
        // Save message to Redis
        chatRepository.saveMessage(roomId, message);
        
        // Publish message to Pub/Sub channel for real-time updates
        messagePublisher.publishMessage(roomId, message);
        
        log.info("Message sent successfully to room {}", roomId);
    }
    
    /**
     * Get chat history for a room
     * 
     * @param roomId ID of the chat room
     * @param limit Maximum number of messages to retrieve
     * @return List of chat messages
     * @throws ChatRoomNotFoundException if room doesn't exist
     */
    public List<ChatMessage> getChatHistory(String roomId, int limit) {
        log.info("Retrieving chat history for room {} with limit {}", roomId, limit);
        
        // Validate room exists
        if (!chatRepository.chatRoomExists(roomId)) {
            log.warn("Chat room not found: {}", roomId);
            throw new ChatRoomNotFoundException(roomId);
        }
        
        // Get messages from repository
        List<ChatMessage> messages = chatRepository.getMessages(roomId, limit);
        
        log.info("Retrieved {} messages for room {}", messages.size(), roomId);
        return messages;
    }
    
    /**
     * Delete a chat room
     * 
     * @param roomId ID of the chat room to delete
     * @throws ChatRoomNotFoundException if room doesn't exist
     */
    public void deleteChatRoom(String roomId) {
        log.info("Deleting chat room: {}", roomId);
        
        // Validate room exists
        if (!chatRepository.chatRoomExists(roomId)) {
            log.warn("Chat room not found: {}", roomId);
            throw new ChatRoomNotFoundException(roomId);
        }
        
        // Delete room and all associated data
        chatRepository.deleteChatRoom(roomId);
        
        log.info("Chat room deleted successfully: {}", roomId);
    }
}
