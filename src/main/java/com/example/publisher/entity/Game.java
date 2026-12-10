package com.example.publisher.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String genre;
    private String targetPlatform;

    @ManyToOne
    @JoinColumn(name = "studio_id")
    @JsonIgnore
    private DeveloperStudio studio;

    @OneToOne(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    private PublishingContract contract;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BuildRelease> builds = new ArrayList<>();

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StoreListing> storeListings = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getTargetPlatform() { return targetPlatform; }
    public void setTargetPlatform(String targetPlatform) { this.targetPlatform = targetPlatform; }

    public DeveloperStudio getStudio() { return studio; }
    public void setStudio(DeveloperStudio studio) { this.studio = studio; }

    public PublishingContract getContract() { return contract; }
    public void setContract(PublishingContract contract) { this.contract = contract; }

    public List<BuildRelease> getBuilds() { return builds; }
    public void setBuilds(List<BuildRelease> builds) { this.builds = builds; }

    public List<StoreListing> getStoreListings() { return storeListings; }
    public void setStoreListings(List<StoreListing> storeListings) { this.storeListings = storeListings; }
}