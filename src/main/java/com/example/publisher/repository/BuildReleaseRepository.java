package com.example.publisher.repository;

import com.example.publisher.entity.BuildRelease;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BuildReleaseRepository extends JpaRepository<BuildRelease, Long> {
    List<BuildRelease> findByGameIdAndStatusIgnoreCase(Long gameId, String status);
}