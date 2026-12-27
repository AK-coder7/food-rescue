package com.foodrescue.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// Uses a temporary database, so your real food list is not touched
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class ClaimTest {
    @Autowired
    ListingRepository repository;

    @Test
    void onlyOneNgoWins() throws Exception {
        Listing food = new Listing();
        food.title = "Test food";
        food.quantity = 5;
        food.expiresAt = "2099-01-01T10:00";
        Long id = repository.save(food).id;

        var pool = Executors.newFixedThreadPool(10);
        var start = new CountDownLatch(1);
        var results = new ArrayList<Future<Integer>>();
        for (int i = 0; i < 10; i++) {
            String ngo = "NGO" + i;
            results.add(pool.submit(() -> {
                start.await(); // everyone waits here
                return repository.claim(id, ngo, "2026-01-01T00:00");
            }));
        }
        start.countDown(); // go!

        int winners = 0;
        for (var result : results) winners += result.get();
        pool.shutdown();

        assertEquals(1, winners);
    }
}