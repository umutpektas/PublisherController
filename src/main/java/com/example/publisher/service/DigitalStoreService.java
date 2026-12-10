package com.example.publisher.service;

import com.example.publisher.entity.DigitalStore;
import com.example.publisher.repository.DigitalStoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DigitalStoreService {

    private final DigitalStoreRepository storeRepo;

    public DigitalStoreService(DigitalStoreRepository storeRepo) {
        this.storeRepo = storeRepo;
    }

    public DigitalStore createStore(DigitalStore store) {
        return storeRepo.save(store);
    }

    public List<DigitalStore> getAllStores() {
        return storeRepo.findAll();
    }

    public DigitalStore getStoreById(Long storeId) {
        DigitalStore store = storeRepo.findById(storeId).orElse(null);
        if (store != null) {
            return store;
        } else {
            return null;
        }
    }
}