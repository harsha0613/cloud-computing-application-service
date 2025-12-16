package com.ecommerce.applicationservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppUserInfoResponse {
    private String username;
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

    private String resumeFileName;
    private String resumeContentType;
    private Long resumeSize;
    private String resumeUrl;

    public static class ExperienceItem extends AppUserInfoRequest.ExperienceItem {}
    public static class ProjectItem extends AppUserInfoRequest.ProjectItem {}
    public static class CertificationItem extends AppUserInfoRequest.CertificationItem {}
    public static class EducationItem extends com.ecommerce.applicationservice.dto.EducationItem{}
}
