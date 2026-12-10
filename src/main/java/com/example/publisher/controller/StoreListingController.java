package com.example.publisher.controller;

import com.example.publisher.entity.StoreListing;
import com.example.publisher.service.StoreListingService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StoreListingController {

    private final StoreListingService listingService;

    public StoreListingController(StoreListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping("/games/{gameId}/stores/{storeId}/listings")
    public ResponseEntity<?> createListing(@PathVariable Long gameId,
                                           @PathVariable Long storeId,
                                           @RequestBody StoreListing listing) {
        StoreListing saved = listingService.addListing(gameId, storeId, listing);
        if (saved != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This game is already listed on this store or the input is invalid.");
        }
    }

    @GetMapping("/listings")
    public List<StoreListing> getAllListings() {
        return listingService.getAllListings();
    }

    @GetMapping("/games/{gameId}/listings")
    public List<StoreListing> getListingsByGame(@PathVariable Long gameId) {
        return listingService.getListingsByGame(gameId);
    }

    @GetMapping("/stores/{storeId}/listings")
    public List<StoreListing> getListingsByStore(@PathVariable Long storeId) {
        return listingService.getListingsByStore(storeId);
    }

    @DeleteMapping("/listings/{listingId}")
    public void deleteListing(@PathVariable Long listingId) {
        listingService.deleteListing(listingId);
    }
}