package com.example.publisher.repository;

import com.example.publisher.entity.PublishingContract;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PublishingContractRepository extends JpaRepository<PublishingContract, Long> {
}