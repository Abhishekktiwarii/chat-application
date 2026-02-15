package com.chatapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Model class representing a chat room
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom {
    
    private String roomId;
    
    private String roomName;
    
    private Instant createdAt;
    
    private Set<String> participants;
    
    public ChatRoom(String roomName) {
        this.roomId = roomName;
        this.roomName = roomName;
        this.createdAt = Instant.now();
        this.participants = new HashSet<>();
    }
}
