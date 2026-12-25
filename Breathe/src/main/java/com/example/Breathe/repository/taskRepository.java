package com.example.Breathe.repository;

import com.example.Breathe.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface taskRepository extends JpaRepository<Task,Long> {

}
