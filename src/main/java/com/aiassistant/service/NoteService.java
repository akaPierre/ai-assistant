package com.aiassistant.service;

import com.aiassistant.entity.Note;
import com.aiassistant.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    public Optional<Note> getNoteById(Long id) {
        return noteRepository.findById(id);
    }

    public Note createNote(String title, String content) {
        Note note = new Note(title, content);
        note.setCreatedAt(Instant.now());
        note.setUpdatedAt(Instant.now());
        return noteRepository.save(note);
    }

    public Optional<Note> updateNote(Long id, String title, String content) {
        return noteRepository.findById(id).map(existing -> {
            existing.setTitle(title);
            existing.setContent(content);
            existing.setUpdatedAt(Instant.now());
            return noteRepository.save(existing);
        });
    }

    public boolean deleteNote(Long id) {
        if (noteRepository.existsById(id)) {
            noteRepository.deleteById(id);
            return true;
        }
        return false;
    }
}