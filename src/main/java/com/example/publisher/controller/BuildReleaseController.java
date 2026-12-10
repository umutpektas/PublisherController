package com.example.publisher.controller;

import com.example.publisher.entity.BuildRelease;
import com.example.publisher.service.BuildReleaseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BuildReleaseController {

    private final BuildReleaseService buildService;

    public BuildReleaseController(BuildReleaseService buildService) {
        this.buildService = buildService;
    }

    @PostMapping("/games/{gameId}/builds")
    @ResponseStatus(HttpStatus.CREATED)
    public BuildRelease addBuild(@PathVariable Long gameId, @RequestBody BuildRelease build) {
        return buildService.addBuildToGame(gameId, build);
    }

    @GetMapping("/games/{gameId}/builds/released")
    public List<BuildRelease> getReleasedBuilds(@PathVariable Long gameId) {
        return buildService.getReleasedBuildsForGame(gameId);
    }

    @DeleteMapping("/builds/{buildId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBuild(@PathVariable Long buildId) {
        buildService.deleteBuild(buildId);
    }
}