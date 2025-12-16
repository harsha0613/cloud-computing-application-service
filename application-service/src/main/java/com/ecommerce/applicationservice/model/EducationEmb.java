package com.ecommerce.applicationservice.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class EducationEmb {
    private String school;
    private String degree;
    private String fieldOfStudy;
    private String graduationYear;
    private String location;

}
