package com.ecommerce.applicationservice.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import org.hibernate.annotations.Type;

@Data
@Embeddable
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExperienceEmb {
    private String company;

    private String role;
    private String location;
    private String startDate;
    private String endDate;
    private Boolean current;
    @Column(columnDefinition = "TEXT")
    private String description;

    private String employmentType; // e.g. Full-time, Internship, Contract
}








