package com.example.Breathe.repository;

import com.example.Breathe.entity.notes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface notesRepository extends JpaRepository<notes,Long> {
    List<notes> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<notes> findByIdAndUserId(Long id, Long userId);

    //Same task one query here
    //findByUserIdOrderByCreatedAtDesc(5)	WHERE user_id = 5 ORDER BY created_at DESC
    //findByIdAndUserId(10, 5)	WHERE id = 10 AND user_id = 5
    //UserId means "the id field inside the user field". Spring walks user.id automatically.
    //Why findByIdAndUserId matters: if you used plain findById(10), any user who guesses the number 10
    // could read someone else's task. This method returns empty unless the row exists and belongs to that user.
    // Every single-item operation (read, update, delete) goes through it. Delete is "find first, then delete", so a non-owner never gets to the delete step.
}
