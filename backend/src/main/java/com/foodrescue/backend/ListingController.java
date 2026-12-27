package com.foodrescue.backend;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ListingController {
    private final ListingRepository repository;

    public ListingController(ListingRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/listings")
    public List<Listing> all() {
        return repository.findAll();
    }

    @PostMapping("/listings")
    public Listing add(@RequestBody Listing listing) {
        listing.id = null;
        listing.claimedBy = null;
        return repository.save(listing);
    }
    @org.springframework.web.bind.annotation.PostMapping("/listings/{id}/claim")
    public org.springframework.http.ResponseEntity<String> claim(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @org.springframework.web.bind.annotation.RequestParam String ngo) {
        if (repository.claim(id, ngo, java.time.LocalDateTime.now().toString()) == 1) {
            return org.springframework.http.ResponseEntity.ok("Claimed by " + ngo);
        }
        return org.springframework.http.ResponseEntity.status(409).body("Not available");
    }
}
