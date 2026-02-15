package com.chatapp.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Model class representing a chat message
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    
    private String participant;
    
    private String message;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private Instant timestamp;
    
    public ChatMessage(String participant, String message) {
        this.participant = participant;
        this.message = message;
        this.timestamp = Instant.now();
    }
}
