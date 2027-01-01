package com.example.Breathe.DTOS;

import com.example.Breathe.entity.Task;
import com.example.Breathe.entity.TaskPriority;
import com.example.Breathe.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse (
        Long id,
        String task,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(),
                t.getTask(),
                t.getTaskStatus(),
                t.getTaskPriority(),
                t.getDueDate(),
                t.getCreatedAt(),
                t.getUpdatedAt());
    }
    //from(t) is like a shortcut filter: raw database Task goes in -> clean, safe TaskResponse comes out.
    //Without from(t), every time you return a task (createTask, updateTask, getTasks in TaskService),
    // you'd have to type out all 7 fields manually inside new TaskResponse(...). Writing TaskResponse.from(task) does it in one line.
    //Keeps User private (and stops crashes): Your Task entity has a User object attached to it. Because TaskResponse only copies the safe task
    // fields (id, task, status, etc.) and ignores user, your API won't accidentally send the user's password/email to the phone or crash trying
    // to load User data that Hibernate didn't fetch yet.
}
