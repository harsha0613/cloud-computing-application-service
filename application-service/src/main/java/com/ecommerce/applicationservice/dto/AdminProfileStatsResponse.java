package com.ecommerce.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProfileStatsResponse {
    private double avgCompletion;
    private long completedProfiles;
    private long incompleteProfiles;
    private long totalResumesCreated;
    private double avgSkills;
}


