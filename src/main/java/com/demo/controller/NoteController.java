package com.demo.controller;

import com.demo.model.Note;
import com.demo.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin
public class NoteController {

    @Autowired
    private NoteRepository noteRepository;

    @PostMapping
    public Note create(@RequestBody Note note) {
        note.setId(null);
        if (note.getCreatedAt() == null) {
            note.setCreatedAt(LocalDateTime.now());
        }
        return noteRepository.save(note);
    }
    @PostMapping("/{id}")
    public Note create(@PathVariable Long id, @RequestBody Note incoming) {
        Note existing = noteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
        existing.setTitle(incoming.getTitle());
        existing.setContent(incoming.getContent());
        return noteRepository.save(existing);
    }

    @GetMapping
    public List<Note> listAll() {
        return noteRepository.findAll();
    }

    @GetMapping("/{id}")
    public Note getById(@PathVariable Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
    }

    @PutMapping("/{id}")
    public Note update(@PathVariable Long id, @RequestBody Note incoming) {
        Note existing = noteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found"));
        existing.setTitle(incoming.getTitle());
        existing.setContent(incoming.getContent());
        return noteRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        if (!noteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
        }
        noteRepository.deleteById(id);
    }
}