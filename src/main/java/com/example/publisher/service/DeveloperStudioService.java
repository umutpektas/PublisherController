package com.example.publisher.service;

import com.example.publisher.entity.DeveloperStudio;
import com.example.publisher.entity.Publisher;
import com.example.publisher.repository.DeveloperStudioRepository;
import com.example.publisher.repository.PublisherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeveloperStudioService {

    private final DeveloperStudioRepository studioRepo;
    private final PublisherRepository publisherRepo;

    public DeveloperStudioService(DeveloperStudioRepository studioRepo, PublisherRepository publisherRepo) {
        this.studioRepo = studioRepo;
        this.publisherRepo = publisherRepo;
    }

    public DeveloperStudio addStudioToPublisher(Long publisherId, DeveloperStudio studio) {
        Publisher publisher = publisherRepo.findById(publisherId).orElse(null);
        if (publisher != null) {
            studio.setPublisher(publisher);
            return studioRepo.save(studio);
        } else {
            return null;
        }
    }

    public List<DeveloperStudio> getAllStudios() {
        return studioRepo.findAll();
    }

    public DeveloperStudio getStudioById(Long studioId) {
        DeveloperStudio studio = studioRepo.findById(studioId).orElse(null);
        if (studio != null) {
            return studio;
        } else {
            return null;
        }
    }
}