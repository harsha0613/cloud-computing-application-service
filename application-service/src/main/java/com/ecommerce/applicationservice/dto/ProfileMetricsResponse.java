package com.ecommerce.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileMetricsResponse {
    private UUID id;
    private UUID userId;
    private Integer profileCompletionPercentage;
    private Instant lastUpdated;
    private Integer resumesCreated;
    private Integer achievementsAdded;
    private Integer skillsAdded;
}


