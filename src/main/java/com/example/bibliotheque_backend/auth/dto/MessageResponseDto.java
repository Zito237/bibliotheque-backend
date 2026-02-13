package com.example.bibliotheque_backend.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponseDto {

    private String message;

    private boolean success;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    private Object data;

    private String errorCode;

    // Constructeurs additionnels
    public MessageResponseDto(String message, boolean success) {
        this.message = message;
        this.success = success;
        this.timestamp = LocalDateTime.now();
    }

    public MessageResponseDto(String message, boolean success, Object data) {
        this.message = message;
        this.success = success;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    // Méthodes statiques pour faciliter la création
    public static MessageResponseDto success(String message) {
        return MessageResponseDto.builder()
                .message(message)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static MessageResponseDto success(String message, Object data) {
        return MessageResponseDto.builder()
                .message(message)
                .success(true)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static MessageResponseDto error(String message) {
        return MessageResponseDto.builder()
                .message(message)
                .success(false)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static MessageResponseDto error(String message, String errorCode) {
        return MessageResponseDto.builder()
                .message(message)
                .success(false)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }
}