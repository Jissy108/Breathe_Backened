package com.example.Breathe.repository;

import com.example.Breathe.entity.notes;
import org.springframework.data.jpa.repository.JpaRepository;

public interface notesRepository extends JpaRepository<notes,Long> {

}
