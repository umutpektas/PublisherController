package com.example.publisher.controller;

import com.example.publisher.entity.DigitalStore;
import com.example.publisher.service.DigitalStoreService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
public class DigitalStoreController {

    private final DigitalStoreService storeService;

    public DigitalStoreController(DigitalStoreService storeService) {
        this.storeService = storeService;
    }

    @PostMapping
    public DigitalStore createStore(@RequestBody DigitalStore store) {
        return storeService.createStore(store);
    }

    @GetMapping
    public List<DigitalStore> getAllStores() {
        return storeService.getAllStores();
    }

    @GetMapping("/{storeId}")
    public DigitalStore getStoreById(@PathVariable Long storeId) {
        return storeService.getStoreById(storeId);
    }
}