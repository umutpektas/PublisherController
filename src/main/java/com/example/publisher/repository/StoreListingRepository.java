package com.example.publisher.repository;

import com.example.publisher.entity.StoreListing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StoreListingRepository extends JpaRepository<StoreListing, Long> {
    List<StoreListing> findByGameId(Long gameId);
    List<StoreListing> findByDigitalStoreId(Long storeId);
    boolean existsByGameIdAndDigitalStoreId(Long gameId, Long storeId);
}