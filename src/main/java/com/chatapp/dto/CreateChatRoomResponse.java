package com.chatapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Response DTO for chat room creation
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CreateChatRoomResponse extends ApiResponse {
    
    private String roomId;
    
    public CreateChatRoomResponse(String message, String roomId, String status) {
        super(message, status);
        this.roomId = roomId;
    }
}
