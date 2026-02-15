package com.chatapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new chat room
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateChatRoomRequest {
    
    @NotBlank(message = "Room name is required")
    private String roomName;
}
