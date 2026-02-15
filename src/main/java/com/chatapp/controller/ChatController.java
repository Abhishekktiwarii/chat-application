package com.chatapp.controller;

import com.chatapp.dto.*;
import com.chatapp.model.ChatMessage;
import com.chatapp.model.ChatRoom;
import com.chatapp.service.ChatService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for chat application endpoints
 * Handles all HTTP requests related to chat operations
 */
@RestController
@RequestMapping("/api/chatapp")
@Slf4j
public class ChatController {
    
    private final ChatService chatService;
    
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }
    
    /**
     * Create a new chat room
     * 
     * POST /api/chatapp/chatrooms
     */
    @PostMapping("/chatrooms")
    public ResponseEntity<CreateChatRoomResponse> createChatRoom(
            @Valid @RequestBody CreateChatRoomRequest request) {
        
        log.info("Received request to create chat room: {}", request.getRoomName());
        
        ChatRoom chatRoom = chatService.createChatRoom(request.getRoomName());
        
        CreateChatRoomResponse response = new CreateChatRoomResponse(
                "Chat room '" + chatRoom.getRoomName() + "' created successfully.",
                chatRoom.getRoomId(),
                "success"
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Join a chat room
     * 
     * POST /api/chatapp/chatrooms/{roomId}/join
     */
    @PostMapping("/chatrooms/{roomId}/join")
    public ResponseEntity<ApiResponse> joinChatRoom(
            @PathVariable String roomId,
            @Valid @RequestBody JoinChatRoomRequest request) {
        
        log.info("Received request for {} to join room {}", request.getParticipant(), roomId);
        
        chatService.joinChatRoom(roomId, request.getParticipant());
        
        ApiResponse response = ApiResponse.success(
                "User '" + request.getParticipant() + "' joined chat room '" + roomId + "'."
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Send a message to a chat room
     * 
     * POST /api/chatapp/chatrooms/{roomId}/messages
     */
    @PostMapping("/chatrooms/{roomId}/messages")
    public ResponseEntity<ApiResponse> sendMessage(
            @PathVariable String roomId,
            @Valid @RequestBody SendMessageRequest request) {
        
        log.info("Received message from {} to room {}", request.getParticipant(), roomId);
        
        chatService.sendMessage(roomId, request.getParticipant(), request.getMessage());
        
        ApiResponse response = ApiResponse.success("Message sent successfully.");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get chat history for a room
     * 
     * GET /api/chatapp/chatrooms/{roomId}/messages?limit=10
     */
    @GetMapping("/chatrooms/{roomId}/messages")
    public ResponseEntity<ChatHistoryResponse> getChatHistory(
            @PathVariable String roomId,
            @RequestParam(defaultValue = "10") int limit) {
        
        log.info("Received request to get chat history for room {} with limit {}", roomId, limit);
        
        List<ChatMessage> messages = chatService.getChatHistory(roomId, limit);
        
        ChatHistoryResponse response = new ChatHistoryResponse(messages);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Delete a chat room (Optional feature)
     * 
     * DELETE /api/chatapp/chatrooms/{roomId}
     */
    @DeleteMapping("/chatrooms/{roomId}")
    public ResponseEntity<ApiResponse> deleteChatRoom(@PathVariable String roomId) {
        
        log.info("Received request to delete chat room {}", roomId);
        
        chatService.deleteChatRoom(roomId);
        
        ApiResponse response = ApiResponse.success(
                "Chat room '" + roomId + "' deleted successfully."
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Application is running"));
    }
}
