package com.example.demo.service;

import com.example.demo.model.Game;
import com.example.demo.repository.GameRepository;
import com.example.demo.strategy.DiscountContext;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final DiscountContext discountContext;

    // Constructor Injection — Service depend บน Abstraction/Component ของ Spring
    public GameService(GameRepository gameRepository, DiscountContext discountContext) {
        this.gameRepository = gameRepository;
        this.discountContext = discountContext;
    }

    public List<Game> getAllGames() {
        return gameRepository.findAll();
    }

    public Game getGameById(Long id) {
        return gameRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Game not found with id: " + id));
    }

    public Game saveGame(Game game) {
        return gameRepository.save(game);
    }

    public Game updateGame(Long id, Game updatedGame) {
        Game existing = getGameById(id);
        existing.setTitle(updatedGame.getTitle());
        existing.setGenre(updatedGame.getGenre());
        existing.setPlatform(updatedGame.getPlatform());
        existing.setRating(updatedGame.getRating());
        existing.setReleaseDate(updatedGame.getReleaseDate());
        existing.setPrice(updatedGame.getPrice());
        existing.setDiscountType(updatedGame.getDiscountType());
        return gameRepository.save(existing);
    }

    public void deleteGame(Long id) {
        gameRepository.deleteById(id);
    }

   
    public double calculateFinalPrice(Game game) {
        return discountContext.calculatePrice(game.getDiscountType(), game.getPrice());
    }

    
    public Game enrichWithPricing(Game game) {
        double finalPrice = discountContext.calculatePrice(game.getDiscountType(), game.getPrice());
        String discountName = discountContext.getDiscountName(game.getDiscountType());
        game.setFinalPrice(finalPrice);
        game.setDiscountName(discountName);
        return game;
    }

    public List<Game> getAllGamesWithPricing() {
        List<Game> games = getAllGames();
        games.forEach(this::enrichWithPricing);
        return games;
    }

}