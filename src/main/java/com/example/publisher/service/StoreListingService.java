package com.example.publisher.service;

import com.example.publisher.entity.DigitalStore;
import com.example.publisher.entity.Game;
import com.example.publisher.entity.StoreListing;
import com.example.publisher.repository.DigitalStoreRepository;
import com.example.publisher.repository.GameRepository;
import com.example.publisher.repository.StoreListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StoreListingService {

    private final StoreListingRepository listingRepo;
    private final GameRepository gameRepo;
    private final DigitalStoreRepository storeRepo;

    public StoreListingService(StoreListingRepository listingRepo,
                               GameRepository gameRepo,
                               DigitalStoreRepository storeRepo) {
        this.listingRepo = listingRepo;
        this.gameRepo = gameRepo;
        this.storeRepo = storeRepo;
    }

    public StoreListing addListing(Long gameId, Long storeId, StoreListing listing) {
        if (listingRepo.existsByGameIdAndDigitalStoreId(gameId, storeId)) {
            return null;
        }

        Game game = gameRepo.findById(gameId).orElse(null);
        DigitalStore store = storeRepo.findById(storeId).orElse(null);

        if (game != null && store != null) {
            if (listing.getPrice() >= 0) {
                listing.setGame(game);
                listing.setDigitalStore(store);
                return listingRepo.save(listing);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public List<StoreListing> getAllListings() {
        return listingRepo.findAll();
    }

    public List<StoreListing> getListingsByGame(Long gameId) {
        return listingRepo.findByGameId(gameId);
    }

    public List<StoreListing> getListingsByStore(Long storeId) {
        return listingRepo.findByDigitalStoreId(storeId);
    }

    public void deleteListing(Long listingId) {
        StoreListing listing = listingRepo.findById(listingId).orElse(null);
        if (listing != null) {
            listingRepo.delete(listing);
        }
    }
}