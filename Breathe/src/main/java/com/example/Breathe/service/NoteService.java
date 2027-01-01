package com.example.Breathe.service;

import com.example.Breathe.DTOS.NotesRequest;
import com.example.Breathe.DTOS.NotesResponse;
import com.example.Breathe.config.FetchUser;
import com.example.Breathe.entity.User;
import com.example.Breathe.entity.notes;
import com.example.Breathe.exception.ResourceNotFoundException;
import com.example.Breathe.repository.notesRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class NoteService {
    private final notesRepository noteRepo;
    private final FetchUser fetchUser;

    @Transactional
    public List<NotesResponse> getAll() {
        User user = fetchUser.get();
        return noteRepo.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(NotesResponse::from).toList();
    }

    @Transactional
    public NotesResponse create(NotesRequest req) {
        User user = fetchUser.get();
        notes note = notes.builder()
                .title(req.title().trim())
                .description(req.description())
                .user(user)
                .build();
        return NotesResponse.from(noteRepo.save(note));
    }

    @Transactional
    public void delete(Long id) {
        User user = fetchUser.get();
        notes note = noteRepo.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
        noteRepo.delete(note);
    }
}

