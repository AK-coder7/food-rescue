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
        return repository.save(listing);
    }
}
