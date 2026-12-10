package com.example.publisher.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class PublishingContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String contractCode;
    private double developerSharePercent;
    private double advanceBudget;
    private boolean exclusive;

    @OneToOne
    @JoinColumn(name = "game_id", unique = true)
    @JsonIgnore
    private Game game;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContractCode() { return contractCode; }
    public void setContractCode(String contractCode) { this.contractCode = contractCode; }

    public double getDeveloperSharePercent() { return developerSharePercent; }
    public void setDeveloperSharePercent(double developerSharePercent) { this.developerSharePercent = developerSharePercent; }

    public double getAdvanceBudget() { return advanceBudget; }
    public void setAdvanceBudget(double advanceBudget) { this.advanceBudget = advanceBudget; }

    public boolean isExclusive() { return exclusive; }
    public void setExclusive(boolean exclusive) { this.exclusive = exclusive; }

    public Game getGame() { return game; }
    public void setGame(Game game) { this.game = game; }
}