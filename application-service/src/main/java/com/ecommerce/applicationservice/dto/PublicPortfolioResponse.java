package com.ecommerce.applicationservice.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicPortfolioResponse {
    private String subdomain;
    private String tagline;
    private String primaryColor;
    private String secondaryColor;
    private String headshotUrl;
    private List<AchievementPhotoResponse> achievements;
    private String bgImageLink;
}