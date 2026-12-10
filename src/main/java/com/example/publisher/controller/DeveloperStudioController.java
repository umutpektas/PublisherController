package com.example.publisher.controller;

import com.example.publisher.entity.DeveloperStudio;
import com.example.publisher.service.DeveloperStudioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DeveloperStudioController {

    private final DeveloperStudioService studioService;

    public DeveloperStudioController(DeveloperStudioService studioService) {
        this.studioService = studioService;
    }

    @PostMapping("/publishers/{publisherId}/studios")
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperStudio addStudio(@PathVariable Long publisherId, @RequestBody DeveloperStudio studio) {
        return studioService.addStudioToPublisher(publisherId, studio);
    }

    @GetMapping("/studios")
    public List<DeveloperStudio> getAllStudios() {
        return studioService.getAllStudios();
    }

    @GetMapping("/studios/{studioId}")
    public DeveloperStudio getStudioById(@PathVariable Long studioId) {
        return studioService.getStudioById(studioId);
    }
}