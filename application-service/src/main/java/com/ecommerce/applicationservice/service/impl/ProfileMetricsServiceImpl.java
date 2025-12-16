package com.ecommerce.applicationservice.service.impl;

import com.ecommerce.applicationservice.dto.AdminProfileStatsResponse;
import com.ecommerce.applicationservice.dto.ProfileMetricsResponse;
import com.ecommerce.applicationservice.model.AppUserInfo;
import com.ecommerce.applicationservice.model.ProfileMetrics;
import com.ecommerce.applicationservice.repository.ProfileMetricsRepository;
import com.ecommerce.applicationservice.service.ProfileMetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileMetricsServiceImpl implements ProfileMetricsService {

    private static final int COMPLETION_THRESHOLD = 80;

    private final ProfileMetricsRepository repository;

    @Override
    @Transactional
    public void trackProfileUpdate(AppUserInfo profile) {
        if (profile == null || profile.getUsername() == null) {
            return;
        }

        ProfileMetrics metrics = getOrCreateMetrics(profile.getUsername());
        metrics.setProfileCompletionPercentage(calculateCompletion(profile));
        metrics.setAchievementsAdded(countAchievements(profile));
        metrics.setSkillsAdded(countSkills(profile));
        metrics.setLastUpdated(Instant.now());

        repository.save(metrics);
    }

    @Override
    @Transactional
    public void trackResumeUpload(AppUserInfo profile) {
        if (profile == null || profile.getUsername() == null) {
            return;
        }
        ProfileMetrics metrics = getOrCreateMetrics(profile.getUsername());
        metrics.setResumesCreated(defaultInt(metrics.getResumesCreated()) + 1);
        metrics.setAchievementsAdded(countAchievements(profile));
        metrics.setSkillsAdded(countSkills(profile));
        metrics.setLastUpdated(Instant.now());

        // Resume uploads should also refresh completion snapshot
        metrics.setProfileCompletionPercentage(calculateCompletion(profile));
        repository.save(metrics);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminProfileStatsResponse getAdminStats() {
        double avgCompletion = safeDouble(repository.averageCompletion());
        long completed = safeLong(repository.countCompleted(COMPLETION_THRESHOLD));
        long total = safeLong(repository.totalProfiles());
        long incomplete = Math.max(total - completed, 0);
        long totalResumes = safeLong(repository.totalResumesCreated());
        double avgSkills = safeDouble(repository.averageSkills());

        return AdminProfileStatsResponse.builder()
                .avgCompletion(avgCompletion)
                .completedProfiles(completed)
                .incompleteProfiles(incomplete)
                .totalResumesCreated(totalResumes)
                .avgSkills(avgSkills)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileMetricsResponse getMetricsForUser(UUID userId) {
        ProfileMetrics metrics = repository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("No metrics found for userId " + userId));
        return toResponse(metrics);
    }

    private ProfileMetrics getOrCreateMetrics(String username) {
        UUID userId = resolveUserId(username);
        return repository.findByUserId(userId)
                .orElse(ProfileMetrics.builder()
                        .userId(userId)
                        .profileCompletionPercentage(0)
                        .resumesCreated(0)
                        .achievementsAdded(0)
                        .skillsAdded(0)
                        .lastUpdated(Instant.now())
                        .build());
    }

    private UUID resolveUserId(String username) {
        try {
            return UUID.fromString(username);
        } catch (IllegalArgumentException ex) {
            UUID derived = UUID.nameUUIDFromBytes(username.getBytes(StandardCharsets.UTF_8));
            log.debug("Username {} is not a UUID, derived deterministic id {}", username, derived);
            return derived;
        }
    }

    private int calculateCompletion(AppUserInfo profile) {
        int sections = 0;
        int completed = 0;

        sections++;
        if (isPresent(profile.getName())) completed++;

        sections++;
        if (isPresent(profile.getAbout())) completed++;

        sections++;
        if (profile.getSkills() != null && !profile.getSkills().isEmpty()) completed++;

        sections++;
        if (profile.getExperiences() != null && !profile.getExperiences().isEmpty()) completed++;

        sections++;
        if (profile.getProjects() != null && !profile.getProjects().isEmpty()) completed++;

        sections++;
        if (profile.getEducation() != null && !profile.getEducation().isEmpty()) completed++;

        sections++;
        if (isPresent(profile.getResumeFileName())) completed++;

        sections++;
        if (profile.getCertifications() != null && !profile.getCertifications().isEmpty()) completed++;

        if (sections == 0) {
            return 0;
        }

        return (int) Math.round((completed * 100.0) / sections);
    }

    private int countAchievements(AppUserInfo profile) {
        return profile.getCertifications() == null ? 0 : profile.getCertifications().size();
    }

    private int countSkills(AppUserInfo profile) {
        return profile.getSkills() == null ? 0 : profile.getSkills().size();
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    private ProfileMetricsResponse toResponse(ProfileMetrics metrics) {
        return ProfileMetricsResponse.builder()
                .id(metrics.getId())
                .userId(metrics.getUserId())
                .profileCompletionPercentage(metrics.getProfileCompletionPercentage())
                .lastUpdated(metrics.getLastUpdated())
                .resumesCreated(metrics.getResumesCreated())
                .achievementsAdded(metrics.getAchievementsAdded())
                .skillsAdded(metrics.getSkillsAdded())
                .build();
    }

    private double safeDouble(Double value) {
        return value == null ? 0d : Math.round(value * 100.0) / 100.0;
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }
}


