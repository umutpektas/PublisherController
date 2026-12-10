package com.example.publisher.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DigitalStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String storeName;
    private String platformType; // PC, CONSOLE, MOBILE
    private double commissionPercent;

    @OneToMany(mappedBy = "digitalStore", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<StoreListing> storeListings = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public String getPlatformType() { return platformType; }
    public void setPlatformType(String platformType) { this.platformType = platformType; }

    public double getCommissionPercent() { return commissionPercent; }
    public void setCommissionPercent(double commissionPercent) { this.commissionPercent = commissionPercent; }

    public List<StoreListing> getStoreListings() { return storeListings; }
    public void setStoreListings(List<StoreListing> storeListings) { this.storeListings = storeListings; }
}