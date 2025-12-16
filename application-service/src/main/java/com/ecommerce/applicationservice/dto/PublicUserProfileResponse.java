package com.ecommerce.applicationservice.dto;

import com.ecommerce.applicationservice.model.CertificationEmb;
import com.ecommerce.applicationservice.model.EducationEmb;
import com.ecommerce.applicationservice.model.ExperienceEmb;
import com.ecommerce.applicationservice.model.ProjectEmb;
import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicUserProfileResponse {
    // user info from AppUserInfo
    private String name;
    private String headline;
    private String location;
    private String website;
    private String github;
    private String email;
    private String linkedin;
    private String twitter;
    private String about;
    private List<String> skills;
    @JsonAlias({"experience", "experiences"})
    private List<ExperienceEmb> experiences;
    private List<ProjectEmb> projects;
    private List<CertificationEmb> certifications;
    private String resumeUrl;
    // education
    @JsonAlias({"education", "educations"})
    private List<EducationEmb> educations = new ArrayList<>();

    // remote portfolio info
    private PublicPortfolioResponse portfolio;
}
