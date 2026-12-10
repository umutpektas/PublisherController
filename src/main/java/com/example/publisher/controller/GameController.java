package com.example.publisher.controller;

import com.example.publisher.entity.Game;
import com.example.publisher.entity.PublishingContract;
import com.example.publisher.service.GameService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/studios/{studioId}/games")
    @ResponseStatus(HttpStatus.CREATED)
    public Game addGameWithContract(@PathVariable Long studioId, @RequestBody Game game) {
        return gameService.addGameWithContractToStudio(studioId, game);
    }

    @GetMapping("/games")
    public List<Game> getAllGames() {
        return gameService.getAllGames();
    }

    @GetMapping("/games/{gameId}")
    public Game getGameById(@PathVariable Long gameId) {
        return gameService.getGameById(gameId);
    }

    @PutMapping("/games/{gameId}/contract")
    public PublishingContract updateContract(@PathVariable Long gameId, @RequestBody PublishingContract contract) {
        return gameService.updateGameContract(gameId, contract);
    }
}