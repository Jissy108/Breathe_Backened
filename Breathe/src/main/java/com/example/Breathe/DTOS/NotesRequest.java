package com.example.Breathe.DTOS;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotesRequest (
        @NotBlank @Size(max = 255) String title,
        String description
){
}
