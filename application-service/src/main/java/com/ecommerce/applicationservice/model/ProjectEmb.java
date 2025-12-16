package com.ecommerce.applicationservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class ProjectEmb {
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String techStackCsv; // comma-separated
    private String link;
    private String github;
    private String role;
    private String duration;
}


