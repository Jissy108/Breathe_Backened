package com.example.Breathe.DTOS;

import com.example.Breathe.entity.TaskPriority;
import com.example.Breathe.entity.TaskStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest (
    @Size(max = 300)
    String task ,
    TaskStatus status,
    TaskPriority priority,
    LocalDate dueDate
){
}
//A Java record is used for DTOs like TaskRequest because a DTO's only job is to carry data between the client and server—it doesn't need setters, inheritance, or mutable state.
//record automatically generates the constructor, equals(), hashCode(), toString(), and accessor methods (request.title(), request.status(), etc.) in one line
//Once Jackson deserializes the incoming JSON into TaskRequest, no service or helper method can accidentally mutate a field before validation or saving. So immutable by default

//so because my task dto just transfer data thats why can u record whereas entity are the one that comes in play during save so for tha class be used
//Entity (class): Lives inside the JPA/Hibernate persistence lifecycle during save(), dirty checking, and lazy loading, so it needs a mutable class structure and no-arg constructor.