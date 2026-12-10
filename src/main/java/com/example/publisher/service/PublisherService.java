package com.example.publisher.service;

import com.example.publisher.entity.DeveloperStudio;
import com.example.publisher.entity.Game;
import com.example.publisher.entity.Publisher;
import com.example.publisher.entity.PublishingContract;
import com.example.publisher.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PublisherService {

    private final PublisherRepository publisherRepo;

    public PublisherService(PublisherRepository publisherRepo) {
        this.publisherRepo = publisherRepo;
    }
    
    public void deletePublisher(Long publisherId) {
        Publisher publisher = publisherRepo.findById(publisherId).orElse(null);
        if (publisher != null) {
            publisherRepo.delete(publisher);
        }
    }

    public Publisher createPublisher(Publisher publisher) {
        return publisherRepo.save(publisher);
    }

    public List<Publisher> getAllPublishers() {
        return publisherRepo.findAll();
    }

    public Publisher getPublisherById(Long publisherId) {
        Publisher publisher = publisherRepo.findById(publisherId).orElse(null);
        if (publisher != null) {
            return publisher;
        } else {
            return null;
        }
    }

    public double calculateTotalCommittedBudget(Long publisherId) {
        Publisher publisher = getPublisherById(publisherId);
        double totalBudget = 0.0;

        if (publisher != null) {
            for (DeveloperStudio studio : publisher.getStudios()) {
                for (Game game : studio.getGames()) {
                    PublishingContract contract = game.getContract();
                    if (contract != null) {
                        totalBudget += contract.getAdvanceBudget();
                    }
                }
            }
        }

        return totalBudget;
    }
}