package com.chatapp.service;

import com.chatapp.exception.ChatRoomAlreadyExistsException;
import com.chatapp.exception.ChatRoomNotFoundException;
import com.chatapp.model.ChatMessage;
import com.chatapp.model.ChatRoom;
import com.chatapp.repository.ChatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ChatService
 */
@ExtendWith(MockitoExtension.class)
class ChatServiceTest {
    
    @Mock
    private ChatRepository chatRepository;
    
    @Mock
    private MessagePublisher messagePublisher;
    
    @InjectMocks
    private ChatService chatService;
    
    private static final String TEST_ROOM = "general";
    private static final String TEST_PARTICIPANT = "test_user";
    
    @BeforeEach
    void setUp() {
        // Setup is done by Mockito annotations
    }
    
    @Test
    void testCreateChatRoom_Success() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(false);
        doNothing().when(chatRepository).createChatRoom(any(ChatRoom.class));
        
        // Act
        ChatRoom result = chatService.createChatRoom(TEST_ROOM);
        
        // Assert
        assertNotNull(result);
        assertEquals(TEST_ROOM, result.getRoomName());
        assertEquals(TEST_ROOM, result.getRoomId());
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, times(1)).createChatRoom(any(ChatRoom.class));
    }
    
    @Test
    void testCreateChatRoom_AlreadyExists() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(true);
        
        // Act & Assert
        assertThrows(ChatRoomAlreadyExistsException.class, () -> {
            chatService.createChatRoom(TEST_ROOM);
        });
        
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, never()).createChatRoom(any(ChatRoom.class));
    }
    
    @Test
    void testJoinChatRoom_Success() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(true);
        doNothing().when(chatRepository).addParticipant(TEST_ROOM, TEST_PARTICIPANT);
        
        // Act
        chatService.joinChatRoom(TEST_ROOM, TEST_PARTICIPANT);
        
        // Assert
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, times(1)).addParticipant(TEST_ROOM, TEST_PARTICIPANT);
    }
    
    @Test
    void testJoinChatRoom_RoomNotFound() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(false);
        
        // Act & Assert
        assertThrows(ChatRoomNotFoundException.class, () -> {
            chatService.joinChatRoom(TEST_ROOM, TEST_PARTICIPANT);
        });
        
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, never()).addParticipant(anyString(), anyString());
    }
    
    @Test
    void testSendMessage_Success() {
        // Arrange
        String messageContent = "Hello, World!";
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(true);
        doNothing().when(chatRepository).saveMessage(eq(TEST_ROOM), any(ChatMessage.class));
        doNothing().when(messagePublisher).publishMessage(eq(TEST_ROOM), any(ChatMessage.class));
        
        // Act
        chatService.sendMessage(TEST_ROOM, TEST_PARTICIPANT, messageContent);
        
        // Assert
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, times(1)).saveMessage(eq(TEST_ROOM), any(ChatMessage.class));
        verify(messagePublisher, times(1)).publishMessage(eq(TEST_ROOM), any(ChatMessage.class));
    }
    
    @Test
    void testSendMessage_RoomNotFound() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(false);
        
        // Act & Assert
        assertThrows(ChatRoomNotFoundException.class, () -> {
            chatService.sendMessage(TEST_ROOM, TEST_PARTICIPANT, "Hello");
        });
        
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, never()).saveMessage(anyString(), any(ChatMessage.class));
        verify(messagePublisher, never()).publishMessage(anyString(), any(ChatMessage.class));
    }
    
    @Test
    void testGetChatHistory_Success() {
        // Arrange
        int limit = 10;
        List<ChatMessage> expectedMessages = Arrays.asList(
                new ChatMessage(TEST_PARTICIPANT, "Message 1"),
                new ChatMessage(TEST_PARTICIPANT, "Message 2")
        );
        
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(true);
        when(chatRepository.getMessages(TEST_ROOM, limit)).thenReturn(expectedMessages);
        
        // Act
        List<ChatMessage> result = chatService.getChatHistory(TEST_ROOM, limit);
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Message 1", result.get(0).getMessage());
        assertEquals("Message 2", result.get(1).getMessage());
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, times(1)).getMessages(TEST_ROOM, limit);
    }
    
    @Test
    void testGetChatHistory_RoomNotFound() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(false);
        
        // Act & Assert
        assertThrows(ChatRoomNotFoundException.class, () -> {
            chatService.getChatHistory(TEST_ROOM, 10);
        });
        
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, never()).getMessages(anyString(), anyInt());
    }
    
    @Test
    void testDeleteChatRoom_Success() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(true);
        doNothing().when(chatRepository).deleteChatRoom(TEST_ROOM);
        
        // Act
        chatService.deleteChatRoom(TEST_ROOM);
        
        // Assert
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, times(1)).deleteChatRoom(TEST_ROOM);
    }
    
    @Test
    void testDeleteChatRoom_RoomNotFound() {
        // Arrange
        when(chatRepository.chatRoomExists(TEST_ROOM)).thenReturn(false);
        
        // Act & Assert
        assertThrows(ChatRoomNotFoundException.class, () -> {
            chatService.deleteChatRoom(TEST_ROOM);
        });
        
        verify(chatRepository, times(1)).chatRoomExists(TEST_ROOM);
        verify(chatRepository, never()).deleteChatRoom(anyString());
    }
}
