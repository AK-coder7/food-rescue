package com.foodrescue.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ListingRepository extends JpaRepository<Listing, Long> {
    // Claim only if nobody has claimed it and it has not expired
    @Modifying
    @Transactional
    @Query("update Listing l set l.claimedBy = :ngo where l.id = :id and l.claimedBy is null and l.expiresAt > :now")
    int claim(@Param("id") Long id, @Param("ngo") String ngo, @Param("now") String now);
}