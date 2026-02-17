package csd230.lab1.controllers;

import csd230.lab1.entities.MagazineEntity;
import csd230.lab1.repositories.MagazineEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Magazine REST API", description = "JSON API for managing magazines")
@RestController
@RequestMapping("/api/rest/magazines")
@CrossOrigin(origins = "*")
public class MagazineRestController {
    private final MagazineEntityRepository magazineEntityRepository;

    public MagazineRestController(MagazineEntityRepository magazineEntityRepository) {
        this.magazineEntityRepository = magazineEntityRepository;
    }


    @Operation(summary = "Get all magazines as JSON")
    @GetMapping
    public List<MagazineEntity> all() {
        return magazineEntityRepository.findAll();
    }

    @Operation(summary = "Get a single magazine by ID")
    @GetMapping("/{id}")
    public MagazineEntity getMagazine(@PathVariable Long id) {
        return magazineEntityRepository.findById(id)
                .orElseThrow(() -> new MagazineNotFoundException(id));
    }

    @Operation(summary = "Create a new Magazine")
    @PostMapping
    public MagazineEntity newMagazine(@RequestBody MagazineEntity newMagazine) {
        return magazineEntityRepository.save(newMagazine);
    }

    @Operation(summary = "Update or Replace a magazine")
    @PutMapping("/{id}")
    public MagazineEntity replaceMagazine(@RequestBody MagazineEntity newMagazine, @PathVariable Long id) {
        return magazineEntityRepository.findById(id)
                .map(magazine -> {
                    magazine.setTitle(newMagazine.getTitle());
                    magazine.setPrice(newMagazine.getPrice());
                    magazine.setCopies(newMagazine.getCopies());
                    magazine.setOrderQty(newMagazine.getOrderQty());
                    magazine.setCurrentIssue(newMagazine.getCurrentIssue());
                    return magazineEntityRepository.save(magazine);
                })
                .orElseGet(() -> {
                    newMagazine.setId(id);
                    return magazineEntityRepository.save(newMagazine);
                });
    }

    @Operation(summary = "Delete a magazine")
    @DeleteMapping("/{id}")
    public void deleteMagazine(@PathVariable Long id) {
        magazineEntityRepository.deleteById(id);
    }
}
