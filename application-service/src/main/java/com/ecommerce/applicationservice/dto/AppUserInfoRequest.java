package com.ecommerce.applicationservice.dto;

import com.ecommerce.applicationservice.model.EducationEmb;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppUserInfoRequest {
    private String name;
    private String email;
    private String phone;
    private String location;
    private String headline;
    private String website;
    private String github;
    private String linkedin;
    private String twitter;
    private String portfolioUrl;
    private String subdomain;
    @JsonAlias({"education", "educations"})
    private List<EducationItem> education = new ArrayList<>();

    private String interests;
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> skills;
    private String about;
    private String languages;
    private String hobbies;
    private String availability;
    private String preferredRole;
    @JsonAlias({"experience", "experiences"})
    private List<ExperienceItem> experiences;
    private List<ProjectItem> projects;
    private List<CertificationItem> certifications;
@Data
    public static class ExperienceItem {
        public String company;
    @JsonProperty("role")
    @JsonAlias({"position","jobTitle","title"})
    public String role;
        public String location;
        public String startDate;
        public String endDate;
        public Boolean current;
        public String description;
        public String employmentType;


    }
@Data
public static class ProjectItem {
    public String title;
    public String description;

    @JsonAlias({"technologies", "techStack"})
    public List<String> techStack;

    public String link;
    public String github;
    public String role;
    public String duration;
}
@Data
    public static class CertificationItem {
        public String name;
        public String organization;
        public String issueDate;
        public String expirationDate;
        public String credentialId;
        public String credentialUrl;
    }
}

