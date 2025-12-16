package com.ecommerce.applicationservice.controller;

import com.ecommerce.applicationservice.dto.AdminProfileStatsResponse;
import com.ecommerce.applicationservice.dto.ProfileMetricsResponse;
import com.ecommerce.applicationservice.service.ProfileMetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/admin/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminProfileController {

    private final ProfileMetricsService profileMetricsService;

    @GetMapping("/stats")
    public AdminProfileStatsResponse getStats() {
        return profileMetricsService.getAdminStats();
    }

    @GetMapping("/user/{userId}")
    public ProfileMetricsResponse getUserMetrics(@PathVariable UUID userId) {
        try {
            return profileMetricsService.getMetricsForUser(userId);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }
}


