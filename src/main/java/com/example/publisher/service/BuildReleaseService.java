package com.example.publisher.service;

import com.example.publisher.entity.BuildRelease;
import com.example.publisher.entity.Game;
import com.example.publisher.entity.PublishingContract;
import com.example.publisher.repository.BuildReleaseRepository;
import com.example.publisher.repository.GameRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BuildReleaseService {

    private final BuildReleaseRepository buildRepo;
    private final GameRepository gameRepo;

    public BuildReleaseService(BuildReleaseRepository buildRepo, GameRepository gameRepo) {
        this.buildRepo = buildRepo;
        this.gameRepo = gameRepo;
    }

    public BuildRelease addBuildToGame(Long gameId, BuildRelease build) {
        Game game = gameRepo.findById(gameId).orElse(null);
        if (game != null) {
            String status = build.getStatus().toUpperCase();

            if (status.equals("RELEASED")) {
                PublishingContract contract = game.getContract();
                if (contract != null && contract.getAdvanceBudget() > 0) {
                    build.setStatus(status);
                    build.setGame(game);
                    return buildRepo.save(build);
                } else {
                    return null;
                }
            } else {
                build.setStatus(status);
                build.setGame(game);
                return buildRepo.save(build);
            }
        } else {
            return null;
        }
    }

    public List<BuildRelease> getReleasedBuildsForGame(Long gameId) {
        return buildRepo.findByGameIdAndStatusIgnoreCase(gameId, "RELEASED");
    }

    public void deleteBuild(Long buildId) {
        BuildRelease build = buildRepo.findById(buildId).orElse(null);
        if (build != null) {
            buildRepo.delete(build);
        }
    }
}