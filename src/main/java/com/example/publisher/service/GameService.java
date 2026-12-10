package com.example.publisher.service;

import com.example.publisher.entity.DeveloperStudio;
import com.example.publisher.entity.Game;
import com.example.publisher.entity.PublishingContract;
import com.example.publisher.repository.DeveloperStudioRepository;
import com.example.publisher.repository.GameRepository;
import com.example.publisher.repository.PublishingContractRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GameService {

    private final GameRepository gameRepo;
    private final DeveloperStudioRepository studioRepo;
    private final PublishingContractRepository contractRepo;

    public GameService(GameRepository gameRepo,DeveloperStudioRepository studioRepo,PublishingContractRepository contractRepo) {
        this.gameRepo = gameRepo;
        this.studioRepo = studioRepo;
        this.contractRepo = contractRepo;
    }

    public Game addGameWithContractToStudio(Long studioId, Game game) {
        DeveloperStudio studio = studioRepo.findById(studioId).orElse(null);
        if (studio != null) {
            game.setStudio(studio);

            PublishingContract contract = game.getContract();
            if (contract != null) {
                contract.setGame(game);
            }

            return gameRepo.save(game);
        } else {
            return null;
        }
    }

    public List<Game> getAllGames() {
        return gameRepo.findAll();
    }

    public Game getGameById(Long gameId) {
        Game game = gameRepo.findById(gameId).orElse(null);
        if (game != null) {
            return game;
        } else {
            return null;
        }
    }

    public PublishingContract updateGameContract(Long gameId, PublishingContract updated) {
        Game game = getGameById(gameId);
        if (game != null) {
            PublishingContract existing = game.getContract();

            if (existing == null) {
                updated.setGame(game);
                return contractRepo.save(updated);
            } else {
                existing.setContractCode(updated.getContractCode());
                existing.setDeveloperSharePercent(updated.getDeveloperSharePercent());
                existing.setAdvanceBudget(updated.getAdvanceBudget());
                existing.setExclusive(updated.isExclusive());
                return contractRepo.save(existing);
            }
        } else {
            return null;
        }
    }
}