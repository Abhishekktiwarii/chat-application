package com.chatapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic API response wrapper
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse {
    
    private String message;
    private String status;
    
    public static ApiResponse success(String message) {
        return new ApiResponse(message, "success");
    }
    
    public static ApiResponse error(String message) {
        return new ApiResponse(message, "error");
    }
}
