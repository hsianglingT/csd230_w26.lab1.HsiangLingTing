package csd230.lab1.controllers;

import csd230.lab1.entities.AudioBookEntity;
import csd230.lab1.repositories.AudioBookEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "AudioBook REST API", description = "JSON API for managing AudioBooks")
@RestController
@RequestMapping("/api/rest/audiobooks")
@CrossOrigin(origins = "*")
public class AudioBookRestController {
    private final AudioBookEntityRepository audioBookRepository;

    public AudioBookRestController(AudioBookEntityRepository audioBookRepository) {
        this.audioBookRepository = audioBookRepository;
    }

    @Operation(summary = "Get all audiobooks as JSON")
    @GetMapping
    public List<AudioBookEntity> all() {
        return audioBookRepository.findAll();
    }

    @Operation(summary = "Get a single audiobook by ID")
    @GetMapping("/{id}")
    public AudioBookEntity getAudioBook(@PathVariable Long id) {
        return audioBookRepository.findById(id)
                .orElseThrow(() -> new AudioBookNotFoundException(id));
    }

    @Operation(summary = "Create a new audiobook")
    @PostMapping
    public AudioBookEntity newAudioBook(@RequestBody AudioBookEntity newAudioBook) {
        return audioBookRepository.save(newAudioBook);
    }

    @Operation(summary = "Update or Replace a audiobook")
    @PutMapping("/{id}")
    public AudioBookEntity replaceAudioBook(@RequestBody AudioBookEntity newAudioBook, @PathVariable Long id) {
        return audioBookRepository.findById(id)
                .map(audioBook -> {
                    audioBook.setAuthor(newAudioBook.getAuthor());
                    audioBook.setTitle(newAudioBook.getTitle());
                    audioBook.setPrice(newAudioBook.getPrice());
                    audioBook.setNarrator(newAudioBook.getNarrator());
                    audioBook.setDownloadUrl(newAudioBook.getDownloadUrl());
                    return audioBookRepository.save(audioBook);
                })
                .orElseGet(() -> {
                    newAudioBook.setId(id);
                    return audioBookRepository.save(newAudioBook);
                });
    }

    @Operation(summary = "Delete a audiobook")
    @DeleteMapping("/{id}")
    public void deleteAudioBook(@PathVariable Long id) {
        audioBookRepository.deleteById(id);
    }
}
