package com.example.publisher.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Publisher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String headquarters;
    private String website;

    @OneToMany(mappedBy = "publisher", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeveloperStudio> studios = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getHeadquarters() { return headquarters; }
    public void setHeadquarters(String headquarters) { this.headquarters = headquarters; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public List<DeveloperStudio> getStudios() { return studios; }
    public void setStudios(List<DeveloperStudio> studios) { this.studios = studios; }
}