package csd230.lab1.controllers;

import csd230.lab1.entities.EbookEntity;
import csd230.lab1.repositories.EbookEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "E-Book REST API", description = "JSON API for managing E-books")
@RestController
@RequestMapping("/api/rest/ebooks")
@CrossOrigin(origins = "*")
public class EbookRestController {
    private final EbookEntityRepository ebookRepository;

    public EbookRestController(EbookEntityRepository ebookRepository) {
        this.ebookRepository = ebookRepository;
    }

    @Operation(summary = "Get all e-books as JSON")
    @GetMapping
    public List<EbookEntity> all() {
        return ebookRepository.findAll();
    }

    @Operation(summary = "Get a single e-book by ID")
    @GetMapping("/{id}")
    public EbookEntity getEBook(@PathVariable Long id) {
        return ebookRepository.findById(id)
                .orElseThrow(() -> new EbookNotFoundException(id));
    }

    @Operation(summary = "Create a new book")
    @PostMapping
    public EbookEntity newEBook(@RequestBody EbookEntity newEBook) {
        return ebookRepository.save(newEBook);
    }

    @Operation(summary = "Update or Replace a book")
    @PutMapping("/{id}")
    public EbookEntity replaceEBook(@RequestBody EbookEntity newEBook, @PathVariable Long id) {
        return ebookRepository.findById(id)
                .map(ebook -> {
                    ebook.setTitle(newEBook.getTitle());
                    ebook.setAuthor(newEBook.getAuthor());
                    ebook.setPrice(newEBook.getPrice());
                    ebook.setDownloadUrl(newEBook.getDownloadUrl());
                    ebook.setPages(newEBook.getPages());
                    return ebookRepository.save(ebook);
                })
                .orElseGet(() -> {
                    newEBook.setId(id);
                    return ebookRepository.save(newEBook);
                });
    }

    @Operation(summary = "Delete a e-book")
    @DeleteMapping("/{id}")
    public void deleteEBook(@PathVariable Long id) {
        ebookRepository.deleteById(id);
    }
}
