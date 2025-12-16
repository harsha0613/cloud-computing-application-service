package com.ecommerce.applicationservice.service;

import com.ecommerce.applicationservice.dto.AdminProfileStatsResponse;
import com.ecommerce.applicationservice.dto.ProfileMetricsResponse;
import com.ecommerce.applicationservice.model.AppUserInfo;

import java.util.UUID;

public interface ProfileMetricsService {

    void trackProfileUpdate(AppUserInfo profile);

    void trackResumeUpload(AppUserInfo profile);

    AdminProfileStatsResponse getAdminStats();

    ProfileMetricsResponse getMetricsForUser(UUID userId);
}


