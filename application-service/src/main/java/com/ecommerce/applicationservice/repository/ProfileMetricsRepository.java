package com.ecommerce.applicationservice.repository;

import com.ecommerce.applicationservice.model.ProfileMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProfileMetricsRepository extends JpaRepository<ProfileMetrics, UUID> {

    Optional<ProfileMetrics> findByUserId(UUID userId);

    @Query("SELECT COALESCE(AVG(pm.profileCompletionPercentage), 0) FROM ProfileMetrics pm")
    Double averageCompletion();

    @Query("SELECT COUNT(pm) FROM ProfileMetrics pm WHERE pm.profileCompletionPercentage >= :threshold")
    Long countCompleted(@Param("threshold") int threshold);

    @Query("SELECT COALESCE(SUM(pm.resumesCreated), 0) FROM ProfileMetrics pm")
    Long totalResumesCreated();

    @Query("SELECT COALESCE(AVG(pm.skillsAdded), 0) FROM ProfileMetrics pm")
    Double averageSkills();

    @Query("SELECT COUNT(pm) FROM ProfileMetrics pm")
    Long totalProfiles();
}


