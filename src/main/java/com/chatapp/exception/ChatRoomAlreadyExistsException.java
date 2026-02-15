package com.chatapp.exception;

/**
 * Exception thrown when a chat room already exists
 */
public class ChatRoomAlreadyExistsException extends RuntimeException {
    
    public ChatRoomAlreadyExistsException(String roomName) {
        super("Chat room '" + roomName + "' already exists");
    }
}
