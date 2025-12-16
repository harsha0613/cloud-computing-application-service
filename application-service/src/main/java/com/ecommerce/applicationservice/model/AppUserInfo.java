package com.ecommerce.applicationservice.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.Lob;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "app_user_info")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppUserInfo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    // 🌍 Personal Info
    @Column(nullable = true)
    private String name;
    private String email;
    private String phone;
    private String location;
    private String headline;       // short tagline (e.g. “Full Stack Developer”)
    private String website;
    private String github;
    private String linkedin;
    private String twitter;
    private String portfolioUrl;
    private String subdomain;

    // 🎓 Education
    @ElementCollection
    @CollectionTable(name = "user_education", joinColumns = @JoinColumn(name = "user_id"))
    private List<EducationEmb> education = new ArrayList<>();

    // 🧠 Skills and Interests
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "app_user_skills", joinColumns = @JoinColumn(name = "user_info_id"))

    @Column(name = "skill")
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<String> skills = new ArrayList<>();

    @Column(length = 500)
    private String interests;

    // 💼 Professional Experience
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "app_user_experiences", joinColumns = @JoinColumn(name = "user_info_id"))
    private List<ExperienceEmb> experiences = new ArrayList<>();

    // 🚀 Projects
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "app_user_projects", joinColumns = @JoinColumn(name = "user_info_id"))
    private List<ProjectEmb> projects = new ArrayList<>();

    // 📚 Certifications & Achievements
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "app_user_certifications", joinColumns = @JoinColumn(name = "user_info_id"))
    private List<CertificationEmb> certifications = new ArrayList<>();

    // 🧩 Additional Info
    @Column(columnDefinition = "TEXT")
    private String about;
    private String languages;     // comma-separated list
    private String hobbies;       // comma-separated list
    private String availability;  // “Open to work”, “Freelance”, etc.
    private String preferredRole;

    // 📄 Resume Metadata
    private String resumeFileName;
    private String resumeContentType;
    private Long resumeSize;



    @Column(columnDefinition = "TEXT")
    private String resumeJson;

    public AppUserInfo(String username) {
        this.username = username;
    }
}
