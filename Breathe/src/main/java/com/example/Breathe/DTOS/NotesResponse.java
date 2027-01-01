package com.example.Breathe.DTOS;

import com.example.Breathe.entity.notes;

import java.time.LocalDateTime;

public record NotesResponse (
    Long id,
    String title,
    String description,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

        public static NotesResponse from(notes n) {
            return new NotesResponse(n.getId(),
                    n.getTitle(),
                    n.getDescription(),
                    n.getCreatedAt(),
                    n.getUpdatedAt());

        }
}
//response DTO contains no user field. The owner never leaks, and the client can't send an id or user to tamper with.