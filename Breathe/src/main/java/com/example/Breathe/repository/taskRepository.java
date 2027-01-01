package com.example.Breathe.repository;

import com.example.Breathe.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface taskRepository extends JpaRepository<Task,Long> {
    //Your GET all tasks endpoint (GET /api/tasks).
    //Fetches all rows from task where user_id = ?, sorted newest-first (ORDER BY created_at DESC).
    //findAll()? findAll() would leak every user's tasks to whoever is logged in.
    List<Task> findByUserIdOrderByCreatedAtDesc(Long userId);
    //Looks up a single task only if both the task id and the owner user_id match.
    //GET /api/tasks/{id}, PUT/PATCH /api/tasks/{id}, and DELETE /api/tasks/{id}
    Optional<Task> findByIdAndUserId(Long id, Long userId);
}
