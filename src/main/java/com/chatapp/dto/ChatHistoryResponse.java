package com.chatapp.dto;

import com.chatapp.model.ChatMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for chat history
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatHistoryResponse {
    
    private List<ChatMessage> messages;
}
