package com.foodrescue.backend;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ListingController {
    public record Listing(String title, int quantity, String expiresAt) {}

    private final List<Listing> listings = new CopyOnWriteArrayList<>();

    @GetMapping("/listings")
    public List<Listing> all() {
        return listings;
    }

    @PostMapping("/listings")
    public Listing add(@RequestBody Listing listing) {
        listings.add(listing);
        return listing;
    }
}
