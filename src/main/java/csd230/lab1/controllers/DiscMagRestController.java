package csd230.lab1.controllers;

import csd230.lab1.entities.DiscMagEntity;
import csd230.lab1.entities.MagazineEntity;
import csd230.lab1.repositories.DiscMagEntityRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Disc magazine REST API", description = "JSON API for managing disc magazines")
@RestController
@RequestMapping("/api/rest/discMags")
@CrossOrigin(origins = "*")
public class DiscMagRestController {
    private final DiscMagEntityRepository discMagEntityRepository;

    public DiscMagRestController(DiscMagEntityRepository discMagEntityRepository) {
        this.discMagEntityRepository = discMagEntityRepository;
    }


    @Operation(summary = "Get all disc magazines as JSON")
    @GetMapping
    public List<DiscMagEntity> all() {
        return discMagEntityRepository.findAll();
    }

    @Operation(summary = "Get a single disc magazine by ID")
    @GetMapping("/{id}")
    public DiscMagEntity getDiscMag(@PathVariable Long id) {
        return discMagEntityRepository.findById(id)
                .orElseThrow(() -> new MagazineNotFoundException(id));
    }

    @Operation(summary = "Create a new disc magazine")
    @PostMapping
    public DiscMagEntity newDiscMag(@RequestBody DiscMagEntity newDiscMag) {
        return discMagEntityRepository.save(newDiscMag);
    }

    @Operation(summary = "Update or Replace a magazine")
    @PutMapping("/{id}")
    public MagazineEntity replaceMagazine(@RequestBody DiscMagEntity newDiscMag, @PathVariable Long id) {
        return discMagEntityRepository.findById(id)
                .map(discMag -> {
                    discMag.setTitle(newDiscMag.getTitle());
                    discMag.setPrice(newDiscMag.getPrice());
                    discMag.setCopies(newDiscMag.getCopies());
                    discMag.setOrderQty(newDiscMag.getOrderQty());
                    discMag.setCurrentIssue(newDiscMag.getCurrentIssue());
                    discMag.setHasDisc(newDiscMag.isHasDisc());
                    return discMagEntityRepository.save(discMag);
                })
                .orElseGet(() -> {
                    newDiscMag.setId(id);
                    return discMagEntityRepository.save(newDiscMag);
                });
    }

    @Operation(summary = "Delete a disc magazine")
    @DeleteMapping("/{id}")
    public void deleteDiscMag(@PathVariable Long id) {
        discMagEntityRepository.deleteById(id);
    }
}
