package com.ecommerce.applicationservice.dto;

import lombok.Data;

@Data
public class AchievementPhotoResponse {
    private Long id;
    private String url;
    private String caption;
    private Integer sortOrder;
}
