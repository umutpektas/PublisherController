package com.example.publisher.controller;

import com.example.publisher.entity.Publisher;
import com.example.publisher.service.PublisherService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publishers")
public class PublisherController {

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    @PostMapping
    public Publisher createPublisher(@RequestBody Publisher publisher) {
        return publisherService.createPublisher(publisher);
    }
    
    @DeleteMapping("/{publisherId}")
    public void deletePublisher(@PathVariable Long publisherId) {
        publisherService.deletePublisher(publisherId);
    }

    @GetMapping
    public List<Publisher> getAllPublishers() {
        return publisherService.getAllPublishers();
    }

    @GetMapping("/{publisherId}")
    public Publisher getPublisherPortfolio(@PathVariable Long publisherId) {
        return publisherService.getPublisherById(publisherId);
    }

    @GetMapping("/{publisherId}/total-budget")
    public double getTotalCommittedBudget(@PathVariable Long publisherId) {
        return publisherService.calculateTotalCommittedBudget(publisherId);
    }
}