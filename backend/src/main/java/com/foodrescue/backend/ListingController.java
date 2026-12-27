package com.foodrescue.backend;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<?> add(@RequestBody Listing listing, HttpSession session) {
        if (!"RESTAURANT".equals(session.getAttribute("role")))
            return ResponseEntity.status(403).body("Log in as a restaurant");
        listing.id = null;
        listing.claimedBy = null;
        return ResponseEntity.ok(repository.save(listing));
    }

    @PostMapping("/listings/{id}/claim")
    public ResponseEntity<String> claim(@PathVariable Long id, HttpSession session) {
        if (!"NGO".equals(session.getAttribute("role")))
            return ResponseEntity.status(403).body("Log in as an NGO");
        String ngo = (String) session.getAttribute("username");
        if (repository.claim(id, ngo, LocalDateTime.now().toString()) == 1)
            return ResponseEntity.ok("Claimed by " + ngo);
        return ResponseEntity.status(409).body("Not available");
    }
}
