package com.example.Breathe.controller;

import com.example.Breathe.DTOS.NotesRequest;
import com.example.Breathe.DTOS.NotesResponse;
import com.example.Breathe.service.NoteService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/breathe/notes")
@AllArgsConstructor
public class NotesController {
    private final NoteService noteservice;

    @GetMapping
    public List<NotesResponse> getAll(){
        return noteservice.getAll();
    }
    @PostMapping
    public ResponseEntity<NotesResponse> create(@Valid @RequestBody NotesRequest req){
        return ResponseEntity.status(HttpStatus.CREATED).body(noteservice.create(req));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        noteservice.delete(id);
        return ResponseEntity.noContent().build();
    }
}
