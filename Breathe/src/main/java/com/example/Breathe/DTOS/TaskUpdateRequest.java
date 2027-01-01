package com.example.Breathe.DTOS;

import com.example.Breathe.entity.TaskPriority;
import com.example.Breathe.entity.TaskStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskUpdateRequest(
        @Size(max = 300)
        String task ,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate
) { }
