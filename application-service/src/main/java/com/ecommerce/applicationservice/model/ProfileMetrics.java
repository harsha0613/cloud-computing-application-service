package com.ecommerce.applicationservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "profile_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "profile_completion_percentage")
    private Integer profileCompletionPercentage;

    @Column(name = "last_updated")
    private Instant lastUpdated;

    @Column(name = "resumes_created")
    private Integer resumesCreated;

    @Column(name = "achievements_added")
    private Integer achievementsAdded;

    @Column(name = "skills_added")
    private Integer skillsAdded;
}


